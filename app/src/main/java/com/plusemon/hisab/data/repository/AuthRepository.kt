package com.plusemon.hisab.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.plusemon.hisab.data.local.AccountDao
import com.plusemon.hisab.data.local.AppDatabase
import com.plusemon.hisab.data.local.CategoryDao
import com.plusemon.hisab.data.local.SettingsDao
import com.plusemon.hisab.data.local.UserDao
import com.plusemon.hisab.data.model.AccountType
import com.plusemon.hisab.data.model.Category
import com.plusemon.hisab.data.model.TransactionType
import com.plusemon.hisab.data.model.User
import com.plusemon.hisab.data.model.UserAccount
import com.plusemon.hisab.data.model.UserSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.util.UUID
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import com.google.android.gms.tasks.Task
import com.google.firebase.FirebaseApp
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.plusemon.hisab.BuildConfig
import com.plusemon.hisab.R
import com.plusemon.hisab.data.model.Budget
import com.plusemon.hisab.data.model.SavingsGoal
import com.plusemon.hisab.data.model.TransactionRecord
import com.plusemon.hisab.data.model.YearMonth

sealed class AuthResult {
    data class Success(val user: User) : AuthResult()
    data class Error(val message: String) : AuthResult()
}

class AuthRepository(
    private val context: Context,
    private val db: AppDatabase,
    private val firestoreRepository: FirestoreRepository? = null
) {
    companion object {
        const val ERROR_GOOGLE_SIGN_IN_FAILED = "ERROR_GOOGLE_SIGN_IN_FAILED"
        const val DEMO_USER_ID = "demo_preview_user"
        const val DEMO_USER_EMAIL = "demo@hisab.local"
        const val DEMO_USER_NAME = "Demo User"

        fun isDemoUserId(userId: String?): Boolean = userId == DEMO_USER_ID

        fun isDemoUser(user: User?): Boolean = user != null && user.id == DEMO_USER_ID
    }
    private val prefs: SharedPreferences =
        context.getSharedPreferences("hisab_auth_prefs", Context.MODE_PRIVATE)

    private val userDao: UserDao = db.userDao()
    private val accountDao: AccountDao = db.accountDao()
    private val categoryDao: CategoryDao = db.categoryDao()
    private val settingsDao: SettingsDao = db.settingsDao()

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser = _currentUser.asStateFlow()

    init {
        val savedUserId = prefs.getString("current_user_id", null)
        val savedEmail = prefs.getString("current_user_email", null)
        val savedName = prefs.getString("current_user_name", null)
        val savedPhoto = prefs.getString("current_user_photo", null)
        val savedIsGoogle = prefs.getBoolean("current_user_is_google", false)
        val allowSession = !savedUserId.isNullOrEmpty() &&
            !savedEmail.isNullOrEmpty() &&
            (!isDemoUserId(savedUserId) || BuildConfig.DEBUG)
        if (allowSession) {
            _currentUser.value = User(
                id = savedUserId!!,
                email = savedEmail!!,
                displayName = savedName ?: "User",
                photoUrl = savedPhoto,
                isGoogleUser = savedIsGoogle
            )
        } else if (isDemoUserId(savedUserId) && !BuildConfig.DEBUG) {
            prefs.edit().clear().apply()
        }
    }

    suspend fun loadInitialUser() = withContext(Dispatchers.IO) {
        val savedUserId = prefs.getString("current_user_id", null)
        val savedEmail = prefs.getString("current_user_email", null)

        // Never restore a demo session in release builds
        if (isDemoUserId(savedUserId) && !BuildConfig.DEBUG) {
            prefs.edit().clear().apply()
            _currentUser.value = null
            return@withContext
        }

        var user: User? = null
        if (!savedUserId.isNullOrEmpty()) {
            user = userDao.getUserDirect(savedUserId)
        }
        if (user == null && !savedEmail.isNullOrEmpty()) {
            user = userDao.getUserByEmail(savedEmail)
        }
        if (user == null) {
            // Check Firebase Auth if available
            try {
                if (FirebaseApp.getApps(context).isNotEmpty()) {
                    val fbUser = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
                    if (fbUser != null && !fbUser.email.isNullOrEmpty()) {
                        user = userDao.getUserByEmail(fbUser.email!!)
                        if (user == null) {
                            user = User(
                                id = fbUser.uid,
                                email = fbUser.email!!,
                                displayName = fbUser.displayName ?: fbUser.email!!.substringBefore("@"),
                                photoUrl = fbUser.photoUrl?.toString(),
                                isGoogleUser = true
                            )
                            userDao.insertUser(user)
                        }
                    }
                }
            } catch (e: Exception) {
                Log.w("AuthRepository", "Firebase auth check failed: ${e.message}")
            }
        }
        if (user == null) {
            // Only auto-recover non-demo users when preferences were missing
            val allUsers = userDao.getAllUsersDirect().filter { !isDemoUserId(it.id) }
            if (allUsers.isNotEmpty()) {
                user = allUsers.first()
            }
        }

        if (user != null) {
            if (user.photoUrl.isNullOrEmpty()) {
                val savedPhoto = prefs.getString("current_user_photo", null)
                if (!savedPhoto.isNullOrEmpty()) {
                    val updated = user.copy(photoUrl = savedPhoto)
                    userDao.updateUser(updated)
                    user = updated
                } else {
                    try {
                        if (FirebaseApp.getApps(context).isNotEmpty()) {
                            val fbUser = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
                            val fbPhoto = fbUser?.photoUrl?.toString()
                            if (!fbPhoto.isNullOrEmpty() && (fbUser.email == user.email || user.isGoogleUser)) {
                                val updated = user.copy(photoUrl = fbPhoto, isGoogleUser = true)
                                userDao.updateUser(updated)
                                user = updated
                            }
                        }
                    } catch (e: Exception) {
                        Log.w("AuthRepository", "Firebase photoUrl check error: ${e.message}")
                    }
                }
            }
            saveSession(user)
        } else {
            val cached = _currentUser.value
            if (cached != null) {
                userDao.insertUser(cached)
                saveSession(cached)
            } else {
                _currentUser.value = null
            }
        }
    }

    suspend fun signInWithGoogle(
        uid: String? = null,
        email: String,
        displayName: String,
        photoUrl: String? = null
    ): AuthResult = withContext(Dispatchers.IO) {
        try {
            var user = userDao.getUserByEmail(email)
                ?: userDao.getAllUsersDirect().firstOrNull { it.email.equals(email, ignoreCase = true) }
            val userId = user?.id ?: uid ?: UUID.randomUUID().toString()

            if (user == null) {
                // Create new Google User with real credentials
                user = User(
                    id = userId,
                    email = email,
                    displayName = displayName.ifBlank { "User" },
                    photoUrl = photoUrl,
                    isGoogleUser = true
                )
                userDao.insertUser(user)
            } else {
                // Update photo / name if needed, ALWAYS preserve existing user.id to maintain foreign keys
                val updated = user.copy(
                    displayName = displayName.ifBlank { user.displayName },
                    photoUrl = photoUrl ?: user.photoUrl
                )
                userDao.updateUser(updated)
                user = updated
            }

            // Sync user document to Firestore with real uid and email
            syncFirestoreUser(user.id, email, displayName, photoUrl)

            saveSession(user)
            AuthResult.Success(user)
        } catch (e: Exception) {
            Log.w("AuthRepository", "Failed to process Google sign in: ${e.message}", e)
            AuthResult.Error(e.localizedMessage ?: ERROR_GOOGLE_SIGN_IN_FAILED)
        }
    }

    suspend fun signInAsDemoUser(): AuthResult = withContext(Dispatchers.IO) {
        if (!BuildConfig.DEBUG) {
            return@withContext AuthResult.Error("Demo login is disabled in release builds")
        }
        try {
            var user = userDao.getUserDirect(DEMO_USER_ID)
            if (user == null) {
                user = User(
                    id = DEMO_USER_ID,
                    email = DEMO_USER_EMAIL,
                    displayName = DEMO_USER_NAME,
                    photoUrl = null,
                    isGoogleUser = false
                )
                userDao.insertUser(user)
            } else if (user.isGoogleUser) {
                val updated = user.copy(isGoogleUser = false)
                userDao.updateUser(updated)
                user = updated
            }
            saveSession(user)
            AuthResult.Success(user)
        } catch (e: Exception) {
            Log.w("AuthRepository", "Failed to process demo sign in: ${e.message}", e)
            AuthResult.Error(e.localizedMessage ?: "Demo sign-in failed")
        }
    }

    suspend fun ensureDemoSampleDataSeeded(userId: String) = withContext(Dispatchers.IO) {
        if (!BuildConfig.DEBUG || !isDemoUserId(userId)) return@withContext
        ensureUserDataSeeded(userId, syncToCloudIfSeeded = false)

        val existingTxCount = db.transactionDao().getAllTransactionsList(userId).size
        if (existingTxCount > 0) return@withContext

        val accounts = accountDao.getAllAccountsList(userId)
        val categories = categoryDao.getAllCategoriesList(userId)
        if (accounts.isEmpty() || categories.isEmpty()) return@withContext

        val cashAcc = accounts.firstOrNull { it.name.equals("Cash", ignoreCase = true) } ?: accounts.first()
        val bkashAcc = accounts.firstOrNull { it.name.equals("bKash", ignoreCase = true) } ?: accounts.first()
        val bankAcc = accounts.firstOrNull { it.name.equals("Bank Account", ignoreCase = true) } ?: accounts.first()

        // Give realistic starting balances for demo exploration
        accountDao.updateAccount(cashAcc.copy(startingBalance = 4500.0))
        if (bkashAcc.id != cashAcc.id) {
            accountDao.updateAccount(bkashAcc.copy(startingBalance = 8200.0))
        }
        if (bankAcc.id != cashAcc.id && bankAcc.id != bkashAcc.id) {
            accountDao.updateAccount(bankAcc.copy(startingBalance = 35000.0))
        }

        val salaryCat = categories.firstOrNull { it.type == TransactionType.INCOME && it.nameEn.contains("Salary", ignoreCase = true) }
            ?: categories.firstOrNull { it.type == TransactionType.INCOME }
        val foodCat = categories.firstOrNull { it.type == TransactionType.EXPENSE && it.nameEn.contains("Food", ignoreCase = true) }
            ?: categories.firstOrNull { it.type == TransactionType.EXPENSE }
        val groceryCat = categories.firstOrNull { it.type == TransactionType.EXPENSE && it.nameEn.contains("Grocer", ignoreCase = true) }
            ?: foodCat
        val transportCat = categories.firstOrNull { it.type == TransactionType.EXPENSE && it.nameEn.contains("Transport", ignoreCase = true) }
            ?: foodCat
        val billsCat = categories.firstOrNull { it.type == TransactionType.EXPENSE && it.nameEn.contains("Bill", ignoreCase = true) }
            ?: foodCat

        val now = System.currentTimeMillis()
        val dayMs = 86_400_000L

        val sampleTransactions = listOf(
            TransactionRecord(
                userId = userId,
                accountId = bankAcc.id,
                categoryId = salaryCat?.id,
                amount = 42000.0,
                type = TransactionType.INCOME,
                dateTimestamp = now - (5 * dayMs),
                note = "Monthly Salary (Demo)"
            ),
            TransactionRecord(
                userId = userId,
                accountId = bkashAcc.id,
                categoryId = billsCat?.id,
                amount = 1850.0,
                type = TransactionType.EXPENSE,
                dateTimestamp = now - (3 * dayMs),
                note = "Electricity & Internet Bill"
            ),
            TransactionRecord(
                userId = userId,
                accountId = cashAcc.id,
                categoryId = groceryCat?.id,
                amount = 2450.0,
                type = TransactionType.EXPENSE,
                dateTimestamp = now - (2 * dayMs),
                note = "Weekly Groceries"
            ),
            TransactionRecord(
                userId = userId,
                accountId = cashAcc.id,
                categoryId = foodCat?.id,
                amount = 480.0,
                type = TransactionType.EXPENSE,
                dateTimestamp = now - dayMs,
                note = "Lunch & Coffee"
            ),
            TransactionRecord(
                userId = userId,
                accountId = bkashAcc.id,
                categoryId = transportCat?.id,
                amount = 320.0,
                type = TransactionType.EXPENSE,
                dateTimestamp = now - (4 * 3_600_000L),
                note = "Metro & Rickshaw"
            )
        )
        db.transactionDao().insertTransactions(sampleTransactions)

        val currentMonth = YearMonth.now().toMonthYearString()
        val sampleBudgets = buildList {
            add(Budget(userId = userId, categoryId = null, monthYear = currentMonth, limitAmount = 25000.0))
            if (foodCat != null) {
                add(Budget(userId = userId, categoryId = foodCat.id, monthYear = currentMonth, limitAmount = 5000.0))
            }
            if (groceryCat != null && groceryCat.id != foodCat?.id) {
                add(Budget(userId = userId, categoryId = groceryCat.id, monthYear = currentMonth, limitAmount = 8000.0))
            }
        }
        db.budgetDao().insertBudgets(sampleBudgets)

        if (db.savingsGoalDao().getAllGoalsList(userId).isEmpty()) {
            db.savingsGoalDao().insertGoal(
                SavingsGoal(
                    userId = userId,
                    name = "Emergency Fund (Demo)",
                    targetAmount = 50000.0,
                    currentSavedAmount = 15000.0,
                    note = "Sample savings goal for preview testing"
                )
            )
        }
    }

    private fun syncFirestoreUser(uid: String, email: String, displayName: String, photoUrl: String?) {
        if (isDemoUserId(uid)) return
        try {
            if (FirebaseApp.getApps(context).isNotEmpty()) {
                val firestore = FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))
                val userData = hashMapOf(
                    "uid" to uid,
                    "email" to email,
                    "displayName" to displayName,
                    "photoUrl" to photoUrl,
                    "isGoogleUser" to true,
                    "updatedAt" to System.currentTimeMillis()
                )
                firestore.collection("users").document(uid).set(userData, SetOptions.merge())
            }
        } catch (e: Exception) {
            Log.w("AuthRepository", "Firestore sync skipped or error: ${e.message}")
        }
    }

    suspend fun ensureUserDataSeeded(userId: String, syncToCloudIfSeeded: Boolean = false) = withContext(Dispatchers.IO) {
        // Ensure local User row exists so ForeignKeys on accounts/categories/settings never fail
        if (userDao.getUserDirect(userId) == null) {
            val savedEmail = prefs.getString("current_user_email", null) ?: "$userId@hisab.local"
            val savedName = prefs.getString("current_user_name", null) ?: "User"
            val savedPhoto = prefs.getString("current_user_photo", null)
            val savedIsGoogle = prefs.getBoolean("current_user_is_google", true)
            userDao.insertUser(
                User(
                    id = userId,
                    email = savedEmail,
                    displayName = savedName,
                    photoUrl = savedPhoto,
                    isGoogleUser = savedIsGoogle
                )
            )
        }

        val accCount = accountDao.getAccountCount(userId)
        if (accCount == 0) {
            val totalUsers = userDao.getAllUsersDirect().size
            val useFixedIds = totalUsers <= 1
            // 1. Seed Accounts
            val defaultAccounts = listOf(
                UserAccount(
                    id = if (useFixedIds) 1L else 0L,
                    userId = userId,
                    name = "Cash",
                    type = AccountType.CASH,
                    currencyCode = "BDT",
                    startingBalance = 0.0,
                    colorHex = "#0F766E",
                    iconName = "payments"
                ),
                UserAccount(
                    id = if (useFixedIds) 2L else 0L,
                    userId = userId,
                    name = "bKash",
                    type = AccountType.MOBILE_WALLET,
                    currencyCode = "BDT",
                    startingBalance = 0.0,
                    colorHex = "#E11475",
                    iconName = "account_balance_wallet"
                ),
                UserAccount(
                    id = if (useFixedIds) 3L else 0L,
                    userId = userId,
                    name = "Nagad",
                    type = AccountType.MOBILE_WALLET,
                    currencyCode = "BDT",
                    startingBalance = 0.0,
                    colorHex = "#F97316",
                    iconName = "account_balance_wallet"
                ),
                UserAccount(
                    id = if (useFixedIds) 4L else 0L,
                    userId = userId,
                    name = "Bank Account",
                    type = AccountType.BANK,
                    currencyCode = "BDT",
                    startingBalance = 0.0,
                    colorHex = "#2563EB",
                    iconName = "account_balance"
                )
            )
            try {
                accountDao.insertAccounts(defaultAccounts)
            } catch (e: Exception) {
                accountDao.insertAccounts(defaultAccounts.map { it.copy(id = 0L) })
            }

            if (syncToCloudIfSeeded) {
                firestoreRepository?.let { repo ->
                    val insertedAccounts = accountDao.getAllAccountsList(userId)
                    for (acc in insertedAccounts) {
                        try { repo.saveAccount(userId, acc) } catch (e: Exception) {}
                    }
                }
            }
        }

        // 2. Seed Expense & Income Categories if none exist
        val catCount = categoryDao.getCategoryCount(userId)
        if (catCount == 0) {
            val defaultCategories = listOf(
                // Expense Categories
                Category(userId = userId, nameBn = "খাবার", nameEn = "Food & Dining", type = TransactionType.EXPENSE, iconName = "restaurant", colorHex = "#F97316", isDefault = true),
                Category(userId = userId, nameBn = "বাজার ও মুদি", nameEn = "Groceries", type = TransactionType.EXPENSE, iconName = "shopping_cart", colorHex = "#10B981", isDefault = true),
                Category(userId = userId, nameBn = "যাতায়াত", nameEn = "Transport", type = TransactionType.EXPENSE, iconName = "directions_bus", colorHex = "#2563EB", isDefault = true),
                Category(userId = userId, nameBn = "বিল ও ইউটিলিটি", nameEn = "Bills & Utilities", type = TransactionType.EXPENSE, iconName = "receipt_long", colorHex = "#EF4444", isDefault = true),
                Category(userId = userId, nameBn = "কেনাকাটা", nameEn = "Shopping", type = TransactionType.EXPENSE, iconName = "shopping_bag", colorHex = "#EC4899", isDefault = true),
                Category(userId = userId, nameBn = "চিকিৎসা ও স্বাস্থ্য", nameEn = "Healthcare", type = TransactionType.EXPENSE, iconName = "medical_services", colorHex = "#0D9488", isDefault = true),
                Category(userId = userId, nameBn = "বিনোদন ও ভ্রমণ", nameEn = "Entertainment", type = TransactionType.EXPENSE, iconName = "movie", colorHex = "#7C3AED", isDefault = true),
                Category(userId = userId, nameBn = "শিক্ষা", nameEn = "Education", type = TransactionType.EXPENSE, iconName = "school", colorHex = "#F59E0B", isDefault = true),
                Category(userId = userId, nameBn = "অন্যান্য খরচ", nameEn = "Other Expense", type = TransactionType.EXPENSE, iconName = "category", colorHex = "#64748B", isDefault = true),
                Category(userId = userId, nameBn = "দোকান বাকি পরিশোধ", nameEn = "Shop Credit Payment", type = TransactionType.EXPENSE, iconName = "store", colorHex = "#EF4444", isDefault = true),
                Category(userId = userId, nameBn = "ধার প্রদান", nameEn = "Loan Given", type = TransactionType.EXPENSE, iconName = "payments", colorHex = "#EF4444", isDefault = true),
                Category(userId = userId, nameBn = "ধার পরিশোধ", nameEn = "Loan Repayment", type = TransactionType.EXPENSE, iconName = "payment", colorHex = "#F97316", isDefault = true),

                // Income Categories
                Category(userId = userId, nameBn = "বেতন", nameEn = "Salary", type = TransactionType.INCOME, iconName = "payments", colorHex = "#10B981", isDefault = true),
                Category(userId = userId, nameBn = "ব্যবসা", nameEn = "Business", type = TransactionType.INCOME, iconName = "store", colorHex = "#2563EB", isDefault = true),
                Category(userId = userId, nameBn = "ফ্রিল্যান্সিং", nameEn = "Freelancing", type = TransactionType.INCOME, iconName = "laptop", colorHex = "#7C3AED", isDefault = true),
                Category(userId = userId, nameBn = "বিনিয়োগ ও লভ্যাংশ", nameEn = "Investments", type = TransactionType.INCOME, iconName = "trending_up", colorHex = "#F59E0B", isDefault = true),
                Category(userId = userId, nameBn = "উপহার ও অনুদান", nameEn = "Gifts & Grants", type = TransactionType.INCOME, iconName = "card_giftcard", colorHex = "#EC4899", isDefault = true),
                Category(userId = userId, nameBn = "অন্যান্য আয়", nameEn = "Other Income", type = TransactionType.INCOME, iconName = "attach_money", colorHex = "#0D9488", isDefault = true),
                Category(userId = userId, nameBn = "ধার গ্রহণ", nameEn = "Loan Received", type = TransactionType.INCOME, iconName = "account_balance_wallet", colorHex = "#10B981", isDefault = true),
                Category(userId = userId, nameBn = "ধার ফেরত গ্রহণ", nameEn = "Loan Collection", type = TransactionType.INCOME, iconName = "savings", colorHex = "#0D9488", isDefault = true)
            )
            categoryDao.insertCategories(defaultCategories)

            if (syncToCloudIfSeeded) {
                firestoreRepository?.let { repo ->
                    val insertedCats = categoryDao.getAllCategoriesList(userId)
                    for (cat in insertedCats) {
                        try { repo.saveCategory(userId, cat) } catch (e: Exception) {}
                    }
                }
            }
        }

        // 3. Seed Default User Settings if not present
        val existingSettings = settingsDao.getSettingsDirect(userId)
        if (existingSettings == null) {
            val settingsPrefs = context.getSharedPreferences("hisab_settings_prefs", Context.MODE_PRIVATE)
            val preferredLang = settingsPrefs.getString("language", "bn") ?: "bn"
            val preferredNumeral = settingsPrefs.getString("numeral_system", if (preferredLang == "bn") "bn" else "en") ?: "bn"

            val settings = UserSettings(
                userId = userId,
                language = preferredLang,
                numeralSystem = preferredNumeral,
                defaultCurrency = "BDT",
                currencySymbol = "৳"
            )
            settingsDao.insertOrUpdate(settings)

            if (syncToCloudIfSeeded) {
                firestoreRepository?.let { repo ->
                    try { repo.saveUserSettings(userId, settings) } catch (e: Exception) {}
                }
            }
        }
    }

    private fun saveSession(user: User) {
        prefs.edit()
            .putString("current_user_id", user.id)
            .putString("current_user_email", user.email)
            .putString("current_user_name", user.displayName)
            .putString("current_user_photo", user.photoUrl)
            .putBoolean("current_user_is_google", user.isGoogleUser)
            .apply()
        _currentUser.value = user
    }

    suspend fun signOut() = withContext(Dispatchers.IO) {
        prefs.edit().clear().apply()
        try {
            if (FirebaseApp.getApps(context).isNotEmpty()) {
                com.google.firebase.auth.FirebaseAuth.getInstance().signOut()
            }
        } catch (e: Exception) {
            Log.w("AuthRepository", "Firebase sign out error: ${e.message}")
        }
        try {
            CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
        } catch (e: Exception) {
            Log.w("AuthRepository", "Failed to clear credential state: ${e.message}")
        }
        _currentUser.value = null
    }

    private suspend fun <T> Task<T>.awaitTask(timeoutMs: Long = 10000L): T = withContext(Dispatchers.IO) {
        kotlinx.coroutines.withTimeout(timeoutMs) {
            suspendCancellableCoroutine { continuation ->
                addOnSuccessListener { result ->
                    if (continuation.isActive) continuation.resume(result)
                }
                addOnFailureListener { exception ->
                    if (continuation.isActive) continuation.resumeWithException(exception)
                }
                addOnCanceledListener {
                    continuation.cancel()
                }
            }
        }
    }

    suspend fun deleteAccountAndData(userId: String, onProgress: ((String) -> Unit)? = null) = withContext(Dispatchers.IO) {
        val fbUser = try {
            if (FirebaseApp.getApps(context).isNotEmpty()) com.google.firebase.auth.FirebaseAuth.getInstance().currentUser else null
        } catch (_: Exception) { null }
        val effectiveUids = linkedSetOf<String>()
        if (userId.isNotBlank()) effectiveUids.add(userId)
        fbUser?.uid?.takeIf { it.isNotBlank() }?.let { effectiveUids.add(it) }

        // STEP 1: Purge all Cloud Firestore data FIRST before auth/session credentials are touched (skip for local demo user)
        onProgress?.invoke("cloud_deleting")
        if (!isDemoUserId(userId)) {
            try {
                firestoreRepository?.deleteAllUserData(userId)
            } catch (e: Exception) {
                Log.w("AuthRepository", "Cloud data purge error: ${e.message}")
            }
        }

        // STEP 2: Wipe all local Room database records in foreign-key safe order for all candidate UIDs
        onProgress?.invoke("local_deleting")
        for (uid in effectiveUids) {
            try {
                db.shopCreditPaymentDao().deleteAllPaymentsForUser(uid)
                db.shopCreditPurchaseDao().deleteAllPurchasesForUser(uid)
                db.loanRepaymentDao().deleteAllRepaymentsForUser(uid)
                db.loanDebtDao().deleteAllDebtsForUser(uid)
                db.transactionDao().deleteAllTransactionsForUser(uid)
                db.recurringDao().deleteAllRulesForUser(uid)
                db.budgetDao().deleteAllBudgetsForUser(uid)
                db.savingsGoalDao().deleteAllGoalsForUser(uid)
                db.contactDao().deleteAllContactsForUser(uid)
                db.vendorDao().deleteAllVendorsForUser(uid)
                db.categoryDao().deleteAllCategoriesForUser(uid)
                db.accountDao().deleteAllAccountsForUser(uid)
                db.settingsDao().deleteSettingsForUser(uid)
                db.userDao().deleteUser(uid)
            } catch (e: Exception) {
                Log.w("AuthRepository", "Local Room data wipe error for $uid: ${e.message}")
            }
        }

        // STEP 3: Clear all stored shared preferences
        prefs.edit().clear().apply()
        try {
            context.getSharedPreferences("hisab_settings_prefs", Context.MODE_PRIVATE).edit().clear().apply()
        } catch (_: Exception) {}

        // STEP 4: Confirm Data Deletion is Complete
        onProgress?.invoke("data_deleted_confirmed")

        // STEP 5: Delete Firebase Auth user account with await
        onProgress?.invoke("account_deleting")
        try {
            if (FirebaseApp.getApps(context).isNotEmpty()) {
                val userToDelete = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
                if (userToDelete != null) {
                    try {
                        userToDelete.delete().awaitTask(10000L)
                        Log.i("AuthRepository", "Firebase auth user deleted successfully")
                    } catch (e: Exception) {
                        Log.w("AuthRepository", "Firebase auth delete failed: ${e.message}")
                    }
                }
                com.google.firebase.auth.FirebaseAuth.getInstance().signOut()
            }
        } catch (e: Exception) {
            Log.w("AuthRepository", "Firebase sign out error: ${e.message}")
        }

        // STEP 6: Clear Google CredentialManager credentials
        try {
            CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
        } catch (e: Exception) {
            Log.w("AuthRepository", "Failed to clear credential state: ${e.message}")
        }

        // STEP 7: Reset session state
        _currentUser.value = null
    }
}
