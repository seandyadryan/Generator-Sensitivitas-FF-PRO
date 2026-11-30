package com.deploydulupulangnanti.sensiffpro

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.roundToInt

class TuningTest {
    @Test
    fun standardBalancedSetupHasAllSixReferenceValues() {
        val output = generate(TuningInput())
        assertEquals(listOf(172, 159, 141, 116, 61, 120), output.values)
        assertEquals(8, output.asText().lines().size)
        assertTrue(output.asText().contains("2× scope: 141"))
    }

    @Test
    fun allInputsRespectTheSelectedSliderRange() {
        for (device in ScreenSize.entries) {
            for (style in PlayStyle.entries) {
                val full = generate(TuningInput(device, style, 200))
                val half = generate(TuningInput(device, style, 100))
                assertEquals(6, full.values.size)
                assertTrue(full.values.all { it in 0..200 })
                assertTrue(half.values.all { it in 0..100 })
                full.values.zip(half.values).forEach { (fullValue, halfValue) ->
                    assertTrue(kotlin.math.abs((fullValue / 2f).roundToInt() - halfValue) <= 1)
                }
            }
        }
    }

    @Test
    fun styleAndScreenChangeExpectedValues() {
        val close = generate(TuningInput(ScreenSize.Compact, PlayStyle.CloseRange))
        val balanced = generate(TuningInput())
        val long = generate(TuningInput(ScreenSize.Large, PlayStyle.LongRange))
        assertTrue(close.values[Setting.General.ordinal] > balanced.values[Setting.General.ordinal])
        assertTrue(long.values[Setting.Sniper.ordinal] < balanced.values[Setting.Sniper.ordinal])
    }

    @Test
    fun editingChangesOnlyTheSelectedSettingAndClampsIt() {
        val output = generate(TuningInput(scale = 100))
        val edited = output.withValue(Setting.Scope4, 123).withValue(Setting.FreeLook, -5)
        assertEquals(listOf(86, 80, 71, 100, 31, 0), edited.values)
        assertEquals(listOf(86, 80, 71, 58, 31, 60), output.values)
    }
}
