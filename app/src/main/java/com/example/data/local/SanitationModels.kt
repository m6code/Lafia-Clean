package com.example.data.local

enum class SanitationStatus {
    SANITATION_EXPECTED,
    REVIEW_EXEMPTION,
    NO_SANITATION_DECLARED,
    PAST_SANITATION,
    PAST_EXEMPT,
}

enum class ClassificationTag {
    EXEMPTION_SIGNAL,
    ENFORCEMENT_NOTICE,
    GENERAL_UPDATE,
}

enum class SourceCategory(val label: String) {
    RADIO("Radio Portal"),
    GOVERNMENT("Gov Portal"),
    NEWS_FEED("News Monitor"),
}

data class MonitoredOutlet(
    val id: String,
    val name: String,
    val subtitle: String,
    val category: SourceCategory,
    val feedUrl: String,
    val webUrl: String,
    val frequencyTag: String? = null,
)

data class SanitationMonthRecord(
    val monthKey: String,
    val year: Int,
    val monthOneBased: Int,
    val monthName: String,
    val monthShort: String,
    val saturdayStartMillis: Long,
    val daysFromToday: Int,
    val isCurrentlyActiveWindow: Boolean,
    val status: SanitationStatus,
    val overrideNote: String?,
    val overrideSource: String?,
    val overrideUrl: String?,
    val overrideUpdatedMillis: Long?,
    val matchingAnnouncements: List<AnnouncementEntity>,
    val isNextUpcoming: Boolean,
) {
    val isExempt: Boolean
        get() = status == SanitationStatus.NO_SANITATION_DECLARED || status == SanitationStatus.PAST_EXEMPT

    val isPast: Boolean
        get() = status == SanitationStatus.PAST_SANITATION || status == SanitationStatus.PAST_EXEMPT

    val hasOverride: Boolean
        get() = overrideSource != null
}

data class AlertPreferences(
    val autoCheckEnabled: Boolean = true,
    val checkIntervalHours: Int = 6,
    val notifyOnExemptions: Boolean = true,
    val notifyDayBefore: Boolean = true,
    val restrictionWindowLabel: String = "7:00 AM – 10:00 AM",
    val lastFullSyncMillis: Long = 0L,
    val hasSeenPermissionPrompt: Boolean = false,
)

data class RefreshSummary(
    val succeededSources: Int,
    val failedSources: Int,
    val totalArticlesStored: Int,
    val newArticlesCount: Int,
    val newExemptionNotices: List<AnnouncementEntity>,
    val timestampMillis: Long,
    val errorSummary: String? = null,
)
