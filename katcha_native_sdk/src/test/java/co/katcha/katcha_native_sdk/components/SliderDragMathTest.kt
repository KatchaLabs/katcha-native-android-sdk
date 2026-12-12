package co.katcha.katcha_native_sdk.components

import org.junit.Assert.assertEquals
import org.junit.Test

class SliderDragMathTest {

    @Test
    fun calculateThumbTranslation_respectsTouchOffset() {
        val translation = SliderDragMath.calculateThumbTranslation(
            rawX = 220f,
            containerX = 100,
            maxX = 300,
            offsetX = 20f
        )

        assertEquals(100f, translation, 0.001f)
    }

    @Test
    fun calculateThumbTranslation_clampsToZero() {
        val translation = SliderDragMath.calculateThumbTranslation(
            rawX = 80f,
            containerX = 100,
            maxX = 300,
            offsetX = 30f
        )

        assertEquals(0f, translation, 0.001f)
    }

    @Test
    fun calculateThumbTranslation_clampsToMaxValue() {
        val translation = SliderDragMath.calculateThumbTranslation(
            rawX = 520f,
            containerX = 100,
            maxX = 300,
            offsetX = 10f
        )

        assertEquals(300f, translation, 0.001f)
    }

    @Test
    fun calculateThumbTranslation_returnsZeroWhenRangeIsInvalid() {
        val translation = SliderDragMath.calculateThumbTranslation(
            rawX = 200f,
            containerX = 100,
            maxX = 0,
            offsetX = 20f
        )

        assertEquals(0f, translation, 0.001f)
    }
}
