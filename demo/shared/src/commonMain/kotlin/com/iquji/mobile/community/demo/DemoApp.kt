package com.iquji.mobile.community.demo

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.iquji.mobile.community.component.theme.IqujiThemePreset
import com.iquji.mobile.community.component.theme.IqujiThemeTokens
import com.iquji.mobile.community.component.ui.IqujiAppTopBar
import com.iquji.mobile.community.component.ui.IqujiBottomNavigation
import com.iquji.mobile.community.component.ui.IqujiDestination
import com.iquji.mobile.community.component.ui.IqujiIconButton
import com.iquji.mobile.community.component.ui.IqujiLocalContentColor
import com.iquji.mobile.community.component.ui.IqujiScaffold
import com.iquji.mobile.community.component.ui.IqujiSnackbarHost
import com.iquji.mobile.community.component.ui.IqujiTheme
import com.iquji.mobile.community.component.ui.rememberIqujiSnackbarState

/** 独立跨平台 UI 与基础库演示应用主界面（分类目录 -> 单组件详情 -> 真实场景流 -> 底座实验室）。 */
@Composable
public fun DemoApp() {
    val appearance = remember { DemoAppearanceState() }
    var currentTab by remember { mutableStateOf("catalog") }
    var selectedEntry by remember { mutableStateOf<DemoComponentEntry?>(null) }
    val snackbarState = rememberIqujiSnackbarState()

    IqujiTheme(darkTheme = appearance.darkTheme, config = appearance.toThemeConfig()) {
        val tokens = IqujiThemeTokens.colors
        val destinations = remember {
            listOf(
                IqujiDestination("catalog", "组件库", icon = { DemoGridIcon() }),
                IqujiDestination("flows", "场景示例", icon = { DemoLayersIcon() }),
                IqujiDestination("foundations", "主题与底座", icon = { DemoSlidersIcon() }),
            )
        }
        val activeDetail = if (currentTab == "catalog") selectedEntry else null

        IqujiScaffold(
            topBar = {
                IqujiAppTopBar(
                    title = activeDetail?.name ?: "IQuji UI",
                    subtitle = if (activeDetail != null) {
                        "${activeDetail.category.label} · ${activeDetail.subtitle}"
                    } else {
                        when (currentTab) {
                            "catalog" -> "${DemoCatalogEntries.size} 项零 Material3 原生组件"
                            "flows" -> "向导 · 下拉刷新 · 指标 · 抽屉联动场景"
                            else -> "外观实验 · shape · blur · glass · theme · core"
                        }
                    },
                    glass = true,
                    navigationIcon = activeDetail?.let {
                        {
                            IqujiIconButton(
                                label = "返回组件目录",
                                onClick = { selectedEntry = null },
                                glass = true,
                            ) {
                                DemoBackArrowIcon()
                            }
                        }
                    },
                    actions = {
                        IqujiIconButton(
                            label = if (appearance.darkTheme) "切换日间模式" else "切换夜间模式",
                            onClick = { appearance.darkTheme = !appearance.darkTheme },
                            glass = true,
                        ) {
                            DemoThemeModeIcon(isDark = appearance.darkTheme)
                        }
                    },
                )
            },
            bottomBar = if (activeDetail == null) {
                {
                    IqujiBottomNavigation(
                        destinations = destinations,
                        selected = currentTab,
                        onSelected = {
                            currentTab = it
                            if (it != "catalog") selectedEntry = null
                        },
                    )
                }
            } else {
                null
            },
            snackbarHost = {
                IqujiSnackbarHost(snackbarState)
            },
        ) { innerPadding: PaddingValues ->
            Box(Modifier.fillMaxSize()) {
                if (IqujiThemeTokens.style.frosted || appearance.preset == IqujiThemePreset.Aurora) {
                    AmbientCanvasBackdrop(IqujiThemeTokens.style.light, IqujiThemeTokens.style.shade, tokens.isDark)
                }
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(
                            top = innerPadding.calculateTopPadding() + 14.dp,
                            bottom = innerPadding.calculateBottomPadding() + 24.dp,
                            start = 16.dp,
                            end = 16.dp,
                        ),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    when (currentTab) {
                        "catalog" -> {
                            val detail = selectedEntry
                            if (detail == null) {
                                DemoCatalogDirectory(onSelectComponent = { selectedEntry = it })
                            } else {
                                val handled = DemoComponentDetailPart1(detail.id, snackbarState)
                                if (!handled) {
                                    DemoComponentDetailPart2(detail.id, snackbarState)
                                }
                            }
                        }
                        "flows" -> DemoAppFlowsPage(snackbarState)
                        else -> DemoAppearanceAndFoundationsPage(appearance)
                    }
                }
            }
        }
    }
}

