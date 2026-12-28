package com.jkrdinnovations.carex.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jkrdinnovations.carex.R
import com.jkrdinnovations.carex.ui.theme.GoldBorder
import com.jkrdinnovations.carex.ui.theme.GoldBright
import com.jkrdinnovations.carex.ui.theme.NavyDeep
import com.jkrdinnovations.carex.ui.theme.PulseCyan
import kotlinx.coroutines.delay

/**
 * Full-bleed startup splash displaying the official Care X artwork (dark navy hexagonal circuit
 * background, gold/cyan shield & pulse wave, "CARE X", "ALL-IN-ONE SMART PHONE CARE",
 * "SMART • SECURE • FAST", and "DIGITAL PARTNER / JK LABS TN 57").
 * Zero login, zero network blocking, tap-anywhere to skip.
 */
@Composable
fun SplashOverlay(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    statusText: String? = null,
    autoDismissMillis: Long = 1350L,
) {
    var started by remember { mutableStateOf(false) }
    var exiting by remember { mutableStateOf(false) }
    val alpha by animateFloatAsState(
        targetValue = when {
            exiting -> 0f
            started -> 1f
            else -> 0f
        },
        animationSpec = tween(durationMillis = if (exiting) 260 else 360, easing = FastOutSlowInEasing),
        label = "splashAlpha",
    )
    val scale by animateFloatAsState(
        targetValue = if (started) 1f else 1.035f,
        animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing),
        label = "splashScale",
    )

    LaunchedEffect(autoDismissMillis) {
        started = true
        if (autoDismissMillis > 0L) {
            delay(autoDismissMillis)
            exiting = true
            delay(270L)
            onFinished()
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(NavyDeep)
            .testTag("splash_overlay")
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onFinished,
            ),
        contentAlignment = Alignment.Center,
    ) {
        // Fill edge-to-edge on portrait phones; fit cleanly on wide/landscape displays
        // so the bottom "DIGITAL PARTNER / JK LABS TN 57" badge is never cropped.
        val isPortrait = maxHeight >= maxWidth
        Image(
            painter = painterResource(id = R.drawable.carex_splash_screen),
            contentDescription = "Care X — All-in-One Smart Phone Care by JK LABS TN 57",
            contentScale = if (isPortrait) ContentScale.Crop else ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .scale(scale)
                .alpha(alpha),
        )

        if (!statusText.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
                    .padding(top = 18.dp, start = 16.dp, end = 16.dp)
                    .alpha(alpha),
            ) {
                Surface(
                    color = Color(0xCC071120),
                    shape = RoundedCornerShape(20.dp),
                    border = androidx.compose.foundation.BorderStroke(0.9.dp, GoldBorder),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        CircularProgressIndicator(
                            color = PulseCyan,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = GoldBright,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.6.sp,
                            ),
                        )
                    }
                }
            }
        }
    }
}
