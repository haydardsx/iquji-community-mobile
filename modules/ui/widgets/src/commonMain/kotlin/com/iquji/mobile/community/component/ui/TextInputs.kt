package com.iquji.mobile.community.component.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.iquji.mobile.community.component.core.AnimatedPresence
import com.iquji.mobile.community.component.core.CoreSelectableRow
import com.iquji.mobile.community.component.core.MotionDefaults
import com.iquji.mobile.community.component.core.coreClickable
import com.iquji.mobile.community.component.core.pressScale
import com.iquji.mobile.community.component.glass.GlassDefaults
import com.iquji.mobile.community.component.glass.GlassSurface

/** 输入框状态配色集合。 */
@Immutable
public data class IqujiFieldColors(
    val containerColor: Color,
    val focusedContainerColor: Color,
    val disabledContainerColor: Color,
    val borderColor: Color,
    val focusedBorderColor: Color,
    val errorBorderColor: Color,
    val labelColor: Color,
    val textColor: Color,
    val disabledTextColor: Color,
    val placeholderColor: Color,
    val supportingColor: Color,
)

/** 输入控件默认配色工厂。 */
public object IqujiFieldDefaults {
    @Composable
    public fun colors(): IqujiFieldColors {
        val tokens = IqujiThemeTokens.colors
        return IqujiFieldColors(
            containerColor = tokens.controlFill,
            focusedContainerColor = tokens.surface,
            disabledContainerColor = tokens.disabledFill,
            borderColor = tokens.hairlineStrong,
            focusedBorderColor = tokens.accent,
            errorBorderColor = tokens.critical,
            labelColor = tokens.muted,
            textColor = tokens.ink,
            disabledTextColor = tokens.disabledInk,
            placeholderColor = tokens.subtle,
            supportingColor = tokens.muted,
        )
    }
}

/** 错误与可见提示共用文案，未传提示时仍给出明确的错误状态。 */
internal fun fieldMessage(isError: Boolean, supportingText: String?): String? =
    supportingText?.takeIf { it.isNotBlank() } ?: if (isError) localizedLabel("输入无效", "Invalid input") else null

internal fun SemanticsPropertyReceiver.describeField(label: String, errorMessage: String?) {
    if (label.isNotBlank()) contentDescription = label
    if (errorMessage != null) error(errorMessage)
}

@Composable
internal fun FieldMessage(message: String, isError: Boolean, color: Color) {
    IqujiText(
        text = if (isError) localizedLabel("错误：", "Error: ") + message else message,
        modifier = if (isError) Modifier.semantics { liveRegion = LiveRegionMode.Polite } else Modifier,
        style = IqujiThemeTokens.typography.bodySmall,
        color = color,
    )
}

/**
 * 极简输入框外壳：柔和圆角底色，聚焦时显示细腻边框过渡与轻量微亮阴影。
 */
@Composable
public fun IqujiFieldShell(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    supportingText: String? = null,
    isError: Boolean = false,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    placeholder: String = "",
    shape: Shape = IqujiThemeTokens.shapes.control,
    colors: IqujiFieldColors = IqujiFieldDefaults.colors(),
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val tokens = IqujiThemeTokens.colors
    val interactions = remember { MutableInteractionSource() }
    val focused by interactions.collectIsFocusedAsState()
    val message = fieldMessage(isError, supportingText)

    val targetBorder = when {
        isError -> colors.errorBorderColor
        focused -> colors.focusedBorderColor
        else -> colors.borderColor
    }
    val targetFill = when {
        !enabled -> colors.disabledContainerColor
        focused -> colors.focusedContainerColor
        else -> colors.containerColor
    }

    val border by animateColorAsState(targetBorder, MotionDefaults.controlTween(), label = "fieldBorder")
    val fill by animateColorAsState(targetFill, MotionDefaults.controlTween(), label = "fieldFill")

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.extraSmall + 2.dp),
    ) {
        if (label.isNotBlank()) {
            IqujiText(
                text = label,
                style = IqujiThemeTokens.typography.labelMedium,
                color = if (isError) colors.errorBorderColor else colors.labelColor,
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = singleLine,
            textStyle = IqujiThemeTokens.typography.bodyMedium.copy(
                color = if (enabled) colors.textColor else colors.disabledTextColor,
            ),
            cursorBrush = SolidColor(tokens.accent),
            interactionSource = interactions,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            visualTransformation = visualTransformation,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { describeField(label.ifBlank { placeholder }, message.takeIf { isError }) },
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = IqujiThemeTokens.style.minimumTouchTarget)
                        .clip(shape)
                        .background(fill, shape)
                        .border(if (focused || isError) IqujiThemeTokens.style.focusWidth else IqujiThemeTokens.style.strokeWidth, border, shape)
                        .padding(horizontal = IqujiThemeTokens.spacing.medium),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.small),
                ) {
                    leading?.let { it() }
                    Box(
                        Modifier.weight(1f).padding(vertical = IqujiThemeTokens.spacing.small + 2.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (value.isEmpty() && placeholder.isNotEmpty()) {
                            IqujiText(
                                text = placeholder,
                                style = IqujiThemeTokens.typography.bodyMedium,
                                color = colors.placeholderColor,
                            )
                        }
                        innerTextField()
                    }
                    trailing?.let { it() }
                }
            },
        )
        if (message != null) {
            FieldMessage(message, isError, if (isError) colors.errorBorderColor else colors.supportingColor)
        }
    }
}

