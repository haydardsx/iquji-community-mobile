package com.iquji.mobile.community.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.unit.dp
import com.iquji.mobile.community.component.core.TimeValue
import com.iquji.mobile.community.component.theme.IqujiThemeTokens
import com.iquji.mobile.community.component.ui.IqujiAvatarGroup
import com.iquji.mobile.community.component.ui.IqujiAvatarItem
import com.iquji.mobile.community.component.ui.IqujiBreadcrumb
import com.iquji.mobile.community.component.ui.IqujiBreadcrumbItem
import com.iquji.mobile.community.component.ui.IqujiButton
import com.iquji.mobile.community.component.ui.IqujiButtonStyle
import com.iquji.mobile.community.component.ui.IqujiCard
import com.iquji.mobile.community.component.ui.IqujiCarousel
import com.iquji.mobile.community.component.ui.IqujiChoice
import com.iquji.mobile.community.component.ui.IqujiDivider
import com.iquji.mobile.community.component.ui.IqujiEmptyState
import com.iquji.mobile.community.component.ui.IqujiFloatingActionButton
import com.iquji.mobile.community.component.ui.IqujiFormStep
import com.iquji.mobile.community.component.ui.IqujiFormSteps
import com.iquji.mobile.community.component.ui.IqujiKeyValueRow
import com.iquji.mobile.community.component.ui.IqujiListItem
import com.iquji.mobile.community.component.ui.IqujiMenuItem
import com.iquji.mobile.community.component.ui.IqujiNoticeBar
import com.iquji.mobile.community.component.ui.IqujiOptionPickerSheet
import com.iquji.mobile.community.component.ui.IqujiPopupMenu
import com.iquji.mobile.community.component.ui.IqujiPullToRefresh
import com.iquji.mobile.community.component.ui.IqujiRangeSlider
import com.iquji.mobile.community.component.ui.IqujiRatingBar
import com.iquji.mobile.community.component.ui.IqujiSectionHeader
import com.iquji.mobile.community.component.ui.IqujiSegmentedSelector
import com.iquji.mobile.community.component.ui.IqujiSideDrawer
import com.iquji.mobile.community.component.ui.IqujiSkeletonListItem
import com.iquji.mobile.community.component.ui.IqujiSnackbarState
import com.iquji.mobile.community.component.ui.IqujiStatCard
import com.iquji.mobile.community.component.ui.IqujiStatusTone
import com.iquji.mobile.community.component.ui.IqujiStickyBottomBar
import com.iquji.mobile.community.component.ui.IqujiSwipeAction
import com.iquji.mobile.community.component.ui.IqujiSwipeActionRow
import com.iquji.mobile.community.component.ui.IqujiTag
import com.iquji.mobile.community.component.ui.IqujiText
import com.iquji.mobile.community.component.ui.IqujiTextArea
import com.iquji.mobile.community.component.ui.IqujiTextField
import com.iquji.mobile.community.component.ui.IqujiTimePickerDialog
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** 场景示例页：将零散组件收敛为 4 个真实业务流展示。 */
@Composable
public fun DemoAppFlowsPage(
    snackbarState: IqujiSnackbarState,
    modifier: Modifier = Modifier,
) {
    var activeFlow by remember { mutableStateOf("wizard") }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        IqujiSegmentedSelector(
            choices = listOf(
                IqujiChoice("wizard", "向导"),
                IqujiChoice("feed", "动态列表"),
                IqujiChoice("metrics", "指标概览"),
                IqujiChoice("workspace", "工作台"),
            ),
            selected = activeFlow,
            onSelected = { activeFlow = it },
        )

        when (activeFlow) {
            "wizard" -> WizardFlowScenario(snackbarState)
            "feed" -> RefreshAndSwipeFeedScenario(snackbarState)
            "metrics" -> MetricsAndCarouselScenario()
            else -> WorkspaceAndDrawerScenario(snackbarState)
        }
    }
}

