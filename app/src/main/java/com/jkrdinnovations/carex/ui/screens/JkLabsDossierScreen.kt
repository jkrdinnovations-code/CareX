package com.jkrdinnovations.carex.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.jkrdinnovations.carex.data.CareXBrandConstants
import com.jkrdinnovations.carex.ui.components.CareXBackground
import com.jkrdinnovations.carex.ui.components.CareXGlassCard
import com.jkrdinnovations.carex.ui.theme.BorderGlass
import com.jkrdinnovations.carex.ui.theme.GoldBorder
import com.jkrdinnovations.carex.ui.theme.GoldBright
import com.jkrdinnovations.carex.ui.theme.GoldDeep
import com.jkrdinnovations.carex.ui.theme.GoldSubtle
import com.jkrdinnovations.carex.ui.theme.MetallicGold
import com.jkrdinnovations.carex.ui.theme.NavyDeep
import com.jkrdinnovations.carex.ui.theme.PulseCyan
import com.jkrdinnovations.carex.ui.theme.RoyalBlue
import com.jkrdinnovations.carex.ui.theme.SafeTeal
import com.jkrdinnovations.carex.ui.theme.SafeTealSoft
import com.jkrdinnovations.carex.ui.theme.TextMuted
import com.jkrdinnovations.carex.ui.theme.TextPrimary
import com.jkrdinnovations.carex.ui.theme.TextSecondary

/**
 * Full-screen, vertically scrollable corporate dossier for JK LABS TN-57 / JK RD INNOVATIONS.
 * Sticky header + Close button. Lists strictly verified live & release-ready deliverables only.
 */
@Composable
fun JkLabsDossierDialog(
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        CareXBackground(
            modifier = Modifier
                .fillMaxSize()
                .testTag("jklabs_dossier_screen"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding(),
            ) {
                // Sticky Executive Header
                DossierStickyHeader(onDismiss = onDismiss)

                // Vertically Scrollable Dossier Content
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        DossierHeroCard()
                        DossierIdentitySection()
                        DossierDeliverablesSection()
                        DossierHonestScopeCard()
                        DossierValuePillarsSection()
                        DossierPartnershipSection()
                        DossierDirectChannelsSection()
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun DossierStickyHeader(
    onDismiss: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFA06101E), Color(0xEC0A182D)),
                ),
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(GoldSubtle)
                    .border(1.dp, GoldBorder, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.WorkspacePremium,
                    contentDescription = CareXBrandConstants.TRADE_BRAND,
                    tint = GoldBright,
                    modifier = Modifier.size(21.dp),
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = CareXBrandConstants.TRADE_BRAND,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = GoldBright,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp,
                    ),
                    maxLines = 1,
                )
                Text(
                    text = "${CareXBrandConstants.ENTERPRISE_NAME} • ${CareXBrandConstants.APP_VERSION_LABEL}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = PulseCyan,
                        fontSize = 10.5.sp,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("brand_sheet_version_label"),
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("brand_sheet_close"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close dossier",
                    tint = TextPrimary,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, GoldBorder, PulseCyan.copy(alpha = 0.5f), Color.Transparent),
                    ),
                ),
        )
    }
}

@Composable
private fun DossierHeroCard() {
    CareXGlassCard(
        goldBorder = true,
        contentPadding = PaddingValues(16.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Surface(
                color = SafeTealSoft,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(0.7.dp, SafeTeal.copy(alpha = 0.6f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(Icons.Rounded.Verified, null, tint = SafeTeal, modifier = Modifier.size(12.dp))
                    Text(
                        text = "VERIFIED MSME • DINDIGUL, TN",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = SafeTeal,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp,
                        ),
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = CareXBrandConstants.ENTERPRISE_NAME,
            style = MaterialTheme.typography.headlineSmall.copy(
                color = GoldBright,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp,
            ),
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = CareXBrandConstants.DOSSIER_TAGLINE,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = TextPrimary,
                lineHeight = 20.sp,
            ),
        )
    }
}

@Composable
private fun DossierIdentitySection() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        DossierSectionHeader("IDENTITY & REGISTRATIONS", Icons.Rounded.Verified, GoldBright)
        CareXGlassCard(contentPadding = PaddingValues(14.dp)) {
            DossierKeyValue("Legal Entity", CareXBrandConstants.ENTERPRISE_DETAIL)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DossierMiniTile("TRADE BRAND", CareXBrandConstants.TRADE_BRAND, GoldBright, Modifier.weight(1f))
                DossierMiniTile("FOUNDER", "K. Jeyakumar", TextPrimary, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                DossierRegRow("Udyam Registration", CareXBrandConstants.UDYAM_REG)
                DossierRegRow("GST Registration", CareXBrandConstants.GST_REG)
                DossierRegRow("D-U-N-S Number", CareXBrandConstants.DUNS_REG)
            }
        }
    }
}

