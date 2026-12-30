package com.iquji.mobile.community.component.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.iquji.mobile.community.component.core.CoreSelectableRow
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
internal fun statusColors(tone: IqujiStatusTone): StatusColors = statusColors(IqujiThemeTokens.colors, tone)

internal fun statusColors(tokens: IqujiColors, tone: IqujiStatusTone): StatusColors {
    val color = when (tone) {
        IqujiStatusTone.Neutral -> return StatusColors(
            container = tokens.surfaceSubtle.copy(alpha = 0.85f),
            content = tokens.muted,
            border = tokens.hairline,
            indicator = tokens.subtle,
        )
        IqujiStatusTone.Info -> tokens.info
        IqujiStatusTone.Positive -> tokens.positive
        IqujiStatusTone.Warning -> tokens.warning
        IqujiStatusTone.Critical -> tokens.critical
    }
    return StatusColors(
        container = color.copy(alpha = if (tokens.isDark) 0.14f else 0.08f),
        content = color,
        border = color.copy(alpha = if (tokens.isDark) 0.28f else 0.18f),
        indicator = color,
    )
}

/** 重要状态同时给出轮廓、符号和可读名称，避免只靠圆点颜色辨认。 */
@Composable
internal fun StatusMark(tone: IqujiStatusTone, color: Color) {
    val name = when (tone) {
        IqujiStatusTone.Neutral -> return
        IqujiStatusTone.Info -> localizedLabel("提示", "Information")
        IqujiStatusTone.Positive -> localizedLabel("成功", "Success")
        IqujiStatusTone.Warning -> localizedLabel("警告", "Warning")
        IqujiStatusTone.Critical -> localizedLabel("错误", "Error")
    }
    Box(Modifier.size(18.dp).semantics { contentDescription = name }, contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(18.dp)) {
            val stroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            val side = size.minDimension
            if (tone == IqujiStatusTone.Warning) {
                val triangle = Path().apply {
                    moveTo(side * 0.5f, side * 0.06f)
                    lineTo(side * 0.96f, side * 0.89f)
                    lineTo(side * 0.04f, side * 0.89f)
                    close()
                }
                drawPath(triangle, color, style = stroke)
            } else {
                drawCircle(color, radius = side * 0.44f, style = stroke)
            }
            if (tone != IqujiStatusTone.Positive) {
                val info = tone == IqujiStatusTone.Info
                val start = if (info) 0.47f else if (tone == IqujiStatusTone.Warning) 0.39f else 0.28f
                val end = if (info) 0.71f else if (tone == IqujiStatusTone.Warning) 0.56f else 0.53f
                drawLine(color, Offset(center.x, side * start), Offset(center.x, side * end), stroke.width, stroke.cap)
                drawCircle(color, 1.dp.toPx(), Offset(center.x, side * if (info) 0.29f else 0.72f))
            }
        }
        if (tone == IqujiStatusTone.Positive) IqujiCheckMarkIcon(color)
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
                StatusMark(tone, colors.indicator)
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
                color = colors.content,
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
            CoreSelectableRow(
                selected = isSelected,
                onClick = { onSelect(option.color) },
                modifier = Modifier.background(if (isSelected) tokens.controlTint else Color.Transparent, rowShape),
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
                    IqujiCheckMarkIcon(color = tokens.accent)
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
