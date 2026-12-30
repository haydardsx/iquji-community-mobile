package com.iquji.mobile.community.component.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.iquji.mobile.community.component.core.CoreSlider
import com.iquji.mobile.community.component.core.MotionDefaults
import com.iquji.mobile.community.component.core.boundedRangeValues
import com.iquji.mobile.community.component.core.boundedSliderValue as coreBoundedSliderValue
import com.iquji.mobile.community.component.core.nearestRangeThumb
import com.iquji.mobile.community.component.core.nextStepperValue as coreNextStepperValue
import com.iquji.mobile.community.component.core.updateRangeEnd
import com.iquji.mobile.community.component.core.updateRangeStart
import com.iquji.mobile.community.component.glass.softShadow
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

internal fun boundedSliderValue(value: Float, range: ClosedFloatingPointRange<Float>): Float =
    coreBoundedSliderValue(value, range)

internal fun nextStepperValue(value: Int, minValue: Int, maxValue: Int, step: Int, increase: Boolean): Int =
    coreNextStepperValue(value, minValue, maxValue, step, increase)

/**
 * 极简自绘滑块：细圆角轨道配合带轻阴影的白色浮标和拖拽光晕，离散刻度按 [steps] 量化。
 */
@Composable
public fun IqujiSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    steps: Int = 0,
    valueLabel: (Float) -> String = { it.toString() },
    onValueChangeFinished: (() -> Unit)? = null,
) {
    val tokens = IqujiThemeTokens.colors
    val bounded = boundedSliderValue(value, valueRange)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        IqujiText(
            text = valueLabel(bounded),
            style = IqujiThemeTokens.typography.labelLarge,
            color = tokens.ink,
        )
        CoreSlider(
            value = bounded,
            onValueChange = onValueChange,
            valueRange = valueRange,
            enabled = enabled,
            steps = steps,
            stateLabel = valueLabel(bounded),
            onValueChangeFinished = onValueChangeFinished,
        ) { fraction, dragging ->
            val haloSize by animateDpAsState(
                targetValue = if (dragging) 30.dp else 20.dp,
                animationSpec = MotionDefaults.snappySpring(),
                label = "sliderHalo",
            )
            val trackWidth = (maxWidth - 20.dp).coerceAtLeast(0.dp)
            val thumbX = (trackWidth * fraction).coerceIn(0.dp, trackWidth)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(tokens.controlPressed, CircleShape),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(if (enabled) tokens.accent else tokens.disabledInk, CircleShape),
                )
            }
            if (dragging) {
                Box(
                    modifier = Modifier
                        .offset(x = thumbX - (haloSize - 20.dp) / 2)
                        .size(haloSize)
                        .clip(CircleShape)
                        .background(tokens.accentSoft, CircleShape),
                )
            }
            Box(
                modifier = Modifier
                    .offset(x = thumbX)
                    .size(20.dp)
                    .softShadow(IqujiShadowLevel.Raised, CircleShape)
                    .clip(CircleShape)
                    .background(if (enabled) tokens.surfaceElevated else tokens.surfaceSubtle, CircleShape)
                    .border(IqujiThemeTokens.style.strokeWidth, tokens.hairlineStrong, CircleShape),
            )
        }
    }
}

