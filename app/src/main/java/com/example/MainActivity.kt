package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Radio
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.core.DateMath
import com.example.data.local.AnnouncementEntity
import com.example.data.local.SanitationMonthRecord
import com.example.notifications.NotificationHelper
import com.example.ui.MainViewModel
import com.example.ui.components.MonthDetailSheet
import com.example.ui.components.RadioOverrideSheet
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NoticesScreen
import com.example.ui.screens.SourcesScreen
import com.example.ui.theme.LafiaCleanTheme

private object Routes {
    const val HOME = "home"
    const val CALENDAR = "calendar"
    const val NOTICES = "notices"
    const val SOURCES = "sources"
}

private data class NavDestinationItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val TopDestinations = listOf(
    NavDestinationItem(Routes.HOME, "Status", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    NavDestinationItem(Routes.CALENDAR, "Calendar", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth, "nav_calendar"),
    NavDestinationItem(Routes.NOTICES, "Notices", Icons.Filled.Notifications, Icons.Outlined.Notifications, "nav_notices"),
    NavDestinationItem(Routes.SOURCES, "Sources", Icons.Filled.Radio, Icons.Outlined.Radio, "nav_sources"),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val initialTab = intent?.getStringExtra(NotificationHelper.EXTRA_OPEN_TAB)
        setContent {
            LafiaCleanTheme {
                LafiaCleanRoot(initialTab = initialTab)
            }
        }
    }
}

