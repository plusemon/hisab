package com.plusemon.hisab.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.plusemon.hisab.data.local.AppDatabase
import com.plusemon.hisab.data.model.AccountType
import com.plusemon.hisab.data.model.Budget
import com.plusemon.hisab.data.model.Category
import com.plusemon.hisab.data.model.Contact
import com.plusemon.hisab.data.model.DebtType
import com.plusemon.hisab.data.model.Frequency
import com.plusemon.hisab.data.model.LoanDebt
import com.plusemon.hisab.data.model.LoanRepayment
import com.plusemon.hisab.data.model.RecurringRule
import com.plusemon.hisab.data.model.SavingsGoal
import com.plusemon.hisab.data.model.ShopCreditPayment
import com.plusemon.hisab.data.model.ShopCreditPurchase
import com.plusemon.hisab.data.model.TransactionRecord
import com.plusemon.hisab.data.model.AppSyncStatus
import com.plusemon.hisab.data.model.TransactionType
import com.plusemon.hisab.data.model.TransactionWithDetails
import com.plusemon.hisab.data.model.User
import com.plusemon.hisab.data.model.UserAccount
import com.plusemon.hisab.data.model.UserSettings
import com.plusemon.hisab.data.model.Vendor
import com.plusemon.hisab.data.model.YearMonth
import com.plusemon.hisab.data.model.UpdateInfo
import com.plusemon.hisab.data.repository.AuthRepository
import com.plusemon.hisab.data.repository.AuthResult
import com.plusemon.hisab.data.repository.CloudRestoreSummary
import com.plusemon.hisab.data.repository.FirestoreRepository
import com.plusemon.hisab.data.repository.FirestoreRepositoryImpl
import com.plusemon.hisab.data.repository.HisabRepository
import com.plusemon.hisab.data.repository.UpdateManager
import com.plusemon.hisab.data.repository.UpdateRepository
import com.plusemon.hisab.domain.util.CsvExporterImporter
import com.plusemon.hisab.domain.util.Formatters
import com.plusemon.hisab.domain.util.Localization
import com.plusemon.hisab.domain.util.UiMessage
import com.plusemon.hisab.domain.util.VersionUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.TimeoutCancellationException
import com.plusemon.hisab.ui.components.BlockingLoadingState

sealed class RestoreUiState {
    object Idle : RestoreUiState()
    data class Restoring(
        val step: String,
        val progress: Float,
        val stepKey: Localization.Key? = null
    ) : RestoreUiState()
    data class Completed(val summary: CloudRestoreSummary) : RestoreUiState()
    data class Error(
        val message: String,
        val messageKey: Localization.Key? = null,
        val detail: String? = null
    ) : RestoreUiState()
}

sealed class UpdateUiState {
    object Idle : UpdateUiState()
    object Checking : UpdateUiState()
    data class Available(val updateInfo: UpdateInfo, val isManual: Boolean) : UpdateUiState()
    data class UpToDate(val currentVersion: String) : UpdateUiState()
    data class Downloading(val updateInfo: UpdateInfo, val progress: Float, val isManual: Boolean = false) : UpdateUiState()
    data class Downloaded(val updateInfo: UpdateInfo, val isManual: Boolean = false) : UpdateUiState()
    data class PermissionNeeded(val updateInfo: UpdateInfo, val isManual: Boolean = false) : UpdateUiState()
}

data class CategorySpendProgress(
    val category: Category,
    val spentAmount: Double,
    val budgetLimit: Double?,
    val percentage: Float, // e.g. 0.75f = 75%
    val status: BudgetStatus // SAFE (<70%), WARNING (70-100%), EXCEEDED (>100%), NO_BUDGET
)

enum class BudgetStatus {
    SAFE, WARNING, EXCEEDED, NO_BUDGET
}

data class AccountWithBalance(
    val account: UserAccount,
    val balance: Double
)

data class PeriodReport(
    val totalIncome: Double,
    val totalExpense: Double,
    val netSavings: Double,
    val savingsRate: Float,
    val categoryBreakdown: List<Pair<Category, Double>>,
    val dailyBreakdown: List<Pair<String, Double>>,
    val transactionCount: Int
)

class HisabViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    val firestoreRepository: FirestoreRepository = FirestoreRepositoryImpl(application, db)
    val authRepository = AuthRepository(application, db, firestoreRepository)
    val hisabRepository = HisabRepository(db)
    val updateRepository = UpdateRepository()
    val updateManager = UpdateManager(application)

    private val _updateUiState = MutableStateFlow<UpdateUiState>(UpdateUiState.Idle)
    val updateUiState = _updateUiState.asStateFlow()

    private val _restoreUiState = MutableStateFlow<RestoreUiState>(RestoreUiState.Idle)
    val restoreUiState: StateFlow<RestoreUiState> = _restoreUiState.asStateFlow()

    fun dismissRestoreDialog() {
        _restoreUiState.value = RestoreUiState.Idle
    }

    private val _appSyncStatus = MutableStateFlow<AppSyncStatus>(AppSyncStatus.Synced())
    val appSyncStatus = _appSyncStatus.asStateFlow()

    private val _isNetworkConnected = MutableStateFlow(true)
    val isNetworkConnected: StateFlow<Boolean> = _isNetworkConnected.asStateFlow()

    fun markSaving() {
        _appSyncStatus.value = AppSyncStatus.Saving
    }

    fun markSaved() {
        _appSyncStatus.value = AppSyncStatus.Saved()
        viewModelScope.launch {
            kotlinx.coroutines.delay(800)
            if (_appSyncStatus.value is AppSyncStatus.Saved) {
                _appSyncStatus.value = AppSyncStatus.Synced()
            }
        }
    }

    val currentUser: StateFlow<User?> = authRepository.currentUser

    private val _isAuthInitializing = MutableStateFlow(true)
    val isAuthInitializing = _isAuthInitializing.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError = _authError.asStateFlow()

    private val _isAuthLoading = MutableStateFlow(false)
    val isAuthLoading = _isAuthLoading.asStateFlow()

    private val _blockingLoadingState = MutableStateFlow<BlockingLoadingState?>(null)
    val blockingLoadingState: StateFlow<BlockingLoadingState?> = _blockingLoadingState.asStateFlow()

    fun showBlockingLoading(title: String, message: String, isDanger: Boolean = false) {
        _blockingLoadingState.value = BlockingLoadingState(title = title, message = message, isDanger = isDanger)
    }

    fun hideBlockingLoading() {
        _blockingLoadingState.value = null
    }

    fun showMessage(key: Localization.Key, vararg args: Any, detail: String? = null) {
        viewModelScope.launch {
            _snackbarMessage.emit(UiMessage.Resource(key, args.toList(), detail))
        }
    }

    private suspend fun emitMessage(key: Localization.Key, vararg args: Any, detail: String? = null) {
        _snackbarMessage.emit(UiMessage.Resource(key, args.toList(), detail))
    }

    fun showToast(message: String) {
        viewModelScope.launch(Dispatchers.Main) {
            _snackbarMessage.emit(UiMessage.Text(message))
        }
    }

    suspend fun withBlockingLoading(
        title: String,
        message: String,
        isDanger: Boolean = false,
        timeoutMs: Long = 30000L,
        block: suspend () -> Unit
    ) {
        _blockingLoadingState.value = BlockingLoadingState(title = title, message = message, isDanger = isDanger)
        try {
            withTimeout(timeoutMs) {
                block()
            }
        } catch (e: TimeoutCancellationException) {
            val seconds = (timeoutMs / 1000).toInt()
            android.util.Log.w("HisabViewModel", "Blocking operation timed out after ${timeoutMs}ms")
            emitMessage(Localization.Key.MSG_OPERATION_TIMEOUT, seconds)
        } catch (e: Exception) {
            android.util.Log.e("HisabViewModel", "Error during blocking operation: ${e.message}", e)
            emitMessage(Localization.Key.MSG_GENERIC_ERROR, detail = e.localizedMessage)
        } finally {
            _blockingLoadingState.value = null
        }
    }

    private val appPrefs = application.getSharedPreferences("hisab_settings_prefs", android.content.Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(
        UserSettings(
            userId = "",
            language = appPrefs.getString("language", "bn") ?: "bn",
            numeralSystem = appPrefs.getString("numeral_system", "bn") ?: "bn",
            isDarkMode = appPrefs.getBoolean("is_dark_mode", false),
            useSystemTheme = appPrefs.getBoolean("use_system_theme", true)
        )
    )
    val settings = _settings.asStateFlow()

    private val _isAppLocked = MutableStateFlow(false)
    val isAppLocked = _isAppLocked.asStateFlow()

    private val _accountsWithBalances = MutableStateFlow<List<AccountWithBalance>>(emptyList())
    val accountsWithBalances = _accountsWithBalances.asStateFlow()

    private val _archivedAccountsWithBalances = MutableStateFlow<List<AccountWithBalance>>(emptyList())
    val archivedAccountsWithBalances = _archivedAccountsWithBalances.asStateFlow()

    private val _totalBalance = MutableStateFlow(0.0)
    val totalBalance = _totalBalance.asStateFlow()

    private val _transactions = MutableStateFlow<List<TransactionWithDetails>>(emptyList())
    val transactions = _transactions.asStateFlow()

    private val _categories = MutableStateFlow<List<Category>>(emptyList())
    val categories = _categories.asStateFlow()

    private val _budgets = MutableStateFlow<List<Budget>>(emptyList())
    val budgets = _budgets.asStateFlow()

    private val _categoryProgressList = MutableStateFlow<List<CategorySpendProgress>>(emptyList())
    val categoryProgressList = _categoryProgressList.asStateFlow()

    private val _overallBudgetProgress = MutableStateFlow<CategorySpendProgress?>(null)
    val overallBudgetProgress = _overallBudgetProgress.asStateFlow()

    private val _savingsGoals = MutableStateFlow<List<SavingsGoal>>(emptyList())
    val savingsGoals = _savingsGoals.asStateFlow()

    private val _contacts = MutableStateFlow<List<Contact>>(emptyList())
    val contacts = _contacts.asStateFlow()

    private val _loansDebts = MutableStateFlow<List<LoanDebt>>(emptyList())
    val loansDebts = _loansDebts.asStateFlow()

    private val _loanRepayments = MutableStateFlow<List<LoanRepayment>>(emptyList())
    val loanRepayments = _loanRepayments.asStateFlow()

    private val _vendors = MutableStateFlow<List<Vendor>>(emptyList())
    val vendors = _vendors.asStateFlow()

    private val _shopCreditPurchases = MutableStateFlow<List<ShopCreditPurchase>>(emptyList())
    val shopCreditPurchases = _shopCreditPurchases.asStateFlow()

    private val _shopCreditPayments = MutableStateFlow<List<ShopCreditPayment>>(emptyList())
    val shopCreditPayments = _shopCreditPayments.asStateFlow()

    private val _recurringRules = MutableStateFlow<List<RecurringRule>>(emptyList())
    val recurringRules = _recurringRules.asStateFlow()

    private val _insights = MutableStateFlow<List<String>>(emptyList())
    val insights = _insights.asStateFlow()

    private val _selectedMonth = MutableStateFlow(YearMonth.now())
    val selectedMonth: StateFlow<YearMonth> = _selectedMonth.asStateFlow()

    private val _selectedMonthIncome = MutableStateFlow(0.0)
    val selectedMonthIncome: StateFlow<Double> = _selectedMonthIncome.asStateFlow()

    private val _selectedMonthExpense = MutableStateFlow(0.0)
    val selectedMonthExpense: StateFlow<Double> = _selectedMonthExpense.asStateFlow()

    private val _selectedMonthNetFlow = MutableStateFlow(0.0)
    val selectedMonthNetFlow: StateFlow<Double> = _selectedMonthNetFlow.asStateFlow()

    private val _selectedMonthBalance = MutableStateFlow(0.0)
    val selectedMonthBalance: StateFlow<Double> = _selectedMonthBalance.asStateFlow()

    private var currentBudgetJob: Job? = null

    fun setSelectedMonth(yearMonth: YearMonth) {
        _selectedMonth.value = yearMonth
        val user = currentUser.value
        if (user != null) {
            refreshMonthlyData(user.id)
        }
    }

    fun selectPreviousMonth() {
        setSelectedMonth(_selectedMonth.value.minusMonths(1))
    }

    fun selectNextMonth() {
        setSelectedMonth(_selectedMonth.value.plusMonths(1))
    }

    fun selectCurrentMonth() {
        setSelectedMonth(YearMonth.now())
    }

    private val _snackbarMessage = MutableSharedFlow<UiMessage>(extraBufferCapacity = 16)
    val snackbarMessage: SharedFlow<UiMessage> = _snackbarMessage.asSharedFlow()

    private var deletedTransactionUndo: TransactionRecord? = null

    private var activeDataJobs = mutableListOf<Job>()

    init {
        viewModelScope.launch {
            authRepository.loadInitialUser()
            _isAuthInitializing.value = false
            authRepository.currentUser.collect { user ->
                cancelUserJobs()
                if (user != null) {
                    observeUserData(user.id)
                    checkAndTriggerCloudRestoreOrSeed(user.id)
                } else {
                    resetUserData()
                }
            }
        }
        // Check for app updates silently on startup
        checkForUpdates(isManual = false)
        startNetworkMonitoring()
    }

    private fun startNetworkMonitoring() {
        val application = getApplication<Application>()
        val connectivityManager = application.getSystemService(android.content.Context.CONNECTIVITY_SERVICE) as? android.net.ConnectivityManager
        if (connectivityManager == null) return

        val initialCapabilities = connectivityManager.activeNetwork?.let { connectivityManager.getNetworkCapabilities(it) }
        val initialConnected = initialCapabilities?.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET) == true &&
                initialCapabilities.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        _isNetworkConnected.value = initialConnected

        val request = android.net.NetworkRequest.Builder()
            .addCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        val callback = object : android.net.ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: android.net.Network) {
                val wasConnected = _isNetworkConnected.value
                _isNetworkConnected.value = true
                if (!wasConnected) {
                    currentUser.value?.id?.let { uid ->
                        if (AuthRepository.isDemoUserId(uid)) return@let
                        viewModelScope.launch {
                            val txCount = withContext(Dispatchers.IO) { db.transactionDao().getAllTransactionsList(uid).size }
                            if (txCount == 0 && _restoreUiState.value is RestoreUiState.Idle) {
                                checkAndTriggerCloudRestoreOrSeed(uid)
                            } else {
                                syncWithFirestore(uid)
                            }
                        }
                    }
                }
            }

            override fun onLost(network: android.net.Network) {
                _isNetworkConnected.value = false
            }

            override fun onCapabilitiesChanged(network: android.net.Network, networkCapabilities: android.net.NetworkCapabilities) {
                val hasInternet = networkCapabilities.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                        networkCapabilities.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_VALIDATED)
                _isNetworkConnected.value = hasInternet
            }
        }

        try {
            connectivityManager.registerNetworkCallback(request, callback)
        } catch (e: Exception) {
            // Safe fallback
        }
    }

    private suspend fun processAndSyncRecurringTransactions(userId: String) {
        val result = hisabRepository.processRecurringTransactions(userId)
        for (tx in result.generatedTransactions) {
            try {
                firestoreRepository.saveTransaction(userId, tx)
            } catch (e: Exception) {
                android.util.Log.w("HisabViewModel", "Firestore save recurring tx ${tx.id} error: ${e.message}")
            }
        }
        for (rule in result.updatedRules) {
            try {
                firestoreRepository.saveRecurringRule(userId, rule)
            } catch (e: Exception) {
                android.util.Log.w("HisabViewModel", "Firestore update recurring rule ${rule.id} error: ${e.message}")
            }
        }
    }

    private suspend fun syncWithFirestoreSuspending(userId: String) {
        if (AuthRepository.isDemoUserId(userId)) {
            _appSyncStatus.value = AppSyncStatus.Synced()
            return
        }
        _appSyncStatus.value = AppSyncStatus.Syncing
        try {
            kotlinx.coroutines.withTimeout(25000L) {
                firestoreRepository.syncAllWithRoom(userId)
            }
            authRepository.ensureUserDataSeeded(userId, syncToCloudIfSeeded = false)
            refreshMonthlyData(userId)
        } catch (e: Exception) {
            android.util.Log.w("HisabViewModel", "Background sync with Firestore finished: ${e.message}")
        } finally {
            _appSyncStatus.value = AppSyncStatus.Synced()
        }
    }

    private fun syncWithFirestore(userId: String) {
        if (AuthRepository.isDemoUserId(userId)) return
        viewModelScope.launch {
            syncWithFirestoreSuspending(userId)
            processAndSyncRecurringTransactions(userId)
        }
    }

    fun triggerManualSync() {
        val user = currentUser.value ?: return
        if (AuthRepository.isDemoUserId(user.id)) {
            viewModelScope.launch {
                _appSyncStatus.value = AppSyncStatus.Synced()
                emitMessage(Localization.Key.MSG_DEMO_SYNC_DISABLED)
            }
            return
        }
        viewModelScope.launch {
            _appSyncStatus.value = AppSyncStatus.Syncing
            emitMessage(Localization.Key.MSG_SYNC_STARTED)
            try {
                val result = kotlinx.coroutines.withTimeout(30000L) {
                    firestoreRepository.syncAllWithRoom(user.id)
                }
                authRepository.ensureUserDataSeeded(user.id, syncToCloudIfSeeded = false)
                processAndSyncRecurringTransactions(user.id)
                refreshMonthlyData(user.id)
                if (result.isSuccess) {
                    val count = result.getOrNull() ?: 0
                    emitMessage(Localization.Key.MSG_SYNC_COMPLETE, count)
                } else {
                    emitMessage(Localization.Key.MSG_SYNC_OFFLINE)
                }
            } catch (e: Exception) {
                emitMessage(Localization.Key.MSG_SYNC_FINISHED_OFFLINE)
            } finally {
                _appSyncStatus.value = AppSyncStatus.Synced()
            }
        }
    }

    private fun checkAndTriggerCloudRestoreOrSeed(userId: String) {
        viewModelScope.launch {
            if (AuthRepository.isDemoUserId(userId)) {
                authRepository.ensureDemoSampleDataSeeded(userId)
                refreshMonthlyData(userId)
                _appSyncStatus.value = AppSyncStatus.Synced()
                return@launch
            }
            val localAccounts = withContext(Dispatchers.IO) { db.accountDao().getAllAccountsList(userId) }
            val localTxCount = withContext(Dispatchers.IO) { db.transactionDao().getAllTransactionsList(userId).size }
            val localDebtCount = withContext(Dispatchers.IO) { db.loanDebtDao().getAllDebtsList(userId).size }
            val localPurchaseCount = withContext(Dispatchers.IO) { db.shopCreditPurchaseDao().getAllPurchasesList(userId).size }

            val hasOnlyZeroBalanceAccounts = localAccounts.isEmpty() || localAccounts.all { it.startingBalance == 0.0 }
            val isLocalDataEmpty = localTxCount == 0 && localDebtCount == 0 && localPurchaseCount == 0 && hasOnlyZeroBalanceAccounts

            if (isLocalDataEmpty) {
                // Local database has no transactions/debts/purchases and no non-zero starting balances
                val checkResult = firestoreRepository.checkHasCloudData(userId)
                if (checkResult.isSuccess) {
                    val hasCloud = checkResult.getOrDefault(false)
                    if (hasCloud) {
                        // Cloud data exists! Launch automatic restoration
                        triggerRestoreFromCloud(userId, isManual = false)
                    } else {
                        // Truly brand new user confirmed with no existing cloud records:
                        authRepository.ensureUserDataSeeded(userId, syncToCloudIfSeeded = true)
                        processAndSyncRecurringTransactions(userId)
                    }
                } else {
                    // Cloud check failed (e.g. offline or network error).
                    // Seed local-only default accounts/categories (syncToCloudIfSeeded = false) so UI isn't blank,
                    // while protecting cloud backup from being overwritten!
                    android.util.Log.w("HisabViewModel", "checkHasCloudData failed due to network/offline. Seeding local-only defaults without cloud upload.")
                    authRepository.ensureUserDataSeeded(userId, syncToCloudIfSeeded = false)
                    emitMessage(Localization.Key.MSG_NO_INTERNET_SYNC)
                }
            } else {
                // Normal app start with existing local records:
                authRepository.ensureUserDataSeeded(userId, syncToCloudIfSeeded = false)
                syncWithFirestoreSuspending(userId)
                processAndSyncRecurringTransactions(userId)
            }
        }
    }

    private fun mapRestoreStepKey(step: String): Localization.Key? {
        return when (step) {
            "Restoring accounts and balances..." -> Localization.Key.MSG_RESTORE_ACCOUNTS
            "Restoring categories..." -> Localization.Key.MSG_RESTORE_CATEGORIES
            "Restoring transactions..." -> Localization.Key.MSG_RESTORE_TRANSACTIONS
            "Restoring budgets and savings goals..." -> Localization.Key.MSG_RESTORE_BUDGETS_GOALS
            "Restoring loans, debts and shops..." -> Localization.Key.MSG_RESTORE_DEBTS_SHOPS
            "Applying settings and preferences..." -> Localization.Key.MSG_RESTORE_SETTINGS
            "Restoration complete!" -> Localization.Key.MSG_RESTORE_COMPLETE
            else -> null
        }
    }

    fun triggerRestoreFromCloud(targetUserId: String? = null, isManual: Boolean = true) {
        val uid = targetUserId ?: currentUser.value?.id ?: return
        if (AuthRepository.isDemoUserId(uid)) {
            viewModelScope.launch {
                emitMessage(Localization.Key.MSG_DEMO_SYNC_DISABLED)
            }
            return
        }
        viewModelScope.launch {
            val isBn = _settings.value.language == "bn"
            _restoreUiState.value = RestoreUiState.Restoring(
                step = Localization.getString(Localization.Key.MSG_RESTORE_SEARCHING, isBn),
                progress = 0.08f,
                stepKey = Localization.Key.MSG_RESTORE_SEARCHING
            )
            try {
                val result = firestoreRepository.restoreCloudUserData(uid) { step, progress ->
                    val currentIsBn = _settings.value.language == "bn"
                    val key = mapRestoreStepKey(step)
                    _restoreUiState.value = RestoreUiState.Restoring(
                        step = key?.let { Localization.getString(it, currentIsBn) } ?: step,
                        progress = progress,
                        stepKey = key
                    )
                }
                if (result.isSuccess) {
                    val summary = result.getOrNull() ?: CloudRestoreSummary()
                    // Ensure at least local accounts/categories exist after restore
                    authRepository.ensureUserDataSeeded(uid, syncToCloudIfSeeded = false)
                    if (summary.totalRecords > 0 || summary.hasCloudData || summary.settingsRestored) {
                        _restoreUiState.value = RestoreUiState.Completed(summary)
                        refreshMonthlyData(uid)
                        processAndSyncRecurringTransactions(uid)
                    } else if (isManual) {
                        _restoreUiState.value = RestoreUiState.Error(
                            message = Localization.getString(Localization.Key.MSG_RESTORE_NOT_FOUND, _settings.value.language == "bn"),
                            messageKey = Localization.Key.MSG_RESTORE_NOT_FOUND
                        )
                    } else {
                        // In auto-mode with verified empty cloud: seed starter accounts
                        authRepository.ensureUserDataSeeded(uid, syncToCloudIfSeeded = true)
                        _restoreUiState.value = RestoreUiState.Idle
                    }
                } else {
                    val errorDetail = result.exceptionOrNull()?.localizedMessage
                    authRepository.ensureUserDataSeeded(uid, syncToCloudIfSeeded = false)
                    if (isManual) {
                        val currentIsBn = _settings.value.language == "bn"
                        val base = Localization.getString(Localization.Key.MSG_RESTORE_FAILED, currentIsBn)
                        _restoreUiState.value = RestoreUiState.Error(
                            message = if (!errorDetail.isNullOrBlank()) "$base: $errorDetail" else base,
                            messageKey = Localization.Key.MSG_RESTORE_FAILED,
                            detail = errorDetail
                        )
                    } else {
                        android.util.Log.w("HisabViewModel", "Automatic restore failed: $errorDetail. Seeded local-only defaults.")
                        _restoreUiState.value = RestoreUiState.Idle
                        emitMessage(Localization.Key.MSG_CLOUD_DOWNLOAD_OFFLINE)
                    }
                }
            } catch (e: Exception) {
                authRepository.ensureUserDataSeeded(uid, syncToCloudIfSeeded = false)
                if (isManual) {
                    val currentIsBn = _settings.value.language == "bn"
                    val detail = e.localizedMessage
                    val base = Localization.getString(Localization.Key.MSG_RESTORE_FAILED, currentIsBn)
                    _restoreUiState.value = RestoreUiState.Error(
                        message = if (!detail.isNullOrBlank()) "$base: $detail" else base,
                        messageKey = Localization.Key.MSG_RESTORE_FAILED,
                        detail = detail
                    )
                } else {
                    android.util.Log.w("HisabViewModel", "Automatic restoration exception: ${e.message}.")
                    _restoreUiState.value = RestoreUiState.Idle
                }
            }
        }
    }

    fun ensureDefaultData() {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            authRepository.ensureUserDataSeeded(user.id, syncToCloudIfSeeded = false)
        }
    }

    private fun cancelUserJobs() {
        currentBudgetJob?.cancel()
        currentBudgetJob = null
        activeDataJobs.forEach { it.cancel() }
        activeDataJobs.clear()
    }

    private fun resetUserData() {
        val savedLang = appPrefs.getString("language", "bn") ?: "bn"
        val savedNumeral = appPrefs.getString("numeral_system", "bn") ?: "bn"
        val savedDark = appPrefs.getBoolean("is_dark_mode", false)
        val savedSystemTheme = appPrefs.getBoolean("use_system_theme", true)
        _settings.value = UserSettings(
            userId = "",
            language = savedLang,
            numeralSystem = savedNumeral,
            isDarkMode = savedDark,
            useSystemTheme = savedSystemTheme
        )
        _isAppLocked.value = false
        _accountsWithBalances.value = emptyList()
        _archivedAccountsWithBalances.value = emptyList()
        _totalBalance.value = 0.0
        _transactions.value = emptyList()
        _categories.value = emptyList()
        _budgets.value = emptyList()
        _savingsGoals.value = emptyList()
        _contacts.value = emptyList()
        _loansDebts.value = emptyList()
        _loanRepayments.value = emptyList()
        _vendors.value = emptyList()
        _shopCreditPurchases.value = emptyList()
        _shopCreditPayments.value = emptyList()
        _recurringRules.value = emptyList()
        _insights.value = emptyList()
        _selectedMonth.value = YearMonth.now()
        _selectedMonthIncome.value = 0.0
        _selectedMonthExpense.value = 0.0
        _selectedMonthNetFlow.value = 0.0
        _selectedMonthBalance.value = 0.0
    }

    private fun observeUserData(userId: String) {
        val currentMonthYear = Formatters.getCurrentMonthYear()

        // 1. Settings Flow
        val settingsJob = viewModelScope.launch {
            hisabRepository.getUserSettings(userId).collect { userSettings ->
                if (userSettings != null) {
                    val savedLang = appPrefs.getString("language", userSettings.language) ?: userSettings.language
                    val savedNumeral = appPrefs.getString("numeral_system", userSettings.numeralSystem) ?: userSettings.numeralSystem
                    val savedDark = appPrefs.getBoolean("is_dark_mode", userSettings.isDarkMode)
                    val savedSystemTheme = appPrefs.getBoolean("use_system_theme", userSettings.useSystemTheme)
                    val activeSettings = if (userSettings.language != savedLang ||
                        userSettings.numeralSystem != savedNumeral ||
                        userSettings.isDarkMode != savedDark ||
                        userSettings.useSystemTheme != savedSystemTheme
                    ) {
                        val synced = userSettings.copy(
                            language = savedLang,
                            numeralSystem = savedNumeral,
                            isDarkMode = savedDark,
                            useSystemTheme = savedSystemTheme
                        )
                        hisabRepository.updateSettings(synced)
                        synced
                    } else {
                        userSettings
                    }
                    _settings.value = activeSettings
                    if (activeSettings.pinEnabled && activeSettings.pinCode.isNotBlank()) {
                        _isAppLocked.value = true
                    }
                }
            }
        }
        activeDataJobs.add(settingsJob)

        // 2. Accounts & Live Balances (Unified Single Source of Truth)
        val accountsJob = viewModelScope.launch {
            combine(
                hisabRepository.getAllAccounts(userId),
                hisabRepository.calculateAccountBalances(userId)
            ) { accounts, balanceMap ->
                val activeAccounts = accounts.filter { !it.isArchived }
                val archivedAccounts = accounts.filter { it.isArchived }
                val mappedActive = activeAccounts.map { acc ->
                    AccountWithBalance(
                        account = acc,
                        balance = balanceMap[acc.id] ?: acc.startingBalance
                    )
                }
                val mappedArchived = archivedAccounts.map { acc ->
                    AccountWithBalance(
                        account = acc,
                        balance = balanceMap[acc.id] ?: acc.startingBalance
                    )
                }
                val total = mappedActive.sumOf { it.balance }
                Triple(mappedActive, mappedArchived, total)
            }.collect { (activeList, archivedList, total) ->
                _accountsWithBalances.value = activeList
                _archivedAccountsWithBalances.value = archivedList
                _totalBalance.value = total
                if (_selectedMonth.value.isCurrent()) {
                    _selectedMonthBalance.value = total
                }
            }
        }
        activeDataJobs.add(accountsJob)

        // 3. Transactions Flow
        val txJob = viewModelScope.launch {
            hisabRepository.getTransactionsWithDetails(userId).collect { txList ->
                _transactions.value = txList
                refreshMonthlyData(userId)
            }
        }
        activeDataJobs.add(txJob)

        // 4. Categories Flow
        val catJob = viewModelScope.launch {
            hisabRepository.getActiveCategories(userId).collect { catList ->
                _categories.value = catList
                refreshMonthlyData(userId)
            }
        }
        activeDataJobs.add(catJob)

        // 6. Savings Goals Flow
        val goalsJob = viewModelScope.launch {
            hisabRepository.getSavingsGoals(userId).collect { gList ->
                _savingsGoals.value = gList
            }
        }
        activeDataJobs.add(goalsJob)

        // 7. Loans & Debts Flow
        val debtsJob = viewModelScope.launch {
            hisabRepository.getLoansAndDebts(userId).collect { dList ->
                _loansDebts.value = dList
            }
        }
        activeDataJobs.add(debtsJob)

        // 7b. Contacts Flow
        val contactsJob = viewModelScope.launch {
            hisabRepository.getContacts(userId).collect { cList ->
                _contacts.value = cList
            }
        }
        activeDataJobs.add(contactsJob)

        // 7c. Loan Repayments Flow
        val repaymentsJob = viewModelScope.launch {
            hisabRepository.getLoanRepayments(userId).collect { rList ->
                _loanRepayments.value = rList
            }
        }
        activeDataJobs.add(repaymentsJob)

        // 7d. Vendors Flow
        val vendorsJob = viewModelScope.launch {
            hisabRepository.getVendors(userId).collect { vList ->
                _vendors.value = vList
            }
        }
        activeDataJobs.add(vendorsJob)

        // 7e. Shop Credit Purchases Flow
        val creditPurchasesJob = viewModelScope.launch {
            hisabRepository.getShopCreditPurchases(userId).collect { pList ->
                _shopCreditPurchases.value = pList
            }
        }
        activeDataJobs.add(creditPurchasesJob)

        // 7f. Shop Credit Payments Flow
        val creditPaymentsJob = viewModelScope.launch {
            hisabRepository.getShopCreditPayments(userId).collect { payList ->
                _shopCreditPayments.value = payList
            }
        }
        activeDataJobs.add(creditPaymentsJob)

        // 8. Recurring Rules Flow
        val recurringJob = viewModelScope.launch {
            hisabRepository.getRecurringRules(userId).collect { rList ->
                _recurringRules.value = rList
            }
        }
        activeDataJobs.add(recurringJob)
    }

    private fun refreshMonthlyData(userId: String) {
        val yearMonth = _selectedMonth.value
        val monthYearStr = yearMonth.toMonthYearString()
        val (monthStart, monthEnd) = Formatters.getStartAndEndOfMonth(monthYearStr)

        val txList = _transactions.value
        val monthTransactions = txList.filter {
            it.transaction.dateTimestamp in monthStart..monthEnd
        }

        val income = monthTransactions
            .filter { it.transaction.type == TransactionType.INCOME }
            .sumOf { it.transaction.amount }
        val expense = monthTransactions
            .filter { it.transaction.type == TransactionType.EXPENSE }
            .sumOf { it.transaction.amount }
        val netFlow = income - expense

        _selectedMonthIncome.value = income
        _selectedMonthExpense.value = expense
        _selectedMonthNetFlow.value = netFlow

        // Recalculate Total Balance / Net flow for the selected month:
        if (yearMonth.isCurrent()) {
            _selectedMonthBalance.value = _totalBalance.value
        } else if (monthTransactions.isEmpty()) {
            _selectedMonthBalance.value = 0.0
        } else {
            _selectedMonthBalance.value = netFlow
        }

        currentBudgetJob?.cancel()
        currentBudgetJob = viewModelScope.launch {
            hisabRepository.getBudgetsForMonth(userId, monthYearStr).collect { bList ->
                _budgets.value = bList
                calculateBudgetsAndInsights(userId, txList, monthYearStr)
            }
        }
    }

    private fun calculateBudgetsAndInsights(
        userId: String,
        txList: List<TransactionWithDetails>,
        monthYear: String
    ) {
        val (monthStart, monthEnd) = Formatters.getStartAndEndOfMonth(monthYear)
        val monthExpenses = txList.filter {
            it.transaction.type == TransactionType.EXPENSE &&
                    it.transaction.dateTimestamp in monthStart..monthEnd
        }

        val spentByCategory = monthExpenses
            .filter { it.transaction.categoryId != null }
            .groupBy { it.transaction.categoryId!! }
            .mapValues { entry -> entry.value.sumOf { it.transaction.amount } }

        val totalMonthExpense = monthExpenses.sumOf { it.transaction.amount }
        val budgetMap = _budgets.value.associateBy { it.categoryId }

        val progressList = _categories.value.filter { it.type == TransactionType.EXPENSE }.map { cat ->
            val spent = spentByCategory[cat.id] ?: 0.0
            val budget = budgetMap[cat.id]
            val limit = budget?.limitAmount
            val percentage = if (limit != null && limit > 0) (spent / limit).toFloat() else 0f
            val status = when {
                limit == null -> BudgetStatus.NO_BUDGET
                spent > limit -> BudgetStatus.EXCEEDED
                spent >= limit * 0.70 -> BudgetStatus.WARNING
                else -> BudgetStatus.SAFE
            }
            CategorySpendProgress(
                category = cat,
                spentAmount = spent,
                budgetLimit = limit,
                percentage = percentage,
                status = status
            )
        }
        _categoryProgressList.value = progressList

        val overallBudget = budgetMap[null]
        if (overallBudget != null) {
            val limit = overallBudget.limitAmount
            val percentage = if (limit > 0) (totalMonthExpense / limit).toFloat() else 0f
            val status = when {
                totalMonthExpense > limit -> BudgetStatus.EXCEEDED
                totalMonthExpense >= limit * 0.70 -> BudgetStatus.WARNING
                else -> BudgetStatus.SAFE
            }
            _overallBudgetProgress.value = CategorySpendProgress(
                category = Category(userId = userId, nameBn = "মোট বাজেট", nameEn = "Overall Budget", type = TransactionType.EXPENSE, iconName = "pie_chart", colorHex = "#0F766E"),
                spentAmount = totalMonthExpense,
                budgetLimit = limit,
                percentage = percentage,
                status = status
            )
        } else {
            _overallBudgetProgress.value = null
        }

        // Generate dynamic insights
        generateSmartInsights(txList, spentByCategory, totalMonthExpense, monthYear)
    }

    private fun generateSmartInsights(
        txList: List<TransactionWithDetails>,
        currentMonthSpentByCat: Map<Long, Double>,
        currentMonthTotalExpense: Double,
        monthYear: String
    ) {
        val isBn = _settings.value.language == "bn"
        val currSymbol = _settings.value.currencySymbol
        val useBnDigits = false
        val insightList = mutableListOf<String>()

        val isCurrentMonth = monthYear == Formatters.getCurrentMonthYear()
        val formattedMonthName = Formatters.formatMonthYear(monthYear, isBn)

        // Find top expense category
        val topCategoryEntry = currentMonthSpentByCat.maxByOrNull { it.value }
        if (topCategoryEntry != null && topCategoryEntry.value > 0) {
            val topCat = _categories.value.firstOrNull { it.id == topCategoryEntry.key }
            if (topCat != null) {
                val catName = topCat.localizedName(isBn)
                val formattedAmount = Formatters.formatAmount(topCategoryEntry.value, currSymbol, useBnDigits)
                if (isBn) {
                    if (isCurrentMonth) {
                        insightList.add("চলতি মাসে আপনার সর্বোচ্চ খরচ হয়েছে '$catName' খাতে ($formattedAmount)।")
                    } else {
                        insightList.add("$formattedMonthName মাসে আপনার সর্বোচ্চ খরচ হয়েছিল '$catName' খাতে ($formattedAmount)।")
                    }
                } else {
                    if (isCurrentMonth) {
                        insightList.add("Your highest expense this month was on '$catName' ($formattedAmount).")
                    } else {
                        insightList.add("Your highest expense in $formattedMonthName was on '$catName' ($formattedAmount).")
                    }
                }
            }
        }

        // Compare with prior month
        val ym = YearMonth.fromString(monthYear)
        val priorMonthStr = ym.minusMonths(1).toMonthYearString()
        val (priorStart, priorEnd) = Formatters.getStartAndEndOfMonth(priorMonthStr)
        val priorMonthExpenses = txList.filter {
            it.transaction.type == TransactionType.EXPENSE &&
                    it.transaction.dateTimestamp in priorStart..priorEnd
        }.sumOf { it.transaction.amount }

        if (priorMonthExpenses > 0 && currentMonthTotalExpense > 0) {
            val diffPercent = ((currentMonthTotalExpense - priorMonthExpenses) / priorMonthExpenses * 100).toInt()
            if (diffPercent < 0) {
                val absDiff = Math.abs(diffPercent)
                if (isBn) {
                    insightList.add("অভিনন্দন! আগের মাসের তুলনায় আপনার খরচ ${Formatters.toBanglaDigits(absDiff.toString())}% কমেছে।")
                } else {
                    insightList.add("Great job! Expenses were $absDiff% lower compared to the previous month.")
                }
            } else if (diffPercent > 10) {
                if (isBn) {
                    insightList.add("সতর্কতা: আগের মাসের তুলনায় খরচ ${Formatters.toBanglaDigits(diffPercent.toString())}% বৃদ্ধি পেয়েছে।")
                } else {
                    insightList.add("Notice: Expenses were $diffPercent% higher than the previous month.")
                }
            }
        }

        // Check budget warning
        val exceededCount = _categoryProgressList.value.count { it.status == BudgetStatus.EXCEEDED }
        if (exceededCount > 0) {
            if (isBn) {
                insightList.add("সতর্কতা: ${Formatters.toBanglaDigits(exceededCount.toString())}টি ক্যাটাগরির বাজেট সীমা পার হয়েছে!")
            } else {
                insightList.add("Warning: $exceededCount categories have exceeded their budget limits!")
            }
        }

        // Graceful empty state when no expenses or no transactions
        if (insightList.isEmpty()) {
            val (monthStart, monthEnd) = Formatters.getStartAndEndOfMonth(monthYear)
            val monthTransactions = txList.filter { it.transaction.dateTimestamp in monthStart..monthEnd }
            if (monthTransactions.isEmpty()) {
                if (isBn) {
                    insightList.add("$formattedMonthName মাসে কোনো লেনদেন রেকর্ড করা হয়নি।")
                } else {
                    insightList.add("No transactions recorded for $formattedMonthName.")
                }
            } else {
                val totalIncome = monthTransactions.filter { it.transaction.type == TransactionType.INCOME }.sumOf { it.transaction.amount }
                if (totalIncome > 0 && currentMonthTotalExpense == 0.0) {
                    val formattedIncome = Formatters.formatAmount(totalIncome, currSymbol, useBnDigits)
                    if (isBn) {
                        insightList.add("$formattedMonthName মাসে মোট আয় হয়েছে $formattedIncome এবং কোনো খরচ হয়নি।")
                    } else {
                        insightList.add("Total income for $formattedMonthName was $formattedIncome with zero expenses.")
                    }
                }
            }
        }

        _insights.value = insightList
    }

    // -------------------------------------------------------------
    // AUTH ACTIONS
    // -------------------------------------------------------------

    fun signInWithGoogle(uid: String? = null, email: String, name: String, photoUrl: String? = null) {
        val isBn = _settings.value.language == "bn"
        viewModelScope.launch {
            withBlockingLoading(
                title = if (isBn) "গুগল সাইন ইন" else "Google Sign-In",
                message = if (isBn) "অ্যাকাউন্ট যাচাই ও তথ্য প্রস্তুত করা হচ্ছে..." else "Verifying account credentials and loading data...",
                isDanger = false,
                timeoutMs = 30000L
            ) {
                _isAuthLoading.value = true
                _authError.value = null
                when (val result = authRepository.signInWithGoogle(uid, email, name, photoUrl)) {
                    is AuthResult.Success -> {
                        _isAuthLoading.value = false
                    }
                    is AuthResult.Error -> {
                        _isAuthLoading.value = false
                        val currentIsBn = _settings.value.language == "bn"
                        _authError.value = if (result.message == AuthRepository.ERROR_GOOGLE_SIGN_IN_FAILED || result.message.isBlank()) {
                            Localization.getString(Localization.Key.MSG_GOOGLE_SIGN_IN_FAILED, currentIsBn)
                        } else {
                            result.message
                        }
                    }
                }
            }
        }
    }

    fun signInAsDemoUser() {
        if (!com.plusemon.hisab.BuildConfig.DEBUG) return
        val isBn = _settings.value.language == "bn"
        viewModelScope.launch {
            withBlockingLoading(
                title = if (isBn) "ডেমো সেশন চালু হচ্ছে" else "Starting Demo Session",
                message = if (isBn) "লোকাল ডেমো ডাটাবেস প্রস্তুত করা হচ্ছে..." else "Preparing local demo database...",
                isDanger = false,
                timeoutMs = 15000L
            ) {
                _isAuthLoading.value = true
                _authError.value = null
                when (val result = authRepository.signInAsDemoUser()) {
                    is AuthResult.Success -> {
                        _isAuthLoading.value = false
                        emitMessage(Localization.Key.MSG_DEMO_MODE_ACTIVE)
                    }
                    is AuthResult.Error -> {
                        _isAuthLoading.value = false
                        _authError.value = result.message
                    }
                }
            }
        }
    }

    fun handleGoogleSignInFailure(e: Throwable) {
        _isAuthLoading.value = false
        _blockingLoadingState.value = null
        val apiException = findApiException(e)
        val statusCode = apiException?.statusCode ?: extractStatusCodeFromException(e)

        val isNoCredential = e is androidx.credentials.exceptions.NoCredentialException ||
                e.message?.contains("No credentials available", ignoreCase = true) == true ||
                e.cause?.message?.contains("No credentials available", ignoreCase = true) == true

        val isCancellation = e is androidx.credentials.exceptions.GetCredentialCancellationException ||
                statusCode == 16 || statusCode == 12501 ||
                e.message?.contains("cancel", ignoreCase = true) == true

        if (isCancellation || isNoCredential) {
            android.util.Log.i(
                "GoogleSignIn",
                if (isCancellation) "Google Sign-In was cancelled by the user."
                else "No Google account found on device. Guiding user to device account settings."
            )
        } else {
            android.util.Log.w(
                "GoogleSignIn",
                "Google Sign-In failed! Status code: $statusCode, Message: ${apiException?.message ?: e.message}"
            )
        }

        if (isCancellation) {
            _authError.value = null
            return
        }

        val isBn = _settings.value.language == "bn"
        val errorMessage = when {
            // No credentials on device (e.g. fresh emulator or device without Google accounts)
            isNoCredential -> {
                if (isBn) {
                    "এই ডিভাইসে কোনো গুগল অ্যাকাউন্ট যোগ করা নেই। অনুগ্রহ করে ডিভাইসের সেটিংসে গুগল অ্যাকাউন্ট যোগ করে পুনরায় চেষ্টা করুন।"
                } else {
                    "No Google account found on this device. Please add a Google account in your device Settings and try again."
                }
            }
            // DEVELOPER_ERROR / Configuration issue (Status code 10 or SHA-1 / package name mismatch)
            statusCode == 10 ||
                    e is androidx.credentials.exceptions.GetCredentialProviderConfigurationException ||
                    e.message?.contains("DEVELOPER_ERROR", ignoreCase = true) == true ||
                    e.message?.contains("10:", ignoreCase = true) == true ||
                    e.cause?.message?.contains("DEVELOPER_ERROR", ignoreCase = true) == true -> {
                if (isBn) {
                    "কনফিগারেশন সমস্যা (DEVELOPER_ERROR - Status Code 10)। গুগল ক্লায়েন্ট আইডি বা ফিঙ্গারপ্রিন্ট যাচাই করুন।"
                } else {
                    "Configuration issue (DEVELOPER_ERROR - Status Code 10). Please contact support to verify SHA-1 fingerprint registration and client ID configuration."
                }
            }
            // Network error (Status code 7)
            statusCode == 7 ||
                    e.message?.contains("NETWORK_ERROR", ignoreCase = true) == true ||
                    e.message?.contains("network", ignoreCase = true) == true ||
                    e is java.net.UnknownHostException || e is java.io.IOException -> {
                if (isBn) {
                    "ইন্টারনেট সংযোগে সমস্যা হয়েছে। অনুগ্রহ করে ইন্টারনেট সংযোগ পরীক্ষা করে পুনরায় চেষ্টা করুন।"
                } else {
                    "Network error during Google Sign-In. Please check your internet connection and try again."
                }
            }
            else -> {
                val codeString = if (statusCode != null) " (Status Code $statusCode)" else ""
                if (isBn) {
                    "গুগল সাইন-ইন সম্পন্ন করা যায়নি$codeString: ${apiException?.message ?: e.localizedMessage ?: "অজানা ত্রুটি"}"
                } else {
                    "Google Sign-In failed$codeString: ${apiException?.message ?: e.localizedMessage ?: "Unknown error"}"
                }
            }
        }

        _authError.value = errorMessage
    }

    private fun findApiException(e: Throwable?): com.google.android.gms.common.api.ApiException? {
        var current = e
        while (current != null) {
            if (current is com.google.android.gms.common.api.ApiException) {
                return current
            }
            current = current.cause
        }
        return null
    }

    private fun extractStatusCodeFromException(e: Throwable?): Int? {
        var current = e
        while (current != null) {
            val msg = current.message ?: ""
            val regex = Regex("""\b(status\s*code|status):\s*(\d+)""", RegexOption.IGNORE_CASE)
            val match = regex.find(msg)
            if (match != null) {
                return match.groupValues[2].toIntOrNull()
            }
            current = current.cause
        }
        return null
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun signOut() {
        val isBn = _settings.value.language == "bn"
        viewModelScope.launch {
            withBlockingLoading(
                title = if (isBn) "সাইন আউট" else "Signing Out",
                message = if (isBn) "অ্যাকাউন্ট সেশন সুরক্ষিতভাবে শেষ করা হচ্ছে..." else "Securing your session and signing out...",
                isDanger = true,
                timeoutMs = 30000L
            ) {
                authRepository.signOut()
            }
        }
    }

    fun deleteAccount() {
        val user = currentUser.value ?: return
        val isDemo = AuthRepository.isDemoUser(user)
        val isBn = _settings.value.language == "bn"
        viewModelScope.launch {
            withBlockingLoading(
                title = if (isBn) "অ্যাকাউন্ট ও ডেটা ডিলিট" else "Deleting Account & Data",
                message = if (isDemo) {
                    if (isBn) "লোকাল ডেমো হিসাব মুছে ফেলা হচ্ছে..." else "Deleting local demo account and data..."
                } else {
                    if (isBn)
                        "প্রথমে সমস্ত ক্লাউড ও স্থানীয় হিসাব মুছে ফেলা হচ্ছে..."
                    else
                        "First deleting all cloud and local transaction data..."
                },
                isDanger = true,
                timeoutMs = 35000L
            ) {
                // Delete all data first, confirm completion, then delete account
                authRepository.deleteAccountAndData(user.id) { stage ->
                    when (stage) {
                        "account_deleting", "data_deleted_confirmed" -> {
                            _blockingLoadingState.value = BlockingLoadingState(
                                title = if (isBn) "অ্যাকাউন্ট ডিলিট" else "Deleting Account",
                                message = if (isBn)
                                    "ডাটা সফলভাবে মুছে ফেলা হয়েছে, এখন অ্যাকাউন্ট ডিলিট করা হচ্ছে..."
                                else
                                    "Data confirmed wiped, now deleting account...",
                                isDanger = true
                            )
                        }
                    }
                }
                resetUserData()
                emitMessage(Localization.Key.MSG_ACCOUNT_AND_DATA_DELETED)
            }
        }
    }

    // -------------------------------------------------------------
    // TRANSACTIONS ACTIONS
    // -------------------------------------------------------------

    fun addTransaction(
        accountId: Long,
        categoryId: Long?,
        toAccountId: Long?,
        amount: Double,
        fee: Double,
        type: TransactionType,
        dateTimestamp: Long,
        note: String,
        receiptUri: String?,
        exchangeRate: Double = 1.0
    ) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            markSaving()
            try {
                var validAccountId = accountId
                if (validAccountId <= 0L) {
                    val fallbackAcc = _accountsWithBalances.value.firstOrNull()?.account ?: db.accountDao().getFirstActiveAccount(user.id)
                    if (fallbackAcc != null) {
                        validAccountId = fallbackAcc.id
                    } else {
                        val newAcc = UserAccount(
                            userId = user.id,
                            name = "Cash",
                            type = AccountType.CASH,
                            currencyCode = "BDT",
                            startingBalance = 0.0,
                            colorHex = "#0F766E",
                            iconName = "payments"
                        )
                        validAccountId = hisabRepository.addAccount(newAcc)
                    }
                }

                val record = TransactionRecord(
                    userId = user.id,
                    accountId = validAccountId,
                    categoryId = if (type != TransactionType.TRANSFER) categoryId else null,
                    toAccountId = if (type == TransactionType.TRANSFER) toAccountId else null,
                    amount = amount,
                    fee = fee,
                    type = type,
                    dateTimestamp = dateTimestamp,
                    note = note,
                    receiptUri = receiptUri,
                    exchangeRate = exchangeRate
                )
                val newId = hisabRepository.insertTransaction(record)
                val savedRecord = record.copy(id = newId)
                viewModelScope.launch {
                    try {
                        firestoreRepository.saveTransaction(user.id, savedRecord)
                    } catch (e: Exception) {
                        android.util.Log.w("HisabViewModel", "Firestore async save error: ${e.message}")
                    }
                }
                markSaved()
                emitMessage(Localization.Key.MSG_TRANSACTION_SAVED)
            } catch (e: Exception) {
                _appSyncStatus.value = AppSyncStatus.Synced()
                android.util.Log.e("HisabViewModel", "Failed to insert transaction: ${e.message}", e)
                emitMessage(Localization.Key.MSG_TRANSACTION_SAVE_FAILED, detail = e.localizedMessage)
            }
        }
    }

    fun updateTransaction(
        id: Long,
        accountId: Long,
        categoryId: Long?,
        toAccountId: Long?,
        amount: Double,
        fee: Double,
        type: TransactionType,
        dateTimestamp: Long,
        note: String,
        receiptUri: String?,
        exchangeRate: Double = 1.0
    ) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            markSaving()
            try {
                val record = TransactionRecord(
                    id = id,
                    userId = user.id,
                    accountId = accountId,
                    categoryId = if (type != TransactionType.TRANSFER) categoryId else null,
                    toAccountId = if (type == TransactionType.TRANSFER) toAccountId else null,
                    amount = amount,
                    fee = fee,
                    type = type,
                    dateTimestamp = dateTimestamp,
                    note = note,
                    receiptUri = receiptUri,
                    exchangeRate = exchangeRate
                )
                hisabRepository.updateTransaction(record)
                viewModelScope.launch {
                    try {
                        firestoreRepository.updateTransaction(user.id, record)
                    } catch (e: Exception) {
                        android.util.Log.w("HisabViewModel", "Firestore async update error: ${e.message}")
                    }
                }
                markSaved()
                emitMessage(Localization.Key.MSG_TRANSACTION_UPDATED)
            } catch (e: Exception) {
                _appSyncStatus.value = AppSyncStatus.Synced()
                android.util.Log.e("HisabViewModel", "Failed to update transaction: ${e.message}", e)
                emitMessage(Localization.Key.MSG_TRANSACTION_UPDATE_FAILED, detail = e.localizedMessage)
            }
        }
    }

    fun deleteTransaction(tx: TransactionRecord) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            markSaving()
            deletedTransactionUndo = tx
            hisabRepository.deleteTransaction(tx.id, user.id)
            viewModelScope.launch {
                try {
                    firestoreRepository.deleteTransaction(user.id, tx.id)
                } catch (e: Exception) {
                    android.util.Log.w("HisabViewModel", "Firestore async delete error: ${e.message}")
                }
            }
            markSaved()
            emitMessage(Localization.Key.MSG_TRANSACTION_DELETED)
        }
    }

    fun undoDeleteTransaction() {
        val tx = deletedTransactionUndo ?: return
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val restoredId = hisabRepository.insertTransaction(tx.copy(id = 0))
            val restored = tx.copy(id = restoredId)
            deletedTransactionUndo = null
            viewModelScope.launch {
                try {
                    firestoreRepository.saveTransaction(user.id, restored)
                } catch (e: Exception) {
                    android.util.Log.w("HisabViewModel", "Firestore async undo save error: ${e.message}")
                }
            }
            emitMessage(Localization.Key.MSG_TRANSACTION_RESTORED)
        }
    }

    // -------------------------------------------------------------
    // ACCOUNTS ACTIONS
    // -------------------------------------------------------------

    fun addAccount(
        name: String,
        type: AccountType,
        currencyCode: String,
        startingBalance: Double,
        colorHex: String,
        iconName: String
    ) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            markSaving()
            val acc = UserAccount(
                userId = user.id,
                name = name,
                type = type,
                currencyCode = currencyCode,
                startingBalance = startingBalance,
                colorHex = colorHex,
                iconName = iconName
            )
            val newId = hisabRepository.addAccount(acc)
            val savedAcc = acc.copy(id = newId)
            try {
                firestoreRepository.saveAccount(user.id, savedAcc)
            } catch (e: Exception) {
                android.util.Log.w("HisabViewModel", "Firestore sync account error: ${e.message}")
            }
            markSaved()
            emitMessage(Localization.Key.MSG_ACCOUNT_ADDED)
        }
    }

    fun updateAccount(
        id: Long,
        name: String,
        type: AccountType,
        currencyCode: String,
        startingBalance: Double,
        colorHex: String,
        iconName: String
    ) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            markSaving()
            val acc = UserAccount(
                id = id,
                userId = user.id,
                name = name,
                type = type,
                currencyCode = currencyCode,
                startingBalance = startingBalance,
                colorHex = colorHex,
                iconName = iconName
            )
            hisabRepository.updateAccount(acc)
            try {
                firestoreRepository.saveAccount(user.id, acc)
            } catch (e: Exception) {
                android.util.Log.w("HisabViewModel", "Firestore update account error: ${e.message}")
            }
            markSaved()
            emitMessage(Localization.Key.MSG_ACCOUNT_UPDATED)
        }
    }

    fun archiveAccount(accountId: Long, isArchived: Boolean) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            hisabRepository.archiveAccount(accountId, user.id, isArchived)
            val updatedAcc = hisabRepository.getAccountById(accountId, user.id)
            if (updatedAcc != null) {
                try {
                    firestoreRepository.saveAccount(user.id, updatedAcc)
                } catch (e: Exception) {
                    android.util.Log.w("HisabViewModel", "Firestore sync account error: ${e.message}")
                }
            }
            emitMessage(if (isArchived) Localization.Key.MSG_ACCOUNT_ARCHIVED else Localization.Key.MSG_ACCOUNT_RESTORED)
        }
    }

    fun deleteAccount(accountId: Long) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            markSaving()
            val deleted = hisabRepository.deleteAccount(accountId, user.id)
            if (!deleted) {
                emitMessage(Localization.Key.MSG_ACCOUNT_DELETE_HAS_TRANSACTIONS)
            } else {
                try {
                    firestoreRepository.deleteAccount(user.id, accountId)
                } catch (e: Exception) {
                    android.util.Log.w("HisabViewModel", "Firestore delete account error: ${e.message}")
                }
                emitMessage(Localization.Key.MSG_ACCOUNT_DELETED)
            }
            markSaved()
        }
    }

    // -------------------------------------------------------------
    // CATEGORIES ACTIONS
    // -------------------------------------------------------------

    fun addCategory(
        nameBn: String,
        nameEn: String,
        type: TransactionType,
        iconName: String,
        colorHex: String
    ) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            markSaving()
            val cat = Category(
                userId = user.id,
                nameBn = nameBn,
                nameEn = nameEn,
                type = type,
                iconName = iconName,
                colorHex = colorHex
            )
            val newId = hisabRepository.addCategory(cat)
            val savedCat = cat.copy(id = newId)
            try {
                firestoreRepository.saveCategory(user.id, savedCat)
            } catch (e: Exception) {
                android.util.Log.w("HisabViewModel", "Firestore sync category error: ${e.message}")
            }
            markSaved()
            emitMessage(Localization.Key.MSG_CATEGORY_ADDED)
        }
    }

    fun updateCategory(
        id: Long,
        nameBn: String,
        nameEn: String,
        type: TransactionType,
        iconName: String,
        colorHex: String
    ) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            markSaving()
            val cat = Category(
                id = id,
                userId = user.id,
                nameBn = nameBn,
                nameEn = nameEn,
                type = type,
                iconName = iconName,
                colorHex = colorHex
            )
            hisabRepository.updateCategory(cat)
            try {
                firestoreRepository.saveCategory(user.id, cat)
            } catch (e: Exception) {
                android.util.Log.w("HisabViewModel", "Firestore sync category error: ${e.message}")
            }
            markSaved()
            emitMessage(Localization.Key.MSG_CATEGORY_UPDATED)
        }
    }

    fun deleteCategory(categoryId: Long) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            markSaving()
            val hardDeleted = hisabRepository.deleteCategory(categoryId, user.id)
            if (hardDeleted) {
                try {
                    firestoreRepository.deleteCategory(user.id, categoryId)
                } catch (e: Exception) {
                    android.util.Log.w("HisabViewModel", "Firestore delete category error: ${e.message}")
                }
                emitMessage(Localization.Key.MSG_CATEGORY_DELETED)
            } else {
                try {
                    db.categoryDao().getCategoryById(categoryId, user.id)?.let {
                        firestoreRepository.saveCategory(user.id, it)
                    }
                } catch (e: Exception) {
                    android.util.Log.w("HisabViewModel", "Firestore update archived category error: ${e.message}")
                }
                emitMessage(Localization.Key.MSG_CATEGORY_ARCHIVED)
            }
            markSaved()
        }
    }

    // -------------------------------------------------------------
    // BUDGETS ACTIONS
    // -------------------------------------------------------------

    fun saveBudget(categoryId: Long?, limitAmount: Double, monthYear: String = _selectedMonth.value.toMonthYearString()) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            markSaving()
            val existing = _budgets.value.firstOrNull { it.categoryId == categoryId && it.monthYear == monthYear }
            val budget = Budget(
                id = existing?.id ?: 0L,
                userId = user.id,
                categoryId = categoryId,
                monthYear = monthYear,
                limitAmount = limitAmount
            )
            val newId = hisabRepository.setBudget(budget)
            val savedBudget = budget.copy(id = if (budget.id == 0L) newId else budget.id)
            try {
                firestoreRepository.saveBudget(user.id, savedBudget)
            } catch (e: Exception) {
                android.util.Log.w("HisabViewModel", "Firestore save budget error: ${e.message}")
            }
            markSaved()
            emitMessage(Localization.Key.MSG_BUDGET_SAVED)
        }
    }

    fun deleteBudget(budgetId: Long) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            markSaving()
            hisabRepository.deleteBudget(budgetId, user.id)
            try {
                firestoreRepository.deleteBudget(user.id, budgetId)
            } catch (e: Exception) {
                android.util.Log.w("HisabViewModel", "Firestore delete budget error: ${e.message}")
            }
            markSaved()
            emitMessage(Localization.Key.MSG_BUDGET_DELETED)
        }
    }

    // -------------------------------------------------------------
    // SAVINGS GOALS ACTIONS
    // -------------------------------------------------------------

    fun addSavingsGoal(name: String, targetAmount: Double, targetDate: Long?, note: String, colorHex: String, iconName: String) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            markSaving()
            val goal = SavingsGoal(
                userId = user.id,
                name = name,
                targetAmount = targetAmount,
                targetDate = targetDate,
                note = note,
                colorHex = colorHex,
                iconName = iconName
            )
            val newId = hisabRepository.addSavingsGoal(goal)
            val savedGoal = goal.copy(id = newId)
            try {
                firestoreRepository.saveSavingsGoal(user.id, savedGoal)
            } catch (e: Exception) {
                android.util.Log.w("HisabViewModel", "Firestore save savings goal error: ${e.message}")
            }
            markSaved()
            emitMessage(Localization.Key.MSG_GOAL_ADDED)
        }
    }

    fun adjustGoalSavings(id: Long, deltaAmount: Double) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            markSaving()
            hisabRepository.adjustGoalSavings(id, user.id, deltaAmount)
            val updated = db.savingsGoalDao().getGoalById(id, user.id)
            if (updated != null) {
                try {
                    firestoreRepository.saveSavingsGoal(user.id, updated)
                } catch (e: Exception) {
                    android.util.Log.w("HisabViewModel", "Firestore adjust goal error: ${e.message}")
                }
            }
            markSaved()
            emitMessage(Localization.Key.MSG_GOAL_UPDATED)
        }
    }

    fun deleteSavingsGoal(id: Long) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            markSaving()
            hisabRepository.deleteSavingsGoal(id, user.id)
            try {
                firestoreRepository.deleteSavingsGoal(user.id, id)
            } catch (e: Exception) {
                android.util.Log.w("HisabViewModel", "Firestore delete goal error: ${e.message}")
            }
            markSaved()
            emitMessage(Localization.Key.MSG_GOAL_DELETED)
        }
    }

    // -------------------------------------------------------------
    // LOANS & DEBTS ACTIONS
    // -------------------------------------------------------------

    fun addContact(name: String, phone: String) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            markSaving()
            val contact = Contact(userId = user.id, name = name, phone = phone)
            val newId = hisabRepository.addContact(contact)
            try {
                firestoreRepository.saveContact(user.id, contact.copy(id = newId))
            } catch (e: Exception) {
                android.util.Log.w("HisabViewModel", "Firestore save contact error: ${e.message}")
            }
            markSaved()
            emitMessage(Localization.Key.MSG_CONTACT_ADDED)
        }
    }

    fun updateContact(contact: Contact) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            markSaving()
            val trimmed = contact.copy(name = contact.name.trim(), phone = contact.phone.trim())
            val updatedDebts = hisabRepository.updateContact(trimmed)
            try {
                firestoreRepository.saveContact(user.id, trimmed)
                updatedDebts.forEach { debt ->
                    firestoreRepository.saveLoanDebt(user.id, debt)
                }
            } catch (e: Exception) {
                android.util.Log.w("HisabViewModel", "Firestore update contact error: ${e.message}")
            }
            markSaved()
            emitMessage(Localization.Key.MSG_CONTACT_UPDATED)
        }
    }

    fun ensureContactForPerson(personName: String, phone: String, onResolved: (Long) -> Unit) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val (contact, updatedDebts) = hisabRepository.ensureContactForPerson(user.id, personName, phone)
            try {
                firestoreRepository.saveContact(user.id, contact)
                updatedDebts.forEach { debt ->
                    firestoreRepository.saveLoanDebt(user.id, debt)
                }
            } catch (e: Exception) {
                android.util.Log.w("HisabViewModel", "Firestore ensure contact error: ${e.message}")
            }
            onResolved(contact.id)
        }
    }

    fun addLoanDebt(
        contactId: Long,
        personName: String,
        accountId: Long,
        amount: Double,
        type: DebtType,
        dueDate: Long?,
        note: String,
        phone: String,
        createdAt: Long = System.currentTimeMillis(),
        isRecordOnly: Boolean = false
    ) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            markSaving()
            val debt = LoanDebt(
                userId = user.id,
                contactId = contactId,
                personName = personName,
                accountId = accountId,
                amount = amount,
                type = type,
                dueDate = dueDate,
                note = note,
                phone = phone,
                createdAt = createdAt,
                isRecordOnly = isRecordOnly
            )
            val newDebtId = hisabRepository.addLoanDebt(debt)
            val createdDebt = db.loanDebtDao().getDebtById(newDebtId, user.id)
            if (createdDebt != null) {
                try {
                    firestoreRepository.saveLoanDebt(user.id, createdDebt)
                    createdDebt.transactionId?.let { txId ->
                        db.transactionDao().getTransactionById(txId, user.id)?.let { tx ->
                            firestoreRepository.saveTransaction(user.id, tx)
                        }
                    }
                } catch (e: Exception) {
                    android.util.Log.w("HisabViewModel", "Firestore save loan debt error: ${e.message}")
                }
            }
            markSaved()
            emitMessage(Localization.Key.MSG_DEBT_SAVED)
        }
    }

    fun recordDebtPayment(
        id: Long,
        accountId: Long,
        paymentAmount: Double,
        note: String,
        dateTimestamp: Long = System.currentTimeMillis(),
        isRecordOnly: Boolean = false
    ) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            markSaving()
            val safeAccountId = if (accountId > 0L) accountId else (_accountsWithBalances.value.firstOrNull()?.account?.id ?: 1L)
            val repId = hisabRepository.recordLoanRepayment(
                loanId = id,
                userId = user.id,
                accountId = safeAccountId,
                amount = paymentAmount,
                note = note,
                dateTimestamp = dateTimestamp,
                isRecordOnly = isRecordOnly
            )
            val updatedDebt = db.loanDebtDao().getDebtById(id, user.id)
            if (updatedDebt != null) {
                try {
                    firestoreRepository.saveLoanDebt(user.id, updatedDebt)
                    db.loanRepaymentDao().getRepaymentsForLoanSync(id).find { it.id == repId }?.let { rep ->
                        firestoreRepository.saveLoanRepayment(user.id, rep)
                        rep.transactionId?.let { txId ->
                            db.transactionDao().getTransactionById(txId, user.id)?.let { tx ->
                                firestoreRepository.saveTransaction(user.id, tx)
                            }
                        }
                    }
                } catch (e: Exception) {
                    android.util.Log.w("HisabViewModel", "Firestore save repayment error: ${e.message}")
                }
            }
            markSaved()
            emitMessage(Localization.Key.MSG_DEBT_PAYMENT_SAVED)
        }
    }

    fun updateLoanRepayment(
        repayment: LoanRepayment,
        newAccountId: Long,
        newAmount: Double,
        newDateTimestamp: Long,
        newNote: String,
        newIsRecordOnly: Boolean
    ) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            markSaving()
            val safeAccountId = if (newAccountId > 0L) newAccountId else (_accountsWithBalances.value.firstOrNull()?.account?.id ?: repayment.accountId)
            val result = hisabRepository.updateLoanRepayment(
                repaymentId = repayment.id,
                loanId = repayment.loanId,
                userId = user.id,
                newAccountId = safeAccountId,
                newAmount = newAmount,
                newDateTimestamp = newDateTimestamp,
                newNote = newNote,
                newIsRecordOnly = newIsRecordOnly
            )
            try {
                result.deletedTransactionId?.let { deletedTxId ->
                    firestoreRepository.deleteTransaction(user.id, deletedTxId)
                }
                result.savedTransaction?.let { savedTx ->
                    firestoreRepository.saveTransaction(user.id, savedTx)
                }
                result.updatedRepayment?.let { updatedRep ->
                    firestoreRepository.saveLoanRepayment(user.id, updatedRep)
                }
                result.updatedDebt?.let { updatedDebt ->
                    firestoreRepository.saveLoanDebt(user.id, updatedDebt)
                }
            } catch (e: Exception) {
                android.util.Log.w("HisabViewModel", "Firestore update repayment error: ${e.message}")
            }
            markSaved()
            emitMessage(Localization.Key.MSG_DEBT_PAYMENT_UPDATED)
        }
    }

    fun updateLoanDebt(
        loanId: Long,
        personName: String,
        phone: String,
        accountId: Long,
        amount: Double,
        type: DebtType,
        dueDate: Long?,
        note: String,
        createdAt: Long,
        isRecordOnly: Boolean
    ) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            markSaving()
            val safeAccountId = if (accountId > 0L) accountId else (_accountsWithBalances.value.firstOrNull()?.account?.id ?: 1L)
            val result = hisabRepository.updateLoanDebt(
                loanId = loanId,
                userId = user.id,
                personName = personName,
                phone = phone,
                accountId = safeAccountId,
                amount = amount,
                type = type,
                dueDate = dueDate,
                note = note,
                createdAt = createdAt,
                isRecordOnly = isRecordOnly
            )
            try {
                result.deletedTransactionId?.let { deletedTxId ->
                    firestoreRepository.deleteTransaction(user.id, deletedTxId)
                }
                result.savedTransaction?.let { savedTx ->
                    firestoreRepository.saveTransaction(user.id, savedTx)
                }
                result.updatedDebt?.let { updatedDebt ->
                    firestoreRepository.saveLoanDebt(user.id, updatedDebt)
                }
            } catch (e: Exception) {
                android.util.Log.w("HisabViewModel", "Firestore update loan debt error: ${e.message}")
            }
            markSaved()
            emitMessage(Localization.Key.MSG_DEBT_UPDATED)
        }
    }

    fun deleteLoanRepayment(repayment: LoanRepayment) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            markSaving()
            val updatedDebt = hisabRepository.deleteLoanRepayment(repayment.id, repayment.loanId, user.id)
            try {
                firestoreRepository.deleteLoanRepayment(user.id, repayment.id)
                repayment.transactionId?.let { txId ->
                    firestoreRepository.deleteTransaction(user.id, txId)
                }
                if (updatedDebt != null) {
                    firestoreRepository.saveLoanDebt(user.id, updatedDebt)
                }
            } catch (e: Exception) {
                android.util.Log.w("HisabViewModel", "Firestore delete repayment error: ${e.message}")
            }
            markSaved()
            emitMessage(Localization.Key.MSG_DEBT_REPAYMENT_DELETED)
        }
    }

    fun deleteLoanDebt(id: Long) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            markSaving()
            val debt = db.loanDebtDao().getDebtById(id, user.id)
            val txId = debt?.transactionId
            val repayments = db.loanRepaymentDao().getRepaymentsForLoanSync(id)
            hisabRepository.deleteLoanDebt(id, user.id)
            try {
                firestoreRepository.deleteLoanDebt(user.id, id)
                txId?.let { firestoreRepository.deleteTransaction(user.id, it) }
                repayments.forEach { rep ->
                    firestoreRepository.deleteLoanRepayment(user.id, rep.id)
                    rep.transactionId?.let { firestoreRepository.deleteTransaction(user.id, it) }
                }
            } catch (e: Exception) {
                android.util.Log.w("HisabViewModel", "Firestore delete loan debt error: ${e.message}")
            }
            markSaved()
            emitMessage(Localization.Key.MSG_DEBT_DELETED)
        }
    }

    // -------------------------------------------------------------
    // SHOP CREDIT (দোকান বাকি) ACTIONS
    // -------------------------------------------------------------

    fun addVendor(
        name: String,
        phone: String,
        locationNote: String,
        categoryTag: String = "",
        onCreated: ((Vendor) -> Unit)? = null
    ) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            markSaving()
            val vendor = Vendor(
                userId = user.id,
                name = name,
                phone = phone,
                locationNote = locationNote,
                categoryTag = categoryTag
            )
            val newId = hisabRepository.addVendor(vendor)
            val created = vendor.copy(id = newId)
            try {
                firestoreRepository.saveVendor(user.id, created)
            } catch (e: Exception) {
                android.util.Log.w("HisabViewModel", "Firestore save vendor error: ${e.message}")
            }
            markSaved()
            onCreated?.invoke(created)
            emitMessage(Localization.Key.MSG_VENDOR_ADDED)
        }
    }

    fun updateVendor(vendor: Vendor) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            markSaving()
            hisabRepository.updateVendor(vendor.copy(userId = user.id))
            try {
                firestoreRepository.saveVendor(user.id, vendor.copy(userId = user.id))
            } catch (e: Exception) {
                android.util.Log.w("HisabViewModel", "Firestore update vendor error: ${e.message}")
            }
            markSaved()
            emitMessage(Localization.Key.MSG_VENDOR_UPDATED)
        }
    }

    fun updateVendorPhone(vendorId: Long, phone: String) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            markSaving()
            hisabRepository.updateVendorPhone(vendorId, user.id, phone)
            val updated = db.vendorDao().getVendorById(vendorId, user.id)
            if (updated != null) {
                try {
                    firestoreRepository.saveVendor(user.id, updated)
                } catch (e: Exception) {
                    android.util.Log.w("HisabViewModel", "Firestore update vendor phone error: ${e.message}")
                }
            }
            markSaved()
            emitMessage(Localization.Key.MSG_VENDOR_PHONE_UPDATED)
        }
    }

    fun archiveVendor(vendorId: Long, isArchived: Boolean) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            markSaving()
            hisabRepository.archiveVendor(vendorId, user.id, isArchived)
            val updated = db.vendorDao().getVendorById(vendorId, user.id)
            if (updated != null) {
                try {
                    firestoreRepository.saveVendor(user.id, updated)
                } catch (e: Exception) {
                    android.util.Log.w("HisabViewModel", "Firestore archive vendor error: ${e.message}")
                }
            }
            markSaved()
            emitMessage(if (isArchived) Localization.Key.MSG_VENDOR_ARCHIVED else Localization.Key.MSG_VENDOR_ACTIVATED)
        }
    }

    fun addShopCreditPurchase(
        vendorId: Long,
        vendorName: String,
        accountId: Long,
        amount: Double,
        dueDate: Long?,
        note: String,
        phone: String,
        locationNote: String,
        categoryTag: String = ""
    ) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            markSaving()
            val newId = hisabRepository.addShopCreditPurchase(vendorId, vendorName, user.id, amount, dueDate, note, phone, locationNote, categoryTag)
            val purchase = db.shopCreditPurchaseDao().getPurchaseById(newId, user.id)
            if (purchase != null) {
                try {
                    firestoreRepository.saveShopCreditPurchase(user.id, purchase)
                    db.vendorDao().getVendorById(purchase.vendorId, user.id)?.let { v ->
                        firestoreRepository.saveVendor(user.id, v)
                    }
                } catch (e: Exception) {
                    android.util.Log.w("HisabViewModel", "Firestore save purchase error: ${e.message}")
                }
            }
            markSaved()
            emitMessage(Localization.Key.MSG_SHOP_PURCHASE_SAVED)
        }
    }

    fun settleShopCredit(vendorId: Long, accountId: Long, amount: Double, note: String) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            markSaving()
            val payId = hisabRepository.settleShopCredit(vendorId, user.id, accountId, amount, note)
            val payment = db.shopCreditPaymentDao().getAllPaymentsList(user.id).find { it.id == payId }
            if (payment != null) {
                try {
                    firestoreRepository.saveShopCreditPayment(user.id, payment)
                    payment.transactionId?.let { txId ->
                        db.transactionDao().getTransactionById(txId, user.id)?.let { tx ->
                            firestoreRepository.saveTransaction(user.id, tx)
                        }
                    }
                    db.shopCreditPurchaseDao().getAllPurchasesList(user.id).filter { it.vendorId == vendorId }.forEach { p ->
                        firestoreRepository.saveShopCreditPurchase(user.id, p)
                    }
                } catch (e: Exception) {
                    android.util.Log.w("HisabViewModel", "Firestore settle credit error: ${e.message}")
                }
            }
            markSaved()
            emitMessage(Localization.Key.MSG_SHOP_CREDIT_SETTLED)
        }
    }

    // -------------------------------------------------------------
    // RECURRING RULES ACTIONS
    // -------------------------------------------------------------

    fun addRecurringRule(
        accountId: Long,
        categoryId: Long?,
        amount: Double,
        type: TransactionType,
        frequency: Frequency,
        startDate: Long,
        endDate: Long?,
        note: String
    ) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            markSaving()
            val rule = RecurringRule(
                userId = user.id,
                accountId = accountId,
                categoryId = categoryId,
                amount = amount,
                type = type,
                frequency = frequency,
                startDate = startDate,
                endDate = endDate,
                note = note
            )
            val newId = hisabRepository.addRecurringRule(rule)
            val savedRule = rule.copy(id = newId)
            try {
                firestoreRepository.saveRecurringRule(user.id, savedRule)
            } catch (e: Exception) {
                android.util.Log.w("HisabViewModel", "Firestore save recurring rule error: ${e.message}")
            }
            markSaved()
            emitMessage(Localization.Key.MSG_RECURRING_ADDED)
        }
    }

    fun updateRecurringRule(
        id: Long,
        accountId: Long,
        categoryId: Long?,
        amount: Double,
        type: TransactionType,
        frequency: Frequency,
        note: String
    ) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            markSaving()
            val existing = db.recurringDao().getAllRulesList(user.id).find { it.id == id }
            val updated = (existing ?: RecurringRule(
                id = id,
                userId = user.id,
                accountId = accountId,
                categoryId = categoryId,
                amount = amount,
                type = type,
                frequency = frequency,
                startDate = System.currentTimeMillis(),
                endDate = null,
                note = note
            )).copy(
                accountId = accountId,
                categoryId = categoryId,
                amount = amount,
                type = type,
                frequency = frequency,
                note = note
            )
            hisabRepository.updateRecurringRule(updated)
            try {
                firestoreRepository.saveRecurringRule(user.id, updated)
            } catch (e: Exception) {
                android.util.Log.w("HisabViewModel", "Firestore update recurring rule error: ${e.message}")
            }
            markSaved()
            emitMessage(Localization.Key.MSG_RECURRING_UPDATED)
        }
    }

    fun togglePauseRecurringRule(id: Long, isCurrentlyPaused: Boolean) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            markSaving()
            hisabRepository.setRecurringPaused(id, user.id, !isCurrentlyPaused)
            db.recurringDao().getAllRulesList(user.id).find { it.id == id }?.let { rule ->
                try {
                    firestoreRepository.saveRecurringRule(user.id, rule)
                } catch (e: Exception) {
                    android.util.Log.w("HisabViewModel", "Firestore pause recurring rule error: ${e.message}")
                }
            }
            markSaved()
        }
    }

    fun deleteRecurringRule(id: Long) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            markSaving()
            hisabRepository.deleteRecurringRule(id, user.id)
            try {
                firestoreRepository.deleteRecurringRule(user.id, id)
            } catch (e: Exception) {
                android.util.Log.w("HisabViewModel", "Firestore delete recurring rule error: ${e.message}")
            }
            markSaved()
            emitMessage(Localization.Key.MSG_RECURRING_DELETED)
        }
    }

    // -------------------------------------------------------------
    // SETTINGS & SECURITY ACTIONS
    // -------------------------------------------------------------

    fun setThemeMode(useSystem: Boolean, isDark: Boolean = false) {
        val curr = _settings.value
        val updated = curr.copy(useSystemTheme = useSystem, isDarkMode = isDark)
        updateSettings(updated)
    }

    fun toggleDarkMode() {
        val curr = _settings.value
        val updated = when {
            curr.useSystemTheme -> curr.copy(useSystemTheme = false, isDarkMode = true)
            curr.isDarkMode -> curr.copy(useSystemTheme = false, isDarkMode = false)
            else -> curr.copy(useSystemTheme = true, isDarkMode = false)
        }
        updateSettings(updated)
    }

    fun setDarkMode(enabled: Boolean) {
        val curr = _settings.value
        if (!curr.useSystemTheme && curr.isDarkMode == enabled) return
        val updated = curr.copy(useSystemTheme = false, isDarkMode = enabled)
        updateSettings(updated)
    }

    fun toggleHideBalances() {
        val curr = _settings.value
        val updated = curr.copy(hideBalances = !curr.hideBalances)
        updateSettings(updated)
    }

    fun toggleLanguage() {
        val curr = _settings.value
        val newLang = if (curr.language == "bn") "en" else "bn"
        val updated = curr.copy(language = newLang)
        updateSettings(updated)
    }


    fun updateCurrency(currencyCode: String, symbol: String) {
        val curr = _settings.value
        val updated = curr.copy(defaultCurrency = currencyCode, currencySymbol = symbol)
        updateSettings(updated)
    }

    fun setPin(pin: String) {
        val curr = _settings.value
        val updated = curr.copy(pinEnabled = pin.isNotBlank(), pinCode = pin)
        updateSettings(updated)
        _isAppLocked.value = false
    }

    fun disablePin() {
        val curr = _settings.value
        val updated = curr.copy(pinEnabled = false, pinCode = "")
        updateSettings(updated)
        _isAppLocked.value = false
    }

    fun verifyPin(inputPin: String): Boolean {
        if (_settings.value.pinCode == inputPin) {
            _isAppLocked.value = false
            return true
        }
        return false
    }

    private var suppressNextAutoLock = false

    fun lockApp() {
        if (suppressNextAutoLock) return
        if (_settings.value.pinEnabled && _settings.value.pinCode.isNotBlank()) {
            _isAppLocked.value = true
        }
    }

    fun onAppResumed() {
        suppressNextAutoLock = false
        val state = _updateUiState.value
        if (state is UpdateUiState.PermissionNeeded && updateManager.canInstallUnknownApps()) {
            promptInstallOrRequestPermission(state.updateInfo, state.isManual)
        }
    }

    private fun updateSettings(updated: UserSettings) {
        appPrefs.edit()
            .putString("language", updated.language)
            .putString("numeral_system", updated.numeralSystem)
            .putBoolean("is_dark_mode", updated.isDarkMode)
            .putBoolean("use_system_theme", updated.useSystemTheme)
            .apply()
        _settings.value = updated
        val user = currentUser.value
        val target = if (user != null) updated.copy(userId = user.id) else updated
        viewModelScope.launch {
            // Keep UI preferences strictly local on this device without triggering cloud sync
            hisabRepository.updateSettings(target)
        }
    }

    // -------------------------------------------------------------
    // REPORTS COMPUTATION
    // -------------------------------------------------------------

    fun computePeriodReport(startDate: Long, endDate: Long): PeriodReport {
        val txs = _transactions.value.filter {
            it.transaction.dateTimestamp in startDate..endDate
        }

        val incomeTxs = txs.filter { it.transaction.type == TransactionType.INCOME }
        val expenseTxs = txs.filter { it.transaction.type == TransactionType.EXPENSE }

        val totalIncome = incomeTxs.sumOf { it.transaction.amount }
        val totalExpense = expenseTxs.sumOf { it.transaction.amount }
        val netSavings = totalIncome - totalExpense
        val savingsRate = if (totalIncome > 0) ((netSavings / totalIncome) * 100).toFloat().coerceIn(-100f, 100f) else 0f

        val catMap = expenseTxs
            .filter { it.category != null }
            .groupBy { it.category!! }
            .mapValues { it.value.sumOf { tx -> tx.transaction.amount } }
            .toList()
            .sortedByDescending { it.second }

        // Daily breakdown for trend
        val dailyMap = expenseTxs
            .groupBy { Formatters.formatDate(it.transaction.dateTimestamp, false) }
            .mapValues { it.value.sumOf { tx -> tx.transaction.amount } }
            .toList()

        return PeriodReport(
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            netSavings = netSavings,
            savingsRate = savingsRate,
            categoryBreakdown = catMap,
            dailyBreakdown = dailyMap,
            transactionCount = txs.size
        )
    }

    // -------------------------------------------------------------
    // DATA IMPORT
    // -------------------------------------------------------------

    fun importTransactionsFromCsv(csvContent: String) {
        val user = currentUser.value ?: return
        val defaultAcc = _accountsWithBalances.value.firstOrNull()?.account?.id ?: return
        viewModelScope.launch {
            try {
                val parsed = CsvExporterImporter.parseCsv(csvContent, user.id, defaultAcc)
                if (parsed.isNotEmpty()) {
                    hisabRepository.importTransactions(parsed)
                    emitMessage(Localization.Key.MSG_CSV_IMPORTED, parsed.size)
                } else {
                    emitMessage(Localization.Key.MSG_CSV_NO_VALID_DATA)
                }
            } catch (e: Exception) {
                emitMessage(Localization.Key.MSG_CSV_READ_ERROR)
            }
        }
    }

    fun clearAllData() {
        val user = currentUser.value ?: return
        val isDemo = AuthRepository.isDemoUser(user)
        val isBn = _settings.value.language == "bn"
        viewModelScope.launch {
            withBlockingLoading(
                title = if (isBn) "সব হিসাব মুছে ফেলা হচ্ছে" else "Clearing All Data",
                message = if (isDemo) {
                    if (isBn) "লোকাল ডেমো ডাটাবেস থেকে সমস্ত তথ্য মুছে ফেলা হচ্ছে..." else "Clearing all local demo records..."
                } else {
                    if (isBn)
                        "স্থানীয় ও ক্লাউড ডাটাবেস থেকে সমস্ত তথ্য মুছে ফেলা হচ্ছে..."
                    else
                        "Clearing all local and cloud transaction records..."
                },
                isDanger = true,
                timeoutMs = 30000L
            ) {
                if (!isDemo) {
                    try {
                        firestoreRepository.deleteAllUserData(user.id)
                    } catch (e: Exception) {
                        android.util.Log.w("HisabViewModel", "Cloud wipe in clearAllData error: ${e.message}")
                    }
                }
                hisabRepository.clearAllData(user.id)
                authRepository.ensureUserDataSeeded(user.id, syncToCloudIfSeeded = false)
                refreshMonthlyData(user.id)
                emitMessage(Localization.Key.MSG_ALL_DATA_CLEARED)
            }
        }
    }

    // -------------------------------------------------------------
    // IN-APP UPDATE ACTIONS
    // -------------------------------------------------------------

    fun checkForUpdates(isManual: Boolean = false) {
        viewModelScope.launch {
            if (isManual) {
                _updateUiState.value = UpdateUiState.Checking
            }
            if (_appSyncStatus.value is AppSyncStatus.Synced) {
                _appSyncStatus.value = AppSyncStatus.CheckingUpdates
            }
            val currentVersion = VersionUtils.cleanVersion(com.plusemon.hisab.BuildConfig.VERSION_NAME)
            withContext(Dispatchers.IO) {
                updateManager.cleanupOldApks(currentVersion)
            }
            val release = updateRepository.fetchLatestRelease()

            if (release != null && VersionUtils.isVersionNewer(currentVersion, release.version)) {
                val dismissedVersion = updateManager.getDismissedVersion()
                if (!isManual && VersionUtils.cleanVersion(release.version) == dismissedVersion) {
                    _updateUiState.value = UpdateUiState.Idle
                } else {
                    _updateUiState.value = UpdateUiState.Available(release, isManual)
                }
            } else {
                if (isManual) {
                    _updateUiState.value = UpdateUiState.UpToDate(currentVersion)
                } else {
                    _updateUiState.value = UpdateUiState.Idle
                }
            }
            if (_appSyncStatus.value is AppSyncStatus.CheckingUpdates) {
                _appSyncStatus.value = AppSyncStatus.Synced()
            }
        }
    }

    fun dismissUpdate(version: String) {
        updateManager.saveDismissedVersion(version)
        _updateUiState.value = UpdateUiState.Idle
    }

    fun dismissUpdateState() {
        _updateUiState.value = UpdateUiState.Idle
    }

    fun downloadAndInstallUpdate(updateInfo: UpdateInfo) {
        val isManual = (_updateUiState.value as? UpdateUiState.Available)?.isManual ?: false
        viewModelScope.launch {
            _updateUiState.value = UpdateUiState.Downloading(updateInfo, 0f, isManual)
            try {
                updateManager.downloadApk(updateInfo).collect { progress ->
                    _updateUiState.value = UpdateUiState.Downloading(updateInfo, progress, isManual)
                }
                promptInstallOrRequestPermission(updateInfo, isManual)
            } catch (e: kotlinx.coroutines.CancellationException) {
                _updateUiState.value = UpdateUiState.Idle
            } catch (e: Exception) {
                emitMessage(Localization.Key.MSG_UPDATE_DOWNLOAD_FAILED, detail = e.message)
                _updateUiState.value = UpdateUiState.Idle
            }
        }
    }

    fun promptInstallOrRequestPermission(updateInfo: UpdateInfo, isManual: Boolean = false) {
        if (!updateManager.canInstallUnknownApps()) {
            _updateUiState.value = UpdateUiState.PermissionNeeded(updateInfo, isManual)
        } else {
            suppressNextAutoLock = true
            val launched = updateManager.promptInstallApk(updateInfo.version)
            if (launched) {
                _updateUiState.value = UpdateUiState.Downloaded(updateInfo, isManual)
            } else {
                suppressNextAutoLock = false
                _updateUiState.value = UpdateUiState.PermissionNeeded(updateInfo, isManual)
            }
        }
    }

    fun openInstallPermissionSettings() {
        suppressNextAutoLock = true
        updateManager.openInstallPermissionSettings()
    }

    fun retryInstall(updateInfo: UpdateInfo) {
        val isManual = when (val s = _updateUiState.value) {
            is UpdateUiState.PermissionNeeded -> s.isManual
            is UpdateUiState.Downloaded -> s.isManual
            else -> false
        }
        promptInstallOrRequestPermission(updateInfo, isManual)
    }
}
