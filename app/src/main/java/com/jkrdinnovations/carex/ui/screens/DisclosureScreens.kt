package com.jkrdinnovations.carex.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.jkrdinnovations.carex.data.CareXBrandConstants
import com.jkrdinnovations.carex.data.CareXStrings
import com.jkrdinnovations.carex.ui.components.CareXGlassCard
import com.jkrdinnovations.carex.ui.components.requestPinWidgetX
import com.jkrdinnovations.carex.ui.theme.BorderGlass
import com.jkrdinnovations.carex.ui.theme.GoldBright
import com.jkrdinnovations.carex.ui.theme.GoldSubtle
import com.jkrdinnovations.carex.ui.theme.MetallicGold
import com.jkrdinnovations.carex.ui.theme.NavyDeep
import com.jkrdinnovations.carex.ui.theme.PulseCyan
import com.jkrdinnovations.carex.ui.theme.SafeTeal
import com.jkrdinnovations.carex.ui.theme.TextPrimary
import com.jkrdinnovations.carex.ui.theme.TextSecondary

/**
 * Strict single-page, non-scrollable Privacy Policy screen (paged sections, zero scroll).
 */
@Composable
fun PrivacyPolicyScreen(
    strings: CareXStrings,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var sectionPage by rememberSaveable { mutableIntStateOf(0) }
    val pageSize = 2
    val totalPages = ((strings.privacySections.size + pageSize - 1) / pageSize).coerceAtLeast(1)
    val safePage = sectionPage.coerceIn(0, totalPages - 1)
    val visibleSections = strings.privacySections.drop(safePage * pageSize).take(pageSize)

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Policy,
                    contentDescription = null,
                    tint = SafeTeal,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${strings.privacyTitle} • ${CareXBrandConstants.APP_VERSION_LABEL}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = GoldBright,
                        fontWeight = FontWeight.Bold,
                    ),
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (totalPages > 1) {
                    PagerControls(
                        page = safePage,
                        totalPages = totalPages,
                        onPrev = { sectionPage = (safePage - 1).coerceAtLeast(0) },
                        onNext = { sectionPage = (safePage + 1).coerceAtMost(totalPages - 1) },
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                visibleSections.forEach { (heading, body) ->
                    CareXGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp),
                    ) {
                        Text(
                            text = heading,
                            style = MaterialTheme.typography.titleSmall.copy(color = SafeTeal, fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = body,
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, fontSize = 11.sp),
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = {
                        try {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse(CareXBrandConstants.PRIVACY_POLICY_URL)),
                            )
                        } catch (_: Exception) {
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MetallicGold,
                        contentColor = NavyDeep,
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("privacy_policy_url_button"),
                ) {
                    Icon(Icons.Rounded.OpenInNew, null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Privacy Policy",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                OutlinedButton(
                    onClick = {
                        try {
                            context.startActivity(
                                Intent(Intent.ACTION_SENDTO, Uri.parse(CareXBrandConstants.SUPPORT_EMAIL_URI)),
                            )
                        } catch (_: Exception) {
                        }
                    },
                    border = BorderStroke(1.dp, BorderGlass),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PulseCyan),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("privacy_contact_email_button"),
                ) {
                    Icon(Icons.Rounded.Email, null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = CareXBrandConstants.CONTACT_EMAIL,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/**
 * Strict single-page, non-scrollable Permissions & Widget X Guide screen.
 */
@Composable
fun PermissionsGuideScreen(
    strings: CareXStrings,
    onPinMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var selectedTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Permissions, 1 = Widget X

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.Security, null, tint = PulseCyan, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = strings.permsTitle,
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = GoldBright,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                GuideSegmentTab(
                    icon = Icons.Rounded.CheckCircle,
                    label = "Permissions",
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    modifier = Modifier.weight(1f),
                )
                GuideSegmentTab(
                    icon = Icons.Rounded.Widgets,
                    label = "Widget X",
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    modifier = Modifier.weight(1f),
                )
            }

            if (selectedTab == 0) {
                Column(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    CareXGlassCard(
                        goldBorder = true,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CheckCircle, null, tint = SafeTeal, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.permsGranted,
                                style = MaterialTheme.typography.labelMedium.copy(color = SafeTeal, fontWeight = FontWeight.Bold),
                                maxLines = 1,
                            )
                        }
                    }
                    CareXGlassCard(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp)) {
                        Text("Zero Broad Storage Access", style = MaterialTheme.typography.labelMedium.copy(color = TextPrimary, fontWeight = FontWeight.Bold), maxLines = 1)
                        Text("No folder pickers, no all-files access, no ads, and no Ad ID. Uses StatFs, ActivityManager, BatteryManager, and Android Settings shortcuts only.", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary, fontSize = 10.sp), maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    CareXGlassCard(cyanAccent = true, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp)) {
                        Text("Optional Health Alerts", style = MaterialTheme.typography.labelMedium.copy(color = TextPrimary, fontWeight = FontWeight.Bold), maxLines = 1)
                        Text("POST_NOTIFICATIONS is requested strictly when toggled ON in Menu.", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary, fontSize = 10.sp), maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    CareXGlassCard(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp)) {
                        Text(strings.permsQueriesTitle, style = MaterialTheme.typography.labelMedium.copy(color = TextPrimary, fontWeight = FontWeight.Bold), maxLines = 1)
                        Text(strings.permsQueriesBody, style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary, fontSize = 10.sp), maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            } else {
                CareXGlassCard(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    goldBorder = true,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    Text(
                        text = strings.widgetGuideTitle,
                        style = MaterialTheme.typography.titleSmall.copy(color = GoldBright, fontWeight = FontWeight.Bold),
                        maxLines = 1,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    strings.widgetGuideSteps.forEachIndexed { idx, step ->
                        Text(
                            text = "${idx + 1}. $step",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary, fontSize = 11.sp),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(vertical = 2.dp),
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Button(
                        onClick = { requestPinWidgetX(context, strings, onPinMessage) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MetallicGold,
                            contentColor = NavyDeep,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("guide_pin_widget_button"),
                    ) {
                        Icon(Icons.Rounded.AddToHomeScreen, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.widgetXPinButton,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GuideSegmentTab(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = if (selected) GoldSubtle else Color(0x55071120),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(
            width = if (selected) 1.1.dp else 0.7.dp,
            color = if (selected) MetallicGold else BorderGlass,
        ),
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(icon, label, tint = if (selected) GoldBright else TextSecondary, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = if (selected) GoldBright else TextSecondary,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                maxLines = 1,
            )
        }
    }
}
