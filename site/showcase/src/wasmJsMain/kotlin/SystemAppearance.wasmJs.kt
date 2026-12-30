package com.iquji.mobile.community.component.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

@OptIn(kotlin.js.ExperimentalWasmJsInterop::class)
private fun prefersReducedMotion(): Boolean = js("matchMedia('(prefers-reduced-motion: reduce)').matches")

@OptIn(kotlin.js.ExperimentalWasmJsInterop::class)
private fun watchMotion(callback: () -> Unit): () -> Unit =
    js("(() => { const query = matchMedia('(prefers-reduced-motion: reduce)'); query.addEventListener('change', callback); return () => query.removeEventListener('change', callback) })()")

/** 透明度由预览宿主随主题配置推送，动效偏好可在不切换主题时独立变化。 */
@Composable
internal actual fun systemAppearance(): SystemAppearance {
    var motion by remember { mutableStateOf(prefersReducedMotion()) }
    DisposableEffect(Unit) {
        val stop = watchMotion { motion = prefersReducedMotion() }
        onDispose { stop() }
    }
    return SystemAppearance(reducedMotion = motion)
}
