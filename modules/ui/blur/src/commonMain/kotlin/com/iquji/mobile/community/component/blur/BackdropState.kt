package com.iquji.mobile.community.component.blur

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.GlobalPositionAwareModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.TraversableNode
import androidx.compose.ui.node.traverseAncestors
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp

/** 记录宿主区域可用于上层毛玻璃或景深图层实时采样的共享图形层状态。 */
@Stable
public class BackdropState internal constructor(
    internal val layer: GraphicsLayer,
) {
    /** 采样源存在不代表渲染后端支持模糊。上层可据此选用不透明材质。 */
    public val isBlurSupported: Boolean = BlurEffect(1f, 1f, TileMode.Clamp).isSupported()

    internal var sourcePositionInRoot: Offset by mutableStateOf(Offset.Zero)
    internal var hasRecordedContent: Boolean = false
    internal var isRecording: Boolean = false
}

/** 创建并记忆跨平台背景模糊采样状态。 */
@Composable
public fun rememberBackdropState(): BackdropState {
    val layer = rememberGraphicsLayer()
    return remember(layer) { BackdropState(layer) }
}

private object BackdropSourceTraverseKey

private class BackdropSourceNode(
    var state: BackdropState,
) : Modifier.Node(),
    DrawModifierNode,
    GlobalPositionAwareModifierNode,
    TraversableNode {

    override val traverseKey: Any = BackdropSourceTraverseKey

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        val pos = coordinates.positionInRoot()
        if (pos != state.sourcePositionInRoot) {
            state.sourcePositionInRoot = pos
        }
    }

    override fun ContentDrawScope.draw() {
        if (state.isRecording) {
            drawContent()
            return
        }
        state.isRecording = true
        try {
            val contentScope = this
            state.layer.record {
                contentScope.drawContent()
            }
            state.hasRecordedContent = true
        } finally {
            state.isRecording = false
        }
        drawLayer(state.layer)
    }
}

private data class BackdropSourceElement(
    val state: BackdropState,
) : ModifierNodeElement<BackdropSourceNode>() {
    override fun create(): BackdropSourceNode = BackdropSourceNode(state)
    override fun update(node: BackdropSourceNode) {
        node.state = state
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "backdropSource"
    }
}

private class BackdropBlurDrawNode(
    var state: BackdropState,
) : Modifier.Node(),
    DrawModifierNode,
    GlobalPositionAwareModifierNode {

    private var selfPositionInRoot: Offset = Offset.Zero
    private var isNestedInSameSource: Boolean = false

    override fun onAttach() {
        recomputeAncestorCycle()
    }

    fun updateState(newState: BackdropState) {
        if (state !== newState) {
            state = newState
            recomputeAncestorCycle()
        }
    }

    private fun recomputeAncestorCycle() {
        var foundSameSource = false
        traverseAncestors(BackdropSourceTraverseKey) { node ->
            if (node is BackdropSourceNode && node.state === state) {
                foundSameSource = true
                false
            } else {
                true
            }
        }
        isNestedInSameSource = foundSameSource
    }

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        val pos = coordinates.positionInRoot()
        if (pos != selfPositionInRoot) {
            selfPositionInRoot = pos
        }
    }

    override fun ContentDrawScope.draw() {
        if (!isNestedInSameSource && !state.isRecording && state.hasRecordedContent && size.width > 0f && size.height > 0f) {
            val delta = state.sourcePositionInRoot - selfPositionInRoot
            translate(left = delta.x, top = delta.y) {
                drawLayer(state.layer)
            }
        }
        drawContent()
    }
}

private data class BackdropBlurElement(
    val state: BackdropState,
) : ModifierNodeElement<BackdropBlurDrawNode>() {
    override fun create(): BackdropBlurDrawNode = BackdropBlurDrawNode(state)
    override fun update(node: BackdropBlurDrawNode) {
        node.updateState(state)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "backdropBlur"
    }
}

/**
 * 将当前容器的绘制输出录入共享 [BackdropState]，供上层兄弟视图执行实时高斯模糊。
 *
 * 通过 [BackdropState.isRecording] 与子树祖先遍历双重防线，
 * 彻底阻断 Android HWUI 及 Skia 渲染管线中可能出现的自环 `RenderNode` 递归。
 */
public fun Modifier.backdropSource(state: BackdropState): Modifier =
    if (state.isBlurSupported) this then BackdropSourceElement(state) else this

/**
 * 对来自兄弟背景层 [state] 的重叠像素实时施加高斯模糊并按 [shape] 裁剪。
 *
 * 若当前视图位于同一 [state] 的子孙节点内或模糊半径过小，则自动安全跳过，绝不会触发自环图层引用。
 */
@Composable
public fun Modifier.backdropBlur(
    state: BackdropState?,
    blurRadius: Dp,
    shape: Shape = RectangleShape,
): Modifier {
    if (state == null || !state.isBlurSupported) return this
    val density = LocalDensity.current
    val blurPx = with(density) { blurRadius.toPx() }
    if (!blurPx.isFinite() || blurPx <= 0.5f) return this
    val blur = remember(blurPx) { BlurEffect(blurPx, blurPx, TileMode.Clamp) }
    return this
        .graphicsLayer {
            renderEffect = blur
            clip = true
            this.shape = shape
        }
        .then(BackdropBlurElement(state))
}
