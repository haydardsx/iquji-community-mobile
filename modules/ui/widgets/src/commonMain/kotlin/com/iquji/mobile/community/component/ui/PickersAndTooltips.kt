package com.iquji.mobile.community.component.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.iquji.mobile.community.component.core.AnimatedPresence
import com.iquji.mobile.community.component.core.CalendarDate
import com.iquji.mobile.community.component.core.MotionDefaults
import com.iquji.mobile.community.component.core.buildMonthGrid
import com.iquji.mobile.community.component.core.calendarDateToUtcMillis
import com.iquji.mobile.community.component.core.coreClickable
import com.iquji.mobile.community.component.core.shiftCalendarMonth
import com.iquji.mobile.community.component.core.utcMillisToCalendarDate
import com.iquji.mobile.community.component.glass.GlassDefaults
import com.iquji.mobile.community.component.glass.GlassSurface
import com.iquji.mobile.community.component.glass.softShadow

/** 日期选择器默认常量与格式化工厂。 */
@Immutable
public data class IqujiDatePickerConfig(
    val weekDayLabels: List<String> = listOf("Su", "Mo", "Tu", "We", "Th", "Fr", "Sa"),
    val defaultYear: Int = 2026,
    val defaultMonth: Int = 12,
)

/**
 * 纯 Kotlin Multiplatform 极简毛玻璃日期选择弹窗。
 *
 * 完全基于 `:core` [CalendarDate] 与 [buildMonthGrid] 实现，零 JVM 日历依赖与零 Material 依赖，
 * 支持月份切换、日期可用过滤、`UTC` 零点毫秒时间戳回传。
 */
