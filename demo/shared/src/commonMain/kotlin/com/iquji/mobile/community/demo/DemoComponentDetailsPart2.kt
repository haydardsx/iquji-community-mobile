package com.iquji.mobile.community.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.unit.dp
import com.iquji.mobile.community.component.theme.IqujiThemeTokens
import com.iquji.mobile.community.component.ui.IqujiAccordion
import com.iquji.mobile.community.component.ui.IqujiActionItem
import com.iquji.mobile.community.component.ui.IqujiActionSheet
import com.iquji.mobile.community.component.ui.IqujiAvatar
import com.iquji.mobile.community.component.ui.IqujiAvatarGroup
import com.iquji.mobile.community.component.ui.IqujiAvatarItem
import com.iquji.mobile.community.component.ui.IqujiButton
import com.iquji.mobile.community.component.ui.IqujiButtonStyle
import com.iquji.mobile.community.component.ui.IqujiCard
import com.iquji.mobile.community.component.ui.IqujiCarousel
import com.iquji.mobile.community.component.ui.IqujiChoice
import com.iquji.mobile.community.component.ui.IqujiChoiceSearch
import com.iquji.mobile.community.component.ui.IqujiCircularSpinner
import com.iquji.mobile.community.component.ui.IqujiConfirmDialog
import com.iquji.mobile.community.component.ui.IqujiDataTable
import com.iquji.mobile.community.component.ui.IqujiEmptyState
import com.iquji.mobile.community.component.ui.IqujiErrorState
import com.iquji.mobile.community.component.ui.IqujiFormStep
import com.iquji.mobile.community.component.ui.IqujiFormStepOrientation
import com.iquji.mobile.community.component.ui.IqujiFormSteps
import com.iquji.mobile.community.component.ui.IqujiInputDialog
import com.iquji.mobile.community.component.ui.IqujiKeyValueRow
import com.iquji.mobile.community.component.ui.IqujiListItem
import com.iquji.mobile.community.component.ui.IqujiLogEntry
import com.iquji.mobile.community.component.ui.IqujiLogViewer
import com.iquji.mobile.community.component.ui.IqujiModalSheet
import com.iquji.mobile.community.component.ui.IqujiMultiSelectDialog
import com.iquji.mobile.community.component.ui.IqujiNoticeBar
import com.iquji.mobile.community.component.ui.IqujiPagination
import com.iquji.mobile.community.component.ui.IqujiProgressIndicator
import com.iquji.mobile.community.component.ui.IqujiProgressOverlay
import com.iquji.mobile.community.component.ui.IqujiPullToRefresh
import com.iquji.mobile.community.component.ui.IqujiRememberTourAnchors
import com.iquji.mobile.community.component.ui.IqujiSearchDialog
import com.iquji.mobile.community.component.ui.IqujiSegmentedSelector
import com.iquji.mobile.community.component.ui.IqujiSkeletonLine
import com.iquji.mobile.community.component.ui.IqujiSkeletonListItem
import com.iquji.mobile.community.component.ui.IqujiSnackbarState
import com.iquji.mobile.community.component.ui.IqujiStatCard
import com.iquji.mobile.community.component.ui.IqujiStatusBanner
import com.iquji.mobile.community.component.ui.IqujiStatusTone
import com.iquji.mobile.community.component.ui.IqujiSwipeAction
import com.iquji.mobile.community.component.ui.IqujiSwipeActionRow
import com.iquji.mobile.community.component.ui.IqujiSwitchRow
import com.iquji.mobile.community.component.ui.IqujiTableColumn
import com.iquji.mobile.community.component.ui.IqujiText
import com.iquji.mobile.community.component.ui.IqujiTooltip
import com.iquji.mobile.community.component.ui.IqujiTourAnchor
import com.iquji.mobile.community.component.ui.IqujiTourPrompt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** 单组件详情舞台（第二部分：浮层与提示、加载与状态、数据与容器）。 */
@Composable
internal fun DemoComponentDetailPart2(
    id: String,
    snackbarState: IqujiSnackbarState,
): Boolean {
    val tokens = IqujiThemeTokens.colors
    val scope = rememberCoroutineScope()
    when (id) {
        "dialogs" -> {
            var confirmOpen by remember { mutableStateOf(false) }
            var inputOpen by remember { mutableStateOf(false) }
            var currentTitle by remember { mutableStateOf("未命名工作区") }
            DetailStageCard(summary = "毛玻璃确认框与内置输入校验弹窗，触发时底栏和主体内容自动进入柔和景深模糊。") {
                IqujiKeyValueRow("当前输入名称", currentTitle)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IqujiButton({ confirmOpen = true }, style = IqujiButtonStyle.Secondary, modifier = Modifier.weight(1f)) {
                        IqujiText("打开确认弹窗")
                    }
                    IqujiButton({ inputOpen = true }, style = IqujiButtonStyle.Primary, modifier = Modifier.weight(1f)) {
                        IqujiText("打开输入弹窗")
                    }
                }
            }
            if (confirmOpen) {
                IqujiConfirmDialog(
                    onDismissRequest = { confirmOpen = false },
                    title = "发布当前组件变更",
                    message = "确认将更新记录发布到社区组件预览环境？",
                    confirmLabel = "确认发布",
                    dismissLabel = "取消",
                    onConfirm = {
                        confirmOpen = false
                        scope.launch { snackbarState.showNotice("已触发发布确认") }
                    },
                )
            }
            if (inputOpen) {
                IqujiInputDialog(
                    onDismissRequest = { inputOpen = false },
                    title = "重命名工作区",
                    message = "请输入至少 2 个字符的新名称",
                    fieldLabel = "工作区名称",
                    initialValue = currentTitle,
                    placeholder = "例如：Design System",
                    confirmLabel = "保存",
                    dismissLabel = "取消",
                    validate = { if (it.trim().length < 2) "名称不少于 2 个字符" else null },
                    onConfirm = {
                        currentTitle = it.trim()
                        inputOpen = false
                    },
                )
            }
            return true
        }

        "sheets" -> {
            var actionSheetOpen by remember { mutableStateOf(false) }
            var modalSheetOpen by remember { mutableStateOf(false) }
            DetailStageCard(summary = "结构化底部操作列表抽屉与通用自定义内容底部抽屉。") {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IqujiButton({ actionSheetOpen = true }, style = IqujiButtonStyle.Secondary, modifier = Modifier.weight(1f)) {
                        IqujiText("操作列表抽屉")
                    }
                    IqujiButton({ modalSheetOpen = true }, style = IqujiButtonStyle.Primary, modifier = Modifier.weight(1f)) {
                        IqujiText("通用内容抽屉")
                    }
                }
            }
            if (actionSheetOpen) {
                IqujiActionSheet(
                    onDismissRequest = { actionSheetOpen = false },
                    title = "文件导出格式",
                    cancelLabel = "取消",
                    items = listOf(
                        IqujiActionItem("md", "导出 Markdown 规范") { actionSheetOpen = false },
                        IqujiActionItem("pdf", "生成 PDF 归档") { actionSheetOpen = false },
                        IqujiActionItem("clear", "清空本地缓存", destructive = true) { actionSheetOpen = false },
                    ),
                )
            }
            if (modalSheetOpen) {
                IqujiModalSheet(
                    onDismissRequest = { modalSheetOpen = false },
                    title = "毛玻璃自定义底部面板",
                    subtitle = "可放置任意表单、筛选参数或声明条款。",
                ) {
                    IqujiKeyValueRow("框架", "Compose Multiplatform")
                    IqujiKeyValueRow("依赖", "0 Material3")
                    IqujiButton(
                        onClick = { modalSheetOpen = false },
                        style = IqujiButtonStyle.Primary,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    ) { IqujiText("我知道了") }
                }
            }
            return true
        }

        "snackbar" -> {
            DetailStageCard(summary = "悬浮胶囊底部通知宿主，支持带撤销等交互操作并自动按队列串行弹出。") {
                IqujiButton(
                    onClick = {
                        scope.launch {
                            snackbarState.showNotice("配置已保存", actionLabel = "撤销")
                        }
                    },
                    style = IqujiButtonStyle.Primary,
                ) { IqujiText("发送带撤销操作的轻提示") }
            }
            return true
        }

        "tooltip" -> {
            var taps by remember { mutableIntStateOf(0) }
            var forcedVisible by remember { mutableStateOf<Boolean?>(null) }
            DetailStageCard(summary = "修复手势冲突：短按正常响应内部按钮点击，长按（约 380ms）在上方自动翻转弹出毛玻璃工具提示。") {
                Box(Modifier.fillMaxWidth().padding(vertical = 24.dp), contentAlignment = Alignment.Center) {
                    IqujiTooltip(
                        text = "工具提示：已触发长按显示（自动居中翻转）",
                        visible = forcedVisible,
                        onVisibleChange = { shown ->
                            if (forcedVisible != null && !shown) forcedVisible = false
                        },
                    ) {
                        IqujiButton(
                            onClick = { taps++ },
                            style = IqujiButtonStyle.Primary,
                        ) {
                            IqujiText("长按查看提示 · 短按计数 ($taps)")
                        }
                    }
                }
            }
            DetailControlsCard {
                IqujiSwitchRow(
                    label = "常驻预览提示浮层",
                    checked = forcedVisible == true,
                    onCheckedChange = { forcedVisible = if (it) true else null },
                )
            }
            return true
        }

        "tour" -> {
            val anchors = IqujiRememberTourAnchors()
            var showTour by remember { mutableStateOf(false) }
            DetailStageCard(summary = "记录窗口内真实组件坐标并智能避让边界。") {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Box(Modifier.IqujiTourAnchor("tour-target", anchors)) {
                        IqujiButton({ showTour = true }, style = IqujiButtonStyle.Secondary) {
                            IqujiText("目标高亮控件")
                        }
                    }
                    IqujiButton({ showTour = true }, style = IqujiButtonStyle.Primary) {
                        IqujiText("展示引导卡片")
                    }
                }
                if (showTour) {
                    IqujiTourPrompt(anchors, "tour-target", onDismissRequest = { showTour = false }) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            IqujiText("全新导航目录", style = IqujiThemeTokens.typography.titleSmall, color = tokens.ink)
                            IqujiText("所有组件按类别索引，点击可单独调控各参数。", style = IqujiThemeTokens.typography.bodySmall, color = tokens.muted)
                            IqujiButton({ showTour = false }, style = IqujiButtonStyle.Text) {
                                IqujiText("知道了")
                            }
                        }
                    }
                }
            }
            return true
        }

        "selection-dialogs" -> {
            var searchOpen by remember { mutableStateOf(false) }
            var multiOpen by remember { mutableStateOf(false) }
            var searchQuery by remember { mutableStateOf("") }
            var picked by remember { mutableStateOf("ui") }
            var selectedSet by remember { mutableStateOf(setOf("blur", "glass")) }
            val choices = remember {
                listOf(
                    IqujiChoice("shape", "G2 平滑圆角"),
                    IqujiChoice("blur", "实时背景采样模糊"),
                    IqujiChoice("glass", "液态毛玻璃表面"),
                    IqujiChoice("ui", "高阶跨平台组件"),
                )
            }
            DetailStageCard(summary = "检索弹窗与即时多选列表对话框，内部自带搜索过滤不影响已选项。") {
                IqujiKeyValueRow("当前单选", picked)
                IqujiKeyValueRow("当前多选", selectedSet.joinToString(", "))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IqujiButton({ searchOpen = true }, style = IqujiButtonStyle.Secondary, modifier = Modifier.weight(1f)) {
                        IqujiText("打开搜索弹窗")
                    }
                    IqujiButton({ multiOpen = true }, style = IqujiButtonStyle.Primary, modifier = Modifier.weight(1f)) {
                        IqujiText("打开多选弹窗")
                    }
                }
            }
            if (searchOpen) {
                IqujiSearchDialog(
                    options = choices,
                    title = "快速切换模块",
                    search = IqujiChoiceSearch(searchQuery, { searchQuery = it }, "搜索模块关键词"),
                    emptyLabel = "无匹配结果",
                    closeLabel = "关闭",
                    onSelect = {
                        picked = it.key
                        searchOpen = false
                    },
                    onDismissRequest = { searchOpen = false },
                )
            }
            if (multiOpen) {
                IqujiMultiSelectDialog(
                    options = choices,
                    selected = selectedSet,
                    onSelectionChange = { selectedSet = it },
                    onDismissRequest = { multiOpen = false },
                    title = "勾选内置能力",
                    doneLabel = "完成",
                    emptyLabel = "暂无选项",
                )
            }
            return true
        }

        "progress-overlay" -> {
            var progress by remember { mutableFloatStateOf(0.68f) }
            var overlayOpen by remember { mutableStateOf(false) }
            var determinateOverlay by remember { mutableStateOf(true) }

            LaunchedEffect(overlayOpen) {
                if (overlayOpen && !determinateOverlay) {
                    delay(2200)
                    overlayOpen = false
                }
            }

            DetailStageCard(summary = "修复全屏加载层：基于全窗体独立 Dialog 宿主覆盖顶栏与底栏，支持进度条、外部背景模糊和取消按钮。") {
                IqujiCircularSpinner()
                IqujiProgressIndicator(progress = progress, label = "当前同步进度")
                IqujiButton({ overlayOpen = true }, style = IqujiButtonStyle.Primary) {
                    IqujiText("触发真正全屏加载遮罩")
                }
            }
            DetailControlsCard {
                IqujiSwitchRow("确定进度模式 (70% 可取消)", checked = determinateOverlay, onCheckedChange = { determinateOverlay = it })
            }
            if (overlayOpen) {
                IqujiProgressOverlay(
                    progress = if (determinateOverlay) progress else null,
                    label = {
                        IqujiText(
                            if (determinateOverlay) "正在编译组件归档 (${(progress * 100).toInt()}%)" else "正在同步云端校验 (2 秒后自动完成)",
                        )
                    },
                    cancelLabel = "取消",
                    onDismissRequest = { overlayOpen = false },
                )
            }
            return true
        }

        "pull-refresh" -> {
            var refreshing by remember { mutableStateOf(false) }
            var refreshCount by remember { mutableIntStateOf(0) }
            LaunchedEffect(refreshing) {
                if (refreshing) {
                    delay(1000)
                    refreshCount++
                    refreshing = false
                }
            }
            DetailStageCard(summary = "在区域顶部直接下拉松手，悬浮玻璃胶囊呈现阻尼拉动与刷新旋钮。") {
                Box(Modifier.fillMaxWidth().height(210.dp)) {
                    IqujiPullToRefresh(refreshing = refreshing, onRefresh = { refreshing = true }) {
                        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            IqujiListItem("已完成 $refreshCount 次下拉刷新", subtitle = "尝试向下拖拽此列表区域")
                            IqujiListItem("自动回弹弹簧动效", meta = "SnappySpring")
                            IqujiListItem("零卡顿嵌套滚动接管", meta = "60/120fps")
                        }
                    }
                }
            }
            return true
        }

        "skeleton" -> {
            var loading by remember { mutableStateOf(true) }
            DetailStageCard(summary = "柔和微光扫过骨架条纹，平滑替换成实际列表与正文内容。") {
                if (loading) {
                    IqujiSkeletonListItem(showAvatar = true, lines = 2)
                    IqujiSkeletonLine(widthFraction = 0.72f)
                } else {
                    IqujiListItem("数据已加载完成", subtitle = "骨架占位已切换为正常业务卡片", meta = "0.2s")
                }
            }
            DetailControlsCard {
                IqujiSwitchRow("显示微光骨架占位", checked = loading, onCheckedChange = { loading = it })
            }
            return true
        }

        "notice-banner" -> {
            var showNotice by remember { mutableStateOf(true) }
            DetailStageCard(summary = "顶部通告条与多语义状态横幅（支持正/负/预警色温和操作按钮）。") {
                if (showNotice) {
                    IqujiNoticeBar(
                        message = "周末活动开始报名，请选择合适的时间",
                        tone = IqujiStatusTone.Info,
                        actionLabel = "了解",
                        onActionClick = {},
                        dismissible = true,
                        onDismiss = { showNotice = false },
                    )
                }
                IqujiStatusBanner(
                    title = "构建校验通过",
                    message = "全部模块通过 Android / iOS / Wasm 编译验证。",
                    tone = IqujiStatusTone.Positive,
                )
            }
            if (!showNotice) {
                DetailControlsCard {
                    IqujiButton({ showNotice = true }, style = IqujiButtonStyle.Secondary) { IqujiText("重新显示顶部通告条") }
                }
            }
            return true
        }

        "empty-error" -> {
            DetailStageCard(summary = "留白空状态模板与内嵌重试按钮的错误状态卡片。") {
                IqujiEmptyState(title = "暂无待审查记录", body = "系统所有任务均已在当前周期内处理完毕。")
                IqujiErrorState(
                    title = "无法连接到远端节点",
                    message = "请检查网络状态后重试获取实时配置。",
                    retryLabel = "立即重试",
                    onRetry = { scope.launch { snackbarState.showNotice("已重试同步") } },
                )
            }
            return true
        }

        "form-steps" -> {
            val steps = remember {
                listOf(
                    IqujiFormStep("base", "基本信息", subtitle = "填写主体资料"),
                    IqujiFormStep("verify", "身份核验", subtitle = "安全认证环节"),
                    IqujiFormStep("finish", "完成提交", subtitle = "确认清单"),
                )
            }
            var current by remember { mutableStateOf("verify") }
            var orientation by remember { mutableStateOf(IqujiFormStepOrientation.Horizontal) }
            DetailStageCard(summary = "带进度反馈的极简分步向导条：连接进度轨道、已完打勾圆徽标与激活光晕，支持横纵切换。") {
                IqujiFormSteps(
                    steps = steps,
                    current = current,
                    onStepSelected = { current = it },
                    orientation = orientation,
                )
            }
            DetailControlsCard {
                IqujiSegmentedSelector(
                    choices = listOf(IqujiChoice("h", "水平向导条"), IqujiChoice("v", "纵向步骤轴")),
                    selected = if (orientation == IqujiFormStepOrientation.Horizontal) "h" else "v",
                    onSelected = {
                        orientation = if (it == "h") IqujiFormStepOrientation.Horizontal else IqujiFormStepOrientation.Vertical
                    },
                )
            }
            return true
        }

        "list-kv" -> {
            DetailStageCard(summary = "信息流列表条目与支持长按复制的等宽对齐键值对行。") {
                IqujiListItem(
                    title = "系统运行版本",
                    subtitle = "IQuji Community Mobile",
                    meta = "v0.2.0",
                    showChevron = true,
                    onClick = { scope.launch { snackbarState.showNotice("点击列表条目") } },
                )
                IqujiKeyValueRow("Artifact ID", "iquji-community-mobile-component", copyable = true)
                IqujiKeyValueRow("Material3 依赖", "0 bytes (纯净无依赖)", valueColor = tokens.positive)
            }
            return true
        }

        "swipe-row" -> {
            val items = remember { mutableStateListOf("发布流程审批单", "设计规范变更对比") }
            DetailStageCard(summary = "向左滑行展开隐藏操作动作，释放自动弹性吸附停靠。") {
                if (items.isEmpty()) {
                    IqujiButton({ items.add("恢复演示列表条目") }, style = IqujiButtonStyle.Secondary) {
                        IqujiText("恢复列表条")
                    }
                } else {
                    items.forEachIndexed { idx, label ->
                        IqujiSwipeActionRow(
                            actions = listOf(
                                IqujiSwipeAction("top", "置顶") {
                                    scope.launch { snackbarState.showNotice("已置顶：$label") }
                                },
                                IqujiSwipeAction("rm", "删除", destructive = true) {
                                    items.removeAt(idx)
                                },
                            ),
                        ) {
                            IqujiListItem(title = label, subtitle = "尝试向左拖动该行")
                        }
                    }
                }
            }
            return true
        }

        "avatar-group" -> {
            val painters = remember {
                listOf(
                    IqujiAvatarItem("u1", ColorPainter(Color(0xFFC81E2B)), "A"),
                    IqujiAvatarItem("u2", ColorPainter(Color(0xFF27303F)), "B"),
                    IqujiAvatarItem("u3", ColorPainter(Color(0xFF1D4E89)), "C"),
                    IqujiAvatarItem("u4", ColorPainter(Color(0xFF1E6F4E)), "D"),
                )
            }
            DetailStageCard(summary = "单个圆形带边头像以及自动收敛 +N 尾标的协作头像群组。") {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    IqujiAvatar(
                        painter = ColorPainter(tokens.accent),
                        contentDescription = "管理员头像",
                        borderSize = 2.dp,
                        borderColor = tokens.accent,
                        modifier = Modifier.padding(2.dp),
                    )
                    IqujiAvatarGroup(avatars = painters, maxVisible = 3)
                }
            }
            return true
        }

        "stat-carousel" -> {
            DetailStageCard(summary = "内嵌矢量趋势图与渐变的指标统计卡，以及平滑分页轮播容器。") {
                IqujiStatCard(
                    title = "周活跃组件安装量",
                    value = "48,920",
                    delta = "+14.5%",
                    tone = IqujiStatusTone.Positive,
                    sparkline = listOf(18f, 24f, 21f, 30f, 34f, 48f),
                )
                IqujiCarousel(pageCount = 3, height = 110.dp) { page ->
                    IqujiCard(glass = true) {
                        IqujiText("轮播卡片 #${page + 1}", style = IqujiThemeTokens.typography.titleSmall)
                        IqujiText("滑动切换多张毛玻璃卡片，指示条自动伸缩。", style = IqujiThemeTokens.typography.bodySmall, color = tokens.muted)
                    }
                }
            }
            return true
        }

        "table-timeline" -> {
            var expanded by remember { mutableStateOf(false) }
            var page by remember { mutableIntStateOf(1) }
            val rows = remember { listOf("shape" to "G2 圆角", "glass" to "液态玻璃") }
            DetailStageCard(summary = "紧凑表格、分页控栏、可折叠面板及等宽日志输出。") {
                IqujiDataTable(
                    columns = listOf(IqujiTableColumn("模块"), IqujiTableColumn("能力")),
                    rows = rows,
                    key = { it.first },
                    modifier = Modifier.height(110.dp),
                ) { row, colIdx ->
                    IqujiText(if (colIdx == 0) row.first else row.second)
                }
                IqujiPagination(page, 1, 5, { page = it }, "上一页", "下一页") {
                    IqujiText("第 ${it.page}/${it.pages} 页")
                }
                IqujiAccordion(title = "展开查看日志输出", expanded = expanded, onExpandedChange = { expanded = it }) {
                    IqujiLogViewer(
                        entries = listOf(
                            IqujiLogEntry(1L, "Material3 dependency = none", "INFO"),
                            IqujiLogEntry(2L, "All KMP checks passed", "OK"),
                        ),
                        emptyLabel = "无日志",
                        modifier = Modifier.height(84.dp),
                    )
                }
            }
            return true
        }

        else -> return false
    }
}