@Composable
private fun DossierDeliverablesSection() {
    val context = LocalContext.current

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        DossierSectionHeader("PROVEN LIVE DELIVERABLES", Icons.Rounded.CheckCircle, SafeTeal)

        // Deliverable 1: Chevalier Academy (Live Website + Google Play App)
        CareXGlassCard(
            cyanAccent = true,
            contentPadding = PaddingValues(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(PulseCyan.copy(alpha = 0.14f))
                        .border(0.8.dp, PulseCyan.copy(alpha = 0.45f), RoundedCornerShape(9.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.School, null, tint = PulseCyan, modifier = Modifier.size(18.dp))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Chevalier Academy",
                        style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary, fontWeight = FontWeight.Bold),
                    )
                    Text(
                        text = CareXBrandConstants.PARTNER_NAME,
                        style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary, fontSize = 10.5.sp),
                        maxLines = 2,
                    )
                }
                DossierStatusBadge("LIVE", SafeTeal)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Official institutional website and Android companion app live on Google Play (${CareXBrandConstants.PARTNER_PLAY_PACKAGE}).",
                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = { openExternalUrl(context, CareXBrandConstants.PARTNER_WEB_URL) },
                    border = BorderStroke(0.9.dp, PulseCyan.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PulseCyan),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Language, null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = CareXBrandConstants.PARTNER_WEB_DISPLAY,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Button(
                    onClick = { openExternalUrl(context, CareXBrandConstants.PARTNER_PLAY_URL) },
                    colors = ButtonDefaults.buttonColors(containerColor = MetallicGold, contentColor = NavyDeep),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                ) {
                    Icon(Icons.Rounded.OpenInNew, null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Play Store", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                }
            }
        }

        // Deliverable 2: Care X (dynamic version via BuildConfig)
        CareXGlassCard(
            goldBorder = true,
            contentPadding = PaddingValues(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(GoldSubtle)
                        .border(0.8.dp, GoldBorder, RoundedCornerShape(9.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Shield, null, tint = GoldBright, modifier = Modifier.size(18.dp))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Care X",
                        style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary, fontWeight = FontWeight.Bold),
                    )
                    Text(
                        text = "${CareXBrandConstants.APP_VERSION_LABEL} • Android Only",
                        style = MaterialTheme.typography.labelSmall.copy(color = GoldBright, fontSize = 10.5.sp),
                    )
                }
                DossierStatusBadge("PLAY-READY", GoldBright)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "100% free, local-only on-device care utility powered strictly by real Android APIs (StatFs, own cache clearing with cookies untouched, PackageManager, ActivityManager, BatteryManager & PowerManager thermal status). Zero login, zero ads, zero tracking SDKs, zero AD_ID.",
                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, lineHeight = 18.sp),
            )
        }
    }
}

@Composable
private fun DossierHonestScopeCard() {
    Surface(
        color = Color(0x88071326),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(0.8.dp, BorderGlass),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "HONEST SCOPE NOTE",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = PulseCyan,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                ),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = CareXBrandConstants.HONEST_SCOPE_NOTE,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = TextSecondary,
                    lineHeight = 18.sp,
                ),
            )
        }
    }
}

