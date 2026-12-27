package id.justfazz.kasir.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface PaymentAllocationDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAll(allocations: List<PaymentAllocationEntity>)

    @Query("SELECT * FROM payment_allocations WHERE transactionId = :transactionId ORDER BY paymentMethod ASC")
    suspend fun findForTransaction(transactionId: String): List<PaymentAllocationEntity>

    @Query("SELECT COALESCE(SUM(amountRupiah), 0) FROM payment_allocations WHERE transactionId = :transactionId")
    suspend fun totalForTransaction(transactionId: String): Long
}
