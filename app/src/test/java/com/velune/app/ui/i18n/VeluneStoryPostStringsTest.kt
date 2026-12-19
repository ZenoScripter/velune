package com.velune.app.ui.i18n

import com.velune.app.data.storypost.StoryPostImportError
import com.velune.app.domain.VeluneLanguageCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VeluneStoryPostStringsTest {

    private fun assertComplete(label: String, values: List<String>) {
        assertEquals(label, VeluneStoryPostStrings.KEY_COUNT, values.size)
        values.forEachIndexed { index, value -> assertTrue("$label[$index] blank", value.isNotBlank()) }
        assertTrue("$label[5] {n}", values[5].contains("{n}"))
        assertTrue("$label[14] {n}", values[14].contains("{n}"))
        assertTrue("$label[14] {total}", values[14].contains("{total}"))
    }

    @Test
    fun everyLanguageHasEveryStringWithPlaceholders() {
        VeluneStoryPostCatalog.codes().forEach { code -> assertComplete(code, VeluneStoryPostCatalog.rawValues(code)) }
        assertComplete(VeluneLanguageCatalog.BRAZILIAN_PORTUGUESE, VeluneStoryPostCatalog.brazilianValues())
    }

    @Test
    fun errorSlotsMatchImportErrors() {
        assertEquals(StoryPostImportError.entries.size, VeluneStoryPostStrings.ERROR_COUNT)
        assertEquals(VeluneStoryPostStrings.KEY_COUNT, VeluneStoryPostStrings.ERROR_OFFSET + VeluneStoryPostStrings.ERROR_COUNT)
        val english = VeluneStoryPostCatalog.forCode("en")
        StoryPostImportError.entries.forEach { error -> assertTrue(english.error(error.ordinal).isNotBlank()) }
    }

    @Test
    fun brazilianPortugueseUsesItsOwnText() {
        val brazil = VeluneStoryPostCatalog.forCode(VeluneLanguageCatalog.BRAZILIAN_PORTUGUESE)
        val portugal = VeluneStoryPostCatalog.forCode("pt")
        assertEquals(VeluneStoryPostCatalog.brazilianValues()[10], brazil.reading)
        assertNotEquals(portugal.reading, brazil.reading)
    }

    @Test
    fun formattedStringsFillPlaceholders() {
        val english = VeluneStoryPostCatalog.forCode("en")
        assertTrue(english.photos(3).contains("3"))
        assertEquals("3 photos", english.photos(3))
        assertEquals("Photo 2 of 5", english.photoPosition(2, 5))
    }
}
