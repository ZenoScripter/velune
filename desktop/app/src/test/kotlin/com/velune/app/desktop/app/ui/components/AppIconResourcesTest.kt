package com.velune.app.desktop.app.ui.components

import com.velune.app.domain.VeluneAppIcon
import com.velune.app.ui.i18n.IconStudioText
import com.velune.app.desktop.app.ui.screens.iconStudioCopy
import java.io.File
import javax.imageio.ImageIO
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppIconResourcesTest {
    @Test
    fun everyAlternativeIconShipsASquareDesktopImage() {
        val folder = listOf(File("src/main/launcher-icons"), File("app/src/main/launcher-icons")).first(File::isDirectory)
        VeluneAppIcon.entries.filterNot { it.isDefault }.forEach { icon ->
            val image = ImageIO.read(File(folder, "velune_icon_${icon.id}.png"))
            assertEquals(icon.id, image.width, image.height)
            assertTrue(icon.id, image.width >= 128)
        }
    }

    @Test
    fun unknownStoredIconFallsBackToOriginal() {
        assertEquals(VeluneAppIcon.Aurora, VeluneAppIcon.fromId(""))
        assertEquals(VeluneAppIcon.Aurora, VeluneAppIcon.fromId("removed"))
        assertEquals(VeluneAppIcon.Gold, VeluneAppIcon.fromId("gold"))
    }

    @Test
    fun iconStudioCopyResolvesOnDesktop() {
        val copy = iconStudioCopy("en")
        assertEquals("Icon Studio", copy[IconStudioText.Title])
        assertTrue(VeluneAppIcon.entries.map(copy::name).none(String::isBlank))
    }
}
