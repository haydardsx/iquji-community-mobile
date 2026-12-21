package com.iquji.mobile.community.component.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.iquji.mobile.community.component.core.MotionDefaults
import com.iquji.mobile.community.component.core.coreClickable
import com.iquji.mobile.community.component.glass.GlassDefaults
import com.iquji.mobile.community.component.glass.GlassSurface
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * 极简骨架占位块（SkeletonBlock）：通过柔和低饱和微光流扫表达内容加载中状态。
 */
@Composable
public fun IqujiSkeletonBlock(
    modifier: Modifier = Modifier,
    shape: Shape = IqujiThemeTokens.shapes.small,
) {
    val tokens = IqujiThemeTokens.colors
    if (IqujiThemeTokens.config.reducedMotion) {
        Box(modifier.background(tokens.controlFill, shape))
        return
    }
    val transition = rememberInfiniteTransition(label = "skeletonShimmer")
    val progress by transition.animateFloat(
        initialValue = -1f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "skeletonSweep",
    )
    val base = tokens.controlFill
    val highlight = tokens.surface
    val brush = Brush.linearGradient(
        colors = listOf(base, highlight, base),
        start = Offset(progress * 260f, 0f),
        end = Offset((progress + 0.7f) * 260f, 120f),
    )

    Box(
        modifier = modifier
            .clip(shape)
            .background(brush, shape),
    )
}

/** 极简骨架文本行占位条。 */
@Composable
public fun IqujiSkeletonLine(
    modifier: Modifier = Modifier,
    widthFraction: Float = 1f,
    height: Dp = 14.dp,
) {
    IqujiSkeletonBlock(
        modifier = modifier
            .fillMaxWidth(widthFraction.coerceIn(0.05f, 1f))
            .height(height),
        shape = IqujiThemeTokens.shapes.pill,
    )
}

/** 极简骨架列表行组合预设，还原头像与多行正文排布。 */
@Composable
public fun IqujiSkeletonListItem(
    modifier: Modifier = Modifier,
    showAvatar: Boolean = true,
    lines: Int = 2,
) {
    val tokens = IqujiThemeTokens.colors
    val cardShape = IqujiThemeTokens.shapes.control
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(tokens.surface, cardShape)
            .border(IqujiThemeTokens.style.strokeWidth, tokens.hairline, cardShape)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (showAvatar) {
            IqujiSkeletonBlock(
                modifier = Modifier.size(40.dp),
                shape = CircleShape,
            )
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            IqujiSkeletonLine(widthFraction = 0.56f, height = 14.dp)
            if (lines >= 2) {
                IqujiSkeletonLine(widthFraction = 0.88f, height = 12.dp)
            }
            if (lines >= 3) {
                IqujiSkeletonLine(widthFraction = 0.42f, height = 12.dp)
            }
        }
    }
}

/**
 * 极简下拉刷新容器（PullToRefresh）：
 * 利用 `NestedScrollConnection` 捕获越界下拉距离并配合悬浮毛玻璃胶囊反馈拉动/刷新态。
 */
