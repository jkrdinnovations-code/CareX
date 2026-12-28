package com.jkrdinnovations.carex.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.WarningAmber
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
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jkrdinnovations.carex.data.AllInOneStatus
import com.jkrdinnovations.carex.data.AllInOneStepResult
import com.jkrdinnovations.carex.data.CareXStrings
import com.jkrdinnovations.carex.ui.components.CareXGlassCard
import com.jkrdinnovations.carex.ui.components.CorporateTrustMicroCard
import com.jkrdinnovations.carex.ui.theme.BorderGlass
import com.jkrdinnovations.carex.ui.theme.GoldBorder
import com.jkrdinnovations.carex.ui.theme.GoldBright
import com.jkrdinnovations.carex.ui.theme.GoldDeep
import com.jkrdinnovations.carex.ui.theme.MetallicGold
import com.jkrdinnovations.carex.ui.theme.NavyDeep
import com.jkrdinnovations.carex.ui.theme.PulseCyan
import com.jkrdinnovations.carex.ui.theme.RiskCoral
import com.jkrdinnovations.carex.ui.theme.RiskCoralSoft
import com.jkrdinnovations.carex.ui.theme.SafeTeal
import com.jkrdinnovations.carex.ui.theme.SafeTealSoft
import com.jkrdinnovations.carex.ui.theme.TextMuted
import com.jkrdinnovations.carex.ui.theme.TextPrimary
import com.jkrdinnovations.carex.ui.theme.TextSecondary
import com.jkrdinnovations.carex.ui.theme.WarmAmber
import com.jkrdinnovations.carex.ui.theme.WarmAmberSoft