@Composable
private fun WizardFlowScenario(snackbarState: IqujiSnackbarState) {
    val tokens = IqujiThemeTokens.colors
    val scope = rememberCoroutineScope()
    var stepKey by remember { mutableStateOf("profile") }
    var projectName by remember { mutableStateOf("Weekend Planner") }
    var scheduleTime by remember { mutableStateOf(TimeValue(9, 30)) }
    var environment by remember { mutableStateOf("prod") }
    var releaseNote by remember { mutableStateOf("安排周末活动，确认参与人数和集合时间。") }
    var showTimeDialog by remember { mutableStateOf(false) }
    var showEnvSheet by remember { mutableStateOf(false) }

    val steps = remember {
        listOf(
            IqujiFormStep("profile", "基础配置", subtitle = "应用标识"),
            IqujiFormStep("schedule", "发布窗", subtitle = "时段与环境"),
            IqujiFormStep("confirm", "核对提交", subtitle = "最终确认"),
        )
    }

    IqujiBreadcrumb(
        items = listOf(
            IqujiBreadcrumbItem("org", "社区工作区") { stepKey = "profile" },
            IqujiBreadcrumbItem("release", "发布向导") { stepKey = "schedule" },
            IqujiBreadcrumbItem("curr", steps.first { it.key == stepKey }.label),
        ),
    )

    IqujiCard {
        IqujiFormSteps(
            steps = steps,
            current = stepKey,
            onStepSelected = { stepKey = it },
        )
        IqujiDivider()
        when (stepKey) {
            "profile" -> {
                IqujiTextField(
                    value = projectName,
                    onValueChange = { projectName = it },
                    label = "组件发布名称",
                )
                IqujiTextArea(
                    value = releaseNote,
                    onValueChange = { releaseNote = it },
                    label = "变更摘要",
                    maxLength = 120,
                )
            }
            "schedule" -> {
                IqujiListItem(
                    title = "定时生效时间",
                    subtitle = "点击打开双列毛玻璃时间滚轮",
                    meta = scheduleTime.format24Hour(),
                    showChevron = true,
                    onClick = { showTimeDialog = true },
                )
                IqujiListItem(
                    title = "目标发行渠道",
                    subtitle = "点击底部滚轮选择发行环境",
                    meta = if (environment == "prod") "正式生产" else "灰度测试",
                    showChevron = true,
                    onClick = { showEnvSheet = true },
                )
            }
            else -> {
                IqujiKeyValueRow("项目名称", projectName, copyable = true)
                IqujiKeyValueRow("计划时刻", scheduleTime.format24Hour())
                IqujiKeyValueRow("发行渠道", if (environment == "prod") "正式生产" else "灰度测试")
                IqujiKeyValueRow("摘要长度", "${releaseNote.length} 字")
            }
        }
    }

    IqujiStickyBottomBar(glass = true) {
        val currentIdx = steps.indexOfFirst { it.key == stepKey }.coerceAtLeast(0)
        if (currentIdx > 0) {
            IqujiButton(
                onClick = { stepKey = steps[currentIdx - 1].key },
                style = IqujiButtonStyle.Secondary,
                modifier = Modifier.weight(1f),
            ) {
                IqujiText("上一步")
            }
        }
        IqujiButton(
            onClick = {
                if (currentIdx < steps.lastIndex) {
                    stepKey = steps[currentIdx + 1].key
                } else {
                    scope.launch {
                        snackbarState.showNotice("已完成发布配置：$projectName (${scheduleTime.format24Hour()})")
                    }
                }
            },
            style = IqujiButtonStyle.Primary,
            modifier = Modifier.weight(1f),
        ) {
            IqujiText(if (currentIdx < steps.lastIndex) "下一步" else "提交配置")
        }
    }

    if (showTimeDialog) {
        IqujiTimePickerDialog(
            title = "设置定时发布时刻",
            initialTime = scheduleTime,
            confirmLabel = "应用时间",
            cancelLabel = "取消",
            onConfirm = {
                scheduleTime = it
                showTimeDialog = false
            },
            onDismissRequest = { showTimeDialog = false },
        )
    }

    if (showEnvSheet) {
        IqujiOptionPickerSheet(
            title = "选择发布环境",
            subtitle = "滚动或轻触选项即时定位",
            options = listOf(
                IqujiChoice("canary", "内部开发版"),
                IqujiChoice("beta", "灰度测试通道"),
                IqujiChoice("prod", "正式生产环境"),
            ),
            selectedKey = environment,
            onConfirm = {
                environment = it
                showEnvSheet = false
            },
            onDismissRequest = { showEnvSheet = false },
        )
    }
}

