package com.iquji.mobile.community.component.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.CollectionInfo
import androidx.compose.ui.semantics.CollectionItemInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collectionInfo
import androidx.compose.ui.semantics.collectionItemInfo
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.iquji.mobile.community.component.core.MotionDefaults
import com.iquji.mobile.community.component.core.coreClickable
import com.iquji.mobile.community.component.glass.softShadow
import com.iquji.mobile.community.component.glass.surfaceFinish

/** 分步导航条排布方向。 */
public enum class IqujiFormStepOrientation { Horizontal, Vertical }

/** 表单分步导航步骤描述。 */
public data class IqujiFormStep(
    val key: String,
    val label: String,
    val enabled: Boolean = true,
    val subtitle: String? = null,
)

/**
 * 极简连续轨道分步引导条：
 * 已完成步显示柔和强调勾号徽标，当前步显示高对比主色光环序号，支持水平连线与垂直分步排布。
 */
@Composable
public fun IqujiFormSteps(
    steps: List<IqujiFormStep>,
    current: String,
    onStepSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    orientation: IqujiFormStepOrientation = IqujiFormStepOrientation.Horizontal,
) {
    if (steps.isEmpty()) return
    val activeIndex = steps.indexOfFirst { it.key == current }.coerceAtLeast(0)
    if (orientation == IqujiFormStepOrientation.Vertical) {
        VerticalFormSteps(steps, activeIndex, onStepSelected, modifier)
    } else {
        HorizontalFormSteps(steps, activeIndex, onStepSelected, modifier)
    }
}

