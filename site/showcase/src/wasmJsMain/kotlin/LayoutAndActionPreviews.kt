import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.unit.dp
import com.iquji.mobile.community.component.ui.IqujiText
import com.iquji.mobile.community.component.ui.IqujiThemeTokens
import com.iquji.mobile.community.component.ui.IqujiAppTopBar
import com.iquji.mobile.community.component.ui.IqujiAvatar
import com.iquji.mobile.community.component.ui.IqujiBottomNavigation
import com.iquji.mobile.community.component.ui.IqujiButton
import com.iquji.mobile.community.component.ui.IqujiButtonStyle
import com.iquji.mobile.community.component.ui.IqujiCard
import com.iquji.mobile.community.component.ui.IqujiChoice
import com.iquji.mobile.community.component.ui.IqujiCountBadge
import com.iquji.mobile.community.component.ui.IqujiDivider
import com.iquji.mobile.community.component.ui.IqujiIconButton
import com.iquji.mobile.community.component.ui.IqujiLocalBackdrop
import com.iquji.mobile.community.component.ui.IqujiLocalSpacing
import com.iquji.mobile.community.component.ui.IqujiScaffold
import com.iquji.mobile.community.component.ui.IqujiSegmentedSelector
import com.iquji.mobile.community.component.ui.IqujiSettingsGroup
import com.iquji.mobile.community.component.ui.IqujiSettingsRow
import com.iquji.mobile.community.component.ui.IqujiKeyValueRow
import com.iquji.mobile.community.component.ui.IqujiStatusBanner
import com.iquji.mobile.community.component.ui.IqujiStatusTone
import com.iquji.mobile.community.component.ui.IqujiStepper
import com.iquji.mobile.community.component.ui.IqujiSwitchRow
import com.iquji.mobile.community.component.ui.IqujiTheme
import com.iquji.mobile.community.component.ui.iqujiBackdropSource
import com.iquji.mobile.community.component.ui.rememberIqujiBackdropState

