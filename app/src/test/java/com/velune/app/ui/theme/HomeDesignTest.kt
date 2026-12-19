package com.velune.app.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeDesignTest {
    @Test
    fun `header keeps a premium touch friendly scale`() {
        assertTrue(VeluneHomeDesign.SettingsControlHeight >= VelunePlayerDesign.MinimumTouchTarget)
        assertTrue(VeluneHomeDesign.MoodChipHeight >= VelunePlayerDesign.MinimumTouchTarget)
        assertTrue(VeluneHomeDesign.HeaderCorner < VeluneHomeDesign.SettingsControlHeight)
        assertTrue(VeluneHomeDesign.HeaderPadding.value > 0f)
    }

    @Test
    fun `home hierarchy keeps a clear editorial scale`() {
        assertTrue(VeluneHomeDesign.HeaderCorner <= VelunePlayerDesign.CornerLg)
        assertTrue(VeluneHomeDesign.HeroCorner > VeluneHomeDesign.ShelfCorner)
        assertTrue(VeluneHomeDesign.HeroHeight.value >= 240f)
        assertTrue(VeluneHomeDesign.SectionGap > VeluneHomeDesign.SectionGapCompact)
        assertEquals(16f, VeluneHomeDesign.HorizontalInset.value, 0f)
    }

    @Test
    fun `sections separate more than a header separates from its content`() {
        assertTrue(VeluneHomeDesign.SectionStride > VeluneHomeDesign.SectionStrideCompact)
        assertTrue(VeluneHomeDesign.SectionStride > VeluneHomeDesign.SectionGap * 2f)
        assertTrue(VeluneHomeDesign.SectionStrideCompact > VeluneHomeDesign.SectionGapCompact * 2f)
        assertTrue(VeluneHomeDesign.sectionLead(compact = false) > VeluneHomeDesign.sectionLead(compact = true))
        assertEquals(
            VeluneHomeDesign.SectionStride.value,
            (VeluneHomeDesign.sectionLead(compact = false) + VeluneHomeDesign.sectionGap(compact = false)).value,
            0.001f
        )
        assertEquals(
            VeluneHomeDesign.SectionStrideCompact.value,
            (VeluneHomeDesign.sectionLead(compact = true) + VeluneHomeDesign.sectionGap(compact = true)).value,
            0.001f
        )
    }

    @Test
    fun `artwork cards keep one radius family and two widths`() {
        assertTrue(VeluneHomeDesign.ArtworkCorner > VeluneHomeDesign.ShelfCorner)
        assertTrue(VeluneHomeDesign.ArtworkCorner < VeluneHomeDesign.HeroCorner)
        assertTrue(VeluneHomeDesign.ArtworkCardWidth > VeluneHomeDesign.ArtworkGridCardWidth)
        assertTrue(VeluneHomeDesign.ShelfItemGap.value > 0f)
    }
}
