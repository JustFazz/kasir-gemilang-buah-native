package id.justfazz.kasir.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface SyncOutboxDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun enqueue(item: SyncOutboxEntity): Long

    @Query("SELECT * FROM sync_outbox ORDER BY createdAtEpochMillis ASC LIMIT :limit")
    suspend fun nextBatch(limit: Int = 100): List<SyncOutboxEntity>

    @Query("DELETE FROM sync_outbox WHERE id = :id")
    suspend fun acknowledge(id: String): Int

    @Query("UPDATE sync_outbox SET attempts = attempts + 1, lastError = :error WHERE id = :id")
    suspend fun recordFailure(id: String, error: String): Int

    @Query("SELECT COUNT(*) FROM sync_outbox")
    suspend fun count(): Int
}
