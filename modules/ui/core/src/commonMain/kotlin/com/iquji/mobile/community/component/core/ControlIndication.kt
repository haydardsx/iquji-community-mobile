package com.iquji.mobile.community.component.core

import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.HoverInteraction
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.invalidateDraw
import com.iquji.mobile.community.component.theme.LocalThemeColors
import com.iquji.mobile.community.component.theme.LocalThemeShapes
import com.iquji.mobile.community.component.theme.LocalThemeStyle
import kotlinx.coroutines.launch

/** 为键盘与指针提供独立反馈。命中区域和按压交互仍由原控件管理。 */
internal data object ControlIndication : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): Modifier.Node = IndicatorNode(interactionSource)
}

private class IndicatorNode(private val source: InteractionSource) :
    Modifier.Node(), DrawModifierNode, CompositionLocalConsumerModifierNode {
    private var focused = false
    private var hovered = false

    override fun onAttach() {
        coroutineScope.launch {
            source.interactions.collect { event ->
                when (event) {
                    is FocusInteraction.Focus -> focused = true
                    is FocusInteraction.Unfocus -> focused = false
                    is HoverInteraction.Enter -> hovered = true
                    is HoverInteraction.Exit -> hovered = false
                    else -> return@collect
                }
                invalidateDraw()
            }
        }
    }

    override fun onDetach() {
        focused = false
        hovered = false
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        if ((!hovered && !focused) || size.minDimension <= 0f) return
        val colors = currentValueOf(LocalThemeColors)
        if (hovered) drawRect(colors.ink.copy(alpha = 0.045f))
        if (!focused) return
        val width = minOf(currentValueOf(LocalThemeStyle).focusWidth.toPx(), size.minDimension / 6f)
        val corner = currentValueOf(LocalThemeShapes).radii.control.toPx()
        // 双层焦点环在强调色按钮与浅色背景上都保持可见。
        for (i in 0..1) {
            val inset = width * (i + 0.5f)
            drawRoundRect(
                color = if (i == 0) colors.accent else colors.surface,
                topLeft = Offset(inset, inset),
                size = Size(size.width - inset * 2f, size.height - inset * 2f),
                cornerRadius = CornerRadius((corner - inset).coerceAtLeast(0f)),
                style = Stroke(width),
            )
        }
    }
}
