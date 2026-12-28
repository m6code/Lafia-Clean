package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.DateMath
import com.example.data.local.AnnouncementEntity
import com.example.data.local.ClassificationTag
import com.example.data.local.SanitationMonthRecord
import com.example.data.local.SanitationStatus
import com.example.data.remote.OutletCatalog
import com.example.ui.theme.LafiaTheme

fun openExternalUrl(context: Context, url: String) {
    if (url.isBlank()) return
    val safeUrl = if (url.startsWith("http://") || url.startsWith("https://")) url else "https://$url"
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, "Unable to open link on this device", Toast.LENGTH_SHORT).show()
    }
}

fun shareSanitationStatus(context: Context, record: SanitationMonthRecord) {
    val dateLabel = DateMath.formatFullDate(record.saturdayStartMillis)
    val verdict = when (record.status) {
        SanitationStatus.NO_SANITATION_DECLARED, SanitationStatus.PAST_EXEMPT ->
            "Marked NO SANITATION (${record.overrideSource ?: "logged announcement"})."
        SanitationStatus.REVIEW_EXEMPTION ->
            "Possible exemption notice detected — please check NBS 97.1 FM or official sources before moving early."
        SanitationStatus.SANITATION_EXPECTED, SanitationStatus.PAST_SANITATION ->
            "Standard monthly Sanitation Saturday (no movement 7:00 AM – 10:00 AM unless exempted on radio)."
    }
    val noteLine = record.overrideNote?.takeIf { it.isNotBlank() }?.let { "\nNote: $it" }.orEmpty()
    val text = "Lafia · Nasarawa Sanitation Update\n$dateLabel\n$verdict$noteLine\n\nAlways confirm with local radio (NBS 97.1 FM / Precious FM 102.5). Shared via Lafia Clean."
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, text)
        type = "text/plain"
    }
    context.startActivity(Intent.createChooser(sendIntent, "Share Sanitation Status"))
}

data class StatusStyle(
    val label: String,
    val accent: Color,
    val container: Color,
    val onContainer: Color,
    val icon: ImageVector,
)

@Composable
fun rememberStatusStyle(status: SanitationStatus): StatusStyle {
    val sc = LafiaTheme.statusColors
    return when (status) {
        SanitationStatus.NO_SANITATION_DECLARED -> StatusStyle(
            label = "No Sanitation",
            accent = sc.exemptAccent,
            container = sc.exemptContainer,
            onContainer = sc.onExemptContainer,
            icon = Icons.Filled.CheckCircle,
        )
        SanitationStatus.PAST_EXEMPT -> StatusStyle(
            label = "Exempted",
            accent = sc.exemptAccent,
            container = sc.exemptContainer,
            onContainer = sc.onExemptContainer,
            icon = Icons.Outlined.EventAvailable,
        )
        SanitationStatus.REVIEW_EXEMPTION -> StatusStyle(
            label = "Review Notice",
            accent = sc.reviewAccent,
            container = sc.reviewContainer,
            onContainer = sc.onReviewContainer,
            icon = Icons.Filled.Warning,
        )
        SanitationStatus.SANITATION_EXPECTED -> StatusStyle(
            label = "Sanitation Expected",
            accent = sc.restrictedAccent,
            container = sc.restrictedContainer,
            onContainer = sc.onRestrictedContainer,
            icon = Icons.Filled.ReportProblem,
        )
        SanitationStatus.PAST_SANITATION -> StatusStyle(
            label = "Sanitation Day",
            accent = MaterialTheme.colorScheme.onSurfaceVariant,
            container = MaterialTheme.colorScheme.surfaceContainerHigh,
            onContainer = MaterialTheme.colorScheme.onSurfaceVariant,
            icon = Icons.Outlined.EventBusy,
        )
    }
}

@Composable
fun StatusBadge(
    status: SanitationStatus,
    modifier: Modifier = Modifier,
) {
    val style = rememberStatusStyle(status)
    Surface(
        modifier = modifier,
        color = style.container,
        contentColor = style.onContainer,
        shape = RoundedCornerShape(999.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = style.icon,
                contentDescription = null,
                tint = style.accent,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = style.label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = style.onContainer,
            )
        }
    }
}

