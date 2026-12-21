package com.iquji.mobile.community.component.core

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.iquji.mobile.community.component.theme.IqujiThemeTokens

/** 过滤非数字字符并按最大长度截断，供输入和粘贴共用的单一数字解析规则。 */
public fun filterCodeDigits(input: String, length: Int): String {
    require(length > 0)
    return input.filter { it.isDigit() }.take(length)
}

/**
 * 无默认外观的一次性验证码输入行为原语。
 *
 * 保留底层 `BasicTextField` 的完整系统键盘交互、剪贴板粘贴拦截与焦距态反馈，
 * 并将每位字符、聚焦索引和闪烁光标透明度透传给单元格插槽。
 */
@Composable
public fun CoreCodeInput(
    value: String,
    onValueChange: (String) -> Unit,
    length: Int,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    label: String = "",
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    cellsLayout: @Composable BoxScope.(digits: String, focused: Boolean, cursorAlpha: Float) -> Unit,
) {
    require(length > 0)
    val bounded = filterCodeDigits(value, length)
    var hasFocus by remember { mutableStateOf(false) }

    val cursorAlpha = if (IqujiThemeTokens.config.reducedMotion || !hasFocus || !enabled) 1f else {
        rememberInfiniteTransition(label = "coreCodeCursor").animateFloat(
            initialValue = 1f,
            targetValue = 0f,
            animationSpec = infiniteRepeatable(tween(540), RepeatMode.Reverse),
            label = "coreCodeCursorAlpha",
        ).value
    }

    BasicTextField(
        value = bounded,
        onValueChange = { next -> onValueChange(filterCodeDigits(next, length)) },
        enabled = enabled,
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done,
        ),
        keyboardActions = keyboardActions,
        textStyle = TextStyle.Default.copy(color = Color.Transparent),
        cursorBrush = SolidColor(Color.Transparent),
        modifier = modifier
            .onFocusChanged { hasFocus = it.isFocused }
            .semantics {
                if (label.isNotBlank()) contentDescription = label
                stateDescription = "${bounded.length} / $length"
            },
        decorationBox = { innerField ->
            Box {
                cellsLayout(bounded, hasFocus, if (hasFocus && enabled) cursorAlpha else 0f)
                innerField()
            }
        },
    )
}
