package com.velune.app.ui.theme

import com.velune.app.domain.VeluneVisualPerformance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VeluneVisualPerformanceTest {

    @Test
    fun fullKeepsEveryEffectEvenOnConstrainedDevices() {
        val capabilities = resolveVisualCapabilities(
            selected = VeluneVisualPerformance.Full,
            animationsEnabled = true,
            lowRamDevice = true,
            powerSaveMode = true
        )
        assertEquals(VeluneVisualCapabilities.Full, capabilities)
    }

    @Test
    fun compositionDefaultMatchesFull() {
        assertEquals(
            VeluneVisualCapabilities.Full,
            resolveVisualCapabilities(VeluneVisualPerformance.Full, true, false, false)
        )
    }

    @Test
    fun smoothDropsDecorativeCostButNeverDependsOnDeviceSignals() {
        listOf(false, true).forEach { lowRam ->
            listOf(false, true).forEach { powerSave ->
                val capabilities = resolveVisualCapabilities(VeluneVisualPerformance.Smooth, true, lowRam, powerSave)
                assertFalse(capabilities.decorativeMotion)
                assertFalse(capabilities.depthTransitions)
                assertFalse(capabilities.microMotion)
                assertFalse(capabilities.heavyBlur)
            }
        }
    }

    @Test
    fun autoResolvesFromStableDeviceSignalsOnly() {
        assertEquals(
            VeluneVisualPerformance.Full,
            resolveVisualPerformance(VeluneVisualPerformance.Auto, lowRamDevice = false, powerSaveMode = false)
        )
        assertEquals(
            VeluneVisualPerformance.Smooth,
            resolveVisualPerformance(VeluneVisualPerformance.Auto, lowRamDevice = true, powerSaveMode = false)
        )
        assertEquals(
            VeluneVisualPerformance.Smooth,
            resolveVisualPerformance(VeluneVisualPerformance.Auto, lowRamDevice = false, powerSaveMode = true)
        )
    }

    @Test
    fun autoIsDeterministicForTheSameSignals() {
        val first = resolveVisualCapabilities(VeluneVisualPerformance.Auto, true, false, true)
        repeat(20) {
            assertEquals(first, resolveVisualCapabilities(VeluneVisualPerformance.Auto, true, false, true))
        }
    }

    @Test
    fun reducedMotionTurnsOffMotionButKeepsFullMaterial() {
        val capabilities = resolveVisualCapabilities(VeluneVisualPerformance.Full, false, false, false)
        assertFalse(capabilities.decorativeMotion)
        assertFalse(capabilities.depthTransitions)
        assertFalse(capabilities.microMotion)
        assertTrue(capabilities.heavyBlur)
    }
}
