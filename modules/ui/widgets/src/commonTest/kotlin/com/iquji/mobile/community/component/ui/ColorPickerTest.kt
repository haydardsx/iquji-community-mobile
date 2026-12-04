package com.iquji.mobile.community.component.ui

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ColorPickerTest {
    @Test
    fun acceptsShortAndLongCssFormsIncludingAlpha() {
        assertEquals(Color(0xffaabbcc), IqujiParseHexColor("#abc"))
        assertEquals(Color(0x44aabbcc), IqujiParseHexColor("abc4"))
        assertEquals("#aabbcc44", formatHexColor(IqujiParseHexColor("#aabbcc44")!!))
        assertEquals("#112233", formatHexColor(IqujiParseHexColor("#112233ff")!!))
    }

    @Test
    fun incompleteInputDoesNotReplaceTheSelection() {
        assertNull(IqujiParseHexColor("#12"))
        assertNull(IqujiParseHexColor("wrong"))
        assertNull(IqujiParseHexColor("#FFFFxx"))
    }
}
