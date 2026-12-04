import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.iquji.mobile.community.component.ui.IqujiText
import com.iquji.mobile.community.component.ui.IqujiThemeTokens
import com.iquji.mobile.community.component.ui.rememberIqujiSnackbarState
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.unit.dp
import com.iquji.mobile.community.component.ui.IqujiAccordion
import com.iquji.mobile.community.component.ui.IqujiActionSheet
import com.iquji.mobile.community.component.ui.IqujiAppTopBar
import com.iquji.mobile.community.component.ui.IqujiAvatar
import com.iquji.mobile.community.component.ui.IqujiBottomNavigation
import com.iquji.mobile.community.component.ui.IqujiButton
import com.iquji.mobile.community.component.ui.IqujiButtonStyle
import com.iquji.mobile.community.component.ui.IqujiCard
import com.iquji.mobile.community.component.ui.IqujiChoice
import com.iquji.mobile.community.component.ui.IqujiChoiceSearch
import com.iquji.mobile.community.component.ui.IqujiColorChoice
import com.iquji.mobile.community.component.ui.IqujiColorPicker
import com.iquji.mobile.community.component.ui.IqujiConfirmDialog
import com.iquji.mobile.community.component.ui.IqujiCountBadge
import com.iquji.mobile.community.component.ui.IqujiDataTable
import com.iquji.mobile.community.component.ui.IqujiDivider
import com.iquji.mobile.community.component.ui.IqujiEmptyState
import com.iquji.mobile.community.component.ui.IqujiErrorState
import com.iquji.mobile.community.component.ui.IqujiFormStep
import com.iquji.mobile.community.component.ui.IqujiFormStepOrientation
import com.iquji.mobile.community.component.ui.IqujiFormSteps
import com.iquji.mobile.community.component.ui.IqujiIconButton
import com.iquji.mobile.community.component.ui.IqujiLogEntry
import com.iquji.mobile.community.component.ui.IqujiLogViewer
import com.iquji.mobile.community.component.ui.IqujiMultiSelectDialog
import com.iquji.mobile.community.component.ui.IqujiNavigationTabs
import com.iquji.mobile.community.component.ui.IqujiPagination
import com.iquji.mobile.community.component.ui.IqujiProgressIndicator
import com.iquji.mobile.community.component.ui.IqujiProgressOverlay
import com.iquji.mobile.community.component.ui.IqujiRememberTourAnchors
import com.iquji.mobile.community.component.ui.IqujiScaffold
import com.iquji.mobile.community.component.ui.IqujiSearchDialog
import com.iquji.mobile.community.component.ui.IqujiSettingsGroup
import com.iquji.mobile.community.component.ui.IqujiSettingsRow
import com.iquji.mobile.community.component.ui.IqujiSnackbarHost
import com.iquji.mobile.community.component.ui.IqujiStatusBanner
import com.iquji.mobile.community.component.ui.IqujiStatusTone
import com.iquji.mobile.community.component.ui.IqujiSwitchRow
import com.iquji.mobile.community.component.ui.IqujiTableColumn
import com.iquji.mobile.community.component.ui.IqujiTheme
import com.iquji.mobile.community.component.ui.IqujiTimelineEntry
import com.iquji.mobile.community.component.ui.IqujiTimelineItems
import com.iquji.mobile.community.component.ui.IqujiTooltip
import com.iquji.mobile.community.component.ui.IqujiTourAnchor
import com.iquji.mobile.community.component.ui.IqujiTourPrompt
import kotlinx.coroutines.launch

@Composable
internal fun AppTopBarPreview(t: Labels, dark: Boolean, fontFamily: FontFamily) {
    IqujiTheme(darkTheme = dark, config = showcaseThemeConfig(dark, fontFamily)) {
        IqujiScaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = Iphone17ScaffoldInsets,
            topBar = {
                IqujiAppTopBar(
                    title = t("Glass Top Bar", "毛玻璃顶部栏"),
                    navigationIcon = {
                        IqujiIconButton(t("Back", "返回"), {}, glass = true) {
                            ShowcaseIcon(ShowcaseIconKind.Back)
                        }
                    },
                    actions = {
                        IqujiIconButton(t("More", "更多"), {}, glass = true) {
                            ShowcaseIcon(ShowcaseIconKind.More)
                        }
                    },
                    windowInsets = WindowInsets(top = Iphone17TopSafeInset),
                )
            },
        ) { padding ->
            Box(Modifier.fillMaxSize()) {
                PreviewAmbientBackdrop(dark)
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    repeat(6) { idx ->
                        IqujiCard { IqujiText(t("Content row #${idx + 1}", "下方滚动条目 #${idx + 1}")) }
                    }
                }
            }
        }
    }
}

