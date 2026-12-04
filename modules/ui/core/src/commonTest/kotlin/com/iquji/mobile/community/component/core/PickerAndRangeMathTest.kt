package com.iquji.mobile.community.component.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PickerAndRangeMathTest {
    @Test
    fun rangeSliderMathPreventsCrossingAndEnforcesSpan() {
        val bounds = 0f..100f
        val current = 20f..80f
        val pushedStart = updateRangeStart(current, bounds, targetFraction = 0.95f, minSpan = 10f)
        assertEquals(70f, pushedStart.start)
        assertEquals(80f, pushedStart.endInclusive)

        val pulledEnd = updateRangeEnd(current, bounds, targetFraction = 0.1f, minSpan = 10f)
        assertEquals(20f, pulledEnd.start)
        assertEquals(30f, pulledEnd.endInclusive)

        assertEquals(0, nearestRangeThumb(0.15f, 0.2f, 0.8f))
        assertEquals(1, nearestRangeThumb(0.85f, 0.2f, 0.8f))
        assertEquals(1, nearestRangeThumb(0.55f, 0.5f, 0.5f))
    }

    @Test
    fun timeValueValidatesAndFormats12And24Hours() {
        assertEquals("00:05", TimeValue(0, 5).format24Hour())
        assertEquals("13:45", TimeValue(13, 45).format24Hour())
        val (morning, pm1) = TimeValue(0, 30).format12Hour()
        assertEquals("12:30", morning)
        assertFalse(pm1)
        val (afternoon, pm2) = TimeValue(15, 7).format12Hour()
        assertEquals("03:07", afternoon)
        assertTrue(pm2)
        assertFailsWith<IllegalArgumentException> { TimeValue(24, 0) }
        assertFailsWith<IllegalArgumentException> { TimeValue(12, 60) }
    }

    @Test
    fun wheelIndexAndSwipeRevealTargetsComputePredictably() {
        assertEquals(3, computeWheelCenteredIndex(firstVisibleIndex = 2, firstVisibleOffsetPx = -40, itemExtentPx = 50, itemCount = 10))
        assertEquals(9, computeWheelCenteredIndex(firstVisibleIndex = 9, firstVisibleOffsetPx = -40, itemExtentPx = 50, itemCount = 10))
        assertEquals(-120f, clampSwipeRevealOffset(-180f, 120f))
        assertEquals(0f, clampSwipeRevealOffset(40f, 120f))
        assertEquals(-120f, resolveSwipeRevealTarget(-55f, 120f))
        assertEquals(0f, resolveSwipeRevealTarget(-40f, 120f))
        assertEquals(-120f, resolveSwipeRevealTarget(-10f, 120f, velocityXPxPerSec = -600f))
    }
}
