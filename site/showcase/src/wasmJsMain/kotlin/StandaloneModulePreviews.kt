import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.iquji.mobile.community.component.blur.LocalBackdrop
import com.iquji.mobile.community.component.blur.backdropSource
import com.iquji.mobile.community.component.blur.rememberBackdropState
import com.iquji.mobile.community.component.core.CoreCollapsible
import com.iquji.mobile.community.component.core.CorePagination
import com.iquji.mobile.community.component.core.CoreText
import com.iquji.mobile.community.component.core.coreClickable
import com.iquji.mobile.community.component.core.rememberCollapsibleState
import com.iquji.mobile.community.component.glass.GlassDefaults
import com.iquji.mobile.community.component.glass.GlassSurface
import com.iquji.mobile.community.component.glass.ShadowLevel
import com.iquji.mobile.community.component.shape.CornerSmoothing
import com.iquji.mobile.community.component.shape.SmoothRoundedCornerShape
import com.iquji.mobile.community.component.theme.IqujiThemeTokens
import com.iquji.mobile.community.component.theme.SurfaceStyle
import com.iquji.mobile.community.component.theme.TextSizePreset
import com.iquji.mobile.community.component.theme.ThemeColorDefaults
import com.iquji.mobile.community.component.theme.ThemeConfig
import com.iquji.mobile.community.component.theme.TypographyConfig
import com.iquji.mobile.community.component.theme.TypographyStylePreset
import com.iquji.mobile.community.component.ui.IqujiButton
import com.iquji.mobile.community.component.ui.IqujiButtonStyle
import com.iquji.mobile.community.component.ui.IqujiCard
import com.iquji.mobile.community.component.ui.IqujiChoice
import com.iquji.mobile.community.component.ui.IqujiSegmentedSelector
import com.iquji.mobile.community.component.ui.IqujiSlider
import com.iquji.mobile.community.component.ui.IqujiSwitchRow
import com.iquji.mobile.community.component.ui.IqujiText
import com.iquji.mobile.community.component.ui.IqujiTheme
import kotlin.math.roundToInt

/** Shape 基础模块：G2 连续平滑圆角与传统弧角即时对比预览。 */
@Composable
internal fun ShapePreview(t: Labels) {
    val tokens = IqujiThemeTokens.colors
    val typography = IqujiThemeTokens.typography
    var radiusDp by remember { mutableFloatStateOf(22f) }
    var smoothing by remember { mutableFloatStateOf(CornerSmoothing.Continuous.factor) }

    IqujiCard {
        IqujiText(t("Shape (G2 Smooth Corners)", "Shape（G2 平滑圆角）"), style = typography.titleSmall, color = tokens.ink)
        IqujiSlider(
            value = radiusDp,
            onValueChange = { radiusDp = it },
            valueRange = 6f..34f,
            valueLabel = { t("Radius: ${it.roundToInt()} dp", "圆角半径: ${it.roundToInt()} dp") },
        )
        IqujiSlider(
            value = smoothing,
            onValueChange = { smoothing = it },
            valueRange = 0f..1f,
            valueLabel = { t("Smoothing: ${(it * 100).roundToInt()}%", "平滑系数: ${(it * 100).roundToInt()}%") },
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            val plain = SmoothRoundedCornerShape(radiusDp.dp, smoothing = 0f)
            val smooth = SmoothRoundedCornerShape(radiusDp.dp, smoothing = smoothing)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(68.dp)
                    .clip(plain)
                    .background(tokens.controlTint, plain)
                    .border(1.dp, tokens.hairlineStrong, plain),
                contentAlignment = Alignment.Center,
            ) {
                CoreText(t("Standard 0%", "传统弧角 0%"), style = typography.labelMedium, color = tokens.muted)
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(68.dp)
                    .clip(smooth)
                    .background(tokens.accentSoft, smooth)
                    .border(1.dp, tokens.accent.copy(alpha = 0.5f), smooth),
                contentAlignment = Alignment.Center,
            ) {
                CoreText(t("Smooth G2", "连续平滑 G2"), style = typography.labelMedium, color = tokens.accent)
            }
        }
    }
}

