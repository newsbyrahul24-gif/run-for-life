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
import com.example.game.PlatformKind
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
    fun all_hundred_stages_have_unique_names_and_layouts() {
        val stages = StageDefinitions.getAllStages()
        assertEquals(100, stages.size)

        val uniqueNames = stages.map { it.name.trim().uppercase() }.toSet()
        assertEquals("Every level must have a unique name", 100, uniqueNames.size)

        val numberedCloneRegex = Regex(""".*\s\d+$""")
        stages.forEach { stage ->
            assertTrue(
                "Stage ${stage.number} name '${stage.name}' looks like a recycled numbered clone",
                !numberedCloneRegex.matches(stage.name.trim())
            )
            assertTrue("Stage ${stage.number} subtitle must not be blank", stage.subtitle.isNotBlank())
        }

        val layoutSignatures = stages.map { stage ->
            val plats = stage.platforms.joinToString(";") {
                "${it.baseX.toInt()},${it.baseY.toInt()},${it.width.toInt()},${it.kind.name},${it.slideDeltaX.toInt()}"
            }
            val spikes = stage.spikes.joinToString(";") {
                "${it.x.toInt()},${it.baseY.toInt()},${it.width.toInt()},${it.direction.name},${it.hidden}"
            }
            val saws = stage.saws.joinToString(";") {
                "${it.startX.toInt()},${it.centerY.toInt()},${it.patrolMinX.toInt()}-${it.patrolMaxX.toInt()},${it.speed.toInt()}"
            }
            val crushers = stage.crushers.joinToString(";") {
                "${it.x.toInt()},${it.startY.toInt()},${it.width.toInt()},${it.dropDistance.toInt()}"
            }
            val door = "${stage.exitDoor.baseX.toInt()},${stage.exitDoor.trollShiftsRemaining},${stage.exitDoor.shiftDistance.toInt()}"
            "$plats|$spikes|$saws|$crushers|$door"
        }.toSet()
        assertEquals("Every level must have a distinct layout signature", 100, layoutSignatures.size)
    }

    @Test
    fun all_hundred_stages_are_physically_solvable() {
        val maxSafeGap = 175f // Max flat jump ~195px + ~30px coyote time
        val maxSafeRise = 85f // Max jump height ~130px
        val stages = StageDefinitions.getAllStages()

        stages.forEach { stage ->
            val firstPlat = stage.platforms.first()
            assertTrue(
                "Stage ${stage.number} spawn (${stage.startX}) must rest on first platform",
                stage.startX >= firstPlat.baseX && stage.startX <= firstPlat.baseX + firstPlat.width
            )

            // Spawn zone safety check
            stage.spikes.forEach { spike ->
                assertTrue(
                    "Stage ${stage.number} spike at ${spike.x} overlaps spawn zone",
                    spike.x + spike.width < stage.startX - 10f || spike.x > stage.startX + 45f
                )
            }
            stage.crushers.forEach { crusher ->
                assertTrue(
                    "Stage ${stage.number} crusher at ${crusher.x} overlaps spawn zone",
                    crusher.x + crusher.width < stage.startX - 10f || crusher.x > stage.startX + 45f
                )
            }

            // Build main floor progression excluding optional elevated fakeout roofs
            val mainPath = mutableListOf(firstPlat)
            for (i in 1 until stage.platforms.size) {
                val cand = stage.platforms[i]
                val prev = mainPath.last()
                val overlapsHorizontally = cand.baseX < prev.baseX + prev.width - 10f &&
                    cand.baseX + cand.width > prev.baseX + 10f
                val isElevatedOptionalRoof = overlapsHorizontally && cand.baseY < prev.baseY - 40f
                if (!isElevatedOptionalRoof) {
                    mainPath.add(cand)
                }
            }

            for (i in 0 until mainPath.size - 1) {
                val a = mainPath[i]
                val b = mainPath[i + 1]
                val aMinRight = a.baseX + a.width + if (a.kind == PlatformKind.SLIDING && a.slideDeltaX < 0f) a.slideDeltaX else 0f
                val bMaxLeft = b.baseX + if (b.kind == PlatformKind.SLIDING && b.slideDeltaX > 0f) b.slideDeltaX else 0f
                val worstCaseGap = bMaxLeft - aMinRight
                assertTrue(
                    "Stage ${stage.number} gap between plat ${a.id} and ${b.id} is too wide ($worstCaseGap px)",
                    worstCaseGap <= maxSafeGap
                )
                val rise = a.baseY - b.baseY
                assertTrue(
                    "Stage ${stage.number} step-up between plat ${a.id} and ${b.id} is too high ($rise px)",
                    rise <= maxSafeRise
                )
            }
        }
    }

    @Test
    fun worlds_strictly_increase_in_difficulty() {
        val stages = StageDefinitions.getAllStages()
        val worldDifficulty = (0 until 10).map { worldIdx ->
            val worldStages = stages.subList(worldIdx * 10, worldIdx * 10 + 10)
            val avgHazards = worldStages.map { it.spikes.size + it.saws.size + it.crushers.size }.average()
            val avgLength = worldStages.map { it.worldWidth.toDouble() }.average()
            val avgDoorShifts = worldStages.map { it.exitDoor.trollShiftsRemaining.toDouble() }.average()
            val avgSawSpeed = worldStages.flatMap { it.saws }.map { it.speed.toDouble() }.takeIf { it.isNotEmpty() }?.average() ?: 0.0
            val avgCrumbleTightness = worldStages.flatMap { it.platforms }
                .filter { it.kind == PlatformKind.COLLAPSING }
                .map { (0.20 - it.collapseDelay).coerceAtLeast(0.0) }
                .takeIf { it.isNotEmpty() }?.average() ?: 0.0
            // Composite difficulty index
            avgHazards * 10.0 + avgDoorShifts * 15.0 + avgLength * 0.02 + avgSawSpeed * 0.05 + avgCrumbleTightness * 100.0
        }
        for (w in 0 until 9) {
            assertTrue(
                "World ${w + 2} (${worldDifficulty[w + 1]}) must be harder than World ${w + 1} (${worldDifficulty[w]})",
                worldDifficulty[w + 1] > worldDifficulty[w]
            )
        }
    }

    @Test
    fun endless_runner_advances_forward_and_scores() {
        val sound = RetroSoundEngine().apply { enabled = false }
        val engine = GameEngine(sound)
        engine.startEndless()
        assertEquals(2, engine.hearts)
        val startX = engine.playerX
        // Must NOT auto-run without pressing buttons
        repeat(30) {
            engine.update(0.016f, GameInputState(), 800f)
        }
        assertEquals(startX, engine.playerX, 0.01f)
        // Advances cleanly when player presses Right
        repeat(45) {
            engine.update(0.016f, GameInputState(rightPressed = true), 800f)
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
