package com.example.ui.screens

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.DateMath
import com.example.data.local.AlertPreferences
import com.example.data.local.SanitationMonthRecord
import com.example.data.local.SanitationStatus
import com.example.data.local.SourceStatusEntity
import com.example.data.remote.OutletCatalog
import com.example.ui.components.StatusBadge
import com.example.ui.components.openExternalUrl
import com.example.ui.components.rememberStatusStyle
import com.example.ui.components.shareSanitationStatus
import com.example.ui.theme.LafiaTheme

@Composable
fun HomeScreen(
    context: Context,
    nextUpcoming: SanitationMonthRecord?,
    rollingMonthlySchedule: List<SanitationMonthRecord>,
    upcomingExemptions: List<SanitationMonthRecord>,
    sourceStatuses: List<SourceStatusEntity>,
    preferences: AlertPreferences,
    isRefreshing: Boolean,
    showPermissionBanner: Boolean,
    onRequestPermission: () -> Unit,
    onRefreshNow: () -> Unit,
    onOpenLogSheet: (SanitationMonthRecord) -> Unit,
    onOpenMonthDetail: (SanitationMonthRecord) -> Unit,
    onNavigateToCalendar: () -> Unit,
    onNavigateToNotices: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeSourcesCount = sourceStatuses.count { it.lastError == null && it.lastHttpCode in 200..299 }
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_lafia_morning)
    } else null

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Editorial Hero + Overlapping Primary Status Card
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(24.dp)),
                    ) {
                        AsyncImage(
                            model = R.drawable.img_lafia_morning,
                            contentDescription = stringResource(R.string.hero_banner_cd),
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        // Subtle botanical gradient scrim for text legibility
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colorStops = arrayOf(
                                            0f to Color.Black.copy(alpha = 0.42f),
                                            0.5f to Color.Black.copy(alpha = 0.14f),
                                            1f to Color(0xFF0A2E22).copy(alpha = 0.78f),
                                        )
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                color = Color(0xFF093528).copy(alpha = 0.78f),
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .background(Color(0xFF7AE5B6), CircleShape)
                                    )
                                    Text(
                                        text = stringResource(R.string.location_badge),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                    )
                                }
                            }
                            if (nextUpcoming != null) {
                                Surface(
                                    color = Color.Black.copy(alpha = 0.36f),
                                    shape = CircleShape,
                                ) {
                                    IconButton(
                                        onClick = { shareSanitationStatus(context, nextUpcoming) },
                                        modifier = Modifier.testTag("home_share_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Share,
                                            contentDescription = "Share next Saturday status",
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            }
                        }
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = 18.dp, end = 18.dp, bottom = 36.dp),
                        ) {
                            Text(
                                text = "LAFIA CLEAN",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFFFDE9F),
                            )
                            Text(
                                text = "Sanitation Exemption Watch",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                            )
                        }
                    }

                    if (nextUpcoming != null) {
                        val statusStyle = rememberStatusStyle(nextUpcoming.status)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp)
                                .offset(y = (-24).dp)
                                .clickable { onOpenMonthDetail(nextUpcoming) }
                                .testTag("next_saturday_hero_card"),
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp,
                            shadowElevation = 6.dp,
                            border = BorderStroke(
                                width = 1.dp,
                                color = statusStyle.accent.copy(alpha = 0.25f),
                            ),
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column {
                                        Text(
                                            text = "LAST SATURDAY OF ${nextUpcoming.monthName.uppercase()} ${nextUpcoming.year}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = DateMath.countdownLabel(
                                                daysUntil = nextUpcoming.daysFromToday,
                                                isCurrentlyActive = nextUpcoming.isCurrentlyActiveWindow,
                                                isExempt = nextUpcoming.isExempt,
                                            ).uppercase(),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = statusStyle.accent,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                    StatusBadge(status = nextUpcoming.status)
                                }

                                Text(
                                    text = DateMath.formatFullDate(nextUpcoming.saturdayStartMillis),
                                    style = MaterialTheme.typography.displaySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )

                                Text(
                                    text = when (nextUpcoming.status) {
                                        SanitationStatus.NO_SANITATION_DECLARED ->
                                            "Marked exempt from ${nextUpcoming.overrideSource}. ${nextUpcoming.overrideNote?.takeIf { it.isNotBlank() } ?: "Verify via local radio before travelling early."}"
                                        SanitationStatus.REVIEW_EXEMPTION ->
                                            "A monitored outlet mentioned a possible cancellation or exemption for ${nextUpcoming.monthName}. Tap to review the source link."
                                        else ->
                                            "No exemption declared yet. Movement is ordinarily restricted 7:00 AM – 10:00 AM in Lafia unless announced otherwise on radio."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            MaterialTheme.colorScheme.surfaceContainerLow,
                                            RoundedCornerShape(12.dp),
                                        )
                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Schedule,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            text = if (nextUpcoming.isExempt) "No 7–10 AM hold" else preferences.restrictionWindowLabel,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                    Text(
                                        text = if (preferences.lastFullSyncMillis > 0L) {
                                            "Checked ${DateMath.formatRelativeTime(preferences.lastFullSyncMillis)}"
                                        } else {
                                            "Not checked yet"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Button(
                                        onClick = onRefreshNow,
                                        enabled = !isRefreshing,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("home_check_now_button"),
                                    ) {
                                        if (isRefreshing) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(18.dp),
                                                strokeWidth = 2.dp,
                                                color = MaterialTheme.colorScheme.onPrimary,
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text("Checking…")
                                        } else {
                                            Icon(
                                                imageVector = Icons.Filled.Refresh,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp),
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text("Check Now")
                                        }
                                    }
                                    OutlinedButton(
                                        onClick = { onOpenLogSheet(nextUpcoming) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("home_log_radio_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Radio,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text("Log Radio")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Notification Permission Callout (Android 13+ contextual)
            item {
                AnimatedVisibility(visible = showPermissionBanner) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f), CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.NotificationsActive,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Get Exemption Alerts",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                                Text(
                                    text = "Be notified when a last Saturday is announced as exempt or cancelled.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                                )
                            }
                            Button(
                                onClick = onRequestPermission,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.secondary,
                                    contentColor = Color.White,
                                ),
                                contentPadding = PaddingValues(horizontal = 14.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("enable_notifications_button"),
                            ) {
                                Text("Enable")
                            }
                        }
                    }
                }
            }

            // Month-by-Month Check starting from the current month (e.g., Dec -> Jan -> Feb -> Mar)
            if (rollingMonthlySchedule.isNotEmpty()) {
                item {
                    val currentMonthKey = DateMath.monthKey(
                        DateMath.currentYear(),
                        DateMath.currentMonthZeroBased() + 1,
                    )
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Month-by-Month Check",
                                    style = MaterialTheme.typography.titleLarge,
                                )
                                Text(
                                    text = "Last Saturday of every month, starting ${rollingMonthlySchedule.first().monthName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            TextButton(
                                onClick = onNavigateToCalendar,
                                modifier = Modifier.testTag("home_all_months_button"),
                            ) {
                                Text("All 12")
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }

                        rollingMonthlySchedule.take(4).forEach { record ->
                            val style = rememberStatusStyle(record.status)
                            val dayNum = java.util.Calendar.getInstance(DateMath.lafiaTimeZone).apply {
                                timeInMillis = record.saturdayStartMillis
                            }.get(java.util.Calendar.DAY_OF_MONTH)
                            val isCurrentMonth = record.monthKey == currentMonthKey
                            val answerLine = when (record.status) {
                                SanitationStatus.NO_SANITATION_DECLARED, SanitationStatus.PAST_EXEMPT ->
                                    "Exempted — No sanitation (${record.overrideSource ?: "logged"})"
                                SanitationStatus.REVIEW_EXEMPTION ->
                                    "Possible exemption — check notice"
                                SanitationStatus.PAST_SANITATION ->
                                    "Not exempted — passed"
                                SanitationStatus.SANITATION_EXPECTED ->
                                    "Not exempted yet — sanitation expected"
                            }

                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(
                                    width = if (record.isNextUpcoming) 1.5.dp else 1.dp,
                                    color = if (record.isNextUpcoming) {
                                        MaterialTheme.colorScheme.primary
                                    } else if (record.isExempt) {
                                        style.accent.copy(alpha = 0.55f)
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant
                                    },
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenMonthDetail(record) }
                                    .testTag("home_month_row_${record.monthKey}"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(48.dp)
                                            .background(
                                                color = if (record.isNextUpcoming) {
                                                    MaterialTheme.colorScheme.primary
                                                } else {
                                                    style.container
                                                },
                                                shape = RoundedCornerShape(12.dp),
                                            )
                                            .padding(vertical = 6.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = record.monthShort,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (record.isNextUpcoming) {
                                                    MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                                } else {
                                                    style.onContainer.copy(alpha = 0.8f)
                                                },
                                            )
                                            Text(
                                                text = dayNum.toString(),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (record.isNextUpcoming) {
                                                    MaterialTheme.colorScheme.onPrimary
                                                } else {
                                                    style.onContainer
                                                },
                                            )
                                        }
                                    }

                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Text(
                                                text = "${record.monthName} ${record.year}",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                            )
                                            when {
                                                record.isNextUpcoming -> {
                                                    Box(
                                                        modifier = Modifier
                                                            .background(
                                                                MaterialTheme.colorScheme.secondaryContainer,
                                                                RoundedCornerShape(5.dp),
                                                            )
                                                            .padding(horizontal = 5.dp, vertical = 1.dp),
                                                    ) {
                                                        Text(
                                                            text = "NEXT",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                        )
                                                    }
                                                }
                                                isCurrentMonth -> {
                                                    Box(
                                                        modifier = Modifier
                                                            .background(
                                                                MaterialTheme.colorScheme.surfaceContainerHigh,
                                                                RoundedCornerShape(5.dp),
                                                            )
                                                            .padding(horizontal = 5.dp, vertical = 1.dp),
                                                    ) {
                                                        Text(
                                                            text = "THIS MONTH",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        Text(
                                            text = answerLine,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (record.isExempt || record.status == SanitationStatus.REVIEW_EXEMPTION) {
                                                style.accent
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }

                                    Icon(
                                        imageVector = style.icon,
                                        contentDescription = style.label,
                                        tint = style.accent,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Declared / Possible Exemptions Section
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Declared Exemptions",
                            style = MaterialTheme.typography.titleLarge,
                        )
                        TextButton(
                            onClick = onNavigateToCalendar,
                            modifier = Modifier.testTag("see_full_calendar_button"),
                        ) {
                            Text("Full Year")
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }

                    if (upcomingExemptions.isEmpty()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(14.dp)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        text = "No upcoming exemptions declared",
                                        style = MaterialTheme.typography.titleSmall,
                                    )
                                    Text(
                                        text = if (activeSourcesCount > 0) {
                                            "Monitoring $activeSourcesCount live outlet(s). Heard an exemption on NBS 97.1 FM? Log it so your calendar stays updated."
                                        } else {
                                            "Tap Check Now to scan public news outlets, or log a radio announcement directly."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    } else {
                        upcomingExemptions.forEach { record ->
                            val style = rememberStatusStyle(record.status)
                            Surface(
                                color = style.container,
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenMonthDetail(record) },
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Icon(
                                        imageVector = style.icon,
                                        contentDescription = null,
                                        tint = style.accent,
                                        modifier = Modifier.size(26.dp),
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = DateMath.formatFullDate(record.saturdayStartMillis),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = style.onContainer,
                                        )
                                        Text(
                                            text = record.overrideSource ?: "${record.matchingAnnouncements.size} outlet notice(s) to review",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = style.onContainer.copy(alpha = 0.85f),
                                        )
                                    }
                                    StatusBadge(status = record.status)
                                }
                            }
                        }
                    }
                }
            }

            // Local Radio & Government Broadcast Outlets Strip
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Lafia Broadcast Outlets",
                            style = MaterialTheme.typography.titleLarge,
                        )
                        TextButton(onClick = onNavigateToNotices) {
                            Text("Notices")
                        }
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(OutletCatalog.quickRadioStations, key = { it.id }) { station ->
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .width(220.dp)
                                    .clickable { openExternalUrl(context, station.webUrl) },
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(10.dp)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = if (station.frequencyTag != null) Icons.Filled.Radio else Icons.Outlined.Language,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                        station.frequencyTag?.let { freq ->
                                            Text(
                                                text = freq,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.secondary,
                                            )
                                        }
                                    }
                                    Text(
                                        text = station.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = station.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Text(
                                            text = "Open portal",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(13.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Concise civic disclaimer footer
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VerifiedUser,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "Independent public-info monitor — not affiliated with Nasarawa State Government, NASWAMSA, or NBS 97.1 FM. Always verify movement restrictions via official local radio.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