@Composable
private fun HorizontalFormSteps(
    steps: List<IqujiFormStep>,
    activeIndex: Int,
    onStepSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = IqujiThemeTokens.colors
    val targetProgress = if (steps.size <= 1) 0f else activeIndex.toFloat() / (steps.size - 1).toFloat()
    val progress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = MotionDefaults.controlTween(),
        label = "formStepRail",
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .selectableGroup(),
    ) {
        val count = steps.size
        val colWidth = maxWidth / count
        val sidePad = colWidth / 2f
        val trackSpan = (maxWidth - colWidth).coerceAtLeast(0.dp)

        // 连接各步节点圆心的底层极细进度轨道
        if (count > 1) {
            Box(
                modifier = Modifier
                    .padding(top = 15.dp, start = sidePad, end = sidePad)
                    .fillMaxWidth()
                    .height(2.dp)
                    .clip(CircleShape)
                    .background(tokens.hairlineStrong, CircleShape),
            ) {
                Box(
                    modifier = Modifier
                        .width(trackSpan * progress.coerceIn(0f, 1f))
                        .height(2.dp)
                        .clip(CircleShape)
                        .background(tokens.accent, CircleShape),
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth()) {
            steps.forEachIndexed { index, step ->
                val isCompleted = index < activeIndex
                val isActive = index == activeIndex
                val interactions = remember(step.key) { MutableInteractionSource() }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .semantics { selected = isActive }
                        .coreClickable(
                            interactionSource = interactions,
                            enabled = step.enabled,
                            role = Role.Tab,
                            onClick = { onStepSelected(step.key) },
                        )
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    StepCircleBadge(
                        index = index,
                        isCompleted = isCompleted,
                        isActive = isActive,
                        enabled = step.enabled,
                    )
                    IqujiText(
                        text = step.label,
                        style = IqujiThemeTokens.typography.labelMedium.copy(
                            fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium,
                        ),
                        color = when {
                            !step.enabled -> tokens.disabledInk
                            isActive -> tokens.ink
                            isCompleted -> tokens.accent
                            else -> tokens.muted
                        },
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    step.subtitle?.takeIf { it.isNotBlank() }?.let { sub ->
                        IqujiText(
                            text = sub,
                            style = IqujiThemeTokens.typography.labelSmall,
                            color = tokens.subtle,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VerticalFormSteps(
    steps: List<IqujiFormStep>,
    activeIndex: Int,
    onStepSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = IqujiThemeTokens.colors
    Column(modifier = modifier.fillMaxWidth().selectableGroup()) {
        steps.forEachIndexed { index, step ->
            val isCompleted = index < activeIndex
            val isActive = index == activeIndex
            val interactions = remember(step.key) { MutableInteractionSource() }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .semantics { selected = isActive }
                    .coreClickable(
                        interactionSource = interactions,
                        enabled = step.enabled,
                        role = Role.Tab,
                        onClick = { onStepSelected(step.key) },
                    )
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.medium),
            ) {
                Column(
                    modifier = Modifier.fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    StepCircleBadge(
                        index = index,
                        isCompleted = isCompleted,
                        isActive = isActive,
                        enabled = step.enabled,
                    )
                    if (index < steps.lastIndex) {
                        Box(
                            modifier = Modifier
                                .padding(vertical = 4.dp)
                                .width(2.dp)
                                .weight(1f)
                                .clip(CircleShape)
                                .background(if (isCompleted) tokens.accent else tokens.hairlineStrong, CircleShape),
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 4.dp, bottom = if (index < steps.lastIndex) 16.dp else 4.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    IqujiText(
                        text = step.label,
                        style = IqujiThemeTokens.typography.titleSmall.copy(
                            fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium,
                        ),
                        color = when {
                            !step.enabled -> tokens.disabledInk
                            isActive -> tokens.ink
                            isCompleted -> tokens.accent
                            else -> tokens.muted
                        },
                    )
                    step.subtitle?.takeIf { it.isNotBlank() }?.let { sub ->
                        IqujiText(
                            text = sub,
                            style = IqujiThemeTokens.typography.bodySmall,
                            color = tokens.muted,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StepCircleBadge(
    index: Int,
    isCompleted: Boolean,
    isActive: Boolean,
    enabled: Boolean,
) {
    val tokens = IqujiThemeTokens.colors
    val badgeBg by animateColorAsState(
        targetValue = when {
            !enabled -> tokens.disabledFill
            isActive -> tokens.accent
            isCompleted -> tokens.accentSoft
            else -> tokens.surface
        },
        animationSpec = MotionDefaults.controlTween(),
        label = "stepNodeBg",
    )
    val badgeBorder by animateColorAsState(
        targetValue = when {
            !enabled -> tokens.hairline
            isActive -> tokens.accent
            isCompleted -> tokens.accent.copy(alpha = 0.45f)
            else -> tokens.hairlineStrong
        },
        animationSpec = MotionDefaults.controlTween(),
        label = "stepNodeBorder",
    )

    Box(modifier = Modifier.size(32.dp), contentAlignment = Alignment.Center) {
        if (isActive && enabled) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(tokens.accentSoft, CircleShape),
            )
        }
        Box(
            modifier = Modifier
                .size(24.dp)
                .then(if (isActive && enabled) Modifier.softShadow(IqujiShadowLevel.Subtle, CircleShape) else Modifier)
                .clip(CircleShape)
                .background(tokens.surface, CircleShape)
                .background(badgeBg, CircleShape)
                .border(1.dp, badgeBorder, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (isCompleted && enabled) {
                IqujiCheckMarkIcon(color = tokens.accent, modifier = Modifier.size(12.dp))
            } else {
                IqujiText(
                    text = "${index + 1}",
                    style = IqujiThemeTokens.typography.labelSmall.copy(
                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                        fontFeatureSettings = "tnum",
                    ),
                    color = when {
                        !enabled -> tokens.disabledInk
                        isActive -> tokens.accentContrast
                        else -> tokens.muted
                    },
                )
            }
        }
    }
}

/** 数据表格列头宽度定义。 */
public data class IqujiTableColumn(val label: String, val width: Dp = 128.dp)

/** 表头与惰性数据行在同一水平滚动区域对齐，采用细分隔线与平滑圆角面板。 */
@Composable
public fun <T> IqujiDataTable(
    columns: List<IqujiTableColumn>,
    rows: List<T>,
    key: (T) -> String,
    modifier: Modifier = Modifier,
    cell: @Composable (T, Int) -> Unit,
) {
    require(columns.isNotEmpty() && columns.all { it.width > 0.dp })
    val tokens = IqujiThemeTokens.colors
    val shape = IqujiThemeTokens.shapes.panel
    val totalWidth = columns.fold(0.dp) { sum, column -> sum + column.width }

    BoxWithConstraints(
        modifier = modifier
            .softShadow(IqujiShadowLevel.Subtle, shape)
            .clip(shape)
            .background(tokens.surface, shape)
            .surfaceFinish()
            .border(IqujiThemeTokens.style.strokeWidth, tokens.hairline, shape),
    ) {
        val resolvedWidth = maxOf(totalWidth, maxWidth)
        Column(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .width(resolvedWidth)
                .semantics { collectionInfo = CollectionInfo(rows.size + 1, columns.size) },
        ) {
            Row(Modifier.fillMaxWidth().background(tokens.surfaceSubtle)) {
                columns.forEachIndexed { index, column ->
                    IqujiText(
                        text = column.label,
                        modifier = Modifier
                            .then(if (index == columns.lastIndex && resolvedWidth > totalWidth) Modifier.weight(1f) else Modifier.width(column.width))
                            .semantics {
                                heading()
                                collectionItemInfo = CollectionItemInfo(0, 1, index, 1)
                            }
                            .padding(horizontal = IqujiThemeTokens.spacing.medium, vertical = IqujiThemeTokens.spacing.small + 2.dp),
                        style = IqujiThemeTokens.typography.labelLarge,
                        color = tokens.muted,
                    )
                }
            }
            IqujiDivider()
            LazyColumn {
                items(count = rows.size, key = { key(rows[it]) }) { rowIndex ->
                    Column {
                        Row(Modifier.fillMaxWidth()) {
                            columns.forEachIndexed { index, column ->
                                Column(
                                    modifier = Modifier
                                        .then(if (index == columns.lastIndex && resolvedWidth > totalWidth) Modifier.weight(1f) else Modifier.width(column.width))
                                        .semantics {
                                            collectionItemInfo = CollectionItemInfo(rowIndex + 1, 1, index, 1)
                                        }
                                        .padding(horizontal = IqujiThemeTokens.spacing.medium, vertical = IqujiThemeTokens.spacing.medium),
                                ) {
                                    cell(rows[rowIndex], index)
                                }
                            }
                        }
                        if (rowIndex < rows.lastIndex) IqujiDivider()
                    }
                }
            }
        }
    }
}

/** 时间线节点数据项。 */
public data class IqujiTimelineEntry(
    val key: String,
    val title: String,
    val description: String? = null,
    val timestamp: String? = null,
    val status: String? = null,
    val tone: IqujiStatusTone = IqujiStatusTone.Neutral,
)

/** 在宿主 `LazyColumn` 中直接绘制带半透明垂直轨道与微光状态圆点的时间线列表项。 */
public fun LazyListScope.IqujiTimelineItems(entries: List<IqujiTimelineEntry>) {
    itemsIndexed(entries, key = { _, item -> item.key }) { index, item ->
        val tokens = IqujiThemeTokens.colors
        val tone = statusColors(item.tone)
        Row(
            Modifier.fillMaxWidth().drawBehind {
                val x = if (layoutDirection == LayoutDirection.Ltr) 9.dp.toPx() else size.width - 9.dp.toPx()
                if (index < entries.lastIndex) {
                    drawLine(tokens.hairlineStrong, Offset(x, 15.dp.toPx()), Offset(x, size.height), 1.dp.toPx())
                }
                if (index > 0) {
                    drawLine(tokens.hairlineStrong, Offset(x, 0f), Offset(x, 5.dp.toPx()), 1.dp.toPx())
                }
            },
        ) {
            Canvas(Modifier.padding(top = 4.dp).size(18.dp)) {
                drawCircle(tone.indicator.copy(alpha = 0.18f), 7.dp.toPx())
                drawCircle(tone.indicator, 3.8.dp.toPx())
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp, bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.extraSmall),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IqujiText(
                        text = item.title,
                        modifier = Modifier.semantics { heading() }.weight(1f),
                        style = IqujiThemeTokens.typography.titleSmall,
                        color = tokens.ink,
                    )
                    item.status?.let { status ->
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(tone.container, CircleShape)
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                        ) {
                            IqujiText(status, style = IqujiThemeTokens.typography.labelSmall, color = tone.content)
                        }
                    }
                }
                item.timestamp?.let {
                    IqujiText(it, style = IqujiThemeTokens.typography.labelMedium, color = tokens.subtle)
                }
                item.description?.let {
                    IqujiText(it, style = IqujiThemeTokens.typography.bodyMedium, color = tokens.muted)
                }
            }
        }
    }
}
