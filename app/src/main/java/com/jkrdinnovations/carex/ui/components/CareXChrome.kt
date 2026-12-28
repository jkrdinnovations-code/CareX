package com.jkrdinnovations.carex.ui.components

import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.SdStorage
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jkrdinnovations.carex.BuildConfig
import com.jkrdinnovations.carex.R
import com.jkrdinnovations.carex.data.AppLanguage
import com.jkrdinnovations.carex.data.CareXStrings
import com.jkrdinnovations.carex.data.CareXTab
import com.jkrdinnovations.carex.data.DeviceTelemetry
import com.jkrdinnovations.carex.data.TelemetryFormat
import com.jkrdinnovations.carex.ui.theme.BorderGlass
import com.jkrdinnovations.carex.ui.theme.GoldBorder
import com.jkrdinnovations.carex.ui.theme.GoldBright
import com.jkrdinnovations.carex.ui.theme.GoldSubtle
import com.jkrdinnovations.carex.ui.theme.MetallicGold
import com.jkrdinnovations.carex.ui.theme.NavyDeep
import com.jkrdinnovations.carex.ui.theme.NavyMidnight
import com.jkrdinnovations.carex.ui.theme.PulseCyan
import com.jkrdinnovations.carex.ui.theme.PulseCyanSoft
import com.jkrdinnovations.carex.ui.theme.RiskCoral
import com.jkrdinnovations.carex.ui.theme.RoyalBlue
import com.jkrdinnovations.carex.ui.theme.RoyalBlueElevated
import com.jkrdinnovations.carex.ui.theme.SafeTeal
import com.jkrdinnovations.carex.ui.theme.SafeTealSoft
import com.jkrdinnovations.carex.ui.theme.TextMuted
import com.jkrdinnovations.carex.ui.theme.TextPrimary
import com.jkrdinnovations.carex.ui.theme.TextSecondary
import com.jkrdinnovations.carex.ui.theme.WarmAmber
import com.jkrdinnovations.carex.ui.theme.WarmAmberSoft

@Composable
fun CareXBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(NavyDeep, NavyMidnight, Color(0xFF0A1A30), NavyDeep),
                ),
            ),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft radial ambient glow behind hero area
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x281D4ED8), Color.Transparent),
                    center = Offset(w * 0.5f, h * 0.24f),
                    radius = w * 0.72f,
                ),
                center = Offset(w * 0.5f, h * 0.24f),
                radius = w * 0.72f,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x18D4AF37), Color.Transparent),
                    center = Offset(w * 0.85f, h * 0.12f),
                    radius = w * 0.45f,
                ),
                center = Offset(w * 0.85f, h * 0.12f),
                radius = w * 0.45f,
            )

            // Subtle architectural circuit traces
            val goldLine = Color(0x22D4AF37)
            val cyanLine = Color(0x1D38BDF8)

            // Top-right circuit traces
            drawLine(goldLine, Offset(w * 0.62f, h * 0.06f), Offset(w * 0.84f, h * 0.06f), 1.5f)
            drawLine(goldLine, Offset(w * 0.84f, h * 0.06f), Offset(w * 0.90f, h * 0.10f), 1.5f)
            drawLine(goldLine, Offset(w * 0.90f, h * 0.10f), Offset(w, h * 0.10f), 1.5f)
            drawCircle(goldLine, 4f, Offset(w * 0.62f, h * 0.06f))

            // Left mid circuit trace
            drawLine(cyanLine, Offset(0f, h * 0.34f), Offset(w * 0.13f, h * 0.34f), 1.5f)
            drawLine(cyanLine, Offset(w * 0.13f, h * 0.34f), Offset(w * 0.19f, h * 0.37f), 1.5f)
            drawCircle(cyanLine, 4f, Offset(w * 0.19f, h * 0.37f))

            // Right lower circuit trace
            drawLine(goldLine, Offset(w, h * 0.42f), Offset(w * 0.86f, h * 0.42f), 1.5f)
            drawLine(goldLine, Offset(w * 0.86f, h * 0.42f), Offset(w * 0.81f, h * 0.45f), 1.5f)
            drawCircle(goldLine, 4f, Offset(w * 0.81f, h * 0.45f))

            // Subtle radar arcs
            drawCircle(
                color = Color(0x1238BDF8),
                radius = w * 0.46f,
                center = Offset(w * 0.5f, h * 0.36f),
                style = Stroke(width = 1.2f),
            )
            drawCircle(
                color = Color(0x0ED4AF37),
                radius = w * 0.62f,
                center = Offset(w * 0.5f, h * 0.36f),
                style = Stroke(width = 1f),
            )
        }
        content()
    }
}

