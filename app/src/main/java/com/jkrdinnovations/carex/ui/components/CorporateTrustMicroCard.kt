package com.jkrdinnovations.carex.ui.components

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jkrdinnovations.carex.data.CareXBrandConstants
import com.jkrdinnovations.carex.ui.theme.BorderGlass
import com.jkrdinnovations.carex.ui.theme.GoldBorder
import com.jkrdinnovations.carex.ui.theme.GoldBright
import com.jkrdinnovations.carex.ui.theme.NavyDeep
import com.jkrdinnovations.carex.ui.theme.PulseCyan
import com.jkrdinnovations.carex.ui.theme.SafeTeal
import com.jkrdinnovations.carex.ui.theme.TextMuted
import com.jkrdinnovations.carex.ui.theme.TextPrimary
import com.jkrdinnovations.carex.ui.theme.TextSecondary

/**
 * Concise single-line corporate/trust micro-card for the 5 main portrait tabs.
 * Opens a focused, non-scrollable read-only info sheet disclosing exact Android APIs & privacy guarantees.
 */
@Composable
fun CorporateTrustMicroCard(
    tabKey: String,
    moduleTitle: String,
    microSummary: String,
    apiEvidence: String,
    privacyGuarantee: String,
    modifier: Modifier = Modifier,
) {
    var showSheet by rememberSaveable(tabKey) { mutableStateOf(false) }

    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .testTag("trust_micro_card_$tabKey")
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(Color(0x99081427), Color(0xAA0C1D36), Color(0x99081427)),
                ),
            )
            .border(0.7.dp, Color(0x44D4AF37), shape)
            .clickable { showSheet = true }
            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.VerifiedUser,
                contentDescription = null,
                tint = SafeTeal,
                modifier = Modifier.size(13.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = microSummary,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = TextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = "$moduleTitle info",
                tint = GoldBright.copy(alpha = 0.85f),
                modifier = Modifier.size(14.dp),
            )
        }
    }

    if (showSheet) {
        TabTrustInfoSheet(
            tabKey = tabKey,
            moduleTitle = moduleTitle,
            apiEvidence = apiEvidence,
            privacyGuarantee = privacyGuarantee,
            onDismiss = { showSheet = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TabTrustInfoSheet(
    tabKey: String,
    moduleTitle: String,
    apiEvidence: String,
    privacyGuarantee: String,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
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
                .padding(horizontal = 18.dp, vertical = 8.dp)
                .testTag("trust_info_sheet_$tabKey"),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.VerifiedUser,
                    contentDescription = null,
                    tint = SafeTeal,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = moduleTitle,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = GoldBright,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${CareXBrandConstants.ENTERPRISE_NAME} • ${CareXBrandConstants.APP_VERSION_LABEL}",
                        style = MaterialTheme.typography.labelSmall.copy(color = PulseCyan, fontSize = 10.sp),
                        maxLines = 1,
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, "Close", tint = TextSecondary)
                }
            }

            HorizontalDivider(color = GoldBorder.copy(alpha = 0.4f))

            CareXGlassCard(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp)) {
                Text(
                    text = "LIVE ON-DEVICE SOURCE",
                    style = MaterialTheme.typography.labelSmall.copy(color = PulseCyan, fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = apiEvidence,
                    style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary),
                )
            }

            CareXGlassCard(
                cyanAccent = true,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp),
            ) {
                Text(
                    text = "PRIVACY & SAFETY GUARANTEE",
                    style = MaterialTheme.typography.labelSmall.copy(color = SafeTeal, fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = privacyGuarantee,
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                )
            }

            Surface(
                color = Color(0x55071120),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(0.6.dp, BorderGlass),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Zero Login • Zero Ads • Zero Tracking • Zero AD_ID • No SAF",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 10.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        try {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse(CareXBrandConstants.PRIVACY_POLICY_URL)),
                            )
                        } catch (_: Exception) {
                        }
                    },
                    border = BorderStroke(0.9.dp, GoldBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldBright),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.OpenInNew, null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Privacy Policy", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1)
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
                    border = BorderStroke(0.9.dp, BorderGlass),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PulseCyan),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Email, null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = CareXBrandConstants.CONTACT_EMAIL,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}
