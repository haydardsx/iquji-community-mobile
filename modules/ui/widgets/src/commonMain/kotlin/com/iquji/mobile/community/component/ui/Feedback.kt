package com.iquji.mobile.community.component.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.dismiss
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.iquji.mobile.community.component.core.CoreCollapsible
import com.iquji.mobile.community.component.core.CoreDialog
import com.iquji.mobile.community.component.core.MotionDefaults
import com.iquji.mobile.community.component.core.coreClickable
import com.iquji.mobile.community.component.core.fractionToPercent
import com.iquji.mobile.community.component.glass.GlassDefaults
import com.iquji.mobile.community.component.glass.GlassSurface
import com.iquji.mobile.community.component.glass.softShadow
import com.iquji.mobile.community.component.glass.surfaceFinish

/** 纯 Compose Canvas 驱动的极简旋转弧形加载器（无 Material 依赖）。 */
@Composable
public fun IqujiCircularSpinner(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    strokeWidth: Dp = 2.2.dp,
    color: Color = IqujiThemeTokens.colors.ink,
    trackColor: Color = IqujiThemeTokens.colors.hairline,
) {
    val startAngle = if (IqujiThemeTokens.config.reducedMotion) 0f else {
        rememberInfiniteTransition(label = "iqujiSpinner").animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 880, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "spinnerRotation",
        ).value
    }
    Canvas(modifier = modifier.size(size)) {
        val strokePx = strokeWidth.toPx()
        drawCircle(color = trackColor, style = Stroke(width = strokePx))
        drawArc(
            color = color,
            startAngle = startAngle - 90f,
            sweepAngle = 108f,
            useCenter = false,
            style = Stroke(width = strokePx, cap = StrokeCap.Round),
        )
    }
}

/** 支持平滑进度动画与圆角极简轨道的进度指示器。 */
@Composable
public fun IqujiProgressIndicator(
    modifier: Modifier = Modifier,
    progress: Float? = null,
    label: String? = null,
) {
    require(progress == null || progress.isFinite())
    val tokens = IqujiThemeTokens.colors
    val bounded = progress?.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = bounded ?: 0f,
        animationSpec = MotionDefaults.controlTween(),
        label = "progressFill",
    )
    Column(
        modifier = modifier.semantics {
            if (bounded != null) {
                stateDescription = listOfNotNull(label, "${fractionToPercent(bounded)}%").joinToString(" ")
                progressBarRangeInfo = ProgressBarRangeInfo(bounded, 0f..1f)
            } else {
                if (label != null) stateDescription = label
                progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
            }
        },
        verticalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.small),
    ) {
        if (label != null) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                IqujiText(label, style = IqujiThemeTokens.typography.bodySmall, color = tokens.muted)
                if (bounded != null) {
                    IqujiText(
                        "${fractionToPercent(bounded)}%",
                        style = IqujiThemeTokens.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                        color = tokens.ink,
                    )
                }
            }
        }
        if (bounded == null) {
            IqujiCircularSpinner(size = 24.dp, strokeWidth = 2.2.dp, color = tokens.ink, trackColor = tokens.hairline)
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(tokens.controlTint, CircleShape),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(tokens.accent, CircleShape),
                )
            }
        }
    }
}

/**
 * 全视口窗口级磨砂加载浮层：
 * 通过 [CoreDialog] 挂载在根窗口层，从任意深层或可滚动容器内触发均完整遮盖顶栏与底栏并联动景深模糊。
 */
