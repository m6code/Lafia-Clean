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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.DateMath
import com.example.data.local.AlertPreferences
import com.example.data.local.AnnouncementEntity
import com.example.data.local.ClassificationTag
import com.example.ui.NoticeFilter
import com.example.ui.components.ClassificationBadge
import com.example.ui.components.openExternalUrl

@Composable
fun NoticesScreen(
    context: Context,
    notices: List<AnnouncementEntity>,
    selectedFilter: NoticeFilter,
    preferences: AlertPreferences,
    isRefreshing: Boolean,
    onSelectFilter: (NoticeFilter) -> Unit,
    onRefreshNow: () -> Unit,
    onMarkAllRead: () -> Unit,
    onMarkRead: (String) -> Unit,
    onApplyExemption: (AnnouncementEntity) -> Unit,
    onLogRadioForUpcoming: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val unreadCount = notices.count { !it.isRead }
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_radio_listen)
    } else null

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "PRESS & RADIO MONITOR",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "Notices",
                                style = MaterialTheme.typography.headlineLarge,
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (unreadCount > 0) {
                                IconButton(
                                    onClick = onMarkAllRead,
                                    modifier = Modifier.testTag("notices_mark_all_read"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.DoneAll,
                                        contentDescription = "Mark all notices read",
                                    )
                                }
                            }
                            IconButton(
                                onClick = onRefreshNow,
                                enabled = !isRefreshing,
                                modifier = Modifier.testTag("notices_refresh_button"),
                            ) {
                                if (isRefreshing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp,
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.Refresh,
                                        contentDescription = "Refresh outlets",
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        NoticeFilter.entries.forEach { filter ->
                            FilterChip(
                                selected = selectedFilter == filter,
                                onClick = { onSelectFilter(filter) },
                                label = { Text(filter.label) },
                                modifier = Modifier.testTag("notice_filter_${filter.name.lowercase()}"),
                            )
                        }
                    }

                    Text(
                        text = if (preferences.lastFullSyncMillis > 0L) {
                            "Last scanned live outlets: ${DateMath.formatDateTime(preferences.lastFullSyncMillis)}"
                        } else {
                            "Tap refresh to scan NBS 97.1 FM, Nasarawa State portal, and Nigeria news feeds."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (notices.isEmpty()) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            AsyncImage(
                                model = R.drawable.img_radio_listen,
                                contentDescription = stringResource(R.string.radio_empty_cd),
                                placeholder = previewPainter,
                                error = previewPainter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth(0.78f)
                                    .aspectRatio(4f / 3f)
                                    .clip(RoundedCornerShape(18.dp)),
                            )
                            Text(
                                text = when (selectedFilter) {
                                    NoticeFilter.EXEMPTION_SIGNAL -> "No exemption alerts found"
                                    NoticeFilter.ENFORCEMENT_NOTICE -> "No enforcement notices cached"
                                    NoticeFilter.ALL -> "No Nasarawa sanitation notices yet"
                                },
                                style = MaterialTheme.typography.titleLarge,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = if (selectedFilter == NoticeFilter.EXEMPTION_SIGNAL) {
                                    "None of the monitored feeds currently report a cancelled or exempted sanitation Saturday in Lafia. Radio announcements can still be logged directly."
                                } else {
                                    "Run a live check to pull public coverage from NBS Lafia, Nasarawa State press releases, and Nigerian news outlets."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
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
                                        .testTag("notices_empty_refresh"),
                                ) {
                                    Text(if (isRefreshing) "Checking…" else "Check Sources")
                                }
                                OutlinedButton(
                                    onClick = onLogRadioForUpcoming,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("notices_empty_log_radio"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Radio,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("Log Radio")
                                }
                            }
                        }
                    }
                }
            } else {
                items(notices, key = { it.id }) { notice ->
                    AnnouncementCard(
                        notice = notice,
                        onOpenLink = {
                            onMarkRead(notice.id)
                            openExternalUrl(context, notice.articleUrl)
                        },
                        onApplyExemption = {
                            onMarkRead(notice.id)
                            onApplyExemption(notice)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun AnnouncementCard(
    notice: AnnouncementEntity,
    onOpenLink: () -> Unit,
    onApplyExemption: () -> Unit,
) {
    val parsedTarget = DateMath.parseMonthKey(notice.targetMonthKey)
    val monthLabel = parsedTarget?.let { (y, m) -> DateMath.formatMonthYear(y, m) } ?: notice.targetMonthKey
    val isExemption = notice.classification == ClassificationTag.EXEMPTION_SIGNAL.name

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            width = if (!notice.isRead && isExemption) 1.5.dp else 1.dp,
            color = if (!notice.isRead && isExemption) {
                MaterialTheme.colorScheme.secondary.copy(alpha = 0.65f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            },
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenLink)
            .testTag("notice_card_${notice.id.take(8)}"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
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
                    if (!notice.isRead) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(MaterialTheme.colorScheme.secondary, CircleShape)
                        )
                    }
                    ClassificationBadge(classification = notice.classification)
                }
                Text(
                    text = DateMath.formatRelativeTime(notice.publishedAtMillis),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Text(
                text = notice.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )

            if (notice.summary.isNotBlank()) {
                Text(
                    text = notice.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = notice.sourceName,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "Applies near: $monthLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isExemption) {
                        TextButton(onClick = onApplyExemption) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Mark")
                        }
                    }
                    TextButton(onClick = onOpenLink) {
                        Text("Source")
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = "Open article",
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }
        }
    }
}