@Composable
internal fun BottomNavigationPreview(t: Labels, dark: Boolean, fontFamily: FontFamily) {
    var selected by rememberSaveable { mutableStateOf("inbox") }
    val items = listOf(
        IqujiChoice("inbox", t("Inbox", "收件箱")),
        IqujiChoice("explore", t("Explore", "发现")),
        IqujiChoice("saved", t("Saved", "收藏")),
    )
    IqujiTheme(darkTheme = dark, config = showcaseThemeConfig(dark, fontFamily)) {
        IqujiScaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = Iphone17ScaffoldInsets,
            bottomBar = {
                IqujiBottomNavigation(
                    destinations = items,
                    selected = selected,
                    onSelected = { selected = it },
                    windowInsets = WindowInsets(bottom = Iphone17BottomSafeInset),
                ) {
                    ShowcaseIcon(
                        when (it.key) {
                            "inbox" -> ShowcaseIconKind.Inbox
                            "explore" -> ShowcaseIconKind.Sparkle
                            else -> ShowcaseIconKind.Star
                        },
                    )
                }
            },
        ) { padding ->
            Box(Modifier.fillMaxSize()) {
                PreviewAmbientBackdrop(dark)
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    IqujiCard {
                        IqujiText(items.first { it.key == selected }.label, style = IqujiThemeTokens.typography.titleMedium)
                        IqujiText(t("Tap tabs below to observe sliding indicator & frosted glass.", "点击底部悬浮胶囊标签查看弹性滑移与背景模糊效果。"), style = IqujiThemeTokens.typography.bodySmall)
                    }
                    repeat(5) { IqujiCard { IqujiText(t("Scrollable feed item", "内容流卡片")) } }
                }
            }
        }
    }
}

@Composable
internal fun NavigationTabsPreview(t: Labels) {
    val tabs = listOf(
        IqujiChoice("all", t("All", "全部")),
        IqujiChoice("layout", t("Layout", "布局")),
        IqujiChoice("forms", t("Forms", "表单")),
        IqujiChoice("overlays", t("Overlays", "弹层")),
    )
    var selected by rememberSaveable { mutableStateOf("all") }
    IqujiCard {
        IqujiNavigationTabs(tabs, selected, { selected = it })
        IqujiText(t("Selected tab: $selected", "当前选中：$selected"), style = IqujiThemeTokens.typography.bodySmall)
    }
}

@Composable
internal fun PaginationPreview(t: Labels) {
    var page by rememberSaveable { mutableIntStateOf(1) }
    IqujiCard {
        IqujiPagination(page, 10, 30, { page = it }, t("Previous", "上一页"), t("Next", "下一页")) { info ->
            IqujiText("${info.page} / ${info.pages}", style = IqujiThemeTokens.typography.labelLarge)
        }
    }
}

@Composable
internal fun ConfirmDialogPreview(t: Labels) {
    var open by remember { mutableStateOf(false) }
    IqujiCard {
        IqujiButton({ open = true }, Modifier.fillMaxWidth()) { IqujiText(t("Open glass dialog", "打开毛玻璃确认框")) }
    }
    if (open) {
        IqujiConfirmDialog(
            title = t("Publish changes?", "发布当前修改？"),
            message = t("Modal surfaces blur underlying backdrop and apply light elevated shadows.", "弹窗开启时自动呈现半透明磨砂层与轻柔阴影。"),
            confirmLabel = t("Confirm", "确认"),
            dismissLabel = t("Cancel", "取消"),
            onConfirm = { open = false },
            onDismissRequest = { open = false },
        )
    }
}