@Composable
fun ClassificationBadge(
    classification: String,
    modifier: Modifier = Modifier,
) {
    val sc = LafiaTheme.statusColors
    val (label, bg, fg) = when (classification) {
        ClassificationTag.EXEMPTION_SIGNAL.name ->
            Triple("EXEMPTION WATCH", sc.reviewContainer, sc.onReviewContainer)
        ClassificationTag.ENFORCEMENT_NOTICE.name ->
            Triple("ENFORCEMENT", sc.restrictedContainer, sc.onRestrictedContainer)
        else ->
            Triple("LOCAL UPDATE", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
    }
    Box(
        modifier = modifier
            .background(bg, RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RadioOverrideSheet(
    record: SanitationMonthRecord,
    initialExempt: Boolean = true,
    initialStation: String = OutletCatalog.knownBroadcastLabels.first(),
    initialNote: String = "",
    initialUrl: String = "",
    onDismiss: () -> Unit,
    onSave: (isExempt: Boolean, station: String, note: String, url: String) -> Unit,
    onClear: (() -> Unit)? = null,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var isExempt by remember(record.monthKey, initialExempt) {
        mutableStateOf(
            if (record.hasOverride) record.isExempt else initialExempt
        )
    }
    var station by remember(record.monthKey, initialStation) {
        mutableStateOf(record.overrideSource ?: initialStation)
    }
    var note by remember(record.monthKey, initialNote) {
        mutableStateOf(record.overrideNote ?: initialNote)
    }
    var refUrl by remember(record.monthKey, initialUrl) {
        mutableStateOf(record.overrideUrl ?: initialUrl)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Radio,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                Column {
                    Text(
                        text = "Log Radio Bulletin",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = DateMath.formatFullDate(record.saturdayStartMillis),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = isExempt,
                    onClick = { isExempt = true },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    modifier = Modifier.testTag("override_exempt_option"),
                ) {
                    Text("No Sanitation")
                }
                SegmentedButton(
                    selected = !isExempt,
                    onClick = { isExempt = false },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    modifier = Modifier.testTag("override_active_option"),
                ) {
                    Text("Sanitation Active")
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Where was it announced?",
                    style = MaterialTheme.typography.titleSmall,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    OutletCatalog.knownBroadcastLabels.forEach { label ->
                        FilterChip(
                            selected = station == label,
                            onClick = { station = label },
                            label = {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            },
                        )
                    }
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Details heard on air (optional)") },
                placeholder = { Text("e.g., Suspended due to elections / public holiday") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("override_note_input"),
                minLines = 2,
                maxLines = 4,
            )

            OutlinedTextField(
                value = refUrl,
                onValueChange = { refUrl = it },
                label = { Text("Source link (optional)") },
                placeholder = { Text("https://nbs.na.gov.ng/…") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (record.hasOverride && onClear != null) {
                    OutlinedButton(
                        onClick = {
                            onClear()
                            onDismiss()
                        },
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = LafiaTheme.statusColors.restrictedAccent,
                        ),
                        border = BorderStroke(1.dp, LafiaTheme.statusColors.restrictedAccent.copy(alpha = 0.5f)),
                        modifier = Modifier.testTag("override_clear_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Clear override",
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Clear")
                    }
                }
                Button(
                    onClick = {
                        onSave(isExempt, station, note, refUrl)
                        onDismiss()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("override_save_button"),
                ) {
                    Text("Save Notice")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthDetailSheet(
    record: SanitationMonthRecord,
    context: Context,
    onDismiss: () -> Unit,
    onOpenLogSheet: () -> Unit,
    onApplyAnnouncement: (AnnouncementEntity) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${record.monthName} ${record.year}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = DateMath.formatFullDate(record.saturdayStartMillis),
                        style = MaterialTheme.typography.headlineMedium,
                    )
                }
                StatusBadge(status = record.status)
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = when {
                            record.isExempt -> "Movement Restriction Exempted"
                            record.status == SanitationStatus.REVIEW_EXEMPTION -> "Check Broadcast Before Travelling"
                            else -> "Normal Restriction Window: 7:00 AM – 10:00 AM"
                        },
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        text = if (record.overrideNote != null && record.overrideNote.isNotBlank()) {
                            record.overrideNote
                        } else if (record.hasOverride) {
                            "Logged from ${record.overrideSource}."
                        } else {
                            "Every last Saturday of the month in Lafia is ordinarily observed as environmental sanitation unless exempted by official radio broadcast."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (record.hasOverride) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Source: ${record.overrideSource} · Updated ${DateMath.formatRelativeTime(record.overrideUpdatedMillis ?: 0L)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = {
                        onDismiss()
                        onOpenLogSheet()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("detail_log_radio_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (record.hasOverride) "Edit Bulletin" else "Log Radio Bulletin")
                }
                OutlinedButton(
                    onClick = { shareSanitationStatus(context, record) },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("detail_share_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = "Share status",
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            if (record.matchingAnnouncements.isNotEmpty()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text(
                    text = "Related Announcements (${record.matchingAnnouncements.size})",
                    style = MaterialTheme.typography.titleSmall,
                )
                record.matchingAnnouncements.forEach { notice ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                ClassificationBadge(classification = notice.classification)
                                Text(
                                    text = DateMath.formatRelativeTime(notice.publishedAtMillis),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = notice.title,
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                text = notice.sourceName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                            ) {
                                if (notice.classification == ClassificationTag.EXEMPTION_SIGNAL.name) {
                                    TextButton(onClick = {
                                        onDismiss()
                                        onApplyAnnouncement(notice)
                                    }) {
                                        Text("Mark Exempt")
                                    }
                                }
                                TextButton(onClick = { openExternalUrl(context, notice.articleUrl) }) {
                                    Text("Read Source")
                                    Spacer(Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