@Composable
private fun LafiaCleanRoot(
    initialTab: String?,
    viewModel: MainViewModel = viewModel(),
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val nextUpcoming by viewModel.nextUpcoming.collectAsStateWithLifecycle()
    val selectedYear by viewModel.selectedYear.collectAsStateWithLifecycle()
    val yearSchedule by viewModel.yearSchedule.collectAsStateWithLifecycle()
    val rollingMonthlySchedule by viewModel.rollingMonthlySchedule.collectAsStateWithLifecycle()
    val upcomingExemptions by viewModel.currentYearUpcomingExemptions.collectAsStateWithLifecycle()
    val notices by viewModel.filteredAnnouncements.collectAsStateWithLifecycle()
    val noticeFilter by viewModel.noticeFilter.collectAsStateWithLifecycle()
    val sourceStatuses by viewModel.sourceStatuses.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val unreadExemptions by viewModel.unreadExemptionCount.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val syncMessage by viewModel.syncMessage.collectAsStateWithLifecycle()

    var notificationsGranted by remember {
        mutableStateOf(NotificationHelper.hasNotificationPermission(context))
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        notificationsGranted = granted
        viewModel.markPermissionPromptSeen()
    }

    val requestNotifications: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            notificationsGranted = NotificationHelper.hasNotificationPermission(context)
        }
    }

    var detailSheetRecord by remember { mutableStateOf<SanitationMonthRecord?>(null) }
    var logSheetState by remember { mutableStateOf<LogSheetPayload?>(null) }

    LaunchedEffect(initialTab) {
        if (initialTab == Routes.NOTICES) {
            navController.navigate(Routes.NOTICES) {
                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    LaunchedEffect(syncMessage) {
        syncMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSyncMessage()
        }
    }

    val navigateTop: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val openLogForAnnouncement: (AnnouncementEntity) -> Unit = { notice ->
        val parsed = DateMath.parseMonthKey(notice.targetMonthKey)
        val matched = yearSchedule.firstOrNull { it.monthKey == notice.targetMonthKey }
            ?: rollingMonthlySchedule.firstOrNull { it.monthKey == notice.targetMonthKey }
            ?: nextUpcoming
            ?: parsed?.let { (y, m) ->
                SanitationMonthRecord(
                    monthKey = notice.targetMonthKey,
                    year = y,
                    monthOneBased = m,
                    monthName = DateMath.formatMonthName(y, m),
                    monthShort = DateMath.formatMonthShort(y, m),
                    saturdayStartMillis = DateMath.lastSaturdayStartMillis(y, m),
                    daysFromToday = DateMath.daysFromToday(DateMath.lastSaturdayStartMillis(y, m)),
                    isCurrentlyActiveWindow = false,
                    status = com.example.data.local.SanitationStatus.REVIEW_EXEMPTION,
                    overrideNote = null,
                    overrideSource = null,
                    overrideUrl = null,
                    overrideUpdatedMillis = null,
                    matchingAnnouncements = listOf(notice),
                    isNextUpcoming = false,
                )
            }
        if (matched != null) {
            logSheetState = LogSheetPayload(
                record = matched,
                initialExempt = true,
                initialStation = notice.sourceName,
                initialNote = notice.title,
                initialUrl = notice.articleUrl,
            )
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 3.dp,
                    ) {
                        TopDestinations.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTop(dest.route) },
                                icon = {
                                    if (dest.route == Routes.NOTICES && unreadExemptions > 0) {
                                        BadgedBox(
                                            badge = { Badge { Text(unreadExemptions.toString()) } },
                                        ) {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label,
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label,
                                        )
                                    }
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets(0, 0, 0, 0)),
                    ) {
                        Spacer(Modifier.weight(1f))
                        TopDestinations.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTop(dest.route) },
                                icon = {
                                    if (dest.route == Routes.NOTICES && unreadExemptions > 0) {
                                        BadgedBox(
                                            badge = { Badge { Text(unreadExemptions.toString()) } },
                                        ) {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label,
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label,
                                        )
                                    }
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                        Spacer(Modifier.weight(1f))
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = Routes.HOME,
                    modifier = Modifier.weight(1f),
                ) {
                    composable(Routes.HOME) {
                        HomeScreen(
                            context = context,
                            nextUpcoming = nextUpcoming,
                            rollingMonthlySchedule = rollingMonthlySchedule,
                            upcomingExemptions = upcomingExemptions,
                            sourceStatuses = sourceStatuses,
                            preferences = preferences,
                            isRefreshing = isRefreshing,
                            showPermissionBanner = !notificationsGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU,
                            onRequestPermission = requestNotifications,
                            onRefreshNow = { viewModel.refreshNow() },
                            onOpenLogSheet = { record ->
                                logSheetState = LogSheetPayload(record = record)
                            },
                            onOpenMonthDetail = { record ->
                                detailSheetRecord = record
                            },
                            onNavigateToCalendar = { navigateTop(Routes.CALENDAR) },
                            onNavigateToNotices = { navigateTop(Routes.NOTICES) },
                        )
                    }
                    composable(Routes.CALENDAR) {
                        CalendarScreen(
                            selectedYear = selectedYear,
                            yearSchedule = yearSchedule,
                            onChangeYear = viewModel::changeYear,
                            onSelectMonth = { record -> detailSheetRecord = record },
                        )
                    }
                    composable(Routes.NOTICES) {
                        NoticesScreen(
                            context = context,
                            notices = notices,
                            selectedFilter = noticeFilter,
                            preferences = preferences,
                            isRefreshing = isRefreshing,
                            onSelectFilter = viewModel::setNoticeFilter,
                            onRefreshNow = { viewModel.refreshNow() },
                            onMarkAllRead = viewModel::markAllNoticesRead,
                            onMarkRead = viewModel::markNoticeRead,
                            onApplyExemption = openLogForAnnouncement,
                            onLogRadioForUpcoming = {
                                nextUpcoming?.let { logSheetState = LogSheetPayload(record = it) }
                            },
                        )
                    }
                    composable(Routes.SOURCES) {
                        SourcesScreen(
                            context = context,
                            preferences = preferences,
                            sourceStatuses = sourceStatuses,
                            notificationsGranted = notificationsGranted,
                            isRefreshing = isRefreshing,
                            onRequestPermission = requestNotifications,
                            onRefreshNow = { viewModel.refreshNow() },
                            onToggleAutoCheck = viewModel::setAutoCheckEnabled,
                            onChangeInterval = viewModel::setCheckIntervalHours,
                            onToggleNotifyExemptions = viewModel::setNotifyOnExemptions,
                            onToggleNotifyDayBefore = viewModel::setNotifyDayBefore,
                        )
                    }
                }
            }
        }
    }

    detailSheetRecord?.let { record ->
        MonthDetailSheet(
            record = record,
            context = context,
            onDismiss = { detailSheetRecord = null },
            onOpenLogSheet = {
                logSheetState = LogSheetPayload(record = record)
            },
            onApplyAnnouncement = openLogForAnnouncement,
        )
    }

    logSheetState?.let { payload ->
        RadioOverrideSheet(
            record = payload.record,
            initialExempt = payload.initialExempt,
            initialStation = payload.initialStation ?: "NBS 97.1 FM Lafia",
            initialNote = payload.initialNote.orEmpty(),
            initialUrl = payload.initialUrl.orEmpty(),
            onDismiss = { logSheetState = null },
            onSave = { isExempt, station, note, url ->
                viewModel.saveRadioOverride(
                    monthKey = payload.record.monthKey,
                    isExempt = isExempt,
                    stationOrSource = station,
                    note = note,
                    referenceUrl = url,
                )
            },
            onClear = {
                viewModel.clearRadioOverride(payload.record.monthKey)
            },
        )
    }
}

private data class LogSheetPayload(
    val record: SanitationMonthRecord,
    val initialExempt: Boolean = true,
    val initialStation: String? = null,
    val initialNote: String? = null,
    val initialUrl: String? = null,
)
