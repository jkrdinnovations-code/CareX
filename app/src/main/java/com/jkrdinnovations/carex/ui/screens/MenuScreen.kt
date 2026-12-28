package com.jkrdinnovations.carex.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jkrdinnovations.carex.data.AppLanguage
import com.jkrdinnovations.carex.data.CareXBrandConstants
import com.jkrdinnovations.carex.data.CareXNotifications
import com.jkrdinnovations.carex.data.CareXStrings
import com.jkrdinnovations.carex.ui.components.CareXGlassCard
import com.jkrdinnovations.carex.ui.theme.BorderGlass
import com.jkrdinnovations.carex.ui.theme.GoldBorder
import com.jkrdinnovations.carex.ui.theme.GoldBright
import com.jkrdinnovations.carex.ui.theme.GoldSubtle
import com.jkrdinnovations.carex.ui.theme.MetallicGold
import com.jkrdinnovations.carex.ui.theme.NavyDeep
import com.jkrdinnovations.carex.ui.theme.PulseCyan
import com.jkrdinnovations.carex.ui.theme.RoyalBlue
import com.jkrdinnovations.carex.ui.theme.RoyalBlueElevated
import com.jkrdinnovations.carex.ui.theme.SafeTeal
import com.jkrdinnovations.carex.ui.theme.SafeTealSoft
import com.jkrdinnovations.carex.ui.theme.TextMuted
import com.jkrdinnovations.carex.ui.theme.TextPrimary
import com.jkrdinnovations.carex.ui.theme.TextSecondary

/**
 * Strict single-page, non-scrollable Menu screen launching the full-screen scrollable JK LABS TN-57 Dossier.
 */
