package com.example.ui.screens

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.RssFeed
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.DateMath
import com.example.data.local.AlertPreferences
import com.example.data.local.SourceCategory
import com.example.data.local.SourceStatusEntity
import com.example.data.remote.OutletCatalog
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.LafiaTheme

@Composable
fun SourcesScreen(
    context: Context,
    preferences: AlertPreferences,
    sourceStatuses: List<SourceStatusEntity>,
    notificationsGranted: Boolean,
    isRefreshing: Boolean,
    onRequestPermission: () -> Unit,
    onRefreshNow: () -> Unit,
    onToggleAutoCheck: (Boolean) -> Unit,
    onChangeInterval: (Int) -> Unit,
    onToggleNotifyExemptions: (Boolean) -> Unit,
    onToggleNotifyDayBefore: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val statusById = sourceStatuses.associateBy { it.sourceId }
    val sc = LafiaTheme.statusColors

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "MONITORING & ALERTS",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "Sources & Alerts",
                        style = MaterialTheme.typography.headlineLarge,
                    )
                }
            }

            // Notification Preferences Card
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.NotificationsActive,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = "Alert Preferences",
                                    style = MaterialTheme.typography.titleLarge,
                                )
                            }
                            if (!notificationsGranted) {
                                Button(
                                    onClick = onRequestPermission,
                                    contentPadding = PaddingValues(horizontal = 12.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("sources_enable_notif_button"),
                                ) {
                                    Text("Allow")
                                }
                            }
                        }

                        PreferenceToggleRow(
                            title = "Background outlet checks",
                            subtitle = "Scan monitored outlets automatically in the background",
                            checked = preferences.autoCheckEnabled,
                            onCheckedChange = onToggleAutoCheck,
                            testTag = "toggle_auto_check",
                        )

                        if (preferences.autoCheckEnabled) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Check frequency",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(6 to "Every 6h", 12 to "Every 12h", 24 to "Daily").forEach { (hrs, label) ->
                                        FilterChip(
                                            selected = preferences.checkIntervalHours == hrs,
                                            onClick = { onChangeInterval(hrs) },
                                            label = { Text(label) },
                                            modifier = Modifier.testTag("interval_chip_$hrs"),
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        PreferenceToggleRow(
                            title = "Notify on exemption notices",
                            subtitle = "High-priority alert when a cancellation or waiver is detected",
                            checked = preferences.notifyOnExemptions,
                            onCheckedChange = onToggleNotifyExemptions,
                            testTag = "toggle_notify_exemptions",
                        )

                        PreferenceToggleRow(
                            title = "Day-before reminder",
                            subtitle = "Friday reminder ahead of each month's last Saturday",
                            checked = preferences.notifyDayBefore,
                            onCheckedChange = onToggleNotifyDayBefore,
                            testTag = "toggle_notify_day_before",
                        )
                    }
                }
            }

            // Live Monitored Sources Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Monitored Outlets",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Button(
                        onClick = onRefreshNow,
                        enabled = !isRefreshing,
                        contentPadding = PaddingValues(horizontal = 14.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("sources_refresh_all_button"),
                    ) {
                        if (isRefreshing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Scanning…")
                        } else {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Scan All")
                        }
                    }
                }
            }

            items(OutletCatalog.monitoredFeeds, key = { it.id }) { outlet ->
                val status = statusById[outlet.id]
                val isHealthy = status != null && status.lastError == null && status.lastHttpCode in 200..299
                val hasChecked = status != null && status.lastCheckedMillis > 0L

                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { openExternalUrl(context, outlet.webUrl) },
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = when (outlet.category) {
                                    SourceCategory.RADIO -> Icons.Filled.Radio
                                    SourceCategory.GOVERNMENT -> Icons.Outlined.Language
                                    SourceCategory.NEWS_FEED -> Icons.Outlined.RssFeed
                                },
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = outlet.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f),
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = "Open outlet",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp),
                                )
                            }

                            Text(
                                text = outlet.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                val badgeBg = when {
                                    !hasChecked -> MaterialTheme.colorScheme.surfaceContainerHigh
                                    isHealthy -> sc.exemptContainer
                                    else -> sc.restrictedContainer
                                }
                                val badgeFg = when {
                                    !hasChecked -> MaterialTheme.colorScheme.onSurfaceVariant
                                    isHealthy -> sc.onExemptContainer
                                    else -> sc.onRestrictedContainer
                                }
                                val badgeText = when {
                                    !hasChecked -> "Not checked"
                                    isHealthy -> "Live · HTTP ${status.lastHttpCode}"
                                    else -> status.lastError ?: "Unavailable"
                                }
                                Surface(
                                    color = badgeBg,
                                    shape = RoundedCornerShape(6.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = when {
                                                !hasChecked -> Icons.Filled.Schedule
                                                isHealthy -> Icons.Filled.CheckCircle
                                                else -> Icons.Filled.ErrorOutline
                                            },
                                            contentDescription = null,
                                            tint = badgeFg,
                                            modifier = Modifier.size(12.dp),
                                        )
                                        Text(
                                            text = badgeText,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = badgeFg,
                                        )
                                    }
                                }
                                if (hasChecked) {
                                    Text(
                                        text = "${DateMath.formatRelativeTime(status.lastCheckedMillis)} · ${status.lastItemCount} matched",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Independent Utility Disclaimer (Creator Program compliance)
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.VerifiedUser,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Text(
                                text = stringResource(R.string.disclaimer_title),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Text(
                            text = stringResource(R.string.disclaimer_body),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PreferenceToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
        )
    }
}