@Composable
internal fun ActionSheetPreview(t: Labels) {
    var open by remember { mutableStateOf(false) }
    IqujiCard {
        IqujiButton({ open = true }, Modifier.fillMaxWidth(), style = IqujiButtonStyle.Secondary) {
            IqujiText(t("Open action sheet", "打开毛玻璃底部操作表"))
        }
    }
    if (open) {
        IqujiActionSheet({ open = false }) {
            IqujiSettingsRow(headline = { IqujiText(t("Share link", "分享链接")) }, onClick = { open = false })
            IqujiDivider(Modifier.padding(horizontal = 16.dp))
            IqujiSettingsRow(headline = { IqujiText(t("Duplicate", "创建副本")) }, onClick = { open = false })
            IqujiDivider(Modifier.padding(horizontal = 16.dp))
            IqujiSettingsRow(headline = { IqujiText(t("Cancel", "取消")) }, onClick = { open = false })
        }
    }
}

@Composable
internal fun MultiSelectDialogPreview(t: Labels) {
    var open by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf(setOf("blur")) }
    val options = listOf(
        IqujiChoice("blur", t("Gaussian blur", "高斯模糊")),
        IqujiChoice("shadow", t("Soft shadow", "轻阴影")),
        IqujiChoice("spring", t("Spring motion", "微动效")),
    )
    IqujiCard {
        IqujiButton({ open = true }, Modifier.fillMaxWidth(), style = IqujiButtonStyle.Secondary) {
            IqujiText(t("Select features (${selected.size})", "选择特性 (${selected.size})"))
        }
    }
    if (open) {
        IqujiMultiSelectDialog(
            options = options,
            selected = selected,
            onSelectionChange = { selected = it },
            onDismissRequest = { open = false },
            title = t("Features", "特性列表"),
            doneLabel = t("Done", "完成"),
            emptyLabel = t("No matches", "无匹配项"),
            search = IqujiChoiceSearch(query, { query = it }, t("Filter", "筛选")),
        )
    }
}

@Composable
internal fun SearchDialogPreview(t: Labels) {
    var open by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var picked by rememberSaveable { mutableStateOf<String?>(null) }
    val options = listOf(
        IqujiChoice("top", t("Top Bar", "顶部栏"), t("Translucent frosted header", "半透明毛玻璃顶栏")),
        IqujiChoice("sheet", t("Action Sheet", "底部抽屉"), t("Spring slide-up sheet", "底部弹出磨砂面板")),
    )
    IqujiCard {
        IqujiButton({ open = true }, Modifier.fillMaxWidth(), style = IqujiButtonStyle.Secondary) {
            IqujiText(t("Open search dialog", "打开搜索弹窗"))
        }
        picked?.let { IqujiText(t("Selected: $it", "已选：$it"), style = IqujiThemeTokens.typography.bodySmall) }
    }
    if (open) {
        IqujiSearchDialog(
            options = options,
            title = t("Quick search", "快速搜索"),
            search = IqujiChoiceSearch(query, { query = it }, t("Search components", "搜索组件")),
            emptyLabel = t("No results", "无结果"),
            closeLabel = t("Close", "关闭"),
            onSelect = { picked = it.label; open = false },
            onDismissRequest = { open = false },
        )
    }
}

@Composable
internal fun SnackbarPreview(t: Labels, dark: Boolean, fontFamily: FontFamily) {
    val snackbar = rememberIqujiSnackbarState()
    val scope = rememberCoroutineScope()
    IqujiTheme(darkTheme = dark, config = showcaseThemeConfig(dark, fontFamily)) {
        IqujiScaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = Iphone17ScaffoldInsets,
            snackbarHost = { IqujiSnackbarHost(snackbar) },
        ) { padding ->
            Box(Modifier.fillMaxSize()) {
                PreviewAmbientBackdrop(dark)
                Box(Modifier.fillMaxSize().padding(padding).padding(16.dp), contentAlignment = Alignment.Center) {
                    IqujiButton({ scope.launch { snackbar.showNotice(t("Changes saved locally", "已保存本地更改")) } }) {
                        IqujiText(t("Show frosted snackbar", "弹出毛玻璃胶囊提示"))
                    }
                }
            }
        }
    }
}

@Composable
internal fun CountBadgePreview(t: Labels) {
    var count by rememberSaveable { mutableIntStateOf(5) }
    IqujiCard {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            IqujiCountBadge(count) {
                IqujiAvatar(ColorPainter(Color(0xFF1D1F23)), t("Messages", "消息"), Modifier.size(48.dp))
            }
            IqujiButton({ count++ }, style = IqujiButtonStyle.Secondary) { IqujiText(t("Add badge", "增加角标")) }
        }
    }
}

