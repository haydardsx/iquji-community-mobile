package com.iquji.mobile.community.demo

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.iquji.mobile.community.component.theme.IqujiThemeTokens
import com.iquji.mobile.community.component.ui.IqujiEmptyState
import com.iquji.mobile.community.component.ui.IqujiFilterChip
import com.iquji.mobile.community.component.ui.IqujiSearchField
import com.iquji.mobile.community.component.ui.IqujiSettingsGroup
import com.iquji.mobile.community.component.ui.IqujiSettingsRow
import com.iquji.mobile.community.component.ui.IqujiStatusTone
import com.iquji.mobile.community.component.ui.IqujiTag
import com.iquji.mobile.community.component.ui.IqujiText

/** 组件库分类枚举。 */
public enum class DemoCategory(public val label: String) {
    All("全部"),
    Actions("动作与徽标"),
    Inputs("表单与选择"),
    Pickers("日期与滚轮"),
    Navigation("导航与菜单"),
    Overlays("浮层与提示"),
    Feedback("加载与状态"),
    Data("数据与容器"),
}

/** 组件目录单条索引模型。 */
public data class DemoComponentEntry(
    val id: String,
    val name: String,
    val subtitle: String,
    val category: DemoCategory,
    val tag: String? = null,
)

/** 完整 App UI 组件目录列表（按常用业务分类有序组织）。 */
public val DemoCatalogEntries: List<DemoComponentEntry> = listOf(
    // 1. 动作与徽标
    DemoComponentEntry("button", "按钮与图标按钮", "IqujiButton · IconButton", DemoCategory.Actions),
    DemoComponentEntry("fab", "悬浮动作按钮", "IqujiFloatingActionButton", DemoCategory.Actions, "交互"),
    DemoComponentEntry("chip-tag", "筛选胶囊与状态标签", "IqujiFilterChip · IqujiTag", DemoCategory.Actions, "增强"),
    DemoComponentEntry("badge", "计数微标与红点", "IqujiCountBadge (Dot & Count)", DemoCategory.Actions, "增强"),

    // 2. 表单与选择
    DemoComponentEntry("text-inputs", "文本与密码输入", "IqujiTextField · PasswordField", DemoCategory.Inputs),
    DemoComponentEntry("textarea", "多行文本域与字数统计", "IqujiTextArea", DemoCategory.Inputs, "交互"),
    DemoComponentEntry("otp", "验证码分格输入", "IqujiOneTimeCodeField", DemoCategory.Inputs),
    DemoComponentEntry("dropdown", "下拉选择字段", "IqujiDropdownField", DemoCategory.Inputs),
    DemoComponentEntry("toggles", "开关 · 复选 · 单选", "Switch · Checkbox · Radio", DemoCategory.Inputs),
    DemoComponentEntry("slider", "连续与离散滑块", "IqujiSlider", DemoCategory.Inputs),
    DemoComponentEntry("range-slider", "双端区间滑块", "IqujiRangeSlider", DemoCategory.Inputs, "交互"),
    DemoComponentEntry("stepper-rating", "步进器与星级评分", "IqujiStepper · IqujiRatingBar", DemoCategory.Inputs, "交互"),

    // 3. 日期与滚轮
    DemoComponentEntry("date-picker", "日期选择弹窗", "IqujiDatePickerDialog", DemoCategory.Pickers),
    DemoComponentEntry("time-picker", "滚轮时间选择", "IqujiTimePickerDialog (24/12h)", DemoCategory.Pickers, "交互"),
    DemoComponentEntry("wheel-picker", "单列滚轮与抽屉选择", "IqujiWheelPicker · OptionPickerSheet", DemoCategory.Pickers, "交互"),
    DemoComponentEntry("color-picker", "十六进制与色盘选择", "IqujiColorPicker", DemoCategory.Pickers),

    // 4. 导航与菜单
    DemoComponentEntry("top-bottom-bar", "顶栏 · 胶囊底栏 · 吸底条", "TopBar · BottomNav · StickyBottomBar", DemoCategory.Navigation, "增强"),
    DemoComponentEntry("tabs-segment", "页签与分段选择器", "IqujiNavigationTabs · Segmented", DemoCategory.Navigation),
    DemoComponentEntry("breadcrumb", "面包屑导航", "IqujiBreadcrumb", DemoCategory.Navigation, "交互"),
    DemoComponentEntry("popup-menu", "悬浮上下文菜单", "IqujiPopupMenu", DemoCategory.Navigation, "交互"),
    DemoComponentEntry("side-drawer", "毛玻璃侧边抽屉", "IqujiSideDrawer", DemoCategory.Navigation, "交互"),

    // 5. 浮层与提示
    DemoComponentEntry("dialogs", "玻璃确认与输入弹窗", "ConfirmDialog · InputDialog", DemoCategory.Overlays, "增强"),
    DemoComponentEntry("sheets", "底部通用与动作抽屉", "IqujiModalSheet · ActionSheet", DemoCategory.Overlays, "增强"),
    DemoComponentEntry("snackbar", "轻提示宿主", "IqujiSnackbarHost", DemoCategory.Overlays),
    DemoComponentEntry("tooltip", "长按工具提示", "IqujiTooltip (长按不抢占点击)", DemoCategory.Overlays, "修复"),
    DemoComponentEntry("tour", "新功能锚点引导", "IqujiTourPrompt", DemoCategory.Overlays),
    DemoComponentEntry("selection-dialogs", "搜索与多选弹窗", "SearchDialog · MultiSelectDialog", DemoCategory.Overlays),

    // 6. 加载与状态
    DemoComponentEntry("progress-overlay", "进度条与全屏加载遮罩", "ProgressIndicator · ProgressOverlay", DemoCategory.Feedback, "修复"),
    DemoComponentEntry("pull-refresh", "下拉刷新容器", "IqujiPullToRefresh", DemoCategory.Feedback, "交互"),
    DemoComponentEntry("skeleton", "微光骨架占位", "IqujiSkeletonBlock · ListItem", DemoCategory.Feedback, "交互"),
    DemoComponentEntry("notice-banner", "通告栏与状态横幅", "IqujiNoticeBar · StatusBanner", DemoCategory.Feedback, "交互"),
    DemoComponentEntry("empty-error", "空状态与重试引导", "IqujiEmptyState · ErrorState", DemoCategory.Feedback),

    // 7. 数据与容器
    DemoComponentEntry("form-steps", "分步向导条", "IqujiFormSteps (横/纵双态)", DemoCategory.Data, "重设"),
    DemoComponentEntry("list-kv", "标准列表行与键值对", "IqujiListItem · KeyValueRow", DemoCategory.Data, "交互"),
    DemoComponentEntry("swipe-row", "左滑操作行", "IqujiSwipeActionRow", DemoCategory.Data, "交互"),
    DemoComponentEntry("avatar-group", "头像与堆叠头像组", "IqujiAvatar · AvatarGroup", DemoCategory.Data, "交互"),
    DemoComponentEntry("stat-carousel", "指标 Sparkline 与轮播", "IqujiStatCard · Carousel", DemoCategory.Data, "交互"),
    DemoComponentEntry("table-timeline", "表格 · 时间线 · 折叠 · 日志", "DataTable · Timeline · Log", DemoCategory.Data),
)

