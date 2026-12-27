package id.justfazz.kasir.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** Durable work queue. Rows are acknowledged only after the remote write succeeds. */
@Entity(
    tableName = "sync_outbox",
    indices = [Index(value = ["aggregateType", "aggregateId", "operation"], unique = true), Index("createdAtEpochMillis")]
)
data class SyncOutboxEntity(
    @PrimaryKey val id: String,
    val aggregateType: String,
    val aggregateId: String,
    val operation: String,
    val createdAtEpochMillis: Long,
    val attempts: Int = 0,
    val lastError: String? = null
)
