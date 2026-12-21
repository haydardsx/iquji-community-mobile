import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.platform.Font
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.ComposeViewport
import com.iquji.mobile.community.component.theme.GlassConfig
import com.iquji.mobile.community.component.theme.IqujiThemePreset
import com.iquji.mobile.community.component.theme.SpacingPreset
import com.iquji.mobile.community.component.theme.SurfaceStyle
import com.iquji.mobile.community.component.theme.ThemeConfig
import com.iquji.mobile.community.component.theme.TypographyConfig
import com.iquji.mobile.community.component.ui.IqujiLocalBackdrop
import com.iquji.mobile.community.component.ui.IqujiTheme
import com.iquji.mobile.community.component.ui.IqujiThemeTokens
import com.iquji.mobile.community.component.ui.iqujiBackdropSource
import com.iquji.mobile.community.component.ui.rememberIqujiBackdropState

@OptIn(kotlin.js.ExperimentalWasmJsInterop::class)
private fun isChinese(): Boolean = js("document.documentElement.lang === 'zh-CN'")

@OptIn(kotlin.js.ExperimentalWasmJsInterop::class)
private fun requestedComponent(): String =
    js("new URLSearchParams(location.search).get('component') || new URLSearchParams(location.search).get('section') || 'hero'")

@OptIn(kotlin.js.ExperimentalWasmJsInterop::class)
private fun requestedDarkTheme(): Boolean =
    js("document.documentElement.dataset.theme === 'dark'")

@OptIn(kotlin.js.ExperimentalWasmJsInterop::class)
private fun onFontReady(callback: () -> Unit): Unit =
    js("(window.__iqujiFontReady || Promise.resolve()).finally(() => callback())")

@OptIn(kotlin.js.ExperimentalWasmJsInterop::class)
private fun loadedFontLength(): Int =
    js("window.__iqujiFontBytes ? window.__iqujiFontBytes.length : -1")

@OptIn(kotlin.js.ExperimentalWasmJsInterop::class)
private fun loadedFontWordAt(byteOffset: Int): Int =
    js("(window.__iqujiFontBytes[byteOffset] | (window.__iqujiFontBytes[byteOffset + 1] << 8) | (window.__iqujiFontBytes[byteOffset + 2] << 16) | (window.__iqujiFontBytes[byteOffset + 3] << 24))")

@OptIn(kotlin.js.ExperimentalWasmJsInterop::class)
private fun loadedFontByteAt(byteOffset: Int): Int =
    js("window.__iqujiFontBytes[byteOffset]")

@OptIn(kotlin.js.ExperimentalWasmJsInterop::class)
private fun subscribeThemeMessages(update: (Boolean, String, String, String, Int, String, Boolean, Int) -> Unit): Unit =
    js("window.__iqujiSubscribeTheme(update)")

@OptIn(kotlin.js.ExperimentalWasmJsInterop::class)
private fun prefersReducedMotion(): Boolean = js("matchMedia('(prefers-reduced-motion: reduce)').matches")

@OptIn(kotlin.js.ExperimentalWasmJsInterop::class)
private fun requestedPreset(): String = js("document.documentElement.dataset.preset")

@OptIn(kotlin.js.ExperimentalWasmJsInterop::class)
private fun notifyMode(dark: Boolean): Unit = js("window.__iqujiMode(dark)")

@OptIn(kotlin.js.ExperimentalWasmJsInterop::class)
private fun reportApplied(preset: String, dark: Boolean, preferences: String): Unit =
    js("Object.assign(document.documentElement.dataset, { appliedTheme: preset + (dark ? '-dark' : '-light'), appliedPreferences: preferences })")

@OptIn(kotlin.js.ExperimentalWasmJsInterop::class)
private fun unsubscribeThemeMessages(): Unit =
    js("window.__iqujiUnsubscribeTheme()")

