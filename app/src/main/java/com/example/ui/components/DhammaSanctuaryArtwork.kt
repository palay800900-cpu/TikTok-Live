package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import com.example.ui.theme.LocalDhammaColors
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private data class DustMote(
    val xFraction: Float,
    val startYFraction: Float,
    val radiusDp: Float,
    val phaseOffset: Float,
    val speedMultiplier: Float
)

@Composable
fun DhammaHallBackdropCanvas(
    modifier: Modifier = Modifier
) {
    val colors = LocalDhammaColors.current
    val infiniteTransition = rememberInfiniteTransition(label = "sanctuary_motion")

    val auraScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aura_scale"
    )

    val preachPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(5000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "preach_phase"
    )

    val dustPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dust_phase"
    )

    val dustMotes = remember {
        val rng = Random(42)
        List(20) {
            DustMote(
                xFraction = rng.nextFloat(),
                startYFraction = 0.14f + rng.nextFloat() * 0.58f,
                radiusDp = 1.5f + rng.nextFloat() * 2.5f,
                phaseOffset = rng.nextFloat(),
                speedMultiplier = 0.6f + rng.nextFloat() * 0.8f
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // 1. Warm Radial Amber & Teak Sanctuary Background
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(colors.stageBgTop, colors.stageBgMid, colors.stageBgBottom),
                center = Offset(w * 0.5f, h * 0.24f),
                radius = maxOf(w, h) * 0.82f
            )
        )

        // 2. Subtle Traditional Wood Grain Horizontal Lines
        val lineSpacing = 28f * density
        var y = 0f
        while (y < h * 0.42f) {
            drawLine(
                color = colors.goldRadiant.copy(alpha = 0.035f),
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 1.5f
            )
            y += lineSpacing
        }

        // 3. Teakwood Side Pillar Shadows
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    colors.stageBgBottom.copy(alpha = 0.88f),
                    Color.Transparent,
                    Color.Transparent,
                    colors.stageBgBottom.copy(alpha = 0.88f)
                )
            )
        )

        // 4. Sacred Pulsing Aura behind Sayadaw
        val pulpitCenterX = w * 0.5f
        val pulpitBaseY = h * 0.365f
        val auraRadius = minOf(w, h) * 0.23f * auraScale
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    colors.goldLight.copy(alpha = 0.45f),
                    colors.goldRadiant.copy(alpha = 0.18f),
                    Color.Transparent
                ),
                center = Offset(pulpitCenterX, pulpitBaseY - auraRadius * 0.55f),
                radius = auraRadius
            ),
            radius = auraRadius,
            center = Offset(pulpitCenterX, pulpitBaseY - auraRadius * 0.55f)
        )

        // 5. Lower Dhamma Mat (bottom 62% of stage)
        val matTopY = h * 0.38f
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(colors.matTop, colors.matMid, colors.matBottom),
                startY = matTopY,
                endY = h
            ),
            topLeft = Offset(0f, matTopY),
            size = Size(w, h - matTopY)
        )

        // Side vignette on the mat
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Black.copy(alpha = 0.28f),
                    Color.Transparent,
                    Color.Transparent,
                    Color.Black.copy(alpha = 0.28f)
                )
            ),
            topLeft = Offset(0f, matTopY),
            size = Size(w, h - matTopY)
        )

        // Mat golden woven border & dashed inner trim
        drawLine(
            color = colors.goldRadiant,
            start = Offset(0f, matTopY),
            end = Offset(w, matTopY),
            strokeWidth = 3.5f * density
        )
        drawLine(
            color = colors.goldLight.copy(alpha = 0.4f),
            start = Offset(0f, matTopY + 7f * density),
            end = Offset(w, matTopY + 7f * density),
            strokeWidth = 1.5f * density,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
        )

        // Subtle woven mat dots
        val dotStep = 26f * density
        var dy = matTopY + 18f * density
        while (dy < h) {
            var dx = 18f * density
            while (dx < w) {
                drawCircle(
                    color = colors.goldRadiant.copy(alpha = 0.06f),
                    radius = 1.2f * density,
                    center = Offset(dx, dy)
                )
                dx += dotStep
            }
            dy += dotStep
        }

        // 6. Burmese Pulpit (ပလ္လင်တော်), White Umbrella (ထီးဖြူတော်), Sayadaw & Lotus Vases
        val unit = minOf(w / 360f, (h * 0.36f) / 200f).coerceAtLeast(0.55f)
        val originX = w * 0.5f - 180f * unit
        val originY = matTopY - 178f * unit

        translate(left = originX, top = originY) {
            // Sacred Halo Circle
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        colors.goldPale.copy(alpha = 0.85f),
                        colors.goldRadiant.copy(alpha = 0.38f),
                        Color.Transparent
                    ),
                    center = Offset(180f * unit, 84f * unit),
                    radius = 56f * unit
                ),
                radius = 56f * unit,
                center = Offset(180f * unit, 84f * unit)
            )
            drawCircle(
                color = colors.goldLight.copy(alpha = 0.78f),
                radius = 44f * unit,
                center = Offset(180f * unit, 84f * unit),
                style = Stroke(
                    width = 1.5f * unit,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f * unit, 4f * unit))
                )
            )

            // White Royal Umbrella (ထီးဖြူတော်)
            drawLine(
                color = colors.goldRadiant,
                start = Offset(180f * unit, 12f * unit),
                end = Offset(180f * unit, 150f * unit),
                strokeWidth = 3f * unit
            )
            val umbrellaPath = Path().apply {
                moveTo(126f * unit, 30f * unit)
                quadraticTo(180f * unit, 2f * unit, 234f * unit, 30f * unit)
                close()
            }
            drawPath(umbrellaPath, color = colors.yawgiCream)
            drawPath(umbrellaPath, color = colors.goldRadiant, style = Stroke(width = 2f * unit))
            val spirePath = Path().apply {
                moveTo(180f * unit, 4f * unit)
                lineTo(175f * unit, 15f * unit)
                lineTo(185f * unit, 15f * unit)
                close()
            }
            drawPath(spirePath, color = colors.goldRadiant)

            // Golden Pulpit Backrest (ပလ္လင်နောက်မှီ)
            val backrestOuter = Path().apply {
                moveTo(118f * unit, 152f * unit)
                lineTo(125f * unit, 65f * unit)
                quadraticTo(180f * unit, 28f * unit, 235f * unit, 65f * unit)
                lineTo(242f * unit, 152f * unit)
                close()
            }
            drawPath(
                path = backrestOuter,
                brush = Brush.linearGradient(
                    colors = listOf(colors.goldLight, colors.goldRadiant, colors.goldDark),
                    start = Offset(118f * unit, 35f * unit),
                    end = Offset(242f * unit, 152f * unit)
                )
            )
            drawPath(backrestOuter, color = colors.stageBgTop, style = Stroke(width = 2f * unit))

            val backrestInner = Path().apply {
                moveTo(128f * unit, 149f * unit)
                lineTo(134f * unit, 72f * unit)
                quadraticTo(180f * unit, 42f * unit, 226f * unit, 72f * unit)
                lineTo(232f * unit, 149f * unit)
                close()
            }
            drawPath(backrestInner, color = colors.stageBgMid)

            // Sayadaw Figure (gentle breathing & preaching tilt)
            val bobY = -2f * unit * sin(preachPhase * PI).toFloat()
            val tiltDeg = 0.8f * preachPhase
            rotate(degrees = tiltDeg, pivot = Offset(180f * unit, 146f * unit)) {
                translate(top = bobY) {
                    // Maroon Robe Shoulders
                    val robePath = Path().apply {
                        moveTo(142f * unit, 146f * unit)
                        quadraticTo(146f * unit, 105f * unit, 180f * unit, 105f * unit)
                        quadraticTo(214f * unit, 105f * unit, 218f * unit, 146f * unit)
                        close()
                    }
                    drawPath(
                        path = robePath,
                        brush = Brush.linearGradient(
                            colors = listOf(colors.robeLight, colors.robeMid, colors.robeDark),
                            start = Offset(142f * unit, 105f * unit),
                            end = Offset(218f * unit, 146f * unit)
                        )
                    )
                    // Robe folds
                    val fold1 = Path().apply {
                        moveTo(155f * unit, 112f * unit)
                        quadraticTo(180f * unit, 128f * unit, 212f * unit, 122f * unit)
                    }
                    drawPath(fold1, color = colors.lotusSoft.copy(alpha = 0.4f), style = Stroke(width = 1.2f * unit))

                    // Ears & Head
                    drawOval(
                        color = colors.skinShadow,
                        topLeft = Offset(154.5f * unit, 79f * unit),
                        size = Size(7f * unit, 12f * unit)
                    )
                    drawOval(
                        color = colors.skinShadow,
                        topLeft = Offset(198.5f * unit, 79f * unit),
                        size = Size(7f * unit, 12f * unit)
                    )
                    drawCircle(
                        color = colors.skinWarm,
                        radius = 21f * unit,
                        center = Offset(180f * unit, 84f * unit)
                    )
                    drawCircle(
                        color = colors.goldDark.copy(alpha = 0.45f),
                        radius = 21f * unit,
                        center = Offset(180f * unit, 84f * unit),
                        style = Stroke(width = 1.2f * unit)
                    )

                    // Serene Downcast Eyes & Gentle Smile
                    val leftEye = Path().apply {
                        moveTo(170f * unit, 83f * unit)
                        quadraticTo(174f * unit, 86f * unit, 177f * unit, 83f * unit)
                    }
                    val rightEye = Path().apply {
                        moveTo(183f * unit, 83f * unit)
                        quadraticTo(186f * unit, 86f * unit, 190f * unit, 83f * unit)
                    }
                    val smile = Path().apply {
                        moveTo(175f * unit, 92f * unit)
                        quadraticTo(180f * unit, 96f * unit, 185f * unit, 92f * unit)
                    }
                    drawPath(leftEye, color = colors.stageBgMid, style = Stroke(width = 1.8f * unit, cap = StrokeCap.Round))
                    drawPath(rightEye, color = colors.stageBgMid, style = Stroke(width = 1.8f * unit, cap = StrokeCap.Round))
                    drawPath(smile, color = colors.robeMid, style = Stroke(width = 1.6f * unit, cap = StrokeCap.Round))

                    // Palm-leaf Fan (ယပ်တောင်)
                    rotate(degrees = 14f, pivot = Offset(205f * unit, 118f * unit)) {
                        drawOval(
                            color = colors.goldPale,
                            topLeft = Offset(194f * unit, 89f * unit),
                            size = Size(22f * unit, 30f * unit)
                        )
                        drawOval(
                            color = colors.goldDark,
                            topLeft = Offset(194f * unit, 89f * unit),
                            size = Size(22f * unit, 30f * unit),
                            style = Stroke(width = 2f * unit)
                        )
                        drawLine(
                            color = colors.stageBgTop,
                            start = Offset(205f * unit, 119f * unit),
                            end = Offset(205f * unit, 144f * unit),
                            strokeWidth = 3f * unit,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }

            // Golden Throne Base (ပလ္လင်ခုံတော်)
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(colors.goldDark, colors.goldRadiant, colors.goldLight, colors.goldRadiant, colors.goldDark)),
                topLeft = Offset(104f * unit, 146f * unit),
                size = Size(152f * unit, 16f * unit),
                cornerRadius = CornerRadius(6f * unit, 6f * unit)
            )
            drawRoundRect(
                color = colors.stageBgTop,
                topLeft = Offset(92f * unit, 162f * unit),
                size = Size(176f * unit, 20f * unit),
                cornerRadius = CornerRadius(8f * unit, 8f * unit)
            )
            drawRoundRect(
                color = colors.goldRadiant,
                topLeft = Offset(106f * unit, 166f * unit),
                size = Size(148f * unit, 12f * unit),
                cornerRadius = CornerRadius(4f * unit, 4f * unit)
            )

            // Flanking Lotus Vases (Left & Right)
            listOf(64f, 296f).forEach { vx ->
                val vasePath = Path().apply {
                    moveTo((vx - 8f) * unit, 180f * unit)
                    lineTo((vx - 11f) * unit, 164f * unit)
                    quadraticTo(vx * unit, 158f * unit, (vx + 11f) * unit, 164f * unit)
                    lineTo((vx + 8f) * unit, 180f * unit)
                    close()
                }
                drawPath(vasePath, color = colors.goldRadiant)
                drawCircle(color = colors.lotusPink, radius = 6f * unit, center = Offset((vx - 5f) * unit, 157f * unit))
                drawCircle(color = colors.lotusSoft, radius = 6f * unit, center = Offset((vx + 5f) * unit, 157f * unit))
                drawCircle(color = colors.lotusPink.copy(alpha = 0.85f), radius = 7f * unit, center = Offset(vx * unit, 152f * unit))
            }
        }

        // 7. Floating Golden Dust Motes
        dustMotes.forEach { mote ->
            val progress = (dustPhase * mote.speedMultiplier + mote.phaseOffset) % 1f
            val alpha = when {
                progress < 0.25f -> (progress / 0.25f) * 0.75f
                progress > 0.75f -> ((1f - progress) / 0.25f) * 0.75f
                else -> 0.65f
            }
            val cx = mote.xFraction * w
            val cy = (mote.startYFraction * h) - (progress * 110f * density)
            if (cy > 0f) {
                drawCircle(
                    color = colors.goldLight.copy(alpha = alpha),
                    radius = mote.radiusDp * density,
                    center = Offset(cx, cy)
                )
            }
        }
    }
}

