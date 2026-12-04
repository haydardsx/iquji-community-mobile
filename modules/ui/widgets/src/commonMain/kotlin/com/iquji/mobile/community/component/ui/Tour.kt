package com.iquji.mobile.community.component.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.iquji.mobile.community.component.core.AnimatedPresence
import com.iquji.mobile.community.component.core.TourAnchorRegistry
import com.iquji.mobile.community.component.core.computePromptOffset
import com.iquji.mobile.community.component.core.registerTourAnchor
import com.iquji.mobile.community.component.core.rememberTourAnchorRegistry
import com.iquji.mobile.community.component.glass.GlassDefaults
import com.iquji.mobile.community.component.glass.GlassSurface

public typealias IqujiTourAnchors = TourAnchorRegistry

/** 在页面作用域创建并记住功能引导锚点注册表。 */
@Composable
public fun IqujiRememberTourAnchors(): IqujiTourAnchors = rememberTourAnchorRegistry()

/** 记录被标注组件的实时窗口坐标，供 [IqujiTourPrompt] 自动定位。 */
public fun Modifier.IqujiTourAnchor(key: String, anchors: IqujiTourAnchors): Modifier =
    registerTourAnchor(key = key, registry = anchors)

internal fun promptOffset(
    anchor: IntRect?,
    window: IntSize,
    prompt: IntSize,
    gapPx: Int,
    direction: LayoutDirection,
): IntOffset = computePromptOffset(anchor, window, prompt, gapPx, direction)

/** 锚定在目标控件上方或下方的悬浮毛玻璃引导卡片。 */
@Composable
public fun IqujiTourPrompt(
    anchors: IqujiTourAnchors,
    targetKey: String,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val tokens = IqujiThemeTokens.colors
    val anchor = anchors.resolve(targetKey)
    val gap = with(LocalDensity.current) { 10.dp.roundToPx() }
    val provider = object : PopupPositionProvider {
        override fun calculatePosition(
            anchorBounds: IntRect,
            windowSize: IntSize,
            layoutDirection: LayoutDirection,
            popupContentSize: IntSize,
        ): IntOffset = promptOffset(anchor, windowSize, popupContentSize, gap, layoutDirection)
    }

    Popup(
        popupPositionProvider = provider,
        onDismissRequest = onDismissRequest,
        properties = PopupProperties(focusable = true),
    ) {
        CompositionLocalProvider(IqujiLocalBackdrop provides null) {
            AnimatedPresence(initialScale = 0.94f) {
                GlassSurface(
                    modifier = modifier
                        .padding(horizontal = 16.dp)
                        .widthIn(max = 310.dp),
                    style = GlassDefaults.overlay(shape = IqujiThemeTokens.shapes.panel),
                ) {
                    Box(Modifier.fillMaxWidth().padding(16.dp)) {
                        CompositionLocalProvider(IqujiLocalContentColor provides tokens.ink) {
                            Column { content() }
                        }
                    }
                }
            }
        }
    }
}
