package com.iquji.mobile.community.component.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.iquji.mobile.community.component.core.CoreSegmentedBar
import com.iquji.mobile.community.component.core.CoreSelectableRow
import com.iquji.mobile.community.component.core.CoreToggleRow
import com.iquji.mobile.community.component.core.MotionDefaults
import com.iquji.mobile.community.component.glass.softShadow

/** 开关与勾选类组件配色描述。 */
@Immutable
public data class IqujiToggleColors(
    val activeTrackColor: Color,
    val inactiveTrackColor: Color,
    val thumbColor: Color,
    val disabledColor: Color,
)

/** 选择控件默认配色工厂。 */
public object IqujiToggleDefaults {
    @Composable
    public fun switchColors(): IqujiToggleColors {
        val tokens = IqujiThemeTokens.colors
        return IqujiToggleColors(
            activeTrackColor = tokens.actionPrimary,
            inactiveTrackColor = if (tokens.isDark) tokens.surfaceMuted else tokens.hairlineStrong,
            thumbColor = tokens.actionContent,
            disabledColor = tokens.disabledFill,
        )
    }
}

/** 极简整行可点击复选框。 */
@Composable
public fun IqujiCheckboxRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val tokens = IqujiThemeTokens.colors
    val boxShape = IqujiThemeTokens.shapes.small
    val boxFill by animateColorAsState(
        targetValue = when {
            !enabled && checked -> tokens.disabledFill
            checked -> tokens.accent
            else -> Color.Transparent
        },
        animationSpec = MotionDefaults.controlTween(),
        label = "checkboxFill",
    )
    val boxBorder by animateColorAsState(
        targetValue = when {
            !enabled -> tokens.hairline
            checked -> tokens.accent
            else -> tokens.hairlineStrong
        },
        animationSpec = MotionDefaults.controlTween(),
        label = "checkboxBorder",
    )
    val checkProgress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = MotionDefaults.snappySpring(),
        label = "checkboxScale",
    )

    CoreToggleRow(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        enabled = enabled,
        role = Role.Checkbox,
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(boxShape)
                .background(boxFill, boxShape)
                .border(1.25.dp, boxBorder, boxShape),
            contentAlignment = Alignment.Center,
        ) {
            if (checkProgress > 0.05f) {
                Canvas(Modifier.size(12.dp)) {
                    val path = Path().apply {
                        moveTo(size.width * 0.14f, size.height * 0.52f)
                        lineTo(size.width * 0.42f, size.height * 0.78f)
                        lineTo(size.width * 0.88f, size.height * 0.24f)
                    }
                    drawPath(
                        path = path,
                        color = (if (enabled) tokens.accentContrast else tokens.disabledInk)
                            .copy(alpha = checkProgress.coerceIn(0f, 1f)),
                        style = Stroke(width = 1.9.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                }
            }
        }
        IqujiText(
            text = label,
            style = IqujiThemeTokens.typography.bodyMedium,
            color = if (enabled) tokens.ink else tokens.disabledInk,
            modifier = Modifier.weight(1f),
        )
    }
}

/** 轻量弹性胶囊开关行。 */
@Composable
public fun IqujiSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: IqujiToggleColors = IqujiToggleDefaults.switchColors(),
) {
    val tokens = IqujiThemeTokens.colors
    val trackColor by animateColorAsState(
        targetValue = when {
            !enabled -> colors.disabledColor
            checked -> colors.activeTrackColor
            else -> colors.inactiveTrackColor
        },
        animationSpec = MotionDefaults.controlTween(),
        label = "switchTrack",
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 3.dp,
        animationSpec = MotionDefaults.snappySpring(),
        label = "switchThumbOffset",
    )

    CoreToggleRow(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        enabled = enabled,
        role = Role.Switch,
        pressTargetScale = 1f,
    ) {
        IqujiText(
            text = label,
            style = IqujiThemeTokens.typography.bodyMedium,
            color = if (enabled) tokens.ink else tokens.disabledInk,
            modifier = Modifier.weight(1f),
        )
        Box(
            modifier = Modifier
                .width(46.dp)
                .height(27.dp)
                .clip(CircleShape)
                .background(trackColor, CircleShape)
                .border(IqujiThemeTokens.style.strokeWidth, tokens.hairlineStrong, CircleShape),
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(21.dp)
                    .softShadow(IqujiShadowLevel.Subtle, CircleShape)
                    .clip(CircleShape)
                    .background(if (enabled) colors.thumbColor else tokens.surfaceSubtle, CircleShape),
            )
        }
    }
}

