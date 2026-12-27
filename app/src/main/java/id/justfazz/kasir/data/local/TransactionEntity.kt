package id.justfazz.kasir.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

object PaymentMethods {
    const val CASH = "CASH"
    const val QRIS_1 = "QRIS_1"
    const val QRIS_2 = "QRIS_2"
    const val BANK = "BANK"
    const val OUT = "OUT"
    const val MIXED = "MIXED"
}

object SyncStates {
    const val PENDING = "PENDING"
    const val SYNCED = "SYNCED"
    const val FAILED = "FAILED"
    const val CONFLICT = "CONFLICT"
}

/** All currency values are whole rupiah (Long), never floating point. */
@Entity(tableName = "transactions", indices = [Index("occurredAtEpochMillis"), Index("syncState")])
data class TransactionEntity(
    @PrimaryKey val id: String,
    val amountRupiah: Long,
    val paymentMethod: String,
    val note: String? = null,
    val isVerified: Boolean = false,
    val occurredAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
    val syncState: String = SyncStates.PENDING
) {
    init {
        require(id.isNotBlank()) { "Transaction ID must not be blank" }
        require(amountRupiah > 0L) { "Amount must be greater than zero" }
        require(paymentMethod in setOf(
            PaymentMethods.CASH, PaymentMethods.QRIS_1, PaymentMethods.QRIS_2,
            PaymentMethods.BANK, PaymentMethods.OUT, PaymentMethods.MIXED
        )) { "Unsupported payment method: $paymentMethod" }
    }
}
