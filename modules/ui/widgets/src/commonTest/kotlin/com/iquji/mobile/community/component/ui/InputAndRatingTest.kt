package com.iquji.mobile.community.component.ui

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsConfiguration
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class InputAndRatingTest {
    @Test
    fun inputNamesPersistAndValidationErrorsAreExposedOnTheField() {
        val support = fieldMessage(true, "请输入六位数字")
        val invalid = SemanticsConfiguration().apply { describeField("验证码", support) }
        assertEquals(listOf("验证码"), invalid[SemanticsProperties.ContentDescription])
        assertEquals("请输入六位数字", invalid[SemanticsProperties.Error])
        val valid = SemanticsConfiguration().apply { describeField("搜索记录", null) }
        assertEquals(listOf("搜索记录"), valid[SemanticsProperties.ContentDescription])
        assertFalse(SemanticsProperties.Error in valid)
        assertNull(fieldMessage(false, "  "))
    }

    @Test
    fun menuFollowsTheMeasuredFieldAndStaysInsideTheWindow() {
        val position = FieldMenuPosition(4)
        val window = IntSize(240, 480)
        val popup = IntSize(150, 120)
        val tall = IntRect(10, 60, 215, 175)
        assertEquals(IntOffset(10, 179), position.calculatePosition(tall, window, LayoutDirection.Ltr, popup))
        assertEquals(IntOffset(65, 179), position.calculatePosition(tall, window, LayoutDirection.Rtl, popup))
        val bottom = IntRect(150, 350, 225, 432)
        assertEquals(IntOffset(90, 226), position.calculatePosition(bottom, window, LayoutDirection.Ltr, popup))
        assertEquals(IntOffset.Zero, position.calculatePosition(bottom, window, LayoutDirection.Rtl, IntSize(300, 500)))
    }

    @Test
    fun halfStarsFollowReadingDirectionAndExposeOnlyAvailableActions() {
        assertEquals(0.5f, ratingAt(7f, 100f, 5, allowHalf = true, rtl = false))
        assertEquals(0.5f, ratingAt(93f, 100f, 5, allowHalf = true, rtl = true))
        assertEquals(1f, ratingAt(15f, 100f, 5, allowHalf = true, rtl = false))
        assertEquals(5f, ratingAt(-2f, 100f, 5, allowHalf = false, rtl = true))
        val readOnly = SemanticsConfiguration().apply { ratingProgress(2f, 5, true, null) }
        assertFalse(SemanticsActions.SetProgress in readOnly)
        val sent = mutableListOf<Float>()
        val editable = SemanticsConfiguration().apply { ratingProgress(2f, 5, true) { sent += it } }
        val adjust = checkNotNull(editable[SemanticsActions.SetProgress].action)
        assertEquals(9, editable[SemanticsProperties.ProgressBarRangeInfo].steps)
        assertFalse(adjust(Float.NaN))
        assertFalse(adjust(2.1f))
        assertTrue(adjust(2.6f))
        assertTrue(adjust(9f))
        assertEquals(listOf(2.5f, 5f), sent)
    }
}