@Composable
public fun IqujiPullToRefresh(
    refreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    threshold: Dp = 68.dp,
    idleLabel: String = "下拉刷新",
    releaseLabel: String = "释放立即刷新",
    refreshingLabel: String = "正在刷新",
    content: @Composable BoxScope.() -> Unit,
) {
    val tokens = IqujiThemeTokens.colors
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val thresholdPx = with(density) { threshold.toPx() }.coerceAtLeast(1f)
    val maxPullPx = thresholdPx * 1.45f
    val pullOffsetPx = remember { Animatable(0f) }
    val latestRefreshing by rememberUpdatedState(refreshing)
    val latestOnRefresh by rememberUpdatedState(onRefresh)
    val snappySpring = MotionDefaults.snappySpring<Float>()

    LaunchedEffect(refreshing, thresholdPx) {
        if (refreshing) {
            pullOffsetPx.animateTo(thresholdPx * 0.78f, snappySpring)
        } else {
            pullOffsetPx.animateTo(0f, snappySpring)
        }
    }

    val nestedScrollConnection = remember(thresholdPx, maxPullPx, snappySpring) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (latestRefreshing || source != NestedScrollSource.UserInput) return Offset.Zero
                if (available.y < 0f && pullOffsetPx.value > 0f) {
                    val consumedY = maxOf(available.y, -pullOffsetPx.value)
                    val next = (pullOffsetPx.value + consumedY).coerceAtLeast(0f)
                    scope.launch { pullOffsetPx.snapTo(next) }
                    return Offset(0f, consumedY)
                }
                return Offset.Zero
            }

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (latestRefreshing || source != NestedScrollSource.UserInput) return Offset.Zero
                if (available.y > 0f) {
                    val damped = available.y * 0.52f
                    val next = (pullOffsetPx.value + damped).coerceIn(0f, maxPullPx)
                    val delta = next - pullOffsetPx.value
                    scope.launch { pullOffsetPx.snapTo(next) }
                    return Offset(0f, delta / 0.52f)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (!latestRefreshing && pullOffsetPx.value > 0f) {
                    if (pullOffsetPx.value >= thresholdPx) {
                        pullOffsetPx.animateTo(thresholdPx * 0.78f, snappySpring)
                        latestOnRefresh()
                    } else {
                        pullOffsetPx.animateTo(0f, snappySpring)
                    }
                }
                return Velocity.Zero
            }
        }
    }

    val progress = (pullOffsetPx.value / thresholdPx).coerceIn(0f, 1f)
    val label = when {
        refreshing -> refreshingLabel
        progress >= 1f -> releaseLabel
        else -> idleLabel
    }

    Box(modifier = modifier.nestedScroll(nestedScrollConnection)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(0, pullOffsetPx.value.roundToInt()) },
            content = content,
        )

        if (refreshing || pullOffsetPx.value > 2f) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 10.dp),
            ) {
                GlassSurface(
                    style = GlassDefaults.floatingBar(
                        shape = IqujiThemeTokens.shapes.pill,
                        tintColor = tokens.glassOverlay,
                        shadowLevel = IqujiShadowLevel.Raised,
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        IqujiCircularSpinner(size = 16.dp, color = if (refreshing || progress >= 1f) tokens.accent else tokens.muted)
                        IqujiText(
                            text = label,
                            style = IqujiThemeTokens.typography.labelMedium,
                            color = tokens.ink,
                        )
                    }
                }
            }
        }
    }
}

/**
 * 极简通告栏（NoticeBar）：用于在页面顶部以克制低饱和底色与细描边提示重要状态或引导动作。
 */
@Composable
public fun IqujiNoticeBar(
    message: String,
    modifier: Modifier = Modifier,
    tone: IqujiStatusTone = IqujiStatusTone.Info,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    dismissible: Boolean = false,
    onDismiss: (() -> Unit)? = null,
) {
    val colors = statusColors(tone)
    val shape = IqujiThemeTokens.shapes.control
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.container, shape)
            .border(IqujiThemeTokens.style.strokeWidth, colors.border, shape)
            .semantics { liveRegion = LiveRegionMode.Polite }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(colors.indicator, CircleShape),
        )
        IqujiText(
            text = message,
            style = IqujiThemeTokens.typography.bodySmall,
            color = colors.content,
            modifier = Modifier.weight(1f),
        )
        if (!actionLabel.isNullOrBlank() && onActionClick != null) {
            IqujiButton(
                onClick = onActionClick,
                style = IqujiButtonStyle.Text,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 3.dp),
            ) {
                IqujiText(actionLabel, color = colors.content)
            }
        }
        if (dismissible && onDismiss != null) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(colors.content.copy(alpha = 0.12f), CircleShape)
                    .coreClickable(
                        interactionSource = remember { MutableInteractionSource() },
                        enabled = true,
                        role = Role.Button,
                        onClick = onDismiss,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                IqujiText("×", style = IqujiThemeTokens.typography.labelSmall, color = colors.content)
            }
        }
    }
}