@Composable
fun CareXGlassCard(
    modifier: Modifier = Modifier,
    goldBorder: Boolean = false,
    cyanAccent: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentPadding: androidx.compose.foundation.layout.PaddingValues =
        androidx.compose.foundation.layout.PaddingValues(14.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    val borderColor = when {
        goldBorder -> GoldBorder
        cyanAccent -> Color(0x5538BDF8)
        else -> BorderGlass
    }
    val surfaceBrush = Brush.linearGradient(
        colors = listOf(
            RoyalBlueElevated.copy(alpha = 0.78f),
            RoyalBlue.copy(alpha = 0.82f),
            Color(0xD90A172B),
        ),
    )

    val clickModifier = if (onClick != null) {
        Modifier
            .clip(shape)
            .clickable(onClick = onClick)
    } else {
        Modifier.clip(shape)
    }

    Box(
        modifier = modifier
            .then(clickModifier)
            .background(brush = surfaceBrush, shape = shape)
            .border(width = 1.dp, color = borderColor, shape = shape),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content,
        )
    }
}

@Composable
fun GlobalHeader(
    strings: CareXStrings,
    currentLanguage: AppLanguage,
    showBackButton: Boolean,
    onBackClick: () -> Unit,
    onLanguageSelected: (AppLanguage) -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var langExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xF5071120),
                        Color(0xE00A182D),
                    ),
                ),
            )
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (showBackButton) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.testTag("header_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = strings.back,
                        tint = GoldBright,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            Image(
                painter = painterResource(id = R.drawable.carex_logo_emblem),
                contentDescription = strings.appName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, GoldBorder, RoundedCornerShape(10.dp)),
            )

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = strings.appName,
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = GoldBright,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Surface(
                        color = GoldSubtle,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(0.8.dp, GoldBorder),
                    ) {
                        Text(
                            text = strings.liveBadge,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = GoldBright,
                                fontSize = 9.5.sp,
                            ),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        )
                    }
                }
                Text(
                    text = "${strings.headerSubtitle} • v${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // Language selector pill (48dp touch target)
            Box {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("language_selector_button")
                        .clip(RoundedCornerShape(22.dp))
                        .background(RoyalBlue.copy(alpha = 0.9f))
                        .border(1.2.dp, MetallicGold, RoundedCornerShape(22.dp))
                        .clickable { langExpanded = true }
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = currentLanguage.shortLabel,
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = GoldBright,
                                fontSize = 12.sp,
                            ),
                        )
                        Icon(
                            imageVector = Icons.Rounded.ArrowDropDown,
                            contentDescription = strings.selectLanguage,
                            tint = GoldBright,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                DropdownMenu(
                    expanded = langExpanded,
                    onDismissRequest = { langExpanded = false },
                    modifier = Modifier
                        .background(RoyalBlueElevated)
                        .border(1.dp, GoldBorder, RoundedCornerShape(12.dp)),
                ) {
                    AppLanguage.entries.forEach { lang ->
                        val isSelected = lang == currentLanguage
                        DropdownMenuItem(
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = lang.shortLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = if (isSelected) GoldBright else PulseCyan,
                                            fontWeight = FontWeight.Bold,
                                        ),
                                    )
                                    Text(
                                        text = lang.nativeLabel,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = if (isSelected) GoldBright else TextPrimary,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        ),
                                    )
                                }
                            },
                            onClick = {
                                langExpanded = false
                                onLanguageSelected(lang)
                            },
                            modifier = Modifier.testTag("lang_option_${lang.code.lowercase()}"),
                        )
                    }
                }
            }

            IconButton(
                onClick = onMenuClick,
                modifier = Modifier.testTag("header_menu_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Menu,
                    contentDescription = strings.menuTitle,
                    tint = TextPrimary,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, GoldBorder, Color.Transparent),
                    ),
                ),
        )
    }
}

/**
 * Unedited Hero Panel artwork rendered as-is across all tabs and sub-pages.
 * Uses exact 16:9 aspectRatio + ContentScale.Fit so zero text, badges, icons, or corner marks are cropped or masked.
 */
