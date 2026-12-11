package com.plusemon.hisab

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.plusemon.hisab.data.local.AppDatabase
import com.plusemon.hisab.data.model.AccountType
import com.plusemon.hisab.data.model.Frequency
import com.plusemon.hisab.data.model.RecurringRule
import com.plusemon.hisab.data.model.TransactionType
import com.plusemon.hisab.data.model.User
import com.plusemon.hisab.data.model.UserAccount
import com.plusemon.hisab.data.repository.HisabRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RecurringTransactionsTest {

    private lateinit var db: AppDatabase
    private lateinit var repository: HisabRepository
    private val userId = "test_user_1"
    private var accountId: Long = 0L

    @Before
    fun setup() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = HisabRepository(db)

        db.userDao().insertUser(
            User(
                id = userId,
                email = "test@example.com",
                displayName = "Test User"
            )
        )
        accountId = db.accountDao().insertAccount(
            UserAccount(
                userId = userId,
                name = "Cash",
                type = AccountType.CASH
            )
        )
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun `processRecurringTransactions does not duplicate when lastGeneratedDate is reset or called concurrently`() = runBlocking {
        val startCal = Calendar.getInstance().apply {
            add(Calendar.MONTH, -1)
            add(Calendar.DAY_OF_YEAR, -2)
        }
        val ruleId = repository.addRecurringRule(
            RecurringRule(
                userId = userId,
                accountId = accountId,
                amount = 400.0,
                type = TransactionType.EXPENSE,
                frequency = Frequency.MONTHLY,
                startDate = startCal.timeInMillis,
                note = "ইন্টারনেট বিল"
            )
        )

        // Concurrent execution simulation
        val results = (1..4).map {
            async { repository.processRecurringTransactions(userId) }
        }.awaitAll()

        val totalGenerated = results.sumOf { it.generatedTransactions.size }
        assertEquals(1, totalGenerated)

        // Simulate stale cloud sync resetting lastGeneratedDate back to 0
        db.recurringDao().updateLastGenerated(ruleId, userId, 0L)

        // Running again must NOT duplicate the existing transaction and must heal lastGeneratedDate
        val secondRun = repository.processRecurringTransactions(userId)
        assertEquals(0, secondRun.generatedTransactions.size)
        assertEquals(1, secondRun.updatedRules.size)
        assertTrue(secondRun.updatedRules.first().lastGeneratedDate > 0L)

        val allTxs = db.transactionDao().getAllTransactionsList(userId)
        assertEquals(1, allTxs.size)
        assertEquals("ইন্টারনেট বিল (Auto)", allTxs.first().note)
        assertTrue(allTxs.first().isRecurringInstance)
        assertEquals(ruleId, allTxs.first().recurringRuleId)
    }
}