@Composable
private fun RefreshAndSwipeFeedScenario(snackbarState: IqujiSnackbarState) {
    val scope = rememberCoroutineScope()
    var showNotice by remember { mutableStateOf(true) }
    var refreshing by remember { mutableStateOf(false) }
    var skeletonLoading by remember { mutableStateOf(false) }
    val feedItems = remember {
        mutableStateListOf(
            "周末阅读清单已更新",
            "摄影小组分享了新的作品",
            "周六徒步活动开放报名",
            "本周收藏内容已整理",
        )
    }

    LaunchedEffect(refreshing) {
        if (refreshing) {
            delay(1100)
            refreshing = false
            scope.launch { snackbarState.showNotice("动态列表已刷新") }
        }
    }

    if (showNotice) {
        IqujiNoticeBar(
            message = "列表支持下拉刷新与左滑快捷归档 / 删除",
            tone = IqujiStatusTone.Info,
            actionLabel = if (skeletonLoading) "显示内容" else "骨架预览",
            onActionClick = { skeletonLoading = !skeletonLoading },
            dismissible = true,
            onDismiss = { showNotice = false },
        )
    }

    IqujiCard(contentPadding = PaddingValues(10.dp)) {
        Box(modifier = Modifier.fillMaxWidth().height(340.dp)) {
            IqujiPullToRefresh(
                refreshing = refreshing,
                onRefresh = { refreshing = true },
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (skeletonLoading) {
                        repeat(4) { IqujiSkeletonListItem() }
                    } else if (feedItems.isEmpty()) {
                        IqujiEmptyState(
                            title = "暂无待处理通知",
                            body = "点击下方按钮恢复默认示例条目。",
                            action = {
                                IqujiButton(
                                    onClick = { feedItems.add("新同步构建通知 #${feedItems.size + 1}") },
                                    style = IqujiButtonStyle.Secondary,
                                ) { IqujiText("添加一条通知") }
                            },
                        )
                    } else {
                        feedItems.forEachIndexed { idx, title ->
                            IqujiSwipeActionRow(
                                actions = listOf(
                                    IqujiSwipeAction("pin", "置顶") {
                                        scope.launch { snackbarState.showNotice("已置顶: $title") }
                                    },
                                    IqujiSwipeAction("del", "删除", destructive = true) {
                                        feedItems.removeAt(idx)
                                    },
                                ),
                            ) {
                                IqujiListItem(
                                    title = title,
                                    subtitle = "向左轻滑展开快捷操作",
                                    meta = "刚刚",
                                    trailing = {
                                        IqujiTag(
                                            text = if (idx == 0) "最新" else "已读",
                                            tone = if (idx == 0) IqujiStatusTone.Positive else IqujiStatusTone.Neutral,
                                        )
                                    },
                                )
                            }
                        }
                    }
                }
            }
            Box(modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp)) {
                IqujiFloatingActionButton(
                    onClick = { feedItems.add(0, "手动创建动态 #${feedItems.size + 1}") },
                    label = "新建",
                    icon = { IqujiText("+") },
                    glass = true,
                )
            }
        }
    }
}

@Composable
private fun MetricsAndCarouselScenario() {
    val tokens = IqujiThemeTokens.colors
    val members = remember {
        listOf(
            IqujiAvatarItem("m1", ColorPainter(Color(0xFFC81E2B)), "A"),
            IqujiAvatarItem("m2", ColorPainter(Color(0xFF27303F)), "B"),
            IqujiAvatarItem("m3", ColorPainter(Color(0xFF1D4E89)), "C"),
            IqujiAvatarItem("m4", ColorPainter(Color(0xFF1E6F4E)), "D"),
            IqujiAvatarItem("m5", ColorPainter(Color(0xFF7B4F2C)), "E"),
        )
    }

    IqujiCard {
        IqujiSectionHeader(
            title = "实时研发协作团队",
            subtitle = "AvatarGroup 重叠群组展示",
            actionLabel = "在线 5 人",
            onActionClick = {},
        )
        IqujiAvatarGroup(avatars = members, maxVisible = 3)
    }

    IqujiCarousel(pageCount = 3, height = 148.dp) { page ->
        IqujiCard(glass = true) {
            IqujiTag(
                text = when (page) {
                    0 -> "性能基准"
                    1 -> "毛玻璃引擎"
                    else -> "跨端一致"
                },
                tone = IqujiStatusTone.Info,
            )
            IqujiText(
                text = when (page) {
                    0 -> "0 Material3 残留 · 包体与树深度大幅下降"
                    1 -> "RenderNode 零循环采样子图 · 稳定 120Hz"
                    else -> "Android · iOS · Wasm 共用同一套极简语义 API"
                },
                style = IqujiThemeTokens.typography.titleSmall,
                color = tokens.ink,
            )
        }
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.weight(1f)) {
            IqujiStatCard(
                title = "UI 组件覆盖",
                value = "40+",
                delta = "+18",
                tone = IqujiStatusTone.Positive,
                sparkline = listOf(12f, 15f, 18f, 22f, 29f, 40f),
            )
        }
        Box(Modifier.weight(1f)) {
            IqujiStatCard(
                title = "单页崩溃率",
                value = "0.00%",
                delta = "稳定",
                tone = IqujiStatusTone.Neutral,
                sparkline = listOf(4f, 2f, 1f, 0f, 0f, 0f),
            )
        }
    }
}