@Composable
fun HeroArtworkBanner(
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .testTag("persistent_hero_artwork_banner")
            .clip(shape)
            .background(NavyDeep)
            .border(width = 1.dp, color = GoldBorder, shape = shape),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = R.drawable.carex_hero_banner),
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f),
        )
    }
}

@Composable
fun PersistentHeroPanel(
    telemetry: DeviceTelemetry,
    strings: CareXStrings,
    onQuickTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val animatedSweep by animateFloatAsState(
        targetValue = (telemetry.healthScore / 100f) * 360f,
        animationSpec = tween(durationMillis = 700),
        label = "heroSweep",
    )

    val temp = telemetry.batteryTempC
    val statusText = when {
        temp != null && temp >= 40f -> strings.healthWarm
        telemetry.storageUsedPercent >= 85 -> strings.healthAttention
        else -> strings.healthOptimal
    }
    val statusColor = when {
        temp != null && temp >= 40f -> WarmAmber
        telemetry.storageUsedPercent >= 85 -> WarmAmber
        else -> SafeTeal
    }
    val statusBg = when {
        temp != null && temp >= 40f -> WarmAmberSoft
        telemetry.storageUsedPercent >= 85 -> WarmAmberSoft
        else -> SafeTealSoft
    }

    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag("persistent_hero_panel")
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xF00B1C36),
                        Color(0xF50F2240),
                        Color(0xF0071120),
                    ),
                ),
            )
            .border(width = 1.dp, color = GoldBorder, shape = shape)
            .clickable(onClick = onQuickTap),
    ) {
        // Subtle metallic-gold (#D4AF37) & cyan pulse-wave/circuit backdrop echoing Care X emblem
        Canvas(
            modifier = Modifier
                .matchParentSize(),
        ) {
            val w = size.width
            val h = size.height

            // Soft radial glows behind ring and metrics
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x2838BDF8), Color.Transparent),
                    center = Offset(w * 0.14f, h * 0.50f),
                    radius = h * 0.95f,
                ),
                center = Offset(w * 0.14f, h * 0.50f),
                radius = h * 0.95f,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x1FD4AF37), Color.Transparent),
                    center = Offset(w * 0.86f, h * 0.25f),
                    radius = h * 0.90f,
                ),
                center = Offset(w * 0.86f, h * 0.25f),
                radius = h * 0.90f,
            )

            // Circuit traces (top-right and bottom-left)
            val goldTrace = Color(0x38D4AF37)
            val cyanTrace = Color(0x2E38BDF8)
            drawLine(goldTrace, Offset(w * 0.68f, h * 0.14f), Offset(w * 0.88f, h * 0.14f), 1.dp.toPx())
            drawLine(goldTrace, Offset(w * 0.88f, h * 0.14f), Offset(w * 0.92f, h * 0.24f), 1.dp.toPx())
            drawLine(goldTrace, Offset(w * 0.92f, h * 0.24f), Offset(w, h * 0.24f), 1.dp.toPx())
            drawCircle(goldTrace, 2.2.dp.toPx(), Offset(w * 0.68f, h * 0.14f))

            drawLine(cyanTrace, Offset(0f, h * 0.82f), Offset(w * 0.20f, h * 0.82f), 1.dp.toPx())
            drawLine(cyanTrace, Offset(w * 0.20f, h * 0.82f), Offset(w * 0.24f, h * 0.72f), 1.dp.toPx())
            drawCircle(cyanTrace, 2.dp.toPx(), Offset(w * 0.24f, h * 0.72f))

            // Subtle dual ECG pulse wave across the right/bottom backdrop
            val baseY = h * 0.76f
            val pulsePath = Path().apply {
                moveTo(w * 0.28f, baseY)
                lineTo(w * 0.50f, baseY)
                lineTo(w * 0.53f, baseY - h * 0.11f)
                lineTo(w * 0.56f, baseY + h * 0.10f)
                lineTo(w * 0.59f, baseY - h * 0.28f)
                lineTo(w * 0.625f, baseY + h * 0.16f)
                lineTo(w * 0.655f, baseY - h * 0.08f)
                lineTo(w * 0.68f, baseY)
                lineTo(w * 0.98f, baseY)
            }
            drawPath(
                path = pulsePath,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0x3838BDF8),
                        Color(0x4AD4AF37),
                        Color(0x2838BDF8),
                        Color.Transparent,
                    ),
                ),
                style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
            // Top hairline metallic sheen
            drawLine(
                brush = Brush.horizontalGradient(
                    listOf(Color.Transparent, Color(0x66D4AF37), Color(0x4438BDF8), Color.Transparent),
                ),
                start = Offset(w * 0.08f, 1.dp.toPx()),
                end = Offset(w * 0.92f, 1.dp.toPx()),
                strokeWidth = 1.dp.toPx(),
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Compact animated health ring
            Box(
                modifier = Modifier.size(60.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = Stroke(width = 5.5.dp.toPx(), cap = StrokeCap.Round)
                    val inset = 3.dp.toPx()
                    val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                    drawArc(
                        color = Color(0x3338BDF8),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = 5.dp.toPx()),
                    )
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(PulseCyan, MetallicGold, GoldBright, SafeTeal, PulseCyan),
                        ),
                        startAngle = -90f,
                        sweepAngle = animatedSweep,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = stroke,
                    )
                }
                Text(
                    text = TelemetryFormat.formatPercent(telemetry.healthScore, telemetry.hasTelemetry),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = GoldBright,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                    ),
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = strings.deviceHealth,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextSecondary,
                            letterSpacing = 0.8.sp,
                        ),
                        maxLines = 1,
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(statusBg)
                            .border(0.6.dp, statusColor.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 6.dp, vertical = 1.dp),
                    ) {
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = statusColor,
                                fontSize = 9.5.sp,
                            ),
                            maxLines = 1,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    HeroMetricPill(
                        icon = Icons.Rounded.Thermostat,
                        label = TelemetryFormat.formatTempC(temp),
                        tint = if (temp != null && temp >= 40f) RiskCoral else SafeTeal,
                    )
                    HeroMetricPill(
                        icon = Icons.Rounded.SdStorage,
                        label = TelemetryFormat.formatGiB(telemetry.freeStorageGb, telemetry.hasTelemetry),
                        tint = PulseCyan,
                    )
                    HeroMetricPill(
                        icon = Icons.Rounded.Memory,
                        label = TelemetryFormat.formatPercent(telemetry.ramUsedPercent, telemetry.hasTelemetry),
                        tint = GoldBright,
                    )
                }
            }

            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = strings.tapToRefresh,
                tint = GoldBright.copy(alpha = 0.85f),
                modifier = Modifier
                    .padding(start = 6.dp)
                    .size(18.dp),
            )
        }
    }
}

