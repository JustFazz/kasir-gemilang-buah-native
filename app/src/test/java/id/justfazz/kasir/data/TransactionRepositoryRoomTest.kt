package id.justfazz.kasir.data

import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import id.justfazz.kasir.data.local.KasirDatabase
import id.justfazz.kasir.data.local.PaymentAllocationEntity
import id.justfazz.kasir.data.local.PaymentMethods
import id.justfazz.kasir.data.local.SyncOutboxEntity
import id.justfazz.kasir.data.local.SyncStates
import id.justfazz.kasir.data.local.TransactionEntity
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class TransactionRepositoryRoomTest {
    private lateinit var database: KasirDatabase
    private lateinit var repository: TransactionRepository

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            RuntimeEnvironment.getApplication(),
            KasirDatabase::class.java
        ).allowMainThreadQueries().build()
        repository = TransactionRepository(database)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun mixedTransactionPersistsTransactionAllocationsAndOutboxAtomically() = runBlocking {
        val transaction = repository.createTransaction(
            amountRupiah = 25_000L,
            paymentMethod = PaymentMethods.MIXED,
            paymentParts = listOf(
                PaymentPart(PaymentMethods.CASH, 10_000L),
                PaymentPart(PaymentMethods.BANK, 15_000L)
            )
        )

        assertNotNull(database.transactionDao().findById(transaction.id))
        val allocations = repository.paymentPartsFor(transaction.id)
        assertEquals(2, allocations.size)
        assertEquals(25_000L, allocations.sumOf { it.amountRupiah })
        assertEquals(1, database.syncOutboxDao().count())
        assertEquals(SyncStates.PENDING, transaction.syncState)
    }

    @Test
    fun outTransactionPersistsWithoutTenderAllocations() = runBlocking {
        val transaction = repository.createTransaction(
            amountRupiah = 5_000L,
            paymentMethod = PaymentMethods.OUT
        )

        assertTrue(repository.paymentPartsFor(transaction.id).isEmpty())
        assertEquals(1, database.syncOutboxDao().count())
    }

    @Test
    fun allocationForeignKeyRejectsMissingTransaction() = runBlocking {
        val error = runCatching {
            database.paymentAllocationDao().insertAll(
                listOf(
                    PaymentAllocationEntity(
                        id = "orphan-allocation",
                        transactionId = "missing-transaction",
                        paymentMethod = PaymentMethods.CASH,
                        amountRupiah = 1_000L
                    )
                )
            )
        }.exceptionOrNull()

        assertTrue("Expected a SQLite foreign-key constraint failure", error is SQLiteConstraintException)
    }

    @Test
    fun deletingTransactionCascadesToAllocations() = runBlocking {
        val transaction = TransactionEntity(
            id = "transaction-cascade",
            amountRupiah = 1_000L,
            paymentMethod = PaymentMethods.CASH,
            occurredAtEpochMillis = 1L,
            updatedAtEpochMillis = 1L
        )
        database.transactionDao().insert(transaction)
        database.paymentAllocationDao().insertAll(
            listOf(
                PaymentAllocationEntity(
                    id = "allocation-cascade",
                    transactionId = transaction.id,
                    paymentMethod = PaymentMethods.CASH,
                    amountRupiah = 1_000L
                )
            )
        )

        database.openHelper.writableDatabase.execSQL(
            "DELETE FROM transactions WHERE id = ?",
            arrayOf(transaction.id)
        )

        assertTrue(database.paymentAllocationDao().findForTransaction(transaction.id).isEmpty())
    }
}
