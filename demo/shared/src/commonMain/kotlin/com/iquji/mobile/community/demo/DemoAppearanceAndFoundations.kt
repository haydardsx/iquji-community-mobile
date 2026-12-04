package com.iquji.mobile.community.demo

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
import androidx.compose.ui.unit.dp
import com.iquji.mobile.community.component.blur.LocalBackdrop
import com.iquji.mobile.community.component.blur.backdropSource
import com.iquji.mobile.community.component.blur.rememberBackdropState
import com.iquji.mobile.community.component.core.CalendarDate
import com.iquji.mobile.community.component.core.CoreCollapsible
import com.iquji.mobile.community.component.core.CorePagination
import com.iquji.mobile.community.component.core.CoreSlider
import com.iquji.mobile.community.component.core.CoreText
import com.iquji.mobile.community.component.core.coreClickable
import com.iquji.mobile.community.component.core.dayOfWeekSundayZero
import com.iquji.mobile.community.component.core.rememberCollapsibleState
import com.iquji.mobile.community.component.glass.GlassDefaults
import com.iquji.mobile.community.component.glass.GlassSurface
import com.iquji.mobile.community.component.glass.ShadowLevel
import com.iquji.mobile.community.component.glass.softShadow
import com.iquji.mobile.community.component.shape.CornerSmoothing
import com.iquji.mobile.community.component.shape.SmoothRoundedCornerShape
import com.iquji.mobile.community.component.theme.IqujiThemeTokens
import com.iquji.mobile.community.component.theme.SpacingPreset
import com.iquji.mobile.community.component.theme.SurfaceStyle
import com.iquji.mobile.community.component.theme.TextSizePreset
import com.iquji.mobile.community.component.theme.TypographyStylePreset
import com.iquji.mobile.community.component.ui.IqujiButton
import com.iquji.mobile.community.component.ui.IqujiButtonStyle
import com.iquji.mobile.community.component.ui.IqujiCard
import com.iquji.mobile.community.component.ui.IqujiChoice
import com.iquji.mobile.community.component.ui.IqujiSegmentedSelector
import com.iquji.mobile.community.component.ui.IqujiSlider
import com.iquji.mobile.community.component.ui.IqujiText
import kotlin.math.roundToInt

/** 第三主标签页：通过分段开关清晰切换「外观实验」与「基础底座模块」。 */
@Composable
public fun DemoAppearanceAndFoundationsPage(
    state: DemoAppearanceState,
    modifier: Modifier = Modifier,
) {
    var mode by remember { mutableStateOf("appearance") }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        IqujiSegmentedSelector(
            choices = listOf(
                IqujiChoice("appearance", "外观实验室"),
                IqujiChoice("foundations", "基础底座"),
            ),
            selected = mode,
            onSelected = { mode = it },
        )

        if (mode == "appearance") {
            AppearanceLabPage(state)
        } else {
            FoundationsSandboxSection(state)
        }
    }
}

