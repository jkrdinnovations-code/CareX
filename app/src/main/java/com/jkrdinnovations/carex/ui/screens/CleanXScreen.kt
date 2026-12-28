package com.jkrdinnovations.carex.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.SdStorage
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.jkrdinnovations.carex.data.CareXStrings
import com.jkrdinnovations.carex.data.DeviceTelemetry
import com.jkrdinnovations.carex.data.TelemetryFormat
import com.jkrdinnovations.carex.ui.components.CareXGlassCard
import com.jkrdinnovations.carex.ui.components.CorporateTrustMicroCard
import com.jkrdinnovations.carex.ui.components.LinearGlowBar
import com.jkrdinnovations.carex.ui.theme.GoldBorder
import com.jkrdinnovations.carex.ui.theme.GoldBright
import com.jkrdinnovations.carex.ui.theme.MetallicGold
import com.jkrdinnovations.carex.ui.theme.NavyDeep
import com.jkrdinnovations.carex.ui.theme.PulseCyan
import com.jkrdinnovations.carex.ui.theme.SafeTeal
import com.jkrdinnovations.carex.ui.theme.TextPrimary
import com.jkrdinnovations.carex.ui.theme.TextSecondary

/**
 * Strict single-page, non-scrollable Clean X tab (ZERO SAF, ZERO MANAGE_EXTERNAL_STORAGE):
 * - StatFs storage bar (used / total GiB + % + free GiB).
 * - Local Cache row (ownCacheKb + Clear Cache disabled at 0 KiB; cookies untouched).
 * - Android Storage Settings shortcut (Settings.ACTION_INTERNAL_STORAGE_SETTINGS).
 */
@Composable
fun CleanXScreen(
    telemetry: DeviceTelemetry,
    strings: CareXStrings,
    onClearOwnCache: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .widthIn(max = 600.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = strings.cleanHeader,
                style = MaterialTheme.typography.titleLarge.copy(
                    color = GoldBright,
                    fontWeight = FontWeight.Bold,
                ),
            )

            // Compact StatFs Storage Bar
            CareXGlassCard(
                goldBorder = true,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SdStorage,
                        contentDescription = null,
                        tint = PulseCyan,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (telemetry.hasStorageTelemetry) {
                            "${TelemetryFormat.formatGiB(telemetry.usedStorageGb, true)} / ${TelemetryFormat.formatGiB(telemetry.totalStorageGb, true)}"
                        } else {
                            "Unavailable"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary),
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = TelemetryFormat.formatPercent(telemetry.storageUsedPercent, telemetry.hasStorageTelemetry),
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = GoldBright,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearGlowBar(
                    progress = if (telemetry.hasStorageTelemetry) telemetry.storageUsedPercent / 100f else 0f,
                    color = PulseCyan,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${strings.cleanStorageFree}: ${TelemetryFormat.formatGiB(telemetry.freeStorageGb, telemetry.hasStorageTelemetry)}",
                    style = MaterialTheme.typography.bodySmall.copy(color = if (telemetry.hasStorageTelemetry) SafeTeal else TextSecondary),
                )
            }

            // Local Cache Row (cookies explicitly untouched)
            CareXGlassCard(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CleaningServices,
                        contentDescription = null,
                        tint = GoldBright,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.cleanAppCacheTitle,
                            style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        val hasCache = telemetry.ownCacheKb > 0L
                        Text(
                            text = if (hasCache) "${telemetry.ownCacheKb} KiB • Cookies untouched" else "0 KiB • Cookies untouched",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (hasCache) PulseCyan else TextSecondary,
                            ),
                            maxLines = 1,
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onClearOwnCache,
                        enabled = telemetry.ownCacheKb > 0L,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MetallicGold,
                            contentColor = NavyDeep,
                            disabledContainerColor = Color(0x3364748B),
                            disabledContentColor = TextSecondary,
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                        modifier = Modifier.testTag("clean_clear_cache_button"),
                    ) {
                        Text(
                            text = strings.cleanAppCacheAction,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                        )
                    }
                }
            }

            // Android Storage Settings Shortcut
            CareXGlassCard(
                cyanAccent = true,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = null,
                        tint = PulseCyan,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = strings.cleanSystemStorageTitle,
                        style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = {
                            try {
                                context.startActivity(Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS))
                            } catch (_: Exception) {
                                try {
                                    context.startActivity(Intent(Settings.ACTION_SETTINGS))
                                } catch (_: Exception) {
                                }
                            }
                        },
                        border = BorderStroke(1.dp, GoldBorder),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldBright),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                        modifier = Modifier.testTag("clean_open_storage_settings"),
                    ) {
                        Text(
                            text = strings.cleanSystemStorageButton,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            maxLines = 1,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            CorporateTrustMicroCard(
                tabKey = "clean",
                moduleTitle = "Clean X • Storage & Cache",
                microSummary = "StatFs • Own cacheDir/codeCacheDir • Cookies safe",
                apiEvidence = "Uses StatFs(Environment.getDataDirectory().path) for real GiB totals and measures/clears only Care X's cacheDir and codeCacheDir. Links to Android Storage Settings for other apps.",
                privacyGuarantee = "Never touches cookies, WebView data, photos, documents, or other apps. Zero SAF folder pickers and zero MANAGE_EXTERNAL_STORAGE.",
            )
        }
    }
}
