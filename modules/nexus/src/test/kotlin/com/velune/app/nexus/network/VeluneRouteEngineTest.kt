package com.velune.app.nexus.network

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VeluneRouteEngineTest {
    @Test
    fun fasterReliableRouteMovesFirst() {
        var now = 1_000L
        val engine = VeluneRouteEngine { now }
        val slow = VeluneRoute("slow", "example.com", VeluneTransport.OKHTTP, VeluneAddressFamily.IPV4, 0)
        val fast = VeluneRoute("fast", "example.com", VeluneTransport.OKHTTP, VeluneAddressFamily.IPV6, 1)

        repeat(4) { engine.recordSuccess(slow, 800L) }
        repeat(4) { engine.recordSuccess(fast, 120L) }

        assertEquals(fast, engine.order(listOf(slow, fast)).first())
    }

    @Test
    fun rateLimitedRouteIsBlockedWithoutAffectingOthers() {
        var now = 10_000L
        val engine = VeluneRouteEngine { now }
        val blocked = VeluneRoute("blocked", "example.com")
        val healthy = VeluneRoute("healthy", "example.com", priority = 1)

        engine.recordFailure(blocked, VeluneRouteFailure.RATE_LIMIT)

        assertEquals(listOf(healthy), engine.order(listOf(blocked, healthy)))
        now += 11L * 60L * 1_000L
        assertTrue(blocked in engine.order(listOf(blocked, healthy)))
    }

    @Test
    fun recoveredDenialDoesNotGloballyBlockRoute() {
        val engine = VeluneRouteEngine { 5_000L }
        val denied = VeluneRoute("denied", "example.com")
        val fallback = VeluneRoute("fallback", "example.com", priority = 1)

        repeat(5) {
            engine.recordFailure(denied, VeluneRouteFailure.ACCESS_DENIED, recoveredByFallback = true)
            engine.recordSuccess(fallback, 100L)
        }

        assertTrue(denied in engine.order(listOf(denied, fallback)))
        assertEquals(fallback, engine.order(listOf(denied, fallback)).first())
    }

    @Test
    fun staleSuccessDoesNotEraseActiveRateLimitBlock() {
        val engine = VeluneRouteEngine { 10_000L }
        val route = VeluneRoute("route", "example.com")
        engine.recordFailure(route, VeluneRouteFailure.RATE_LIMIT)
        engine.recordSuccess(route, 100L)
        assertTrue(engine.order(listOf(route)).isEmpty())
    }

    @Test
    fun networkResetClearsTemporaryBlocks() {
        val engine = VeluneRouteEngine { 1_000L }
        val route = VeluneRoute("route", "example.com")
        engine.recordFailure(route, VeluneRouteFailure.RATE_LIMIT)
        assertTrue(engine.order(listOf(route)).isEmpty())
        engine.resetVolatileState()
        assertEquals(listOf(route), engine.order(listOf(route)))
    }
}