/** 胶囊一体化步进器，数字切换附带平滑内容过渡动画。 */
@Composable
public fun IqujiStepper(
    value: Int,
    onValueChange: (Int) -> Unit,
    minValue: Int,
    maxValue: Int,
    modifier: Modifier = Modifier,
    step: Int = 1,
    enabled: Boolean = true,
    decreaseLabel: String = "Decrease",
    increaseLabel: String = "Increase",
) {
    require(minValue <= maxValue)
    require(step > 0)
    val current = value.coerceIn(minValue, maxValue)
    val tokens = IqujiThemeTokens.colors
    val shape = IqujiThemeTokens.shapes.control

    Row(
        modifier = modifier
            .clip(shape)
            .background(if (enabled) tokens.controlFill else tokens.disabledFill, shape)
            .border(IqujiThemeTokens.style.strokeWidth, tokens.hairlineStrong, shape)
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IqujiIconButton(
            label = decreaseLabel,
            onClick = { onValueChange(nextStepperValue(current, minValue, maxValue, step, false)) },
            enabled = enabled && current > minValue,
        ) {
            IqujiText("−", style = IqujiThemeTokens.typography.titleSmall)
        }

        Crossfade(
            targetState = current,
            animationSpec = MotionDefaults.controlTween(),
            label = "stepperValue",
            modifier = Modifier
                .widthIn(min = 32.dp)
                .semantics { stateDescription = current.toString() },
        ) { count ->
            Box(Modifier.widthIn(min = 32.dp), contentAlignment = Alignment.Center) {
                IqujiText(
                    text = count.toString(),
                    style = IqujiThemeTokens.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                    color = if (enabled) tokens.ink else tokens.disabledInk,
                )
            }
        }

        IqujiIconButton(
            label = increaseLabel,
            onClick = { onValueChange(nextStepperValue(current, minValue, maxValue, step, true)) },
            enabled = enabled && current < maxValue,
        ) {
            IqujiText("+", style = IqujiThemeTokens.typography.titleSmall)
        }
    }
}

/**
 * 双端区间滑块（RangeSlider）：
 * 基于 `:core` 区间防穿插与量化算法，在细胶囊轨道上同步控制起点和终点浮标。
 */
