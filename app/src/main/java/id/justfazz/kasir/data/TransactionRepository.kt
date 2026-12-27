package id.justfazz.kasir.data

import androidx.room.withTransaction
import id.justfazz.kasir.data.local.KasirDatabase
import id.justfazz.kasir.data.local.PaymentAllocationEntity
import id.justfazz.kasir.data.local.PaymentMethods
import id.justfazz.kasir.data.local.SyncOutboxEntity
import id.justfazz.kasir.data.local.SyncStates
import id.justfazz.kasir.data.local.TransactionEntity
import kotlinx.coroutines.flow.Flow
import java.util.UUID

/** Local-first write boundary: transaction, allocations, and outbox commit atomically. */
class TransactionRepository(private val database: KasirDatabase) {
    private val transactions = database.transactionDao()
    private val allocations = database.paymentAllocationDao()
    private val outbox = database.syncOutboxDao()

    fun observeTransactions(): Flow<List<TransactionEntity>> = transactions.observeAll()

    fun observeRecentTransactions(limit: Int = 100): Flow<List<TransactionEntity>> =
        transactions.observeRecent(limit.coerceIn(1, 500))

    suspend fun findTransaction(id: String): TransactionEntity? = transactions.findById(id)

    suspend fun paymentPartsFor(id: String): List<PaymentAllocationEntity> =
        allocations.findForTransaction(id)

    suspend fun createTransaction(
        amountRupiah: Long,
        paymentMethod: String,
        note: String? = null,
        isVerified: Boolean = false,
        occurredAtEpochMillis: Long = System.currentTimeMillis(),
        paymentParts: List<PaymentPart>? = null
    ): TransactionEntity {
        val parts = paymentParts ?: when (paymentMethod) {
            PaymentMethods.OUT, PaymentMethods.MIXED -> emptyList()
            else -> listOf(PaymentPart(paymentMethod, amountRupiah))
        }
        PaymentRules.validate(amountRupiah, paymentMethod, parts)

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
        val allocationRows = parts.map { part ->
            PaymentAllocationEntity(
                id = UUID.randomUUID().toString(),
                transactionId = transaction.id,
                paymentMethod = part.paymentMethod,
                amountRupiah = part.amountRupiah
            )
        }

        database.withTransaction {
            transactions.insert(transaction)
            if (allocationRows.isNotEmpty()) allocations.insertAll(allocationRows)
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
