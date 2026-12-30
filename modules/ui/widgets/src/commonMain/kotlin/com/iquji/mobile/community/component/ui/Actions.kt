package com.iquji.mobile.community.component.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.unit.dp
import com.iquji.mobile.community.component.core.MotionDefaults
import com.iquji.mobile.community.component.core.coreClickable
import com.iquji.mobile.community.component.core.pressScale
import com.iquji.mobile.community.component.glass.GlassDefaults
import com.iquji.mobile.community.component.glass.GlassSurface
import com.iquji.mobile.community.component.glass.softShadow
import com.iquji.mobile.community.component.glass.surfaceFinish
import com.iquji.mobile.community.component.theme.contrastingContentColor

/** 按钮预设视觉层级。 */
public enum class IqujiButtonStyle { Primary, Secondary, Text }

/** 按钮在常规、按压及禁用态下的容器、前景与边框配色集合。 */
@Immutable
public data class IqujiButtonColors(
    val containerColor: Color,
    val pressedContainerColor: Color,
    val contentColor: Color,
    val borderColor: Color = Color.Transparent,
    val pressedBorderColor: Color = borderColor,
    val disabledContainerColor: Color = Color.Unspecified,
    val disabledContentColor: Color = Color.Unspecified,
    val disabledBorderColor: Color = Color.Transparent,
)

/** 按钮与图标按钮默认值工厂，统一提供浅/深双色中性表面与品牌主强调配色。 */
public object IqujiButtonDefaults {
    public val ContentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 10.dp)

    @Composable
    public fun colors(
        style: IqujiButtonStyle = IqujiButtonStyle.Primary,
        glass: Boolean = false,
    ): IqujiButtonColors {
        val tokens = IqujiThemeTokens.colors
        return when (style) {
            IqujiButtonStyle.Primary -> IqujiButtonColors(
                containerColor = tokens.actionPrimary,
                pressedContainerColor = tokens.actionPressed,
                contentColor = tokens.actionContent,
                disabledContainerColor = tokens.disabledFill,
                disabledContentColor = tokens.disabledInk,
            )
            IqujiButtonStyle.Secondary -> IqujiButtonColors(
                containerColor = if (glass) tokens.glassSurface else tokens.controlFill,
                pressedContainerColor = tokens.controlPressed,
                contentColor = tokens.ink,
                borderColor = tokens.hairlineStrong,
                pressedBorderColor = tokens.hairlineStrong,
                disabledContainerColor = tokens.disabledFill,
                disabledContentColor = tokens.disabledInk,
                disabledBorderColor = tokens.hairline,
            )
            IqujiButtonStyle.Text -> IqujiButtonColors(
                containerColor = Color.Transparent,
                pressedContainerColor = tokens.controlTint,
                contentColor = tokens.accent,
                disabledContainerColor = Color.Transparent,
                disabledContentColor = tokens.disabledInk,
            )
        }
    }
}

/**
 * 极简动作按钮：提供弹性按压缩放、平滑色态过渡、柔和投影与精细描边。
 */
@Composable
public fun IqujiButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: IqujiButtonStyle = IqujiButtonStyle.Primary,
    enabled: Boolean = true,
    glass: Boolean = false,
    shape: Shape = IqujiThemeTokens.shapes.control,
    colors: IqujiButtonColors = IqujiButtonDefaults.colors(style = style, glass = glass),
    contentPadding: PaddingValues = PaddingValues(
        horizontal = IqujiThemeTokens.spacing.large + 2.dp,
        vertical = IqujiThemeTokens.spacing.small + 2.dp,
    ),
    content: @Composable RowScope.() -> Unit,
) {
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()

    val targetContainer = when {
        !enabled -> colors.disabledContainerColor.takeOrElse { IqujiThemeTokens.colors.disabledFill }
        pressed -> colors.pressedContainerColor
        else -> colors.containerColor
    }
    val targetContent = if (enabled) colors.contentColor else colors.disabledContentColor.takeOrElse { IqujiThemeTokens.colors.disabledInk }
    val targetBorder = when {
        !enabled -> colors.disabledBorderColor
        pressed -> colors.pressedBorderColor
        else -> colors.borderColor
    }

    val container by animateColorAsState(targetContainer, MotionDefaults.controlTween(), label = "btnBg")
    val foreground by animateColorAsState(targetContent, MotionDefaults.controlTween(), label = "btnFg")
    val border by animateColorAsState(targetBorder, MotionDefaults.controlTween(), label = "btnBorder")

    val shadow = if (enabled && style == IqujiButtonStyle.Primary) IqujiShadowLevel.Subtle else IqujiShadowLevel.None
    Row(
        modifier = modifier
            .pressScale(interactions, enabled)
            .softShadow(shadow, shape)
            .clip(shape)
            .background(container, shape)
            .then(
                if (enabled && style != IqujiButtonStyle.Text) {
                    Modifier.surfaceFinish(solidAction = style == IqujiButtonStyle.Primary)
                } else Modifier,
            )
            .then(
                if (border != Color.Transparent) {
                    Modifier.border(IqujiThemeTokens.style.strokeWidth, border, shape)
                } else {
                    Modifier
                },
            )
            .coreClickable(interactions, enabled = enabled, role = Role.Button, onClick = onClick)
            .defaultMinSize(minWidth = IqujiThemeTokens.style.minimumTouchTarget, minHeight = IqujiThemeTokens.style.minimumTouchTarget)
            .padding(contentPadding),
        horizontalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.small, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(
            IqujiLocalContentColor provides foreground,
            IqujiLocalTextStyle provides IqujiThemeTokens.typography.labelLarge.copy(color = foreground),
        ) {
            content()
        }
    }
}