@Composable
private fun DossierValuePillarsSection() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        DossierSectionHeader("VALUE WE BRING", Icons.Rounded.WorkspacePremium, GoldBright)
        CareXGlassCard(contentPadding = PaddingValues(14.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CareXBrandConstants.VALUE_PILLARS.forEach { (title, body) ->
                    Row(verticalAlignment = Alignment.Top) {
                        Box(
                            modifier = Modifier
                                .padding(top = 6.dp)
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(GoldBright),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                            Text(
                                text = body,
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DossierPartnershipSection() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        DossierSectionHeader("OPEN PARTNERSHIP CALL", Icons.Rounded.Groups, PulseCyan)
        CareXGlassCard(
            goldBorder = true,
            contentPadding = PaddingValues(14.dp),
        ) {
            Text(
                text = CareXBrandConstants.OPEN_CALL_PROMISE,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = TextPrimary,
                    lineHeight = 18.sp,
                ),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CareXBrandConstants.PARTNERSHIP_TRACKS.forEach { (track, detail) ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(RoyalBlue.copy(alpha = 0.55f))
                            .border(0.7.dp, Color(0x3838BDF8), RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                    ) {
                        Text(
                            text = track,
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = GoldBright,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = detail,
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DossierDirectChannelsSection() {
    val context = LocalContext.current

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        DossierSectionHeader("DIRECT CHANNELS & OFFICIAL LINKS", Icons.Rounded.Language, SafeTeal)
        CareXGlassCard(contentPadding = PaddingValues(12.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DossierChannelRow(
                    icon = Icons.Rounded.Language,
                    label = "Official Website",
                    value = CareXBrandConstants.ENTERPRISE_WEB_DISPLAY,
                    accent = GoldBright,
                    onClick = { openExternalUrl(context, CareXBrandConstants.ENTERPRISE_WEB_URL) },
                )
                DossierChannelRow(
                    icon = Icons.Rounded.Policy,
                    label = "Care X Privacy Policy",
                    value = CareXBrandConstants.PRIVACY_POLICY_DISPLAY,
                    accent = SafeTeal,
                    onClick = { openExternalUrl(context, CareXBrandConstants.PRIVACY_POLICY_URL) },
                )
                DossierChannelRow(
                    icon = Icons.Rounded.Email,
                    label = "Email",
                    value = CareXBrandConstants.CONTACT_EMAIL,
                    accent = PulseCyan,
                    onClick = {
                        try {
                            context.startActivity(
                                Intent(Intent.ACTION_SENDTO, Uri.parse(CareXBrandConstants.CONTACT_EMAIL_URI)),
                            )
                        } catch (_: Exception) {
                        }
                    },
                )
                DossierChannelRow(
                    icon = Icons.Rounded.Call,
                    label = "Phone",
                    value = CareXBrandConstants.CONTACT_PHONE,
                    accent = SafeTeal,
                    onClick = {
                        try {
                            context.startActivity(
                                Intent(Intent.ACTION_DIAL, Uri.parse(CareXBrandConstants.CONTACT_PHONE_URI)),
                            )
                        } catch (_: Exception) {
                        }
                    },
                )
                DossierChannelRow(
                    icon = Icons.Rounded.School,
                    label = "Chevalier Academy (Google Play)",
                    value = CareXBrandConstants.PARTNER_PLAY_PACKAGE,
                    accent = GoldBright,
                    onClick = { openExternalUrl(context, CareXBrandConstants.PARTNER_PLAY_URL) },
                )
            }
        }
    }
}

@Composable
private fun DossierSectionHeader(
    title: String,
    icon: ImageVector,
    tint: Color,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.padding(horizontal = 2.dp),
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(15.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium.copy(
                color = tint,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
            ),
        )
    }
}

@Composable
private fun DossierKeyValue(
    label: String,
    value: String,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(RoyalBlue.copy(alpha = 0.55f))
            .border(0.7.dp, BorderGlass, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(color = GoldBright, fontSize = 9.5.sp),
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary, fontWeight = FontWeight.Medium),
        )
    }
}

@Composable
private fun DossierMiniTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(RoyalBlue.copy(alpha = 0.55f))
            .border(0.7.dp, BorderGlass, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 9.sp),
            maxLines = 1,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(color = accent, fontWeight = FontWeight.Bold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun DossierRegRow(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(9.dp))
            .background(Color(0x55071120))
            .border(0.6.dp, Color(0x33D4AF37), RoundedCornerShape(9.dp))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary, fontSize = 10.5.sp),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(
                color = GoldBright,
                fontWeight = FontWeight.Bold,
            ),
        )
    }
}

@Composable
private fun DossierStatusBadge(
    label: String,
    color: Color,
) {
    Surface(
        color = color.copy(alpha = 0.14f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(0.7.dp, color.copy(alpha = 0.65f)),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = color,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
            ),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            maxLines = 1,
        )
    }
}

@Composable
private fun DossierChannelRow(
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(RoyalBlue.copy(alpha = 0.55f))
            .border(0.7.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, label, tint = accent, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 10.sp),
                maxLines = 1,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = accent,
                    fontWeight = FontWeight.SemiBold,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            imageVector = Icons.Rounded.OpenInNew,
            contentDescription = null,
            tint = accent.copy(alpha = 0.85f),
            modifier = Modifier.size(15.dp),
        )
    }
}

private fun openExternalUrl(context: android.content.Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (_: Exception) {
    }
}
