package id.justfazz.kasir.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Money uses integer rupiah. IDs are generated locally and remain stable on retries. */
@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val id: String,
    val amountRupiah: Long,
    val paymentMethod: String,
    val note: String?,
    val isVerified: Boolean,
    val occurredAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
    val syncState: String = "PENDING"
)
