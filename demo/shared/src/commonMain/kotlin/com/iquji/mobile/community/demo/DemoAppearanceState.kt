package com.iquji.mobile.community.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.iquji.mobile.community.component.shape.CornerSmoothing
import com.iquji.mobile.community.component.theme.GlassConfig
import com.iquji.mobile.community.component.theme.IqujiThemePreset
import com.iquji.mobile.community.component.theme.IqujiThemeTokens
import com.iquji.mobile.community.component.theme.SpacingPreset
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
import com.iquji.mobile.community.component.ui.IqujiColorChoice
import com.iquji.mobile.community.component.ui.IqujiColorPicker
import com.iquji.mobile.community.component.ui.IqujiDropdownField
import com.iquji.mobile.community.component.ui.IqujiSegmentedSelector
import com.iquji.mobile.community.component.ui.IqujiSlider
import com.iquji.mobile.community.component.ui.IqujiSwitchRow
import com.iquji.mobile.community.component.ui.IqujiText
import kotlin.math.roundToInt

/** 全局实时外观实验室可变状态。 */
@Stable
public class DemoAppearanceState {
    public var preset: IqujiThemePreset by mutableStateOf(IqujiThemePreset.Iquji)
    public var darkTheme: Boolean by mutableStateOf(false)
    public var customAccent: Color? by mutableStateOf(null)
    public var textSizePreset: TextSizePreset by mutableStateOf(TextSizePreset.Standard)
    public var typographyStylePreset: TypographyStylePreset by mutableStateOf(TypographyStylePreset.Standard)
    public var spacingPreset: SpacingPreset by mutableStateOf(SpacingPreset.Standard)
    public var surfaceStyle: SurfaceStyle by mutableStateOf(SurfaceStyle.Minimal)
    public var smoothingPreset: CornerSmoothing by mutableStateOf(CornerSmoothing.Continuous)
    public var cornerScale: Float by mutableFloatStateOf(1.0f)
    public var glassEnabled: Boolean by mutableStateOf(true)
    public var blurRadiusDp: Float by mutableFloatStateOf(22f)
    public var reducedMotion: Boolean by mutableStateOf(false)

    public fun toThemeConfig(): ThemeConfig =
        ThemeConfig(
            preset = preset,
            darkTheme = darkTheme,
            accentColor = customAccent,
            typography = TypographyConfig(
                sizePreset = textSizePreset,
                stylePreset = typographyStylePreset,
            ),
            spacingPreset = spacingPreset,
            cornerSmoothing = smoothingPreset.factor,
            cornerScale = cornerScale,
            surfaceStyle = surfaceStyle,
            glass = GlassConfig(
                enabled = glassEnabled,
                defaultBlurRadius = blurRadiusDp.dp,
                overlayBlurRadius = (blurRadiusDp + 6f).dp,
            ),
            reducedMotion = reducedMotion,
        )

    public fun resetDefaults() {
        preset = IqujiThemePreset.Iquji
        customAccent = null
        textSizePreset = TextSizePreset.Standard
        typographyStylePreset = TypographyStylePreset.Standard
        spacingPreset = SpacingPreset.Standard
        surfaceStyle = SurfaceStyle.Minimal
        smoothingPreset = CornerSmoothing.Continuous
        cornerScale = 1.0f
        glassEnabled = true
        blurRadiusDp = 22f
        reducedMotion = false
    }
}