@Composable
public fun IqujiRangeSlider(
    values: ClosedFloatingPointRange<Float>,
    onValuesChange: (ClosedFloatingPointRange<Float>) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    steps: Int = 0,
    minSpan: Float = 0f,
    rangeLabel: (ClosedFloatingPointRange<Float>) -> String = { "${it.start.roundToInt()} – ${it.endInclusive.roundToInt()}" },
    onValuesChangeFinished: (() -> Unit)? = null,
) {
    val tokens = IqujiThemeTokens.colors
    val density = LocalDensity.current
    require(steps >= 0 && minSpan.isFinite())
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val bounded = boundedRangeValues(values, valueRange)
    val span = valueRange.endInclusive - valueRange.start
    val startFraction = ((bounded.start - valueRange.start) / span).coerceIn(0f, 1f)
    val endFraction = ((bounded.endInclusive - valueRange.start) / span).coerceIn(0f, 1f)
    val currentRange by rememberUpdatedState(bounded)
    val currentOnChange by rememberUpdatedState(onValuesChange)
    val currentOnFinished by rememberUpdatedState(onValuesChangeFinished)
    var draggingThumb by remember(enabled, valueRange, steps, minSpan, rtl) { mutableStateOf<Boolean?>(null) }

    fun update(start: Boolean, fraction: Float): Boolean {
        val next = if (start) {
            updateRangeStart(currentRange, valueRange, fraction, steps, minSpan)
        } else {
            updateRangeEnd(currentRange, valueRange, fraction, steps, minSpan)
        }
        if (next == currentRange) return false
        currentOnChange(next)
        return true
    }

    fun Modifier.thumbSemantics(start: Boolean): Modifier = semantics {
        contentDescription = if (start) localizedLabel("起始值", "Start value") else localizedLabel("结束值", "End value")
        val value = if (start) bounded.start else bounded.endInclusive
        val gap = minSpan.coerceAtLeast(0f)
        val range = if (start) {
            valueRange.start..maxOf(bounded.start, bounded.endInclusive - gap)
        } else {
            minOf(bounded.endInclusive, bounded.start + gap)..valueRange.endInclusive
        }
        val intervals = ((range.endInclusive - range.start) / span * (steps + 1)).roundToInt()
        progressBarRangeInfo = ProgressBarRangeInfo(value, range, (intervals - 1).coerceAtLeast(0))
        if (!enabled || range.start == range.endInclusive) {
            disabled()
        } else {
            setProgress { target ->
                if (!target.isFinite() || !update(start, (target - valueRange.start) / span)) return@setProgress false
                currentOnFinished?.invoke()
                true
            }
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        IqujiText(
            text = rangeLabel(bounded),
            style = IqujiThemeTokens.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
            color = tokens.ink,
        )
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(IqujiThemeTokens.style.minimumTouchTarget),
            contentAlignment = Alignment.CenterStart,
        ) {
            val thumbSize = 20.dp
            val thumbPx = with(density) { thumbSize.toPx() }
            val trackWidthDp = (maxWidth - thumbSize).coerceAtLeast(1.dp)
            val usableWidthPx = with(density) { trackWidthDp.toPx() }.coerceAtLeast(1f)
            val startX = trackWidthDp * startFraction
            val endX = trackWidthDp * endFraction

            fun fractionAt(x: Float): Float {
                val fraction = ((x - thumbPx / 2f) / usableWidthPx).coerceIn(0f, 1f)
                return if (rtl) 1f - fraction else fraction
            }

            fun nearestIsStart(fraction: Float): Boolean = nearestRangeThumb(
                fraction,
                (currentRange.start - valueRange.start) / span,
                (currentRange.endInclusive - valueRange.start) / span,
            ) == 0

            val pointerModifier = if (enabled) {
                Modifier
                    .pointerInput(valueRange, steps, minSpan, rtl, thumbPx, usableWidthPx) {
                        detectTapGestures { offset ->
                            val fraction = fractionAt(offset.x)
                            if (update(nearestIsStart(fraction), fraction)) currentOnFinished?.invoke()
                        }
                    }
                    .pointerInput(valueRange, steps, minSpan, rtl, thumbPx, usableWidthPx) {
                        detectHorizontalDragGestures(
                            onDragStart = { draggingThumb = nearestIsStart(fractionAt(it.x)) },
                            onDragEnd = {
                                draggingThumb = null
                                currentOnFinished?.invoke()
                            },
                            onDragCancel = { draggingThumb = null },
                            onHorizontalDrag = { change, _ ->
                                change.consume()
                                draggingThumb?.let { update(it, fractionAt(change.position.x)) }
                            },
                        )
                    }
            } else {
                Modifier
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IqujiThemeTokens.style.minimumTouchTarget)
                    .then(pointerModifier),
                contentAlignment = Alignment.CenterStart,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = thumbSize / 2)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(tokens.controlPressed, CircleShape),
                ) {
                    Box(
                        modifier = Modifier
                            .offset(x = startX)
                            .width((endX - startX).coerceAtLeast(0.dp))
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(if (enabled) tokens.accent else tokens.disabledInk, CircleShape),
                    )
                }

                RangeSliderThumb(
                    modifier = Modifier.thumbSemantics(start = true),
                    offsetX = startX,
                    enabled = enabled,
                    dragging = draggingThumb == true,
                )
                RangeSliderThumb(
                    modifier = Modifier.thumbSemantics(start = false),
                    offsetX = endX,
                    enabled = enabled,
                    dragging = draggingThumb == false,
                )
            }
        }
    }
}

@Composable
private fun RangeSliderThumb(
    modifier: Modifier,
    offsetX: Dp,
    enabled: Boolean,
    dragging: Boolean,
) {
    val tokens = IqujiThemeTokens.colors
    val haloSize by animateDpAsState(
        targetValue = if (dragging) 30.dp else 20.dp,
        animationSpec = MotionDefaults.snappySpring(),
        label = "rangeThumbHalo",
    )
    if (dragging) {
        Box(
            modifier = Modifier
                .offset(x = offsetX - (haloSize - 20.dp) / 2)
                .size(haloSize)
                .clip(CircleShape)
                .background(tokens.accentSoft, CircleShape),
        )
    }
    Box(
        modifier = Modifier
            .offset(x = offsetX)
            .size(20.dp)
            .then(modifier)
            .softShadow(IqujiShadowLevel.Raised, CircleShape)
            .clip(CircleShape)
            .background(if (enabled) tokens.surfaceElevated else tokens.surfaceSubtle, CircleShape)
            .border(IqujiThemeTokens.style.strokeWidth, tokens.hairlineStrong, CircleShape),
    )
}

