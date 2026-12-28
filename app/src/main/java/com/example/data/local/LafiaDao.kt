package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LafiaDao {

    @Query("SELECT * FROM announcements ORDER BY publishedAtMillis DESC")
    fun observeAllAnnouncements(): Flow<List<AnnouncementEntity>>

    @Query("SELECT * FROM announcements WHERE classification = :tag ORDER BY publishedAtMillis DESC")
    fun observeAnnouncementsByTag(tag: String): Flow<List<AnnouncementEntity>>

    @Query("SELECT id FROM announcements")
    suspend fun getAllAnnouncementIds(): List<String>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertNewAnnouncements(items: List<AnnouncementEntity>): List<Long>

    @Query("UPDATE announcements SET isRead = 1 WHERE isRead = 0")
    suspend fun markAllAnnouncementsRead()

    @Query("UPDATE announcements SET isRead = 1 WHERE id = :id")
    suspend fun markAnnouncementRead(id: String)

    @Query("SELECT COUNT(*) FROM announcements WHERE isRead = 0 AND classification = :tag")
    fun observeUnreadCountByTag(tag: String): Flow<Int>

    @Query("DELETE FROM announcements WHERE fetchedAtMillis < :cutoffMillis")
    suspend fun pruneOldAnnouncements(cutoffMillis: Long)

    // Month overrides (radio bulletins / verified exemptions)
    @Query("SELECT * FROM month_overrides ORDER BY monthKey ASC")
    fun observeAllOverrides(): Flow<List<MonthOverrideEntity>>

    @Query("SELECT * FROM month_overrides WHERE monthKey = :monthKey LIMIT 1")
    suspend fun getOverrideForMonth(monthKey: String): MonthOverrideEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOverride(override: MonthOverrideEntity)

    @Query("DELETE FROM month_overrides WHERE monthKey = :monthKey")
    suspend fun deleteOverride(monthKey: String)

    // Source check statuses
    @Query("SELECT * FROM source_statuses ORDER BY displayName ASC")
    fun observeSourceStatuses(): Flow<List<SourceStatusEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSourceStatus(status: SourceStatusEntity)
}
