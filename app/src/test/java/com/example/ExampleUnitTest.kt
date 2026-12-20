package com.example

import com.example.ads.ANCHORED_ADAPTIVE_BANNER_AD_UNIT_ID
import com.example.ads.AdMobConfig
import com.example.ads.InterstitialAdManager
import com.example.ads.InterstitialAdPacer
import com.example.ads.RewardedAdManager
import com.example.ads.RewardedAdPacer
import com.example.audio.RetroSoundEffect
import com.example.audio.RetroSoundEngine
import com.example.game.GameEngine
import com.example.game.GameInputState
import com.example.game.StageDefinitions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun all_hundred_stages_are_configured() {
        val stages = StageDefinitions.getAllStages()
        assertEquals(100, stages.size)
        stages.forEachIndexed { idx, stage ->
            assertEquals(idx + 1, stage.number)
            assertTrue(stage.platforms.isNotEmpty())
            assertTrue(stage.exitDoor.baseX > stage.startX)
            val maxDoorRight = stage.exitDoor.baseX +
                stage.exitDoor.trollShiftsRemaining * stage.exitDoor.shiftDistance +
                stage.exitDoor.width
            assertTrue("Stage ${stage.number} shifted door exceeds worldWidth", maxDoorRight <= stage.worldWidth)
            val lastPlat = stage.platforms.last()
            assertTrue(
                "Stage ${stage.number} shifted door extends past final platform",
                maxDoorRight <= lastPlat.baseX + lastPlat.width
            )
            if (stage.number >= 51) {
                val totalHazards = stage.spikes.size + stage.saws.size + stage.crushers.size
                assertTrue("Stage ${stage.number} should be brutal (hazards=$totalHazards)", totalHazards >= 8)
                assertTrue("Stage ${stage.number} should have >= 2 door shifts", stage.exitDoor.trollShiftsRemaining >= 2)
            }
        }
    }

    @Test
    fun endless_runner_advances_forward_and_scores() {
        val sound = RetroSoundEngine().apply { enabled = false }
        val engine = GameEngine(sound)
        engine.startEndless()
        val startX = engine.playerX
        repeat(45) {
            engine.update(0.016f, GameInputState(), 800f)
        }
        assertTrue(engine.playerX > startX)
        assertTrue(engine.currentDistanceMeters() > 0)
    }

    @Test
    fun stage1_starts_with_one_heart_and_dies_on_hazard_hit() {
        val sound = RetroSoundEngine().apply { enabled = false }
        val engine = GameEngine(sound)
        engine.startStage(1)
        assertEquals(1, engine.hearts)
        assertEquals("Reach the Door", engine.objectiveSubtitle)

        // Walk right into Stage 1 floor spikes
        repeat(110) {
            engine.update(0.016f, GameInputState(rightPressed = true), 900f)
        }
        assertEquals(0, engine.hearts)
        assertTrue(engine.isDead)
    }

    @Test
    fun retro_sound_engine_produces_distinct_non_empty_clips() {
        val sound = RetroSoundEngine()
        try {
            val clips = RetroSoundEffect.entries.associateWith { effect -> sound.clipForTest(effect) }
            clips.forEach { (effect, pcm) ->
                assertTrue("$effect clip should not be empty", pcm.size > 500)
                val peak = pcm.maxOf { kotlin.math.abs(it.toInt()) }
                assertTrue("$effect clip should have audible signal (peak=$peak)", peak > 1500)
            }
            val uniqueSignatures = clips.values.map { it.contentHashCode() }.toSet()
            assertEquals(RetroSoundEffect.entries.size, uniqueSignatures.size)
        } finally {
            sound.release()
        }
    }

    @Test
    fun game_engine_triggers_jump_land_spike_and_collapse_sounds() {
        val events = mutableListOf<RetroSoundEffect>()
        val sound = RetroSoundEngine { events.add(it) }
        try {
            val engine = GameEngine(sound)

            // 1. Jump + Land on Stage 1
            engine.startStage(1)
            engine.update(0.016f, GameInputState(), 900f) // settle on ground (no spurious land sound)
            assertTrue("Initial ground settle should not play LAND", !events.contains(RetroSoundEffect.LAND))

            engine.update(0.016f, GameInputState(jumpHeld = true), 900f)
            assertTrue("Jump should play JUMP", events.contains(RetroSoundEffect.JUMP))

            // Hold air until landing back down
            repeat(60) {
                engine.update(0.016f, GameInputState(), 900f)
            }
            assertTrue("Landing from jump should play LAND", events.contains(RetroSoundEffect.LAND))

            // 2. Hit Stage 1 floor spikes
            events.clear()
            engine.startStage(1)
            repeat(110) {
                engine.update(0.016f, GameInputState(rightPressed = true), 900f)
            }
            assertTrue("Hitting spikes should play SPIKE_HIT", events.contains(RetroSoundEffect.SPIKE_HIT))

            // 3. Step onto collapsing bridge in Stage 2 (x >= 320f)
            events.clear()
            engine.startStage(2)
            repeat(80) {
                engine.update(0.016f, GameInputState(rightPressed = true), 900f)
            }
            assertTrue("Stepping on collapsing floor should play FLOOR_COLLAPSE", events.contains(RetroSoundEffect.FLOOR_COLLAPSE))
        } finally {
            sound.release()
        }
    }

    @Test
    fun rewarded_ad_unit_id_matches_and_bonus_heart_resets_per_stage() {
        assertEquals("ca-app-pub-3940256099942544/5224354917", RewardedAdManager.REWARDED_AD_UNIT_ID)
        val sound = RetroSoundEngine().apply { enabled = false }
        try {
            val engine = GameEngine(sound)
            engine.startStage(1)
            assertEquals(1, engine.hearts)
            engine.grantAdBonusHeart()
            assertEquals(2, engine.hearts)
            assertEquals(2, engine.maxHearts)

            engine.startStage(1)
            assertEquals(1, engine.hearts)
            assertEquals(1, engine.maxHearts)
        } finally {
            sound.release()
        }
    }

    @Test
    fun anchored_adaptive_banner_unit_id_matches_test_id() {
        assertEquals(
            "ca-app-pub-3940256099942544/9214589741",
            ANCHORED_ADAPTIVE_BANNER_AD_UNIT_ID
        )
    }

    @Test
    fun rewarded_ad_pacer_triggers_after_every_two_cleared_levels() {
        val pacer = RewardedAdPacer()
        assertTrue(!pacer.isAdDue())

        // Level 1 cleared -> not due yet
        pacer.recordStageCleared()
        assertEquals(1, pacer.clearedSinceLastAd)
        assertTrue(!pacer.isAdDue())

        // Level 2 cleared -> ad due
        pacer.recordStageCleared()
        assertEquals(2, pacer.clearedSinceLastAd)
        assertTrue(pacer.isAdDue())

        // Consume ad -> resets counter for next 2 levels
        pacer.consumeAdDue()
        assertEquals(0, pacer.clearedSinceLastAd)
        assertTrue(!pacer.isAdDue())

        // Level 3 cleared -> not due; Level 4 cleared -> due again
        pacer.recordStageCleared()
        assertTrue(!pacer.isAdDue())
        pacer.recordStageCleared()
        assertTrue(pacer.isAdDue())
    }

    @Test
    fun admob_config_uses_google_test_ids_in_debug_builds() {
        assertTrue(AdMobConfig.isUsingTestIds)
        assertEquals(AdMobConfig.TEST_BANNER_AD_UNIT_ID, AdMobConfig.BANNER_AD_UNIT_ID)
        assertEquals(AdMobConfig.TEST_INTERSTITIAL_AD_UNIT_ID, AdMobConfig.INTERSTITIAL_AD_UNIT_ID)
        assertEquals(AdMobConfig.TEST_REWARDED_AD_UNIT_ID, AdMobConfig.REWARDED_AD_UNIT_ID)
        assertEquals(AdMobConfig.TEST_INTERSTITIAL_AD_UNIT_ID, InterstitialAdManager.INTERSTITIAL_AD_UNIT_ID)
    }

    @Test
    fun interstitial_ad_pacer_enforces_level_interval_and_cooldown() {
        var fakeTimeMs = 1_000L
        val pacer = InterstitialAdPacer(
            levelsBetweenAds = 2,
            minCooldownMs = 60_000L,
            nowMs = { fakeTimeMs }
        )

        // Before 2 levels -> blocked
        assertTrue(!pacer.canShowAd())
        pacer.recordLevelCompleted()
        assertTrue(!pacer.canShowAd())

        // After 2 levels (first ad has no prior cooldown) -> allowed
        pacer.recordLevelCompleted()
        assertTrue(pacer.canShowAd())

        // Not marking shown keeps eligibility intact (e.g., if ad failed to load)
        assertTrue(pacer.canShowAd())

        // Once shown -> resets count and starts 60s cooldown
        pacer.markAdShown()
        assertEquals(0, pacer.completedSinceLastAd)
        assertTrue(!pacer.canShowAd())

        // 2 more levels completed inside 60s window -> still blocked by cooldown
        fakeTimeMs += 30_000L
        pacer.recordLevelCompleted()
        pacer.recordLevelCompleted()
        assertTrue(!pacer.canShowAd())

        // Once 60s elapses -> allowed again
        fakeTimeMs += 30_000L
        assertTrue(pacer.canShowAd())
    }
}