/**
 * 圆形极简图标按钮：图标内容仅作视觉展示，读屏语义只朗读 [label]。
 */
@Composable
public fun IqujiIconButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    glass: Boolean = false,
    shape: Shape = CircleShape,
    icon: @Composable () -> Unit,
) {
    val tokens = IqujiThemeTokens.colors
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()

    val targetBg = when {
        !enabled -> Color.Transparent
        pressed -> tokens.controlPressed
        glass -> tokens.glassSurface
        else -> tokens.controlTint
    }
    val targetFg = if (enabled) tokens.ink else tokens.disabledInk
    val bg by animateColorAsState(targetBg, MotionDefaults.controlTween(), label = "iconBtnBg")
    val fg by animateColorAsState(targetFg, MotionDefaults.controlTween(), label = "iconBtnFg")

    Box(
        modifier = modifier
            .semantics { contentDescription = label }
            .pressScale(interactions, enabled, targetScale = 0.92f)
            .size(IqujiThemeTokens.style.minimumTouchTarget)
            .clip(shape)
            .background(bg, shape)
            .then(
                if (glass) {
                    Modifier.border(IqujiThemeTokens.style.strokeWidth, tokens.hairline, shape)
                } else {
                    Modifier
                },
            )
            .coreClickable(interactions, enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(IqujiLocalContentColor provides fg) {
            Box(Modifier.clearAndSetSemantics {}) { icon() }
        }
    }
}

internal fun localizedLabel(chinese: String, english: String): String =
    if (Locale.current.language == "zh") chinese else english

/** 关闭图标只负责绘制，整个按钮提供名称和触控目标。 */
@Composable
internal fun CloseAction(label: String, color: Color, onClick: () -> Unit) {
    val interactions = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .semantics { contentDescription = label }
            .size(IqujiThemeTokens.style.minimumTouchTarget)
            .clip(CircleShape)
            .coreClickable(interactions, enabled = true, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(18.dp)) {
            val inset = size.minDimension * 0.2f
            val end = size.minDimension - inset
            val stroke = 1.8.dp.toPx()
            drawLine(color, Offset(inset, inset), Offset(end, end), stroke, StrokeCap.Round)
            drawLine(color, Offset(inset, end), Offset(end, inset), stroke, StrokeCap.Round)
        }
    }
}

/** 筛选胶囊通过勾选标记、背景和描边区分选中与按下。 */
@Composable
public fun IqujiFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = IqujiThemeTokens.shapes.pill,
) {
    val tokens = IqujiThemeTokens.colors
    val interactions = remember { MutableInteractionSource() }
    val bg by animateColorAsState(
        targetValue = when {
            !enabled -> tokens.disabledFill
            selected -> tokens.accentSoft
            else -> tokens.controlTint
        },
        animationSpec = MotionDefaults.controlTween(),
        label = "chipBg",
    )
    val border by animateColorAsState(
        targetValue = when {
            !enabled -> tokens.hairline
            selected -> tokens.accent
            else -> tokens.hairlineStrong
        },
        animationSpec = MotionDefaults.controlTween(),
        label = "chipBorder",
    )
    val fg by animateColorAsState(
        targetValue = when {
            !enabled -> tokens.disabledInk
            selected -> tokens.accent
            else -> tokens.muted
        },
        animationSpec = MotionDefaults.controlTween(),
        label = "chipFg",
    )

    Row(
        modifier = modifier
            .pressScale(interactions, enabled, targetScale = 0.95f)
            .clip(shape)
            .background(bg, shape)
            .border(IqujiThemeTokens.style.strokeWidth, border, shape)
            .semantics { toggleableState = ToggleableState(selected) }
            .coreClickable(interactions, enabled = enabled, role = Role.Checkbox, onClick = onClick)
            .heightIn(min = IqujiThemeTokens.style.minimumTouchTarget)
            .padding(horizontal = IqujiThemeTokens.spacing.medium, vertical = IqujiThemeTokens.spacing.small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.extraSmall, Alignment.CenterHorizontally),
    ) {
        if (selected) IqujiCheckMarkIcon(color = fg)
        IqujiText(
            text = label,
            style = IqujiThemeTokens.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            ),
            color = fg,
        )
    }
}

/** 悬浮动作按钮尺寸规格。 */
public enum class IqujiFabSize { Compact, Regular, Extended }

/**
 * 极简悬浮动作按钮（FAB）：
 * 默认采用紧凑胶囊形态与轻浮点投影，支持标准圆形图标态、紧凑态与图文扩展态，并可选毛玻璃材质。
 */