@Composable
fun MenuScreen(
    currentLanguage: AppLanguage,
    strings: CareXStrings,
    alertsEnabled: Boolean,
    showBrandSheet: Boolean,
    onLanguageSelected: (AppLanguage) -> Unit,
    onAlertsToggle: (Boolean) -> Unit,
    onAlertsDenied: () -> Unit,
    onOpenReportX: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onOpenPermissionsGuide: () -> Unit,
    onShowBrandSheetChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val notificationPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            onAlertsToggle(true)
        } else {
            onAlertsDenied()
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
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            // Compact single-row entries: Report X, Privacy, Permissions
            MenuEntryCard(
                icon = Icons.Rounded.Assignment,
                iconTint = GoldBright,
                title = strings.reportXTitle,
                onClick = onOpenReportX,
                modifier = Modifier.testTag("menu_report_x_entry"),
            )
            MenuEntryCard(
                icon = Icons.Rounded.Policy,
                iconTint = SafeTeal,
                title = strings.menuPrivacyTitle,
                onClick = onOpenPrivacyPolicy,
                modifier = Modifier.testTag("menu_privacy_entry"),
            )
            MenuEntryCard(
                icon = Icons.Rounded.Security,
                iconTint = PulseCyan,
                title = strings.menuPermsTitle,
                onClick = onOpenPermissionsGuide,
                modifier = Modifier.testTag("menu_permissions_entry"),
            )

            // Compact Single-Row Language Selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                AppLanguage.entries.forEach { lang ->
                    val selected = lang == currentLanguage
                    Surface(
                        color = if (selected) GoldSubtle else Color(0x55071120),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            width = if (selected) 1.1.dp else 0.7.dp,
                            color = if (selected) MetallicGold else BorderGlass,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onLanguageSelected(lang) }
                            .testTag("menu_lang_${lang.code.lowercase()}"),
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = lang.shortLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (selected) GoldBright else TextSecondary,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                ),
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            // Compact Toggles Row (System Protected + Optional Alerts)
            CareXGlassCard(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.VisibilityOff, null, tint = SafeTeal, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.menuSystemAppsHintInline,
                        style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Surface(
                        color = SafeTealSoft,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(0.7.dp, SafeTeal.copy(alpha = 0.6f)),
                    ) {
                        Text(
                            text = strings.menuSystemAppsLocked,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = SafeTeal,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                            ),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            maxLines = 1,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = strings.menuAlertsTitle,
                        tint = if (alertsEnabled) GoldBright else PulseCyan,
                        modifier = Modifier.size(17.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.menuAlertsTitle,
                        style = MaterialTheme.typography.labelMedium.copy(color = TextPrimary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Switch(
                        checked = alertsEnabled,
                        onCheckedChange = { wantEnable ->
                            if (wantEnable) {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    !CareXNotifications.hasNotificationPermission(context)
                                ) {
                                    notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onAlertsToggle(true)
                                }
                            } else {
                                onAlertsToggle(false)
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = NavyDeep,
                            checkedTrackColor = GoldBright,
                            uncheckedThumbColor = TextSecondary,
                            uncheckedTrackColor = Color(0x44152D52),
                        ),
                        modifier = Modifier.testTag("menu_optional_alerts_switch"),
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Single bottom gold-bordered badge: "JK LABS TN-57"
            JkLabsCircuitBadge(
                hint = strings.menuBadgeHint,
                onClick = { onShowBrandSheetChange(true) },
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }
    }

    if (showBrandSheet) {
        JkLabsDossierDialog(
            onDismiss = { onShowBrandSheetChange(false) },
        )
    }
}

@Composable
private fun MenuEntryCard(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CareXGlassCard(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(iconTint.copy(alpha = 0.14f))
                    .border(0.8.dp, iconTint.copy(alpha = 0.45f), RoundedCornerShape(9.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(17.dp),
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = GoldBright,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun JkLabsCircuitBadge(
    hint: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.84f)
                .testTag("menu_jklabs_badge")
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
            ) {
                val w = size.width
                val h = size.height
                val cut = 10.dp.toPx()

                val framePath = Path().apply {
                    moveTo(cut + 16.dp.toPx(), 3.dp.toPx())
                    lineTo(w - cut - 16.dp.toPx(), 3.dp.toPx())
                    lineTo(w - 16.dp.toPx(), cut + 3.dp.toPx())
                    lineTo(w - 16.dp.toPx(), h - cut - 3.dp.toPx())
                    lineTo(w - cut - 16.dp.toPx(), h - 3.dp.toPx())
                    lineTo(cut + 16.dp.toPx(), h - 3.dp.toPx())
                    lineTo(16.dp.toPx(), h - cut - 3.dp.toPx())
                    lineTo(16.dp.toPx(), cut + 3.dp.toPx())
                    close()
                }
                drawPath(
                    path = framePath,
                    brush = Brush.verticalGradient(listOf(RoyalBlueElevated, NavyDeep)),
                )
                drawPath(
                    path = framePath,
                    brush = Brush.horizontalGradient(listOf(MetallicGold, GoldBright, MetallicGold)),
                    style = Stroke(width = 1.4.dp.toPx()),
                )
                drawLine(MetallicGold, Offset(0f, h / 2f), Offset(16.dp.toPx(), h / 2f), 1.5.dp.toPx())
                drawCircle(GoldBright, 2.8.dp.toPx(), Offset(3.dp.toPx(), h / 2f))
                drawLine(MetallicGold, Offset(w - 16.dp.toPx(), h / 2f), Offset(w, h / 2f), 1.5.dp.toPx())
                drawCircle(GoldBright, 2.8.dp.toPx(), Offset(w - 3.dp.toPx(), h / 2f))
            }

            Text(
                text = CareXBrandConstants.TRADE_BRAND,
                style = MaterialTheme.typography.titleSmall.copy(
                    color = GoldBright,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                ),
            )
        }
        Text(
            text = "$hint • ${CareXBrandConstants.APP_VERSION_LABEL}",
            style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 10.sp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.testTag("menu_version_label"),
        )
    }
}
