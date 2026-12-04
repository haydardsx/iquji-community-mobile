package com.iquji.mobile.community.component.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.iquji.mobile.community.component.core.MotionDefaults

/** 重叠头像组单条数据模型。 */
public data class IqujiAvatarItem(
    val key: String,
    val painter: Painter,
    val contentDescription: String?,
)

/**
 * 极简堆叠头像组（AvatarGroup）：
 * 通过克制重叠距离与画布同色外描边隔离头像，超出 [maxVisible] 自动收敛为 `+N` 尾标。
 */
@Composable
public fun IqujiAvatarGroup(
    avatars: List<IqujiAvatarItem>,
    modifier: Modifier = Modifier,
    maxVisible: Int = 4,
    size: Dp = 34.dp,
    overlap: Dp = 10.dp,
) {
    if (avatars.isEmpty()) return
    val tokens = IqujiThemeTokens.colors
    val visible = avatars.take(maxVisible.coerceAtLeast(1))
    val overflow = (avatars.size - visible.size).coerceAtLeast(0)
    val step = (size - overlap).coerceAtLeast(size * 0.45f)
    val totalSlots = visible.size + if (overflow > 0) 1 else 0
    val totalWidth = size + step * (totalSlots - 1).coerceAtLeast(0)

    Box(
        modifier = modifier
            .width(totalWidth)
            .height(size),
        contentAlignment = Alignment.CenterStart,
    ) {
        visible.forEachIndexed { index, item ->
            key(item.key) {
                Box(
                    modifier = Modifier
                        .offset(x = step * index)
                        .zIndex((visible.size - index).toFloat()),
                ) {
                    IqujiAvatar(
                        painter = item.painter,
                        contentDescription = item.contentDescription,
                        modifier = Modifier.size(size),
                        borderSize = 2.dp,
                        borderColor = tokens.canvas,
                    )
                }
            }
        }
        if (overflow > 0) {
            Box(
                modifier = Modifier
                    .offset(x = step * visible.size)
                    .size(size)
                    .clip(CircleShape)
                    .background(tokens.controlPressed, CircleShape)
                    .border(2.dp, tokens.canvas, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                IqujiText(
                    text = "+$overflow",
                    style = IqujiThemeTokens.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = tokens.ink,
                )
            }
        }
    }
}

/**
 * 极简指标统计卡（StatCard）：
 * 将大号等宽 KPI 数值、增减趋势胶囊（[IqujiTag]）及矢量平滑趋势折线图融合到轻玻璃/极简卡片中。
 */
@Composable
public fun IqujiStatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    delta: String? = null,
    tone: IqujiStatusTone = IqujiStatusTone.Neutral,
    sparkline: List<Float> = emptyList(),
    glass: Boolean = IqujiThemeTokens.config.surfaceStyle == IqujiSurfaceStyle.Frosted,
    shape: Shape = IqujiThemeTokens.shapes.panel,
) {
    val tokens = IqujiThemeTokens.colors
    val lineColor = when (tone) {
        IqujiStatusTone.Neutral -> tokens.accent
        else -> statusColors(tone).indicator
    }

    IqujiCard(
        modifier = modifier.fillMaxWidth(),
        glass = glass,
        shape = shape,
        contentPadding = PaddingValues(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IqujiText(
                text = title,
                style = IqujiThemeTokens.typography.labelLarge,
                color = tokens.muted,
            )
            delta?.takeIf { it.isNotBlank() }?.let { badgeText ->
                IqujiTag(text = badgeText, tone = tone, style = IqujiTagStyle.Soft)
            }
        }

        IqujiText(
            text = value,
            style = IqujiThemeTokens.typography.headlineSmall.copy(
                fontFeatureSettings = "tnum",
                fontWeight = FontWeight.SemiBold,
            ),
            color = tokens.ink,
        )

        if (sparkline.size >= 2) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp),
            ) {
                val minVal = sparkline.minOrNull() ?: 0f
                val maxVal = sparkline.maxOrNull() ?: 0f
                val span = (maxVal - minVal).takeIf { it > 1e-4f } ?: 1f
                val stepX = size.width / (sparkline.size - 1).coerceAtLeast(1)
                val topPad = 4.dp.toPx()
                val usableHeight = (size.height - topPad * 2f).coerceAtLeast(4f)

                val linePath = Path()
                val fillPath = Path()
                sparkline.forEachIndexed { idx, raw ->
                    val normalized = (raw - minVal) / span
                    val x = idx * stepX
                    val y = size.height - topPad - normalized * usableHeight
                    if (idx == 0) {
                        linePath.moveTo(x, y)
                        fillPath.moveTo(x, size.height)
                        fillPath.lineTo(x, y)
                    } else {
                        linePath.lineTo(x, y)
                        fillPath.lineTo(x, y)
                    }
                }
                fillPath.lineTo(size.width, size.height)
                fillPath.close()

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(lineColor.copy(alpha = 0.22f), Color.Transparent),
                    ),
                )
                drawPath(
                    path = linePath,
                    color = lineColor,
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
            }
        }
    }
}

/**
 * 极简分页指示器（PagerIndicator）：当前页自动舒展为品牌高亮胶囊，其余页保持低对比圆点。
 */
@Composable
public fun IqujiPagerIndicator(
    pageCount: Int,
    currentPage: Int,
    modifier: Modifier = Modifier,
) {
    if (pageCount <= 0) return
    val tokens = IqujiThemeTokens.colors
    Row(
        modifier = modifier.semantics { stateDescription = "${currentPage + 1}/$pageCount" },
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (page in 0 until pageCount) {
            val active = page == currentPage
            val width by animateDpAsState(
                targetValue = if (active) 20.dp else 6.dp,
                animationSpec = MotionDefaults.snappySpring(),
                label = "pagerDotWidth",
            )
            val color by animateColorAsState(
                targetValue = if (active) tokens.accent else tokens.hairlineStrong,
                animationSpec = MotionDefaults.controlTween(),
                label = "pagerDotColor",
            )
            Box(
                modifier = Modifier
                    .width(width)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(color, CircleShape),
            )
        }
    }
}

/**
 * 极简横滑轮播容器（Carousel）：基于 `HorizontalPager` 承载卡片流并在底部集中呈现胶囊指示点。
 */
@Composable
public fun IqujiCarousel(
    pageCount: Int,
    modifier: Modifier = Modifier,
    height: Dp = 172.dp,
    pageSpacing: Dp = 12.dp,
    showIndicator: Boolean = true,
    pageContent: @Composable (page: Int) -> Unit,
) {
    if (pageCount <= 0) return
    val pagerState = rememberPagerState(pageCount = { pageCount })
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth().height(height),
            pageSpacing = pageSpacing,
        ) { page ->
            Box(modifier = Modifier.fillMaxSize()) {
                pageContent(page)
            }
        }
        if (showIndicator && pageCount > 1) {
            IqujiPagerIndicator(
                pageCount = pageCount,
                currentPage = pagerState.currentPage,
            )
        }
    }
}
