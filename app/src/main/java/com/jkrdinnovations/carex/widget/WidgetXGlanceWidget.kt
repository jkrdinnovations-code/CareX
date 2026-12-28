package com.jkrdinnovations.carex.widget

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.Action
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.jkrdinnovations.carex.MainActivity
import com.jkrdinnovations.carex.R
import com.jkrdinnovations.carex.data.CareXPrefs
import com.jkrdinnovations.carex.data.DeviceTelemetryRepository
import com.jkrdinnovations.carex.data.TelemetryFormat
import com.jkrdinnovations.carex.data.stringsFor

/**
 * Widget X (4x2 Jetpack Glance AppWidget):
 * - Unique carex://widget/<dest> Uri per PendingIntent to prevent Android extra collisions across all 7 deep-links.
 * - 2 balanced rows of 3 shortcut chips to eliminate clipping/overlap across EN, TA, HI, ES, FR, and Arabic RTL.
 * - Standardized binary GiB storage and %.1f°C BatteryManager temperature formatting.
 */
class WidgetXGlanceWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val prefs = CareXPrefs(context)
        val language = prefs.getLanguage()
        val strings = stringsFor(language)
        val telemetry = DeviceTelemetryRepository(context).readTelemetry()

        val tempText = TelemetryFormat.formatTempC(telemetry.batteryTempC)
        val storageText = TelemetryFormat.formatGiB(telemetry.freeStorageGb, telemetry.hasTelemetry)
        val healthText = TelemetryFormat.formatPercent(telemetry.healthScore, telemetry.hasTelemetry)
        val ramText = TelemetryFormat.formatPercent(telemetry.ramUsedPercent, telemetry.hasTelemetry)

        provideContent {
            GlanceTheme {
                WidgetXContent(
                    context = context,
                    appName = strings.appName,
                    langBadge = language.shortLabel,
                    isRtl = language.isRtl,
                    healthValue = healthText,
                    storageValue = storageText,
                    storageLabel = strings.freeLabel,
                    tempValue = tempText,
                    tempLabel = strings.tempLabel,
                    ramValue = ramText,
                    ramLabel = strings.ramLabel,
                    homeLabel = strings.tabHome,
                    cleanLabel = strings.tabClean,
                    scanLabel = strings.tabScan,
                    boostLabel = strings.tabBoost,
                    coolLabel = strings.tabCool,
                    reportLabel = strings.reportXTitle,
                    runXLabel = strings.runXTitle,
                )
            }
        }
    }

    companion object {
        const val EXTRA_WIDGET_DEST = "extra_widget_destination"
        const val DEST_HOME = "home"
        const val DEST_CLEAN = "clean"
        const val DEST_SCAN = "scan"
        const val DEST_BOOST = "boost"
        const val DEST_COOL = "cool"
        const val DEST_REPORT = "report"
        const val DEST_RUN_X = "run_x"

        /**
         * Assigns a unique data URI (carex://widget/<dest>) so Android PendingIntent matching
         * keeps all 7 deep-link targets strictly distinct instead of collapsing extras.
         */
        fun deepLinkAction(context: Context, destination: String): Action {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("carex://widget/$destination"), context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(EXTRA_WIDGET_DEST, destination)
            }
            return actionStartActivity(intent)
        }

        suspend fun updateAllNow(context: Context) {
            try {
                WidgetXGlanceWidget().updateAll(context.applicationContext)
            } catch (_: Exception) {
            }
        }
    }
}

class WidgetXGlanceReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = WidgetXGlanceWidget()
}

class WidgetXRefreshAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        WidgetXGlanceWidget().update(context, glanceId)
    }
}

