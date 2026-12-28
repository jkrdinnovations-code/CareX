package com.jkrdinnovations.carex.ui.components

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.os.Build
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jkrdinnovations.carex.R
import com.jkrdinnovations.carex.data.AppLanguage
import com.jkrdinnovations.carex.data.CareXStrings
import com.jkrdinnovations.carex.data.CareXTab
import com.jkrdinnovations.carex.data.DeviceTelemetry
import com.jkrdinnovations.carex.data.TelemetryFormat
import com.jkrdinnovations.carex.ui.theme.GoldBorder
import com.jkrdinnovations.carex.ui.theme.GoldBright
import com.jkrdinnovations.carex.ui.theme.GoldDeep
import com.jkrdinnovations.carex.ui.theme.MetallicGold
import com.jkrdinnovations.carex.ui.theme.NavyDeep
import com.jkrdinnovations.carex.ui.theme.PulseCyan
import com.jkrdinnovations.carex.ui.theme.RoyalBlue
import com.jkrdinnovations.carex.ui.theme.RoyalBlueElevated
import com.jkrdinnovations.carex.ui.theme.SafeTeal
import com.jkrdinnovations.carex.ui.theme.TextPrimary
import com.jkrdinnovations.carex.ui.theme.TextSecondary
import com.jkrdinnovations.carex.widget.WidgetXGlanceReceiver
import com.jkrdinnovations.carex.widget.WidgetXGlanceWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun RunXGoldButton(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pulseTransition = rememberInfiniteTransition(label = "pulseWave")
    val glowAlpha by pulseTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glowAlpha",
    )

    val shape = RoundedCornerShape(30.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_run_x_button")
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(GoldBright, MetallicGold, GoldDeep),
                ),
            )
            .border(1.5.dp, Color(0xFFFFF1B8), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        // Left & right heartbeat pulse waveforms matching the Care X emblem
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp),
        ) {
            val midY = size.height / 2f
            val waveColor = Color(0xFF0E7490).copy(alpha = 0.55f * glowAlpha)
            val glowColor = Color(0xFFE0F2FE).copy(alpha = 0.85f * glowAlpha)

            val leftPath = Path().apply {
                moveTo(0f, midY)
                lineTo(size.width * 0.10f, midY)
                lineTo(size.width * 0.13f, midY - 11.dp.toPx())
                lineTo(size.width * 0.16f, midY + 9.dp.toPx())
                lineTo(size.width * 0.19f, midY - 4.dp.toPx())
                lineTo(size.width * 0.22f, midY)
                lineTo(size.width * 0.28f, midY)
            }
            val rightPath = Path().apply {
                moveTo(size.width * 0.72f, midY)
                lineTo(size.width * 0.78f, midY)
                lineTo(size.width * 0.81f, midY - 4.dp.toPx())
                lineTo(size.width * 0.84f, midY + 9.dp.toPx())
                lineTo(size.width * 0.87f, midY - 11.dp.toPx())
                lineTo(size.width * 0.90f, midY)
                lineTo(size.width, midY)
            }

            drawPath(leftPath, waveColor, style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(leftPath, glowColor, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(rightPath, waveColor, style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(rightPath, glowColor, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall.copy(
                    color = NavyDeep,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.6.sp,
                ),
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Color(0xFF1E293B),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun WidgetXPreviewCard(
    telemetry: DeviceTelemetry,
    language: AppLanguage,
    strings: CareXStrings,
    onRunXClick: () -> Unit,
    onSelectTab: (CareXTab) -> Unit,
    onOpenReportX: () -> Unit,
    onPinResult: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    CareXGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("widget_x_preview_card"),
        goldBorder = true,
        contentPadding = PaddingValues(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Widgets,
                contentDescription = strings.widgetXTitle,
                tint = GoldBright,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "${strings.widgetXTitle} • 4×2",
                style = MaterialTheme.typography.titleMedium.copy(color = GoldBright),
                modifier = Modifier.weight(1f),
            )
            Button(
                onClick = { requestPinWidgetX(context, strings, onPinResult) },
                shape = RoundedCornerShape(20.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0x33D4AF37),
                    contentColor = GoldBright,
                ),
                border = BorderStroke(1.dp, GoldBorder),
                modifier = Modifier.testTag("widget_x_pin_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.AddToHomeScreen,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp),
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = strings.widgetXPinButton,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = GoldBright,
                        fontWeight = FontWeight.SemiBold,
                    ),
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Faithful 4x2 Home Screen Widget Replica
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.linearGradient(
                        listOf(RoyalBlueElevated, RoyalBlue, NavyDeep),
                    ),
                )
                .border(1.dp, GoldBorder, RoundedCornerShape(16.dp))
                .padding(12.dp),
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.carex_logo_emblem),
                        contentDescription = strings.appName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(26.dp)
                            .clip(RoundedCornerShape(7.dp)),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.appName,
                            style = MaterialTheme.typography.titleSmall.copy(color = GoldBright),
                        )
                        Text(
                            text = strings.widgetXSubtitle,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextSecondary,
                                fontSize = 9.sp,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Surface(
                        color = Color(0x66071120),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(0.7.dp, Color(0x4438BDF8)),
                    ) {
                        Text(
                            text = language.shortLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = GoldBright,
                                fontWeight = FontWeight.Bold,
                            ),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Brush.horizontalGradient(listOf(GoldBright, MetallicGold)))
                            .clickable(onClick = onRunXClick)
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    ) {
                        Text(
                            text = strings.runXTitle,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = NavyDeep,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    WidgetMiniTile(
                        TelemetryFormat.formatPercent(telemetry.healthScore, telemetry.hasTelemetry),
                        strings.widgetXHealthy,
                        GoldBright,
                        Modifier.weight(1f),
                    )
                    WidgetMiniTile(
                        TelemetryFormat.formatGiB(telemetry.freeStorageGb, telemetry.hasTelemetry),
                        strings.freeLabel,
                        PulseCyan,
                        Modifier.weight(1f),
                    )
                    WidgetMiniTile(
                        TelemetryFormat.formatTempC(telemetry.batteryTempC),
                        strings.tempLabel,
                        SafeTeal,
                        Modifier.weight(1f),
                    )
                    WidgetMiniTile(
                        TelemetryFormat.formatPercent(telemetry.ramUsedPercent, telemetry.hasTelemetry),
                        strings.ramLabel,
                        TextPrimary,
                        Modifier.weight(1f),
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 2x3 mirror of Glance Widget X deep-link shortcuts (zero overlap/clipping on RTL/narrow cells)
                val rowA = listOf(
                    Triple(strings.tabHome, GoldBright) { onSelectTab(CareXTab.HOME) },
                    Triple(strings.tabClean, PulseCyan) { onSelectTab(CareXTab.CLEAN) },
                    Triple(strings.tabScan, SafeTeal) { onSelectTab(CareXTab.SCAN) },
                )
                val rowB = listOf(
                    Triple(strings.tabBoost, GoldBright) { onSelectTab(CareXTab.BOOST) },
                    Triple(strings.tabCool, SafeTeal) { onSelectTab(CareXTab.COOL) },
                    Triple(strings.reportXTitle, PulseCyan) { onOpenReportX() },
                )
                listOf(rowA, rowB).forEachIndexed { rIdx, rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        rowItems.forEach { (label, tint, action) ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0x88102444))
                                    .border(0.6.dp, tint.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                                    .clickable(onClick = action)
                                    .padding(vertical = 6.dp, horizontal = 4.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = tint,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                    if (rIdx == 0) Spacer(modifier = Modifier.height(5.dp))
                }
            }
        }
    }
}

@Composable
private fun WidgetMiniTile(
    value: String,
    label: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0x8012284A))
            .border(0.7.dp, Color(0x3838BDF8), RoundedCornerShape(10.dp))
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                color = valueColor,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = TextSecondary,
                fontSize = 9.sp,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

fun requestPinWidgetX(
    context: Context,
    strings: CareXStrings,
    onFeedback: (String) -> Unit,
) {
    val appCtx = context.applicationContext
    CoroutineScope(Dispatchers.IO).launch {
        WidgetXGlanceWidget.updateAllNow(appCtx)
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val manager = AppWidgetManager.getInstance(context)
        val provider = ComponentName(context, WidgetXGlanceReceiver::class.java)
        if (manager.isRequestPinAppWidgetSupported) {
            val requested = manager.requestPinAppWidget(provider, null, null)
            if (requested) {
                onFeedback(strings.widgetXPinRequested)
                return
            }
        }
    }
    onFeedback(strings.widgetXPinFallback)
}

@Composable
fun LinearGlowBar(
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(5.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(Color(0x331E3A5F)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceIn(0.05f, 1f))
                .height(5.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(color.copy(alpha = 0.7f), color),
                    ),
                ),
        )
    }
}
