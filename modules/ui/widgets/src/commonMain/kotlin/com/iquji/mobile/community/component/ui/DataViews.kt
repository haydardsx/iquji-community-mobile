package com.iquji.mobile.community.component.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.iquji.mobile.community.component.core.MotionDefaults

/** 信息条与时间线节点的受控语义色调。 */
public enum class IqujiStatusTone { Neutral, Info, Positive, Warning, Critical }

internal data class StatusColors(
    val container: Color,
    val content: Color,
    val border: Color,
    val indicator: Color,
)

/** 使用克制半透明底色与细描边表达语义层级。 */
@Composable
internal fun statusColors(tone: IqujiStatusTone): StatusColors {
    val tokens = IqujiThemeTokens.colors
    val dark = tokens.isDark
    val fillAlpha = if (dark) 0.14f else 0.08f
    val borderAlpha = if (dark) 0.28f else 0.18f
    return when (tone) {
        IqujiStatusTone.Neutral -> StatusColors(
            container = tokens.surfaceSubtle.copy(alpha = 0.85f),
            content = tokens.muted,
            border = tokens.hairline,
            indicator = tokens.subtle,
        )
        IqujiStatusTone.Info -> StatusColors(
            container = tokens.info.copy(alpha = fillAlpha),
            content = tokens.info,
            border = tokens.info.copy(alpha = borderAlpha),
            indicator = tokens.info,
        )
        IqujiStatusTone.Positive -> StatusColors(
            container = tokens.positive.copy(alpha = fillAlpha),
            content = tokens.positive,
            border = tokens.positive.copy(alpha = borderAlpha),
            indicator = tokens.positive,
        )
        IqujiStatusTone.Warning -> StatusColors(
            container = tokens.warning.copy(alpha = fillAlpha),
            content = tokens.warning,
            border = tokens.warning.copy(alpha = borderAlpha),
            indicator = tokens.warning,
        )
        IqujiStatusTone.Critical -> StatusColors(
            container = tokens.critical.copy(alpha = fillAlpha),
            content = tokens.critical,
            border = tokens.critical.copy(alpha = borderAlpha),
            indicator = tokens.critical,
        )
    }
}

/** 顺序和稳定键由日志来源决定，显示过程仅呈纯文本。 */
public data class IqujiLogEntry(val id: Long, val message: String, val level: String? = null)

/** 可检索可选择复制的极简等宽日志查看面板。 */
@Composable
public fun IqujiLogViewer(
    entries: List<IqujiLogEntry>,
    emptyLabel: String,
    modifier: Modifier = Modifier,
    query: String = "",
) {
    val tokens = IqujiThemeTokens.colors
    val shape = IqujiThemeTokens.shapes.panel
    val matches = entries.filter {
        it.message.contains(query, ignoreCase = true) || it.level?.contains(query, ignoreCase = true) == true
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(tokens.surfaceSubtle, shape)
            .border(IqujiThemeTokens.style.strokeWidth, tokens.hairline, shape)
            .padding(14.dp),
    ) {
        if (matches.isEmpty()) {
            IqujiText(emptyLabel, style = IqujiThemeTokens.typography.bodySmall, color = tokens.muted)
        } else {
            SelectionContainer {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(matches, key = IqujiLogEntry::id) { entry ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.small),
                            verticalAlignment = Alignment.Top,
                        ) {
                            entry.level?.let { lvl ->
                                Box(
                                    modifier = Modifier
                                        .clip(IqujiThemeTokens.shapes.small)
                                        .background(tokens.controlPressed, IqujiThemeTokens.shapes.small)
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                ) {
                                    IqujiText(
                                        text = lvl,
                                        style = IqujiThemeTokens.typography.labelSmall.copy(
                                            fontFamily = FontFamily.Monospace,
                                        ),
                                        color = tokens.muted,
                                    )
                                }
                            }
                            IqujiText(
                                text = entry.message,
                                style = IqujiThemeTokens.typography.bodySmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                ),
                                color = tokens.ink,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }
}

/** 极淡半透明状态横幅，配合细描边与礼貌级无障碍播报。 */
@Composable
public fun IqujiStatusBanner(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    tone: IqujiStatusTone = IqujiStatusTone.Info,
    action: (@Composable () -> Unit)? = null,
) {
    val colors = statusColors(tone)
    val shape = IqujiThemeTokens.shapes.panel
    CompositionLocalProvider(IqujiLocalContentColor provides colors.content) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .clip(shape)
                .background(colors.container, shape)
                .border(IqujiThemeTokens.style.strokeWidth, colors.border, shape)
                .semantics { liveRegion = LiveRegionMode.Polite }
                .padding(IqujiThemeTokens.spacing.large),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.small),
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(colors.indicator, CircleShape),
                )
                IqujiText(
                    text = title,
                    modifier = Modifier.semantics { heading() },
                    style = IqujiThemeTokens.typography.titleSmall,
                    color = colors.content,
                )
            }
            IqujiText(
                text = message,
                style = IqujiThemeTokens.typography.bodyMedium,
                color = colors.content.copy(alpha = 0.88f),
            )
            action?.let {
                Box(Modifier.padding(top = 4.dp)) { it() }
            }
        }
    }
}