@Composable
private fun WidgetXContent(
    context: Context,
    appName: String,
    langBadge: String,
    isRtl: Boolean,
    healthValue: String,
    storageValue: String,
    storageLabel: String,
    tempValue: String,
    tempLabel: String,
    ramValue: String,
    ramLabel: String,
    homeLabel: String,
    cleanLabel: String,
    scanLabel: String,
    boostLabel: String,
    coolLabel: String,
    reportLabel: String,
    runXLabel: String,
) {
    val navyBg = Color(0xFF071120)
    val tileBg = Color(0xFF102444)
    val gold = Color(0xFFD4AF37)
    val goldBright = Color(0xFFF3DC86)
    val cyan = Color(0xFF38BDF8)
    val teal = Color(0xFF2DD4BF)
    val textLight = Color(0xFFF1F5F9)
    val textMuted = Color(0xFFA3B3C9)

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(navyBg)
            .cornerRadius(18.dp)
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        // Row 1: Header (mirrors cleanly for Arabic RTL)
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (!isRtl) {
                HeaderBrandCluster(context, appName, goldBright, healthValue, cyan)
                Spacer(modifier = GlanceModifier.defaultWeight())
                HeaderActionsCluster(context, langBadge, runXLabel, tileBg, gold, goldBright, navyBg)
            } else {
                HeaderActionsCluster(context, langBadge, runXLabel, tileBg, gold, goldBright, navyBg)
                Spacer(modifier = GlanceModifier.defaultWeight())
                HeaderBrandCluster(context, appName, goldBright, healthValue, cyan)
            }
        }

        Spacer(modifier = GlanceModifier.height(3.dp))

        // Row 2: Live Telemetry Strip (Free GiB, Temp °C, RAM % / tap to refresh)
        val metrics = listOf(
            QuadMetric(storageValue, storageLabel, cyan, WidgetXGlanceWidget.deepLinkAction(context, WidgetXGlanceWidget.DEST_CLEAN)),
            QuadMetric(tempValue, tempLabel, teal, WidgetXGlanceWidget.deepLinkAction(context, WidgetXGlanceWidget.DEST_COOL)),
            QuadMetric(ramValue, ramLabel, textLight, actionRunCallback<WidgetXRefreshAction>()),
        )
        val orderedMetrics = if (isRtl) metrics.reversed() else metrics

        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            orderedMetrics.forEachIndexed { idx, m ->
                MetricChip(
                    value = m.value,
                    label = m.label,
                    valueColor = m.color,
                    tileBg = tileBg,
                    labelColor = textMuted,
                    modifier = GlanceModifier
                        .defaultWeight()
                        .clickable(m.action),
                )
                if (idx < orderedMetrics.lastIndex) {
                    Spacer(modifier = GlanceModifier.width(4.dp))
                }
            }
        }

        Spacer(modifier = GlanceModifier.height(3.dp))

        // Rows 3 & 4: 2 balanced rows of 3 deep-link chips (zero overlap/clipping, comfortable hit targets)
        val rowA = listOf(
            Triple(homeLabel, WidgetXGlanceWidget.DEST_HOME, goldBright),
            Triple(cleanLabel, WidgetXGlanceWidget.DEST_CLEAN, cyan),
            Triple(scanLabel, WidgetXGlanceWidget.DEST_SCAN, teal),
        )
        val rowB = listOf(
            Triple(boostLabel, WidgetXGlanceWidget.DEST_BOOST, goldBright),
            Triple(coolLabel, WidgetXGlanceWidget.DEST_COOL, teal),
            Triple(reportLabel, WidgetXGlanceWidget.DEST_REPORT, cyan),
        )

        ShortcutRow(context = context, items = if (isRtl) rowA.reversed() else rowA, tileBg = tileBg)
        Spacer(modifier = GlanceModifier.height(3.dp))
        ShortcutRow(context = context, items = if (isRtl) rowB.reversed() else rowB, tileBg = tileBg)
    }
}

private data class QuadMetric(
    val value: String,
    val label: String,
    val color: Color,
    val action: Action,
)

@Composable
private fun ShortcutRow(
    context: Context,
    items: List<Triple<String, String, Color>>,
    tileBg: Color,
) {
    Row(
        modifier = GlanceModifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEachIndexed { idx, (label, dest, color) ->
            Box(
                modifier = GlanceModifier
                    .defaultWeight()
                    .height(22.dp)
                    .background(tileBg)
                    .cornerRadius(7.dp)
                    .padding(horizontal = 4.dp)
                    .clickable(WidgetXGlanceWidget.deepLinkAction(context, dest)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = TextStyle(
                        color = ColorProvider(color),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                    ),
                    maxLines = 1,
                )
            }
            if (idx < items.lastIndex) {
                Spacer(modifier = GlanceModifier.width(4.dp))
            }
        }
    }
}

@Composable
private fun HeaderBrandCluster(
    context: Context,
    appName: String,
    goldBright: Color,
    healthValue: String,
    cyan: Color,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = GlanceModifier.clickable(WidgetXGlanceWidget.deepLinkAction(context, WidgetXGlanceWidget.DEST_HOME)),
    ) {
        Image(
            provider = ImageProvider(R.drawable.carex_logo_emblem),
            contentDescription = appName,
            modifier = GlanceModifier
                .size(20.dp)
                .cornerRadius(5.dp),
        )
        Spacer(modifier = GlanceModifier.width(5.dp))
        Text(
            text = appName,
            style = TextStyle(
                color = ColorProvider(goldBright),
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
        )
        Spacer(modifier = GlanceModifier.width(5.dp))
        Text(
            text = healthValue,
            style = TextStyle(
                color = ColorProvider(cyan),
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
        )
    }
}

@Composable
private fun HeaderActionsCluster(
    context: Context,
    langBadge: String,
    runXLabel: String,
    tileBg: Color,
    gold: Color,
    goldBright: Color,
    navyBg: Color,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = GlanceModifier
                .height(22.dp)
                .background(tileBg)
                .cornerRadius(7.dp)
                .padding(horizontal = 6.dp)
                .clickable(actionRunCallback<WidgetXRefreshAction>()),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = langBadge,
                style = TextStyle(
                    color = ColorProvider(goldBright),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
        }
        Spacer(modifier = GlanceModifier.width(4.dp))
        Box(
            modifier = GlanceModifier
                .height(22.dp)
                .background(gold)
                .cornerRadius(8.dp)
                .padding(horizontal = 9.dp)
                .clickable(WidgetXGlanceWidget.deepLinkAction(context, WidgetXGlanceWidget.DEST_RUN_X)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = runXLabel,
                style = TextStyle(
                    color = ColorProvider(navyBg),
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
        }
    }
}

@Composable
private fun MetricChip(
    value: String,
    label: String,
    valueColor: Color,
    tileBg: Color,
    labelColor: Color,
    modifier: GlanceModifier = GlanceModifier,
) {
    Column(
        modifier = modifier
            .background(tileBg)
            .cornerRadius(8.dp)
            .padding(horizontal = 4.dp, vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            style = TextStyle(
                color = ColorProvider(valueColor),
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            ),
            maxLines = 1,
        )
        Text(
            text = label,
            style = TextStyle(
                color = ColorProvider(labelColor),
                fontSize = 8.5.sp,
                textAlign = TextAlign.Center,
            ),
            maxLines = 1,
        )
    }
}
