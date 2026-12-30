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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.iquji.mobile.community.component.ui.IqujiFabSize
import com.iquji.mobile.community.component.ui.IqujiFloatingActionButton
import com.iquji.mobile.community.component.ui.IqujiInputDialog
import com.iquji.mobile.community.component.ui.IqujiKeyValueRow
import com.iquji.mobile.community.component.ui.IqujiListItem
import com.iquji.mobile.community.component.ui.IqujiMenuItem
import com.iquji.mobile.community.component.ui.IqujiModalSheet
import com.iquji.mobile.community.component.ui.IqujiNoticeBar
import com.iquji.mobile.community.component.ui.IqujiOptionPickerSheet
import com.iquji.mobile.community.component.ui.IqujiPopupMenu
import com.iquji.mobile.community.component.ui.IqujiPullToRefresh
import com.iquji.mobile.community.component.ui.IqujiRangeSlider
import com.iquji.mobile.community.component.ui.IqujiRatingBar
import com.iquji.mobile.community.component.ui.IqujiSectionHeader
import com.iquji.mobile.community.component.ui.IqujiSideDrawer
import com.iquji.mobile.community.component.ui.IqujiSkeletonLine
import com.iquji.mobile.community.component.ui.IqujiSkeletonListItem
import com.iquji.mobile.community.component.ui.IqujiStatCard
import com.iquji.mobile.community.component.ui.IqujiStatusTone
import com.iquji.mobile.community.component.ui.IqujiStickyBottomBar
import com.iquji.mobile.community.component.ui.IqujiSwipeAction
import com.iquji.mobile.community.component.ui.IqujiSwipeActionRow
import com.iquji.mobile.community.component.ui.IqujiTag
import com.iquji.mobile.community.component.ui.IqujiTagStyle
import com.iquji.mobile.community.component.ui.IqujiText
import com.iquji.mobile.community.component.ui.IqujiTextArea
import com.iquji.mobile.community.component.ui.IqujiTimePickerDialog
import com.iquji.mobile.community.component.ui.IqujiWheelPicker
import kotlinx.coroutines.delay

@Composable
internal fun SectionHeaderPreview(t: Labels) {
    IqujiCard {
        IqujiSectionHeader(
            title = t("Recent releases", "最近版本记录"),
            subtitle = t("Updated automatically", "已开启自动构建同步"),
            actionLabel = t("All", "全部"),
            onActionClick = {},
        )
    }
}

@Composable
internal fun StickyBottomBarPreview(t: Labels) {
    IqujiStickyBottomBar(glass = true) {
        IqujiButton({}, style = IqujiButtonStyle.Secondary, modifier = Modifier.weight(1f)) {
            IqujiText(t("Save draft", "存草稿"))
        }
        IqujiButton({}, style = IqujiButtonStyle.Primary, modifier = Modifier.weight(1f)) {
            IqujiText(t("Publish", "确认发布"))
        }
    }
}

@Composable
internal fun FloatingActionButtonPreview(t: Labels) {
    IqujiCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IqujiFloatingActionButton(
                onClick = {},
                label = t("Add", "新建"),
                icon = { IqujiText("+") },
                size = IqujiFabSize.Compact,
            )
            IqujiFloatingActionButton(
                onClick = {},
                label = t("Create", "创建内容"),
                icon = { IqujiText("+") },
                size = IqujiFabSize.Extended,
                glass = true,
            )
        }
    }
}

@Composable
internal fun TagPreview(t: Labels) {
    var visible by remember { mutableStateOf(true) }
    IqujiCard {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IqujiTag(t("Stable", "稳定版"), tone = IqujiStatusTone.Positive, style = IqujiTagStyle.Soft)
            IqujiTag(t("Beta", "测试"), tone = IqujiStatusTone.Warning, style = IqujiTagStyle.Outline)
            if (visible) {
                IqujiTag(t("Tag", "状态"), tone = IqujiStatusTone.Info, onClose = { visible = false })
            }
        }
        if (!visible) {
            IqujiButton({ visible = true }, style = IqujiButtonStyle.Text) {
                IqujiText(t("Reset", "恢复"))
            }
        }
    }
}

