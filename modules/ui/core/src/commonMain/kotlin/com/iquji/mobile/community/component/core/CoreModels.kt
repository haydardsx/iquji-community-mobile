package com.iquji.mobile.community.component.core

import androidx.compose.runtime.Immutable

/**
 * 通用选择项数据结构。
 *
 * 适用于单选组、多选列表、下拉框及搜索选择对话框。
 */
@Immutable
public data class ChoiceOption(
    val key: String,
    val label: String,
    val description: String? = null,
    val enabled: Boolean = true,
)

/**
 * 列表或弹出选择器的受控搜索查询状态。
 */
@Immutable
public data class ChoiceFilter(
    val query: String,
    val onQueryChange: (String) -> Unit,
    val label: String,
)

/**
 * 1-based 分页统计快照。
 */
@Immutable
public data class PageMetrics(
    val page: Int,
    val pages: Int,
    val first: Long,
    val last: Long,
)

/** 按关键词过滤选项（不改变已有勾选状态）。 */
public fun filterChoiceOptions(
    options: List<ChoiceOption>,
    filter: ChoiceFilter?,
): List<ChoiceOption> {
    val query = filter?.query.orEmpty()
    if (query.isBlank()) return options
    return options.filter { option ->
        option.label.contains(query, ignoreCase = true) ||
            option.description?.contains(query, ignoreCase = true) == true
    }
}

/** 根据选项可用性与目标勾选状态计算新的已选集合。 */
public fun toggleChoiceKey(
    keys: Set<String>,
    option: ChoiceOption,
    checked: Boolean,
): Set<String> =
    when {
        !option.enabled -> keys
        checked -> keys + option.key
        else -> keys - option.key
    }

/** 计算边界安全、1-based 的分页窗口快照；总数为零时返回全零快照。 */
public fun computePageMetrics(
    page: Int,
    pageSize: Int,
    total: Int,
): PageMetrics {
    require(total >= 0 && pageSize > 0)
    val pages = if (total == 0) 0 else 1 + (total - 1) / pageSize
    if (pages == 0) return PageMetrics(0, 0, 0, 0)
    val current = page.coerceIn(1, pages)
    val start = (current.toLong() - 1) * pageSize + 1
    return PageMetrics(current, pages, start, minOf(total.toLong(), start + pageSize - 1))
}