private val presetChoices = IqujiThemePreset.entries.map { preset ->
    val label = when (preset) {
        IqujiThemePreset.Iquji -> "iquji"
        IqujiThemePreset.Linear -> "线性风格"
        IqujiThemePreset.Glassmorphism -> "玻璃拟态"
        IqujiThemePreset.LiquidGlass -> "液态玻璃"
        IqujiThemePreset.Aurora -> "极光风"
        IqujiThemePreset.Claymorphism -> "黏土拟态"
        IqujiThemePreset.Neumorphism -> "新拟态"
        IqujiThemePreset.Cyberpunk -> "赛博朋克"
        IqujiThemePreset.Pixel -> "像素风"
        IqujiThemePreset.Y2K -> "Y2K"
        IqujiThemePreset.HandDrawn -> "手绘风"
        IqujiThemePreset.DarkLuxury -> "暗色奢华"
        IqujiThemePreset.Bento -> "Bento 网格"
        IqujiThemePreset.NeoBrutalism -> "新粗野主义"
        IqujiThemePreset.Swiss -> "瑞士风格"
        IqujiThemePreset.Editorial -> "杂志风"
    }
    IqujiChoice(preset.id, label)
}

private val AccentOptions = listOf(
    IqujiColorChoice("Crimson (Default)", ThemeColorDefaults.BrandRedLight),
    IqujiColorChoice("Ink Slate", Color(0xFF27303F)),
    IqujiColorChoice("Ocean Sapphire", Color(0xFF1D4E89)),
    IqujiColorChoice("Pine Emerald", Color(0xFF1E6F4E)),
)