private fun readPreloadedFontBytes(): ByteArray? {
    val len = loadedFontLength()
    if (len <= 0) return null
    val bytes = ByteArray(len)
    var i = 0
    val aligned = len - (len % 4)
    while (i < aligned) {
        val w = loadedFontWordAt(i)
        bytes[i] = (w and 0xFF).toByte()
        bytes[i + 1] = ((w ushr 8) and 0xFF).toByte()
        bytes[i + 2] = ((w ushr 16) and 0xFF).toByte()
        bytes[i + 3] = ((w ushr 24) and 0xFF).toByte()
        i += 4
    }
    while (i < len) {
        bytes[i] = loadedFontByteAt(i).toByte()
        i++
    }
    return bytes
}

internal val Iphone17TopSafeInset = 52.dp
internal val Iphone17BottomSafeInset = 24.dp
internal val Iphone17ScaffoldInsets = WindowInsets(top = Iphone17TopSafeInset, bottom = Iphone17BottomSafeInset)

internal class Labels(val chinese: Boolean) {
    operator fun invoke(english: String, mandarin: String) = if (chinese) mandarin else english
}

private val LocalShowcaseConfig = staticCompositionLocalOf { ThemeConfig() }

@Composable
internal fun showcaseThemeConfig(dark: Boolean, fontFamily: FontFamily): ThemeConfig =
    LocalShowcaseConfig.current.copy(
        darkTheme = dark,
        reducedMotion = prefersReducedMotion(),
        typography = TypographyConfig(fontFamily = fontFamily),
    )

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    val labels = Labels(isChinese())
    val componentId = requestedComponent()
    val initialDark = requestedDarkTheme()
    onFontReady {
        val fontBytes = readPreloadedFontBytes()
        val fontFamily = if (fontBytes != null) {
            FontFamily(
                Font("NotoSansSC", fontBytes, FontWeight.Normal, FontStyle.Normal),
                Font("NotoSansSC", fontBytes, FontWeight.Medium, FontStyle.Normal),
                Font("NotoSansSC", fontBytes, FontWeight.SemiBold, FontStyle.Normal),
                Font("NotoSansSC", fontBytes, FontWeight.Bold, FontStyle.Normal),
            )
        } else {
            FontFamily.Default
        }
        ComposeViewport {
            SingleComponentStage(labels, componentId, initialDark, fontFamily)
        }
    }
}

@Composable
private fun SingleComponentStage(
    t: Labels,
    componentId: String,
    initialDark: Boolean,
    fontFamily: FontFamily,
) {
    var dark by remember { mutableStateOf(initialDark) }
    var config by remember { mutableStateOf(ThemeConfig(preset = IqujiThemePreset.fromId(requestedPreset()))) }
    DisposableEffect(Unit) {
        subscribeThemeMessages { nextDark, id, density, material, radius, accent, reduceTransparency, shadow ->
            dark = nextDark
            config = ThemeConfig(
                preset = IqujiThemePreset.fromId(id),
                spacingPreset = SpacingPreset.entries.find { it.name == density } ?: SpacingPreset.Standard,
                surfaceStyle = SurfaceStyle.entries.find { it.name == material } ?: SurfaceStyle.Minimal,
                cornerRadius = radius.takeIf { it in 0..24 }?.dp,
                accentColor = accent.removePrefix("#").toLongOrNull(16)?.let { Color(0xFF000000L or it) },
                glass = GlassConfig(enabled = !reduceTransparency),
                shadowIntensity = shadow.takeIf { it in 0..10 },
            )
        }
        onDispose { unsubscribeThemeMessages() }
    }

    val currentDark = dark
    val current = config
    SideEffect {
        reportApplied(current.preset.id, currentDark, listOf(
            current.spacingPreset.name, current.surfaceStyle.name, current.cornerRadius?.value?.toInt(),
            current.accentColor?.value, current.glass.enabled, current.shadowIntensity,
        ).joinToString("/"))
    }
    CompositionLocalProvider(LocalShowcaseConfig provides current) {
        RenderExample(t, componentId, currentDark, fontFamily) {
            dark = it
            notifyMode(it)
        }
    }
}