@Composable
fun YawgiBodyCanvas(
    isSeated: Boolean,
    isVip: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = LocalDhammaColors.current
    val sashColor = if (isVip) colors.goldRadiant else colors.stageBgTop

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        if (!isSeated) {
            // Walking Yawgi Figure
            val sx = w / 64f
            val sy = h / 66f

            // White Yawgi Blouse
            val shirt = Path().apply {
                moveTo(18f * sx, 8f * sy)
                quadraticTo(32f * sx, 4f * sy, 46f * sx, 8f * sy)
                lineTo(50f * sx, 34f * sy)
                lineTo(14f * sx, 34f * sy)
                close()
            }
            drawPath(shirt, color = colors.yawgiCream)
            drawPath(shirt, color = Color.LightGray, style = Stroke(width = 1.2f * sx))

            // Traditional Yawgi Sash (ယောဂီတဘက်)
            val sash = Path().apply {
                moveTo(20f * sx, 8f * sy)
                lineTo(44f * sx, 34f * sy)
                lineTo(36f * sx, 34f * sy)
                lineTo(16f * sx, 13f * sy)
                close()
            }
            drawPath(sash, color = sashColor)

            // Arms
            drawLine(
                color = colors.skinWarm,
                start = Offset(16f * sx, 13f * sy),
                end = Offset(10f * sx, 29f * sy),
                strokeWidth = 4.5f * sx,
                cap = StrokeCap.Round
            )
            drawLine(
                color = colors.skinWarm,
                start = Offset(48f * sx, 13f * sy),
                end = Offset(54f * sx, 29f * sy),
                strokeWidth = 4.5f * sx,
                cap = StrokeCap.Round
            )

            // Yawgi Longyi
            drawRoundRect(
                color = colors.yawgiLongyi,
                topLeft = Offset(16f * sx, 33f * sy),
                size = Size(32f * sx, 24f * sy),
                cornerRadius = CornerRadius(4f * sx, 4f * sy)
            )
            drawOval(
                color = colors.skinShadow,
                topLeft = Offset(19f * sx, 56f * sy),
                size = Size(10f * sx, 6f * sy)
            )
            drawOval(
                color = colors.skinShadow,
                topLeft = Offset(35f * sx, 56f * sy),
                size = Size(10f * sx, 6f * sy)
            )
        } else {
            // Seated Cross-Legged Yawgi in Anjali Mudra (လက်အုပ်ချီ)
            val sx = w / 72f
            val sy = h / 60f

            // Crossed legs in Yawgi Longyi
            drawOval(
                color = colors.yawgiLongyi,
                topLeft = Offset(10f * sx, 38f * sy),
                size = Size(52f * sx, 18f * sy)
            )
            drawOval(
                color = colors.stageBgMid,
                topLeft = Offset(10f * sx, 38f * sy),
                size = Size(52f * sx, 18f * sy),
                style = Stroke(width = 1.4f * sx)
            )

            // White Yawgi Top
            val shirt = Path().apply {
                moveTo(20f * sx, 10f * sy)
                quadraticTo(36f * sx, 6f * sy, 52f * sx, 10f * sy)
                lineTo(55f * sx, 40f * sy)
                lineTo(17f * sx, 40f * sy)
                close()
            }
            drawPath(shirt, color = colors.yawgiCream)
            drawPath(shirt, color = Color.LightGray, style = Stroke(width = 1.2f * sx))

            // Sash
            val sash = Path().apply {
                moveTo(22f * sx, 9f * sy)
                lineTo(48f * sx, 39f * sy)
                lineTo(39f * sx, 39f * sy)
                lineTo(18f * sx, 14f * sy)
                close()
            }
            drawPath(sash, color = sashColor)

            // Arms folded forward in Anjali Mudra
            val leftArm = Path().apply {
                moveTo(19f * sx, 17f * sy)
                quadraticTo(22f * sx, 30f * sy, 33f * sx, 28f * sy)
            }
            val rightArm = Path().apply {
                moveTo(53f * sx, 17f * sy)
                quadraticTo(50f * sx, 30f * sy, 39f * sx, 28f * sy)
            }
            drawPath(leftArm, color = colors.yawgiCream, style = Stroke(width = 5f * sx, cap = StrokeCap.Round))
            drawPath(rightArm, color = colors.yawgiCream, style = Stroke(width = 5f * sx, cap = StrokeCap.Round))

            // Pressed Palms
            val palms = Path().apply {
                moveTo(36f * sx, 18f * sy)
                quadraticTo(32f * sx, 25f * sy, 34f * sx, 31f * sy)
                lineTo(38f * sx, 31f * sy)
                quadraticTo(40f * sx, 25f * sy, 36f * sx, 18f * sy)
                close()
            }
            drawPath(palms, color = colors.skinWarm)
            drawPath(palms, color = colors.goldDark, style = Stroke(width = 1f * sx))
        }
    }
}
