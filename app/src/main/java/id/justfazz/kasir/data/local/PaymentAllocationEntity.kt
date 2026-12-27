package id.justfazz.kasir.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** One tender component of a transaction. MIXED and OUT are not valid allocation methods. */
@Entity(
    tableName = "payment_allocations",
    foreignKeys = [
        ForeignKey(
            entity = TransactionEntity::class,
            parentColumns = ["id"],
            childColumns = ["transactionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("transactionId"), Index("paymentMethod")]
)
data class PaymentAllocationEntity(
    @PrimaryKey val id: String,
    val transactionId: String,
    val paymentMethod: String,
    val amountRupiah: Long
)
