package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import com.example.R
import com.example.model.ConnectionStatus
import com.example.model.EventType
import com.example.model.LiveUiState
import com.example.model.SparkleEffect
import com.example.model.ViewerAvatar
import com.example.ui.theme.LocalDhammaColors
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.MyanmarFontFamily
import kotlin.math.roundToInt

@Composable
fun DhammaHallStage(
    uiState: LiveUiState,
    onSimulateEvent: (EventType) -> Unit,
    onManualSubmit: (name: String, comment: String) -> Unit,
    onToggleControls: () -> Unit,
    onToggleCleanStage: () -> Unit,
    onToggleChime: (Boolean) -> Unit,
    onToggleDemoMode: (Boolean) -> Unit,
    onClearHall: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalDhammaColors.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.teakDeepest)
    ) {
        // Full-bleed responsive Dhamma Hall Canvas Stage
        DhammaHallBackdropCanvas(modifier = Modifier.fillMaxSize())

        // Interactive Avatars & Mat Layer (bottom 62% of the stage)
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 0.dp)
        ) {
            val stageW = maxWidth
            val stageH = maxHeight
            val matTopPx = stageH * 0.38f
            val matHeight = stageH * 0.62f

            // Center Offering Strip on the Mat
            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = matTopPx + 10.dp),
                shape = CircleShape,
                color = colors.teakDeepest.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, colors.goldRadiant.copy(alpha = 0.32f))
            ) {
                Text(
                    text = stringResource(R.string.hall_offering_strip),
                    fontFamily = MyanmarFontFamily,
                    fontSize = 11.sp,
                    color = colors.goldPale.copy(alpha = 0.88f),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                )
            }

            // Seated & Walking Yawgi Avatars sorted by Y depth so back rows stay behind front rows
            val sortedViewers = remember(uiState.viewers) {
                uiState.viewers.sortedBy { it.seat.yPercent }
            }

            sortedViewers.forEach { viewer ->
                AnimatedYawgiAvatar(
                    viewer = viewer,
                    stageWidthDp = stageW.value,
                    matTopDp = matTopPx.value,
                    matHeightDp = matHeight.value,
                    modifier = Modifier.zIndex(viewer.seat.yPercent)
                )
            }

            // Merit Sparkles
            uiState.sparkles.forEach { sparkle ->
                MeritSparkleView(
                    sparkle = sparkle,
                    stageWidthDp = stageW.value,
                    matTopDp = matTopPx.value,
                    matHeightDp = matHeight.value
                )
            }
        }

        // Top Header HUD + Welcome Toast
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedVisibility(
                visible = !uiState.cleanStageMode,
                enter = fadeIn() + slideInVertically { -it / 2 },
                exit = fadeOut() + slideOutVertically { -it / 2 }
            ) {
                StageHeaderCard(
                    seatedCount = uiState.stats.seatedCount,
                    roomViewers = uiState.stats.roomViewerCount,
                    connectionStatus = uiState.connectionStatus,
                    isStreamActivelyUpdating = uiState.isStreamActivelyUpdating,
                    lastStreamUpdateMs = uiState.lastStreamUpdateMs,
                    chimeEnabled = uiState.chimeEnabled,
                    onToggleChime = { onToggleChime(!uiState.chimeEnabled) },
                    onToggleCleanStage = onToggleCleanStage,
                    onToggleControls = onToggleControls
                )
            }

            if (uiState.cleanStageMode) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    LivePulseIndicator(
                        isActivelyUpdating = uiState.isStreamActivelyUpdating,
                        lastUpdateMs = uiState.lastStreamUpdateMs
                    )
                    Surface(
                        shape = CircleShape,
                        color = colors.teakDeepest.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, colors.goldRadiant.copy(alpha = 0.4f))
                    ) {
                        IconButton(
                            onClick = onToggleCleanStage,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("exit_clean_stage_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Visibility,
                                contentDescription = stringResource(R.string.cd_fullscreen_stage),
                                tint = colors.goldLight
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            AnimatedVisibility(
                visible = uiState.welcomeToast != null,
                enter = fadeIn(tween(260)) + slideInVertically(spring()) { -it / 2 },
                exit = fadeOut(tween(220)) + slideOutVertically { -it / 2 }
            ) {
                uiState.welcomeToast?.let { toast ->
                    Surface(
                        modifier = Modifier
                            .widthIn(max = 520.dp)
                            .fillMaxWidth(0.95f)
                            .testTag("welcome_toast_banner"),
                        shape = RoundedCornerShape(14.dp),
                        color = colors.teakDeepest.copy(alpha = 0.90f),
                        border = BorderStroke(1.dp, colors.goldLight.copy(alpha = 0.55f)),
                        shadowElevation = 8.dp
                    ) {
                        Text(
                            text = toast,
                            fontFamily = MyanmarFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.goldPale,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                        )
                    }
                }
            }
        }

        // Bottom CTA Pill & Collapsible Streamer Controls
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedVisibility(
                visible = !uiState.cleanStageMode && uiState.showControlsOverlay,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 }
            ) {
                StreamerControlPanel(
                    uiState = uiState,
                    onSimulateEvent = onSimulateEvent,
                    onManualSubmit = onManualSubmit,
                    onToggleChime = onToggleChime,
                    onToggleDemoMode = onToggleDemoMode,
                    onClearHall = onClearHall,
                    onClose = onToggleControls
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Surface(
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.58f),
                border = BorderStroke(1.dp, colors.goldRadiant.copy(alpha = 0.35f))
            ) {
                Text(
                    text = "✨ ${stringResource(R.string.hall_footer_cta)}",
                    fontFamily = MyanmarFontFamily,
                    fontSize = 10.sp,
                    color = colors.goldPale.copy(alpha = 0.92f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
private fun StageHeaderCard(
    seatedCount: Int,
    roomViewers: Int,
    connectionStatus: ConnectionStatus,
    isStreamActivelyUpdating: Boolean,
    lastStreamUpdateMs: Long,
    chimeEnabled: Boolean,
    onToggleChime: () -> Unit,
    onToggleCleanStage: () -> Unit,
    onToggleControls: () -> Unit
) {
    val colors = LocalDhammaColors.current

    Surface(
        modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = colors.teakDeepest.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, colors.goldRadiant.copy(alpha = 0.48f)),
        shadowElevation = 6.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    AudioWaveBars()
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.hall_banner_title),
                        fontFamily = MyanmarFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.goldLight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleChime,
                        modifier = Modifier
                            .size(40.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("stage_chime_toggle")
                    ) {
                        Icon(
                            imageVector = if (chimeEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                            contentDescription = stringResource(R.string.cd_toggle_chime),
                            tint = if (chimeEnabled) colors.goldLight else colors.goldPale.copy(alpha = 0.5f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleCleanStage,
                        modifier = Modifier
                            .size(40.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("clean_stage_toggle")
                    ) {
                        Icon(
                            imageVector = Icons.Default.VisibilityOff,
                            contentDescription = stringResource(R.string.cd_fullscreen_stage),
                            tint = colors.goldPale.copy(alpha = 0.85f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleControls,
                        modifier = Modifier
                            .size(40.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("toggle_controls_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = stringResource(R.string.cd_toggle_controls),
                            tint = colors.goldLight,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LivePulseIndicator(
                        isActivelyUpdating = isStreamActivelyUpdating,
                        lastUpdateMs = lastStreamUpdateMs
                    )
                    Text(
                        text = "${stringResource(R.string.hall_listeners_label)}: ",
                        fontFamily = MyanmarFontFamily,
                        fontSize = 11.sp,
                        color = colors.goldPale.copy(alpha = 0.9f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "$seatedCount",
                        fontFamily = MonoFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.goldLight,
                        modifier = Modifier.testTag("seated_listener_count")
                    )
                    Text(
                        text = "${stringResource(R.string.hall_listeners_unit)} • Room: $roomViewers",
                        fontFamily = MyanmarFontFamily,
                        fontSize = 11.sp,
                        color = colors.goldPale.copy(alpha = 0.82f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))
                ConnectionStatusChip(status = connectionStatus)
            }
        }
    }
}

@Composable
fun ConnectionStatusChip(status: ConnectionStatus, modifier: Modifier = Modifier) {
    val colors = LocalDhammaColors.current
    val (label, tint, bg) = when (status) {
        ConnectionStatus.CONNECTED -> Triple(
            stringResource(R.string.status_connected),
            colors.liveEmerald,
            colors.liveEmeraldDeep.copy(alpha = 0.55f)
        )
        ConnectionStatus.CONNECTING -> Triple(
            stringResource(R.string.status_connecting),
            colors.goldLight,
            colors.stageBgTop.copy(alpha = 0.6f)
        )
        ConnectionStatus.DEMO_ACTIVE -> Triple(
            stringResource(R.string.status_demo),
            colors.commentSky,
            colors.teakPanel
        )
        ConnectionStatus.ERROR -> Triple(
            stringResource(R.string.status_error),
            colors.giftRose,
            colors.giftRoseDeep.copy(alpha = 0.5f)
        )
        ConnectionStatus.DISCONNECTED -> Triple(
            stringResource(R.string.status_disconnected),
            colors.goldPale.copy(alpha = 0.7f),
            colors.teakPanel
        )
    }

    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = bg,
        border = BorderStroke(1.dp, tint.copy(alpha = 0.55f))
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = tint,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun AudioWaveBars() {
    val colors = LocalDhammaColors.current
    val infinite = rememberInfiniteTransition(label = "wave_bars")
    val bars = listOf(0, 180, 360, 120).mapIndexed { index, delayMs ->
        infinite.animateFloat(
            initialValue = 0.35f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 550 + index * 110, delayMillis = delayMs),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bar_$index"
        )
    }

    Row(
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        modifier = Modifier.height(14.dp)
    ) {
        bars.forEach { anim ->
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height((14f * anim.value).dp)
                    .clip(CircleShape)
                    .background(colors.goldLight)
            )
        }
    }
}


@Composable
private fun AnimatedYawgiAvatar(
    viewer: ViewerAvatar,
    stageWidthDp: Float,
    matTopDp: Float,
    matHeightDp: Float,
    modifier: Modifier = Modifier
) {
    val colors = LocalDhammaColors.current
    var startedWalk by remember(viewer.id) { mutableStateOf(false) }

    LaunchedEffect(viewer.id) {
        startedWalk = true
    }

    val startX = if (viewer.enterFromLeft) -6f else 106f
    val targetX = if (startedWalk) viewer.seat.xPercent else startX

    val animatedX by animateFloatAsState(
        targetValue = targetX,
        animationSpec = tween(durationMillis = 2300, easing = FastOutSlowInEasing),
        label = "avatar_x_${viewer.id}"
    )

    val animatedY by animateFloatAsState(
        targetValue = viewer.seat.yPercent,
        animationSpec = tween(durationMillis = 2300, easing = FastOutSlowInEasing),
        label = "avatar_y_${viewer.id}"
    )

    val infinite = rememberInfiniteTransition(label = "avatar_motion_${viewer.id}")
    val walkBob by infinite.animateFloat(
        initialValue = 0f,
        targetValue = if (!viewer.isSeated) -4.5f else -1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (!viewer.isSeated) 340 else 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob_${viewer.id}"
    )
    val walkTilt by infinite.animateFloat(
        initialValue = if (!viewer.isSeated) -2.8f else 0f,
        targetValue = if (!viewer.isSeated) 2.8f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(340, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tilt_${viewer.id}"
    )

    val avatarWidthDp = 82f
    val avatarHeightDp = 112f
    val pxX = (animatedX / 100f) * stageWidthDp - (avatarWidthDp / 2f)
    val pxY = matTopDp + (animatedY / 100f) * matHeightDp - avatarHeightDp

    Column(
        modifier = modifier
            .offset(x = pxX.dp, y = pxY.dp)
            .width(avatarWidthDp.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Speech Bubble
        AnimatedVisibility(
            visible = viewer.speechBubbleText != null,
            enter = fadeIn(tween(220)),
            exit = fadeOut(tween(220))
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.yawgiCream,
                border = BorderStroke(1.5.dp, colors.goldRadiant),
                shadowElevation = 6.dp,
                modifier = Modifier.padding(bottom = 2.dp)
            ) {
                Text(
                    text = viewer.speechBubbleText.orEmpty(),
                    fontFamily = MyanmarFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.stageBgMid,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                )
            }
        }

        // Name Pill Badge
        Surface(
            shape = CircleShape,
            color = if (viewer.isVip) colors.goldDark else colors.teakDeepest.copy(alpha = 0.88f),
            border = BorderStroke(
                width = if (viewer.isVip) 1.5.dp else 1.dp,
                color = if (viewer.isVip) colors.goldLight else colors.goldRadiant.copy(alpha = 0.55f)
            ),
            shadowElevation = 4.dp
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(
                    text = if (viewer.isVip) "👑" else "🙏",
                    fontSize = 10.sp
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = viewer.name,
                    fontFamily = MyanmarFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (viewer.isVip) Color.White else colors.goldPale,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        // Profile Ring + Yawgi Figure + VIP Candle/Lotus Offering Prop
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier.graphicsLayer {
                translationY = walkBob * density
                rotationZ = walkTilt
            }
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                AvatarProfileCircle(
                    name = viewer.name,
                    avatarUrl = viewer.avatarUrl,
                    isVip = viewer.isVip,
                    sizeDp = 32
                )
                YawgiBodyCanvas(
                    isSeated = viewer.isSeated,
                    isVip = viewer.isVip,
                    modifier = Modifier
                        .offset(y = (-4).dp)
                        .size(width = 60.dp, height = 50.dp)
                )
            }

            if (viewer.isVip && viewer.isSeated) {
                Text(
                    text = "🕯️🪷",
                    fontSize = 13.sp,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = 6.dp, y = (-4).dp)
                )
            }
        }
    }
}

@Composable
fun AvatarProfileCircle(
    name: String,
    avatarUrl: String?,
    isVip: Boolean,
    sizeDp: Int,
    modifier: Modifier = Modifier
) {
    val colors = LocalDhammaColors.current
    val palette = remember(colors) {
        listOf(
            colors.goldDark,
            colors.liveEmeraldDeep,
            colors.robeMid,
            colors.stageBgTop,
            colors.giftRoseDeep
        )
    }
    val bg = palette[(name.hashCode().let { if (it < 0) -it else it }) % palette.size]
    val initial = name.firstOrNull()?.toString() ?: "ဓ"

    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .background(bg)
            .border(
                width = if (isVip) 2.5.dp else 1.8.dp,
                color = if (isVip) colors.goldLight else colors.goldRadiant,
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            fontFamily = MyanmarFontFamily,
            fontSize = (sizeDp * 0.42f).sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        if (!avatarUrl.isNullOrBlank()) {
            AsyncImage(
                model = avatarUrl,
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun MeritSparkleView(
    sparkle: SparkleEffect,
    stageWidthDp: Float,
    matTopDp: Float,
    matHeightDp: Float
) {
    var risen by remember(sparkle.id) { mutableStateOf(false) }
    LaunchedEffect(sparkle.id) {
        risen = true
    }

    val riseOffset by animateFloatAsState(
        targetValue = if (risen) -68f else 0f,
        animationSpec = tween(2100, easing = FastOutSlowInEasing),
        label = "sparkle_rise_${sparkle.id}"
    )
    val fadeAlpha by animateFloatAsState(
        targetValue = if (risen) 0f else 1f,
        animationSpec = tween(2100),
        label = "sparkle_alpha_${sparkle.id}"
    )

    val x = (sparkle.xPercent / 100f) * stageWidthDp
    val y = matTopDp + (sparkle.yPercent / 100f) * matHeightDp + riseOffset

    Text(
        text = sparkle.emoji,
        fontSize = 16.sp,
        modifier = Modifier
            .offset { IntOffset(x.dp.roundToPx(), y.dp.roundToPx()) }
            .alpha(fadeAlpha)
            .zIndex(99f)
    )
}

@Composable
private fun StreamerControlPanel(
    uiState: LiveUiState,
    onSimulateEvent: (EventType) -> Unit,
    onManualSubmit: (name: String, comment: String) -> Unit,
    onToggleChime: (Boolean) -> Unit,
    onToggleDemoMode: (Boolean) -> Unit,
    onClearHall: () -> Unit,
    onClose: () -> Unit
) {
    val colors = LocalDhammaColors.current
    var manualName by remember { mutableStateOf("") }
    var manualComment by remember { mutableStateOf("") }

    Surface(
        modifier = Modifier
            .widthIn(max = 560.dp)
            .fillMaxWidth()
            .testTag("streamer_control_panel"),
        shape = RoundedCornerShape(20.dp),
        color = colors.teakDeepest.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, colors.goldRadiant.copy(alpha = 0.5f)),
        shadowElevation = 12.dp
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "🎛️ ${stringResource(R.string.controls_title)}",
                    fontFamily = MyanmarFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.goldLight
                )
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(40.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("close_controls_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.cd_toggle_controls),
                        tint = colors.goldPale
                    )
                }
            }

            HorizontalDivider(color = colors.goldRadiant.copy(alpha = 0.25f))

            // Quick Simulation Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Button(
                    onClick = { onSimulateEvent(EventType.FOLLOW) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.liveEmeraldDeep,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("simulate_follow_button")
                ) {
                    Text(stringResource(R.string.btn_test_follow), fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
                Button(
                    onClick = { onSimulateEvent(EventType.COMMENT) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.goldDark,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("simulate_comment_button")
                ) {
                    Text(stringResource(R.string.btn_test_comment), fontFamily = MyanmarFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
                Button(
                    onClick = { onSimulateEvent(EventType.GIFT) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.giftRoseDeep,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("simulate_gift_button")
                ) {
                    Text(stringResource(R.string.btn_test_gift), fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
                FilledTonalButton(
                    onClick = { onSimulateEvent(EventType.LIKE) },
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = colors.teakPanel,
                        contentColor = colors.lotusPink
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("simulate_like_button")
                ) {
                    Text(stringResource(R.string.btn_test_like), fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }

            // Manual Viewer Entry
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedTextField(
                    value = manualName,
                    onValueChange = { manualName = it },
                    placeholder = { Text(stringResource(R.string.hint_viewer_name), fontSize = 11.sp, maxLines = 1) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.goldRadiant,
                        unfocusedBorderColor = colors.goldRadiant.copy(alpha = 0.35f),
                        focusedTextColor = colors.goldPale,
                        unfocusedTextColor = colors.goldPale
                    ),
                    modifier = Modifier
                        .weight(0.9f)
                        .testTag("manual_name_input")
                )
                OutlinedTextField(
                    value = manualComment,
                    onValueChange = { manualComment = it },
                    placeholder = { Text(stringResource(R.string.hint_viewer_comment), fontSize = 11.sp, maxLines = 1) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.goldRadiant,
                        unfocusedBorderColor = colors.goldRadiant.copy(alpha = 0.35f),
                        focusedTextColor = colors.goldPale,
                        unfocusedTextColor = colors.goldPale
                    ),
                    modifier = Modifier
                        .weight(1.2f)
                        .testTag("manual_comment_input")
                )
                Button(
                    onClick = {
                        onManualSubmit(manualName, manualComment)
                        manualName = ""
                        manualComment = ""
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.goldRadiant,
                        contentColor = colors.teakDeepest
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("manual_submit_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.PersonAdd,
                        contentDescription = stringResource(R.string.btn_send_viewer),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Toggles + Clear Hall
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(
                        checked = uiState.demoModeEnabled,
                        onCheckedChange = onToggleDemoMode,
                        colors = SwitchDefaults.colors(checkedThumbColor = colors.commentSky),
                        modifier = Modifier.testTag("demo_mode_switch")
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.label_demo_mode),
                        fontSize = 11.sp,
                        color = colors.goldPale
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(
                        checked = uiState.chimeEnabled,
                        onCheckedChange = onToggleChime,
                        colors = SwitchDefaults.colors(checkedThumbColor = colors.goldLight),
                        modifier = Modifier.testTag("chime_switch")
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "🔔",
                        fontSize = 13.sp
                    )
                }

                TextButton(
                    onClick = onClearHall,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("clear_hall_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.CleaningServices,
                        contentDescription = null,
                        tint = colors.giftRose,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.btn_clear_hall),
                        fontSize = 11.sp,
                        color = colors.giftRose
                    )
                }
            }
        }
    }
}
