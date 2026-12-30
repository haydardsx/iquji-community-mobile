package com.iquji.mobile.community.component.core

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import com.iquji.mobile.community.component.theme.IqujiThemeTokens
import kotlin.math.roundToInt

/** 校验区间有限且严格递增，并把滑块值钳制在允许范围内。 */
public fun boundedSliderValue(
    value: Float,
    range: ClosedFloatingPointRange<Float>,
): Float {
    require(value.isFinite())
    require(range.start.isFinite() && range.endInclusive.isFinite() && range.start < range.endInclusive)
    return value.coerceIn(range)
}

/** 按步进分段数将归一化位置量化并换算为有效取值。 */
public fun quantizeSliderFraction(
    fraction: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
): Float {
    require(steps >= 0)
    val clamped = fraction.coerceIn(0f, 1f)
    val snapped = if (steps > 0) {
        val segments = steps + 1
        (clamped * segments).roundToInt().toFloat() / segments
    } else {
        clamped
    }
    val span = valueRange.endInclusive - valueRange.start
    return boundedSliderValue(valueRange.start + snapped * span, valueRange)
}

/** 安全递增或递减整数步进值，使用 `Long` 中间算术防止极值溢出。 */
public fun nextStepperValue(
    value: Int,
    minValue: Int,
    maxValue: Int,
    step: Int,
    increase: Boolean,
): Int {
    require(minValue <= maxValue)
    require(step > 0)
    val current = value.coerceIn(minValue, maxValue).toLong()
    val next = current + if (increase) step.toLong() else -step.toLong()
    return next.coerceIn(minValue.toLong(), maxValue.toLong()).toInt()
}

/** 将 `0f..1f` 比例转换为整型百分比（0..100）。 */
public fun fractionToPercent(value: Float): Int = (value.coerceIn(0f, 1f) * 100f).toInt()

/** 校验并钳制双端区间滑块的起止值，确保不越界且始终保持有序 (`start <= endInclusive`)。 */
public fun boundedRangeValues(
    values: ClosedFloatingPointRange<Float>,
    bounds: ClosedFloatingPointRange<Float>,
): ClosedFloatingPointRange<Float> {
    require(bounds.start.isFinite() && bounds.endInclusive.isFinite() && bounds.start < bounds.endInclusive)
    require(values.start.isFinite() && values.endInclusive.isFinite())
    val s = values.start.coerceIn(bounds.start, bounds.endInclusive)
    val e = values.endInclusive.coerceIn(bounds.start, bounds.endInclusive)
    return if (s <= e) s..e else e..s
}

/** 更新双端滑块起点并返回合法区间（不允许超过终点减最小间隔）。 */
public fun updateRangeStart(
    current: ClosedFloatingPointRange<Float>,
    bounds: ClosedFloatingPointRange<Float>,
    targetFraction: Float,
    steps: Int = 0,
    minSpan: Float = 0f,
): ClosedFloatingPointRange<Float> {
    val bounded = boundedRangeValues(current, bounds)
    val quantized = quantizeSliderFraction(targetFraction, bounds, steps)
    val maxStart = (bounded.endInclusive - minSpan.coerceAtLeast(0f)).coerceAtLeast(bounds.start)
    return quantized.coerceAtMost(maxStart)..bounded.endInclusive
}

/** 更新双端滑块终点并返回合法区间（不允许小于起点加最小间隔）。 */
public fun updateRangeEnd(
    current: ClosedFloatingPointRange<Float>,
    bounds: ClosedFloatingPointRange<Float>,
    targetFraction: Float,
    steps: Int = 0,
    minSpan: Float = 0f,
): ClosedFloatingPointRange<Float> {
    val bounded = boundedRangeValues(current, bounds)
    val quantized = quantizeSliderFraction(targetFraction, bounds, steps)
    val minEnd = (bounded.start + minSpan.coerceAtLeast(0f)).coerceAtMost(bounds.endInclusive)
    return bounded.start..quantized.coerceAtLeast(minEnd)
}