@Composable
internal fun TextAreaPreview(t: Labels) {
    var text by remember { mutableStateOf(t("Smooth corner & backdrop blur notes", "多行文本域内置字数计数与边框高亮。")) }
    IqujiCard {
        IqujiTextArea(
            value = text,
            onValueChange = { text = it },
            label = t("Summary", "变更说明"),
            maxLength = 120,
            supportingText = t("Optional details", "支持多行输入"),
        )
    }
}

@Composable
internal fun RangeSliderPreview(t: Labels) {
    var values by remember { mutableStateOf(20f..75f) }
    IqujiCard {
        IqujiRangeSlider(
            values = values,
            onValuesChange = { values = it },
            valueRange = 0f..100f,
            minSpan = 10f,
            rangeLabel = { r -> t("Range: ${r.start.toInt()} - ${r.endInclusive.toInt()}", "数值区间: ${r.start.toInt()} - ${r.endInclusive.toInt()}") },
        )
    }
}

@Composable
internal fun RatingBarPreview(t: Labels) {
    var score by remember { mutableFloatStateOf(4.0f) }
    IqujiCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IqujiText(t("Score: $score / 5", "当前分数: $score / 5"), style = IqujiThemeTokens.typography.bodyMedium)
            IqujiRatingBar(rating = score, allowHalf = true, onRatingChange = { score = it })
        }
    }
}

@Composable
internal fun TimePickerPreview(t: Labels) {
    var time by remember { mutableStateOf(TimeValue(9, 30)) }
    var open by remember { mutableStateOf(false) }
    IqujiCard {
        IqujiListItem(
            title = t("Selected time", "已选时间"),
            meta = time.format24Hour(),
            showChevron = true,
            onClick = { open = true },
        )
    }
    if (open) {
        IqujiTimePickerDialog(
            title = t("Choose time", "选择时间"),
            initialTime = time,
            confirmLabel = t("Confirm", "确认"),
            cancelLabel = t("Cancel", "取消"),
            onConfirm = {
                time = it
                open = false
            },
            onDismissRequest = { open = false },
        )
    }
}

