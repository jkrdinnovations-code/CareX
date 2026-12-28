package com.jkrdinnovations.carex.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.SdStorage
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jkrdinnovations.carex.data.AuditSnapshot
import com.jkrdinnovations.carex.data.CareXBrandConstants
import com.jkrdinnovations.carex.data.CareXStrings
import com.jkrdinnovations.carex.data.DeviceTelemetry
import com.jkrdinnovations.carex.data.TelemetryFormat
import com.jkrdinnovations.carex.ui.components.CareXGlassCard
import com.jkrdinnovations.carex.ui.theme.GoldBorder
import com.jkrdinnovations.carex.ui.theme.GoldBright
import com.jkrdinnovations.carex.ui.theme.MetallicGold
import com.jkrdinnovations.carex.ui.theme.NavyDeep
import com.jkrdinnovations.carex.ui.theme.PulseCyan
import com.jkrdinnovations.carex.ui.theme.SafeTeal
import com.jkrdinnovations.carex.ui.theme.TextMuted
import com.jkrdinnovations.carex.ui.theme.TextPrimary
import com.jkrdinnovations.carex.ui.theme.TextSecondary

/**
 * Strict single-page, non-scrollable Report X screen (ZERO SAF, real telemetry only).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportXScreen(
    telemetry: DeviceTelemetry,
    userAppsCount: Int,
    auditHistory: List<AuditSnapshot>,
    strings: CareXStrings,
    onOpenManageStorage: () -> Unit,
    onSaveSnapshot: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var showHistorySheet by rememberSaveable { mutableStateOf(false) }
    var historyPage by rememberSaveable { mutableIntStateOf(0) }

    val shareAudit: () -> Unit = {
        val reportText = buildString {
            appendLine("Care X ${CareXBrandConstants.APP_VERSION_LABEL} — Read-Only Device Audit")
            appendLine("Device: ${telemetry.deviceModel} (${telemetry.androidVersion})")
            appendLine("Health Score: ${if (telemetry.hasTelemetry) "${telemetry.healthScore}%" else "Unavailable"}")
            appendLine(
                "Storage: ${TelemetryFormat.formatGiB(telemetry.freeStorageGb, telemetry.hasStorageTelemetry)} free / ${TelemetryFormat.formatGiB(telemetry.totalStorageGb, telemetry.hasStorageTelemetry)} total (${TelemetryFormat.formatPercent(telemetry.storageUsedPercent, telemetry.hasStorageTelemetry)} used)",
            )
            appendLine(
                if (telemetry.hasRamTelemetry) {
                    "RAM: ${telemetry.freeRamMb} MiB free / ${telemetry.totalRamMb} MiB total (${TelemetryFormat.formatPercent(telemetry.ramUsedPercent, true)} used)${if (telemetry.isLowMemory) " [Low Memory]" else ""}"
                } else {
                    "RAM: Unavailable"
                },
            )
            appendLine("Thermal: ${TelemetryFormat.formatTempC(telemetry.batteryTempC)} • OS Status: ${telemetry.thermalStatusLabel}")
            appendLine("Local Cache: ${telemetry.ownCacheKb} KiB (cookies untouched)")
            appendLine("User Apps: $userAppsCount (system & critical apps hidden)")
        }
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Care X Audit Summary")
            putExtra(Intent.EXTRA_TEXT, reportText)
        }
        try {
            context.startActivity(Intent.createChooser(shareIntent, strings.reportShareSummary))
        } catch (_: Exception) {
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .widthIn(max = 600.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Header + Share Icon Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = strings.reportHeader,
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = GoldBright,
                        fontWeight = FontWeight.Bold,
                    ),
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = shareAudit,
                    modifier = Modifier.testTag("report_share_summary_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = strings.reportShareSummary,
                        tint = GoldBright,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            // 2x2 Read-Only Audit Counts Grid (zero SAF)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AuditCountTile(
                    icon = Icons.Rounded.SdStorage,
                    label = strings.cleanStorageFree,
                    value = TelemetryFormat.formatGiB(telemetry.freeStorageGb, telemetry.hasStorageTelemetry),
                    sub = "${TelemetryFormat.formatPercent(telemetry.storageUsedPercent, telemetry.hasStorageTelemetry)} ${strings.cleanStorageUsed}",
                    accent = PulseCyan,
                    modifier = Modifier.weight(1f),
                )
                AuditCountTile(
                    icon = Icons.Rounded.Memory,
                    label = strings.ramLabel,
                    value = TelemetryFormat.formatPercent(telemetry.ramUsedPercent, telemetry.hasRamTelemetry),
                    sub = if (telemetry.hasRamTelemetry) "${telemetry.freeRamMb} MiB ${strings.freeLabel}" else "Unavailable",
                    accent = GoldBright,
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AuditCountTile(
                    icon = Icons.Rounded.Apps,
                    label = strings.reportUserAppsCount,
                    value = "$userAppsCount",
                    sub = "System hidden",
                    accent = SafeTeal,
                    modifier = Modifier.weight(1f),
                )
                AuditCountTile(
                    icon = Icons.Rounded.CleaningServices,
                    label = "Local Cache",
                    value = "${telemetry.ownCacheKb} KiB",
                    sub = "Cookies safe",
                    accent = GoldBright,
                    modifier = Modifier.weight(1f),
                )
            }

            // Navigation Entry -> Separate Manage Storage Screen
            CareXGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("report_manage_storage_button"),
                goldBorder = true,
                onClick = onOpenManageStorage,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Storage,
                        contentDescription = strings.reportManageStorageButton,
                        tint = GoldBright,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = strings.reportManageStorageButton,
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = GoldBright,
                            fontWeight = FontWeight.Bold,
                        ),
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = GoldBright,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            // Save Snapshot Action
            Button(
                onClick = onSaveSnapshot,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MetallicGold,
                    contentColor = NavyDeep,
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("report_save_snapshot_button"),
            ) {
                Icon(Icons.Rounded.BookmarkAdd, null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = strings.reportSaveSnapshot,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight.Bold,
                )
            }

            // Compact History Row / Sheet Trigger
            CareXGlassCard(
                cyanAccent = true,
                onClick = if (auditHistory.isNotEmpty()) {
                    {
                        historyPage = 0
                        showHistorySheet = true
                    }
                } else {
                    null
                },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        tint = PulseCyan,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${strings.reportHistoryTitle} (${auditHistory.size})",
                            style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary),
                            maxLines = 1,
                        )
                        val latest = auditHistory.firstOrNull()
                        Text(
                            text = if (latest != null) {
                                "${latest.timestampLabel} • ${TelemetryFormat.formatGiB(latest.freeStorageGb)} free • RAM ${latest.ramUsedPercent}%"
                            } else {
                                strings.reportHistoryEmpty
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (latest != null) SafeTeal else TextMuted,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (auditHistory.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "View history",
                            tint = PulseCyan,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }

    if (showHistorySheet && auditHistory.isNotEmpty()) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val pageSize = 4
        val totalPages = ((auditHistory.size + pageSize - 1) / pageSize).coerceAtLeast(1)
        val safePage = historyPage.coerceIn(0, totalPages - 1)
        val visible = auditHistory.drop(safePage * pageSize).take(pageSize)

        ModalBottomSheet(
            onDismissRequest = { showHistorySheet = false },
            sheetState = sheetState,
            containerColor = NavyDeep,
            contentColor = TextPrimary,
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(top = 10.dp, bottom = 4.dp)
                        .width(42.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(GoldBorder),
                )
            },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${strings.reportHistoryTitle} (${auditHistory.size})",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = GoldBright,
                            fontWeight = FontWeight.Bold,
                        ),
                        modifier = Modifier.weight(1f),
                    )
                    if (totalPages > 1) {
                        PagerControls(
                            page = safePage,
                            totalPages = totalPages,
                            onPrev = { historyPage = (safePage - 1).coerceAtLeast(0) },
                            onNext = { historyPage = (safePage + 1).coerceAtMost(totalPages - 1) },
                        )
                    }
                    IconButton(onClick = { showHistorySheet = false }) {
                        Icon(Icons.Rounded.Close, "Close", tint = TextSecondary)
                    }
                }
                HorizontalDivider(color = GoldBorder.copy(alpha = 0.4f))
                visible.forEach { snap ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0x55071120))
                            .border(0.6.dp, Color(0x3038BDF8), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = snap.sourceLabel,
                                style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary, fontSize = 13.sp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = snap.timestampLabel,
                                style = MaterialTheme.typography.labelSmall.copy(color = TextMuted),
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${TelemetryFormat.formatGiB(snap.freeStorageGb)} • RAM ${snap.ramUsedPercent}%",
                                style = MaterialTheme.typography.labelSmall.copy(color = SafeTeal),
                            )
                            Text(
                                text = "${snap.userAppCount} apps",
                                style = MaterialTheme.typography.labelSmall.copy(color = GoldBright),
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}

@Composable
private fun AuditCountTile(
    icon: ImageVector,
    label: String,
    value: String,
    sub: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    CareXGlassCard(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary, fontSize = 10.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
        )
        Text(
            text = sub,
            style = MaterialTheme.typography.labelSmall.copy(color = accent, fontSize = 10.sp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
