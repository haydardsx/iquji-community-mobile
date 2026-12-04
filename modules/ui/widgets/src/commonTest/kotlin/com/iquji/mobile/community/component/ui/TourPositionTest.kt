package com.iquji.mobile.community.component.ui

import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import kotlin.test.Test
import kotlin.test.assertEquals

class TourPositionTest {
    private val window = IntSize(200, 300)
    private val prompt = IntSize(80, 60)

    @Test
    fun absentAnchorKeepsActionsVisible() {
        assertEquals(IntOffset(60, 120), promptOffset(null, window, prompt, 8, LayoutDirection.Ltr))
    }

    @Test
    fun flipsBelowTopAndAlignsWithReadingDirection() {
        val target = IntRect(50, 10, 100, 30)
        assertEquals(IntOffset(50, 38), promptOffset(target, window, prompt, 8, LayoutDirection.Ltr))
        assertEquals(IntOffset(20, 38), promptOffset(target, window, prompt, 8, LayoutDirection.Rtl))
    }

    @Test
    fun largePromptIsAnchoredWithinWindow() {
        val target = IntRect(190, 260, 200, 285)
        assertEquals(IntOffset.Zero, promptOffset(target, window, IntSize(250, 330), 8, LayoutDirection.Ltr))
    }
}
