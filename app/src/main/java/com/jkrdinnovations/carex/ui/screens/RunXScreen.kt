package com.jkrdinnovations.carex.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.HourglassEmpty
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jkrdinnovations.carex.data.CareXStrings
import com.jkrdinnovations.carex.data.RunXStepState
import com.jkrdinnovations.carex.data.RunXStepStatus
import com.jkrdinnovations.carex.ui.components.CareXGlassCard
import com.jkrdinnovations.carex.ui.components.LinearGlowBar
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
 * Strict single-page, non-scrollable Run X screen.
 * Read-only pipeline: Scan X -> Clean X -> Cool X -> Boost X -> Final Success.
 */
@Composable
fun RunXScreen(
    isRunning: Boolean,
    completed: Boolean,
    progress: Float,
    steps: List<RunXStepState>,
    strings: CareXStrings,
    onStartAgain: () -> Unit,
    onDoneToHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedContent(
        targetState = completed && !isRunning,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "runXFinalState",
        modifier = modifier.fillMaxSize(),
    ) { showFinalSuccess ->
        if (showFinalSuccess) {
            RunXFinalSuccessView(
                steps = steps,
                strings = strings,
                onDoneToHome = onDoneToHome,
                onStartAgain = onStartAgain,
            )
        } else {
            RunXPipelineProgressView(
                progress = progress,
                steps = steps,
                strings = strings,
            )
        }
    }
}

@Composable
private fun RunXPipelineProgressView(
    progress: Float,
    steps: List<RunXStepState>,
    strings: CareXStrings,
) {
    Column(
        modifier = Modifier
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
                    text = strings.runXPageTitle,
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = GoldBright,
                        fontWeight = FontWeight.Bold,
                    ),
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = GoldBright,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }

            LinearGlowBar(
                progress = progress.coerceAtLeast(0.05f),
                color = GoldBright,
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                steps.forEach { step ->
                    RunXStepRow(
                        step = step,
                        strings = strings,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun RunXFinalSuccessView(
    steps: List<RunXStepState>,
    strings: CareXStrings,
    onDoneToHome: () -> Unit,
    onStartAgain: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .testTag("run_x_final_success_screen"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .widthIn(max = 600.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CareXGlassCard(
                goldBorder = true,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(SafeTeal.copy(alpha = 0.35f), Color.Transparent),
                                ),
                            )
                            .border(1.5.dp, SafeTeal, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = strings.runXSuccessTitle,
                            tint = SafeTeal,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.runXSuccessTitle,
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = GoldBright,
                                fontWeight = FontWeight.Bold,
                            ),
                            maxLines = 1,
                        )
                        Text(
                            text = strings.runXSuccessSubtitle,
                            style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // 2x2 compact step results grid
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                steps.chunked(2).forEach { rowSteps ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        rowSteps.forEach { step ->
                            RunXStepCompactTile(
                                step = step,
                                strings = strings,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (rowSteps.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onStartAgain,
                    border = BorderStroke(1.dp, GoldBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldBright),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("run_x_restart_button"),
                ) {
                    Text(
                        text = strings.runXStartAgain,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        maxLines = 1,
                    )
                }
                Button(
                    onClick = onDoneToHome,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MetallicGold,
                        contentColor = NavyDeep,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("run_x_done_button"),
                ) {
                    Text(
                        text = strings.runXSuccessDone,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun RunXStepRow(
    step: RunXStepState,
    strings: CareXStrings,
    modifier: Modifier = Modifier,
) {
    val (label, icon) = when (step.id) {
        "scan" -> strings.runXStepScan to Icons.Rounded.Shield
        "clean" -> strings.runXStepClean to Icons.Rounded.CleaningServices
        "cool" -> strings.runXStepCool to Icons.Rounded.Thermostat
        else -> strings.runXStepBoost to Icons.Rounded.RocketLaunch
    }
    val accent = when (step.status) {
        RunXStepStatus.DONE -> SafeTeal
        RunXStepStatus.RUNNING -> PulseCyan
        RunXStepStatus.PENDING -> TextMuted
    }

    CareXGlassCard(
        modifier = modifier,
        cyanAccent = step.status == RunXStepStatus.RUNNING,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f))
                    .border(0.9.dp, accent.copy(alpha = 0.5f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accent,
                    modifier = Modifier.size(16.dp),
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary, fontSize = 13.sp),
                    maxLines = 1,
                )
                if (step.detail.isNotBlank()) {
                    Text(
                        text = step.detail,
                        style = MaterialTheme.typography.labelSmall.copy(color = accent, fontSize = 10.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            when (step.status) {
                RunXStepStatus.RUNNING -> CircularProgressIndicator(
                    color = PulseCyan,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(17.dp),
                )
                RunXStepStatus.DONE -> Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = SafeTeal,
                    modifier = Modifier.size(19.dp),
                )
                RunXStepStatus.PENDING -> Icon(
                    imageVector = Icons.Rounded.HourglassEmpty,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun RunXStepCompactTile(
    step: RunXStepState,
    strings: CareXStrings,
    modifier: Modifier = Modifier,
) {
    val (label, icon) = when (step.id) {
        "scan" -> strings.runXStepScan to Icons.Rounded.Shield
        "clean" -> strings.runXStepClean to Icons.Rounded.CleaningServices
        "cool" -> strings.runXStepCool to Icons.Rounded.Thermostat
        else -> strings.runXStepBoost to Icons.Rounded.RocketLaunch
    }
    CareXGlassCard(
        modifier = modifier,
        contentPadding = PaddingValues(8.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = SafeTeal,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
                textAlign = TextAlign.Center,
            )
            if (step.detail.isNotBlank()) {
                Text(
                    text = step.detail,
                    style = MaterialTheme.typography.labelSmall.copy(color = SafeTeal, fontSize = 10.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
