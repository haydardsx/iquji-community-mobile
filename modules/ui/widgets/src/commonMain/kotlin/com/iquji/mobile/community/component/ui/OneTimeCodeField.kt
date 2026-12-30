package com.iquji.mobile.community.component.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.iquji.mobile.community.component.core.CoreCodeInput
import com.iquji.mobile.community.component.core.MotionDefaults
import com.iquji.mobile.community.component.core.filterCodeDigits

internal fun codeDigits(input: String, length: Int): String = filterCodeDigits(input, length)

/**
 * 极简独立数字格一次性验证码输入框：
 * 共用 [filterCodeDigits] 处理输入与剪贴板粘贴，当前待输入位附带细高亮边与闪烁光标。
 */
@Composable
public fun IqujiOneTimeCodeField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    length: Int = 6,
    enabled: Boolean = true,
    isError: Boolean = false,
    errorDescription: String? = null,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    require(length > 0)
    val tokens = IqujiThemeTokens.colors
    val cellShape = IqujiThemeTokens.shapes.control
    val error = if (isError) fieldMessage(true, errorDescription) else null

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.small)) {
        if (label.isNotBlank()) {
            IqujiText(
                text = label,
                style = IqujiThemeTokens.typography.labelMedium,
                color = if (isError) tokens.critical else tokens.muted,
            )
        }
        CoreCodeInput(
            value = value,
            onValueChange = onValueChange,
            length = length,
            enabled = enabled,
            modifier = Modifier.semantics { describeField(label, error) },
            keyboardActions = keyboardActions,
        ) { bounded, focused, cursorAlpha ->
            val activeIndex = bounded.length.coerceAtMost(length - 1)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.small),
            ) {
                for (index in 0 until length) {
                    val char = bounded.getOrNull(index)
                    val isCurrent = focused && index == activeIndex
                    val targetBorder = when {
                        isError -> tokens.critical
                        isCurrent -> tokens.accent
                        else -> tokens.hairlineStrong
                    }
                    val targetFill = when {
                        !enabled -> tokens.disabledFill
                        isCurrent -> tokens.surface
                        else -> tokens.controlFill
                    }
                    val border by animateColorAsState(targetBorder, MotionDefaults.controlTween(), label = "otpBorder")
                    val fill by animateColorAsState(targetFill, MotionDefaults.controlTween(), label = "otpFill")

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .clip(cellShape)
                            .background(fill, cellShape)
                            .border(if (isCurrent || isError) IqujiThemeTokens.style.focusWidth else IqujiThemeTokens.style.strokeWidth, border, cellShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (char != null) {
                            IqujiText(
                                text = char.toString(),
                                style = IqujiThemeTokens.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = if (enabled) tokens.ink else tokens.disabledInk,
                            )
                        } else if (isCurrent && cursorAlpha > 0f) {
                            Box(
                                modifier = Modifier
                                    .width(2.dp)
                                    .height(18.dp)
                                    .clip(RoundedCornerShape(1.dp))
                                    .background(tokens.accent.copy(alpha = cursorAlpha)),
                            )
                        }
                    }
                }
            }
        }
        if (error != null) FieldMessage(error, isError = true, color = tokens.critical)
    }
}
