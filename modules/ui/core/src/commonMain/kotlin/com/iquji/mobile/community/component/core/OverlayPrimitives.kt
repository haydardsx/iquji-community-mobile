package com.iquji.mobile.community.component.core

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.dismiss
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.iquji.mobile.community.component.blur.LocalBackdrop
import com.iquji.mobile.community.component.blur.RegisterModalBlur
import com.iquji.mobile.community.component.theme.IqujiThemeTokens
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.coroutines.resume
import kotlin.math.roundToInt

/** 轻提示停留时长预设。 */
public enum class NoticeDuration {
    Short,
    Long,
    Indefinite,
}

/** 轻提示消失结果：超时/手动关闭，或点击了主动作。 */
public enum class NoticeDismissResult {
    Dismissed,
    ActionPerformed,
}

/** 当前正在展示的一条轻提示数据契约。 */
@Stable
public interface NoticeData {
    public val message: String
    public val actionLabel: String?
    public val duration: NoticeDuration

    public fun dismiss()

    public fun performAction()
}

private class NoticeDataImpl(
    override val message: String,
    override val actionLabel: String?,
    override val duration: NoticeDuration,
    private val continuation: CancellableContinuation<NoticeDismissResult>,
) : NoticeData {
    override fun dismiss() {
        if (continuation.isActive) continuation.resume(NoticeDismissResult.Dismissed)
    }

    override fun performAction() {
        if (continuation.isActive) continuation.resume(NoticeDismissResult.ActionPerformed)
    }
}

/** 零 Material 依赖的协程串行轻提示队列状态。 */
@Stable
public class NoticeHostState {
    private val mutex = Mutex()

    public var currentNotice: NoticeData? by mutableStateOf(null)
        private set

    /** 将轻提示加入队列并挂起直至关闭或用户触发操作。 */
    public suspend fun showNotice(
        message: String,
        actionLabel: String? = null,
        duration: NoticeDuration = NoticeDuration.Short,
    ): NoticeDismissResult =
        mutex.withLock {
            try {
                suspendCancellableCoroutine { continuation ->
                    currentNotice = NoticeDataImpl(
                        message = message,
                        actionLabel = actionLabel,
                        duration = duration,
                        continuation = continuation,
                    )
                }
            } finally {
                currentNotice = null
            }
        }

    /** 立即关闭当前显示的轻提示（如有）。 */
    public fun dismissCurrent() {
        currentNotice?.dismiss()
    }
}

/** 创建并记住 [NoticeHostState]。 */
@Composable
public fun rememberNoticeHostState(): NoticeHostState = remember { NoticeHostState() }

/** 负责定时自动消除与出入场动画的轻提示宿主原语。 */
@Composable
public fun NoticeHost(
    hostState: NoticeHostState,
    modifier: Modifier = Modifier,
    content: @Composable (NoticeData) -> Unit,
) {
    val current = hostState.currentNotice
    val accessibility = LocalAccessibilityManager.current
    LaunchedEffect(current, accessibility) {
        if (current != null) {
            val timeoutMs = when (current.duration) {
                NoticeDuration.Short -> 3500L
                NoticeDuration.Long -> 6500L
                NoticeDuration.Indefinite -> 0L
            }
            if (timeoutMs > 0L) {
                val recommended = accessibility?.calculateRecommendedTimeoutMillis(
                    originalTimeoutMillis = timeoutMs,
                    containsText = true,
                    containsControls = current.actionLabel != null,
                )
                delay(maxOf(timeoutMs, recommended ?: timeoutMs))
                current.dismiss()
            }
        }
    }

    AnimatedVisibility(
        visible = current != null,
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite },
        enter = fadeIn(MotionDefaults.controlTween()) + slideInVertically(MotionDefaults.snappySpring()) { it / 2 },
        exit = fadeOut(MotionDefaults.controlTween()) + slideOutVertically(MotionDefaults.controlTween()) { it / 2 },
    ) {
        current?.let { content(it) }
    }
}

