package com.iquji.mobile.community.component.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.UIKit.UIAccessibilityIsReduceMotionEnabled
import platform.UIKit.UIAccessibilityIsReduceTransparencyEnabled
import platform.UIKit.UIAccessibilityReduceMotionStatusDidChangeNotification
import platform.UIKit.UIAccessibilityReduceTransparencyStatusDidChangeNotification

private fun currentAppearance() = SystemAppearance(
    reducedMotion = UIAccessibilityIsReduceMotionEnabled(),
    reducedTransparency = UIAccessibilityIsReduceTransparencyEnabled(),
)

@Composable
internal actual fun systemAppearance(): SystemAppearance {
    var appearance by remember { mutableStateOf(currentAppearance()) }
    DisposableEffect(Unit) {
        val center = NSNotificationCenter.defaultCenter
        val observers = listOfNotNull(
            UIAccessibilityReduceMotionStatusDidChangeNotification,
            UIAccessibilityReduceTransparencyStatusDidChangeNotification,
        ).map { name ->
            center.addObserverForName(name, null, NSOperationQueue.mainQueue) { appearance = currentAppearance() }
        }
        onDispose { observers.forEach { center.removeObserver(it) } }
    }
    return appearance
}
