package com.nextai.technology.calmrelax

import com.nextai.technology.calmrelax.data.model.NextAiToyCatalog
import com.nextai.technology.calmrelax.minigames.NextAiMiniGameAlgorithms
import com.nextai.technology.calmrelax.sdk.ads.NextAiAdFormat
import com.nextai.technology.calmrelax.sdk.ads.NextAiDynamicAdEngine
import org.junit.Assert.*
import org.junit.Test

class NextAiCalmRelaxUnitTest {

    @Test
    fun testCatalogHasAll45ToysAnd5Categories() {
        assertEquals(6, NextAiToyCatalog.categories.size) // ALL + 5 sensory categories
        assertEquals(45, NextAiToyCatalog.toys.size)
        assertTrue(NextAiToyCatalog.toys.all { it.assetPackName == "nextai_pack_v1" })
        assertTrue(NextAiToyCatalog.toys.all { it.thumbAsset.startsWith("nextai_pack_v1/thumbs/thumb_") })
        assertTrue(NextAiToyCatalog.toys.all { it.wavAsset.endsWith(".wav") })
    }

    @Test
    fun testSlidingWindowAdRulesAndFirstShowDelay() {
        val initMs = 1_000_000L
        val engine = NextAiDynamicAdEngine(
            backendBaseUrl = "http://127.0.0.1:4585",
            appId = "com.nextai.technology.calmrelax",
            userId = "usr-unit-test",
            sdkInitTimeMs = initMs
        )

        // Before 30s firstShowDelay -> blocked
        assertFalse(engine.canShowAd(NextAiAdFormat.INTERSTITIAL, nowMs = initMs + 15_000L))

        // At 31s -> allowed
        val t1 = initMs + 31_000L
        assertTrue(engine.canShowAd(NextAiAdFormat.INTERSTITIAL, nowMs = t1))
        engine.recordAdImpression(NextAiAdFormat.INTERSTITIAL, "unit_test", nowMs = t1)

        // 20s after impression -> blocked by 45s sliding window
        assertFalse(engine.canShowAd(NextAiAdFormat.INTERSTITIAL, nowMs = t1 + 20_000L))

        // 46s after impression -> allowed again
        assertTrue(engine.canShowAd(NextAiAdFormat.INTERSTITIAL, nowMs = t1 + 46_000L))

        // Rewarded ad bypasses interstitial cooldown
        assertTrue(engine.canShowAd(NextAiAdFormat.REWARDED, nowMs = initMs + 5_000L))
    }

    @Test
    fun testCubicExponentialBackoffFormula() {
        val engine = NextAiDynamicAdEngine(
            backendBaseUrl = "http://127.0.0.1:4585",
            appId = "com.nextai.technology.calmrelax",
            userId = "usr-unit-test"
        )
        assertEquals(1_000L, engine.computeCubicBackoffMs(1))
        assertEquals(8_000L, engine.computeCubicBackoffMs(2))
        assertEquals(27_000L, engine.computeCubicBackoffMs(3))
        assertEquals(60_000L, engine.computeCubicBackoffMs(4))
        assertEquals(60_000L, engine.computeCubicBackoffMs(10))
    }

    @Test
    fun testMinimaxTicTacToeBlocksAndWins() {
        val boardWin = intArrayOf(
            2, 2, 0,
            1, 1, 0,
            0, 0, 0
        )
        assertEquals(2, NextAiMiniGameAlgorithms.computeBestMinimaxMove(boardWin, 2))

        val boardBlock = intArrayOf(
            1, 1, 0,
            0, 2, 0,
            0, 0, 0
        )
        assertEquals(2, NextAiMiniGameAlgorithms.computeBestMinimaxMove(boardBlock, 2))
    }

    @Test
    fun testCrocodileDentistAnd2048AndDalgonaAlgorithms() {
        assertEquals(1.0 / 12.0, NextAiMiniGameAlgorithms.crocodileSnapProbability(12, 0), 1e-6)
        assertEquals(1.0 / 6.0, NextAiMiniGameAlgorithms.crocodileSnapProbability(12, 6), 1e-6)
        assertEquals(1.0, NextAiMiniGameAlgorithms.crocodileSnapProbability(12, 11), 1e-6)

        assertArrayEquals(intArrayOf(4, 8, 0, 0), NextAiMiniGameAlgorithms.merge2048Row(intArrayOf(2, 2, 4, 4)))
        assertEquals(50, NextAiMiniGameAlgorithms.dalgonaCarveCompletionPercent(8, 16))
        assertEquals(100, NextAiMiniGameAlgorithms.dalgonaCarveCompletionPercent(16, 16))
    }
}
