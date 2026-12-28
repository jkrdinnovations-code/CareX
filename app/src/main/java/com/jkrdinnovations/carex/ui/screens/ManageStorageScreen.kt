package com.jkrdinnovations.carex.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jkrdinnovations.carex.data.CareXStrings
import com.jkrdinnovations.carex.data.DeviceTelemetry
import com.jkrdinnovations.carex.data.UserAppItem
import com.jkrdinnovations.carex.ui.components.CareXGlassCard
import com.jkrdinnovations.carex.ui.theme.BorderGlass
import com.jkrdinnovations.carex.ui.theme.GoldBorder
import com.jkrdinnovations.carex.ui.theme.GoldBright
import com.jkrdinnovations.carex.ui.theme.GoldSubtle
import com.jkrdinnovations.carex.ui.theme.MetallicGold
import com.jkrdinnovations.carex.ui.theme.NavyDeep
import com.jkrdinnovations.carex.ui.theme.PulseCyan
import com.jkrdinnovations.carex.ui.theme.RiskCoral
import com.jkrdinnovations.carex.ui.theme.RoyalBlueElevated
import com.jkrdinnovations.carex.ui.theme.TextMuted
import com.jkrdinnovations.carex.ui.theme.TextPrimary
import com.jkrdinnovations.carex.ui.theme.TextSecondary

/**
 * Strict single-page, non-scrollable Manage Storage screen (ZERO SAF):
 * - Segmented switch between Local Cache + OS Storage Settings and User Apps (OS App Info).
 */
@Composable
fun ManageStorageScreen(
    telemetry: DeviceTelemetry,
    userApps: List<UserAppItem>,
    strings: CareXStrings,
    onClearOwnCache: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var appPendingUninstall by remember { mutableStateOf<UserAppItem?>(null) }
    var selectedSection by rememberSaveable { mutableIntStateOf(0) } // 0 = User Apps, 1 = Storage & Cache
    var appPage by rememberSaveable { mutableIntStateOf(0) }

    val pageSize = 3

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
            Text(
                text = strings.manageTitle,
                style = MaterialTheme.typography.titleLarge.copy(
                    color = GoldBright,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SegmentTabPill(
                    icon = Icons.Rounded.Apps,
                    label = "${strings.reportUserAppsCount} (${userApps.size})",
                    selected = selectedSection == 0,
                    onClick = { selectedSection = 0 },
                    modifier = Modifier.weight(1f).testTag("manage_tab_apps"),
                )
                SegmentTabPill(
                    icon = Icons.Rounded.CleaningServices,
                    label = "Local Cache",
                    selected = selectedSection == 1,
                    onClick = { selectedSection = 1 },
                    modifier = Modifier.weight(1f).testTag("manage_tab_cache"),
                )
            }

            if (selectedSection == 0) {
                val totalAppPages = ((userApps.size + pageSize - 1) / pageSize).coerceAtLeast(1)
                val safeAppPage = appPage.coerceIn(0, totalAppPages - 1)
                val visibleApps = userApps.drop(safeAppPage * pageSize).take(pageSize)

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
                            text = "${strings.reportUserAppsCount} (${userApps.size})",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                            ),
                            modifier = Modifier.weight(1f),
                        )
                        if (totalAppPages > 1) {
                            PagerControls(
                                page = safeAppPage,
                                totalPages = totalAppPages,
                                onPrev = { appPage = (safeAppPage - 1).coerceAtLeast(0) },
                                onNext = { appPage = (safeAppPage + 1).coerceAtMost(totalAppPages - 1) },
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    if (userApps.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(strings.scanNoThirdPartyApps, style = MaterialTheme.typography.bodySmall.copy(color = TextMuted))
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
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
                                            text = "${app.packageName} • v${app.versionName}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = TextMuted,
                                                fontSize = 10.sp,
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    OutlinedButton(
                                        onClick = { appPendingUninstall = app },
                                        border = BorderStroke(0.9.dp, RiskCoral.copy(alpha = 0.7f)),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = RiskCoral),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                        modifier = Modifier.testTag("uninstall_app_${app.packageName}"),
                                    ) {
                                        Text(
                                            text = strings.manageUninstallButton,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CareXGlassCard(
                        goldBorder = true,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.CleaningServices, null, tint = GoldBright, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.cleanAppCacheTitle,
                                    style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary),
                                    maxLines = 1,
                                )
                                Text(
                                    text = "${telemetry.ownCacheKb} KiB • Cookies untouched",
                                    style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary),
                                    maxLines = 1,
                                )
                            }
                            Button(
                                onClick = onClearOwnCache,
                                enabled = telemetry.ownCacheKb > 0L,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MetallicGold,
                                    contentColor = NavyDeep,
                                    disabledContainerColor = Color(0x3364748B),
                                    disabledContentColor = TextSecondary,
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("manage_clear_cache_button"),
                            ) {
                                Text(strings.cleanAppCacheAction, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                    }

                    CareXGlassCard(
                        cyanAccent = true,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.Settings, null, tint = PulseCyan, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = strings.cleanSystemStorageTitle,
                                style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary),
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                            )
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
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("manage_open_storage_settings"),
                            ) {
                                Text(strings.cleanSystemStorageButton, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }

    appPendingUninstall?.let { app ->
        AlertDialog(
            onDismissRequest = { appPendingUninstall = null },
            containerColor = RoyalBlueElevated,
            titleContentColor = GoldBright,
            textContentColor = TextPrimary,
            title = { Text("${strings.manageUninstallTitle}: ${app.appName}") },
            text = {
                Text(
                    text = strings.manageUninstallBody,
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        appPendingUninstall = null
                        try {
                            context.startActivity(
                                Intent(
                                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    Uri.fromParts("package", app.packageName, null),
                                ),
                            )
                        } catch (_: Exception) {
                            try {
                                context.startActivity(Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS))
                            } catch (_: Exception) {
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MetallicGold, contentColor = NavyDeep),
                    modifier = Modifier.testTag("confirm_uninstall_action_delete"),
                ) {
                    Text(strings.manageUninstallButton, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { appPendingUninstall = null }) {
                    Text(strings.manageCancelAction, color = PulseCyan)
                }
            },
        )
    }
}

@Composable
private fun SegmentTabPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = if (selected) GoldSubtle else Color(0x55071120),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            width = if (selected) 1.1.dp else 0.7.dp,
            color = if (selected) MetallicGold else BorderGlass,
        ),
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) GoldBright else TextSecondary,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = if (selected) GoldBright else TextSecondary,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
