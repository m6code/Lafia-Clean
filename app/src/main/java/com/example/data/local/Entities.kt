package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "announcements")
data class AnnouncementEntity(
    @PrimaryKey val id: String,
    val title: String,
    val summary: String,
    val sourceName: String,
    val sourceId: String,
    val articleUrl: String,
    val publishedAtMillis: Long,
    val fetchedAtMillis: Long,
    val classification: String, // ClassificationTag.name
    val targetMonthKey: String,
    val isRead: Boolean = false,
)

@Entity(tableName = "month_overrides")
data class MonthOverrideEntity(
    @PrimaryKey val monthKey: String,
    val isExempt: Boolean,
    val stationOrSource: String,
    val note: String,
    val referenceUrl: String = "",
    val updatedAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "source_statuses")
data class SourceStatusEntity(
    @PrimaryKey val sourceId: String,
    val displayName: String,
    val category: String,
    val feedUrl: String,
    val webUrl: String,
    val lastCheckedMillis: Long = 0L,
    val lastSuccessMillis: Long = 0L,
    val lastHttpCode: Int = 0,
    val lastItemCount: Int = 0,
    val lastError: String? = null,
)