@Composable
internal fun WheelPickerPreview(t: Labels) {
    val options = remember {
        listOf(
            IqujiChoice("bj", t("Beijing", "北京节点")),
            IqujiChoice("sh", t("Shanghai", "上海节点")),
            IqujiChoice("edge", t("Edge", "边缘节点")),
            IqujiChoice("cd", t("Chengdu", "成都节点")),
        )
    }
    IqujiCard {
        var idx by remember { mutableIntStateOf(1) }
        IqujiWheelPicker(
            items = options,
            selectedIndex = idx,
            onSelectedIndexChange = { idx = it },
            itemLabel = { it.label },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
internal fun OptionPickerSheetPreview(t: Labels) {
    val options = remember {
        listOf(
            IqujiChoice("canary", t("Canary", "开发预览版")),
            IqujiChoice("beta", t("Beta", "测试版本")),
            IqujiChoice("stable", t("Stable", "正式稳定版")),
        )
    }
    var picked by remember { mutableStateOf("beta") }
    var open by remember { mutableStateOf(false) }
    IqujiCard {
        IqujiButton({ open = true }, Modifier.fillMaxWidth(), style = IqujiButtonStyle.Secondary) {
            IqujiText(t("Open option sheet ($picked)", "打开底部滚动选择 ($picked)"))
        }
    }
    if (open) {
        IqujiOptionPickerSheet(
            title = t("Release channel", "选择发布渠道"),
            options = options,
            selectedKey = picked,
            onConfirm = {
                picked = it
                open = false
            },
            onDismissRequest = { open = false },
            confirmLabel = t("Confirm", "确认"),
            cancelLabel = t("Cancel", "取消"),
        )
    }
}

@Composable
internal fun BreadcrumbPreview(t: Labels) {
    var count by remember { mutableIntStateOf(3) }
    val nodes = listOf(t("Home", "首页"), t("Components", "组件"), t("Navigation", "导航栏"))
    IqujiCard {
        IqujiBreadcrumb(
            items = nodes.take(count).mapIndexed { i, title ->
                IqujiBreadcrumbItem("n$i", title, onClick = if (i < count - 1) ({ count = i + 1 }) else null)
            },
        )
    }
}

@Composable
internal fun PopupMenuPreview(t: Labels) {
    var expanded by remember { mutableStateOf(false) }
    var current by remember { mutableStateOf(t("Copy config", "复制配置")) }
    IqujiCard {
        Box {
            IqujiButton({ expanded = true }, style = IqujiButtonStyle.Secondary) {
                IqujiText(t("Menu: $current", "操作菜单: $current"))
            }
            IqujiPopupMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                items = listOf(
                    IqujiMenuItem("copy", t("Copy config", "复制配置"), selected = true) { current = t("Copy config", "复制配置") },
                    IqujiMenuItem("export", t("Export spec", "导出配置")) { current = t("Export spec", "导出配置") },
                    IqujiMenuItem("reset", t("Clear cache", "清空缓存"), destructive = true) { current = t("Clear cache", "清空缓存") },
                ),
            )
        }
    }
}

@Composable
internal fun SideDrawerPreview(t: Labels) {
    var open by remember { mutableStateOf(false) }
    IqujiCard {
        IqujiButton({ open = true }, Modifier.fillMaxWidth(), style = IqujiButtonStyle.Secondary) {
            IqujiText(t("Open glass side drawer", "打开毛玻璃侧边抽屉"))
        }
    }
    IqujiSideDrawer(
        visible = open,
        onDismissRequest = { open = false },
        header = { IqujiText(t("Workspace", "工作台导航"), style = IqujiThemeTokens.typography.titleSmall) },
    ) {
        IqujiListItem(t("Components", "组件展示"), showChevron = true, onClick = { open = false })
        IqujiListItem(t("Theme Tokens", "主题设置"), showChevron = true, onClick = { open = false })
    }
}

@Composable
internal fun ModalSheetPreview(t: Labels) {
    var open by remember { mutableStateOf(false) }
    IqujiCard {
        IqujiButton({ open = true }, Modifier.fillMaxWidth(), style = IqujiButtonStyle.Secondary) {
            IqujiText(t("Open custom modal sheet", "打开通用底部抽屉"))
        }
    }
    if (open) {
        IqujiModalSheet(
            onDismissRequest = { open = false },
            title = t("Details panel", "信息面板"),
            subtitle = t("Blurred backdrop with glass card", "打开后自动模糊底层背景"),
        ) {
            IqujiKeyValueRow(t("Dependency", "底层依赖"), t("0 Material3", "零多余依赖"))
            IqujiButton({ open = false }, Modifier.fillMaxWidth().padding(top = 8.dp), style = IqujiButtonStyle.Primary) {
                IqujiText(t("Done", "确认"))
            }
        }
    }
}

@Composable
internal fun InputDialogPreview(t: Labels) {
    var value by remember { mutableStateOf("Community Mobile") }
    var open by remember { mutableStateOf(false) }
    IqujiCard {
        IqujiKeyValueRow(t("Workspace", "名称"), value)
        IqujiButton({ open = true }, Modifier.fillMaxWidth(), style = IqujiButtonStyle.Secondary) {
            IqujiText(t("Open input dialog", "打开输入确认弹窗"))
        }
    }
    if (open) {
        IqujiInputDialog(
            onDismissRequest = { open = false },
            title = t("Rename project", "修改名称"),
            fieldLabel = t("Name", "项目名称"),
            initialValue = value,
            confirmLabel = t("Save", "保存"),
            dismissLabel = t("Cancel", "取消"),
            validate = { if (it.isBlank()) t("Required", "内容不可为空") else null },
            onConfirm = {
                value = it
                open = false
            },
        )
    }
}

@Composable
internal fun PullToRefreshPreview(t: Labels) {
    var refreshing by remember { mutableStateOf(false) }
    var count by remember { mutableIntStateOf(0) }
    LaunchedEffect(refreshing) {
        if (refreshing) {
            delay(900)
            count++
            refreshing = false
        }
    }
    IqujiCard {
        Box(Modifier.fillMaxWidth().height(160.dp)) {
            IqujiPullToRefresh(
                refreshing = refreshing,
                onRefresh = { refreshing = true },
                idleLabel = t("Pull to reload", "下拉更新内容"),
                releaseLabel = t("Release to reload", "放手立即更新"),
                refreshingLabel = t("Updating...", "正在更新"),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    IqujiListItem(t("Updated $count times", "已更新 $count 次"), meta = t("Pull down", "下拉触发"))
                    IqujiListItem(t("Spring damping return", "平滑弹性回弹"), meta = "Core")
                }
            }
        }
    }
}

@Composable
internal fun SkeletonPreview(t: Labels) {
    var loading by remember { mutableStateOf(true) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (loading) {
            IqujiSkeletonListItem(showAvatar = true, lines = 2)
            IqujiSkeletonLine(widthFraction = 0.65f)
        } else {
            IqujiListItem(t("Loaded record", "内容加载完成"), subtitle = t("Skeleton replaced smoothly", "占位态已平滑过渡"))
        }
        IqujiButton({ loading = !loading }, style = IqujiButtonStyle.Secondary) {
            IqujiText(t(if (loading) "Show loaded content" else "Show skeleton", if (loading) "展示真实内容" else "切换骨架占位"))
        }
    }
}

@Composable
internal fun NoticeBarPreview(t: Labels) {
    var shown by remember { mutableStateOf(true) }
    if (shown) {
        IqujiNoticeBar(
            message = t("Weekend activities are open for registration", "周末活动开始报名"),
            tone = IqujiStatusTone.Info,
            actionLabel = t("Details", "查看"),
            onActionClick = {},
            dismissible = true,
            onDismiss = { shown = false },
        )
    } else {
        IqujiButton({ shown = true }, style = IqujiButtonStyle.Secondary) {
            IqujiText(t("Show notice bar", "恢复通告栏"))
        }
    }
}

@Composable
internal fun ListItemPreview(t: Labels) {
    IqujiCard {
        IqujiListItem(
            title = t("IQuji Design System", "极简毛玻璃组件系统"),
            subtitle = t("Zero Material3 runtime footprint", "零多余组件依赖"),
            meta = "v0.2.0",
            showChevron = true,
            onClick = {},
        )
    }
}

@Composable
internal fun KeyValueRowPreview(t: Labels) {
    IqujiCard {
        IqujiKeyValueRow(t("Artifact", "包名"), "iquji-community-mobile-component", copyable = true)
        IqujiKeyValueRow(t("Platform", "支持平台"), "Android · iOS · Wasm")
    }
}

@Composable
internal fun SwipeActionRowPreview(t: Labels) {
    val rows = remember { mutableStateListOf(t("Swipe left for actions", "尝试侧滑展开操作按钮")) }
    if (rows.isEmpty()) {
        IqujiButton({ rows.add(t("Restored swipe row", "已恢复默认滑动条")) }, style = IqujiButtonStyle.Secondary) {
            IqujiText(t("Restore", "恢复"))
        }
    } else {
        rows.forEachIndexed { i, title ->
            IqujiSwipeActionRow(
                actions = listOf(
                    IqujiSwipeAction("pin", t("Pin", "置顶")) {},
                    IqujiSwipeAction("rm", t("Remove", "移除"), destructive = true) { rows.removeAt(i) },
                ),
            ) {
                IqujiListItem(title = title, subtitle = t("Spring reveal drawer", "自带弹性吸附滑出槽"))
            }
        }
    }
}

@Composable
internal fun AvatarGroupPreview(t: Labels) {
    IqujiCard {
        IqujiAvatarGroup(
            avatars = listOf(
                IqujiAvatarItem("a", ColorPainter(Color(0xFFC81E2B)), "A"),
                IqujiAvatarItem("b", ColorPainter(Color(0xFF27303F)), "B"),
                IqujiAvatarItem("c", ColorPainter(Color(0xFF1D4E89)), "C"),
                IqujiAvatarItem("d", ColorPainter(Color(0xFF1E6F4E)), "D"),
            ),
            maxVisible = 3,
        )
    }
}

@Composable
internal fun StatCardPreview(t: Labels) {
    IqujiStatCard(
        title = t("UI Adoption", "组件库集成数"),
        value = "48,920",
        delta = "+14.5%",
        tone = IqujiStatusTone.Positive,
        sparkline = listOf(14f, 19f, 16f, 24f, 32f, 44f),
    )
}

@Composable
internal fun CarouselPreview(t: Labels) {
    IqujiCarousel(pageCount = 3, height = 118.dp) { page ->
        IqujiCard(glass = true) {
            IqujiText(t("Slide ${page + 1}", "内容卡片 ${page + 1}"), style = IqujiThemeTokens.typography.titleSmall)
            IqujiText(
                t("Swipe horizontally to preview pill indicator", "支持平滑翻页与扩展指示点"),
                style = IqujiThemeTokens.typography.bodySmall,
                color = IqujiThemeTokens.colors.muted,
            )
        }
    }
}
