package com.iquji.mobile.community.component.blur

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf

/** 协调当前作用域中已激活的模态浮层数量，驱动底层页面景深模糊联动。 */
@Stable
public class ModalBlurCoordinator {
    public var activeModalCount: Int by mutableIntStateOf(0)
        private set

    internal fun acquire() {
        activeModalCount += 1
    }

    internal fun release() {
        activeModalCount = (activeModalCount - 1).coerceAtLeast(0)
    }
}

/** 向当前组件子树暴露最近可用背景模糊采样源的局部上下文；弹窗等跨窗口容器应将其置空。 */
public val LocalBackdrop = staticCompositionLocalOf<BackdropState?> { null }

/** 向当前组件子树暴露模态景深模糊协调器的局部上下文。 */
public val LocalModalBlur = staticCompositionLocalOf<ModalBlurCoordinator?> { null }

/** 在页面根部注入共享背景采样源 [state] 与模态景深模糊协调器 [modalCoordinator]。 */
@Composable
public fun BackdropHost(
    state: BackdropState = rememberBackdropState(),
    modalCoordinator: ModalBlurCoordinator = remember { ModalBlurCoordinator() },
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalBackdrop provides state,
        LocalModalBlur provides modalCoordinator,
        content = content,
    )
}

/** 登记当前存在活跃模态浮层，在其进入组合时增强底层模糊、销毁时自动释放。 */
@Composable
public fun RegisterModalBlur() {
    val coordinator = LocalModalBlur.current
    DisposableEffect(coordinator) {
        coordinator?.acquire()
        onDispose { coordinator?.release() }
    }
}
