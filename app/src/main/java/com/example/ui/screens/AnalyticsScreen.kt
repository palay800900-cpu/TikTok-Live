package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Chair
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ContributorStats
import com.example.model.EngagementPoint
import com.example.model.LiveUiState
import com.example.ui.components.AvatarProfileCircle
import com.example.ui.components.ConnectionStatusChip
import com.example.ui.components.LivePulseIndicator
import com.example.ui.theme.LocalDhammaColors
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.MyanmarFontFamily
import java.util.Locale

@Composable
fun AnalyticsScreen(
    uiState: LiveUiState,
    onResetStats: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalDhammaColors.current
    val stats = uiState.stats

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(colors.stageBgMid, colors.teakDeepest)
                )
            )
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            val isWide = maxWidth >= 600.dp

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 960.dp)
                    .align(Alignment.TopCenter),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.analytics_title),
                                style = MaterialTheme.typography.headlineMedium,
                                color = colors.goldLight
                            )
                            Text(
                                text = stringResource(R.string.analytics_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.goldPale.copy(alpha = 0.72f)
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            LivePulseIndicator(
                                isActivelyUpdating = uiState.isStreamActivelyUpdating,
                                lastUpdateMs = uiState.lastStreamUpdateMs
                            )
                            ConnectionStatusChip(status = uiState.connectionStatus)
                            TextButton(
                                onClick = onResetStats,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("reset_stats_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = stringResource(R.string.btn_reset_stats),
                                    tint = colors.goldRadiant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.btn_reset_stats),
                                    fontSize = 12.sp,
                                    color = colors.goldRadiant
                                )
                            }
                        }
                    }
                }

                // KPI Grid (2 cols on phone, 4 cols on tablet)
                item {
                    val cards = listOf(
                        KpiMetric(
                            title = stringResource(R.string.kpi_room_viewers),
                            value = stats.roomViewerCount.toString(),
                            subtitle = "Unique joined: ${stats.totalUniqueJoined}",
                            icon = Icons.Default.Groups,
                            accent = colors.liveEmerald,
                            tag = "kpi_room_viewers"
                        ),
                        KpiMetric(
                            title = stringResource(R.string.kpi_seated_hall),
                            value = "${stats.seatedCount}/30",
                            subtitle = "Peak: ${stats.peakConcurrent}",
                            icon = Icons.Default.Chair,
                            accent = colors.goldLight,
                            tag = "kpi_seated_hall"
                        ),
                        KpiMetric(
                            title = stringResource(R.string.kpi_engagement_rate),
                            value = String.format(Locale.US, "%.0f%%", stats.engagementRatePercent),
                            subtitle = String.format(Locale.US, "%.1f events/min", stats.eventsPerMinute),
                            icon = Icons.Default.Speed,
                            accent = colors.commentSky,
                            tag = "kpi_engagement_rate"
                        ),
                        KpiMetric(
                            title = stringResource(R.string.kpi_total_gifts),
                            value = "${stats.totalDiamonds} 💎",
                            subtitle = "${stats.totalGifts} gift offerings",
                            icon = Icons.Default.CardGiftcard,
                            accent = colors.giftRose,
                            tag = "kpi_total_gifts"
                        ),
                        KpiMetric(
                            title = stringResource(R.string.kpi_total_comments),
                            value = stats.totalComments.toString(),
                            subtitle = "Dhamma chats & Sadhu",
                            icon = Icons.Default.Forum,
                            accent = colors.commentSky,
                            tag = "kpi_total_comments"
                        ),
                        KpiMetric(
                            title = stringResource(R.string.kpi_total_follows),
                            value = (stats.totalFollows + stats.totalShares).toString(),
                            subtitle = "${stats.totalFollows} follows • ${stats.totalShares} shares",
                            icon = Icons.Default.PersonAdd,
                            accent = colors.shareViolet,
                            tag = "kpi_total_follows"
                        ),
                        KpiMetric(
                            title = stringResource(R.string.kpi_total_likes),
                            value = stats.totalLikes.toString(),
                            subtitle = "Live heart taps",
                            icon = Icons.Default.Favorite,
                            accent = colors.lotusPink,
                            tag = "kpi_total_likes"
                        ),
                        KpiMetric(
                            title = stringResource(R.string.kpi_peak_concurrent),
                            value = stats.peakConcurrent.toString(),
                            subtitle = "Session high-water mark",
                            icon = Icons.Default.TrendingUp,
                            accent = colors.goldRadiant,
                            tag = "kpi_peak_concurrent"
                        )
                    )

                    val columns = if (isWide) 4 else 2
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        cards.chunked(columns).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowItems.forEach { metric ->
                                    KpiCard(
                                        metric = metric,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(columns - rowItems.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                // Real-time Velocity Line/Area Chart
                item {
                    EngagementVelocityCard(history = stats.velocityHistory)
                }

                // Interaction Breakdown Card
                item {
                    InteractionBreakdownCard(
                        comments = stats.totalComments,
                        followsAndShares = stats.totalFollows + stats.totalShares,
                        gifts = stats.totalGifts,
                        likes = stats.totalLikes.toInt()
                    )
                }

                // Top Contributors Header
                item {
                    Text(
                        text = stringResource(R.string.leaderboard_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.goldLight,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                if (stats.topContributors.isEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = colors.teakPanel,
                            border = BorderStroke(1.dp, colors.goldRadiant.copy(alpha = 0.25f))
                        ) {
                            Text(
                                text = stringResource(R.string.leaderboard_empty),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.goldPale.copy(alpha = 0.78f),
                                modifier = Modifier.padding(18.dp)
                            )
                        }
                    }
                } else {
                    itemsIndexed(
                        items = stats.topContributors,
                        key = { _, item -> item.userId }
                    ) { index, contributor ->
                        ContributorRowCard(rank = index + 1, contributor = contributor)
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

private data class KpiMetric(
    val title: String,
    val value: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val tag: String
)

@Composable
private fun KpiCard(
    metric: KpiMetric,
    modifier: Modifier = Modifier
) {
    val colors = LocalDhammaColors.current

    Surface(
        modifier = modifier.testTag(metric.tag),
        shape = RoundedCornerShape(18.dp),
        color = colors.teakPanel.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, metric.accent.copy(alpha = 0.34f)),
        tonalElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = metric.title,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.goldPale.copy(alpha = 0.78f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(metric.accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = metric.icon,
                        contentDescription = metric.title,
                        tint = metric.accent,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Text(
                text = metric.value,
                fontFamily = MonoFontFamily,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = colors.yawgiCream
            )

            Text(
                text = metric.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = metric.accent.copy(alpha = 0.92f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EngagementVelocityCard(history: List<EngagementPoint>) {
    val colors = LocalDhammaColors.current

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("velocity_chart_card"),
        shape = RoundedCornerShape(20.dp),
        color = colors.teakPanel.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, colors.goldRadiant.copy(alpha = 0.32f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.chart_velocity_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.goldLight
                    )
                    Text(
                        text = stringResource(R.string.chart_velocity_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.goldPale.copy(alpha = 0.7f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LegendDot("Chat", colors.commentSky)
                    LegendDot("Follow", colors.liveEmerald)
                    LegendDot("Gift", colors.giftRose)
                }
            }

            val maxVal = rememberMaxVelocity(history)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .padding(top = 6.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val leftPad = 24f * density
                    val bottomPad = 12f * density
                    val chartW = (w - leftPad).coerceAtLeast(1f)
                    val chartH = (h - bottomPad).coerceAtLeast(1f)

                    // Dashed Gridlines
                    val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                    listOf(0f, 0.5f, 1f).forEach { frac ->
                        val gy = chartH * frac
                        drawLine(
                            color = colors.goldPale.copy(alpha = 0.14f),
                            start = Offset(leftPad, gy),
                            end = Offset(w, gy),
                            strokeWidth = 1f,
                            pathEffect = dash
                        )
                    }

                    if (history.size >= 2) {
                        val stepX = chartW / (history.size - 1).toFloat()

                        fun drawSeries(extractor: (EngagementPoint) -> Int, lineColor: Color, fillAlpha: Float) {
                            val linePath = Path()
                            val areaPath = Path()

                            history.forEachIndexed { idx, pt ->
                                val x = leftPad + idx * stepX
                                val ratio = (extractor(pt).toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
                                val y = chartH - (ratio * (chartH - 6f * density))
                                if (idx == 0) {
                                    linePath.moveTo(x, y)
                                    areaPath.moveTo(x, chartH)
                                    areaPath.lineTo(x, y)
                                } else {
                                    val prevX = leftPad + (idx - 1) * stepX
                                    val prevRatio = (extractor(history[idx - 1]).toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
                                    val prevY = chartH - (prevRatio * (chartH - 6f * density))
                                    val ctrlX = (prevX + x) / 2f
                                    linePath.cubicTo(ctrlX, prevY, ctrlX, y, x, y)
                                    areaPath.cubicTo(ctrlX, prevY, ctrlX, y, x, y)
                                }
                                if (idx == history.lastIndex) {
                                    areaPath.lineTo(x, chartH)
                                    areaPath.close()
                                }
                            }

                            drawPath(
                                path = areaPath,
                                brush = Brush.verticalGradient(
                                    colors = listOf(lineColor.copy(alpha = fillAlpha), Color.Transparent),
                                    startY = 0f,
                                    endY = chartH
                                )
                            )
                            drawPath(
                                path = linePath,
                                color = lineColor,
                                style = Stroke(
                                    width = 2.4f * density,
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                        }

                        drawSeries({ it.followsAndShares }, colors.liveEmerald, 0.16f)
                        drawSeries({ it.comments }, colors.commentSky, 0.22f)
                        drawSeries({ it.gifts }, colors.giftRose, 0.18f)
                    }
                }

                Text(
                    text = maxVal.toString(),
                    fontFamily = MonoFontFamily,
                    fontSize = 10.sp,
                    color = colors.goldPale.copy(alpha = 0.65f),
                    modifier = Modifier.align(Alignment.TopStart)
                )
            }

            if (history.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = history.first().bucketLabel,
                        fontFamily = MonoFontFamily,
                        fontSize = 10.sp,
                        color = colors.goldPale.copy(alpha = 0.55f)
                    )
                    Text(
                        text = history.last().bucketLabel,
                        fontFamily = MonoFontFamily,
                        fontSize = 10.sp,
                        color = colors.goldPale.copy(alpha = 0.55f)
                    )
                }
            }
        }
    }
}

private fun rememberMaxVelocity(history: List<EngagementPoint>): Int {
    val peak = history.maxOfOrNull { maxOf(it.comments, it.followsAndShares, it.gifts) } ?: 0
    return maxOf(5, peak)
}

@Composable
private fun LegendDot(label: String, color: Color) {
    val colors = LocalDhammaColors.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            color = colors.goldPale.copy(alpha = 0.8f)
        )
    }
}

@Composable
private fun InteractionBreakdownCard(
    comments: Int,
    followsAndShares: Int,
    gifts: Int,
    likes: Int
) {
    val colors = LocalDhammaColors.current
    val total = maxOf(1, comments + followsAndShares + gifts + likes)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = colors.teakPanel.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, colors.goldRadiant.copy(alpha = 0.32f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.chart_breakdown_title),
                style = MaterialTheme.typography.titleMedium,
                color = colors.goldLight
            )

            BreakdownBarRow("Comments & Sadhu", comments, total, colors.commentSky)
            BreakdownBarRow("Follows & Shares", followsAndShares, total, colors.liveEmerald)
            BreakdownBarRow("Gift Offerings", gifts, total, colors.giftRose)
            BreakdownBarRow("Likes", likes, total, colors.lotusPink)
        }
    }
}

@Composable
private fun BreakdownBarRow(
    label: String,
    count: Int,
    total: Int,
    accent: Color
) {
    val colors = LocalDhammaColors.current
    val fraction = (count.toFloat() / total.toFloat()).coerceIn(0f, 1f)

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.goldPale
            )
            Text(
                text = "$count (${(fraction * 100).toInt()}%)",
                fontFamily = MonoFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = accent
            )
        }
        LinearProgressIndicator(
            progress = { fraction },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape),
            color = accent,
            trackColor = colors.teakDeepest
        )
    }
}

@Composable
private fun ContributorRowCard(
    rank: Int,
    contributor: ContributorStats
) {
    val colors = LocalDhammaColors.current
    val rankColor = when (rank) {
        1 -> colors.goldLight
        2 -> colors.commentSky
        3 -> colors.lotusPink
        else -> colors.goldPale.copy(alpha = 0.65f)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("contributor_row_$rank"),
        shape = RoundedCornerShape(16.dp),
        color = colors.teakPanel.copy(alpha = 0.9f),
        border = BorderStroke(
            width = if (contributor.isVip) 1.3.dp else 1.dp,
            color = if (contributor.isVip) colors.goldRadiant.copy(alpha = 0.55f) else colors.goldRadiant.copy(alpha = 0.2f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "#$rank",
                fontFamily = MonoFontFamily,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = rankColor,
                modifier = Modifier.width(34.dp)
            )

            AvatarProfileCircle(
                name = contributor.name,
                avatarUrl = contributor.avatarUrl,
                isVip = contributor.isVip,
                sizeDp = 38
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = contributor.name,
                        fontFamily = MyanmarFontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.yawgiCream,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (contributor.isVip) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "👑 VIP", fontSize = 11.sp, color = colors.goldLight)
                    }
                }
                Text(
                    text = "${contributor.comments} chats • ${contributor.diamondTotal} 💎 • ${contributor.likes} ❤️",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.goldPale.copy(alpha = 0.72f)
                )
            }

            Surface(
                shape = CircleShape,
                color = colors.goldRadiant.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, colors.goldRadiant.copy(alpha = 0.4f))
            ) {
                Text(
                    text = "${contributor.engagementScore} pts",
                    fontFamily = MonoFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.goldLight,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}
