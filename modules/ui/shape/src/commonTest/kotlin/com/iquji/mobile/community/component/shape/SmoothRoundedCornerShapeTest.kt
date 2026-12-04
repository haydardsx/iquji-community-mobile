package com.iquji.mobile.community.component.shape

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class SmoothRoundedCornerShapeTest {
    private val density = Density(density = 1f, fontScale = 1f)

    @Test
    fun zeroRadiusProducesRectangleOutline() {
        val shape = SmoothRoundedCornerShape(0.dp)
        val outline = shape.createOutline(Size(120f, 80f), LayoutDirection.Ltr, density)
        assertIs<Outline.Rectangle>(outline)
    }

    @Test
    fun zeroSmoothingUsesRoundedOutline() {
        val shape = SmoothRoundedCornerShape(16.dp, smoothing = 0f)
        val outline = shape.createOutline(Size(120f, 80f), LayoutDirection.Ltr, density)
        assertIs<Outline.Rounded>(outline)
    }

    @Test
    fun continuousSmoothingExtendsSquircleHandlesWithoutExceedingHalfBounds() {
        val handles = computeSquircleHandles(
            w = 200f,
            h = 100f,
            tl = 18f,
            tr = 18f,
            br = 18f,
            bl = 18f,
            smoothing = CornerSmoothing.Continuous.factor,
        )
        assertTrue(handles.tlX > 18f)
        assertTrue(handles.tlX <= 100f)
        assertTrue(handles.tlY <= 50f)
        assertTrue(handles.kappaRatio < 0.5522848f)

        val clampedSmall = computeSquircleHandles(
            w = 40f,
            h = 40f,
            tl = 20f,
            tr = 20f,
            br = 20f,
            bl = 20f,
            smoothing = CornerSmoothing.Continuous.factor,
        )
        assertEquals(20f, clampedSmall.tlX, 0.001f)
        assertEquals(20f, clampedSmall.trX, 0.001f)
    }

    @Test
    fun clampRadiiPreventsOverflowOnSmallContainers() {
        val clamped = clampRadiiToBounds(width = 40f, height = 30f, tl = 30f, tr = 30f, br = 30f, bl = 30f)
        assertTrue(clamped[0] + clamped[1] <= 40.001f)
        assertTrue(clamped[0] + clamped[3] <= 30.001f)
        assertEquals(clamped[0], clamped[2], 0.001f)
    }
}
