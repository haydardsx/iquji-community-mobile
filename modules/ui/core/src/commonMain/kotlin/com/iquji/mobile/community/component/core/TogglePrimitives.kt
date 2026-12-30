package com.iquji.mobile.community.component.core

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.iquji.mobile.community.component.theme.IqujiThemeTokens

/** 无默认外观的布尔切换行原语：统一管理 `toggleable` 语义、最小触控高度与弹性按压反馈。 */
@Composable
public fun CoreToggleRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    role: Role = Role.Checkbox,
    shape: Shape = IqujiThemeTokens.shapes.control,
    pressTargetScale: Float = 0.985f,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    horizontalArrangement: Arrangement.Horizontal = Arrangement.spacedBy(IqujiThemeTokens.spacing.medium),
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .pressScale(interactionSource, enabled, targetScale = pressTargetScale)
            .clip(shape)
            .toggleable(
                value = checked,
                interactionSource = interactionSource,
                indication = ControlIndication,
                enabled = enabled,
                role = role,
                onValueChange = onCheckedChange,
            )
            .heightIn(min = IqujiThemeTokens.style.minimumTouchTarget)
            .padding(horizontal = IqujiThemeTokens.spacing.extraSmall, vertical = IqujiThemeTokens.spacing.small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = horizontalArrangement,
        content = content,
    )
}

/** 无默认外观的单选条目原语：统一处理 `selectable` 状态、最小触控区域与按压反馈。 */
@Composable
public fun CoreSelectableRow(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    role: Role = Role.RadioButton,
    shape: Shape = IqujiThemeTokens.shapes.control,
    pressTargetScale: Float = 0.985f,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    horizontalArrangement: Arrangement.Horizontal = Arrangement.spacedBy(IqujiThemeTokens.spacing.medium),
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .pressScale(interactionSource, enabled, targetScale = pressTargetScale)
            .clip(shape)
            .selectable(
                selected = selected,
                interactionSource = interactionSource,
                indication = ControlIndication,
                enabled = enabled,
                role = role,
                onClick = onClick,
            )
            .heightIn(min = IqujiThemeTokens.style.minimumTouchTarget)
            .padding(horizontal = IqujiThemeTokens.spacing.extraSmall, vertical = IqujiThemeTokens.spacing.small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = horizontalArrangement,
        content = content,
    )
}

/** 无样式分段容器原语：负责等分宽度、选中游标平滑位移动画以及逐项 Tab 语义。 */
@Composable
public fun CoreSegmentedBar(
    options: List<ChoiceOption>,
    selectedKey: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = maxOf(
        IqujiThemeTokens.style.minimumTouchTarget,
        with(LocalDensity.current) { IqujiThemeTokens.typography.labelMedium.lineHeight.toDp() } +
            IqujiThemeTokens.spacing.small,
    ),
    containerPadding: Dp = 3.dp,
    itemShape: Shape = IqujiThemeTokens.shapes.control,
    indicator: @Composable BoxScope.(offset: Dp, segmentWidth: Dp) -> Unit,
    itemContent: @Composable BoxScope.(option: ChoiceOption, active: Boolean) -> Unit,
) {
    if (options.isEmpty()) return
    val activeIndex = options.indexOfFirst { it.key == selectedKey }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(containerPadding)
            .height(height),
    ) {
        val segmentWidth = maxWidth / options.size
        if (activeIndex >= 0) {
            val offset by animateDpAsState(
                targetValue = segmentWidth * activeIndex,
                animationSpec = MotionDefaults.indicatorSpring(),
                label = "segmentedIndicator",
            )
            indicator(offset, segmentWidth)
        }
        Row(Modifier.fillMaxWidth().fillMaxHeight().selectableGroup()) {
            options.forEach { option ->
                key(option.key) {
                    val active = option.key == selectedKey
                    val interactions = remember { MutableInteractionSource() }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(itemShape)
                            .semantics { this.selected = active }
                            .coreClickable(
                                interactionSource = interactions,
                                enabled = option.enabled,
                                role = Role.Tab,
                                onClick = { onSelect(option.key) },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        itemContent(option, active)
                    }
                }
            }
        }
    }
}