@Composable
public fun IqujiDatePickerDialog(
    selectedMillis: Long?,
    onDateSelected: (Long?) -> Unit,
    onDismissRequest: () -> Unit,
    confirmLabel: String,
    dismissLabel: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    initialDisplayedMonthMillis: Long? = selectedMillis,
    isDateSelectable: (Long) -> Boolean = { true },
    config: IqujiDatePickerConfig = IqujiDatePickerConfig(),
    monthTitle: (year: Int, month: Int) -> String = { year, month ->
        "$year-${month.toString().padStart(2, '0')}"
    },
) {
    val tokens = IqujiThemeTokens.colors
    val initialDate = remember(selectedMillis, initialDisplayedMonthMillis) {
        (selectedMillis ?: initialDisplayedMonthMillis)?.let(::utcMillisToCalendarDate)
            ?: CalendarDate(config.defaultYear, config.defaultMonth, 1)
    }
    var displayYear by remember { mutableStateOf(initialDate.year) }
    var displayMonth by remember { mutableStateOf(initialDate.month) }
    var pendingDate by remember(selectedMillis) {
        mutableStateOf(selectedMillis?.let(::utcMillisToCalendarDate))
    }

    val cells = remember(displayYear, displayMonth) { buildMonthGrid(displayYear, displayMonth) }
    val weeks = remember(cells) { cells.chunked(7) }

    IqujiGlassDialog(onDismissRequest = onDismissRequest, modifier = modifier) {
        title?.takeIf { it.isNotBlank() }?.let {
            IqujiText(
                text = it,
                style = IqujiThemeTokens.typography.titleMedium,
                color = tokens.ink,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IqujiIconButton(
                label = "Previous month",
                onClick = {
                    val (y, m) = shiftCalendarMonth(displayYear, displayMonth, -1)
                    displayYear = y
                    displayMonth = m
                },
            ) { IqujiText("‹", style = IqujiThemeTokens.typography.titleSmall) }

            IqujiText(
                text = monthTitle(displayYear, displayMonth),
                style = IqujiThemeTokens.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                color = tokens.ink,
            )

            IqujiIconButton(
                label = "Next month",
                onClick = {
                    val (y, m) = shiftCalendarMonth(displayYear, displayMonth, 1)
                    displayYear = y
                    displayMonth = m
                },
            ) { IqujiText("›", style = IqujiThemeTokens.typography.titleSmall) }
        }

        Row(modifier = Modifier.fillMaxWidth()) {
            config.weekDayLabels.take(7).forEach { weekday ->
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    IqujiText(
                        text = weekday,
                        style = IqujiThemeTokens.typography.labelSmall,
                        color = tokens.subtle,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }

        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            weeks.forEach { week ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    week.forEach { date ->
                        if (date == null) {
                            Box(Modifier.weight(1f).aspectRatio(1f))
                        } else {
                            val millis = calendarDateToUtcMillis(date)
                            val enabled = isDateSelectable(millis)
                            val isSelected = pendingDate == date
                            val cellBg by animateColorAsState(
                                targetValue = when {
                                    isSelected -> tokens.accent
                                    else -> Color.Transparent
                                },
                                animationSpec = MotionDefaults.controlTween(),
                                label = "dateCellBg",
                            )
                            val cellFg = when {
                                !enabled -> tokens.disabledInk
                                isSelected -> tokens.accentContrast
                                else -> tokens.ink
                            }
                            val interactions = remember { MutableInteractionSource() }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(CircleShape)
                                    .background(cellBg, CircleShape)
                                    .then(
                                        if (isSelected) {
                                            Modifier.softShadow(IqujiShadowLevel.Subtle, CircleShape)
                                        } else {
                                            Modifier
                                        },
                                    )
                                    .semantics { selected = isSelected }
                                    .coreClickable(
                                        interactionSource = interactions,
                                        enabled = enabled,
                                        role = Role.Button,
                                        onClick = { pendingDate = date },
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                IqujiText(
                                    text = date.day.toString(),
                                    style = IqujiThemeTokens.typography.labelMedium.copy(
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = cellFg,
                                )
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
        ) {
            IqujiButton(onDismissRequest, style = IqujiButtonStyle.Secondary) {
                IqujiText(dismissLabel)
            }
            IqujiButton(
                onClick = {
                    onDateSelected(pendingDate?.let(::calendarDateToUtcMillis))
                    onDismissRequest()
                },
            ) {
                IqujiText(confirmLabel)
            }
        }
    }
}

/**
 * 悬浮毛玻璃轻气泡提示条（零 Material 依赖）。
 *
 * 通过 `PointerEventPass.Initial` 非侵入监听长按计时（不截获子按钮正常短按）及桌面/Web 指针悬停，
 * 并基于 `PopupPositionProvider` 自适应上下翻转与安全区居中对齐。
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
public fun IqujiTooltip(
    text: String,
    modifier: Modifier = Modifier,
    initiallyVisible: Boolean = false,
    visible: Boolean? = null,
    onVisibleChange: ((Boolean) -> Unit)? = null,
    autoDismissMillis: Long = 2600L,
    content: @Composable () -> Unit,
) {
    val tokens = IqujiThemeTokens.colors
    var internalVisible by remember(initiallyVisible) { mutableStateOf(initiallyVisible) }
    val resolvedVisible = visible ?: internalVisible
    fun setShowing(show: Boolean) {
        if (visible == null) internalVisible = show
        onVisibleChange?.invoke(show)
    }

    val density = LocalDensity.current
    val gapPx = with(density) { 8.dp.roundToPx() }
    val marginPx = with(density) { 12.dp.roundToPx() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(resolvedVisible, autoDismissMillis) {
        if (resolvedVisible && autoDismissMillis > 0L && visible == null) {
            delay(autoDismissMillis)
            setShowing(false)
        }
    }

    val positionProvider = remember(gapPx, marginPx) {
        object : PopupPositionProvider {
            override fun calculatePosition(
                anchorBounds: IntRect,
                windowSize: IntSize,
                layoutDirection: LayoutDirection,
                popupContentSize: IntSize,
            ): IntOffset {
                val maxX = maxOf(marginPx, windowSize.width - popupContentSize.width - marginPx)
                val centeredX = anchorBounds.left + (anchorBounds.width - popupContentSize.width) / 2
                val x = centeredX.coerceIn(marginPx, maxX)
                val fitsAbove = anchorBounds.top >= popupContentSize.height + gapPx + marginPx
                val preferredY = if (fitsAbove) {
                    anchorBounds.top - popupContentSize.height - gapPx
                } else {
                    anchorBounds.bottom + gapPx
                }
                val maxY = maxOf(marginPx, windowSize.height - popupContentSize.height - marginPx)
                return IntOffset(x, preferredY.coerceIn(marginPx, maxY))
            }
        }
    }

    Box(
        modifier = modifier
            .pointerInput(Unit) {
                val slop = viewConfiguration.touchSlop
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    val startPos = down.position
                    var releasedOrMoved = false
                    val holdJob = scope.launch {
                        delay(380L)
                        if (!releasedOrMoved) {
                            setShowing(true)
                        }
                    }
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val matching = event.changes.firstOrNull { it.id == down.id }
                        if (matching == null || !matching.pressed) {
                            releasedOrMoved = true
                            holdJob.cancel()
                            break
                        }
                        if ((matching.position - startPos).getDistance() > slop) {
                            releasedOrMoved = true
                            holdJob.cancel()
                            break
                        }
                    }
                }
            }
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Main)
                        when (event.type) {
                            PointerEventType.Enter -> setShowing(true)
                            PointerEventType.Exit -> setShowing(false)
                        }
                    }
                }
            },
    ) {
        content()
        if (resolvedVisible) {
            Popup(
                popupPositionProvider = positionProvider,
                onDismissRequest = { setShowing(false) },
                properties = PopupProperties(focusable = false),
            ) {
                CompositionLocalProvider(IqujiLocalBackdrop provides null) {
                    AnimatedPresence(initialScale = 0.92f) {
                        GlassSurface(
                            modifier = Modifier.widthIn(max = 260.dp),
                            style = GlassDefaults.floatingBar(
                                shape = IqujiThemeTokens.shapes.small,
                                tintColor = tokens.glassOverlay,
                                shadowLevel = IqujiShadowLevel.Raised,
                            ),
                        ) {
                            IqujiText(
                                text = text,
                                style = IqujiThemeTokens.typography.bodySmall,
                                color = tokens.ink,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