@Composable
private fun WorkspaceAndDrawerScenario(snackbarState: IqujiSnackbarState) {
    val tokens = IqujiThemeTokens.colors
    val scope = rememberCoroutineScope()
    var showDrawer by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var budgetRange by remember { mutableStateOf(20f..75f) }
    var score by remember { mutableFloatStateOf(4.5f) }
    var selectedWorkspace by remember { mutableStateOf("设计系统组") }

    IqujiCard {
        IqujiSectionHeader(
            title = "工作台抽屉与上下文菜单",
            subtitle = "当前空间：$selectedWorkspace",
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            IqujiButton(
                onClick = { showDrawer = true },
                style = IqujiButtonStyle.Secondary,
                modifier = Modifier.weight(1f),
            ) {
                IqujiText("打开侧边抽屉")
            }
            Box(Modifier.weight(1f)) {
                IqujiButton(
                    onClick = { showMenu = true },
                    style = IqujiButtonStyle.Primary,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    IqujiText("快捷菜单")
                }
                IqujiPopupMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false },
                    items = listOf(
                        IqujiMenuItem("design", "设计系统组", selected = selectedWorkspace == "设计系统组") {
                            selectedWorkspace = "设计系统组"
                        },
                        IqujiMenuItem("mobile", "移动内核组", selected = selectedWorkspace == "移动内核组") {
                            selectedWorkspace = "移动内核组"
                        },
                        IqujiMenuItem("clear", "重置工作区缓存", destructive = true) {
                            scope.launch { snackbarState.showNotice("缓存已重置") }
                        },
                    ),
                )
            }
        }
        IqujiDivider()
        IqujiRangeSlider(
            values = budgetRange,
            onValuesChange = { budgetRange = it },
            valueRange = 0f..100f,
            minSpan = 10f,
            rangeLabel = { "负载阈值区间: ${it.start.toInt()}% – ${it.endInclusive.toInt()}%" },
        )
        IqujiDivider()
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IqujiText("体验满意度评分", style = IqujiThemeTokens.typography.bodyMedium, color = tokens.ink)
            IqujiRatingBar(
                rating = score,
                allowHalf = true,
                onRatingChange = { score = it },
            )
        }
    }

    IqujiSideDrawer(
        visible = showDrawer,
        onDismissRequest = { showDrawer = false },
        header = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.size(32.dp).clip(CircleShape).background(tokens.accent))
                Column {
                    IqujiText("IQuji 控制台", style = IqujiThemeTokens.typography.titleSmall, color = tokens.ink)
                    IqujiText("Community 1.0", style = IqujiThemeTokens.typography.bodySmall, color = tokens.muted)
                }
            }
        },
        footer = {
            IqujiButton(
                onClick = { showDrawer = false },
                style = IqujiButtonStyle.Secondary,
                modifier = Modifier.fillMaxWidth(),
            ) { IqujiText("收起抽屉") }
        },
    ) {
        listOf("组件研发", "质感主题", "多端构建", "文档同步").forEach { item ->
            IqujiListItem(
                title = item,
                showChevron = true,
                onClick = {
                    selectedWorkspace = item
                    showDrawer = false
                },
            )
        }
    }
}