@Composable
internal fun HeroPhonePreview(
    t: Labels,
    dark: Boolean,
    onDarkChange: (Boolean) -> Unit,
    fontFamily: FontFamily,
) {
    var activeTab by rememberSaveable { mutableStateOf("overview") }
    var filter by rememberSaveable { mutableStateOf("all") }
    var blurEnabled by rememberSaveable { mutableStateOf(true) }
    var count by rememberSaveable { mutableIntStateOf(3) }

    IqujiTheme(darkTheme = dark, config = showcaseThemeConfig(dark, fontFamily)) {
        IqujiScaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = Iphone17ScaffoldInsets,
            topBar = {
                IqujiAppTopBar(
                    title = t("My library", "我的书架"),
                    windowInsets = WindowInsets(top = Iphone17TopSafeInset),
                    actions = {
                        IqujiIconButton(t("Toggle theme", "切换主题"), { onDarkChange(!dark) }, glass = true) {
                            ShowcaseIcon(if (dark) ShowcaseIconKind.Sun else ShowcaseIconKind.Moon)
                        }
                    },
                )
            },
            bottomBar = {
                IqujiBottomNavigation(
                    destinations = listOf(
                        IqujiChoice("overview", t("Overview", "概览")),
                        IqujiChoice("controls", t("Preferences", "设置")),
                    ),
                    selected = activeTab,
                    onSelected = { activeTab = it },
                    windowInsets = WindowInsets(bottom = Iphone17BottomSafeInset),
                ) { item ->
                    ShowcaseIcon(if (item.key == "overview") ShowcaseIconKind.Sparkle else ShowcaseIconKind.Sliders)
                }
            },
        ) { padding ->
            val ambientBackdrop = rememberIqujiBackdropState()
            Box(Modifier.fillMaxSize()) {
                if (IqujiThemeTokens.config.allowsTransparency) {
                    Box(Modifier.fillMaxSize().iqujiBackdropSource(ambientBackdrop)) {
                        PreviewAmbientBackdrop(dark)
                    }
                }
                CompositionLocalProvider(IqujiLocalBackdrop provides ambientBackdrop) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(padding)
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (activeTab == "overview") {
                            IqujiCard(glass = blurEnabled) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    IqujiCountBadge(if (filter == "all") count else 1) {
                                        IqujiAvatar(ColorPainter(IqujiThemeTokens.colors.actionPrimary), t("Reading list", "阅读清单"), Modifier.size(40.dp))
                                    }
                                    Column(Modifier.weight(1f)) {
                                        IqujiText(t("Reading list", "阅读清单"), style = IqujiThemeTokens.typography.titleSmall)
                                        IqujiText(t("Personal collection", "个人收藏"), style = IqujiThemeTokens.typography.bodySmall)
                                    }
                                }
                                IqujiSegmentedSelector(
                                    choices = listOf(IqujiChoice("all", t("All", "全部")), IqujiChoice("active", t("Reading", "在读"))),
                                    selected = filter,
                                    onSelected = { filter = it },
                                )
                                IqujiButton(onClick = { count++; filter = "all" }, modifier = Modifier.fillMaxWidth()) {
                                    IqujiText(t("Add a book ($count)", "添加图书 ($count)"))
                                }
                            }
                            IqujiSettingsGroup {
                                Column(Modifier.padding(horizontal = IqujiThemeTokens.spacing.large)) {
                                    IqujiKeyValueRow(t("City of rain", "雨城来信"), value = "32%")
                                    if (filter == "all") {
                                        IqujiKeyValueRow(t("Wildflowers at dusk", "暮色中的野花"), value = t("Unread", "未读"))
                                        IqujiKeyValueRow(t("A path through the dunes", "沙丘小径"), value = t("Read", "已读"))
                                        repeat(count - 3) { index ->
                                            IqujiKeyValueRow(t("Notebook", "随笔") + " ${index + 1}", value = t("Unread", "未读"))
                                        }
                                    }
                                }
                            }
                        } else {
                            IqujiSettingsGroup(glass = blurEnabled) {
                                IqujiSwitchRow(t("Frosted backdrop", "毛玻璃背景"), blurEnabled, { blurEnabled = it }, Modifier.padding(horizontal = 10.dp))
                                IqujiDivider(Modifier.padding(horizontal = 14.dp))
                                IqujiSwitchRow(t("Dark theme", "深色模式"), dark, onDarkChange, Modifier.padding(horizontal = 10.dp))
                            }
                            IqujiStatusBanner(
                                title = t("Synced", "已同步"),
                                message = t("Your reading list is up to date.", "阅读清单已更新。"),
                                tone = IqujiStatusTone.Positive,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun ScaffoldPreview(t: Labels, dark: Boolean, fontFamily: FontFamily) {
    var tab by rememberSaveable { mutableStateOf("home") }
    IqujiTheme(darkTheme = dark, config = showcaseThemeConfig(dark, fontFamily)) {
        IqujiScaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = Iphone17ScaffoldInsets,
            topBar = {
                IqujiAppTopBar(
                    title = t("Frosted Scaffold", "毛玻璃页面框架"),
                    windowInsets = WindowInsets(top = Iphone17TopSafeInset),
                )
            },
            bottomBar = {
                IqujiBottomNavigation(
                    destinations = listOf(IqujiChoice("home", t("Home", "首页")), IqujiChoice("me", t("Profile", "我的"))),
                    selected = tab,
                    onSelected = { tab = it },
                    windowInsets = WindowInsets(bottom = Iphone17BottomSafeInset),
                ) {
                    ShowcaseIcon(if (it.key == "home") ShowcaseIconKind.Home else ShowcaseIconKind.Profile)
                }
            },
        ) { padding ->
            Box(Modifier.fillMaxSize()) {
                PreviewAmbientBackdrop(dark)
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(padding).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    repeat(6) { idx ->
                        IqujiCard {
                            IqujiText(t("Scrollable card #${idx + 1}", "可滚动卡片 #${idx + 1}"), style = IqujiThemeTokens.typography.titleSmall)
                            IqujiText(t("Scroll beneath the top and bottom frosted bars to inspect blur.", "上下滑动即可观察顶栏与底栏对下方内容的实时高斯模糊。"), style = IqujiThemeTokens.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun CardPreview(t: Labels) {
    var glass by rememberSaveable { mutableStateOf(true) }
    IqujiCard(glass = glass) {
        IqujiText(if (glass) t("Glass card", "毛玻璃半透明卡片") else t("Standard card", "极简纯色细描边卡片"), style = IqujiThemeTokens.typography.titleSmall)
        IqujiText(
            t("Crisp hairline border with soft ambient elevation.", "采用 0.75dp 极细高光边框与轻柔扩散阴影。"),
            style = IqujiThemeTokens.typography.bodySmall,
        )
        IqujiSwitchRow(t("Enable glass layer", "开启毛玻璃透明层"), glass, { glass = it })
    }
}

@Composable
internal fun DividerPreview(t: Labels) {
    IqujiSettingsGroup {
        IqujiSettingsRow(headline = { IqujiText(t("First item", "第一项")) })
        IqujiDivider(Modifier.padding(horizontal = 16.dp))
        IqujiSettingsRow(headline = { IqujiText(t("Second item", "第二项")) })
        IqujiDivider()
        IqujiSettingsRow(headline = { IqujiText(t("Full-bleed separator above", "上方为通栏 0.5dp 细分割线")) })
    }
}

@Composable
internal fun ButtonPreview(t: Labels) {
    var clicks by rememberSaveable { mutableIntStateOf(0) }
    IqujiCard {
        IqujiButton({ clicks++ }, Modifier.fillMaxWidth()) { IqujiText(t("Primary action ($clicks)", "主要操作 ($clicks)")) }
        IqujiButton({ clicks = 0 }, Modifier.fillMaxWidth(), style = IqujiButtonStyle.Secondary) {
            IqujiText(t("Secondary hairline", "次要细描边按钮"))
        }
        IqujiButton({ clicks++ }, Modifier.fillMaxWidth(), style = IqujiButtonStyle.Secondary, glass = true) {
            IqujiText(t("Glass button", "半透明毛玻璃按钮"))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            IqujiButton({ clicks++ }, style = IqujiButtonStyle.Text) { IqujiText(t("Text action", "文本操作")) }
            IqujiButton({}, enabled = false) { IqujiText(t("Disabled", "禁用态")) }
        }
    }
}

@Composable
internal fun IconButtonPreview(t: Labels) {
    var count by rememberSaveable { mutableIntStateOf(1) }
    IqujiCard(glass = true) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
            IqujiIconButton(t("Decrease", "减少"), { if (count > 0) count-- }, enabled = count > 0) {
                ShowcaseIcon(ShowcaseIconKind.Minus)
            }
            IqujiText("$count", style = IqujiThemeTokens.typography.titleMedium)
            IqujiIconButton(t("Increase", "增加"), { count++ }, glass = true) {
                ShowcaseIcon(ShowcaseIconKind.Plus)
            }
            IqujiIconButton(t("Favorite", "收藏"), { count++ }) {
                ShowcaseIcon(ShowcaseIconKind.Star)
            }
        }
    }
}

@Composable
internal fun StepperPreview(t: Labels) {
    var quantity by rememberSaveable { mutableIntStateOf(2) }
    IqujiCard {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            IqujiText(t("Quantity", "购买数量"), style = IqujiThemeTokens.typography.titleSmall)
            IqujiStepper(
                value = quantity,
                onValueChange = { quantity = it },
                minValue = 1,
                maxValue = 10,
                decreaseLabel = t("Decrease", "减少"),
                increaseLabel = t("Increase", "增加"),
            )
        }
    }
}
