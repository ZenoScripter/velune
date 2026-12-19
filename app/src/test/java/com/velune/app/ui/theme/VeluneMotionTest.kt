package com.velune.app.ui.theme

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.SnapSpec
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import com.velune.app.ui.components.VelunePressScale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class VeluneMotionTest {

    private val tokens = listOf(
        VeluneMotion.press,
        VeluneMotion.release,
        VeluneMotion.expand,
        VeluneMotion.collapse,
        VeluneMotion.playerExpand,
        VeluneMotion.playerCollapse,
        VeluneMotion.settle,
        VeluneMotion.snappy,
        VeluneMotion.expressive,
        VeluneMotion.reorder,
        VeluneMotion.spatial,
        VeluneMotion.gesture,
        VeluneMotion.feedback
    )

    @Test
    fun `spring tokens are deterministic and physically sane`() {
        tokens.forEach { token ->
            assertTrue("$token damping", token.dampingRatio in 0.5f..1f)
            assertTrue("$token stiffness", token.stiffness in 200f..1_500f)
            val first = token.spec<Float>()
            val second = token.spec<Float>()
            assertEquals(first, second)
            assertEquals(token.dampingRatio, first.dampingRatio, 0f)
            assertEquals(token.stiffness, first.stiffness, 0f)
        }
    }

    @Test
    fun `only feedback springs are allowed to bounce noticeably`() {
        val bouncy = tokens.filter { it.dampingRatio < 0.7f }
        assertEquals(setOf(VeluneMotion.release, VeluneMotion.expressive, VeluneMotion.feedback), bouncy.toSet())
        assertTrue(VeluneMotion.gesture.dampingRatio >= 0.9f)
        assertTrue(VeluneMotion.spatial.dampingRatio > VeluneMotion.expand.dampingRatio)
        assertTrue(VeluneMotion.settle.dampingRatio >= 0.9f)
        assertTrue(VeluneMotion.collapse.dampingRatio > VeluneMotion.expand.dampingRatio)
    }

    @Test
    fun `player morph springs are quick and settle without bounce`() {
        assertEquals(1f, VeluneMotion.playerExpand.dampingRatio, 0f)
        assertEquals(240f, VeluneMotion.playerExpand.stiffness, 0f)
        assertEquals(VeluneMotion.playerExpand.dampingRatio, VeluneMotion.playerCollapse.dampingRatio, 0f)
        assertEquals(VeluneMotion.playerExpand.stiffness, VeluneMotion.playerCollapse.stiffness, 0f)
        assertEquals(VeluneMotion.playerExpand.spec<Float>(), VelunePlayerDesign.expandSpring<Float>())
        assertEquals(VeluneMotion.playerCollapse.spec<Float>(), VelunePlayerDesign.collapseSpring<Float>())
    }

    @Test
    fun `durations are ordered and short enough for a music app`() {
        val durations = with(VeluneMotion.Durations) { listOf(Instant, Quick, Short, Medium, Long, Palette) }
        assertEquals(durations.sorted(), durations)
        assertTrue(durations.all { it in 1..700 })
    }

    @Test
    fun `reduced motion snaps every spec`() {
        assertTrue(VeluneMotion.spec(false, VeluneMotion.crossfade<Float>()) is SnapSpec)
        assertTrue(VeluneMotion.physics<Float>(false, VeluneMotion.press) is SnapSpec)
        assertTrue(VeluneMotion.physics<Float>(true, VeluneMotion.press) is SpringSpec)
        assertTrue(VeluneMotion.spec(true, VeluneMotion.crossfade<Float>()) is TweenSpec)
        assertSame(EnterTransition.None, VeluneMotion.overlayEnter(false))
        assertSame(ExitTransition.None, VeluneMotion.overlayExit(false))
        assertSame(EnterTransition.None, VeluneMotion.sheetEnter(false))
        assertSame(ExitTransition.None, VeluneMotion.sheetExit(false))
        assertNotEquals(EnterTransition.None, VeluneMotion.overlayEnter(true))
        val reduced = VeluneMotion.contentSwap(false)
        assertSame(EnterTransition.None, reduced.targetContentEnter)
        assertSame(ExitTransition.None, reduced.initialContentExit)
    }

    @Test
    fun `time based specs keep their duration contract`() {
        assertEquals(VeluneMotion.Durations.Medium, VeluneMotion.crossfade<Float>().durationMillis)
        assertEquals(VeluneMotion.Durations.Long, VeluneMotion.artwork<Float>().durationMillis)
        assertEquals(VeluneMotion.Durations.Palette, VeluneMotion.palette<Float>().durationMillis)
        assertEquals(VeluneMotion.Durations.Short, VeluneMotion.fade<Float>().durationMillis)
        assertEquals(0, VeluneMotion.fade<Float>().delay)
    }

    @Test
    fun `player design delegates to the shared motion language without changing values`() {
        assertEquals(0.64f, VelunePlayerDesign.ExpressiveDamping, 0f)
        assertEquals(460f, VelunePlayerDesign.ExpressiveStiffness, 0f)
        assertEquals(0.90f, VelunePlayerDesign.SmoothDamping, 0f)
        assertEquals(540f, VelunePlayerDesign.SmoothStiffness, 0f)
        assertEquals(0.58f, VelunePlayerDesign.PressDamping, 0f)
        assertEquals(760f, VelunePlayerDesign.PressStiffness, 0f)
        assertEquals(650, VelunePlayerDesign.PaletteMillis)
        assertEquals(VeluneMotion.expressive.spec<Float>(), VelunePlayerDesign.expressiveSpring<Float>())
        assertEquals(VeluneMotion.settle.spec<Float>(), VelunePlayerDesign.smoothSpring<Float>())
        assertEquals(VeluneMotion.release.spec<Float>(), VelunePlayerDesign.pressSpring<Float>())
        assertEquals(320, VelunePlayerDesign.emphasizedTween<Float>().durationMillis)
        assertEquals(220, VelunePlayerDesign.standardTween<Float>().durationMillis)
        assertTrue(VelunePlayerDesign.motion(false, VelunePlayerDesign.paletteTween<Float>()) is SnapSpec)
    }

    @Test
    fun `press scales come from one place`() {
        assertEquals(VeluneMotion.Scale.Row, VelunePressScale.Row, 0f)
        assertEquals(VeluneMotion.Scale.Tile, VelunePressScale.Tile, 0f)
        assertEquals(VeluneMotion.Scale.Surface, VelunePressScale.Surface, 0f)
        assertEquals(VeluneMotion.Scale.Control, VelunePressScale.Control, 0f)
        listOf(VelunePressScale.Row, VelunePressScale.Tile, VelunePressScale.Surface, VelunePressScale.Control).forEach {
            assertTrue(it in 0.9f..1f)
        }
    }
}
