package com.velune.app.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class VeluneAudioQualityTest {
    @Test
    fun defaultIsHigh() {
        assertEquals("High", VeluneAudioQuality.DEFAULT)
    }

    @Test
    fun explicitChoicesArePreservedRegardlessOfCaseAndSpacing() {
        assertEquals("High", VeluneAudioQuality.normalize("High"))
        assertEquals("Auto", VeluneAudioQuality.normalize("Auto"))
        assertEquals("Low", VeluneAudioQuality.normalize("Low"))
        assertEquals("Auto", VeluneAudioQuality.normalize(" auto "))
        assertEquals("Low", VeluneAudioQuality.normalize("LOW"))
        assertEquals("High", VeluneAudioQuality.normalize("high"))
    }

    @Test
    fun missingOrBlankValuesUseTheDefault() {
        assertEquals(VeluneAudioQuality.DEFAULT, VeluneAudioQuality.normalize(null))
        assertEquals(VeluneAudioQuality.DEFAULT, VeluneAudioQuality.normalize(""))
        assertEquals(VeluneAudioQuality.DEFAULT, VeluneAudioQuality.normalize("   "))
    }

    @Test
    fun corruptOrUnknownValuesFallBackToTheDefault() {
        assertEquals(VeluneAudioQuality.DEFAULT, VeluneAudioQuality.normalize("Medium"))
        assertEquals(VeluneAudioQuality.DEFAULT, VeluneAudioQuality.normalize("null"))
        assertEquals(VeluneAudioQuality.DEFAULT, VeluneAudioQuality.normalize("320"))
    }
}