@Composable
private fun RenderExample(
    t: Labels,
    componentId: String,
    dark: Boolean,
    fontFamily: FontFamily,
    onModeChange: (Boolean) -> Unit,
) {
    when (componentId) {
        "hero" -> HeroPhonePreview(t, dark, onDarkChange = onModeChange, fontFamily = fontFamily)
        "scaffold" -> ScaffoldPreview(t, dark, fontFamily)
        "app-top-bar" -> AppTopBarPreview(t, dark, fontFamily)
        "bottom-navigation" -> BottomNavigationPreview(t, dark, fontFamily)
        "snackbar" -> SnackbarPreview(t, dark, fontFamily)
        "theme" -> ThemeConfigPreview(t, dark, onDarkChange = onModeChange, fontFamily = fontFamily)
        else -> {
            IqujiTheme(darkTheme = dark, config = showcaseThemeConfig(dark, fontFamily)) {
                val tokens = IqujiThemeTokens.colors
                val ambientBackdrop = rememberIqujiBackdropState()
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(tokens.canvas),
                ) {
                    Box(Modifier.fillMaxSize().iqujiBackdropSource(ambientBackdrop)) {
                        PreviewAmbientBackdrop(dark)
                    }
                    CompositionLocalProvider(IqujiLocalBackdrop provides ambientBackdrop) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(top = 64.dp, bottom = 40.dp, start = 16.dp, end = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(
                                IqujiThemeTokens.spacing.medium,
                                if (componentId.startsWith("example-")) Alignment.Top else Alignment.CenterVertically,
                            ),
                        ) {
                            when (componentId) {
                                "shape" -> ShapePreview(t)
                                "blur" -> BlurPreview(t)
                                "glass" -> GlassPreview(t)
                                "core" -> CorePreview(t)
                                "card" -> CardPreview(t)
                                "divider" -> DividerPreview(t)
                                "example-form" -> ReadingListForm(t::invoke)
                                "example-library" -> ReadingLibrary(t::invoke)
                                "example-preferences" -> ReadingPreferences(t::invoke)
                                "example-report" -> ReadingReport(t::invoke)
                                "example-search" -> ActivityFinder(t::invoke)
                                "example-booking" -> WorkshopBooking(t::invoke)
                                "example-review" -> WorkshopReview(t::invoke)
                                "example-packing" -> PackingList(t::invoke)
                                "example-inbox" -> NotificationInbox(t::invoke)
                                "button" -> ButtonPreview(t)
                                "icon-button" -> IconButtonPreview(t)
                                "stepper" -> StepperPreview(t)
                                "text-field" -> TextFieldPreview(t)
                                "password-field" -> PasswordFieldPreview(t)
                                "search-field" -> SearchFieldPreview(t)
                                "one-time-code" -> OneTimeCodePreview(t)
                                "dropdown-field" -> DropdownFieldPreview(t)
                                "date-picker" -> DatePickerPreview(t)
                                "checkbox-row" -> CheckboxRowPreview(t)
                                "radio-group" -> RadioGroupPreview(t)
                                "switch-row" -> SwitchRowPreview(t)
                                "segmented-selector" -> SegmentedSelectorPreview(t)
                                "filter-chip" -> FilterChipPreview(t)
                                "slider" -> SliderPreview(t)
                                "navigation-tabs" -> NavigationTabsPreview(t)
                                "pagination" -> PaginationPreview(t)
                                "confirm-dialog" -> ConfirmDialogPreview(t)
                                "action-sheet" -> ActionSheetPreview(t)
                                "multi-select-dialog" -> MultiSelectDialogPreview(t)
                                "search-dialog" -> SearchDialogPreview(t)
                                "count-badge" -> CountBadgePreview(t)
                                "progress-indicator" -> ProgressIndicatorPreview(t)
                                "progress-overlay" -> ProgressOverlayPreview(t)
                                "empty-state" -> EmptyStatePreview(t)
                                "error-state" -> ErrorStatePreview(t)
                                "status-banner" -> StatusBannerPreview(t)
                                "tooltip" -> TooltipPreview(t)
                                "avatar" -> AvatarPreview(t)
                                "settings-group" -> SettingsGroupPreview(t)
                                "form-steps" -> FormStepsPreview(t)
                                "timeline" -> TimelinePreview(t)
                                "color-picker" -> ColorPickerPreview(t)
                                "accordion" -> AccordionPreview(t)
                                "data-table" -> DataTablePreview(t)
                                "log-viewer" -> LogViewerPreview(t)
                                "tour-prompt" -> TourPromptPreview(t)
                                "section-header" -> SectionHeaderPreview(t)
                                "sticky-bottom-bar" -> StickyBottomBarPreview(t)
                                "floating-action-button" -> FloatingActionButtonPreview(t)
                                "tag" -> TagPreview(t)
                                "text-area" -> TextAreaPreview(t)
                                "range-slider" -> RangeSliderPreview(t)
                                "rating-bar" -> RatingBarPreview(t)
                                "time-picker" -> TimePickerPreview(t)
                                "wheel-picker" -> WheelPickerPreview(t)
                                "option-picker-sheet" -> OptionPickerSheetPreview(t)
                                "breadcrumb" -> BreadcrumbPreview(t)
                                "popup-menu" -> PopupMenuPreview(t)
                                "side-drawer" -> SideDrawerPreview(t)
                                "modal-sheet" -> ModalSheetPreview(t)
                                "input-dialog" -> InputDialogPreview(t)
                                "pull-to-refresh" -> PullToRefreshPreview(t)
                                "skeleton" -> SkeletonPreview(t)
                                "notice-bar" -> NoticeBarPreview(t)
                                "list-item" -> ListItemPreview(t)
                                "key-value-row" -> KeyValueRowPreview(t)
                                "swipe-action-row" -> SwipeActionRowPreview(t)
                                "avatar-group" -> AvatarGroupPreview(t)
                                "stat-card" -> StatCardPreview(t)
                                "carousel" -> CarouselPreview(t)
                                else -> ButtonPreview(t)
                            }
                        }
                    }
                }
            }
        }
    }
}

