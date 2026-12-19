package com.velune.app.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VeluneIoniconsTest {
    @Test
    fun buildsEveryBundledIcon() {
        val icons = listOf(
            VeluneIonicons.Play,
            VeluneIonicons.Pause,
            VeluneIonicons.SkipPrevious,
            VeluneIonicons.SkipNext,
            VeluneIonicons.Shuffle,
            VeluneIonicons.Repeat,
            VeluneIonicons.RepeatOne,
            VeluneIonicons.ChevronDown,
            VeluneIonicons.MoreVertical,
            VeluneIonicons.AddCircle,
            VeluneIonicons.Heart,
            VeluneIonicons.HeartOutline,
            VeluneIonicons.Download,
            VeluneIonicons.Queue,
            VeluneIonicons.Lyrics,
            VeluneIonicons.Timer,
            VeluneIonicons.Equalizer,
            VeluneIonicons.Device,
            VeluneIonicons.Settings,
            VeluneIonicons.Share
        )

        assertEquals(icons.size, icons.map { it.name }.distinct().size)
        icons.forEach { icon ->
            assertEquals(512f, icon.viewportWidth, 0f)
            assertEquals(512f, icon.viewportHeight, 0f)
            assertEquals(24f, icon.defaultWidth.value, 0f)
            assertEquals(24f, icon.defaultHeight.value, 0f)
            assertTrue(icon.name.startsWith("Ionicons."))
        }
    }
}