/** 无样式对话框宿主：自动向背景模糊协调器注册模态层级，并隔离弹出窗口的 Backdrop 递归采样。 */
@Composable
public fun CoreDialog(
    onDismissRequest: () -> Unit,
    properties: DialogProperties = DialogProperties(usePlatformDefaultWidth = false),
    content: @Composable () -> Unit,
) {
    RegisterModalBlur()
    Dialog(onDismissRequest = onDismissRequest, properties = properties) {
        CompositionLocalProvider(LocalBackdrop provides null) {
            AnimatedPresence(
                modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing),
                initialScale = 0.94f,
            ) {
                content()
            }
        }
    }
}

/** 无样式底部模态抽屉宿主：包含景深模糊协调、半透明遮罩消散与纵向上滑进退动画。 */
@Composable
public fun CoreModalSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    scrimColor: Color = IqujiThemeTokens.colors.scrim,
    dismissOnScrimClick: Boolean = true,
    sheetContent: @Composable BoxScope.() -> Unit,
) {
    RegisterModalBlur()
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = dismissOnScrimClick),
    ) {
        CompositionLocalProvider(LocalBackdrop provides null) {
            Box(
                modifier = modifier.fillMaxSize().background(scrimColor),
                contentAlignment = Alignment.BottomCenter,
            ) {
                if (dismissOnScrimClick) {
                    Box(Modifier.matchParentSize().pointerInput(onDismissRequest) {
                        detectTapGestures { onDismissRequest() }
                    })
                }
                AnimatedVisibility(
                    visible = shown,
                    enter = fadeIn(MotionDefaults.overlayTween()) + slideInVertically(MotionDefaults.gentleSpring()) { it / 2 },
                    exit = fadeOut(MotionDefaults.controlTween()) + slideOutVertically(MotionDefaults.controlTween()) { it / 2 },
                ) {
                    Box(
                        // 拦住抽屉空白区域上的穿透点击，避免为读屏添加无动作的按钮。
                        modifier = Modifier.pointerInput(Unit) {}
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                            .semantics {
                                dismiss {
                                    onDismissRequest()
                                    true
                                }
                            },
                        content = sheetContent,
                    )
                }
            }
        }
    }
}

/** 引导提示锚点注册表，记录控件在窗口坐标系中的最新布局矩形。 */
@Stable
public class TourAnchorRegistry {
    internal val anchors = mutableStateMapOf<String, IntRect>()

    /** 更新指定锚点的窗口坐标矩形。 */
    public fun update(key: String, bounds: IntRect) {
        anchors[key] = bounds
    }

    /** 按标识符读取锚点窗口坐标矩形（不存在时返回 `null`）。 */
    public fun resolve(key: String): IntRect? = anchors[key]
}

/** 创建并记住页面作用域内的 [TourAnchorRegistry]。 */
@Composable
public fun rememberTourAnchorRegistry(): TourAnchorRegistry = remember { TourAnchorRegistry() }

/** 标记目标组件作为引导提示的锚点；提示文本与操作语义交由浮层自身承载。 */
public fun Modifier.registerTourAnchor(
    key: String,
    registry: TourAnchorRegistry,
): Modifier = onGloballyPositioned { coordinates ->
    val rect = coordinates.boundsInWindow()
    registry.update(
        key,
        IntRect(
            rect.left.roundToInt(),
            rect.top.roundToInt(),
            rect.right.roundToInt(),
            rect.bottom.roundToInt(),
        ),
    )
}

/** 计算引导浮层相对于目标锚点的安全窗口偏移，自动翻转上下位置并遵循 LTR / RTL 对齐方向。 */
public fun computePromptOffset(
    anchor: IntRect?,
    window: IntSize,
    prompt: IntSize,
    gapPx: Int,
    direction: LayoutDirection,
): IntOffset {
    val maxX = maxOf(0, window.width - prompt.width)
    val maxY = maxOf(0, window.height - prompt.height)
    if (anchor == null) return IntOffset(maxX / 2, maxY / 2)
    val preferredX = if (direction == LayoutDirection.Ltr) anchor.left else anchor.right - prompt.width
    val fitsAbove = anchor.top >= prompt.height + gapPx
    val preferredY = if (fitsAbove) anchor.top - prompt.height - gapPx else anchor.bottom + gapPx
    return IntOffset(preferredX.coerceIn(0, maxX), preferredY.coerceIn(0, maxY))
}
