package com.jkrdinnovations.carex.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jkrdinnovations.carex.data.CareXStrings
import com.jkrdinnovations.carex.data.DeviceTelemetry
import com.jkrdinnovations.carex.data.TelemetryFormat
import com.jkrdinnovations.carex.data.UserAppItem
import com.jkrdinnovations.carex.ui.components.CareXGlassCard
import com.jkrdinnovations.carex.ui.components.CorporateTrustMicroCard
import com.jkrdinnovations.carex.ui.components.LinearGlowBar
import com.jkrdinnovations.carex.ui.theme.GoldBright
import com.jkrdinnovations.carex.ui.theme.GoldSubtle
import com.jkrdinnovations.carex.ui.theme.MetallicGold
import com.jkrdinnovations.carex.ui.theme.NavyDeep
import com.jkrdinnovations.carex.ui.theme.PulseCyan
import com.jkrdinnovations.carex.ui.theme.RiskCoral
import com.jkrdinnovations.carex.ui.theme.RoyalBlueElevated
import com.jkrdinnovations.carex.ui.theme.SafeTeal
import com.jkrdinnovations.carex.ui.theme.TextMuted
import com.jkrdinnovations.carex.ui.theme.TextPrimary
import com.jkrdinnovations.carex.ui.theme.TextSecondary

/**
 * Strict single-page, non-scrollable Boost X tab.
 */
@Composable
fun BoostXScreen(
    telemetry: DeviceTelemetry,
    userApps: List<UserAppItem>,
    strings: CareXStrings,
    onRefreshMemory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var appsPage by rememberSaveable { mutableIntStateOf(0) }
    var showTipsDialog by rememberSaveable { mutableStateOf(false) }

    val pageSize = 2
    val totalPages = ((userApps.size + pageSize - 1) / pageSize).coerceAtLeast(1)
    val safePage = appsPage.coerceIn(0, totalPages - 1)
    val visibleApps = userApps.drop(safePage * pageSize).take(pageSize)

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = strings.boostHeader,
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = GoldBright,
                        fontWeight = FontWeight.Bold,
                    ),
                    modifier = Modifier.weight(1f),
                )
                OutlinedButton(
                    onClick = { showTipsDialog = true },
                    border = BorderStroke(0.8.dp, PulseCyan.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PulseCyan),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("boost_tips_button"),
                ) {
                    Icon(Icons.Rounded.TipsAndUpdates, null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = strings.boostTipsTitle,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        maxLines = 1,
                    )
                }
            }

            // Live RAM Telemetry Card
            CareXGlassCard(
                goldBorder = true,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Memory,
                        contentDescription = null,
                        tint = GoldBright,
                        modifier = Modifier.size(19.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (telemetry.hasRamTelemetry) {
                            "${TelemetryFormat.formatPercent(telemetry.ramUsedPercent, true)} ${strings.boostRamUsed}"
                        } else {
                            "Unavailable"
                        },
                        style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary),
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = when {
                            !telemetry.hasRamTelemetry -> "Unavailable"
                            telemetry.isLowMemory -> "Low Memory"
                            else -> "Normal"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = when {
                                !telemetry.hasRamTelemetry -> TextSecondary
                                telemetry.isLowMemory -> RiskCoral
                                else -> SafeTeal
                            },
                            fontWeight = FontWeight.Bold,
                        ),
                        modifier = Modifier.testTag("boost_low_memory_status"),
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearGlowBar(
                    progress = if (telemetry.hasRamTelemetry) telemetry.ramUsedPercent / 100f else 0f,
                    color = if (telemetry.isLowMemory) RiskCoral else GoldBright,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = if (telemetry.hasRamTelemetry) {
                            "${strings.boostRamFree}: ${telemetry.freeRamMb} MiB / ${telemetry.totalRamMb} MiB"
                        } else {
                            "${strings.boostRamFree}: Unavailable"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (telemetry.hasRamTelemetry) SafeTeal else TextSecondary,
                        ),
                    )
                    if (telemetry.lastSampledTimeLabel.isNotBlank()) {
                        Text(
                            text = "${strings.boostSampledPrefix}: ${telemetry.lastSampledTimeLabel}",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextMuted),
                            modifier = Modifier.testTag("boost_last_sampled_timestamp"),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onRefreshMemory,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MetallicGold,
                        contentColor = NavyDeep,
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("boost_refresh_memory_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RocketLaunch,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.boostActionButton,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                    )
                }
            }

            // User Apps Management (paged, zero scroll)
            CareXGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                cyanAccent = true,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${strings.boostAppsTitle} (${userApps.size})",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (totalPages > 1) {
                        PagerControls(
                            page = safePage,
                            totalPages = totalPages,
                            onPrev = { appsPage = (safePage - 1).coerceAtLeast(0) },
                            onNext = { appsPage = (safePage + 1).coerceAtMost(totalPages - 1) },
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                if (userApps.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = strings.scanNoThirdPartyApps,
                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted),
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        visibleApps.forEach { app ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = app.appName,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            color = TextPrimary,
                                            fontSize = 13.sp,
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = app.packageName,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = TextMuted,
                                            fontSize = 10.sp,
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Button(
                                    onClick = {
                                        try {
                                            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                                data = Uri.parse("package:${app.packageName}")
                                            }
                                            context.startActivity(intent)
                                        } catch (_: Exception) {
                                        }
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = GoldSubtle,
                                        contentColor = GoldBright,
                                    ),
                                ) {
                                    Text(
                                        text = strings.boostOpenInfo,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            }
            CorporateTrustMicroCard(
                tabKey = "boost",
                moduleTitle = "Boost X • Live RAM Snapshot",
                microSummary = "ActivityManager.MemoryInfo • Honest lowMemory state",
                apiEvidence = "Reads live availMem, totalMem, and lowMemory directly from ActivityManager.getMemoryInfo() with honest Unavailable fallbacks.",
                privacyGuarantee = "Read-only memory telemetry. Never performs fake RAM boosts or force-kills background system processes.",
            )
        }
    }

    if (showTipsDialog) {
        AlertDialog(
            onDismissRequest = { showTipsDialog = false },
            containerColor = RoyalBlueElevated,
            titleContentColor = GoldBright,
            textContentColor = TextPrimary,
            title = { Text(strings.boostTipsTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(strings.boostTip1, strings.boostTip2, strings.boostTip3).forEach { tip ->
                        Text(
                            text = "• $tip",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showTipsDialog = false }) {
                    Text("Done", color = GoldBright, fontWeight = FontWeight.Bold)
                }
            },
        )
    }
}