@Composable
internal fun ProgressIndicatorPreview(t: Labels) {
    IqujiCard {
        IqujiProgressIndicator(progress = 0.68f, label = t("Sync progress", "同步进度"))
        IqujiDivider()
        IqujiProgressIndicator(label = t("Loading state", "不确定进度"))
    }
}

@Composable
internal fun ProgressOverlayPreview(t: Labels) {
    var open by remember { mutableStateOf(false) }
    IqujiCard {
        IqujiButton({ open = true }, Modifier.fillMaxWidth(), style = IqujiButtonStyle.Secondary) {
            IqujiText(t("Show fullscreen HUD overlay", "打开全屏加载遮罩"))
        }
    }
    if (open) {
        IqujiProgressOverlay(
            progress = 0.72f,
            onDismissRequest = { open = false },
            cancelLabel = t("Cancel", "取消"),
            label = { IqujiText(t("Compiling archives (72%)", "正在同步配置 (72%)")) },
        )
    }
}

@Composable
internal fun EmptyStatePreview(t: Labels) {
    IqujiEmptyState(
        title = t("No drafts yet", "暂无草稿"),
        body = t("Create a draft to preview it here.", "创建新草稿后会显示在此处。"),
        action = { IqujiButton({}, style = IqujiButtonStyle.Secondary) { IqujiText(t("Create draft", "新建草稿")) } },
    )
}

@Composable
internal fun ErrorStatePreview(t: Labels) {
    IqujiErrorState(
        title = t("Connection unavailable", "网络暂不可用"),
        message = t("Check your network and retry.", "请检查网络连接后重试。"),
        retryLabel = t("Retry", "重试"),
        onRetry = {},
    )
}

@Composable
internal fun StatusBannerPreview(t: Labels) {
    var tone by rememberSaveable { mutableStateOf(IqujiStatusTone.Positive) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        IqujiStatusBanner(
            title = t("Status banner", "状态通知横幅"),
            message = t("Subtle translucent fill with hairline border.", "采用低饱和半透明底色与极细描边。"),
            tone = tone,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(IqujiStatusTone.Neutral, IqujiStatusTone.Positive, IqujiStatusTone.Warning, IqujiStatusTone.Critical).forEach { candidate ->
                IqujiButton({ tone = candidate }, style = IqujiButtonStyle.Text) { IqujiText(candidate.name) }
            }
        }
    }
}

@Composable
internal fun TooltipPreview(t: Labels) {
    var taps by remember { mutableIntStateOf(0) }
    IqujiCard {
        IqujiTooltip(t("Long press or hover shows frosted tip", "长按或悬停显示毛玻璃提示")) {
            IqujiButton({ taps++ }, style = IqujiButtonStyle.Secondary) {
                IqujiText(t("Tap ($taps) or long press", "点击 ($taps) / 长按提示"))
            }
        }
    }
}

@Composable
internal fun AvatarPreview(t: Labels) {
    IqujiCard {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            IqujiAvatar(ColorPainter(Color(0xFFCF2634)), t("Accent avatar", "品牌头像"), Modifier.size(48.dp))
            IqujiAvatar(ColorPainter(Color(0xFF1D1F23)), t("Ringed avatar", "描边头像"), Modifier.size(48.dp), borderSize = 2.dp)
        }
    }
}

@Composable
internal fun SettingsGroupPreview(t: Labels) {
    var notify by rememberSaveable { mutableStateOf(true) }
    IqujiSettingsGroup {
        IqujiSwitchRow(t("Notifications", "消息推送"), notify, { notify = it }, Modifier.padding(horizontal = 10.dp))
        IqujiDivider(Modifier.padding(horizontal = 16.dp))
        IqujiSettingsRow(
            headline = { IqujiText(t("Language", "界面语言")) },
            trailing = { IqujiText(t("English", "简体中文")) },
            onClick = {},
        )
    }
}

@Composable
internal fun FormStepsPreview(t: Labels) {
    var step by rememberSaveable { mutableStateOf("review") }
    var vertical by rememberSaveable { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        IqujiCard {
            IqujiFormSteps(
                steps = listOf(
                    IqujiFormStep("edit", t("Details", "基础信息")),
                    IqujiFormStep("review", t("Verify", "安全验证")),
                    IqujiFormStep("done", t("Submit", "完成提交")),
                ),
                current = step,
                onStepSelected = { step = it },
                orientation = if (vertical) IqujiFormStepOrientation.Vertical else IqujiFormStepOrientation.Horizontal,
            )
        }
        IqujiButton({ vertical = !vertical }, style = IqujiButtonStyle.Text) {
            IqujiText(t(if (vertical) "Horizontal orientation" else "Vertical orientation", if (vertical) "切换水平" else "切换纵向"))
        }
    }
}

