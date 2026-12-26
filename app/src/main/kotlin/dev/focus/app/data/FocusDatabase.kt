package dev.focus.app.data

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Upsert

@Entity(tableName = "attempt", indices = [Index("at")])
data class AttemptRow(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val at: Long,
    val screen: String,
    val outcome: String,
    @ColumnInfo(name = "waited_seconds") val waitedSeconds: Int,
)

@Entity(tableName = "usage_block", indices = [Index("started_at")])
data class UsageRow(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val kind: String,
    @ColumnInfo(name = "started_at") val startedAt: Long,
    val seconds: Long,
)

@Entity(tableName = "rule")
data class RuleRow(@PrimaryKey val key: String, val value: Int)

@Entity(tableName = "change_request")
data class RequestRow(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "rule_key") val ruleKey: String,
    @ColumnInfo(name = "old_value") val oldValue: Int,
    @ColumnInfo(name = "new_value") val newValue: Int,
    @ColumnInfo(name = "requested_at") val requestedAt: Long,
    val status: String,
)

/** Days on which the service was off for a while, so their numbers are too low. */
@Entity(tableName = "incomplete_day")
data class IncompleteDayRow(@PrimaryKey @ColumnInfo(name = "epoch_day") val epochDay: Long)

/** App versions in which a screen was not recognised. */
@Entity(tableName = "unknown_screen", primaryKeys = ["app", "version"])
data class UnknownScreenRow(val app: String, val version: String, val at: Long)

/** Single values: clock, waking, first day, switches. */
@Entity(tableName = "meta")
data class MetaRow(@PrimaryKey val key: String, val value: String)

@Dao
interface FocusDao {
    @Insert fun insert(row: AttemptRow): Long
    @Query("UPDATE attempt SET outcome = :outcome, waited_seconds = :waited WHERE id = :id")
    fun resolveAttempt(id: Long, outcome: String, waited: Int)
    @Query("SELECT * FROM attempt WHERE at >= :from AND at < :to ORDER BY at")
    fun attempts(from: Long, to: Long): List<AttemptRow>

    @Insert fun insert(row: UsageRow): Long
    @Query("UPDATE usage_block SET seconds = :seconds WHERE id = :id")
    fun setUsageSeconds(id: Long, seconds: Long)
    @Query("SELECT * FROM usage_block WHERE started_at < :to AND started_at + seconds * 1000 >= :from ORDER BY started_at")
    fun usage(from: Long, to: Long): List<UsageRow>

    @Query("SELECT * FROM rule") fun rules(): List<RuleRow>
    @Upsert fun upsert(rows: List<RuleRow>)

    @Query("SELECT * FROM change_request ORDER BY id") fun requests(): List<RequestRow>
    @Insert fun insert(row: RequestRow): Long
    @Query("UPDATE change_request SET status = :status WHERE id = :id") fun setRequestStatus(id: Long, status: String)

    @Upsert fun upsert(row: IncompleteDayRow)
    @Query("SELECT * FROM incomplete_day") fun incompleteDays(): List<IncompleteDayRow>

    @Upsert fun upsert(row: UnknownScreenRow)
    @Query("SELECT * FROM unknown_screen ORDER BY at DESC") fun unknownScreens(): List<UnknownScreenRow>

    @Upsert fun upsert(row: MetaRow)
    @Query("SELECT value FROM meta WHERE `key` = :key") fun meta(key: String): String?
    @Query("SELECT * FROM meta WHERE `key` >= :from AND `key` < :to") fun metaBetween(from: String, to: String): List<MetaRow>
}

/** Any change here needs a new version and a migration: history is never dropped. */
@Database(
    version = 1,
    entities = [
        AttemptRow::class, UsageRow::class, RuleRow::class, RequestRow::class,
        IncompleteDayRow::class, UnknownScreenRow::class, MetaRow::class,
    ],
)
abstract class FocusDatabase : RoomDatabase() {
    abstract fun dao(): FocusDao
}