@Composable
private fun AmbientCanvasBackdrop(accent: Color, shade: Color, isDark: Boolean) {
    Canvas(Modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    accent.copy(alpha = if (isDark) 0.14f else 0.08f),
                    Color.Transparent,
                ),
                center = Offset(size.width * 0.85f, size.height * 0.16f),
                radius = size.maxDimension * 0.55f,
            ),
        )
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    shade.copy(alpha = if (isDark) 0.10f else 0.05f),
                    Color.Transparent,
                ),
                center = Offset(size.width * 0.12f, size.height * 0.78f),
                radius = size.maxDimension * 0.5f,
            ),
        )
    }
}

@Composable
private fun DemoBackArrowIcon() {
    val tint = IqujiLocalContentColor.current
    Canvas(Modifier.size(16.dp)) {
        val path = Path().apply {
            moveTo(size.width * 0.62f, size.height * 0.22f)
            lineTo(size.width * 0.34f, size.height * 0.50f)
            lineTo(size.width * 0.62f, size.height * 0.78f)
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

@Composable
private fun DemoGridIcon() {
    val tint = IqujiLocalContentColor.current
    Canvas(Modifier.size(16.dp)) {
        val gap = 2.dp.toPx()
        val cell = (size.width - gap) / 2f
        val r = CornerRadius(2.dp.toPx())
        for (x in 0..1) {
            for (y in 0..1) {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(x * (cell + gap), y * (cell + gap)),
                    size = Size(cell, cell),
                    cornerRadius = r,
                )
            }
        }
    }
}

@Composable
private fun DemoLayersIcon() {
    val tint = IqujiLocalContentColor.current
    Canvas(Modifier.size(16.dp)) {
        val stroke = Stroke(width = 1.5.dp.toPx())
        drawRoundRect(
            color = tint,
            topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
            size = Size(size.width - 2.dp.toPx(), 5.5.dp.toPx()),
            cornerRadius = CornerRadius(2.dp.toPx()),
            style = stroke,
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(1.dp.toPx(), 9.dp.toPx()),
            size = Size(size.width - 2.dp.toPx(), 5.5.dp.toPx()),
            cornerRadius = CornerRadius(2.dp.toPx()),
            style = stroke,
        )
    }
}

@Composable
private fun DemoSlidersIcon() {
    val tint = IqujiLocalContentColor.current
    Canvas(Modifier.size(16.dp)) {
        val stroke = 1.6.dp.toPx()
        drawLine(tint, Offset(2f, size.height * 0.3f), Offset(size.width - 2f, size.height * 0.3f), stroke)
        drawCircle(tint, radius = 2.5.dp.toPx(), center = Offset(size.width * 0.65f, size.height * 0.3f))
        drawLine(tint, Offset(2f, size.height * 0.72f), Offset(size.width - 2f, size.height * 0.72f), stroke)
        drawCircle(tint, radius = 2.5.dp.toPx(), center = Offset(size.width * 0.35f, size.height * 0.72f))
    }
}

@Composable
private fun DemoThemeModeIcon(isDark: Boolean) {
    val tint = IqujiLocalContentColor.current
    Canvas(Modifier.size(16.dp)) {
        if (isDark) {
            drawCircle(tint, radius = 4.2.dp.toPx())
            drawCircle(tint.copy(alpha = 0.25f), radius = 6.8.dp.toPx(), style = Stroke(1.3.dp.toPx()))
        } else {
            drawCircle(tint, radius = 5.5.dp.toPx(), style = Stroke(1.7.dp.toPx()))
        }
    }
}