/** Blur 基础模块：可调节模糊半径的背景采样镜头预览。 */
@Composable
internal fun BlurPreview(t: Labels) {
    val tokens = IqujiThemeTokens.colors
    val typography = IqujiThemeTokens.typography
    var blurDp by remember { mutableFloatStateOf(20f) }
    val backdrop = rememberBackdropState()
    val panelShape = SmoothRoundedCornerShape(18.dp, CornerSmoothing.Continuous.factor)

    IqujiCard {
        IqujiText(t("Blur (Backdrop Capture)", "Blur（背景实时模糊）"), style = typography.titleSmall, color = tokens.ink)
        IqujiSlider(
            value = blurDp,
            onValueChange = { blurDp = it },
            valueRange = 0f..32f,
            valueLabel = { t("Blur radius: ${it.roundToInt()} dp", "高斯模糊半径: ${it.roundToInt()} dp") },
        )
        CompositionLocalProvider(LocalBackdrop provides backdrop) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(144.dp)
                    .clip(panelShape),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .backdropSource(backdrop)
                        .background(
                            Brush.linearGradient(
                                listOf(tokens.accent.copy(alpha = 0.85f), Color(0xFF425A8B), tokens.surfaceMuted),
                            ),
                        ),
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(14.dp)
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.4f)),
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(14.dp)
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(tokens.accent.copy(alpha = 0.65f)),
                    )
                }
                GlassSurface(
                    modifier = Modifier.align(Alignment.Center).padding(horizontal = 20.dp).fillMaxWidth(),
                    style = GlassDefaults.surface(shape = panelShape, blurRadius = blurDp.dp, elevated = true, shadowLevel = ShadowLevel.Raised),
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        CoreText(t("Live Backdrop Blur", "实时透视高斯模糊"), style = typography.titleSmall, color = tokens.ink)
                        CoreText(t("Ancestor cycle protected", "支持多层安全采样"), style = typography.bodySmall, color = tokens.muted)
                    }
                }
            }
        }
    }
}

/** Glass 基础模块：极简半透明材质与轻阴影层级对比预览。 */
@Composable
internal fun GlassPreview(t: Labels) {
    val tokens = IqujiThemeTokens.colors
    val typography = IqujiThemeTokens.typography
    var elevated by remember { mutableStateOf(true) }

    IqujiCard {
        IqujiText(t("Glass (Frosted Surface)", "Glass（毛玻璃表面）"), style = typography.titleSmall, color = tokens.ink)
        IqujiSwitchRow(
            label = t("Elevated overlay tier", "浮层高光强化层级"),
            checked = elevated,
            onCheckedChange = { elevated = it },
        )
        GlassSurface(
            modifier = Modifier.fillMaxWidth(),
            style = if (elevated) GlassDefaults.floatingBar(shape = IqujiThemeTokens.shapes.panel) else GlassDefaults.surface(),
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                CoreText(
                    t("GlassSurface + SoftShadow", "半透明高光层 + 轻阴影"),
                    style = typography.titleSmall,
                    color = tokens.ink,
                )
                CoreText(
                    t("Top specular sheen, hairline stroke, translucent tint fallback.", "内置顶部高光、精细内描边与无采样层降级透明度自适应。"),
                    style = typography.bodySmall,
                    color = tokens.muted,
                )
            }
        }
    }
}

