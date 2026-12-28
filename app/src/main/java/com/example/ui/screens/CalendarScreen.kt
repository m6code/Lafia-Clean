package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.DateMath
import com.example.data.local.SanitationMonthRecord
import com.example.data.local.SanitationStatus
import com.example.ui.components.StatusBadge
import com.example.ui.components.rememberStatusStyle
import com.example.ui.theme.LafiaTheme
import java.util.Calendar

private enum class CalendarFilter(val label: String) {
    ALL("All Months"),
    EXEMPT_ONLY("Exempted"),
    REVIEW_ONLY("Review"),
}

@Composable
fun CalendarScreen(
    selectedYear: Int,
    yearSchedule: List<SanitationMonthRecord>,
    onChangeYear: (Int) -> Unit,
    onSelectMonth: (SanitationMonthRecord) -> Unit,
    modifier: Modifier = Modifier,
) {
    val upcomingCount = yearSchedule.count { !it.isPast }
    val exemptCount = yearSchedule.count { it.isExempt }
    val reviewCount = yearSchedule.count { it.status == SanitationStatus.REVIEW_EXEMPTION }
    val sc = LafiaTheme.statusColors
    var selectedFilter by remember { mutableStateOf(CalendarFilter.ALL) }
    val displayedMonths = remember(yearSchedule, selectedFilter) {
        when (selectedFilter) {
            CalendarFilter.ALL -> yearSchedule
            CalendarFilter.EXEMPT_ONLY -> yearSchedule.filter { it.isExempt }
            CalendarFilter.REVIEW_ONLY -> yearSchedule.filter { it.status == SanitationStatus.REVIEW_EXEMPTION }
        }
    }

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
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "EVERY MONTH'S LAST SATURDAY",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "Monthly Status",
                                style = MaterialTheme.typography.headlineLarge,
                            )
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onChangeYear(-1) },
                                    modifier = Modifier.testTag("calendar_prev_year"),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                        contentDescription = "Previous year",
                                    )
                                }
                                Text(
                                    text = selectedYear.toString(),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 4.dp),
                                )
                                IconButton(
                                    onClick = { onChangeYear(1) },
                                    modifier = Modifier.testTag("calendar_next_year"),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = "Next year",
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        KpiMiniCard(
                            label = "Upcoming",
                            value = upcomingCount.toString(),
                            containerColor = MaterialTheme.colorScheme.surface,
                            accentColor = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f),
                        )
                        KpiMiniCard(
                            label = "Exempt",
                            value = exemptCount.toString(),
                            containerColor = if (exemptCount > 0) sc.exemptContainer else MaterialTheme.colorScheme.surface,
                            accentColor = sc.exemptAccent,
                            modifier = Modifier.weight(1f),
                        )
                        KpiMiniCard(
                            label = "To Review",
                            value = reviewCount.toString(),
                            containerColor = if (reviewCount > 0) sc.reviewContainer else MaterialTheme.colorScheme.surface,
                            accentColor = sc.reviewAccent,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CalendarFilter.entries.forEach { filter ->
                            FilterChip(
                                selected = selectedFilter == filter,
                                onClick = { selectedFilter = filter },
                                label = { Text(filter.label) },
                                modifier = Modifier.testTag("calendar_filter_${filter.name.lowercase()}"),
                            )
                        }
                    }

                    Text(
                        text = "Every last Saturday of the month is checked separately. Tap any month to see notices or log a radio exemption.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (displayedMonths.isEmpty()) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = when (selectedFilter) {
                                    CalendarFilter.EXEMPT_ONLY -> "No exempted Saturdays in $selectedYear"
                                    CalendarFilter.REVIEW_ONLY -> "No notices to review in $selectedYear"
                                    CalendarFilter.ALL -> "No schedule items"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Switch to All Months to inspect every last Saturday of $selectedYear or log an exemption announced on local radio.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                items(displayedMonths, key = { it.monthKey }) { record ->
                    MonthScheduleRow(
                        record = record,
                        onClick = { onSelectMonth(record) },
                    )
                }
            }
        }
    }
}

@Composable
private fun KpiMiniCard(
    label: String,
    value: String,
    containerColor: androidx.compose.ui.graphics.Color,
    accentColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = containerColor,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = accentColor,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun MonthScheduleRow(
    record: SanitationMonthRecord,
    onClick: () -> Unit,
) {
    val style = rememberStatusStyle(record.status)
    val dayOfMonth = Calendar.getInstance(DateMath.lafiaTimeZone).apply {
        timeInMillis = record.saturdayStartMillis
    }.get(Calendar.DAY_OF_MONTH)

    val borderStroke = when {
        record.isNextUpcoming -> BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        record.status == SanitationStatus.NO_SANITATION_DECLARED -> BorderStroke(1.5.dp, style.accent.copy(alpha = 0.6f))
        else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (record.isPast && !record.hasOverride) 0.72f else 1f)
            .clickable(onClick = onClick)
            .testTag("calendar_month_${record.monthKey}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = if (record.isNextUpcoming) 3.dp else 0.dp,
        border = borderStroke,
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Crisp date block
            Box(
                modifier = Modifier
                    .width(56.dp)
                    .background(
                        color = if (record.isNextUpcoming) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            style.container
                        },
                        shape = RoundedCornerShape(14.dp),
                    )
                    .padding(vertical = 8.dp),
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
                        text = dayOfMonth.toString(),
                        style = MaterialTheme.typography.titleLarge,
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
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = record.monthName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    if (record.isNextUpcoming) {
                        Box(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = "NEXT",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                    }
                }

                Text(
                    text = DateMath.countdownLabel(
                        daysUntil = record.daysFromToday,
                        isCurrentlyActive = record.isCurrentlyActiveWindow,
                        isExempt = record.isExempt,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                if (record.hasOverride || record.matchingAnnouncements.isNotEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (record.hasOverride) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Radio,
                                    contentDescription = null,
                                    tint = style.accent,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = record.overrideSource ?: "Radio Log",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = style.accent,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        if (record.matchingAnnouncements.isNotEmpty()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Article,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = "${record.matchingAnnouncements.size} notice(s)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
            }

            StatusBadge(status = record.status)
        }
    }
}
