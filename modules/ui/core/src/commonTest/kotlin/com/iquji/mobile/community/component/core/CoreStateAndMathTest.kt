package com.iquji.mobile.community.component.core

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsConfiguration
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CoreStateAndMathTest {
    @Test
    fun assistiveSliderActionsUseTheSameStepsAndCompletionRulesAsTouch() {
        val sent = mutableListOf<Float>()
        var finished = 0
        fun slider(enabled: Boolean) = SemanticsConfiguration().apply {
            sliderProgress(-5f, -10f..10f, 3, enabled, { sent += it }, { finished++ })
        }

        val enabled = slider(true)
        val adjust = checkNotNull(enabled[SemanticsActions.SetProgress].action)
        assertEquals(3, enabled[SemanticsProperties.ProgressBarRangeInfo].steps)
        assertFalse(adjust(Float.NaN))
        assertFalse(adjust(-4f))
        assertTrue(adjust(3.5f))
        assertTrue(adjust(99f))
        assertEquals(listOf(5f, 10f), sent)
        assertEquals(2, finished)

        val disabled = slider(false)
        assertTrue(SemanticsProperties.Disabled in disabled)
        assertFalse(SemanticsActions.SetProgress in disabled)
    }

    @Test
    fun filterAndSelectionPreserveDisabledAndHiddenEntries() {
        val options = listOf(ChoiceOption("a", "Design", "Drawing"), ChoiceOption("b", "Audio"))
        val filter = ChoiceFilter("draw", {}, "Search")
        assertEquals(listOf(options.first()), filterChoiceOptions(options, filter))
        assertEquals(listOf(options.last()), filterChoiceOptions(options, filter.copy(query = "AUDIO")))
        assertEquals(options, filterChoiceOptions(options, filter.copy(query = "  ")))

        val old = setOf("hidden")
        val updated = toggleChoiceKey(old, options.first(), true)
        assertEquals(setOf("hidden", "a"), updated)
        assertEquals(updated, toggleChoiceKey(updated, options.first().copy(enabled = false), false))
        assertEquals(old, toggleChoiceKey(updated, options.first(), false))
    }

    @Test
    fun paginationComputesBoundedOneBasedWindows() {
        assertEquals(PageMetrics(0, 0, 0, 0), computePageMetrics(1, 10, 0))
        assertEquals(PageMetrics(2, 2, 11, 11), computePageMetrics(5, 10, 11))
        assertEquals(
            PageMetrics(1, 1, 1, Int.MAX_VALUE.toLong()),
            computePageMetrics(0, Int.MAX_VALUE, Int.MAX_VALUE),
        )
        assertFailsWith<IllegalArgumentException> { computePageMetrics(1, 0, 2) }
    }

    @Test
    fun sliderStepperAndCodeHelpersEnforceBounds() {
        assertEquals(0f, boundedSliderValue(-2f, 0f..10f))
        assertEquals(6.5f, boundedSliderValue(6.5f, 0f..10f))
        assertEquals(5f, quantizeSliderFraction(0.49f, 0f..10f, steps = 1))
        assertFailsWith<IllegalArgumentException> { boundedSliderValue(Float.NaN, 0f..10f) }

        assertEquals(0, nextStepperValue(-4, 0, 10, 2, false))
        assertEquals(Int.MAX_VALUE, nextStepperValue(Int.MAX_VALUE - 1, Int.MIN_VALUE, Int.MAX_VALUE, 10, true))
        assertEquals(Int.MIN_VALUE, nextStepperValue(Int.MIN_VALUE + 1, Int.MIN_VALUE, Int.MAX_VALUE, 10, false))

        assertEquals("1234", filterCodeDigits("1 2-345", 4))
        assertEquals("١٢", filterCodeDigits("١٢", 6))
        assertFailsWith<IllegalArgumentException> { filterCodeDigits("1", 0) }
    }

    @Test
    fun collapsibleStateAndPromptOffsetBehavePredictably() {
        val state = CollapsibleState(initialExpanded = false)
        assertFalse(state.expanded)
        state.toggle()
        assertTrue(state.expanded)
        state.collapse()
        assertFalse(state.expanded)

        val window = IntSize(200, 300)
        val prompt = IntSize(80, 60)
        assertEquals(IntOffset(60, 120), computePromptOffset(null, window, prompt, 8, LayoutDirection.Ltr))
        val target = IntRect(50, 10, 100, 30)
        assertEquals(IntOffset(50, 38), computePromptOffset(target, window, prompt, 8, LayoutDirection.Ltr))
        assertEquals(IntOffset(20, 38), computePromptOffset(target, window, prompt, 8, LayoutDirection.Rtl))
    }
}
