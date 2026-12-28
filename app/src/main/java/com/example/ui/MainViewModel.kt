package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.LafiaCleanApp
import com.example.core.DateMath
import com.example.data.local.AlertPreferences
import com.example.data.local.AnnouncementEntity
import com.example.data.local.ClassificationTag
import com.example.data.local.RefreshSummary
import com.example.data.local.SanitationMonthRecord
import com.example.data.local.SourceStatusEntity
import com.example.notifications.NotificationHelper
import com.example.notifications.WorkScheduler
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class NoticeFilter(val label: String) {
    ALL("All"),
    EXEMPTION_SIGNAL("Exemptions"),
    ENFORCEMENT_NOTICE("Enforcement"),
}

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as LafiaCleanApp
    private val repository = app.container.repository

    private val _selectedYear = MutableStateFlow(DateMath.currentYear())
    val selectedYear: StateFlow<Int> = _selectedYear.asStateFlow()

    private val _noticeFilter = MutableStateFlow(NoticeFilter.ALL)
    val noticeFilter: StateFlow<NoticeFilter> = _noticeFilter.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _syncMessage = MutableStateFlow<String?>(null)
    val syncMessage: StateFlow<String?> = _syncMessage.asStateFlow()

    val nextUpcoming: StateFlow<SanitationMonthRecord?> = repository.observeNextUpcomingSaturday()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val yearSchedule: StateFlow<List<SanitationMonthRecord>> = _selectedYear
        .flatMapLatest { year -> repository.observeYearSchedule(year) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val rollingMonthlySchedule: StateFlow<List<SanitationMonthRecord>> =
        repository.observeYearSchedule(DateMath.currentYear())
            .combine(repository.observeYearSchedule(DateMath.currentYear() + 1)) { cur, next ->
                val curKey = DateMath.monthKey(
                    DateMath.currentYear(),
                    DateMath.currentMonthZeroBased() + 1,
                )
                (cur + next)
                    .filter { it.monthKey >= curKey }
                    .take(12)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentYearUpcomingExemptions: StateFlow<List<SanitationMonthRecord>> =
        repository.observeYearSchedule(DateMath.currentYear())
            .combine(repository.observeYearSchedule(DateMath.currentYear() + 1)) { cur, next ->
                (cur + next).filter {
                    !it.isPast && (it.isExempt || it.status.name == "REVIEW_EXEMPTION")
                }.take(6)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAnnouncements: StateFlow<List<AnnouncementEntity>> = repository.announcements
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredAnnouncements: StateFlow<List<AnnouncementEntity>> = combine(
        repository.announcements,
        _noticeFilter,
    ) { list, filter ->
        when (filter) {
            NoticeFilter.ALL -> list
            NoticeFilter.EXEMPTION_SIGNAL -> list.filter {
                it.classification == ClassificationTag.EXEMPTION_SIGNAL.name
            }
            NoticeFilter.ENFORCEMENT_NOTICE -> list.filter {
                it.classification == ClassificationTag.ENFORCEMENT_NOTICE.name
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sourceStatuses: StateFlow<List<SourceStatusEntity>> = repository.sourceStatuses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val preferences: StateFlow<AlertPreferences> = repository.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AlertPreferences())

    val unreadExemptionCount: StateFlow<Int> = repository.unreadExemptionCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    init {
        viewModelScope.launch {
            val prefs = repository.currentPreferences()
            val staleThreshold = 3L * 3_600_000L
            if (prefs.lastFullSyncMillis == 0L || System.currentTimeMillis() - prefs.lastFullSyncMillis > staleThreshold) {
                refreshNow(isAutomatic = true)
            }
        }
    }

    fun changeYear(delta: Int) {
        val target = (_selectedYear.value + delta).coerceIn(2024, 2035)
        _selectedYear.value = target
    }

    fun setNoticeFilter(filter: NoticeFilter) {
        _noticeFilter.value = filter
    }

    fun clearSyncMessage() {
        _syncMessage.value = null
    }

    fun refreshNow(isAutomatic: Boolean = false) {
        if (_isRefreshing.value) return
        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                val summary: RefreshSummary = repository.refreshAllSources()
                val prefs = repository.currentPreferences()
                if (prefs.notifyOnExemptions && summary.newExemptionNotices.isNotEmpty()) {
                    val first = summary.newExemptionNotices.first()
                    NotificationHelper.postExemptionAlert(
                        context = app,
                        title = "Possible Sanitation Exemption · Lafia",
                        body = "${first.title} (${first.sourceName}). Open app to verify.",
                        notificationId = 1001 + (first.id.hashCode() and 0x7FFF) % 500,
                    )
                }
                if (!isAutomatic) {
                    _syncMessage.value = when {
                        summary.errorSummary != null && summary.succeededSources == 0 ->
                            summary.errorSummary
                        summary.newExemptionNotices.isNotEmpty() ->
                            "Found ${summary.newExemptionNotices.size} new exemption notice(s). Review before travelling."
                        summary.newArticlesCount > 0 ->
                            "Updated from ${summary.succeededSources} outlet(s) · ${summary.newArticlesCount} new notice(s)."
                        else ->
                            "Checked ${summary.succeededSources} outlet(s) · No new exemption declared."
                    }
                }
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    fun saveRadioOverride(
        monthKey: String,
        isExempt: Boolean,
        stationOrSource: String,
        note: String,
        referenceUrl: String = "",
    ) {
        viewModelScope.launch {
            repository.saveRadioOverride(
                monthKey = monthKey,
                isExempt = isExempt,
                stationOrSource = stationOrSource,
                note = note,
                referenceUrl = referenceUrl,
            )
            _syncMessage.value = if (isExempt) {
                "Marked as No Sanitation ($stationOrSource)."
            } else {
                "Updated as Sanitation Confirmed."
            }
        }
    }

    fun clearRadioOverride(monthKey: String) {
        viewModelScope.launch {
            repository.clearRadioOverride(monthKey)
            _syncMessage.value = "Removed logged radio bulletin."
        }
    }

    fun markAllNoticesRead() {
        viewModelScope.launch {
            repository.markAllRead()
        }
    }

    fun markNoticeRead(id: String) {
        viewModelScope.launch {
            repository.markRead(id)
        }
    }

    fun setAutoCheckEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setAutoCheckEnabled(enabled)
            val interval = repository.currentPreferences().checkIntervalHours
            WorkScheduler.schedulePeriodicCheck(app, interval, enabled)
        }
    }

    fun setCheckIntervalHours(hours: Int) {
        viewModelScope.launch {
            repository.setCheckIntervalHours(hours)
            val enabled = repository.currentPreferences().autoCheckEnabled
            WorkScheduler.schedulePeriodicCheck(app, hours, enabled)
        }
    }

    fun setNotifyOnExemptions(enabled: Boolean) {
        viewModelScope.launch {
            repository.setNotifyOnExemptions(enabled)
        }
    }

    fun setNotifyDayBefore(enabled: Boolean) {
        viewModelScope.launch {
            repository.setNotifyDayBefore(enabled)
        }
    }

    fun markPermissionPromptSeen() {
        viewModelScope.launch {
            repository.setSeenPermissionPrompt(true)
        }
    }
}
