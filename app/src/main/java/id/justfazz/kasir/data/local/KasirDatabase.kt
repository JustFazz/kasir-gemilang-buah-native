package id.justfazz.kasir.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [TransactionEntity::class, SyncOutboxEntity::class, PaymentAllocationEntity::class],
    version = 1,
    exportSchema = true
)
abstract class KasirDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun syncOutboxDao(): SyncOutboxDao
    abstract fun paymentAllocationDao(): PaymentAllocationDao
}