/** 极简留白空状态面板。 */
@Composable
public fun IqujiEmptyState(
    title: String,
    modifier: Modifier = Modifier,
    body: String? = null,
    action: (@Composable () -> Unit)? = null,
) {
    val tokens = IqujiThemeTokens.colors
    val shape = IqujiThemeTokens.shapes.panel
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(tokens.surfaceSubtle.copy(alpha = 0.65f), shape)
            .border(IqujiThemeTokens.style.strokeWidth, tokens.hairline, shape)
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.small),
    ) {
        IqujiText(title, Modifier.semantics { heading() }, style = IqujiThemeTokens.typography.titleSmall, color = tokens.ink)
        body?.let { IqujiText(it, style = IqujiThemeTokens.typography.bodySmall, color = tokens.muted) }
        action?.let { Box(Modifier.padding(top = 8.dp)) { it() } }
    }
}

/** 色板选项描述。 */
public data class IqujiColorChoice(val label: String, val color: Color)

/** 以文字和单选语义共同标示色样，带平滑选中环动效。 */
@Composable
public fun IqujiColorPalette(
    options: List<IqujiColorChoice>,
    selected: Color?,
    onSelect: (Color) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = IqujiThemeTokens.colors
    val rowShape = IqujiThemeTokens.shapes.control
    Column(modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.extraSmall)) {
        options.forEach { option ->
            val isSelected = selected == option.color
            val ringWidth by animateDpAsState(
                targetValue = if (isSelected) 2.dp else 0.75.dp,
                animationSpec = MotionDefaults.snappySpring(),
                label = "colorRingWidth",
            )
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(rowShape)
                    .background(if (isSelected) tokens.controlTint else Color.Transparent, rowShape)
                    .heightIn(min = 46.dp)
                    .selectable(isSelected, role = Role.RadioButton, onClick = { onSelect(option.color) })
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.medium),
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .border(ringWidth, if (isSelected) tokens.ink else tokens.hairlineStrong, CircleShape)
                        .padding(3.dp)
                        .clip(CircleShape)
                        .background(option.color, CircleShape),
                )
                IqujiText(
                    text = option.label,
                    style = IqujiThemeTokens.typography.bodyMedium.copy(
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    ),
                    color = tokens.ink,
                    modifier = Modifier.weight(1f),
                )
                if (isSelected) {
                    IqujiText("✓", style = IqujiThemeTokens.typography.labelLarge, color = tokens.accent)
                }
            }
        }
    }
}

/** 解析 CSS 十六进制颜色文本（支持 3、4、6、8 位，末尾支持 Alpha 通道）。 */
public fun IqujiParseHexColor(input: String): Color? {
    val digits = input.trim().removePrefix("#")
    if (digits.length !in setOf(3, 4, 6, 8) || digits.any { it.digitToIntOrNull(16) == null }) return null
    val hex = if (digits.length <= 4) digits.map { "$it$it" }.joinToString("") else digits
    val rgba = hex.padEnd(8, 'f').toLong(16)
    return Color(((rgba ushr 8) or ((rgba and 255) shl 24)).toInt())
}

internal fun formatHexColor(color: Color): String {
    val argb = color.toArgb().toUInt()
    val rgb = (argb and 0xffffffu).toString(16).padStart(6, '0')
    val alpha = (argb shr 24).toString(16).padStart(2, '0')
    return "#" + rgb + if (alpha == "ff") "" else alpha
}

/** 十六进制色值输入与色盘联动的颜色选择器，仅在格式完整合法时回传颜色。 */
@Composable
public fun IqujiColorPicker(
    value: Color,
    onValueChange: (Color) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    palette: List<IqujiColorChoice> = emptyList(),
) {
    val tokens = IqujiThemeTokens.colors
    val canonical = formatHexColor(value)
    var draft by rememberSaveable { mutableStateOf(canonical) }
    var observed by rememberSaveable { mutableStateOf(canonical) }
    if (observed != canonical) {
        observed = canonical
        if (IqujiParseHexColor(draft) != value) draft = canonical
    }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        IqujiFieldShell(
            value = draft,
            onValueChange = { next ->
                draft = next
                IqujiParseHexColor(next)?.let(onValueChange)
            },
            label = label,
            isError = draft.isNotEmpty() && IqujiParseHexColor(draft) == null,
            singleLine = true,
            leading = {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(value, CircleShape)
                        .border(0.75.dp, tokens.hairlineStrong, CircleShape),
                )
            },
        )
        if (palette.isNotEmpty()) {
            IqujiColorPalette(
                options = palette,
                selected = value,
                onSelect = { color ->
                    draft = formatHexColor(color)
                    onValueChange(color)
                },
            )
        }
    }
}
