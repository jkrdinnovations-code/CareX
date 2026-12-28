package com.jkrdinnovations.carex.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jkrdinnovations.carex.data.CareXStrings
import com.jkrdinnovations.carex.data.UserAppItem
import com.jkrdinnovations.carex.ui.components.CareXGlassCard
import com.jkrdinnovations.carex.ui.components.CorporateTrustMicroCard
import com.jkrdinnovations.carex.ui.theme.GoldBorder
import com.jkrdinnovations.carex.ui.theme.GoldBright
import com.jkrdinnovations.carex.ui.theme.MetallicGold
import com.jkrdinnovations.carex.ui.theme.NavyDeep
import com.jkrdinnovations.carex.ui.theme.PulseCyan
import com.jkrdinnovations.carex.ui.theme.SafeTeal
import com.jkrdinnovations.carex.ui.theme.SafeTealSoft
import com.jkrdinnovations.carex.ui.theme.TextMuted
import com.jkrdinnovations.carex.ui.theme.TextPrimary
import com.jkrdinnovations.carex.ui.theme.TextSecondary

/**
 * Strict single-page, non-scrollable Scan X tab:
 * - No fake virus detections; honest local app hygiene only.
 * - Status pill + "Run Local Check" + Play Protect / Security shortcut.
 * - Concise paged User Apps rows with App Info intent.
 * - Compact System-Adjacent count/sheet trigger (non-scrollable paged sheet).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanXScreen(
    userApps: List<UserAppItem>,
    isScanning: Boolean,
    lastScanTimeLabel: String,
    strings: CareXStrings,
    onRunLocalScan: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val primaryUserApps = remember(userApps) { userApps.filter { !it.isSystemAdjacent } }
    val systemAdjacentApps = remember(userApps) { userApps.filter { it.isSystemAdjacent } }

    var showSystemAdjacentSheet by rememberSaveable { mutableStateOf(false) }
    var userAppsPage by rememberSaveable { mutableIntStateOf(0) }
    var systemAppsPage by rememberSaveable { mutableIntStateOf(0) }

    val pageSize = 3
    val totalUserPages = ((primaryUserApps.size + pageSize - 1) / pageSize).coerceAtLeast(1)
    val safeUserPage = userAppsPage.coerceIn(0, totalUserPages - 1)
    val visibleUserApps = primaryUserApps.drop(safeUserPage * pageSize).take(pageSize)

    val openAppInfo: (String) -> Unit = { pkg ->
        try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:$pkg")
            }
            context.startActivity(intent)
        } catch (_: Exception) {
        }
    }

    val openPlayProtectGuidance: () -> Unit = {
        val launched = try {
            context.startActivity(Intent("com.google.android.gms.security.settings.VERIFY_APPS_SETTINGS"))
            true
        } catch (_: Exception) {
            false
        }
        if (!launched) {
            try {
                context.startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS))
            } catch (_: Exception) {
            }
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
            // Header + Status Pill Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = strings.scanHeader,
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = GoldBright,
                        fontWeight = FontWeight.Bold,
                    ),
                    modifier = Modifier.weight(1f),
                )
                Surface(
                    color = SafeTealSoft,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(0.8.dp, SafeTeal.copy(alpha = 0.6f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (isScanning) {
                            CircularProgressIndicator(
                                color = SafeTeal,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(13.dp),
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = strings.scanProtected,
                                tint = SafeTeal,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(5.dp))
                        val statusLabel = buildString {
                            append(if (isScanning) strings.scanRunning else strings.scanProtected)
                            if (!isScanning && lastScanTimeLabel.isNotBlank()) {
                                append(" • $lastScanTimeLabel")
                            }
                        }
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = SafeTeal,
                                fontWeight = FontWeight.Bold,
                            ),
                            maxLines = 1,
                        )
                    }
                }
            }

            // "Run Local Check" + Play Protect Guidance Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onRunLocalScan,
                    enabled = !isScanning,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MetallicGold,
                        contentColor = NavyDeep,
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp),
                    modifier = Modifier
                        .weight(1.2f)
                        .testTag("scan_run_check_button"),
                ) {
                    if (isScanning) {
                        CircularProgressIndicator(
                            color = NavyDeep,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = if (isScanning) strings.scanRunning else strings.scanRunButton,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                    )
                }
                OutlinedButton(
                    onClick = openPlayProtectGuidance,
                    border = BorderStroke(1.dp, PulseCyan.copy(alpha = 0.8f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PulseCyan),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 9.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("scan_play_protect_button"),
                ) {
                    Icon(Icons.Rounded.Security, null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Play Protect",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        maxLines = 1,
                    )
                }
            }

            // Concise User Apps Summary / Paged Rows (NO scrolling)
            CareXGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Apps,
                        contentDescription = null,
                        tint = GoldBright,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${strings.scanAppsFoundTitle} (${primaryUserApps.size})",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                        ),
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                    )
                    if (totalUserPages > 1) {
                        PagerControls(
                            page = safeUserPage,
                            totalPages = totalUserPages,
                            onPrev = { userAppsPage = (safeUserPage - 1).coerceAtLeast(0) },
                            onNext = { userAppsPage = (safeUserPage + 1).coerceAtMost(totalUserPages - 1) },
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                if (primaryUserApps.isEmpty()) {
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
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        visibleUserApps.forEach { app ->
                            ScanAppRow(
                                app = app,
                                openInfoLabel = strings.boostOpenInfo,
                                onOpenInfo = { openAppInfo(app.packageName) },
                            )
                        }
                    }
                }
            }

            // Compact System-Adjacent Count / Sheet Trigger
            if (systemAdjacentApps.isNotEmpty()) {
                CareXGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("scan_system_adjacent_card"),
                    cyanAccent = true,
                    onClick = {
                        systemAppsPage = 0
                        showSystemAdjacentSheet = true
                    },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = PulseCyan,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${strings.scanSystemAdjacentTitle} (${systemAdjacentApps.size})",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = strings.scanSystemAdjacentTitle,
                            tint = PulseCyan,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
            CorporateTrustMicroCard(
                tabKey = "scan",
                moduleTitle = "Scan X • App Hygiene",
                microSummary = "PackageManager local check • Play Protect guided",
                apiEvidence = "Queries MAIN/LAUNCHER intents via PackageManager to inspect user-installed apps and surfaces system-adjacent packages separately. Opens OS App Info and Google Play Protect.",
                privacyGuarantee = "No fake virus claims, no silent uninstalls (uses standard OS App Info), zero REQUEST_DELETE_PACKAGES, and zero QUERY_ALL_PACKAGES.",
            )
        }
    }

    if (showSystemAdjacentSheet && systemAdjacentApps.isNotEmpty()) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val sysPageSize = 4
        val totalSysPages = ((systemAdjacentApps.size + sysPageSize - 1) / sysPageSize).coerceAtLeast(1)
        val safeSysPage = systemAppsPage.coerceIn(0, totalSysPages - 1)
        val visibleSysApps = systemAdjacentApps.drop(safeSysPage * sysPageSize).take(sysPageSize)

        ModalBottomSheet(
            onDismissRequest = { showSystemAdjacentSheet = false },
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
                        text = "${strings.scanSystemAdjacentTitle} (${systemAdjacentApps.size})",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = GoldBright,
                            fontWeight = FontWeight.Bold,
                        ),
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (totalSysPages > 1) {
                        PagerControls(
                            page = safeSysPage,
                            totalPages = totalSysPages,
                            onPrev = { systemAppsPage = (safeSysPage - 1).coerceAtLeast(0) },
                            onNext = { systemAppsPage = (safeSysPage + 1).coerceAtMost(totalSysPages - 1) },
                        )
                    }
                    IconButton(
                        onClick = { showSystemAdjacentSheet = false },
                        modifier = Modifier.testTag("scan_sys_sheet_close"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = TextSecondary,
                        )
                    }
                }
                HorizontalDivider(color = GoldBorder.copy(alpha = 0.4f))
                visibleSysApps.forEach { app ->
                    ScanAppRow(
                        app = app,
                        openInfoLabel = strings.boostOpenInfo,
                        onOpenInfo = { openAppInfo(app.packageName) },
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}

@Composable
private fun ScanAppRow(
    app: UserAppItem,
    openInfoLabel: String,
    onOpenInfo: () -> Unit,
) {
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
        Button(
            onClick = onOpenInfo,
            colors = ButtonDefaults.buttonColors(
                containerColor = SafeTealSoft,
                contentColor = SafeTeal,
            ),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
        ) {
            Text(
                text = openInfoLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
            )
        }
    }
}

@Composable
internal fun PagerControls(
    page: Int,
    totalPages: Int,
    onPrev: () -> Unit,
    onNext: () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
            onClick = onPrev,
            enabled = page > 0,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                contentDescription = "Previous page",
                tint = if (page > 0) GoldBright else TextMuted,
                modifier = Modifier.size(18.dp),
            )
        }
        Text(
            text = "${page + 1}/$totalPages",
            style = MaterialTheme.typography.labelSmall.copy(
                color = TextSecondary,
                fontWeight = FontWeight.SemiBold,
            ),
        )
        IconButton(
            onClick = onNext,
            enabled = page < totalPages - 1,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "Next page",
                tint = if (page < totalPages - 1) GoldBright else TextMuted,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
