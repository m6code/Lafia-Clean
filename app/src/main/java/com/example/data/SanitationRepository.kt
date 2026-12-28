package com.example.data

import com.example.core.DateMath
import com.example.data.local.AlertPreferences
import com.example.data.local.AnnouncementEntity
import com.example.data.local.ClassificationTag
import com.example.data.local.LafiaDao
import com.example.data.local.MonthOverrideEntity
import com.example.data.local.PreferencesRepository
import com.example.data.local.RefreshSummary
import com.example.data.local.SanitationMonthRecord
import com.example.data.local.SanitationStatus
import com.example.data.local.SourceStatusEntity
import com.example.data.remote.OutletCatalog
import com.example.data.remote.RssFetcherAndAnalyzer
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class SanitationRepository(
    private val dao: LafiaDao,
    private val prefs: PreferencesRepository,
    private val fetcher: RssFetcherAndAnalyzer = RssFetcherAndAnalyzer(),
) {

    val announcements: Flow<List<AnnouncementEntity>> = dao.observeAllAnnouncements()

    val overrides: Flow<List<MonthOverrideEntity>> = dao.observeAllOverrides()

    val sourceStatuses: Flow<List<SourceStatusEntity>> = dao.observeSourceStatuses()

    val preferences: Flow<AlertPreferences> = prefs.preferences

    val unreadExemptionCount: Flow<Int> =
        dao.observeUnreadCountByTag(ClassificationTag.EXEMPTION_SIGNAL.name)

    fun observeYearSchedule(year: Int): Flow<List<SanitationMonthRecord>> {
        return combine(announcements, overrides) { allAnnouncements, allOverrides ->
            buildYearSchedule(year, allAnnouncements, allOverrides)
        }
    }

    fun observeNextUpcomingSaturday(): Flow<SanitationMonthRecord> {
        return combine(announcements, overrides) { allAnnouncements, allOverrides ->
            val (nextYear, nextMonth) = DateMath.nextLastSaturday()
            val list = buildYearSchedule(nextYear, allAnnouncements, allOverrides)
            list.firstOrNull { it.monthOneBased == nextMonth } ?: list.first()
        }
    }

    private fun buildYearSchedule(
        year: Int,
        allAnnouncements: List<AnnouncementEntity>,
        allOverrides: List<MonthOverrideEntity>,
    ): List<SanitationMonthRecord> {
        val overrideByMonth = allOverrides.associateBy { it.monthKey }
        val announcementsByMonth = allAnnouncements.groupBy { it.targetMonthKey }
        val (upcomingYear, upcomingMonth) = DateMath.nextLastSaturday()
        val nowMillis = System.currentTimeMillis()

        return (1..12).map { month ->
            val key = DateMath.monthKey(year, month)
            val satStart = DateMath.lastSaturdayStartMillis(year, month)
            val daysUntil = DateMath.daysFromToday(satStart)
            val activeWindow = DateMath.isCurrentlyRestrictedWindow(year, month, nowMillis)
            val override = overrideByMonth[key]
            val matching = announcementsByMonth[key].orEmpty()
            val hasExemptionNotice = matching.any {
                it.classification == ClassificationTag.EXEMPTION_SIGNAL.name
            }

            val isPast = daysUntil < 0 || (daysUntil == 0 && nowMillis > DateMath.restrictionEndMillis(year, month))

            val status = when {
                override != null && override.isExempt -> {
                    if (isPast) SanitationStatus.PAST_EXEMPT else SanitationStatus.NO_SANITATION_DECLARED
                }
                override != null && !override.isExempt -> {
                    if (isPast) SanitationStatus.PAST_SANITATION else SanitationStatus.SANITATION_EXPECTED
                }
                hasExemptionNotice -> {
                    if (isPast) SanitationStatus.PAST_EXEMPT else SanitationStatus.REVIEW_EXEMPTION
                }
                else -> {
                    if (isPast) SanitationStatus.PAST_SANITATION else SanitationStatus.SANITATION_EXPECTED
                }
            }

            SanitationMonthRecord(
                monthKey = key,
                year = year,
                monthOneBased = month,
                monthName = DateMath.formatMonthName(year, month),
                monthShort = DateMath.formatMonthShort(year, month),
                saturdayStartMillis = satStart,
                daysFromToday = daysUntil,
                isCurrentlyActiveWindow = activeWindow,
                status = status,
                overrideNote = override?.note,
                overrideSource = override?.stationOrSource,
                overrideUrl = override?.referenceUrl,
                overrideUpdatedMillis = override?.updatedAtMillis,
                matchingAnnouncements = matching,
                isNextUpcoming = (year == upcomingYear && month == upcomingMonth),
            )
        }
    }

    suspend fun refreshAllSources(): RefreshSummary {
        val now = System.currentTimeMillis()
        val existingIds = dao.getAllAnnouncementIds().toSet()

        val outcomes = coroutineScope {
            OutletCatalog.monitoredFeeds.map { outlet ->
                async { fetcher.fetchOutlet(outlet) }
            }.awaitAll()
        }

        var succeeded = 0
        var failed = 0
        val collected = mutableListOf<AnnouncementEntity>()
        val errorMessages = mutableListOf<String>()

        for (outcome in outcomes) {
            val isOk = outcome.errorMessage == null && outcome.httpCode in 200..299
            if (isOk) {
                succeeded++
                collected.addAll(outcome.relevantItems)
            } else {
                failed++
                outcome.errorMessage?.let { errorMessages.add("${outcome.outlet.name}: $it") }
            }

            dao.upsertSourceStatus(
                SourceStatusEntity(
                    sourceId = outcome.outlet.id,
                    displayName = outcome.outlet.name,
                    category = outcome.outlet.category.label,
                    feedUrl = outcome.outlet.feedUrl,
                    webUrl = outcome.outlet.webUrl,
                    lastCheckedMillis = now,
                    lastSuccessMillis = if (isOk) now else 0L,
                    lastHttpCode = outcome.httpCode,
                    lastItemCount = outcome.relevantItems.size,
                    lastError = outcome.errorMessage,
                )
            )
        }

        val uniqueCollected = collected.distinctBy { it.id }
        val newItems = uniqueCollected.filter { it.id !in existingIds }
        if (newItems.isNotEmpty()) {
            dao.insertNewAnnouncements(newItems)
        }

        // Keep DB neat: drop fetched items older than ~18 months
        val eighteenMonthsAgo = now - (540L * 86_400_000L)
        dao.pruneOldAnnouncements(eighteenMonthsAgo)

        prefs.setLastFullSyncMillis(now)

        val newExemptions = newItems.filter {
            it.classification == ClassificationTag.EXEMPTION_SIGNAL.name
        }

        val errorSummary = when {
            succeeded == 0 && errorMessages.isNotEmpty() ->
                "Could not reach live outlets right now. Check your internet connection."
            failed > 0 ->
                "$succeeded of ${outcomes.size} outlets responded."
            else -> null
        }

        return RefreshSummary(
            succeededSources = succeeded,
            failedSources = failed,
            totalArticlesStored = uniqueCollected.size,
            newArticlesCount = newItems.size,
            newExemptionNotices = newExemptions,
            timestampMillis = now,
            errorSummary = errorSummary,
        )
    }

    suspend fun saveRadioOverride(
        monthKey: String,
        isExempt: Boolean,
        stationOrSource: String,
        note: String,
        referenceUrl: String = "",
    ) {
        dao.upsertOverride(
            MonthOverrideEntity(
                monthKey = monthKey,
                isExempt = isExempt,
                stationOrSource = stationOrSource.ifBlank { "Radio Bulletin" },
                note = note.trim(),
                referenceUrl = referenceUrl.trim(),
                updatedAtMillis = System.currentTimeMillis(),
            )
        )
    }

    suspend fun clearRadioOverride(monthKey: String) {
        dao.deleteOverride(monthKey)
    }

    suspend fun markAllRead() = dao.markAllAnnouncementsRead()
    suspend fun markRead(id: String) = dao.markAnnouncementRead(id)

    suspend fun setAutoCheckEnabled(enabled: Boolean) = prefs.setAutoCheckEnabled(enabled)
    suspend fun setCheckIntervalHours(hours: Int) = prefs.setCheckIntervalHours(hours)
    suspend fun setNotifyOnExemptions(enabled: Boolean) = prefs.setNotifyOnExemptions(enabled)
    suspend fun setNotifyDayBefore(enabled: Boolean) = prefs.setNotifyDayBefore(enabled)
    suspend fun setSeenPermissionPrompt(seen: Boolean) = prefs.setSeenPermissionPrompt(seen)
    suspend fun currentPreferences(): AlertPreferences = prefs.currentPreferences()
    suspend fun getLastReminderMonthKey(): String? = prefs.getLastReminderMonthKey()
    suspend fun setLastReminderMonthKey(key: String) = prefs.setLastReminderMonthKey(key)
    suspend fun getOverrideForMonth(key: String): MonthOverrideEntity? = dao.getOverrideForMonth(key)
}
