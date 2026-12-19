package com.velune.app.viewmodel

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExploreProjectionTest {
    @Test
    fun samplesRuntimeStateChangesProjection() {
        val baseline = exploreProjection(VeluneUiState())

        assertFalse(baseline.isResolving)
        assertFalse(baseline.isVideoMode)
        assertFalse(baseline.isFreshCurrentsLoading)
        assertFalse(baseline.isSamplesLoading)
        assertFalse(baseline.samplesLoadFailed)

        assertTrue(exploreProjection(VeluneUiState(isResolving = true)).isResolving)
        assertTrue(exploreProjection(VeluneUiState(isVideoMode = true)).isVideoMode)
        assertTrue(exploreProjection(VeluneUiState(isFreshCurrentsLoading = true)).isFreshCurrentsLoading)
        assertTrue(exploreProjection(VeluneUiState(isSamplesLoading = true)).isSamplesLoading)
        assertTrue(exploreProjection(VeluneUiState(samplesLoadFailed = true)).samplesLoadFailed)
    }

    @Test
    fun mixRuntimeStateChangesProjectionImmediately() {
        val baseline = exploreProjection(VeluneUiState())
        val dragging = exploreProjection(VeluneUiState(mixFamiliarity = 0.82f))
        val loading = exploreProjection(VeluneUiState(mixLoading = true))
        val failed = exploreProjection(VeluneUiState(mixMessage = "mix-error"))

        assertEquals(0.5f, baseline.mixFamiliarity, 0.0001f)
        assertEquals(0.82f, dragging.mixFamiliarity, 0.0001f)
        assertTrue(loading.mixLoading)
        assertEquals("mix-error", failed.mixMessage)
    }
}