/**
 * 清晰分类的组件库目录页：顶部搜索 + 分类胶囊筛选 + 整洁分组列表，点击任意组件进入单组件详情舞台。
 */
@Composable
public fun DemoCatalogDirectory(
    onSelectComponent: (DemoComponentEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = IqujiThemeTokens.colors
    var query by remember { mutableStateOf("") }
    var activeCategory by remember { mutableStateOf(DemoCategory.All) }

    val filtered = remember(query, activeCategory) {
        DemoCatalogEntries.filter { entry ->
            val matchCat = activeCategory == DemoCategory.All || entry.category == activeCategory
            val matchQuery = query.isBlank() ||
                entry.name.contains(query, ignoreCase = true) ||
                entry.subtitle.contains(query, ignoreCase = true) ||
                entry.category.label.contains(query, ignoreCase = true)
            matchCat && matchQuery
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        IqujiSearchField(
            query = query,
            onQueryChange = { query = it },
            label = "检索全部组件 (${DemoCatalogEntries.size} 项)",
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            DemoCategory.entries.forEach { cat ->
                IqujiFilterChip(
                    label = cat.label,
                    selected = activeCategory == cat,
                    onClick = { activeCategory = cat },
                )
            }
        }

        if (filtered.isEmpty()) {
            IqujiEmptyState(
                title = "未找到匹配组件",
                body = "请尝试切换分类标签或调整搜索关键词。",
            )
        } else {
            val grouped = filtered.groupBy { it.category }
            grouped.forEach { (category, entries) ->
                IqujiSettingsGroup(title = category.label) {
                    entries.forEachIndexed { index, entry ->
                        if (index > 0) {
                            com.iquji.mobile.community.component.ui.IqujiDivider(insetStart = 16.dp)
                        }
                        IqujiSettingsRow(
                            headline = { IqujiText(entry.name) },
                            supporting = { IqujiText(entry.subtitle) },
                            trailing = {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    entry.tag?.let { badge ->
                                        IqujiTag(
                                            text = badge,
                                            tone = when (badge) {
                                                "修复", "重设" -> IqujiStatusTone.Positive
                                                "交互" -> IqujiStatusTone.Info
                                                else -> IqujiStatusTone.Neutral
                                            },
                                        )
                                    }
                                    IqujiText("›", color = tokens.subtle)
                                }
                            },
                            onClick = { onSelectComponent(entry) },
                        )
                    }
                }
            }
        }
    }
}
