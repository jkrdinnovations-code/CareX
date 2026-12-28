package com.jkrdinnovations.carex.ui.screens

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
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jkrdinnovations.carex.data.CareXStrings
import com.jkrdinnovations.carex.data.DeviceTelemetry
import com.jkrdinnovations.carex.data.TelemetryFormat
import com.jkrdinnovations.carex.ui.components.CareXGlassCard
import com.jkrdinnovations.carex.ui.components.CorporateTrustMicroCard
import com.jkrdinnovations.carex.ui.components.LinearGlowBar
import com.jkrdinnovations.carex.ui.theme.GoldBright
import com.jkrdinnovations.carex.ui.theme.MetallicGold
import com.jkrdinnovations.carex.ui.theme.NavyDeep
import com.jkrdinnovations.carex.ui.theme.PulseCyan
import com.jkrdinnovations.carex.ui.theme.RiskCoral
import com.jkrdinnovations.carex.ui.theme.SafeTeal
import com.jkrdinnovations.carex.ui.theme.TextPrimary
import com.jkrdinnovations.carex.ui.theme.TextSecondary
import com.jkrdinnovations.carex.ui.theme.WarmAmber

/**
 * Strict single-page, non-scrollable Cool X tab.
 */
@Composable
fun CoolXScreen(
    telemetry: DeviceTelemetry,
    strings: CareXStrings,
    onActivateThermalGuide: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val temp = telemetry.batteryTempC
    val thermalLabel = telemetry.thermalStatusLabel
    val thermalColor = when (thermalLabel) {
        "Critical", "Emergency", "Shutdown", "Severe" -> RiskCoral
        "Moderate", "Light" -> WarmAmber
        "Normal" -> SafeTeal
        else -> TextSecondary
    }
    val statusText = when {
        temp == null -> "Unavailable"
        temp >= 41f -> strings.coolStatusHot
        temp >= 37f -> strings.coolStatusWarm
        else -> strings.coolStatusNormal
    }
    val statusColor = when {
        temp == null -> TextSecondary
        temp >= 41f -> RiskCoral
        temp >= 37f -> WarmAmber
        else -> SafeTeal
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
            Text(
                text = strings.coolHeader,
                style = MaterialTheme.typography.titleLarge.copy(
                    color = GoldBright,
                    fontWeight = FontWeight.Bold,
                ),
            )

            // Thermal Status Card
            CareXGlassCard(
                goldBorder = true,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Thermostat,
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(26.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = TelemetryFormat.formatTempC(temp),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                color = statusColor,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary),
                            maxLines = 1,
                        )
                    }
                    Icon(
                        imageVector = if (telemetry.hasBatteryTelemetry && telemetry.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                        contentDescription = null,
                        tint = if (telemetry.batteryLevel >= 0) GoldBright else TextSecondary,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        text = TelemetryFormat.formatPercent(telemetry.batteryLevel, telemetry.batteryLevel >= 0),
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = if (telemetry.batteryLevel >= 0) GoldBright else TextSecondary,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearGlowBar(
                    progress = if (temp != null) (temp / 50f).coerceIn(0.05f, 1f) else 0f,
                    color = statusColor,
                )
                Spacer(modifier = Modifier.height(5.dp))
                val thresholdLine = when {
                    temp == null -> strings.coolThresholdUnavailable
                    temp >= 40f -> strings.coolThresholdHot
                    temp >= 35f -> strings.coolThresholdWarm
                    else -> strings.coolThresholdNormal
                }
                Text(
                    text = if (telemetry.lastSampledTimeLabel.isNotBlank()) {
                        "$thresholdLine • ${strings.boostSampledPrefix} ${telemetry.lastSampledTimeLabel}"
                    } else {
                        thresholdLine
                    },
                    style = MaterialTheme.typography.labelSmall.copy(color = statusColor),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("cool_thermal_threshold_line"),
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    CoolStatChip(
                        label = strings.coolBatteryLevel,
                        value = if (!telemetry.hasBatteryTelemetry) "Unavailable" else if (telemetry.isCharging) strings.coolCharging else strings.coolDischarging,
                        accent = if (telemetry.hasBatteryTelemetry) GoldBright else TextSecondary,
                        modifier = Modifier.weight(1f),
                    )
                    CoolStatChip(
                        label = strings.coolVoltage,
                        value = if (telemetry.batteryVoltageMv > 0) "${telemetry.batteryVoltageMv} mV" else "Unavailable",
                        accent = if (telemetry.batteryVoltageMv > 0) PulseCyan else TextSecondary,
                        modifier = Modifier.weight(1f),
                    )
                    CoolStatChip(
                        label = strings.coolHealth,
                        value = telemetry.batteryHealthLabel,
                        accent = if (telemetry.batteryHealthLabel != "Unavailable") SafeTeal else TextSecondary,
                        modifier = Modifier.weight(1f),
                    )
                    CoolStatChip(
                        label = "Thermal",
                        value = thermalLabel,
                        accent = thermalColor,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("cool_thermal_status_chip"),
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onActivateThermalGuide,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MetallicGold,
                        contentColor = NavyDeep,
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cool_thermal_guide_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AcUnit,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.coolActionButton,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                    )
                }
            }

            // Compact Cooling Tips Card
            CareXGlassCard(
                cyanAccent = true,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = PulseCyan,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.coolTipsTitle,
                        style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary),
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                listOf(strings.coolTip1, strings.coolTip2, strings.coolTip3).forEach { tip ->
                    Text(
                        text = "• $tip",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextSecondary,
                            fontSize = 11.sp,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(vertical = 1.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            CorporateTrustMicroCard(
                tabKey = "cool",
                moduleTitle = "Cool X • Thermal Telemetry",
                microSummary = "BatteryManager & PowerManager thermal status (API 29+)",
                apiEvidence = "Reads real battery temperature (°C), voltage (mV), charging state, and health via ACTION_BATTERY_CHANGED plus OS thermal status via PowerManager.currentThermalStatus.",
                privacyGuarantee = "Displays Unavailable honestly when sensors do not report. Zero simulated cooling animations or false temperature drops.",
            )
        }
    }
}

@Composable
private fun CoolStatChip(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    CareXGlassCard(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary, fontSize = 10.sp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(
                color = accent,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
