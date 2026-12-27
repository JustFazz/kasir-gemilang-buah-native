package id.justfazz.kasir.data

import androidx.room.withTransaction
import id.justfazz.kasir.data.local.KasirDatabase
import id.justfazz.kasir.data.local.SyncOutboxEntity
import id.justfazz.kasir.data.local.SyncStates
import id.justfazz.kasir.data.local.TransactionEntity
import kotlinx.coroutines.flow.Flow
import java.util.UUID

/**
 * Local-first write boundary: transaction and outbox record commit atomically.
 * Remote synchronization is deliberately handled by a separate worker.
 */
class TransactionRepository(private val database: KasirDatabase) {
    private val transactions = database.transactionDao()
    private val outbox = database.syncOutboxDao()

    fun observeTransactions(): Flow<List<TransactionEntity>> = transactions.observeAll()

    suspend fun findTransaction(id: String): TransactionEntity? = transactions.findById(id)

    suspend fun createTransaction(
        amountRupiah: Long,
        paymentMethod: String,
        note: String? = null,
        isVerified: Boolean = false,
        occurredAtEpochMillis: Long = System.currentTimeMillis()
    ): TransactionEntity {
        require(amountRupiah >= 0L) { "Amount cannot be negative" }
        val now = System.currentTimeMillis()
        val transaction = TransactionEntity(
            id = UUID.randomUUID().toString(),
            amountRupiah = amountRupiah,
            paymentMethod = paymentMethod,
            note = note?.trim()?.takeIf(String::isNotEmpty),
            isVerified = isVerified,
            occurredAtEpochMillis = occurredAtEpochMillis,
            updatedAtEpochMillis = now,
            syncState = SyncStates.PENDING
        )
        database.withTransaction {
            transactions.insert(transaction)
            outbox.enqueue(
                SyncOutboxEntity(
                    id = UUID.randomUUID().toString(),
                    aggregateType = "TRANSACTION",
                    aggregateId = transaction.id,
                    operation = "UPSERT",
                    createdAtEpochMillis = now
                )
            )
        }
        return transaction
    }
}