/** 通用文本输入框：使用精细边框与柔和表面区分聚焦和校验错误状态。 */
@Composable
public fun IqujiTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    supportingText: String? = null,
    isError: Boolean = false,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    colors: IqujiFieldColors = IqujiFieldDefaults.colors(),
) {
    IqujiFieldShell(
        value = value,
        onValueChange = onValueChange,
        label = label,
        modifier = modifier,
        enabled = enabled,
        supportingText = supportingText,
        isError = isError,
        singleLine = singleLine,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        colors = colors,
    )
}

/** 搜索框持续保留可访问名称，清除动作和输入内容共用最小高度。 */
@Composable
public fun IqujiSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onSubmit: (() -> Unit)? = null,
) {
    val tokens = IqujiThemeTokens.colors
    IqujiFieldShell(
        value = query,
        onValueChange = onQueryChange,
        label = "",
        placeholder = label,
        modifier = modifier,
        enabled = enabled,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSubmit?.invoke() }),
        trailing = {
            if (query.isNotEmpty() && enabled) {
                CloseAction(localizedLabel("清空搜索", "Clear search"), tokens.muted) { onQueryChange("") }
            }
        },
    )
}

/** 密码输入框：显隐切换只在本地管理，不泄露明文到状态层之外。 */
@Composable
public fun IqujiPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    supportingText: String? = null,
    isError: Boolean = false,
    revealLabel: String = "Show password",
    concealLabel: String = "Hide password",
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
) {
    var visible by remember(enabled) { mutableStateOf(false) }
    val tokens = IqujiThemeTokens.colors
    IqujiFieldShell(
        value = value,
        onValueChange = onValueChange,
        label = label,
        modifier = modifier,
        enabled = enabled,
        supportingText = supportingText,
        isError = isError,
        singleLine = true,
        keyboardOptions = keyboardOptions,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        trailing = {
            Box(
                modifier = Modifier
                    .clip(IqujiThemeTokens.shapes.small)
                    .coreClickable(remember { MutableInteractionSource() }, enabled) { visible = !visible }
                    .heightIn(min = IqujiThemeTokens.style.minimumTouchTarget)
                    .padding(horizontal = IqujiThemeTokens.spacing.extraSmall),
                contentAlignment = Alignment.Center,
            ) {
                IqujiText(
                    text = if (visible) concealLabel else revealLabel,
                    style = IqujiThemeTokens.typography.labelMedium,
                    color = if (enabled) tokens.accent else tokens.disabledInk,
                )
            }
        },
    )
}

/** 菜单按实际锚点高度定位，优先向下打开，空间不足时向上翻转。 */
internal class FieldMenuPosition(private val gap: Int) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val x = if (layoutDirection == LayoutDirection.Ltr) anchorBounds.left else anchorBounds.right - popupContentSize.width
        val below = anchorBounds.bottom + gap
        val above = anchorBounds.top - gap - popupContentSize.height
        val maxY = windowSize.height - popupContentSize.height
        val y = if (below <= maxY || windowSize.height - anchorBounds.bottom >= anchorBounds.top) below else above
        return IntOffset(
            x.coerceIn(0, (windowSize.width - popupContentSize.width).coerceAtLeast(0)),
            y.coerceIn(0, maxY.coerceAtLeast(0)),
        )
    }
}