/** 运行时外观实验室：支持字体大小/风格、G2 平滑圆角、留白密度、毛玻璃模糊参数及强调色实时调节。 */
@Composable
public fun AppearanceLabPage(
    state: DemoAppearanceState,
    modifier: Modifier = Modifier,
) {
    val tokens = IqujiThemeTokens.colors
    val typography = IqujiThemeTokens.typography

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.medium),
    ) {
        IqujiCard {
            IqujiDropdownField(
                choices = presetChoices,
                selected = state.preset.id,
                onSelected = { id ->
                    state.preset = IqujiThemePreset.fromId(id)
                    state.customAccent = null
                },
                label = "主题风格",
            )
            IqujiSwitchRow(
                label = "深色外观 (Dark Theme)",
                checked = state.darkTheme,
                onCheckedChange = { state.darkTheme = it },
            )
            IqujiSwitchRow(
                label = "额外启用毛玻璃容器",
                checked = state.surfaceStyle == SurfaceStyle.Frosted,
                onCheckedChange = { state.surfaceStyle = if (it) SurfaceStyle.Frosted else SurfaceStyle.Minimal },
            )
            IqujiSwitchRow(
                label = "实时背景模糊 (Backdrop Blur)",
                checked = state.glassEnabled,
                onCheckedChange = { state.glassEnabled = it },
            )
            IqujiSwitchRow(
                label = "减弱动效 (Reduced Motion)",
                checked = state.reducedMotion,
                onCheckedChange = { state.reducedMotion = it },
            )
            IqujiSlider(
                value = state.blurRadiusDp,
                onValueChange = { state.blurRadiusDp = it },
                valueRange = 0f..36f,
                valueLabel = { "模糊半径: ${it.roundToInt()} dp" },
            )
        }

        IqujiCard {
            IqujiText("排版文字大小与风格 (Theme)", style = typography.titleSmall, color = tokens.ink)
            IqujiText("文字尺寸阶梯 (TextSizePreset)", style = typography.labelMedium, color = tokens.muted)
            IqujiSegmentedSelector(
                choices = listOf(
                    IqujiChoice("compact", "紧凑"),
                    IqujiChoice("standard", "标准"),
                    IqujiChoice("large", "大字"),
                    IqujiChoice("xl", "超大"),
                ),
                selected = when (state.textSizePreset) {
                    TextSizePreset.Compact -> "compact"
                    TextSizePreset.Standard -> "standard"
                    TextSizePreset.Large -> "large"
                    TextSizePreset.ExtraLarge -> "xl"
                },
                onSelected = { key ->
                    state.textSizePreset = when (key) {
                        "compact" -> TextSizePreset.Compact
                        "large" -> TextSizePreset.Large
                        "xl" -> TextSizePreset.ExtraLarge
                        else -> TextSizePreset.Standard
                    }
                },
            )
            IqujiText("字体排版性格 (TypographyStylePreset)", style = typography.labelMedium, color = tokens.muted)
            IqujiSegmentedSelector(
                choices = listOf(
                    IqujiChoice("std", "现代标准"),
                    IqujiChoice("ed", "雅致衬线"),
                    IqujiChoice("cmp", "紧凑高效"),
                ),
                selected = when (state.typographyStylePreset) {
                    TypographyStylePreset.Standard -> "std"
                    TypographyStylePreset.Editorial -> "ed"
                    TypographyStylePreset.Compact -> "cmp"
                },
                onSelected = { key ->
                    state.typographyStylePreset = when (key) {
                        "ed" -> TypographyStylePreset.Editorial
                        "cmp" -> TypographyStylePreset.Compact
                        else -> TypographyStylePreset.Standard
                    }
                },
            )
            IqujiText(
                text = "正文排版即时预览 · Clarity through restrained contrast & translucent depth.",
                style = typography.bodyMedium,
                color = tokens.ink,
            )
        }

        IqujiCard {
            IqujiText("平滑圆角与留白密度 (Shape & Spacing)", style = typography.titleSmall, color = tokens.ink)
            IqujiText("G2 平滑度 (CornerSmoothing)", style = typography.labelMedium, color = tokens.muted)
            IqujiSegmentedSelector(
                choices = listOf(
                    IqujiChoice("none", "传统直角弧"),
                    IqujiChoice("subtle", "轻量"),
                    IqujiChoice("std", "均衡"),
                    IqujiChoice("cont", "丝滑 G2"),
                ),
                selected = when (state.smoothingPreset) {
                    CornerSmoothing.None -> "none"
                    CornerSmoothing.Subtle -> "subtle"
                    CornerSmoothing.Standard -> "std"
                    CornerSmoothing.Continuous -> "cont"
                },
                onSelected = { key ->
                    state.smoothingPreset = when (key) {
                        "none" -> CornerSmoothing.None
                        "subtle" -> CornerSmoothing.Subtle
                        "std" -> CornerSmoothing.Standard
                        else -> CornerSmoothing.Continuous
                    }
                },
            )
            IqujiSlider(
                value = state.cornerScale,
                onValueChange = { state.cornerScale = it },
                valueRange = 0.5f..1.5f,
                valueLabel = { "圆角缩放倍率: ${(it * 100).roundToInt()}%" },
            )
            IqujiText("间距留白密度 (SpacingPreset)", style = typography.labelMedium, color = tokens.muted)
            IqujiSegmentedSelector(
                choices = listOf(
                    IqujiChoice("cmp", "紧凑"),
                    IqujiChoice("std", "标准"),
                    IqujiChoice("rlx", "舒展"),
                ),
                selected = when (state.spacingPreset) {
                    SpacingPreset.Compact -> "cmp"
                    SpacingPreset.Standard -> "std"
                    SpacingPreset.Relaxed -> "rlx"
                },
                onSelected = { key ->
                    state.spacingPreset = when (key) {
                        "cmp" -> SpacingPreset.Compact
                        "rlx" -> SpacingPreset.Relaxed
                        else -> SpacingPreset.Standard
                    }
                },
            )
        }

        IqujiCard {
            IqujiText("品牌单色派生 (ThemeColorDefaults)", style = typography.titleSmall, color = tokens.ink)
            IqujiColorPicker(
                value = state.customAccent ?: tokens.accent,
                onValueChange = { color -> state.customAccent = color },
                label = "自定义 Hex 强调色",
                palette = AccentOptions,
            )
            IqujiButton(
                onClick = { state.resetDefaults() },
                style = IqujiButtonStyle.Secondary,
                modifier = Modifier.fillMaxWidth(),
            ) {
                IqujiText("恢复默认推荐配置")
            }
        }
    }
}
