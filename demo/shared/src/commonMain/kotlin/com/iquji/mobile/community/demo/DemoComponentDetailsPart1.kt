package com.iquji.mobile.community.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.iquji.mobile.community.component.core.CalendarDate
import com.iquji.mobile.community.component.core.TimeValue
import com.iquji.mobile.community.component.core.calendarDateToUtcMillis
import com.iquji.mobile.community.component.core.utcMillisToCalendarDate
import com.iquji.mobile.community.component.theme.IqujiThemeTokens
import com.iquji.mobile.community.component.ui.IqujiAppTopBar
import com.iquji.mobile.community.component.ui.IqujiBottomNavigation
import com.iquji.mobile.community.component.ui.IqujiBreadcrumb
import com.iquji.mobile.community.component.ui.IqujiBreadcrumbItem
import com.iquji.mobile.community.component.ui.IqujiButton
import com.iquji.mobile.community.component.ui.IqujiButtonStyle
import com.iquji.mobile.community.component.ui.IqujiCard
import com.iquji.mobile.community.component.ui.IqujiCheckboxRow
import com.iquji.mobile.community.component.ui.IqujiChoice
import com.iquji.mobile.community.component.ui.IqujiColorChoice
import com.iquji.mobile.community.component.ui.IqujiColorPicker
import com.iquji.mobile.community.component.ui.IqujiCountBadge
import com.iquji.mobile.community.component.ui.IqujiDatePickerDialog
import com.iquji.mobile.community.component.ui.IqujiDestination
import com.iquji.mobile.community.component.ui.IqujiDivider
import com.iquji.mobile.community.component.ui.IqujiDropdownField
import com.iquji.mobile.community.component.ui.IqujiFabSize
import com.iquji.mobile.community.component.ui.IqujiFilterChip
import com.iquji.mobile.community.component.ui.IqujiFloatingActionButton
import com.iquji.mobile.community.component.ui.IqujiIconButton
import com.iquji.mobile.community.component.ui.IqujiListItem
import com.iquji.mobile.community.component.ui.IqujiMenuItem
import com.iquji.mobile.community.component.ui.IqujiNavigationTabs
import com.iquji.mobile.community.component.ui.IqujiOneTimeCodeField
import com.iquji.mobile.community.component.ui.IqujiOptionPickerSheet
import com.iquji.mobile.community.component.ui.IqujiPasswordField
import com.iquji.mobile.community.component.ui.IqujiPopupMenu
import com.iquji.mobile.community.component.ui.IqujiRadioGroup
import com.iquji.mobile.community.component.ui.IqujiRangeSlider
import com.iquji.mobile.community.component.ui.IqujiRatingBar
import com.iquji.mobile.community.component.ui.IqujiSegmentedSelector
import com.iquji.mobile.community.component.ui.IqujiSideDrawer
import com.iquji.mobile.community.component.ui.IqujiSlider
import com.iquji.mobile.community.component.ui.IqujiSnackbarState
import com.iquji.mobile.community.component.ui.IqujiStatusTone
import com.iquji.mobile.community.component.ui.IqujiStepper
import com.iquji.mobile.community.component.ui.IqujiStickyBottomBar
import com.iquji.mobile.community.component.ui.IqujiSwitchRow
import com.iquji.mobile.community.component.ui.IqujiTag
import com.iquji.mobile.community.component.ui.IqujiTagStyle
import com.iquji.mobile.community.component.ui.IqujiText
import com.iquji.mobile.community.component.ui.IqujiTextArea
import com.iquji.mobile.community.component.ui.IqujiTextField
import com.iquji.mobile.community.component.ui.IqujiTimePickerDialog
import com.iquji.mobile.community.component.ui.IqujiWheelPicker
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/** 单组件详情舞台（第一部分：动作与徽标、表单与选择、日期与滚轮、导航与菜单）。 */
@Composable
internal fun DemoComponentDetailPart1(
    id: String,
    snackbarState: IqujiSnackbarState,
): Boolean {
    val tokens = IqujiThemeTokens.colors
    val scope = rememberCoroutineScope()
    when (id) {
        "button" -> {
            var enabled by remember { mutableStateOf(true) }
            var glassSecondary by remember { mutableStateOf(true) }
            var clicks by remember { mutableIntStateOf(0) }
            DetailStageCard(
                summary = "极简按压缩放 + 精细边框。主动作采用克制朱砂红，次级按钮支持透明玻璃材质。",
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IqujiButton({ clicks++ }, style = IqujiButtonStyle.Primary, enabled = enabled, modifier = Modifier.weight(1f)) {
                        IqujiText("主按钮")
                    }
                    IqujiButton({ clicks++ }, style = IqujiButtonStyle.Secondary, glass = glassSecondary, enabled = enabled, modifier = Modifier.weight(1f)) {
                        IqujiText("次级按钮")
                    }
                    IqujiButton({ clicks++ }, style = IqujiButtonStyle.Text, enabled = enabled) {
                        IqujiText("文本")
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    IqujiIconButton("操作", onClick = { clicks++ }, enabled = enabled, glass = glassSecondary) {
                        IqujiText("★")
                    }
                    IqujiText("累计点击 $clicks 次", style = IqujiThemeTokens.typography.bodySmall, color = tokens.muted)
                }
            }
            DetailControlsCard {
                IqujiSwitchRow("交互可用状态", checked = enabled, onCheckedChange = { enabled = it })
                IqujiSwitchRow("次级按钮毛玻璃", checked = glassSecondary, onCheckedChange = { glassSecondary = it })
            }
            return true
        }

        "fab" -> {
            var glass by remember { mutableStateOf(false) }
            var fabSize by remember { mutableStateOf(IqujiFabSize.Regular) }
            DetailStageCard(summary = "浮动动作按钮支持紧凑、标准和图文扩展胶囊三种尺度与毛玻璃底板。") {
                Box(Modifier.fillMaxWidth().padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                    IqujiFloatingActionButton(
                        onClick = { scope.launch { snackbarState.showNotice("触发悬浮动作按钮") } },
                        label = "新建内容",
                        icon = { IqujiText("+") },
                        size = fabSize,
                        glass = glass,
                    )
                }
            }
            DetailControlsCard {
                IqujiSegmentedSelector(
                    choices = listOf(
                        IqujiChoice("c", "紧凑"),
                        IqujiChoice("r", "标准"),
                        IqujiChoice("e", "扩展图文"),
                    ),
                    selected = when (fabSize) {
                        IqujiFabSize.Compact -> "c"
                        IqujiFabSize.Extended -> "e"
                        else -> "r"
                    },
                    onSelected = { key ->
                        fabSize = when (key) {
                            "c" -> IqujiFabSize.Compact
                            "e" -> IqujiFabSize.Extended
                            else -> IqujiFabSize.Regular
                        }
                    },
                )
                IqujiSwitchRow("毛玻璃半透明材质", checked = glass, onCheckedChange = { glass = it })
            }
            return true
        }

        "chip-tag" -> {
            var s1 by remember { mutableStateOf(true) }
            var s2 by remember { mutableStateOf(false) }
            var closableVisible by remember { mutableStateOf(true) }
            DetailStageCard(summary = "筛选胶囊 (FilterChip) 负责多选过滤；状态标签 (Tag) 以柔边与语义色承载静态标识与关闭动作。") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IqujiFilterChip("推荐", selected = s1, onClick = { s1 = !s1 })
                    IqujiFilterChip("近期更新", selected = s2, onClick = { s2 = !s2 })
                }
                IqujiDivider()
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IqujiTag("通过", tone = IqujiStatusTone.Positive, style = IqujiTagStyle.Soft)
                    IqujiTag("警告", tone = IqujiStatusTone.Warning, style = IqujiTagStyle.Outline)
                    IqujiTag("严重", tone = IqujiStatusTone.Critical, style = IqujiTagStyle.Solid)
                    if (closableVisible) {
                        IqujiTag("可移除", tone = IqujiStatusTone.Info, onClose = { closableVisible = false })
                    }
                }
            }
            if (!closableVisible) {
                DetailControlsCard {
                    IqujiButton({ closableVisible = true }, style = IqujiButtonStyle.Secondary) {
                        IqujiText("恢复可移除标签")
                    }
                }
            }
            return true
        }

        "badge" -> {
            var count by remember { mutableIntStateOf(6) }
            var dotMode by remember { mutableStateOf(false) }
            DetailStageCard(summary = "支持纯小红点模式与 99+ 封顶计数徽标。") {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.CenterVertically) {
                    IqujiCountBadge(count = count, dot = dotMode) {
                        IqujiIconButton("收件箱", onClick = {}) { IqujiText("✉") }
                    }
                    IqujiCountBadge(count = 128, emphasized = true)
                    IqujiCountBadge(count = count, emphasized = false)
                }
            }
            DetailControlsCard {
                IqujiStepper(value = count, onValueChange = { count = it }, minValue = 0, maxValue = 120)
                IqujiSwitchRow("纯红点模式 (dot)", checked = dotMode, onCheckedChange = { dotMode = it })
            }
            return true
        }

        "text-inputs" -> {
            var name by remember { mutableStateOf("IQuji Mobile") }
            var secret by remember { mutableStateOf("Glass2026") }
            var hasError by remember { mutableStateOf(false) }
            DetailStageCard(summary = "单行输入、一键清除以及内置可见性切换的密码框。") {
                IqujiTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = "组件库名称",
                    isError = hasError,
                    supportingText = if (hasError) "名称不可为空或包含非法字符" else "聚焦后自动切换精细高光边框",
                )
                IqujiPasswordField(
                    value = secret,
                    onValueChange = { secret = it },
                    label = "访问令牌",
                )
            }
            DetailControlsCard {
                IqujiSwitchRow("模拟校验失败态", checked = hasError, onCheckedChange = { hasError = it })
            }
            return true
        }

        "textarea" -> {
            var note by remember { mutableStateOf("支持自适应多行编辑与字数上限统计，超近限额时自动着色提醒。") }
            DetailStageCard(summary = "多行文本域内置等宽字符计数与错误提示槽位。") {
                IqujiTextArea(
                    value = note,
                    onValueChange = { note = it },
                    label = "意见反馈描述",
                    placeholder = "请输入您的使用建议...",
                    maxLength = 100,
                    supportingText = "内容仅用于界面交互验证",
                )
            }
            return true
        }

        "otp" -> {
            var code by remember { mutableStateOf("4281") }
            var errorState by remember { mutableStateOf(false) }
            DetailStageCard(summary = "6 格聚焦高光动态分格，支持连续键入与回退清除。") {
                IqujiOneTimeCodeField(
                    value = code,
                    onValueChange = { code = it },
                    label = "短信动态码",
                    isError = errorState,
                )
            }
            DetailControlsCard {
                IqujiSwitchRow("校验错误边框", checked = errorState, onCheckedChange = { errorState = it })
            }
            return true
        }

        "dropdown" -> {
            var selected by remember { mutableStateOf("auto") }
            val choices = remember {
                listOf(
                    IqujiChoice("auto", "自动跟随系统", "根据系统日夜间模式自动适配"),
                    IqujiChoice("light", "始终浅色玻璃", "高亮纯白与半透明磨砂层"),
                    IqujiChoice("dark", "始终深邃暗夜", "深灰玻璃表面与柔和发丝描边"),
                )
            }
            DetailStageCard(summary = "内置毛玻璃弹出选项浮层与独立 backdrop 隔离。") {
                IqujiDropdownField(choices = choices, selected = selected, onSelected = { selected = it }, label = "主题跟随策略")
            }
            return true
        }

        "toggles" -> {
            var sw by remember { mutableStateOf(true) }
            var chk by remember { mutableStateOf(true) }
            var radio by remember { mutableStateOf("std") }
            DetailStageCard(summary = "胶囊拨片、动画对勾与单选环统一采用极简克制红点缀。") {
                IqujiSwitchRow("启用实时毛玻璃采样", checked = sw, onCheckedChange = { sw = it })
                IqujiCheckboxRow("同步启用平滑圆角 (G2)", checked = chk, onCheckedChange = { chk = it })
                IqujiRadioGroup(
                    choices = listOf(
                        IqujiChoice("std", "标准触感回馈"),
                        IqujiChoice("soft", "轻盈无声过渡"),
                    ),
                    selected = radio,
                    onSelected = { radio = it },
                )
            }
            return true
        }

        "slider" -> {
            var continuous by remember { mutableFloatStateOf(0.65f) }
            var discrete by remember { mutableFloatStateOf(2f) }
            DetailStageCard(summary = "丝滑细轨道 + 拖拽泛光浮标，支持零步进或离散步进量化。") {
                IqujiSlider(continuous, { continuous = it }, 0f..1f, valueLabel = { "透明强度: ${(it * 100).roundToInt()}%" })
                IqujiSlider(discrete, { discrete = it }, 0f..4f, steps = 3, valueLabel = { "分档级别: Lv.${it.roundToInt() + 1}" })
            }
            return true
        }

        "range-slider" -> {
            var range by remember { mutableStateOf(25f..70f) }
            DetailStageCard(summary = "双端滑块独立追踪左右拇指并遵循最小区间 span 防穿插约束。") {
                IqujiRangeSlider(
                    values = range,
                    onValuesChange = { range = it },
                    valueRange = 0f..100f,
                    minSpan = 10f,
                    rangeLabel = { "选取区间: ${it.start.roundToInt()} – ${it.endInclusive.roundToInt()}" },
                )
            }
            return true
        }

        "stepper-rating" -> {
            var stepVal by remember { mutableIntStateOf(3) }
            var rating by remember { mutableFloatStateOf(3.5f) }
            var allowHalf by remember { mutableStateOf(true) }
            DetailStageCard(summary = "步进器与手绘星形评分条：支持半星拖动选分与等宽数字滚动切换。") {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    IqujiText("节点数量", style = IqujiThemeTokens.typography.bodyMedium)
                    IqujiStepper(stepVal, { stepVal = it }, 1, 12)
                }
                IqujiDivider()
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    IqujiText("评分：$rating / 5", style = IqujiThemeTokens.typography.bodyMedium)
                    IqujiRatingBar(rating = rating, allowHalf = allowHalf, onRatingChange = { rating = it })
                }
            }
            DetailControlsCard {
                IqujiSwitchRow("允许半星精度", checked = allowHalf, onCheckedChange = { allowHalf = it })
            }
            return true
        }

        "date-picker" -> {
            var selectedMillis by remember { mutableStateOf<Long?>(calendarDateToUtcMillis(CalendarDate(2026, 12, 18))) }
            var open by remember { mutableStateOf(false) }
            val label = selectedMillis?.let(::utcMillisToCalendarDate)?.let { "${it.year}-${it.month}-${it.day}" } ?: "未选择"
            DetailStageCard(summary = "纯跨平台自研日历弹窗，支持任意日期禁用与背景模糊联动。") {
                IqujiListItem(title = "当前已选日期", meta = label, showChevron = true, onClick = { open = true })
            }
            if (open) {
                IqujiDatePickerDialog(
                    selectedMillis = selectedMillis,
                    onDateSelected = { selectedMillis = it },
                    onDismissRequest = { open = false },
                    confirmLabel = "确认",
                    dismissLabel = "取消",
                    title = "选择上线日期",
                )
            }
            return true
        }

        "time-picker" -> {
            var currentTime by remember { mutableStateOf(TimeValue(14, 45)) }
            var use24Hour by remember { mutableStateOf(true) }
            var open by remember { mutableStateOf(false) }
            DetailStageCard(summary = "双列 / 三列同步惯性滚轮支持 24 小时制与 12 小时上下午切换。") {
                val (hhmm, pm) = currentTime.format12Hour()
                val text = if (use24Hour) currentTime.format24Hour() else "${if (pm) "下午" else "上午"} $hhmm"
                IqujiListItem(title = "当前时刻", meta = text, showChevron = true, onClick = { open = true })
            }
            DetailControlsCard {
                IqujiSwitchRow("使用 24 小时制", checked = use24Hour, onCheckedChange = { use24Hour = it })
            }
            if (open) {
                IqujiTimePickerDialog(
                    title = "选择提醒时刻",
                    initialTime = currentTime,
                    confirmLabel = "应用",
                    cancelLabel = "取消",
                    use24Hour = use24Hour,
                    onConfirm = {
                        currentTime = it
                        open = false
                    },
                    onDismissRequest = { open = false },
                )
            }
            return true
        }

        "wheel-picker" -> {
            val regions = remember {
                listOf(
                    IqujiChoice("bj", "北京节点 · 华北"),
                    IqujiChoice("sh", "上海节点 · 华东"),
                    IqujiChoice("sz", "深圳节点 · 华南"),
                    IqujiChoice("cd", "成都节点 · 西南"),
                    IqujiChoice("hk", "香港节点 · 跨境"),
                )
            }
            var idx by remember { mutableIntStateOf(1) }
            var showSheet by remember { mutableStateOf(false) }
            DetailStageCard(summary = "内联 5 行自动吸附滚轮，以及一键从底部弹出的 OptionPickerSheet。") {
                IqujiWheelPicker(
                    items = regions,
                    selectedIndex = idx,
                    onSelectedIndexChange = { idx = it },
                    itemLabel = { it.label },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            DetailControlsCard {
                IqujiButton({ showSheet = true }, style = IqujiButtonStyle.Secondary, modifier = Modifier.fillMaxWidth()) {
                    IqujiText("弹出底部滚轮选择面板 (${regions[idx].label})")
                }
            }
            if (showSheet) {
                IqujiOptionPickerSheet(
                    title = "切换默认节点",
                    options = regions,
                    selectedKey = regions[idx].key,
                    onConfirm = { key ->
                        idx = regions.indexOfFirst { it.key == key }.coerceAtLeast(0)
                        showSheet = false
                    },
                    onDismissRequest = { showSheet = false },
                )
            }
            return true
        }

        "color-picker" -> {
            var color by remember { mutableStateOf(Color(0xFFC81E2B)) }
            val palette = remember {
                listOf(
                    IqujiColorChoice("朱砂", Color(0xFFC81E2B)),
                    IqujiColorChoice("玄铁", Color(0xFF27303F)),
                    IqujiColorChoice("靛蓝", Color(0xFF1D4E89)),
                    IqujiColorChoice("翠松", Color(0xFF1E6F4E)),
                )
            }
            DetailStageCard(summary = "CSS 十六进制文本输入与色样单选面板双向联动。") {
                IqujiColorPicker(value = color, onValueChange = { color = it }, label = "主题强调色值", palette = palette)
            }
            return true
        }

        "top-bottom-bar" -> {
            var bottomSel by remember { mutableStateOf("home") }
            DetailStageCard(summary = "悬浮毛玻璃顶栏、滑动指示底栏及吸底双动作操作条。") {
                IqujiAppTopBar(title = "示例标题", subtitle = "实时背板模糊")
                IqujiDivider()
                IqujiBottomNavigation(
                    destinations = listOf(
                        IqujiDestination("home", "首页"),
                        IqujiDestination("explore", "发现"),
                        IqujiDestination("me", "设置"),
                    ),
                    selected = bottomSel,
                    onSelected = { bottomSel = it },
                )
                IqujiDivider()
                IqujiStickyBottomBar(glass = true) {
                    IqujiButton({}, style = IqujiButtonStyle.Secondary, modifier = Modifier.weight(1f)) { IqujiText("暂存") }
                    IqujiButton({}, style = IqujiButtonStyle.Primary, modifier = Modifier.weight(1f)) { IqujiText("发布") }
                }
            }
            return true
        }

        "tabs-segment" -> {
            var tab by remember { mutableStateOf("overview") }
            var seg by remember { mutableStateOf("frosted") }
            DetailStageCard(summary = "轻胶囊页签栏适合页面模块切换，分段选择器适合状态开关或模式选择。") {
                IqujiNavigationTabs(
                    destinations = listOf(
                        IqujiChoice("overview", "概览"),
                        IqujiChoice("spec", "规范"),
                        IqujiChoice("logs", "日志"),
                    ),
                    selected = tab,
                    onSelected = { tab = it },
                )
                IqujiSegmentedSelector(
                    choices = listOf(
                        IqujiChoice("frosted", "毛玻璃"),
                        IqujiChoice("minimal", "极简纯色"),
                    ),
                    selected = seg,
                    onSelected = { seg = it },
                )
            }
            return true
        }

        "breadcrumb" -> {
            var depth by remember { mutableIntStateOf(3) }
            val allSteps = remember { listOf("社区", "组件", "导航", "面包屑") }
            DetailStageCard(summary = "横向自适应滚动层级路径条，点击历史节点快速截断回退。") {
                IqujiBreadcrumb(
                    items = allSteps.take(depth).mapIndexed { index, title ->
                        IqujiBreadcrumbItem(
                            key = "b$index",
                            label = title,
                            onClick = if (index < depth - 1) {
                                { depth = index + 1 }
                            } else {
                                null
                            },
                        )
                    },
                )
            }
            DetailControlsCard {
                IqujiButton({ depth = allSteps.size }, style = IqujiButtonStyle.Secondary) {
                    IqujiText("重置为 4 级路径")
                }
            }
            return true
        }

        "popup-menu" -> {
            var expanded by remember { mutableStateOf(false) }
            var lastAction by remember { mutableStateOf("尚未选择") }
            DetailStageCard(summary = "锚点触发紧凑悬浮玻璃菜单，支持选中对勾与危险着色动作。") {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    IqujiText("上次操作：$lastAction", style = IqujiThemeTokens.typography.bodyMedium)
                    Box {
                        IqujiButton({ expanded = true }, style = IqujiButtonStyle.Secondary) {
                            IqujiText("展开菜单 ▾")
                        }
                        IqujiPopupMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            items = listOf(
                                IqujiMenuItem("copy", "复制配置", selected = lastAction == "复制配置") { lastAction = "复制配置" },
                                IqujiMenuItem("share", "导出 JSON", supporting = "兼容社区规范") { lastAction = "导出 JSON" },
                                IqujiMenuItem("del", "清空记录", destructive = true) { lastAction = "清空记录" },
                            ),
                        )
                    }
                }
            }
            return true
        }

        "side-drawer" -> {
            var showDrawer by remember { mutableStateOf(false) }
            DetailStageCard(summary = "全局 Modal 景深模糊联动全高侧边抽屉，点击外部蒙层平滑收起。") {
                IqujiButton({ showDrawer = true }, style = IqujiButtonStyle.Primary) {
                    IqujiText("从左侧展开侧边抽屉")
                }
            }
            IqujiSideDrawer(
                visible = showDrawer,
                onDismissRequest = { showDrawer = false },
                header = {
                    IqujiText("导航工作区", style = IqujiThemeTokens.typography.titleSmall, color = tokens.ink)
                },
                footer = {
                    IqujiButton({ showDrawer = false }, style = IqujiButtonStyle.Secondary, modifier = Modifier.fillMaxWidth()) {
                        IqujiText("完成")
                    }
                },
            ) {
                listOf("主题规范", "令牌目录", "独立底座").forEach { entry ->
                    IqujiListItem(title = entry, showChevron = true, onClick = { showDrawer = false })
                }
            }
            return true
        }

        else -> return false
    }
}

@Composable
internal fun DetailStageCard(
    summary: String,
    content: @Composable () -> Unit,
) {
    val tokens = IqujiThemeTokens.colors
    IqujiCard(glass = false) {
        IqujiText(summary, style = IqujiThemeTokens.typography.bodySmall, color = tokens.muted)
        IqujiDivider()
        content()
    }
}

@Composable
internal fun DetailControlsCard(
    content: @Composable () -> Unit,
) {
    val tokens = IqujiThemeTokens.colors
    IqujiCard(glass = true) {
        IqujiText("交互调节", style = IqujiThemeTokens.typography.labelLarge, color = tokens.ink)
        content()
    }
}
