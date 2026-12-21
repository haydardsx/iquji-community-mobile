package com.iquji.mobile.community.component.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.iquji.mobile.community.component.core.MotionDefaults
import com.iquji.mobile.community.component.core.clampSwipeRevealOffset
import com.iquji.mobile.community.component.core.coreClickable
import com.iquji.mobile.community.component.core.pressScale
import com.iquji.mobile.community.component.core.resolveSwipeRevealTarget
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import com.iquji.mobile.community.component.glass.surfaceFinish
import com.iquji.mobile.community.component.theme.contrastingContentColor

/**
 * 极简标准列表条目（ListItem）：
 * 面向信息流、账户菜单或文件记录场景，包含前置插槽、主副文本、右侧元信息与可选右向箭头。
 */
@Composable
public fun IqujiListItem(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    meta: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    showChevron: Boolean = false,
    enabled: Boolean = true,
    shape: Shape = IqujiThemeTokens.shapes.control,
    onClick: (() -> Unit)? = null,
) {
    val tokens = IqujiThemeTokens.colors
    val interactions = remember { MutableInteractionSource() }
    val clickableModifier = if (onClick != null) {
        Modifier
            .pressScale(interactions, enabled, targetScale = 0.985f)
            .coreClickable(interactions, enabled = enabled, role = Role.Button, onClick = onClick)
    } else {
        Modifier
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(tokens.surface, shape)
            .surfaceFinish()
            .border(IqujiThemeTokens.style.strokeWidth, tokens.hairline, shape)
            .then(clickableModifier)
            .heightIn(min = maxOf(48.dp, 56.dp * IqujiThemeTokens.config.spacingPreset.factor))
            .padding(horizontal = IqujiThemeTokens.spacing.large, vertical = IqujiThemeTokens.spacing.medium),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.medium),
    ) {
        leading?.let { Box(contentAlignment = Alignment.Center) { it() } }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            IqujiText(
                text = title,
                style = IqujiThemeTokens.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = if (enabled) tokens.ink else tokens.disabledInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            subtitle?.takeIf { it.isNotBlank() }?.let { sub ->
                IqujiText(
                    text = sub,
                    style = IqujiThemeTokens.typography.bodySmall,
                    color = if (enabled) tokens.muted else tokens.disabledInk,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        meta?.takeIf { it.isNotBlank() }?.let { m ->
            IqujiText(
                text = m,
                style = IqujiThemeTokens.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                color = if (enabled) tokens.subtle else tokens.disabledInk,
            )
        }
        trailing?.invoke()
        if (showChevron) {
            IqujiChevronRightIcon(color = tokens.subtle)
        }
    }
}

/**
 * 极简键值对信息行（KeyValueRow）：适用于详情页字段展示、订单回执或环境摘要。
 */
@Composable
public fun IqujiKeyValueRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    copyable: Boolean = false,
    valueColor: Color = Color.Unspecified,
    trailing: (@Composable () -> Unit)? = null,
) {
    val tokens = IqujiThemeTokens.colors
    val resolvedValueColor = if (valueColor == Color.Unspecified) tokens.ink else valueColor
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = IqujiThemeTokens.spacing.small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.medium),
    ) {
        IqujiText(
            text = label,
            style = IqujiThemeTokens.typography.bodyMedium,
            color = tokens.muted,
            modifier = Modifier.weight(0.42f),
        )
        Box(modifier = Modifier.weight(0.58f), contentAlignment = Alignment.CenterEnd) {
            if (copyable) {
                SelectionContainer {
                    IqujiText(
                        text = value,
                        style = IqujiThemeTokens.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium,
                            fontFeatureSettings = "tnum",
                        ),
                        color = resolvedValueColor,
                        textAlign = TextAlign.End,
                    )
                }
            } else {
                IqujiText(
                    text = value,
                    style = IqujiThemeTokens.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium,
                        fontFeatureSettings = "tnum",
                    ),
                    color = resolvedValueColor,
                    textAlign = TextAlign.End,
                )
            }
        }
        trailing?.invoke()
    }
}

/** 左滑菜单条目动作描述。 */
public data class IqujiSwipeAction(
    val key: String,
    val label: String,
    val destructive: Boolean = false,
    val onClick: () -> Unit,
)

/**
 * 极简左滑操作行（SwipeActionRow）：
 * 基于 `:core` 手势阻尼边界计算与弹性归位动画，向左轻扫滑出操作区并在点击动作后平滑收起。
 */
@Composable
public fun IqujiSwipeActionRow(
    actions: List<IqujiSwipeAction>,
    modifier: Modifier = Modifier,
    actionWidth: Dp = 74.dp,
    shape: Shape = IqujiThemeTokens.shapes.control,
    content: @Composable () -> Unit,
) {
    val tokens = IqujiThemeTokens.colors
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val revealWidthPx = with(density) { (actionWidth * actions.size).toPx() }.coerceAtLeast(1f)
    val offsetX = remember(actions.size, actionWidth) { Animatable(0f) }
    val snappySpring = MotionDefaults.snappySpring<Float>()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape),
    ) {
        if (actions.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .matchParentSize()
                    .background(tokens.controlFill, shape),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                actions.forEach { action ->
                    val bg = if (action.destructive) tokens.critical else tokens.ink
                    val fg = contrastingContentColor(bg)
                    Box(
                        modifier = Modifier
                            .width(actionWidth)
                            .fillMaxHeight()
                            .background(bg)
                            .coreClickable(
                                interactionSource = remember { MutableInteractionSource() },
                                enabled = true,
                                role = Role.Button,
                            ) {
                                scope.launch {
                                    offsetX.animateTo(0f, snappySpring)
                                }
                                action.onClick()
                            }
                            .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        IqujiText(
                            text = action.label,
                            style = IqujiThemeTokens.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = fg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .pointerInput(actions.size, revealWidthPx) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            val next = clampSwipeRevealOffset(offsetX.value + dragAmount, revealWidthPx)
                            scope.launch {
                                offsetX.snapTo(next)
                            }
                        },
                        onDragEnd = {
                            val target = resolveSwipeRevealTarget(offsetX.value, revealWidthPx)
                            scope.launch {
                                offsetX.animateTo(target, snappySpring)
                            }
                        },
                        onDragCancel = {
                            scope.launch {
                                offsetX.animateTo(0f, snappySpring)
                            }
                        },
                    )
                },
        ) {
            content()
        }
    }
}

@Composable
internal fun IqujiChevronRightIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(16.dp)) {
        val path = Path().apply {
            moveTo(size.width * 0.38f, size.height * 0.25f)
            lineTo(size.width * 0.66f, size.height * 0.50f)
            lineTo(size.width * 0.38f, size.height * 0.75f)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}