/** 柔和半透明光晕衬底，使手机视图中的毛玻璃卡片与浮层透出景深感。 */
@Composable
internal fun PreviewAmbientBackdrop(dark: Boolean) {
    val colors = IqujiThemeTokens.colors
    val config = LocalShowcaseConfig.current
    if (!config.allowsTransparency) return
    if (config.surfaceStyle == SurfaceStyle.Minimal && config.preset !in listOf(IqujiThemePreset.Glassmorphism, IqujiThemePreset.LiquidGlass,
            IqujiThemePreset.Aurora, IqujiThemePreset.Y2K, IqujiThemePreset.Claymorphism)) return
    val accentGlow = colors.accent.copy(alpha = if (dark) 0.22f else 0.14f)
    val neutralGlow = colors.info.copy(alpha = if (dark) 0.18f else 0.12f)
    Canvas(Modifier.fillMaxSize()) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accentGlow, Color.Transparent),
                center = Offset(size.width * 0.85f, size.height * 0.14f),
                radius = size.minDimension * 0.62f,
            ),
            radius = size.minDimension * 0.62f,
            center = Offset(size.width * 0.85f, size.height * 0.14f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(neutralGlow, Color.Transparent),
                center = Offset(size.width * 0.16f, size.height * 0.78f),
                radius = size.minDimension * 0.68f,
            ),
            radius = size.minDimension * 0.68f,
            center = Offset(size.width * 0.16f, size.height * 0.78f),
        )
    }
}
