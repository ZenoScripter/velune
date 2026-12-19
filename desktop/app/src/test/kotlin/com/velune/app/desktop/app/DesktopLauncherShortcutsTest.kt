package com.velune.app.desktop.app

import com.velune.app.domain.VeluneAppIcon
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.file.Path
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class DesktopLauncherShortcutsTest {

    @Test
    fun icoWrapsThePngAsASingle256PixelEntry() {
        val png = byteArrayOf(0x89.toByte(), 'P'.code.toByte(), 'N'.code.toByte(), 'G'.code.toByte(), 1, 2, 3)
        val ico = DesktopLauncherShortcuts.icoFromPng(png)
        val header = ByteBuffer.wrap(ico).order(ByteOrder.LITTLE_ENDIAN)

        assertEquals(0, header.getShort(0).toInt())
        assertEquals(1, header.getShort(2).toInt())
        assertEquals(1, header.getShort(4).toInt())
        assertEquals(0, ico[6].toInt())
        assertEquals(0, ico[7].toInt())
        assertEquals(32, header.getShort(12).toInt())
        assertEquals(png.size, header.getInt(14))
        assertEquals(22, header.getInt(18))
        assertArrayEquals(png, ico.copyOfRange(22, ico.size))
    }

    @Test
    fun linuxOverrideSwapsOnlyTheIconAndMarksTheEntry() {
        val installed = "[Desktop Entry]\nName=Velune\nExec=/opt/velune/bin/Velune\nIcon=/opt/velune/lib/Velune.png\nTerminal=false\nType=Application\n"
        val icon = Path.of("/home/user/.local/share/Velune/icons/velune_icon_onyx.png")

        val override = DesktopLauncherShortcuts.linuxOverride(installed, icon, VeluneAppIcon.Onyx)

        assertEquals(
            "[Desktop Entry]\nName=Velune\nExec=/opt/velune/bin/Velune\nIcon=${icon.toAbsolutePath()}\nX-Velune-AppIcon=onyx\nTerminal=false\nType=Application\n",
            override
        )
        assertEquals(override.replace("onyx", "ocean"), DesktopLauncherShortcuts.linuxOverride(override.replace("onyx", "ocean"), icon.resolveSibling("velune_icon_ocean.png"), VeluneAppIcon.Ocean))
    }
}
