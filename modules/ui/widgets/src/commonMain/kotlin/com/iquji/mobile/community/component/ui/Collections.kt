package com.iquji.mobile.community.component.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.iquji.mobile.community.component.core.ChoiceFilter
import com.iquji.mobile.community.component.core.ChoiceOption
import com.iquji.mobile.community.component.core.CorePagination
import com.iquji.mobile.community.component.core.MotionDefaults
import com.iquji.mobile.community.component.core.PageMetrics
import com.iquji.mobile.community.component.core.computePageMetrics
import com.iquji.mobile.community.component.core.coreClickable
import com.iquji.mobile.community.component.core.filterChoiceOptions
import com.iquji.mobile.community.component.core.toggleChoiceKey

public typealias IqujiChoice = ChoiceOption
public typealias IqujiChoiceSearch = ChoiceFilter
public typealias IqujiPageInfo = PageMetrics

internal fun filterChoices(options: List<IqujiChoice>, search: IqujiChoiceSearch?): List<IqujiChoice> =
    filterChoiceOptions(options, search)

internal fun selectedKeys(keys: Set<String>, option: IqujiChoice, checked: Boolean): Set<String> =
    toggleChoiceKey(keys, option, checked)

internal fun pageInfo(page: Int, pageSize: Int, total: Int): IqujiPageInfo =
    computePageMetrics(page, pageSize, total)

/** 多选对话框：选择即时回传，搜索过滤不影响隐藏已选状态。 */
@Composable
public fun IqujiMultiSelectDialog(
    options: List<IqujiChoice>,
    selected: Set<String>,
    onSelectionChange: (Set<String>) -> Unit,
    onDismissRequest: () -> Unit,
    title: String,
    doneLabel: String,
    emptyLabel: String,
    modifier: Modifier = Modifier,
    search: IqujiChoiceSearch? = null,
) {
    val tokens = IqujiThemeTokens.colors
    val visible = filterChoices(options, search)
    val rowShape = IqujiThemeTokens.shapes.control

    IqujiGlassDialog(onDismissRequest = onDismissRequest, modifier = modifier) {
        IqujiText(title, style = IqujiThemeTokens.typography.titleMedium, color = tokens.ink)
        if (search != null) {
            IqujiSearchField(search.query, search.onQueryChange, search.label)
        }
        if (visible.isEmpty()) {
            IqujiText(emptyLabel, style = IqujiThemeTokens.typography.bodyMedium, color = tokens.muted)
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp),
                verticalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.extraSmall),
            ) {
                items(visible, key = IqujiChoice::key) { choice ->
                    val checked = choice.key in selected
                    val bg by animateColorAsState(
                        targetValue = if (checked) tokens.controlTint else Color.Transparent,
                        animationSpec = MotionDefaults.controlTween(),
                        label = "multiSelectRowBg",
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(rowShape)
                            .background(bg, rowShape)
                            .toggleable(
                                value = checked,
                                enabled = choice.enabled,
                                role = Role.Checkbox,
                                onValueChange = { onSelectionChange(selectedKeys(selected, choice, it)) },
                            )
                            .padding(horizontal = IqujiThemeTokens.spacing.medium, vertical = IqujiThemeTokens.spacing.small + 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.medium),
                    ) {
                        val checkBoxShape = IqujiThemeTokens.shapes.small
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(checkBoxShape)
                                .background(if (checked) tokens.accent else Color.Transparent, checkBoxShape)
                                .border(1.25.dp, if (checked) tokens.accent else tokens.hairlineStrong, checkBoxShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (checked) {
                                IqujiText("✓", style = IqujiThemeTokens.typography.labelSmall, color = tokens.accentContrast)
                            }
                        }
                        Column(Modifier.weight(1f)) {
                            IqujiText(
                                text = choice.label,
                                style = IqujiThemeTokens.typography.bodyMedium,
                                color = if (choice.enabled) tokens.ink else tokens.disabledInk,
                            )
                            choice.description?.let { desc ->
                                IqujiText(desc, style = IqujiThemeTokens.typography.bodySmall, color = tokens.muted)
                            }
                        }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            IqujiButton(onClick = onDismissRequest) { IqujiText(doneLabel) }
        }
    }
}

/** 极简分页控制条，页码从 1 开始；总数为零时上下页按钮自动禁用。 */
@Composable
public fun IqujiPagination(
    page: Int,
    pageSize: Int,
    total: Int,
    onPageChange: (Int) -> Unit,
    previousLabel: String,
    nextLabel: String,
    modifier: Modifier = Modifier,
    summary: @Composable (IqujiPageInfo) -> Unit,
) {
    CorePagination(
        page = page,
        pageSize = pageSize,
        total = total,
        onPageChange = onPageChange,
        modifier = modifier,
        previousButton = { enabled, onClick ->
            IqujiButton(
                onClick = onClick,
                style = IqujiButtonStyle.Secondary,
                enabled = enabled,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            ) { IqujiText(previousLabel) }
        },
        summary = { metrics ->
            Box(contentAlignment = Alignment.Center) {
                summary(metrics)
            }
        },
        nextButton = { enabled, onClick ->
            IqujiButton(
                onClick = onClick,
                style = IqujiButtonStyle.Secondary,
                enabled = enabled,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            ) { IqujiText(nextLabel) }
        },
    )
}

/** 搜索选择毛玻璃对话框：保留宿主搜索词，选中后直接触发回调。 */
@Composable
public fun IqujiSearchDialog(
    options: List<IqujiChoice>,
    title: String,
    search: IqujiChoiceSearch,
    emptyLabel: String,
    closeLabel: String,
    onSelect: (IqujiChoice) -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = IqujiThemeTokens.colors
    val matches = filterChoices(options, search)
    val itemShape = IqujiThemeTokens.shapes.small

    IqujiGlassDialog(onDismissRequest = onDismissRequest, modifier = modifier) {
        IqujiText(title, style = IqujiThemeTokens.typography.titleMedium, color = tokens.ink)
        IqujiSearchField(search.query, search.onQueryChange, search.label)
        if (matches.isEmpty()) {
            IqujiText(emptyLabel, style = IqujiThemeTokens.typography.bodyMedium, color = tokens.muted)
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 300.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                items(matches, key = IqujiChoice::key) { option ->
                    val rowInteractions = remember {
                        androidx.compose.foundation.interaction.MutableInteractionSource()
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(itemShape)
                            .coreClickable(
                                interactionSource = rowInteractions,
                                enabled = option.enabled,
                                role = Role.Button,
                                onClick = { onSelect(option) },
                            )
                            .padding(horizontal = IqujiThemeTokens.spacing.medium, vertical = IqujiThemeTokens.spacing.small + 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            IqujiText(
                                text = option.label,
                                style = IqujiThemeTokens.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = if (option.enabled) tokens.ink else tokens.disabledInk,
                            )
                            option.description?.let { desc ->
                                IqujiText(desc, style = IqujiThemeTokens.typography.bodySmall, color = tokens.muted)
                            }
                        }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            IqujiButton(onClick = onDismissRequest, style = IqujiButtonStyle.Secondary) {
                IqujiText(closeLabel)
            }
        }
    }
}