/** 点按和拖动均按控件实际宽度取值，半星模式以每颗星的中心为分界。 */
internal fun ratingAt(
    x: Float,
    width: Float,
    maxStars: Int,
    allowHalf: Boolean,
    rtl: Boolean,
): Float {
    val fraction = (x / width.coerceAtLeast(1f)).coerceIn(0f, 1f)
    val value = (if (rtl) 1f - fraction else fraction) * maxStars
    val units = if (allowHalf) 2 else 1
    return kotlin.math.ceil(value * units).coerceIn(1f, maxStars.toFloat() * units) / units
}

internal fun SemanticsPropertyReceiver.ratingProgress(
    rating: Float,
    maxStars: Int,
    allowHalf: Boolean,
    onChange: ((Float) -> Unit)?,
) {
    val units = if (allowHalf) 2 else 1
    val range = 0f..maxStars.toFloat()
    stateDescription = "$rating/$maxStars"
    progressBarRangeInfo = ProgressBarRangeInfo(rating, range, maxStars * units - 1)
    if (onChange != null) {
        setProgress { target ->
            if (!target.isFinite()) return@setProgress false
            val next = (target.coerceIn(range) * units).roundToInt().toFloat() / units
            if (next == rating) return@setProgress false
            onChange(next)
            true
        }
    }
}

/**
 * 极简星级评分条（RatingBar）：
 * 通过矢量星形自绘呈现未选空心/半星/实心高亮状态；传入 [onRatingChange] 时支持点击或滑动选分，为 `null` 时作为只读展示组件。
 */
@Composable
public fun IqujiRatingBar(
    rating: Float,
    modifier: Modifier = Modifier,
    maxStars: Int = 5,
    allowHalf: Boolean = false,
    starSize: Dp = 24.dp,
    spacing: Dp = 6.dp,
    onRatingChange: ((Float) -> Unit)? = null,
) {
    require(maxStars > 0 && rating.isFinite())
    val tokens = IqujiThemeTokens.colors
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val clamped = rating.coerceIn(0f, maxStars.toFloat())
    val currentOnChange by rememberUpdatedState(onRatingChange)

    val interactiveModifier = if (onRatingChange != null) {
        Modifier
            .heightIn(min = IqujiThemeTokens.style.minimumTouchTarget)
            .pointerInput(maxStars, allowHalf, rtl) {
                detectTapGestures { offset ->
                    currentOnChange?.invoke(ratingAt(offset.x, size.width.toFloat(), maxStars, allowHalf, rtl))
                }
            }
            .pointerInput(maxStars, allowHalf, rtl) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    currentOnChange?.invoke(ratingAt(change.position.x, size.width.toFloat(), maxStars, allowHalf, rtl))
                }
            }
    } else {
        Modifier
    }

    Row(
        modifier = modifier
            .wrapContentWidth(Alignment.Start)
            .widthIn(max = starSize * maxStars + spacing * (maxStars - 1))
            .semantics { ratingProgress(clamped, maxStars, allowHalf, onRatingChange) }
            .then(interactiveModifier),
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (index in 0 until maxStars) {
            val starFill = (clamped - index).coerceIn(0f, 1f)
            Canvas(modifier = Modifier.size(starSize)) {
                val path = createStarPath(size.width / 2f, size.height / 2f, size.minDimension * 0.46f)
                drawPath(
                    path = path,
                    color = tokens.hairlineStrong,
                    style = Stroke(width = 1.4.dp.toPx()),
                )
                if (starFill > 0f) {
                    clipRect(
                        left = if (rtl) size.width * (1f - starFill) else 0f,
                        right = if (rtl) size.width else size.width * starFill,
                    ) {
                        drawPath(
                            path = path,
                            color = tokens.accent,
                            style = Fill,
                        )
                    }
                }
            }
        }
    }
}

private fun createStarPath(cx: Float, cy: Float, outerRadius: Float): Path {
    val innerRadius = outerRadius * 0.44f
    val path = Path()
    for (i in 0 until 10) {
        val angleRad = (-90.0 + i * 36.0) * PI / 180.0
        val radius = if (i % 2 == 0) outerRadius else innerRadius
        val x = cx + (radius * cos(angleRad)).toFloat()
        val y = cy + (radius * sin(angleRad)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}