@Composable
private fun FoundationsSandboxSection(appearance: DemoAppearanceState) {
    val tokens = IqujiThemeTokens.colors
    val typography = IqujiThemeTokens.typography

    var cornerDp by remember { mutableFloatStateOf(22f) }
    var customSmoothing by remember { mutableFloatStateOf(CornerSmoothing.Continuous.factor) }
    var blurPreviewRadius by remember { mutableFloatStateOf(20f) }
    var rawSlider by remember { mutableFloatStateOf(0.45f) }
    var corePage by remember { mutableIntStateOf(2) }
    val collapsible = rememberCollapsibleState(initialExpanded = true)
    var sampleDay by remember { mutableIntStateOf(3) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        IqujiCard {
            IqujiText("1 · shape（连续 G2 平滑圆角）", style = typography.titleSmall, color = tokens.ink)
            IqujiText(
                "独立提供 SmoothRoundedCornerShape、CornerSmoothing 系数与 ShapeTokens。",
                style = typography.bodySmall,
                color = tokens.muted,
            )
            IqujiSlider(
                value = cornerDp,
                onValueChange = { cornerDp = it },
                valueRange = 4f..34f,
                valueLabel = { "圆角半径: ${it.roundToInt()} dp" },
            )
            IqujiSlider(
                value = customSmoothing,
                onValueChange = { customSmoothing = it },
                valueRange = 0f..1f,
                valueLabel = { "平滑系数 (G2): ${(it * 100).roundToInt()}%" },
            )
            val previewShape = SmoothRoundedCornerShape(radius = cornerDp.dp, smoothing = customSmoothing)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .softShadow(ShadowLevel.Raised, previewShape)
                    .clip(previewShape)
                    .background(tokens.accentSoft, previewShape)
                    .border(1.dp, tokens.accent.copy(alpha = 0.45f), previewShape),
                contentAlignment = Alignment.Center,
            ) {
                IqujiText("SmoothRoundedCornerShape", style = typography.labelLarge, color = tokens.accent)
            }
        }

        IqujiCard {
            IqujiText("2 · blur & glass（实时背景采样与液态玻璃）", style = typography.titleSmall, color = tokens.ink)
            IqujiSlider(
                value = blurPreviewRadius,
                onValueChange = { blurPreviewRadius = it },
                valueRange = 0f..32f,
                valueLabel = { "采样模糊半径: ${it.roundToInt()} dp" },
            )
            val localBackdrop = rememberBackdropState()
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
                    .clip(IqujiThemeTokens.shapes.panel),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .backdropSource(localBackdrop)
                        .background(
                            Brush.linearGradient(
                                listOf(tokens.accent, Color(0xFF4263EB), tokens.surfaceSubtle),
                            ),
                        ),
                )
                CompositionLocalProvider(LocalBackdrop provides localBackdrop) {
                    GlassSurface(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        style = GlassDefaults.floatingBar(
                            shape = IqujiThemeTokens.shapes.panel,
                            blurRadius = blurPreviewRadius.dp,
                            tintColor = tokens.glassOverlay,
                            shadowLevel = ShadowLevel.Floating,
                        ),
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            IqujiText("GlassSurface 叠加态", style = typography.titleSmall, color = tokens.ink)
                            IqujiText("透射底层渐变并保留精细高光边框", style = typography.bodySmall, color = tokens.muted)
                        }
                    }
                }
            }
        }

        IqujiCard {
            IqujiText("3 · theme（独立主题外观配置）", style = typography.titleSmall, color = tokens.ink)
            IqujiText("当前配置一键联动整个 App：字号 ${appearance.textSizePreset} · 密度 ${appearance.spacingPreset}。", style = typography.bodySmall, color = tokens.muted)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IqujiButton(
                    onClick = {
                        appearance.textSizePreset = TextSizePreset.Large
                        appearance.typographyStylePreset = TypographyStylePreset.Editorial
                        appearance.surfaceStyle = SurfaceStyle.Frosted
                    },
                    style = IqujiButtonStyle.Secondary,
                    modifier = Modifier.weight(1f),
                ) { IqujiText("大字雅致毛玻璃") }
                IqujiButton(
                    onClick = {
                        appearance.textSizePreset = TextSizePreset.Compact
                        appearance.spacingPreset = SpacingPreset.Compact
                        appearance.surfaceStyle = SurfaceStyle.Minimal
                    },
                    style = IqujiButtonStyle.Secondary,
                    modifier = Modifier.weight(1f),
                ) { IqujiText("紧凑极简纯色") }
            }
        }

        IqujiCard {
            IqujiText("4 · core（零视觉无头手势与日历原语）", style = typography.titleSmall, color = tokens.ink)
            CoreSlider(
                value = rawSlider,
                onValueChange = { rawSlider = it },
                valueRange = 0f..1f,
            ) { fraction, dragging ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                        .clip(CircleShape)
                        .background(tokens.controlFill),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction)
                            .height(if (dragging) 22.dp else 10.dp)
                            .clip(CircleShape)
                            .background(tokens.ink),
                    )
                }
            }

            CorePagination(
                page = corePage,
                pageSize = 10,
                total = 48,
                onPageChange = { corePage = it },
                previousButton = { enabled, onClick ->
                    IqujiButton(onClick = onClick, enabled = enabled, style = IqujiButtonStyle.Text) {
                        CoreText("上一页")
                    }
                },
                summary = { m -> CoreText("${m.page} / ${m.pages} 页", color = tokens.ink) },
                nextButton = { enabled, onClick ->
                    IqujiButton(onClick = onClick, enabled = enabled, style = IqujiButtonStyle.Text) {
                        CoreText("下一页")
                    }
                },
            )

            CoreCollapsible(
                expanded = collapsible.expanded,
                header = {
                    IqujiButton(onClick = { collapsible.toggle() }, style = IqujiButtonStyle.Secondary) {
                        CoreText(if (collapsible.expanded) "折叠内部日志区" else "展开内部日志区")
                    }
                },
            ) {
                CoreText("周日序号 = ${dayOfWeekSundayZero(CalendarDate(2026, 4, sampleDay))} · 支持无头展开", color = tokens.muted)
            }
        }
    }
}
