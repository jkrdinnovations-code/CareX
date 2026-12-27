package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.CareXBackground
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldBright
import com.example.ui.theme.PulseCyan
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun SplashOverlay(
    onFinished: () -> Unit,
) {
    var started by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (started) 1f else 0.86f,
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "splashScale",
    )
    val alpha by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(durationMillis = 500),
        label = "splashAlpha",
    )

    LaunchedEffect(Unit) {
        started = true
        delay(1050L)
        onFinished()
    }

    CareXBackground(
        modifier = Modifier
            .fillMaxSize()
            .clickable(onClick = onFinished),
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .scale(scale)
                    .alpha(alpha),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.carex_logo_emblem),
                    contentDescription = "Care X",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(136.dp)
                        .clip(RoundedCornerShape(30.dp))
                        .border(1.5.dp, GoldBorder, RoundedCornerShape(30.dp)),
                )
                Spacer(modifier = Modifier.height(22.dp))
                Text(
                    text = "CARE X",
                    style = MaterialTheme.typography.displaySmall.copy(
                        color = GoldBright,
                        letterSpacing = 4.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "ALL-IN-ONE SMART PHONE CARE",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = TextSecondary,
                        letterSpacing = 1.6.sp,
                        fontSize = 11.5.sp,
                    ),
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "SMART  •  SECURE  •  FAST",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = PulseCyan,
                        letterSpacing = 2.sp,
                    ),
                )
            }
        }
    }
}