/** 判断点击位置最接近哪一端游标：`0` 表示左端点，`1` 表示右端点。 */
public fun nearestRangeThumb(
    fraction: Float,
    startFraction: Float,
    endFraction: Float,
): Int {
    val dStart = kotlin.math.abs(fraction - startFraction)
    val dEnd = kotlin.math.abs(fraction - endFraction)
    return when {
        dStart < dEnd -> 0
        dEnd < dStart -> 1
        fraction >= endFraction -> 1
        else -> 0
    }
}

/** 辅助技术给出绝对目标值，转换为与拖动相同的分段值后再回传。 */
internal fun SemanticsPropertyReceiver.sliderProgress(
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int,
    enabled: Boolean,
    onValueChange: (Float) -> Unit,
    onFinished: (() -> Unit)?,
) {
    progressBarRangeInfo = ProgressBarRangeInfo(value, range, steps)
    if (!enabled) {
        disabled()
        return
    }
    setProgress { target ->
        if (!target.isFinite()) return@setProgress false
        val fraction = (target - range.start) / (range.endInclusive - range.start)
        val next = quantizeSliderFraction(fraction, range, steps)
        if (next == value) return@setProgress false
        onValueChange(next)
        onFinished?.invoke()
        true
    }
}

/**
 * 无默认外观的滑块行为原语。
 *
 * 统一封装水平点击定位、连续拖拽、步进量化及无障碍 `ProgressBarRangeInfo` / `setProgress` 语义，
 * 并通过插槽向调用方暴露平滑后的归一化比例与拖拽状态。
 */
@Composable
public fun CoreSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    steps: Int = 0,
    trackHeight: Dp = IqujiThemeTokens.style.minimumTouchTarget,
    stateLabel: String? = null,
    onValueChangeFinished: (() -> Unit)? = null,
    content: @Composable BoxWithConstraintsScope.(fraction: Float, dragging: Boolean) -> Unit,
) {
    require(steps >= 0)
    val bounded = boundedSliderValue(value, valueRange)
    val span = valueRange.endInclusive - valueRange.start
    val rawFraction = ((bounded - valueRange.start) / span).coerceIn(0f, 1f)
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val currentOnChange by rememberUpdatedState(onValueChange)
    val currentOnFinished by rememberUpdatedState(onValueChangeFinished)
    var dragging by remember(enabled, valueRange, steps, rtl) { mutableStateOf(false) }
    val animatedFraction by animateFloatAsState(
        targetValue = rawFraction,
        animationSpec = if (dragging) snap() else MotionDefaults.controlTween(),
        label = "coreSliderFraction",
    )

    fun changeAt(x: Float, width: Int) {
        val fraction = x / width.coerceAtLeast(1)
        currentOnChange(quantizeSliderFraction(if (rtl) 1f - fraction else fraction, valueRange, steps))
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(trackHeight)
            .semantics {
                if (stateLabel != null) stateDescription = stateLabel
                sliderProgress(bounded, valueRange, steps, enabled, onValueChange, onValueChangeFinished)
            }
            .then(
                if (enabled) {
                    Modifier
                        .pointerInput(valueRange, steps, rtl) {
                            detectTapGestures { offset ->
                                changeAt(offset.x, size.width)
                                currentOnFinished?.invoke()
                            }
                        }
                        .pointerInput(valueRange, steps, rtl) {
                            detectHorizontalDragGestures(
                                onDragStart = { dragging = true },
                                onDragEnd = {
                                    dragging = false
                                    currentOnFinished?.invoke()
                                },
                                onDragCancel = { dragging = false },
                                onHorizontalDrag = { change, _ ->
                                    change.consume()
                                    changeAt(change.position.x, size.width)
                                },
                            )
                        }
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.CenterStart,
    ) {
        content(if (dragging) rawFraction else animatedFraction.coerceIn(0f, 1f), dragging)
    }
}