/**
 * Imperial High-Tech Home X Command Center (strict single-page, non-scrollable):
 * - Gold gradient "ALL-IN-ONE MASTER RUN" trigger below the untouched Hero Panel.
 * - 4 vertically connected sequential step cards with Canvas circuit traces, glowing active border,
 *   horizontal progress bar, and circular RUNNING % progress badge.
 * - Compact 4-node stepper strip ("STEP X OF 4 ACTIVE") above bottom nav.
 * - Transitions cleanly to real-action "Clear Issues" trigger after Phase 1 finishes.
 * - Zero SAF, zero ads, zero paywalls, zero fake detections/kills.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeXScreen(
    isAllInOneRunning: Boolean,
    allInOneSteps: List<AllInOneStepResult>,
    isClearingIssues: Boolean,
    clearPhaseSteps: List<AllInOneStepResult>,
    flaggedPackages: List<String>,
    showSummarySheet: Boolean,
    strings: CareXStrings,
    onRunAllInOne: () -> Unit,
    onRunClearIssues: () -> Unit,
    onShowSummarySheetChange: (Boolean) -> Unit,
    onOpenReportX: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    val showingPhase2 = clearPhaseSteps.isNotEmpty()
    val displaySteps = when {
        showingPhase2 -> clearPhaseSteps
        allInOneSteps.isNotEmpty() -> allInOneSteps
        else -> listOf(
            AllInOneStepResult("clean", strings.tabClean, AllInOneStatus.PENDING, 0f, "StatFs • ownCacheKb"),
            AllInOneStepResult("scan", strings.tabScan, AllInOneStatus.PENDING, 0f, "Local app hygiene"),
            AllInOneStepResult("boost", strings.tabBoost, AllInOneStatus.PENDING, 0f, "RAM snapshot only"),
            AllInOneStepResult("cool", strings.tabCool, AllInOneStatus.PENDING, 0f, "Battery °C & voltage"),
        )
    }

    val auditDoneCount = allInOneSteps.count {
        it.status == AllInOneStatus.OK || it.status == AllInOneStatus.WARNING || it.status == AllInOneStatus.FAULT
    }
    val hasCompletedAudit = !isAllInOneRunning && allInOneSteps.isNotEmpty() && auditDoneCount == allInOneSteps.size
    val busy = isAllInOneRunning || isClearingIssues

    val activeIndex = displaySteps.indexOfFirst { it.status == AllInOneStatus.RUNNING }
    val nextInQueueIndex = if (activeIndex >= 0) {
        displaySteps.indexOfFirst { it.status == AllInOneStatus.PENDING }
    } else {
        -1
    }

    val openStorageSettings: () -> Unit = {
        try {
            context.startActivity(Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS))
        } catch (_: Exception) {
            try {
                context.startActivity(Intent(Settings.ACTION_SETTINGS))
            } catch (_: Exception) {
            }
        }
    }

    val openFlaggedAppInfo: () -> Unit = {
        val pkg = flaggedPackages.firstOrNull()
        if (!pkg.isNullOrBlank()) {
            try {
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.parse("package:$pkg")
                }
                context.startActivity(intent)
            } catch (_: Exception) {
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .widthIn(max = 600.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            // Primary Trigger Area: "ALL-IN-ONE MASTER RUN" -> transitions to "CLEAR ISSUES" after completion
            if (!hasCompletedAudit) {
                ImperialMasterRunButton(
                    isRunning = isAllInOneRunning,
                    completedCount = auditDoneCount,
                    enabled = !busy,
                    onClick = onRunAllInOne,
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = onRunAllInOne,
                        enabled = !busy,
                        border = BorderStroke(1.dp, GoldBorder),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldBright),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 9.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .weight(0.9f)
                            .testTag("home_all_in_one_button"),
                    ) {
                        Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "RE-RUN",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp,
                            ),
                            maxLines = 1,
                        )
                    }
                    Button(
                        onClick = onRunClearIssues,
                        enabled = !busy,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                            contentColor = NavyDeep,
                        ),
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .weight(1.4f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = if (isClearingIssues) {
                                        listOf(Color(0xFF15315A), Color(0xFF0F2240))
                                    } else {
                                        listOf(GoldBright, MetallicGold, GoldDeep)
                                    },
                                ),
                            )
                            .border(
                                width = 1.2.dp,
                                color = if (isClearingIssues) PulseCyan else Color(0xFFFFF1B8),
                                shape = RoundedCornerShape(14.dp),
                            )
                            .testTag("home_clear_issues_button"),
                    ) {
                        if (isClearingIssues) {
                            CircularProgressIndicator(
                                color = PulseCyan,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp),
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.CleaningServices,
                                contentDescription = "Clear Issues",
                                tint = NavyDeep,
                                modifier = Modifier.size(17.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isClearingIssues) "CLEARING…" else "CLEAR ISSUES",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = if (isClearingIssues) TextPrimary else NavyDeep,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                            ),
                            maxLines = 1,
                        )
                    }
                }
            }

            // 4 Connected Sequential Step Cards with left vertical circuit-connector rail
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                VerticalCircuitRail(
                    steps = displaySteps,
                    modifier = Modifier
                        .width(18.dp)
                        .fillMaxHeight(),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    displaySteps.forEachIndexed { index, step ->
                        val isNextInQueue = index == nextInQueueIndex
                        val onStepClick: () -> Unit = {
                            when (step.id) {
                                "storage_shortcut" -> openStorageSettings()
                                "app_info" -> if (flaggedPackages.isNotEmpty()) openFlaggedAppInfo()
                                else -> if (hasCompletedAudit) onShowSummarySheetChange(true)
                            }
                        }
                        val showShortcutIcon =
                            (step.id == "storage_shortcut" && step.status != AllInOneStatus.PENDING) ||
                                (step.id == "app_info" && flaggedPackages.isNotEmpty() && step.status != AllInOneStatus.PENDING)

                        ImperialStepCard(
                            stepNumber = index + 1,
                            step = step,
                            isNextInQueue = isNextInQueue,
                            showShortcutIcon = showShortcutIcon,
                            enabled = !busy && (hasCompletedAudit || showShortcutIcon),
                            onClick = onStepClick,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Compact 4-Node Stepper Strip above bottom nav ("STEP X OF 4 ACTIVE")
            ImperialFourNodeStepperStrip(
                steps = displaySteps,
                activeIndex = activeIndex,
                showingPhase2 = showingPhase2,
                hasCompletedAudit = hasCompletedAudit,
                isBusy = busy,
                onClick = {
                    if (hasCompletedAudit && !busy) {
                        onShowSummarySheetChange(true)
                    }
                },
            )

            CorporateTrustMicroCard(
                tabKey = "home",
                moduleTitle = "Home X • Master Audit",
                microSummary = "JK RD INNOVATIONS • 100% On-Device Live Audit",
                apiEvidence = "Runs StatFs storage, local cacheDir/codeCacheDir size, PackageManager launcher-app hygiene, ActivityManager.MemoryInfo, BatteryManager, and PowerManager thermal status sequentially.",
                privacyGuarantee = "Zero background polling, zero fake detections or RAM kills, zero auto-deletion, and cookies stay untouched.",
            )
        }
    }

    // Compact Non-Scrollable Summary / Fault Sheet on Home X
    if (showSummarySheet && allInOneSteps.isNotEmpty()) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { onShowSummarySheetChange(false) },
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
            AllInOneSummarySheetContent(
                steps = allInOneSteps,
                onClearIssues = {
                    onShowSummarySheetChange(false)
                    onRunClearIssues()
                },
                onOpenReportX = {
                    onShowSummarySheetChange(false)
                    onOpenReportX()
                },
                onDismiss = { onShowSummarySheetChange(false) },
            )
        }
    }
}

@Composable
private fun ImperialMasterRunButton(
    isRunning: Boolean,
    completedCount: Int,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(15.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("home_all_in_one_button")
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    colors = if (isRunning) {
                        listOf(Color(0xFF0E294D), Color(0xFF091B35), Color(0xFF0E294D))
                    } else {
                        listOf(GoldBright, MetallicGold, GoldDeep)
                    },
                ),
            )
            .border(
                width = 1.3.dp,
                brush = Brush.horizontalGradient(
                    colors = if (isRunning) {
                        listOf(PulseCyan, GoldBright, PulseCyan)
                    } else {
                        listOf(Color(0xFFFFF4C2), GoldBright, Color(0xFFFFF4C2))
                    },
                ),
                shape = shape,
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (isRunning) {
                CircularProgressIndicator(
                    color = PulseCyan,
                    strokeWidth = 2.2.dp,
                    modifier = Modifier.size(18.dp),
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "All-in-One Master Run",
                    tint = NavyDeep,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (isRunning) {
                    "MASTER RUN • $completedCount/4 ACTIVE"
                } else {
                    "ALL-IN-ONE MASTER RUN"
                },
                style = MaterialTheme.typography.titleSmall.copy(
                    color = if (isRunning) TextPrimary else NavyDeep,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.9.sp,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun VerticalCircuitRail(
    steps: List<AllInOneStepResult>,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val count = steps.size.coerceAtLeast(1)
        val cx = size.width / 2f
        val segmentH = size.height / count
        val centers = List(count) { i -> Offset(cx, segmentH * (i + 0.5f)) }

        for (i in 0 until count - 1) {
            val from = centers[i]
            val to = centers[i + 1]
            val lineColor = when (steps[i].status) {
                AllInOneStatus.OK -> SafeTeal.copy(alpha = 0.85f)
                AllInOneStatus.WARNING -> WarmAmber.copy(alpha = 0.85f)
                AllInOneStatus.FAULT -> RiskCoral.copy(alpha = 0.85f)
                AllInOneStatus.RUNNING -> PulseCyan
                AllInOneStatus.PENDING -> Color(0x4438BDF8)
            }
            drawLine(
                color = lineColor,
                start = Offset(from.x, from.y + 6.dp.toPx()),
                end = Offset(to.x, to.y - 6.dp.toPx()),
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }

        centers.forEachIndexed { i, c ->
            val nodeColor = when (steps[i].status) {
                AllInOneStatus.OK -> SafeTeal
                AllInOneStatus.WARNING -> WarmAmber
                AllInOneStatus.FAULT -> RiskCoral
                AllInOneStatus.RUNNING -> PulseCyan
                AllInOneStatus.PENDING -> Color(0x6694A3B8)
            }
            if (steps[i].status == AllInOneStatus.RUNNING) {
                drawCircle(
                    color = PulseCyan.copy(alpha = 0.28f),
                    radius = 7.dp.toPx(),
                    center = c,
                )
            }
            drawCircle(
                color = NavyDeep,
                radius = 4.6.dp.toPx(),
                center = c,
            )
            drawCircle(
                color = nodeColor,
                radius = 4.6.dp.toPx(),
                center = c,
                style = Stroke(width = 1.5.dp.toPx()),
            )
            if (steps[i].status != AllInOneStatus.PENDING) {
                drawCircle(
                    color = nodeColor,
                    radius = 2.1.dp.toPx(),
                    center = c,
                )
            }
            // Horizontal micro-trace into each card
            drawLine(
                color = nodeColor.copy(alpha = 0.65f),
                start = Offset(c.x + 4.6.dp.toPx(), c.y),
                end = Offset(size.width, c.y),
                strokeWidth = 1.1.dp.toPx(),
            )
        }
    }
}

@Composable
private fun ImperialStepCard(
    stepNumber: Int,
    step: AllInOneStepResult,
    isNextInQueue: Boolean,
    showShortcutIcon: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val icon: ImageVector = when (step.id) {
        "clean", "clear_cache" -> Icons.Rounded.CleaningServices
        "scan", "app_info" -> Icons.Rounded.Shield
        "boost" -> Icons.Rounded.RocketLaunch
        "storage_shortcut" -> Icons.Rounded.Storage
        "recheck" -> Icons.Rounded.Refresh
        else -> Icons.Rounded.Thermostat
    }

    val isActive = step.status == AllInOneStatus.RUNNING
    val accentColor = when (step.status) {
        AllInOneStatus.PENDING -> if (isNextInQueue) PulseCyan.copy(alpha = 0.78f) else TextMuted
        AllInOneStatus.RUNNING -> PulseCyan
        AllInOneStatus.OK -> SafeTeal
        AllInOneStatus.WARNING -> WarmAmber
        AllInOneStatus.FAULT -> RiskCoral
    }

    val animatedFill by animateFloatAsState(
        targetValue = step.progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 340),
        label = "stepFill_${step.id}",
    )

    val shape = RoundedCornerShape(12.dp)
    val cardBorderBrush = when {
        isActive -> Brush.horizontalGradient(listOf(GoldBright, PulseCyan, GoldBright))
        step.status == AllInOneStatus.OK -> Brush.horizontalGradient(listOf(SafeTeal.copy(alpha = 0.6f), Color(0x440D2A4A)))
        step.status == AllInOneStatus.WARNING -> Brush.horizontalGradient(listOf(WarmAmber.copy(alpha = 0.75f), GoldBorder.copy(alpha = 0.4f)))
        step.status == AllInOneStatus.FAULT -> Brush.horizontalGradient(listOf(RiskCoral.copy(alpha = 0.8f), RiskCoral.copy(alpha = 0.35f)))
        isNextInQueue -> Brush.horizontalGradient(listOf(PulseCyan.copy(alpha = 0.45f), BorderGlass))
        else -> Brush.horizontalGradient(listOf(BorderGlass, Color(0x281E3A5F)))
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_step_box_${step.id}")
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    colors = if (isActive) {
                        listOf(Color(0xE6102849), Color(0xE6091930))
                    } else {
                        listOf(Color(0xD90A1930), Color(0xD9071224))
                    },
                ),
            )
            .border(
                width = if (isActive) 1.4.dp else 0.9.dp,
                brush = cardBorderBrush,
                shape = shape,
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (animatedFill > 0f) {
            Box(modifier = Modifier.matchParentSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedFill)
                        .matchParentSize()
                        .background(
                            accentColor.copy(alpha = if (isActive) 0.14f else 0.06f),
                        ),
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.15f))
                        .border(0.9.dp, accentColor.copy(alpha = 0.55f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = step.title,
                        tint = accentColor,
                        modifier = Modifier.size(14.dp),
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "$stepNumber. ${step.title}",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = if (isActive) GoldBright else TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    val subtitleText = when {
                        step.status == AllInOneStatus.PENDING && isNextInQueue -> "NEXT IN QUEUE"
                        step.status == AllInOneStatus.PENDING && step.summary.isBlank() -> "PENDING"
                        else -> step.summary.ifBlank { "PENDING" }
                    }
                    Text(
                        text = subtitleText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = when {
                                step.status == AllInOneStatus.PENDING && isNextInQueue -> PulseCyan
                                step.status == AllInOneStatus.PENDING -> TextMuted
                                isActive -> TextPrimary
                                else -> TextSecondary
                            },
                            fontSize = 10.sp,
                            fontWeight = if (isNextInQueue && step.status == AllInOneStatus.PENDING) FontWeight.Bold else FontWeight.Normal,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))

                // Right live indicator: Circular progress % ring when RUNNING, real status icon/pill otherwise
                when {
                    isActive -> CircularProgressPercentBadge(
                        progress = animatedFill,
                        ringColor = PulseCyan,
                    )
                    showShortcutIcon -> Icon(
                        imageVector = Icons.Rounded.OpenInNew,
                        contentDescription = "Open",
                        tint = GoldBright,
                        modifier = Modifier.size(16.dp),
                    )
                    step.status == AllInOneStatus.PENDING -> Text(
                        text = if (isNextInQueue) "NEXT" else "PENDING",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (isNextInQueue) PulseCyan else TextMuted,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp,
                        ),
                    )
                    step.status == AllInOneStatus.OK -> Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "OK",
                        tint = SafeTeal,
                        modifier = Modifier.size(18.dp),
                    )
                    step.status == AllInOneStatus.WARNING -> Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = "Notice",
                        tint = WarmAmber,
                        modifier = Modifier.size(18.dp),
                    )
                    step.status == AllInOneStatus.FAULT -> Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = "Fault",
                        tint = RiskCoral,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(3.dp))

            // Horizontal live progress trace
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.8.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color(0x331E3A5F)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedFill)
                        .height(2.8.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(
                            if (isActive) {
                                Brush.horizontalGradient(listOf(GoldBright, PulseCyan))
                            } else {
                                Brush.horizontalGradient(listOf(accentColor, accentColor))
                            },
                        ),
                )
            }
        }
    }
}

@Composable
private fun CircularProgressPercentBadge(
    progress: Float,
    ringColor: Color,
) {
    val pct = (progress.coerceIn(0f, 1f) * 100).toInt()
    Box(
        modifier = Modifier.size(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 2.5.dp.toPx()
            val inset = strokePx / 2f
            drawArc(
                color = Color(0x3338BDF8),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = Size(size.width - strokePx, size.height - strokePx),
                style = Stroke(width = strokePx),
            )
            drawArc(
                brush = Brush.sweepGradient(listOf(GoldBright, ringColor, GoldBright)),
                startAngle = -90f,
                sweepAngle = (progress.coerceIn(0.08f, 1f) * 360f),
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = Size(size.width - strokePx, size.height - strokePx),
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
        }
        Text(
            text = "$pct%",
            style = MaterialTheme.typography.labelSmall.copy(
                color = GoldBright,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
        )
    }
}

@Composable
private fun ImperialFourNodeStepperStrip(
    steps: List<AllInOneStepResult>,
    activeIndex: Int,
    showingPhase2: Boolean,
    hasCompletedAudit: Boolean,
    isBusy: Boolean,
    onClick: () -> Unit,
) {
    val doneCount = steps.count {
        it.status == AllInOneStatus.OK || it.status == AllInOneStatus.WARNING || it.status == AllInOneStatus.FAULT
    }
    val statusText = when {
        activeIndex >= 0 && showingPhase2 -> "CLEAR STEP ${activeIndex + 1} OF ${steps.size} ACTIVE"
        activeIndex >= 0 -> "STEP ${activeIndex + 1} OF ${steps.size} ACTIVE"
        showingPhase2 && !isBusy -> "PHASE 2 COMPLETE • VIEW SUMMARY"
        hasCompletedAudit -> "$doneCount/${steps.size} COMPLETE • VIEW SUMMARY"
        else -> "READY • 4-STEP MASTER RUN"
    }
    val accent = when {
        activeIndex >= 0 -> PulseCyan
        showingPhase2 && !isBusy -> SafeTeal
        hasCompletedAudit -> GoldBright
        else -> TextSecondary
    }

    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_view_summary_button")
            .clip(shape)
            .background(Color(0xD90A1930))
            .border(
                width = 0.9.dp,
                color = when {
                    activeIndex >= 0 -> PulseCyan.copy(alpha = 0.7f)
                    hasCompletedAudit -> GoldBorder
                    else -> BorderGlass
                },
                shape = shape,
            )
            .clickable(enabled = hasCompletedAudit && !isBusy, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // 4 horizontal connected nodes
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.width(96.dp),
        ) {
            steps.forEachIndexed { idx, step ->
                val nodeColor = when (step.status) {
                    AllInOneStatus.OK -> SafeTeal
                    AllInOneStatus.WARNING -> WarmAmber
                    AllInOneStatus.FAULT -> RiskCoral
                    AllInOneStatus.RUNNING -> PulseCyan
                    AllInOneStatus.PENDING -> Color(0x5564748B)
                }
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(
                            if (step.status == AllInOneStatus.PENDING) Color.Transparent else nodeColor.copy(alpha = 0.22f),
                        )
                        .border(1.2.dp, nodeColor, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "${idx + 1}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (step.status == AllInOneStatus.PENDING) TextMuted else nodeColor,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }
                if (idx < steps.lastIndex) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(1.5.dp)
                            .background(nodeColor.copy(alpha = 0.65f)),
                    )
                }
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = statusText,
            style = MaterialTheme.typography.labelSmall.copy(
                color = accent,
                fontWeight = FontWeight.Bold,
                fontSize = 9.5.sp,
                letterSpacing = 0.5.sp,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun AllInOneSummarySheetContent(
    steps: List<AllInOneStepResult>,
    onClearIssues: () -> Unit,
    onOpenReportX: () -> Unit,
    onDismiss: () -> Unit,
) {
    val completedCount = steps.count {
        it.status == AllInOneStatus.OK || it.status == AllInOneStatus.WARNING || it.status == AllInOneStatus.FAULT
    }
    val noticeCount = steps.count { it.status == AllInOneStatus.WARNING || it.status == AllInOneStatus.FAULT }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$completedCount/${steps.size} Completed",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = GoldBright,
                        fontWeight = FontWeight.Bold,
                    ),
                )
                Text(
                    text = if (noticeCount == 0) {
                        "All checks returned normal live values."
                    } else {
                        "$noticeCount real notice(s) • Cookies & user files untouched"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary),
                    maxLines = 1,
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("all_in_one_sheet_close"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close",
                    tint = TextSecondary,
                )
            }
        }

        HorizontalDivider(color = GoldBorder.copy(alpha = 0.4f))

        steps.forEachIndexed { idx, step ->
            val accent = when (step.status) {
                AllInOneStatus.OK -> SafeTeal
                AllInOneStatus.WARNING -> WarmAmber
                AllInOneStatus.FAULT -> RiskCoral
                else -> PulseCyan
            }
            val bg = when (step.status) {
                AllInOneStatus.OK -> SafeTealSoft
                AllInOneStatus.WARNING -> WarmAmberSoft
                AllInOneStatus.FAULT -> RiskCoralSoft
                else -> Color(0x55071120)
            }
            CareXGlassCard(contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${idx + 1}. ${step.title}",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                        ),
                        modifier = Modifier.weight(1f),
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(bg)
                            .border(0.6.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 7.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = when (step.status) {
                                AllInOneStatus.OK -> "OK"
                                AllInOneStatus.WARNING -> "Notice"
                                AllInOneStatus.FAULT -> "Fault"
                                else -> step.status.name
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = accent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                            ),
                        )
                    }
                }
                Text(
                    text = step.summary,
                    style = MaterialTheme.typography.labelSmall.copy(color = TextPrimary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!step.causeDetail.isNullOrBlank()) {
                    Text(
                        text = "Cause: ${step.causeDetail}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = accent,
                            fontSize = 10.sp,
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = onOpenReportX,
                border = BorderStroke(1.dp, PulseCyan),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = PulseCyan),
                modifier = Modifier
                    .weight(1f)
                    .testTag("all_in_one_open_report_x"),
            ) {
                Icon(Icons.Rounded.Assignment, null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "Report X", maxLines = 1, fontSize = 12.sp)
            }
            Button(
                onClick = onClearIssues,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MetallicGold,
                    contentColor = NavyDeep,
                ),
                modifier = Modifier
                    .weight(1.2f)
                    .testTag("all_in_one_sheet_clear_issues"),
            ) {
                Icon(Icons.Rounded.CleaningServices, null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "Clear Issues", fontWeight = FontWeight.Bold, maxLines = 1, fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
    }
}