/** 下拉项选择框：使用稳定列表键、平滑旋转指示与半透明毛玻璃浮层菜单。 */
@Composable
public fun IqujiDropdownField(
    choices: List<IqujiChoice>,
    selected: String?,
    onSelected: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    emptyLabel: String = "No options",
    shape: Shape = IqujiThemeTokens.shapes.control,
) {
    var expanded by remember(enabled) { mutableStateOf(false) }
    val tokens = IqujiThemeTokens.colors
    val selectedChoice = choices.firstOrNull { it.key == selected }
    val interactions = remember { MutableInteractionSource() }
    val chevronRotation by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = MotionDefaults.controlTween(),
        label = "dropdownChevron",
    )
    val borderColor by animateColorAsState(
        targetValue = if (expanded) tokens.accent else tokens.hairlineStrong,
        animationSpec = MotionDefaults.controlTween(),
        label = "dropdownBorder",
    )

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (label.isNotBlank()) {
            IqujiText(label, style = IqujiThemeTokens.typography.labelMedium, color = tokens.muted)
        }
        Box(Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .pressScale(interactions, enabled, targetScale = 0.985f)
                    .heightIn(min = IqujiThemeTokens.style.minimumTouchTarget)
                    .clip(shape)
                    .background(if (enabled) tokens.controlFill else tokens.disabledFill, shape)
                    .border(if (expanded) IqujiThemeTokens.style.focusWidth else IqujiThemeTokens.style.strokeWidth, borderColor, shape)
                    .semantics {
                        if (label.isNotBlank()) {
                            contentDescription = label
                            stateDescription = selectedChoice?.label ?: emptyLabel
                        }
                        if (enabled) {
                            if (expanded) {
                                collapse {
                                    expanded = false
                                    true
                                }
                            } else {
                                expand {
                                    expanded = true
                                    true
                                }
                            }
                        }
                    }
                    .coreClickable(
                        interactionSource = interactions,
                        enabled = enabled,
                        role = Role.Button,
                        onClick = { expanded = !expanded },
                    )
                    .padding(horizontal = IqujiThemeTokens.spacing.medium, vertical = IqujiThemeTokens.spacing.small + 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IqujiText(
                    text = selectedChoice?.label ?: emptyLabel,
                    style = IqujiThemeTokens.typography.bodyMedium,
                    color = when {
                        !enabled -> tokens.disabledInk
                        selectedChoice != null -> tokens.ink
                        else -> tokens.subtle
                    },
                    modifier = Modifier.weight(1f),
                )
                IqujiArrowIcon(
                    color = tokens.muted,
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .graphicsLayer { rotationZ = chevronRotation },
                )
            }
            if (expanded) {
                val gap = with(LocalDensity.current) { IqujiThemeTokens.spacing.extraSmall.roundToPx() }
                Popup(
                    popupPositionProvider = remember(gap) { FieldMenuPosition(gap) },
                    onDismissRequest = { expanded = false },
                    properties = PopupProperties(focusable = true),
                ) {
                    CompositionLocalProvider(IqujiLocalBackdrop provides null) {
                        AnimatedPresence(initialScale = 0.96f) {
                            GlassSurface(
                                modifier = Modifier
                                    .widthIn(min = 220.dp, max = 360.dp)
                                    .heightIn(max = 320.dp),
                                style = GlassDefaults.overlay(shape = IqujiThemeTokens.shapes.panel),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .selectableGroup()
                                        .verticalScroll(rememberScrollState())
                                        .padding(IqujiThemeTokens.spacing.small),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    if (choices.isEmpty()) {
                                        IqujiText(emptyLabel, color = tokens.muted, style = IqujiThemeTokens.typography.bodyMedium)
                                    }
                                    choices.forEach { choice ->
                                        key(choice.key) {
                                            val active = choice.key == selected
                                            val itemShape = IqujiThemeTokens.shapes.small
                                            CoreSelectableRow(
                                                selected = active,
                                                enabled = choice.enabled,
                                                shape = itemShape,
                                                modifier = Modifier.background(
                                                    if (active) tokens.controlTint else Color.Transparent,
                                                    itemShape,
                                                ),
                                                onClick = {
                                                    expanded = false
                                                    onSelected(choice.key)
                                                },
                                            ) {
                                                Column(Modifier.weight(1f)) {
                                                    IqujiText(
                                                        text = choice.label,
                                                        style = IqujiThemeTokens.typography.bodyMedium.copy(
                                                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                                        ),
                                                        color = if (choice.enabled) tokens.ink else tokens.disabledInk,
                                                    )
                                                    choice.description?.let {
                                                        IqujiText(
                                                            text = it,
                                                            style = IqujiThemeTokens.typography.bodySmall,
                                                            color = tokens.muted,
                                                        )
                                                    }
                                                }
                                                if (active) {
                                                    IqujiCheckMarkIcon(color = tokens.accent)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 极简多行文本域（TextArea）：支持自适应最小/最大行数、可选字符长度限制与实时等宽字数统计。
 */
@Composable
public fun IqujiTextArea(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    minLines: Int = 3,
    maxLines: Int = 6,
    maxLength: Int? = null,
    placeholder: String = "",
    supportingText: String? = null,
    isError: Boolean = false,
    enabled: Boolean = true,
    shape: Shape = IqujiThemeTokens.shapes.control,
    colors: IqujiFieldColors = IqujiFieldDefaults.colors(),
) {
    require(minLines >= 1 && maxLines >= minLines)
    require(maxLength == null || maxLength >= 0)
    val tokens = IqujiThemeTokens.colors
    val interactions = remember { MutableInteractionSource() }
    val focused by interactions.collectIsFocusedAsState()
    val message = fieldMessage(isError, supportingText)
    val effectiveValue = if (maxLength != null && value.length > maxLength) value.take(maxLength) else value
    val overLimit = maxLength != null && effectiveValue.length >= maxLength
    val borderColor by animateColorAsState(
        targetValue = when {
            isError -> colors.errorBorderColor
            focused -> colors.focusedBorderColor
            else -> colors.borderColor
        },
        animationSpec = MotionDefaults.controlTween(),
        label = "textAreaBorder",
    )
    val fillColor by animateColorAsState(
        targetValue = when {
            !enabled -> colors.disabledContainerColor
            focused -> colors.focusedContainerColor
            else -> colors.containerColor
        },
        animationSpec = MotionDefaults.controlTween(),
        label = "textAreaFill",
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.extraSmall + 2.dp),
    ) {
        if (label.isNotBlank()) {
            IqujiText(
                text = label,
                style = IqujiThemeTokens.typography.labelMedium,
                color = if (isError) colors.errorBorderColor else colors.labelColor,
            )
        }
        BasicTextField(
            value = effectiveValue,
            onValueChange = { next ->
                val clipped = if (maxLength != null) next.take(maxLength) else next
                onValueChange(clipped)
            },
            enabled = enabled,
            singleLine = false,
            minLines = minLines,
            maxLines = maxLines,
            textStyle = IqujiThemeTokens.typography.bodyMedium.copy(
                color = if (enabled) colors.textColor else colors.disabledTextColor,
            ),
            cursorBrush = SolidColor(tokens.accent),
            interactionSource = interactions,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { describeField(label.ifBlank { placeholder }, message.takeIf { isError }) },
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = (24 * minLines + 22).dp)
                        .clip(shape)
                        .background(fillColor, shape)
                        .border(if (focused || isError) IqujiThemeTokens.style.focusWidth else IqujiThemeTokens.style.strokeWidth, borderColor, shape)
                        .padding(horizontal = IqujiThemeTokens.spacing.large, vertical = IqujiThemeTokens.spacing.medium),
                ) {
                    if (effectiveValue.isEmpty() && placeholder.isNotEmpty()) {
                        IqujiText(
                            text = placeholder,
                            style = IqujiThemeTokens.typography.bodyMedium,
                            color = colors.placeholderColor,
                        )
                    }
                    innerTextField()
                }
            },
        )
        if (message != null || maxLength != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.small),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.weight(1f)) {
                    if (message != null) {
                        FieldMessage(message, isError, if (isError) colors.errorBorderColor else colors.supportingColor)
                    }
                }
                maxLength?.let { limit ->
                    IqujiText(
                        text = "${effectiveValue.length}/$limit",
                        style = IqujiThemeTokens.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = if (overLimit) tokens.warning else tokens.subtle,
                    )
                }
            }
        }
    }
}