@Composable
public fun IqujiFloatingActionButton(
    onClick: () -> Unit,
    label: String,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    size: IqujiFabSize = IqujiFabSize.Regular,
    glass: Boolean = false,
    enabled: Boolean = true,
) {
    val tokens = IqujiThemeTokens.colors
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val fabShape = if (size == IqujiFabSize.Extended) IqujiThemeTokens.shapes.pill else CircleShape
    val fabSize = if (size == IqujiFabSize.Compact) IqujiThemeTokens.style.minimumTouchTarget else 54.dp

    val targetBg = when {
        !enabled -> tokens.disabledFill
        glass -> if (pressed) tokens.controlPressed else tokens.glassOverlay
        pressed -> tokens.actionPressed
        else -> tokens.actionPrimary
    }
    val bg by animateColorAsState(targetBg, MotionDefaults.controlTween(), label = "fabBg")
    val fg = when {
        !enabled -> tokens.disabledInk
        glass -> tokens.ink
        else -> tokens.actionContent
    }
    val surfaceModifier = modifier
        .semantics { contentDescription = label }
        .pressScale(interactions, enabled, targetScale = 0.93f)
        .then(
            if (size == IqujiFabSize.Extended) {
                Modifier.heightIn(min = IqujiThemeTokens.style.minimumTouchTarget)
            } else {
                Modifier.size(fabSize)
            },
        )
        .coreClickable(interactions, enabled = enabled, role = Role.Button, onClick = onClick)

    val fabBody: @Composable () -> Unit = {
        Row(
            modifier = Modifier
                .clearAndSetSemantics {}
                .then(
                    if (size == IqujiFabSize.Extended) {
                        Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
                    } else {
                        Modifier.padding(10.dp)
                    },
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.small, Alignment.CenterHorizontally),
        ) {
            CompositionLocalProvider(IqujiLocalContentColor provides fg) {
                icon()
                if (size == IqujiFabSize.Extended) {
                    IqujiText(
                        text = label,
                        style = IqujiThemeTokens.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = fg,
                    )
                }
            }
        }
    }

    if (glass) {
        GlassSurface(
            modifier = surfaceModifier,
            style = GlassDefaults.floatingBar(
                shape = fabShape,
                tintColor = bg,
                shadowLevel = IqujiShadowLevel.Floating,
            ),
        ) {
            Box(Modifier.align(Alignment.Center)) { fabBody() }
        }
    } else {
        Box(
            modifier = surfaceModifier
                .softShadow(IqujiShadowLevel.Floating, fabShape)
                .clip(fabShape)
                .background(bg, fabShape)
                .surfaceFinish(solidAction = true)
                .border(IqujiThemeTokens.style.strokeWidth, tokens.hairline, fabShape),
            contentAlignment = Alignment.Center,
        ) {
            fabBody()
        }
    }
}

/** 标签视觉样式。 */
public enum class IqujiTagStyle { Soft, Outline, Solid }

/**
 * 极简状态标签（Tag）：用于在卡片标题、表单分组或列表项旁标识受控语义状态，支持可选关闭动作。
 */
@Composable
public fun IqujiTag(
    text: String,
    modifier: Modifier = Modifier,
    tone: IqujiStatusTone = IqujiStatusTone.Neutral,
    style: IqujiTagStyle = IqujiTagStyle.Soft,
    onClose: (() -> Unit)? = null,
    closeLabel: String = "Remove",
) {
    val tokens = IqujiThemeTokens.colors
    val status = statusColors(tone)
    val tagShape = IqujiThemeTokens.shapes.pill
    val container = when (style) {
        IqujiTagStyle.Soft -> status.container
        IqujiTagStyle.Outline -> Color.Transparent
        IqujiTagStyle.Solid -> if (tone == IqujiStatusTone.Neutral) tokens.ink else status.indicator
    }
    val contentColor = when (style) {
        IqujiTagStyle.Soft, IqujiTagStyle.Outline -> if (tone == IqujiStatusTone.Neutral) tokens.ink else status.content
        IqujiTagStyle.Solid -> contrastingContentColor(container)
    }
    val borderColor = when (style) {
        IqujiTagStyle.Soft -> status.border
        IqujiTagStyle.Outline -> if (tone == IqujiStatusTone.Neutral) tokens.hairlineStrong else status.indicator.copy(alpha = 0.55f)
        IqujiTagStyle.Solid -> Color.Transparent
    }

    Row(
        modifier = modifier
            .clip(tagShape)
            .background(container, tagShape)
            .border(IqujiThemeTokens.style.strokeWidth, borderColor, tagShape)
            .padding(
                start = 10.dp,
                end = if (onClose != null) 0.dp else 10.dp,
                top = if (onClose != null) 0.dp else IqujiThemeTokens.spacing.extraSmall,
                bottom = if (onClose != null) 0.dp else IqujiThemeTokens.spacing.extraSmall,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IqujiText(
            text = text,
            modifier = Modifier.weight(1f, fill = false),
            style = IqujiThemeTokens.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
            color = contentColor,
        )
        if (onClose != null) {
            CloseAction(closeLabel, contentColor, onClose)
        }
    }
}
