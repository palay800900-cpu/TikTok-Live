package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.LocalDhammaColors
import com.example.ui.theme.MonoFontFamily

@Composable
fun LivePulseIndicator(
    isActivelyUpdating: Boolean,
    lastUpdateMs: Long,
    modifier: Modifier = Modifier
) {
    val colors = LocalDhammaColors.current

    val infiniteTransition = rememberInfiniteTransition(label = "live_indicator_pulse")
    val sonarProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sonar_progress"
    )
    val coreBreath by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "core_breath"
    )

    // Brief spring pop each time new stream data arrives
    val kickScale = remember { Animatable(1f) }
    LaunchedEffect(lastUpdateMs) {
        if (lastUpdateMs > 0L && isActivelyUpdating) {
            kickScale.snapTo(1.12f)
            kickScale.animateTo(1f, animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f))
        }
    }

    val containerBg by animateColorAsState(
        targetValue = if (isActivelyUpdating) colors.giftRoseDeep.copy(alpha = 0.88f) else colors.teakPanel,
        animationSpec = tween(300),
        label = "live_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isActivelyUpdating) colors.giftRose else colors.goldPale.copy(alpha = 0.25f),
        animationSpec = tween(300),
        label = "live_border"
    )
    val labelColor by animateColorAsState(
        targetValue = if (isActivelyUpdating) Color.White else colors.goldPale.copy(alpha = 0.58f),
        animationSpec = tween(300),
        label = "live_label"
    )
    val dotColor by animateColorAsState(
        targetValue = if (isActivelyUpdating) colors.giftRose else colors.goldPale.copy(alpha = 0.42f),
        animationSpec = tween(300),
        label = "live_dot"
    )

    val a11yDescription = if (isActivelyUpdating) {
        stringResource(R.string.cd_live_indicator_active)
    } else {
        stringResource(R.string.cd_live_indicator_idle)
    }

    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = kickScale.value
                scaleY = kickScale.value
            }
            .semantics { contentDescription = a11yDescription }
            .testTag("live_pulse_indicator"),
        shape = CircleShape,
        color = containerBg,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = if (isActivelyUpdating) 4.dp else 0.dp
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        ) {
            Box(
                modifier = Modifier.size(14.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isActivelyUpdating) {
                    // Expanding outer sonar ring
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .graphicsLayer {
                                val s = 1f + sonarProgress * 1.15f
                                scaleX = s
                                scaleY = s
                                alpha = (1f - sonarProgress) * 0.78f
                            }
                            .clip(CircleShape)
                            .background(Color.White)
                    )
                }

                // Core dot
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .graphicsLayer {
                            if (isActivelyUpdating) {
                                scaleX = coreBreath
                                scaleY = coreBreath
                            }
                        }
                        .clip(CircleShape)
                        .background(if (isActivelyUpdating) Color.White else dotColor)
                )
            }

            Text(
                text = if (isActivelyUpdating) {
                    stringResource(R.string.live_badge_active)
                } else {
                    stringResource(R.string.live_badge_idle)
                },
                fontFamily = MonoFontFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp,
                color = labelColor
            )
        }
    }
}