/** Core 基础模块：零预设样式交互原语（Collapsible + Pagination）。 */
@Composable
internal fun CorePreview(t: Labels) {
    val tokens = IqujiThemeTokens.colors
    val typography = IqujiThemeTokens.typography
    val collapsible = rememberCollapsibleState(initialExpanded = true)
    var page by remember { mutableIntStateOf(2) }

    IqujiCard {
        IqujiText(t("Core (Unstyled Primitives)", "Core（无样式交互原语）"), style = typography.titleSmall, color = tokens.ink)
        CoreCollapsible(
            expanded = collapsible.expanded,
            header = {
                val interactions = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(IqujiThemeTokens.shapes.small)
                        .background(tokens.controlTint)
                        .coreClickable(interactions, role = Role.Button) { collapsible.toggle() }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    CoreText(
                        if (collapsible.expanded) t("Collapse disclosure", "点击折叠原语内容") else t("Expand disclosure", "点击展开原语内容"),
                        style = typography.labelLarge,
                        color = tokens.ink,
                    )
                }
            },
        ) {
            Column(Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CorePagination(
                    page = page,
                    pageSize = 10,
                    total = 35,
                    onPageChange = { page = it },
                    previousButton = { enabled, onClick ->
                        IqujiButton(onClick, enabled = enabled, style = IqujiButtonStyle.Secondary) {
                            CoreText(t("Prev", "上一页"))
                        }
                    },
                    summary = { metrics ->
                        CoreText("${metrics.page} / ${metrics.pages}", style = typography.labelMedium, color = tokens.muted)
                    },
                    nextButton = { enabled, onClick ->
                        IqujiButton(onClick, enabled = enabled, style = IqujiButtonStyle.Secondary) {
                            CoreText(t("Next", "下一页"))
                        }
                    },
                )
            }
        }
    }
}

/** Theme 基础模块对比：支持深浅外观、字号尺度与排版风格切换。 */
@Composable
internal fun ThemeConfigPreview(
    t: Labels,
    dark: Boolean,
    onDarkChange: (Boolean) -> Unit,
    fontFamily: FontFamily,
) {
    var textSizeKey by remember { mutableStateOf("std") }
    var styleKey by remember { mutableStateOf("std") }
    var frosted by remember { mutableStateOf(true) }

    val config = ThemeConfig(
        darkTheme = dark,
        accentColor = if (dark) ThemeColorDefaults.BrandRedDark else ThemeColorDefaults.BrandRedLight,
        typography = TypographyConfig(
            fontFamily = fontFamily,
            sizePreset = when (textSizeKey) {
                "cmp" -> TextSizePreset.Compact
                "lg" -> TextSizePreset.Large
                else -> TextSizePreset.Standard
            },
            stylePreset = when (styleKey) {
                "ed" -> TypographyStylePreset.Editorial
                "cmp" -> TypographyStylePreset.Compact
                else -> TypographyStylePreset.Standard
            },
        ),
        surfaceStyle = if (frosted) SurfaceStyle.Frosted else SurfaceStyle.Minimal,
    )

    IqujiTheme(darkTheme = dark, config = config) {
        val tokens = IqujiThemeTokens.colors
        val typography = IqujiThemeTokens.typography
        val backdrop = rememberBackdropState()
        Box(Modifier.fillMaxSize().background(tokens.canvas)) {
            Box(Modifier.fillMaxSize().backdropSource(backdrop)) { PreviewAmbientBackdrop(dark) }
            CompositionLocalProvider(LocalBackdrop provides backdrop) {
                Column(
                    Modifier.fillMaxSize().padding(top = 64.dp, bottom = 36.dp, start = 16.dp, end = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                ) {
                    IqujiCard(glass = frosted) {
                        IqujiText(t("Theme & Typography", "主题配色与字体风格"), style = typography.titleSmall, color = tokens.ink)
                        IqujiSegmentedSelector(
                            choices = listOf(
                                IqujiChoice("cmp", t("Compact", "紧凑")),
                                IqujiChoice("std", t("Standard", "标准")),
                                IqujiChoice("lg", t("Large", "大字")),
                            ),
                            selected = textSizeKey,
                            onSelected = { textSizeKey = it },
                        )
                        IqujiSegmentedSelector(
                            choices = listOf(
                                IqujiChoice("std", t("Sans", "现代")),
                                IqujiChoice("ed", t("Editorial", "衬线")),
                                IqujiChoice("cmp", t("Tight", "紧密")),
                            ),
                            selected = styleKey,
                            onSelected = { styleKey = it },
                        )
                        IqujiSwitchRow(t("Frosted card", "开启毛玻璃表面"), frosted, { frosted = it })
                        IqujiSwitchRow(t("Dark theme", "深色主题模式"), dark, onDarkChange)
                        IqujiText(
                            t("Minimalist glass hierarchy · Restraint & clarity.", "克制对比度与自适应排版尺寸实时生效。"),
                            style = typography.bodyMedium,
                            color = tokens.muted,
                        )
                    }
                }
            }
        }
    }
}