@Composable
internal fun TimelinePreview(t: Labels) {
    IqujiCard {
        LazyColumn(Modifier.fillMaxWidth().height(160.dp)) {
            IqujiTimelineItems(
                listOf(
                    IqujiTimelineEntry("1", t("Reservation confirmed", "预约已确认"), t("Your time slot is reserved", "已为你预留所选时段"), "10:00", t("Done", "已完成"), IqujiStatusTone.Positive),
                    IqujiTimelineEntry("2", t("Preparing your visit", "正在准备接待"), t("A reminder will arrive before your visit", "到访前将收到提醒"), "14:00", t("Active", "进行中"), IqujiStatusTone.Info),
                ),
            )
        }
    }
}

@Composable
internal fun ColorPickerPreview(t: Labels) {
    var color by remember { mutableStateOf(Color(0xFFCF2634)) }
    IqujiCard {
        IqujiColorPicker(
            value = color,
            onValueChange = { color = it },
            label = t("Accent color", "强调色"),
            palette = listOf(
                IqujiColorChoice(t("Crimson", "深红"), Color(0xFFCF2634)),
                IqujiColorChoice(t("Graphite", "炭黑"), Color(0xFF1D1F23)),
                IqujiColorChoice(t("Slate", "蓝灰"), Color(0xFF1D4E89)),
            ),
        )
    }
}

@Composable
internal fun AccordionPreview(t: Labels) {
    var expanded by rememberSaveable { mutableStateOf(true) }
    IqujiAccordion(t("Smooth expand & collapse", "流畅手风琴展开面板"), expanded, { expanded = it }) {
        IqujiText(t("Content animates smoothly with rotating indicator.", "内容区域与指示箭头同步呈现平滑弹性动画。"), style = IqujiThemeTokens.typography.bodySmall)
    }
}

@Composable
internal fun DataTablePreview(t: Labels) {
    val rows = listOf("IqujiButton" to t("Ready", "已就绪"), "IqujiGlassSurface" to t("Ready", "已就绪"))
    IqujiDataTable(
        columns = listOf(IqujiTableColumn(t("Component", "组件"), 160.dp), IqujiTableColumn(t("State", "状态"), 120.dp)),
        rows = rows,
        key = { it.first },
        modifier = Modifier.fillMaxWidth().height(132.dp),
    ) { item, col ->
        IqujiText(if (col == 0) item.first else item.second, style = IqujiThemeTokens.typography.bodySmall)
    }
}

@Composable
internal fun LogViewerPreview(t: Labels) {
    IqujiLogViewer(
        entries = listOf(
            IqujiLogEntry(1L, "Backdrop blur surface ready", "INFO"),
            IqujiLogEntry(2L, "Spring indicator animation settled", "DEBUG"),
        ),
        emptyLabel = t("No logs", "暂无日志"),
        modifier = Modifier.fillMaxWidth().height(110.dp),
    )
}

@Composable
internal fun TourPromptPreview(t: Labels) {
    val anchors = IqujiRememberTourAnchors()
    var show by remember { mutableStateOf(false) }
    IqujiCard {
        Box(Modifier.IqujiTourAnchor("demo", anchors)) {
            IqujiButton({ show = true }, style = IqujiButtonStyle.Secondary) {
                IqujiText(t("Show tour prompt", "展示锚点引导气泡"))
            }
        }
    }
    if (show) {
        IqujiTourPrompt(anchors, "demo", { show = false }) {
            IqujiText(t("Guided tip", "新手引导浮窗"), style = IqujiThemeTokens.typography.titleSmall)
            IqujiText(t("Positioned relative to the target control.", "自动相对目标控件定位并带有毛玻璃投影。"), style = IqujiThemeTokens.typography.bodySmall)
            IqujiButton({ show = false }, style = IqujiButtonStyle.Secondary) { IqujiText(t("Got it", "知道了")) }
        }
    }
}