@Composable
private fun HeroMetricPill(
    icon: ImageVector,
    label: String,
    tint: Color,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0x66071120))
            .border(0.6.dp, tint.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
            .padding(horizontal = 6.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(12.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = TextPrimary,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            maxLines = 1,
        )
    }
}

@Composable
fun CareXBottomBar(
    activeTab: CareXTab,
    isOnSubScreen: Boolean,
    strings: CareXStrings,
    onTabSelected: (CareXTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    data class TabItem(
        val tab: CareXTab,
        val label: String,
        val selectedIcon: ImageVector,
        val unselectedIcon: ImageVector,
    )

    val items = listOf(
        TabItem(CareXTab.HOME, strings.tabHome, Icons.Rounded.Home, Icons.Outlined.Home),
        TabItem(CareXTab.CLEAN, strings.tabClean, Icons.Rounded.CleaningServices, Icons.Outlined.CleaningServices),
        TabItem(CareXTab.SCAN, strings.tabScan, Icons.Rounded.Shield, Icons.Outlined.Shield),
        TabItem(CareXTab.BOOST, strings.tabBoost, Icons.Rounded.RocketLaunch, Icons.Outlined.RocketLaunch),
        TabItem(CareXTab.COOL, strings.tabCool, Icons.Rounded.Thermostat, Icons.Outlined.Thermostat),
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xE80A1930), Color(0xFA06101E)),
                ),
            )
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal),
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0x2238BDF8), Color(0x55D4AF37), Color(0x2238BDF8)),
                    ),
                ),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            items.forEach { item ->
                val isSelected = !isOnSubScreen && item.tab == activeTab
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("bottom_tab_${item.tab.name.lowercase()}")
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onTabSelected(item.tab) }
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .width(if (isSelected) 28.dp else 0.dp)
                            .height(2.5.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (isSelected) GoldBright else Color.Transparent),
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Icon(
                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label,
                        tint = if (isSelected) GoldBright else TextMuted,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = if (isSelected) GoldBright else TextMuted,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 10.5.sp,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