@Composable
public fun IqujiProgressOverlay(
    modifier: Modifier = Modifier,
    progress: Float? = null,
    onDismissRequest: (() -> Unit)? = null,
    cancelLabel: String? = null,
    label: (@Composable () -> Unit)? = null,
) {
    require(progress == null || progress.isFinite())
    val tokens = IqujiThemeTokens.colors
    val bounded = progress?.coerceIn(0f, 1f)
    val overlayShape = IqujiThemeTokens.shapes.overlay

    CoreDialog(
        onDismissRequest = { onDismissRequest?.invoke() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = onDismissRequest != null,
            dismissOnClickOutside = onDismissRequest != null,
        ),
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(tokens.scrim)
                .pointerInput(onDismissRequest) {
                    detectTapGestures { onDismissRequest?.invoke() }
                }
                .semantics {
                    if (onDismissRequest != null) {
                        dismiss {
                            onDismissRequest()
                            true
                        }
                    }
                    if (bounded == null) progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
                },
            contentAlignment = Alignment.Center,
        ) {
            GlassSurface(
                modifier = Modifier
                    .widthIn(min = 216.dp, max = 304.dp)
                    .padding(horizontal = 24.dp)
                    .pointerInput(Unit) { detectTapGestures {} },
                style = GlassDefaults.overlay(shape = overlayShape),
            ) {
                Column(
                    modifier = Modifier.padding(IqujiThemeTokens.spacing.extraLarge),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.medium),
                ) {
                    IqujiCircularSpinner(size = 28.dp, strokeWidth = 2.4.dp, color = tokens.ink, trackColor = tokens.hairline)
                    if (bounded != null) {
                        IqujiProgressIndicator(progress = bounded, modifier = Modifier.fillMaxWidth())
                    }
                    label?.let { slot ->
                        CompositionLocalProvider(
                            IqujiLocalContentColor provides tokens.ink,
                            IqujiLocalTextStyle provides IqujiThemeTokens.typography.bodyMedium,
                        ) {
                            slot()
                        }
                    }
                    if (onDismissRequest != null && !cancelLabel.isNullOrBlank()) {
                        IqujiButton(
                            onClick = onDismissRequest,
                            style = IqujiButtonStyle.Secondary,
                        ) {
                            IqujiText(cancelLabel)
                        }
                    }
                }
            }
        }
    }
}

/** 带平滑展开/折叠动效与旋转箭头的极简手风琴面板。 */
@Composable
public fun IqujiAccordion(
    title: String,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    shape: androidx.compose.ui.graphics.Shape = IqujiThemeTokens.shapes.panel,
    content: @Composable () -> Unit,
) {
    val tokens = IqujiThemeTokens.colors
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = MotionDefaults.controlTween(),
        label = "accordionArrow",
    )
    val interactions = remember { MutableInteractionSource() }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(tokens.surface, shape)
            .surfaceFinish()
            .border(IqujiThemeTokens.style.strokeWidth, tokens.hairline, shape),
    ) {
        CoreCollapsible(
            expanded = expanded,
            header = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics {
                            if (expanded) {
                                collapse {
                                    onExpandedChange(false)
                                    true
                                }
                            } else {
                                expand {
                                    onExpandedChange(true)
                                    true
                                }
                            }
                        }
                        .coreClickable(
                            interactionSource = interactions,
                            role = Role.Button,
                            onClick = { onExpandedChange(!expanded) },
                        )
                        .heightIn(min = IqujiThemeTokens.style.minimumTouchTarget)
                        .padding(horizontal = IqujiThemeTokens.spacing.large, vertical = IqujiThemeTokens.spacing.medium),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IqujiText(
                        text = title,
                        style = IqujiThemeTokens.typography.titleSmall,
                        color = tokens.ink,
                        modifier = Modifier.weight(1f),
                    )
                    IqujiArrowIcon(
                        color = tokens.muted,
                        modifier = Modifier.graphicsLayer { rotationZ = rotation },
                    )
                }
            },
        ) {
            Column(Modifier.fillMaxWidth()) {
                IqujiDivider()
                Box(Modifier.padding(16.dp)) {
                    content()
                }
            }
        }
    }
}

/** 极简圆形头像容器，配合柔光边框与轻投影，支持可选描边宽度与颜色。 */
@Composable
public fun IqujiAvatar(
    painter: Painter,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    borderSize: Dp = 0.dp,
    borderColor: Color = Color.Unspecified,
) {
    val tokens = IqujiThemeTokens.colors
    val resolvedBorderColor = if (borderSize > 0.dp && borderColor != Color.Unspecified) borderColor else tokens.hairline
    val strokeWidth = if (borderSize > 0.dp) borderSize else IqujiThemeTokens.style.strokeWidth
    Image(
        painter = painter,
        contentDescription = contentDescription,
        modifier = modifier
            .softShadow(IqujiShadowLevel.Subtle, CircleShape)
            .border(strokeWidth, resolvedBorderColor, CircleShape)
            .padding(borderSize)
            .clip(CircleShape),
        contentScale = ContentScale.Crop,
    )
}

@Composable
internal fun IqujiArrowIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(16.dp)) {
        val path = Path().apply {
            moveTo(size.width * 0.25f, size.height * 0.38f)
            lineTo(size.width * 0.50f, size.height * 0.64f)
            lineTo(size.width * 0.75f, size.height * 0.38f)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

@Composable
internal fun IqujiCheckMarkIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(15.dp)) {
        val path = Path().apply {
            moveTo(size.width * 0.20f, size.height * 0.54f)
            lineTo(size.width * 0.42f, size.height * 0.76f)
            lineTo(size.width * 0.82f, size.height * 0.28f)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}
