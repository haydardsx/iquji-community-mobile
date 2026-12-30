package com.iquji.mobile.community.component.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.iquji.mobile.community.component.core.TimeValue
import com.iquji.mobile.community.component.core.computeWheelCenteredIndex
import com.iquji.mobile.community.component.core.coreClickable
import kotlinx.coroutines.launch

/**
 * 极简滚轮选择器（WheelPicker）：
 * 基于居中高亮槽带与惯性吸附计算，适用于时间、参数刻度及底部单列选项选择。
 */
@Composable
public fun <T> IqujiWheelPicker(
    items: List<T>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    itemLabel: (T) -> String,
    modifier: Modifier = Modifier,
    visibleCount: Int = 5,
    itemHeight: Dp = IqujiThemeTokens.style.minimumTouchTarget,
) {
    require(visibleCount >= 3 && visibleCount % 2 == 1) { "visibleCount must be an odd integer >= 3." }
    if (items.isEmpty()) return

    val tokens = IqujiThemeTokens.colors
    val density = LocalDensity.current
    val safeIndex = selectedIndex.coerceIn(0, items.lastIndex)
    val typography = IqujiThemeTokens.typography
    val textHeight = with(density) { maxOf(typography.titleSmall.lineHeight.toDp(), typography.bodyMedium.lineHeight.toDp()) }
    val rowHeight = maxOf(itemHeight, IqujiThemeTokens.style.minimumTouchTarget, textHeight + IqujiThemeTokens.spacing.small)
    val itemHeightPx = with(density) { rowHeight.roundToPx() }.coerceAtLeast(1)
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = safeIndex)
    val scope = rememberCoroutineScope()
    val reducedMotion = IqujiThemeTokens.config.reducedMotion

    suspend fun center(index: Int) {
        if (reducedMotion) listState.scrollToItem(index) else listState.animateScrollToItem(index)
    }

    val centeredIndex by remember(items.size, itemHeightPx) {
        derivedStateOf {
            computeWheelCenteredIndex(
                firstVisibleIndex = listState.firstVisibleItemIndex,
                firstVisibleOffsetPx = listState.firstVisibleItemScrollOffset,
                itemExtentPx = itemHeightPx,
                itemCount = items.size,
            )
        }
    }

    LaunchedEffect(safeIndex, reducedMotion) {
        if (!listState.isScrollInProgress && centeredIndex != safeIndex) {
            center(safeIndex)
        }
    }

    LaunchedEffect(listState.isScrollInProgress, items.size) {
        if (!listState.isScrollInProgress) {
            val snapped = centeredIndex.coerceIn(0, items.lastIndex)
            if (snapped != safeIndex) {
                onSelectedIndexChange(snapped)
            }
            if (listState.firstVisibleItemIndex != snapped || listState.firstVisibleItemScrollOffset != 0) {
                scope.launch { center(snapped) }
            }
        }
    }

    val highlightShape = IqujiThemeTokens.shapes.control

    BoxWithConstraints(
        modifier = modifier
            .height(rowHeight * visibleCount)
            .clip(highlightShape)
            .selectableGroup()
            .semantics { stateDescription = itemLabel(items[centeredIndex.coerceIn(0, items.lastIndex)]) },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(rowHeight)
                .clip(highlightShape)
                .background(tokens.controlFill, highlightShape)
                .border(IqujiThemeTokens.style.strokeWidth, tokens.hairlineStrong, highlightShape),
        )

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxWidth().height(maxHeight),
            // 横屏或大字号下优先保留确认操作，按实际可用高度对齐当前行。
            contentPadding = PaddingValues(vertical = (maxHeight - rowHeight).coerceAtLeast(0.dp) / 2),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            items(items.size) { index ->
                val isCentered = index == centeredIndex
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(rowHeight)
                        .semantics { selected = isCentered }
                        .coreClickable(
                            interactionSource = remember { MutableInteractionSource() },
                            enabled = true,
                            role = Role.RadioButton,
                        ) {
                            scope.launch { center(index) }
                            onSelectedIndexChange(index)
                        }
                        .padding(horizontal = IqujiThemeTokens.spacing.small),
                    contentAlignment = Alignment.Center,
                ) {
                    IqujiText(
                        text = itemLabel(items[index]),
                        style = (if (isCentered) {
                            IqujiThemeTokens.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                        } else {
                            IqujiThemeTokens.typography.bodyMedium
                        }).copy(fontFeatureSettings = "tnum"),
                        color = if (isCentered) tokens.ink else tokens.subtle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/**
 * 底部毛玻璃单选滚轮抽屉：提供标题、单列滚轮以及确认动作按钮。
 */
@Composable
public fun IqujiOptionPickerSheet(
    title: String,
    options: List<IqujiChoice>,
    selectedKey: String,
    onConfirm: (String) -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    confirmLabel: String = "确定",
    cancelLabel: String = "取消",
) {
    if (options.isEmpty()) return
    val initialIndex = options.indexOfFirst { it.key == selectedKey }.let { if (it >= 0) it else 0 }
    var workingIndex by remember(options, selectedKey) { mutableIntStateOf(initialIndex) }

    IqujiModalSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        title = title,
        subtitle = subtitle,
    ) {
        IqujiWheelPicker(
            items = options,
            selectedIndex = workingIndex.coerceIn(0, options.lastIndex),
            onSelectedIndexChange = { workingIndex = it },
            itemLabel = { it.label },
            modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            IqujiButton(
                onClick = onDismissRequest,
                style = IqujiButtonStyle.Secondary,
                modifier = Modifier.weight(1f),
            ) {
                IqujiText(cancelLabel)
            }
            IqujiButton(
                onClick = {
                    val chosen = options[workingIndex.coerceIn(0, options.lastIndex)]
                    if (chosen.enabled) {
                        onConfirm(chosen.key)
                    }
                },
                style = IqujiButtonStyle.Primary,
                modifier = Modifier.weight(1f),
                enabled = options[workingIndex.coerceIn(0, options.lastIndex)].enabled,
            ) {
                IqujiText(confirmLabel)
            }
        }
    }
}

/**
 * 极简毛玻璃时间选择弹窗：
 * 基于双列或三列同步滚轮支持 24 小时制与 12 小时制（上午/下午），统一采用 `:core` `TimeValue` 进行状态读写。
 */
@Composable
public fun IqujiTimePickerDialog(
    title: String,
    initialTime: TimeValue,
    confirmLabel: String,
    cancelLabel: String,
    onConfirm: (TimeValue) -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    use24Hour: Boolean = true,
    minuteStep: Int = 1,
    amLabel: String = "上午",
    pmLabel: String = "下午",
) {
    require(minuteStep in 1..30) { "minuteStep must be between 1 and 30." }
    val tokens = IqujiThemeTokens.colors
    var workingTime by remember(initialTime, minuteStep) {
        val alignedMinute = (initialTime.minute / minuteStep) * minuteStep
        mutableStateOf(TimeValue(initialTime.hour24, alignedMinute))
    }

    val minuteOptions = remember(minuteStep) {
        (0 until 60 step minuteStep).toList()
    }
    val selectedMinuteIndex = minuteOptions.indexOfFirst { it == workingTime.minute }.let { if (it >= 0) it else 0 }

    IqujiGlassDialog(onDismissRequest = onDismissRequest, modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IqujiText(
                text = title,
                style = IqujiThemeTokens.typography.titleMedium,
                color = tokens.ink,
                modifier = Modifier.semantics { heading() },
            )
            val timeLabel = if (use24Hour) {
                workingTime.format24Hour()
            } else {
                val (formatted, pm) = workingTime.format12Hour()
                "${if (pm) pmLabel else amLabel} $formatted"
            }
            IqujiText(
                text = timeLabel,
                style = IqujiThemeTokens.typography.titleSmall.copy(
                    fontFeatureSettings = "tnum",
                    fontWeight = FontWeight.SemiBold,
                ),
                color = tokens.accent,
            )
        }

        if (use24Hour) {
            val hours = remember { (0..23).toList() }
            Row(
                modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IqujiWheelPicker(
                    items = hours,
                    selectedIndex = workingTime.hour24,
                    onSelectedIndexChange = { nextHour ->
                        workingTime = workingTime.copy(hour24 = nextHour)
                    },
                    itemLabel = { it.toString().padStart(2, '0') },
                    modifier = Modifier.weight(1f),
                    visibleCount = 5,
                )
                IqujiText(":", style = IqujiThemeTokens.typography.titleMedium, color = tokens.muted)
                IqujiWheelPicker(
                    items = minuteOptions,
                    selectedIndex = selectedMinuteIndex,
                    onSelectedIndexChange = { nextIndex ->
                        workingTime = workingTime.copy(minute = minuteOptions[nextIndex])
                    },
                    itemLabel = { it.toString().padStart(2, '0') },
                    modifier = Modifier.weight(1f),
                    visibleCount = 5,
                )
            }
        } else {
            val periods = remember(amLabel, pmLabel) { listOf(amLabel, pmLabel) }
            val hours12 = remember { listOf(12) + (1..11).toList() }
            val isPm = workingTime.hour24 >= 12
            val currentHour12 = when (val mod = workingTime.hour24 % 12) {
                0 -> 12
                else -> mod
            }
            val selectedHour12Index = hours12.indexOf(currentHour12).coerceAtLeast(0)

            fun updateFrom12Hour(pm: Boolean, hour12: Int, minute: Int) {
                val resolved24 = when {
                    !pm && hour12 == 12 -> 0
                    pm && hour12 == 12 -> 12
                    pm -> hour12 + 12
                    else -> hour12
                }
                workingTime = TimeValue(resolved24, minute)
            }

            Row(
                modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IqujiWheelPicker(
                    items = periods,
                    selectedIndex = if (isPm) 1 else 0,
                    onSelectedIndexChange = { idx ->
                        updateFrom12Hour(idx == 1, currentHour12, workingTime.minute)
                    },
                    itemLabel = { it },
                    modifier = Modifier.weight(1f),
                    visibleCount = 5,
                )
                IqujiWheelPicker(
                    items = hours12,
                    selectedIndex = selectedHour12Index,
                    onSelectedIndexChange = { idx ->
                        updateFrom12Hour(isPm, hours12[idx], workingTime.minute)
                    },
                    itemLabel = { it.toString().padStart(2, '0') },
                    modifier = Modifier.weight(1f),
                    visibleCount = 5,
                )
                IqujiText(":", style = IqujiThemeTokens.typography.titleMedium, color = tokens.muted)
                IqujiWheelPicker(
                    items = minuteOptions,
                    selectedIndex = selectedMinuteIndex,
                    onSelectedIndexChange = { idx ->
                        updateFrom12Hour(isPm, currentHour12, minuteOptions[idx])
                    },
                    itemLabel = { it.toString().padStart(2, '0') },
                    modifier = Modifier.weight(1f),
                    visibleCount = 5,
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
        ) {
            IqujiButton(onDismissRequest, style = IqujiButtonStyle.Secondary) {
                IqujiText(cancelLabel)
            }
            IqujiButton(onClick = { onConfirm(workingTime) }, style = IqujiButtonStyle.Primary) {
                IqujiText(confirmLabel)
            }
        }
    }
}