/** 极简圆点单选分组，支持副标题与平滑选中圆点动画。 */
@Composable
public fun IqujiRadioGroup(
    choices: List<IqujiChoice>,
    selected: String?,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = IqujiThemeTokens.colors
    Column(modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        choices.forEach { choice ->
            val active = selected == choice.key
            val ringColor by animateColorAsState(
                targetValue = when {
                    !choice.enabled -> tokens.hairline
                    active -> tokens.accent
                    else -> tokens.hairlineStrong
                },
                animationSpec = MotionDefaults.controlTween(),
                label = "radioRing",
            )
            val dotScale by animateFloatAsState(
                targetValue = if (active) 1f else 0f,
                animationSpec = MotionDefaults.snappySpring(),
                label = "radioDot",
            )

            CoreSelectableRow(
                selected = active,
                onClick = { onSelected(choice.key) },
                enabled = choice.enabled,
                role = Role.RadioButton,
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .border(if (active) 1.5.dp else 1.25.dp, ringColor, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    if (dotScale > 0.05f) {
                        Box(
                            modifier = Modifier
                                .size((10f * dotScale).dp)
                                .clip(CircleShape)
                                .background(
                                    if (choice.enabled) tokens.accent else tokens.disabledInk,
                                    CircleShape,
                                ),
                        )
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    IqujiText(
                        text = choice.label,
                        style = IqujiThemeTokens.typography.bodyMedium,
                        color = if (choice.enabled) tokens.ink else tokens.disabledInk,
                    )
                    choice.description?.let { desc ->
                        IqujiText(
                            text = desc,
                            style = IqujiThemeTokens.typography.bodySmall,
                            color = tokens.muted,
                        )
                    }
                }
            }
        }
    }
}

/** 带有平滑滑动胶囊指示器的极简分段选择器。 */
@Composable
public fun IqujiSegmentedSelector(
    choices: List<IqujiChoice>,
    selected: String?,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = IqujiThemeTokens.colors
    val trackShape = IqujiThemeTokens.shapes.control
    val thumbShape = IqujiThemeTokens.shapes.small

    CoreSegmentedBar(
        options = choices,
        selectedKey = selected,
        onSelect = onSelected,
        modifier = modifier
            .clip(trackShape)
            .background(tokens.controlTint, trackShape)
            .border(IqujiThemeTokens.style.strokeWidth, tokens.hairline, trackShape),
        itemShape = thumbShape,
        indicator = { offset, segmentWidth ->
            Box(
                modifier = Modifier
                    .offset(x = offset)
                    .width(segmentWidth)
                    .fillMaxHeight()
                    .softShadow(IqujiShadowLevel.Subtle, thumbShape)
                    .clip(thumbShape)
                    .background(tokens.surface, thumbShape)
                    .border(0.5.dp, tokens.hairline, thumbShape),
            )
        },
        itemContent = { option, active ->
            val fg by animateColorAsState(
                targetValue = when {
                    !option.enabled -> tokens.disabledInk
                    active -> tokens.ink
                    else -> tokens.muted
                },
                animationSpec = MotionDefaults.controlTween(),
                label = "segmentedText",
            )
            IqujiText(
                text = option.label,
                style = IqujiThemeTokens.typography.labelMedium.copy(
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                ),
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
    )
}
