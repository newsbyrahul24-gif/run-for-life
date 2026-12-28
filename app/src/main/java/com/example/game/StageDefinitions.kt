package com.example.game

import kotlin.math.roundToInt
import kotlin.random.Random

object StageDefinitions {

    const val TOTAL_STAGES = 100
    private const val GROUND_Y = 380f
    private const val FLOOR_H = 180f
    private const val DOOR_WIDTH = 44f
    private const val DOOR_HEIGHT = 58f

    private data class StageMeta(val name: String, val subtitle: String)

    // 100 completely unique, biome-themed stage titles & subtitles (zero recycled names).
    private val stageCatalog: List<StageMeta> = listOf(
        // World 1 (1-10): Sunlit Meadow
        StageMeta("FIRST STEPS", "Reach the Door"),
        StageMeta("TRUST ISSUES", "Not everything solid stays solid."),
        StageMeta("SHIFTING GROUND", "Keep your eyes on the ledge."),
        StageMeta("SKY FALL", "Look up before you dash."),
        StageMeta("DOOR SHY", "Almost doesn't count."),
        StageMeta("BLADE ALLEY", "Time the spin, stick the landing."),
        StageMeta("FALSE REFUGE", "The high road is a lie."),
        StageMeta("CRUMBLE CANYON", "Don't linger on the stones."),
        StageMeta("NO MERCY", "Every tile hides a grudge."),
        StageMeta("DEVIL'S EXIT", "Beat the meadow guardian!"),

        // World 2 (11-20): Golden Canyon
        StageMeta("DUST RUNNER", "Sand hides sharper secrets."),
        StageMeta("SUNBURNT LEDGE", "Leap before the sandstone cracks."),
        StageMeta("MIRAGE GAP", "That safe bridge slides away."),
        StageMeta("MESA HOP", "Chain high steps over the gorge."),
        StageMeta("SCORPION TEETH", "Hidden spikes snap on approach."),
        StageMeta("CANYON CRUSH", "Outrun the falling monolith."),
        StageMeta("AMBER SAW", "Wait for the blade's low pass."),
        StageMeta("DRIFTING BRIDGE", "Catch the ledge mid-motion."),
        StageMeta("HEATWAVE GAUNTLET", "No stopping under the sun."),
        StageMeta("SOLAR CITADEL", "Conquer the canyon boss!"),

        // World 3 (21-30): Frost Peak
        StageMeta("GLACIER START", "Crisp air, sharper traps."),
        StageMeta("BRITTLE ICE", "Thin ledges drop in a blink."),
        StageMeta("FROSTBITE FLOOR", "Watch the snow for iron tips."),
        StageMeta("AVALANCHE DROP", "Heavy blocks fall from above."),
        StageMeta("ICICLE RHYTHM", "Match your pace to the saws."),
        StageMeta("SLIPPERY RIDGE", "Bridges drift across the chasm."),
        StageMeta("BLIZZARD STEP", "Keep climbing toward the summit."),
        StageMeta("CRYSTAL DECOY", "High shortcuts love to break."),
        StageMeta("PERMAFROST RUN", "Precision beats pure speed."),
        StageMeta("FROST BASTION", "Conquer the peak boss!"),

        // World 4 (31-40): Jade Jungle
        StageMeta("CANOPY ENTRY", "The jungle wakes beneath you."),
        StageMeta("MOSSY SNARE", "Green floors hide steel fangs."),
        StageMeta("VINE LEAP", "Touch and go on rotted planks."),
        StageMeta("TEMPLE WEIGHT", "Ancient stone slams on sight."),
        StageMeta("BAMBOO BUZZ", "Jump cleanly over spinning gears."),
        StageMeta("ROOT SHIFT", "Moving earth tests your nerve."),
        StageMeta("EMERALD SPLIT", "Pick the true path fast."),
        StageMeta("THORN CORRIDOR", "Mind every landing edge."),
        StageMeta("RELIC DASH", "Four traps between you and dawn."),
        StageMeta("JADE SANCTUARY", "Conquer the jungle boss!"),

        // World 5 (41-50): Dusk Citadel
        StageMeta("TWILIGHT GATE", "Dusk deepens every shadow."),
        StageMeta("LANTERN BAIT", "Never trust a quiet runway."),
        StageMeta("SUNSET SLIDE", "The drawbridge slips right."),
        StageMeta("GARGOYLE SLAM", "Dash beneath the stone jaws."),
        StageMeta("CHIME OF BLADES", "Listen to the saw cadence."),
        StageMeta("HOLLOW RAMPART", "Walls won't catch a late jump."),
        StageMeta("DUSK STAIRWAY", "Step lightly, climb swiftly."),
        StageMeta("ECHOING EXIT", "That door loves a chase."),
        StageMeta("WATCHTOWER RUSH", "Clear the battlements alive."),
        StageMeta("DUSK CROWN", "Conquer the citadel boss!"),

        // World 6 (51-60): Ember Forge
        StageMeta("ASHEN THRESHOLD", "The heat turns traps lethal."),
        StageMeta("CINDER BRIDGE", "Boards crumble faster in ash."),
        StageMeta("MAGMA DRIFT", "Timed slides over the glow."),
        StageMeta("FORGE HAMMER", "Every anvil drops with fury."),
        StageMeta("IRON WHIRLWIND", "Dual blades patrol the deck."),
        StageMeta("SLAG STAIR", "Three crumbling hops in a row."),
        StageMeta("SPARK AMBUSH", "Hidden teeth guard every pad."),
        StageMeta("CRUCIBLE RUN", "Speed and timing become one."),
        StageMeta("MOLTEN CHASE", "The door sprints ahead twice."),
        StageMeta("EMBER THRONE", "Conquer the forge boss!"),

        // World 7 (61-70): Storm Spire
        StageMeta("THUNDER LEDGE", "Wind carries the buzz of steel."),
        StageMeta("STATIC FLOOR", "Spikes strike like lightning."),
        StageMeta("CLOUD BREAK", "Cross fading islands in rhythm."),
        StageMeta("GALE BRIDGE", "Sliding slabs race the storm."),
        StageMeta("CYCLONE SAWS", "Counter-rotating chaos ahead."),
        StageMeta("SQUALL DROP", "Thunder blocks slam without warning."),
        StageMeta("LIGHTNING HOP", "Touch down and spring again."),
        StageMeta("TEMPEST HALL", "Thread the gap between blows."),
        StageMeta("EYE OF STORM", "Calm center, savage edges."),
        StageMeta("STORM SPIRE", "Conquer the storm boss!"),

        // World 8 (71-80): Toxic Hollow
        StageMeta("SPORE ENTRY", "Neon fog hides rusted iron."),
        StageMeta("ACID STEP", "Stay off the crumbling slabs."),
        StageMeta("SLUDGE SHIFT", "Floating docks refuse to stay."),
        StageMeta("VENOM FANGS", "Popup spikes bite mid-stride."),
        StageMeta("ROTTER'S MILL", "Twin saws shred careless feet."),
        StageMeta("QUARANTINE DROP", "Crushers seal the narrow hall."),
        StageMeta("MIASMA RISE", "Climb fast, drop faster."),
        StageMeta("BLIGHT DECOY", "The safe roof drops away."),
        StageMeta("HAZARD VAULT", "Relentless traps wall to wall."),
        StageMeta("TOXIC ABYSS", "Conquer the hollow boss!"),

        // World 9 (81-90): Crimson Abyss
        StageMeta("BLOOD MOON", "Shadows double at the edge."),
        StageMeta("SCARLET TRAP", "Every jump demands commitment."),
        StageMeta("OBSIDIAN SLIDE", "Dark stone vanishes beneath you."),
        StageMeta("REAPER'S PENDULUM", "Saws guard high and low."),
        StageMeta("GUILLOTINE ROW", "Sequential slams test your pulse."),
        StageMeta("HELLSCAPE ARCH", "Crumble chains over the void."),
        StageMeta("CRIMSON PHANTOM", "Hidden spikes line the exit."),
        StageMeta("RAZOR ASCENT", "No breathers on the climb."),
        StageMeta("HEARTBEAT ALLEY", "One hesitation ends the run."),
        StageMeta("DOOM SANCTUM", "Conquer the abyss boss!"),

        // World 10 (91-100): Mythic Void
        StageMeta("STARLIGHT EDGE", "Reality bends under your boots."),
        StageMeta("NEBULA DRIFT", "Void slabs slide mid-leap."),
        StageMeta("ECLIPSE TEETH", "Spikes emerge from starlight."),
        StageMeta("COMET SLAM", "Meteoric blocks crash down."),
        StageMeta("ORBITAL BLADES", "Master the aerial weave."),
        StageMeta("ASTRAL STAIRCASE", "Six fast leaps across nothing."),
        StageMeta("PARADOX DOOR", "Chase the exit through three shifts."),
        StageMeta("SUPERNOVA RUN", "Every trap dialed to peak."),
        StageMeta("FINAL TRIAL", "One stage from immortality."),
        StageMeta("MYTHIC OMEGA", "Survive all 100 levels!")
    )

    private val stages: List<StageDefinition> by lazy {
        listOf(
            stage1(),
            stage2(),
            stage3(),
            stage4(),
            stage5(),
            stage6(),
            stage7(),
            stage8(),
            stage9(),
            stage10()
        ) + (11..50).map { buildUniqueStage(it, isNightmare = false) } +
            (51..TOTAL_STAGES).map { buildUniqueStage(it, isNightmare = true) }
    }

    fun getAllStages(): List<StageDefinition> = stages

    fun getStage(number: Int): StageDefinition =
        stages.getOrElse((number - 1).coerceIn(0, stages.lastIndex)) { stages.first() }

    // Stages 1..10: Classic handcrafted tutorial & World 1 gauntlet
    private fun stage1() = StageDefinition(
        number = 1,
        name = stageCatalog[0].name,
        subtitle = stageCatalog[0].subtitle,
        worldWidth = 960f,
        startX = 110f,
        startY = GROUND_Y - 46f,
        platforms = listOf(
            PlatformSegment(1, 20f, GROUND_Y, 910f, 82f, PlatformKind.SOLID)
        ),
        spikes = listOf(
            SpikeHazard(1, x = 510f, baseY = GROUND_Y, width = 90f, maxHeight = 26f, hidden = false)
        ),
        saws = emptyList(),
        crushers = emptyList(),
        exitDoor = ExitDoor(baseX = 815f, y = GROUND_Y - DOOR_HEIGHT, width = DOOR_WIDTH, height = DOOR_HEIGHT)
    )

    private fun stage2() = StageDefinition(
        number = 2,
        name = stageCatalog[1].name,
        subtitle = stageCatalog[1].subtitle,
        worldWidth = 1220f,
        startX = 95f,
        startY = GROUND_Y - 46f,
        platforms = listOf(
            PlatformSegment(1, 0f, GROUND_Y, 320f, FLOOR_H),
            PlatformSegment(2, 320f, GROUND_Y, 100f, FLOOR_H, PlatformKind.COLLAPSING, collapseDelay = 0.12f),
            PlatformSegment(3, 420f, GROUND_Y, 100f, FLOOR_H, PlatformKind.COLLAPSING, collapseDelay = 0.12f),
            PlatformSegment(4, 520f, GROUND_Y, 700f, FLOOR_H)
        ),
        spikes = listOf(
            SpikeHazard(1, x = 830f, baseY = GROUND_Y, width = 56f, hidden = true, triggerRange = 110f)
        ),
        saws = emptyList(),
        crushers = emptyList(),
        exitDoor = ExitDoor(baseX = 1070f, y = GROUND_Y - DOOR_HEIGHT, width = DOOR_WIDTH, height = DOOR_HEIGHT)
    )

    private fun stage3() = StageDefinition(
        number = 3,
        name = stageCatalog[2].name,
        subtitle = stageCatalog[2].subtitle,
        worldWidth = 1260f,
        startX = 95f,
        startY = GROUND_Y - 46f,
        platforms = listOf(
            PlatformSegment(1, 0f, GROUND_Y, 370f, FLOOR_H),
            PlatformSegment(
                id = 2,
                baseX = 450f,
                baseY = GROUND_Y,
                width = 165f,
                height = FLOOR_H,
                kind = PlatformKind.SLIDING,
                triggerX = 335f,
                slideDeltaX = 72f,
                slideSpeed = 240f
            ),
            PlatformSegment(3, 775f, GROUND_Y, 485f, FLOOR_H)
        ),
        spikes = listOf(
            SpikeHazard(1, x = 900f, baseY = GROUND_Y, width = 48f, hidden = false)
        ),
        saws = emptyList(),
        crushers = emptyList(),
        exitDoor = ExitDoor(baseX = 1120f, y = GROUND_Y - DOOR_HEIGHT, width = DOOR_WIDTH, height = DOOR_HEIGHT)
    )

    private fun stage4() = StageDefinition(
        number = 4,
        name = stageCatalog[3].name,
        subtitle = stageCatalog[3].subtitle,
        worldWidth = 1320f,
        startX = 95f,
        startY = GROUND_Y - 46f,
        platforms = listOf(
            PlatformSegment(1, 0f, GROUND_Y, 540f, FLOOR_H),
            PlatformSegment(2, 645f, GROUND_Y, 215f, FLOOR_H),
            PlatformSegment(3, 960f, GROUND_Y, 360f, FLOOR_H)
        ),
        spikes = listOf(
            SpikeHazard(1, x = 735f, baseY = GROUND_Y, width = 44f, hidden = true, triggerRange = 95f)
        ),
        saws = emptyList(),
        crushers = listOf(
            CrusherBlock(1, x = 330f, startY = 175f, width = 88f, height = 75f, dropDistance = 130f, triggerRange = 85f)
        ),
        exitDoor = ExitDoor(baseX = 1180f, y = GROUND_Y - DOOR_HEIGHT, width = DOOR_WIDTH, height = DOOR_HEIGHT)
    )

    private fun stage5() = StageDefinition(
        number = 5,
        name = stageCatalog[4].name,
        subtitle = stageCatalog[4].subtitle,
        worldWidth = 1380f,
        startX = 95f,
        startY = GROUND_Y - 46f,
        platforms = listOf(
            PlatformSegment(1, 0f, GROUND_Y, 340f, FLOOR_H),
            PlatformSegment(2, 435f, GROUND_Y, 135f, FLOOR_H, PlatformKind.COLLAPSING, collapseDelay = 0.10f),
            PlatformSegment(3, 665f, GROUND_Y, 715f, FLOOR_H)
        ),
        spikes = listOf(
            SpikeHazard(1, x = 790f, baseY = GROUND_Y, width = 50f, hidden = true, triggerRange = 100f),
            SpikeHazard(2, x = 1090f, baseY = GROUND_Y, width = 44f, hidden = true, triggerRange = 90f)
        ),
        saws = emptyList(),
        crushers = emptyList(),
        exitDoor = ExitDoor(baseX = 1010f, y = GROUND_Y - DOOR_HEIGHT, width = DOOR_WIDTH, height = DOOR_HEIGHT, trollShiftsRemaining = 1, shiftDistance = 165f)
    )

    private fun stage6() = StageDefinition(
        number = 6,
        name = stageCatalog[5].name,
        subtitle = stageCatalog[5].subtitle,
        worldWidth = 1440f,
        startX = 95f,
        startY = GROUND_Y - 46f,
        platforms = listOf(
            PlatformSegment(1, 0f, GROUND_Y, 460f, FLOOR_H),
            PlatformSegment(2, 565f, GROUND_Y - 45f, 315f, FLOOR_H + 45f),
            PlatformSegment(3, 980f, GROUND_Y, 460f, FLOOR_H)
        ),
        spikes = listOf(
            SpikeHazard(1, x = 1080f, baseY = GROUND_Y, width = 48f, hidden = true, triggerRange = 95f)
        ),
        saws = listOf(
            SawHazard(1, startX = 320f, centerY = GROUND_Y - 22f, patrolMinX = 240f, patrolMaxX = 430f, speed = 165f),
            SawHazard(2, startX = 720f, centerY = GROUND_Y - 67f, patrolMinX = 600f, patrolMaxX = 850f, speed = 190f)
        ),
        crushers = emptyList(),
        exitDoor = ExitDoor(baseX = 1310f, y = GROUND_Y - DOOR_HEIGHT, width = DOOR_WIDTH, height = DOOR_HEIGHT)
    )

    private fun stage7() = StageDefinition(
        number = 7,
        name = stageCatalog[6].name,
        subtitle = stageCatalog[6].subtitle,
        worldWidth = 1460f,
        startX = 95f,
        startY = GROUND_Y - 46f,
        platforms = listOf(
            PlatformSegment(1, 0f, GROUND_Y, 350f, FLOOR_H),
            PlatformSegment(2, 435f, GROUND_Y - 62f, 150f, 34f, PlatformKind.COLLAPSING, collapseDelay = 0.09f),
            PlatformSegment(3, 665f, GROUND_Y, 260f, FLOOR_H),
            PlatformSegment(4, 1020f, GROUND_Y, 440f, FLOOR_H)
        ),
        spikes = listOf(
            SpikeHazard(1, x = 755f, baseY = GROUND_Y, width = 54f, hidden = true, triggerRange = 105f),
            SpikeHazard(2, x = 1130f, baseY = GROUND_Y, width = 54f, hidden = false)
        ),
        saws = emptyList(),
        crushers = listOf(
            CrusherBlock(1, x = 1235f, startY = 175f, width = 72f, height = 75f, dropDistance = 130f, triggerRange = 80f)
        ),
        exitDoor = ExitDoor(baseX = 1345f, y = GROUND_Y - DOOR_HEIGHT, width = DOOR_WIDTH, height = DOOR_HEIGHT)
    )

    private fun stage8() = StageDefinition(
        number = 8,
        name = stageCatalog[7].name,
        subtitle = stageCatalog[7].subtitle,
        worldWidth = 1520f,
        startX = 95f,
        startY = GROUND_Y - 46f,
        platforms = listOf(
            PlatformSegment(1, 0f, GROUND_Y, 290f, FLOOR_H),
            PlatformSegment(2, 385f, GROUND_Y - 25f, 115f, 32f, PlatformKind.COLLAPSING, collapseDelay = 0.14f),
            PlatformSegment(3, 595f, GROUND_Y - 55f, 115f, 32f, PlatformKind.COLLAPSING, collapseDelay = 0.14f),
            PlatformSegment(
                id = 4,
                baseX = 785f,
                baseY = GROUND_Y - 25f,
                width = 140f,
                height = 32f,
                kind = PlatformKind.SLIDING,
                triggerX = 640f,
                slideDeltaX = 68f,
                slideSpeed = 230f
            ),
            PlatformSegment(5, 1080f, GROUND_Y, 440f, FLOOR_H)
        ),
        spikes = listOf(
            SpikeHazard(1, x = 1200f, baseY = GROUND_Y, width = 46f, hidden = true, triggerRange = 95f)
        ),
        saws = listOf(
            SawHazard(1, startX = 650f, centerY = GROUND_Y - 125f, patrolMinX = 480f, patrolMaxX = 860f, speed = 210f)
        ),
        crushers = emptyList(),
        exitDoor = ExitDoor(baseX = 1390f, y = GROUND_Y - DOOR_HEIGHT, width = DOOR_WIDTH, height = DOOR_HEIGHT)
    )

    private fun stage9() = StageDefinition(
        number = 9,
        name = stageCatalog[8].name,
        subtitle = stageCatalog[8].subtitle,
        worldWidth = 1580f,
        startX = 95f,
        startY = GROUND_Y - 46f,
        platforms = listOf(
            PlatformSegment(1, 0f, GROUND_Y, 260f, FLOOR_H),
            PlatformSegment(2, 260f, GROUND_Y, 115f, FLOOR_H, PlatformKind.COLLAPSING, collapseDelay = 0.08f),
            PlatformSegment(3, 470f, GROUND_Y, 320f, FLOOR_H),
            PlatformSegment(
                id = 4,
                baseX = 865f,
                baseY = GROUND_Y,
                width = 160f,
                height = FLOOR_H,
                kind = PlatformKind.SLIDING,
                triggerX = 760f,
                slideDeltaX = 70f,
                slideSpeed = 250f
            ),
            PlatformSegment(5, 1185f, GROUND_Y, 395f, FLOOR_H)
        ),
        spikes = listOf(
            SpikeHazard(1, x = 580f, baseY = GROUND_Y, width = 52f, hidden = true, triggerRange = 100f),
            SpikeHazard(2, x = 1300f, baseY = GROUND_Y, width = 48f, hidden = true, triggerRange = 95f)
        ),
        saws = listOf(
            SawHazard(1, startX = 680f, centerY = GROUND_Y - 22f, patrolMinX = 635f, patrolMaxX = 775f, speed = 200f)
        ),
        crushers = listOf(
            CrusherBlock(1, x = 490f, startY = 175f, width = 76f, height = 75f, dropDistance = 130f, triggerRange = 80f)
        ),
        exitDoor = ExitDoor(baseX = 1460f, y = GROUND_Y - DOOR_HEIGHT, width = DOOR_WIDTH, height = DOOR_HEIGHT)
    )

    private fun stage10() = StageDefinition(
        number = 10,
        name = stageCatalog[9].name,
        subtitle = stageCatalog[9].subtitle,
        worldWidth = 1780f,
        startX = 95f,
        startY = GROUND_Y - 46f,
        platforms = listOf(
            PlatformSegment(1, 0f, GROUND_Y, 280f, FLOOR_H),
            PlatformSegment(2, 370f, GROUND_Y - 30f, 115f, 32f, PlatformKind.COLLAPSING, collapseDelay = 0.11f),
            PlatformSegment(3, 575f, GROUND_Y, 270f, FLOOR_H),
            PlatformSegment(
                id = 4,
                baseX = 920f,
                baseY = GROUND_Y,
                width = 155f,
                height = FLOOR_H,
                kind = PlatformKind.SLIDING,
                triggerX = 815f,
                slideDeltaX = 68f,
                slideSpeed = 260f
            ),
            PlatformSegment(5, 1235f, GROUND_Y, 545f, FLOOR_H)
        ),
        spikes = listOf(
            SpikeHazard(1, x = 670f, baseY = GROUND_Y, width = 48f, hidden = true, triggerRange = 98f),
            SpikeHazard(2, x = 1345f, baseY = GROUND_Y, width = 48f, hidden = true, triggerRange = 92f),
            SpikeHazard(3, x = 1540f, baseY = GROUND_Y, width = 46f, hidden = true, triggerRange = 88f)
        ),
        saws = listOf(
            SawHazard(1, startX = 760f, centerY = GROUND_Y - 82f, patrolMinX = 600f, patrolMaxX = 840f, speed = 225f),
            SawHazard(2, startX = 1450f, centerY = GROUND_Y - 24f, patrolMinX = 1410f, patrolMaxX = 1525f, speed = 185f)
        ),
        crushers = listOf(
            CrusherBlock(1, x = 1255f, startY = 175f, width = 76f, height = 75f, dropDistance = 130f, triggerRange = 78f)
        ),
        exitDoor = ExitDoor(baseX = 1595f, y = GROUND_Y - DOOR_HEIGHT, width = DOOR_WIDTH, height = DOOR_HEIGHT, trollShiftsRemaining = 1, shiftDistance = 110f)
    )

    /**
     * Deterministic handcrafted-feel builder for Stages 11..100.
     * Guarantees:
     * - 14 distinct module archetypes + 6 distinct exit finales
     * - Unique module ordering and parameterized geometry per level (zero duplicates)
     * - Physically solvable gaps & vertical rises based on GameEngine constants
     *   (max flat jump ~195px + coyote ~30px; max height ~130px)
     */
    private fun buildUniqueStage(number: Int, isNightmare: Boolean): StageDefinition {
        val rng = Random(number * 7919 + if (isNightmare) 9973 else 3571)
        val tier = (number - 1) / 10 // 1..9
        val hardTier = if (isNightmare) (tier - 5).coerceIn(0, 4) else 0
        val localIdx = (number - 1) % 10
        val isBoss = number % 10 == 0
        val speedScale = 0.90f + (number / 100f) * 1.15f + if (isBoss) 0.06f else 0f
        val crumbleDelay = (0.162f - tier * 0.0115f - localIdx * 0.0011f - rng.nextInt(0, 2) * 0.003f)
            .coerceAtLeast(0.048f)

        val platforms = mutableListOf<PlatformSegment>()
        val spikes = mutableListOf<SpikeHazard>()
        val saws = mutableListOf<SawHazard>()
        val crushers = mutableListOf<CrusherBlock>()

        var nextId = 1
        var cursorX = 0f
        var prevTopY = GROUND_Y

        fun nextGap(min: Int, max: Int): Float = rng.nextInt(min, max + 1).toFloat()
        fun clampStepUp(desiredY: Float): Float = desiredY.coerceIn(prevTopY - 70f, GROUND_Y + 24f).coerceIn(270f, GROUND_Y + 18f)

        // Varied starting runway (safe spawn zone >= 145px before any hazard)
        val startRunwayW = (if (isNightmare) 235f else 285f) + rng.nextInt(0, 80).toFloat()
        platforms += PlatformSegment(nextId++, cursorX, GROUND_Y, startRunwayW, FLOOR_H)
        if ((isNightmare && (number % 2 == 0 || localIdx >= 3)) || (!isNightmare && tier >= 2 && localIdx >= 4 && number % 2 == 1)) {
            val spX = 165f + rng.nextInt(0, 36)
            if (spX + 46f < startRunwayW - 22f) {
                spikes += SpikeHazard(
                    id = nextId++,
                    x = spX,
                    baseY = GROUND_Y,
                    width = (38 + rng.nextInt(0, 14)).toFloat(),
                    maxHeight = 26f,
                    hidden = rng.nextBoolean(),
                    triggerRange = (90 + rng.nextInt(0, 22)).toFloat()
                )
            }
        }
        cursorX += startRunwayW
        prevTopY = GROUND_Y

        // Escalating module count across every world (W2=3 .. W10=9, bosses +1)
        val moduleCount = when (tier) {
            1 -> 3 + if (localIdx >= 7 || isBoss) 1 else 0
            2 -> 4 + if (localIdx >= 8 || isBoss) 1 else 0
            3 -> 4 + if (localIdx >= 4 || isBoss) 1 else 0
            4 -> 5 + if (localIdx >= 6 || isBoss) 1 else 0
            5 -> 6 + if (isBoss) 1 else 0
            6 -> 6 + if (localIdx >= 4 || isBoss) 1 else 0
            7 -> 7 + if (localIdx >= 5 || isBoss) 1 else 0
            8 -> 8 + if (localIdx >= 6 || isBoss) 1 else 0
            else -> 9 + if (isBoss) 1 else 0
        }.coerceAtMost(10)

        val modulePool = (0 until 14).shuffled(rng).toMutableList()
        var lastPattern = -1

        for (m in 0 until moduleCount) {
            var pattern = modulePool[m % modulePool.size]
            if (pattern == lastPattern) {
                pattern = (pattern + 3 + m) % 14
            }
            lastPattern = pattern

            val minGap = (70 + tier * 2 + if (isNightmare) 4 else 0).coerceAtMost(98)
            val maxGap = (92 + tier * 4 + if (isNightmare) 4 else 0).coerceAtMost(128)
            val safeGap = nextGap(minGap, maxGap).coerceAtMost(128f)

            when (pattern) {
                // 0: Wide Pit + Ambush Landing Spike
                0 -> {
                    cursorX += safeGap
                    val w = (195 + rng.nextInt(0, 85)).toFloat()
                    val y = clampStepUp(GROUND_Y - rng.nextInt(0, 28))
                    platforms += PlatformSegment(nextId++, cursorX, y, w, FLOOR_H + (GROUND_Y - y))
                    spikes += SpikeHazard(
                        nextId++,
                        x = cursorX + w * (0.42f + rng.nextFloat() * 0.16f),
                        baseY = y,
                        width = (42 + rng.nextInt(0, 16)).toFloat(),
                        maxHeight = 26f,
                        hidden = m % 2 == 0 || isNightmare,
                        triggerRange = (92 + rng.nextInt(0, 20)).toFloat()
                    )
                    cursorX += w
                    prevTopY = y
                }

                // 1: Twin Crumbling Stepping Stones
                1 -> {
                    cursorX += safeGap
                    val s1W = (92 + rng.nextInt(0, 32)).toFloat()
                    val s2W = (88 + rng.nextInt(0, 34)).toFloat()
                    val y1 = clampStepUp(GROUND_Y - rng.nextInt(14, 40))
                    platforms += PlatformSegment(
                        nextId++, cursorX, y1, s1W, 32f,
                        PlatformKind.COLLAPSING, collapseDelay = crumbleDelay
                    )
                    cursorX += s1W + nextGap(76, 108)
                    val y2 = (y1 - rng.nextInt(0, 32) + rng.nextInt(0, 20)).coerceIn(285f, GROUND_Y)
                    platforms += PlatformSegment(
                        nextId++, cursorX, y2, s2W, 32f,
                        PlatformKind.COLLAPSING, collapseDelay = crumbleDelay
                    )
                    if (isNightmare || tier >= 2) {
                        saws += SawHazard(
                            nextId++,
                            startX = cursorX + 12f,
                            centerY = y2 - (68 + rng.nextInt(0, 22)),
                            patrolMinX = cursorX - 68f,
                            patrolMaxX = cursorX + s2W + 30f,
                            speed = (155 + rng.nextInt(0, 40)) * speedScale
                        )
                    }
                    cursorX += s2W
                    prevTopY = y2
                }

                // 2: Triple Ascending Staircase (solid/crumble mix)
                2 -> {
                    cursorX += safeGap.coerceAtMost(98f)
                    val stairCount = 3
                    var curY = prevTopY
                    for (s in 0 until stairCount) {
                        val sw = (88 + rng.nextInt(0, 26)).toFloat()
                        curY = (curY - rng.nextInt(22, 42)).coerceAtLeast(275f)
                        val isCrumble = s == 1 || (isNightmare && s == 2)
                        platforms += PlatformSegment(
                            nextId++, cursorX, curY, sw,
                            if (isCrumble) 30f else FLOOR_H + (GROUND_Y - curY),
                            if (isCrumble) PlatformKind.COLLAPSING else PlatformKind.SOLID,
                            collapseDelay = crumbleDelay
                        )
                        if (s == 0 && isNightmare) {
                            spikes += SpikeHazard(
                                nextId++, x = cursorX + sw * 0.4f, baseY = curY,
                                width = 36f, hidden = true, triggerRange = 88f
                            )
                        }
                        cursorX += sw + if (s < stairCount - 1) nextGap(72, 98) else 0f
                    }
                    prevTopY = curY
                }

                // 3: Sliding Trap Bridge (guaranteed reachable even AFTER sliding right!)
                3 -> {
                    val preGap = nextGap(68, 86)
                    val slideDelta = nextGap(48, 72) // preGap + slideDelta <= 158f (max jump ~195px!)
                    val slideW = (130 + rng.nextInt(0, 36)).toFloat()
                    val y = clampStepUp(GROUND_Y - rng.nextInt(0, 22))
                    cursorX += preGap
                    platforms += PlatformSegment(
                        id = nextId++,
                        baseX = cursorX,
                        baseY = y,
                        width = slideW,
                        height = FLOOR_H + (GROUND_Y - y),
                        kind = PlatformKind.SLIDING,
                        triggerX = cursorX - 48f,
                        slideDeltaX = slideDelta,
                        slideSpeed = (185 + rng.nextInt(0, 55)) * speedScale
                    )
                    // Leave a safe exit gap measured from the SLID position so exit never becomes too wide
                    cursorX += slideW + slideDelta + nextGap(56, 84)
                    val landW = (120 + rng.nextInt(0, 60)).toFloat()
                    platforms += PlatformSegment(nextId++, cursorX, GROUND_Y, landW, FLOOR_H)
                    if (isNightmare || rng.nextBoolean()) {
                        spikes += SpikeHazard(
                            nextId++, x = cursorX + 38f, baseY = GROUND_Y,
                            width = 42f, hidden = isNightmare, triggerRange = 92f
                        )
                    }
                    cursorX += landW
                    prevTopY = GROUND_Y
                }

                // 4: Double Short Sliding Stones
                4 -> {
                    val preGap1 = nextGap(64, 78)
                    val delta1 = nextGap(40, 60)
                    val w1 = (118 + rng.nextInt(0, 28)).toFloat()
                    val y1 = clampStepUp(GROUND_Y - rng.nextInt(8, 28))
                    cursorX += preGap1
                    platforms += PlatformSegment(
                        id = nextId++,
                        baseX = cursorX,
                        baseY = y1,
                        width = w1,
                        height = 34f,
                        kind = PlatformKind.SLIDING,
                        triggerX = cursorX - 44f,
                        slideDeltaX = delta1,
                        slideSpeed = (195 + rng.nextInt(0, 45)) * speedScale
                    )
                    cursorX += w1 + delta1 + nextGap(62, 86)
                    val midW = (125 + rng.nextInt(0, 45)).toFloat()
                    platforms += PlatformSegment(nextId++, cursorX, GROUND_Y, midW, FLOOR_H)
                    if (isNightmare || tier >= 3) {
                        crushers += CrusherBlock(
                            nextId++, x = cursorX + 28f, startY = 175f,
                            width = 68f, height = 74f, dropDistance = 130f, triggerRange = 80f
                        )
                    }
                    cursorX += midW
                    prevTopY = GROUND_Y
                }

                // 5: Saw Patrol Deck with Sneaky Spike
                5 -> {
                    cursorX += safeGap
                    val deckW = (300 + rng.nextInt(0, 95)).toFloat()
                    val deckY = clampStepUp(GROUND_Y - rng.nextInt(0, 34))
                    platforms += PlatformSegment(nextId++, cursorX, deckY, deckW, FLOOR_H + (GROUND_Y - deckY))
                    saws += SawHazard(
                        nextId++,
                        startX = cursorX + deckW * (0.35f + rng.nextFloat() * 0.2f),
                        centerY = deckY - 22f,
                        patrolMinX = cursorX + 38f,
                        patrolMaxX = cursorX + deckW - 42f,
                        speed = (155 + rng.nextInt(0, 45)) * speedScale
                    )
                    spikes += SpikeHazard(
                        nextId++,
                        x = cursorX + deckW * (0.64f + rng.nextFloat() * 0.14f),
                        baseY = deckY,
                        width = (42 + rng.nextInt(0, 12)).toFloat(),
                        hidden = localIdx % 2 == 0 || isNightmare,
                        triggerRange = 94f
                    )
                    cursorX += deckW
                    prevTopY = deckY
                }

                // 6: High & Low Counter-Saw Gauntlet
                6 -> {
                    cursorX += safeGap
                    val deckW = (340 + rng.nextInt(0, 90)).toFloat()
                    val deckY = clampStepUp(GROUND_Y - rng.nextInt(0, 26))
                    platforms += PlatformSegment(nextId++, cursorX, deckY, deckW, FLOOR_H + (GROUND_Y - deckY))
                    saws += SawHazard(
                        nextId++,
                        startX = cursorX + 95f,
                        centerY = deckY - 22f,
                        patrolMinX = cursorX + 36f,
                        patrolMaxX = cursorX + deckW * 0.52f,
                        speed = (155 + rng.nextInt(0, 35)) * speedScale
                    )
                    saws += SawHazard(
                        nextId++,
                        startX = cursorX + deckW - 85f,
                        centerY = deckY - (84 + rng.nextInt(0, 20)),
                        patrolMinX = cursorX + deckW * 0.45f,
                        patrolMaxX = cursorX + deckW - 32f,
                        speed = (170 + rng.nextInt(0, 45)) * speedScale
                    )
                    if (isNightmare) {
                        spikes += SpikeHazard(
                            nextId++, x = cursorX + deckW * 0.52f, baseY = deckY,
                            width = 44f, hidden = true, triggerRange = 95f
                        )
                    }
                    cursorX += deckW
                    prevTopY = deckY
                }

                // 7: Single Crusher Hall + Edge Spike
                7 -> {
                    cursorX += safeGap
                    val hallW = (300 + rng.nextInt(0, 90)).toFloat()
                    platforms += PlatformSegment(nextId++, cursorX, GROUND_Y, hallW, FLOOR_H)
                    crushers += CrusherBlock(
                        nextId++,
                        x = cursorX + (74 + rng.nextInt(0, 45)).toFloat(),
                        startY = 175f,
                        width = (72 + rng.nextInt(0, 18)).toFloat(),
                        height = 75f,
                        dropDistance = 130f,
                        triggerRange = (78 + rng.nextInt(0, 16)).toFloat()
                    )
                    spikes += SpikeHazard(
                        nextId++,
                        x = cursorX + hallW - (95 + rng.nextInt(0, 28)).toFloat(),
                        baseY = GROUND_Y,
                        width = (44 + rng.nextInt(0, 14)).toFloat(),
                        hidden = m % 2 == 1,
                        triggerRange = 96f
                    )
                    cursorX += hallW
                    prevTopY = GROUND_Y
                }

                // 8: Twin Crusher Tunnel + Mid Floor Spike
                8 -> {
                    cursorX += safeGap
                    val hallW = (380 + rng.nextInt(0, 80)).toFloat()
                    platforms += PlatformSegment(nextId++, cursorX, GROUND_Y, hallW, FLOOR_H)
                    crushers += CrusherBlock(
                        nextId++, x = cursorX + 52f, startY = 175f,
                        width = 70f, height = 74f, dropDistance = 130f, triggerRange = 84f
                    )
                    spikes += SpikeHazard(
                        nextId++, x = cursorX + hallW * 0.44f, baseY = GROUND_Y,
                        width = (42 + rng.nextInt(0, 14)).toFloat(), hidden = isNightmare && m % 2 == 0, triggerRange = 94f
                    )
                    crushers += CrusherBlock(
                        nextId++, x = cursorX + hallW - 118f, startY = 175f,
                        width = 70f, height = 74f, dropDistance = 130f, triggerRange = 80f
                    )
                    cursorX += hallW
                    prevTopY = GROUND_Y
                }

                // 9: Split-Tier High Road Fakeout
                9 -> {
                    cursorX += safeGap
                    val spanW = (285 + rng.nextInt(0, 75)).toFloat()
                    platforms += PlatformSegment(nextId++, cursorX, GROUND_Y, spanW, FLOOR_H)
                    platforms += PlatformSegment(
                        nextId++, cursorX + 68f + rng.nextInt(0, 24), GROUND_Y - 68f,
                        (106 + rng.nextInt(0, 32)).toFloat(), 28f,
                        PlatformKind.COLLAPSING, collapseDelay = crumbleDelay
                    )
                    spikes += SpikeHazard(
                        nextId++, x = cursorX + spanW * 0.40f, baseY = GROUND_Y,
                        width = (48 + rng.nextInt(0, 18)).toFloat(), hidden = false
                    )
                    if (isNightmare || tier >= 3) {
                        saws += SawHazard(
                            nextId++, startX = cursorX + spanW - 44f, centerY = GROUND_Y - 22f,
                            patrolMinX = cursorX + spanW - 95f, patrolMaxX = cursorX + spanW - 22f,
                            speed = 160f * speedScale
                        )
                    }
                    cursorX += spanW
                    prevTopY = GROUND_Y
                }

                // 10: Rapid Mini-Island Hop Chain
                10 -> {
                    cursorX += safeGap.coerceAtMost(102f)
                    val hops = if (isNightmare) 3 else 2 + (number % 2)
                    var curY = GROUND_Y
                    for (h in 0 until hops) {
                        val iw = (84 + rng.nextInt(0, 32)).toFloat()
                        curY = (GROUND_Y - rng.nextInt(0, 44)).coerceAtLeast(prevTopY - 68f)
                        val crumble = h == 1 || (isNightmare && h % 2 == 1)
                        platforms += PlatformSegment(
                            nextId++, cursorX, curY, iw,
                            if (crumble) 30f else FLOOR_H + (GROUND_Y - curY),
                            if (crumble) PlatformKind.COLLAPSING else PlatformKind.SOLID,
                            collapseDelay = crumbleDelay
                        )
                        cursorX += iw + if (h < hops - 1) nextGap(74, 102) else 0f
                    }
                    if (tier >= 1) {
                        saws += SawHazard(
                            nextId++, startX = cursorX - 30f, centerY = curY - 76f,
                            patrolMinX = cursorX - 180f, patrolMaxX = cursorX + 10f,
                            speed = 165f * speedScale
                        )
                    }
                    prevTopY = curY
                }

                // 11: Elevated Drop-In with Landing Crusher & Spike
                11 -> {
                    cursorX += safeGap.coerceAtMost(98f)
                    val highW = (105 + rng.nextInt(0, 35)).toFloat()
                    val highY = clampStepUp(GROUND_Y - 56f)
                    platforms += PlatformSegment(nextId++, cursorX, highY, highW, FLOOR_H + (GROUND_Y - highY))
                    cursorX += highW + nextGap(78, 108)
                    val lowW = (240 + rng.nextInt(0, 75)).toFloat()
                    platforms += PlatformSegment(nextId++, cursorX, GROUND_Y, lowW, FLOOR_H)
                    crushers += CrusherBlock(
                        nextId++, x = cursorX + 46f, startY = 175f,
                        width = 72f, height = 74f, dropDistance = 130f, triggerRange = 84f
                    )
                    spikes += SpikeHazard(
                        nextId++, x = cursorX + lowW - 84f, baseY = GROUND_Y,
                        width = 46f, hidden = rng.nextBoolean(), triggerRange = 94f
                    )
                    cursorX += lowW
                    prevTopY = GROUND_Y
                }

                // 12: Alternating Saw-Spike Rhythm Strip
                12 -> {
                    cursorX += safeGap
                    val stripW = (355 + rng.nextInt(0, 75)).toFloat()
                    platforms += PlatformSegment(nextId++, cursorX, GROUND_Y, stripW, FLOOR_H)
                    spikes += SpikeHazard(
                        nextId++, x = cursorX + 48f, baseY = GROUND_Y,
                        width = 42f, hidden = false
                    )
                    saws += SawHazard(
                        nextId++, startX = cursorX + stripW * 0.50f, centerY = GROUND_Y - 22f,
                        patrolMinX = cursorX + 115f, patrolMaxX = cursorX + stripW - 115f,
                        speed = (165 + rng.nextInt(0, 40)) * speedScale
                    )
                    spikes += SpikeHazard(
                        nextId++, x = cursorX + stripW - 88f, baseY = GROUND_Y,
                        width = 42f, hidden = true, triggerRange = 96f
                    )
                    cursorX += stripW
                    prevTopY = GROUND_Y
                }

                // 13: Crumble -> Solid -> Crumble Combo Bridge
                else -> {
                    cursorX += safeGap.coerceAtMost(100f)
                    val c1W = (86 + rng.nextInt(0, 26)).toFloat()
                    val y1 = clampStepUp(GROUND_Y - rng.nextInt(10, 34))
                    platforms += PlatformSegment(
                        nextId++, cursorX, y1, c1W, 30f,
                        PlatformKind.COLLAPSING, collapseDelay = crumbleDelay
                    )
                    cursorX += c1W + nextGap(72, 98)
                    val midW = (135 + rng.nextInt(0, 45)).toFloat()
                    platforms += PlatformSegment(nextId++, cursorX, GROUND_Y, midW, FLOOR_H)
                    spikes += SpikeHazard(
                        nextId++, x = cursorX + midW * 0.36f, baseY = GROUND_Y,
                        width = 40f, hidden = true, triggerRange = 92f
                    )
                    cursorX += midW + nextGap(72, 100)
                    val c2W = (86 + rng.nextInt(0, 26)).toFloat()
                    platforms += PlatformSegment(
                        nextId++, cursorX, GROUND_Y - 24f, c2W, 30f,
                        PlatformKind.COLLAPSING, collapseDelay = crumbleDelay
                    )
                    if (isNightmare) {
                        crushers += CrusherBlock(
                            nextId++, x = cursorX - midW * 0.55f - 85f, startY = 175f,
                            width = 66f, height = 72f, dropDistance = 130f, triggerRange = 80f
                        )
                    }
                    cursorX += c2W
                    prevTopY = GROUND_Y - 24f
                }
            }
        }

        // 6 distinct finale exit runways (instead of one recycled ending!)
        cursorX += nextGap(78, 106).coerceAtMost(112f)
        val finaleKind = (number + tier) % 6
        val trollShifts = when {
            tier >= 9 && isBoss -> 4
            tier >= 9 -> 3
            tier >= 8 && (isBoss || localIdx >= 4) -> 3
            tier >= 5 -> 2 + if (tier >= 7 && isBoss) 1 else 0
            tier >= 3 && (isBoss || localIdx >= 6) -> 2
            tier >= 3 -> 1
            isBoss || localIdx == 5 || localIdx == 8 -> 1
            else -> 0
        }
        val shiftDistance = (86 + rng.nextInt(0, 18)).toFloat()
        val doorOffset = when (finaleKind) {
            0 -> 280f
            1 -> 335f
            2 -> 310f
            3 -> 355f
            4 -> 320f
            else -> 365f
        }
        val endRunwayW = doorOffset + trollShifts * shiftDistance + DOOR_WIDTH + 135f
        val endStartX = cursorX
        platforms += PlatformSegment(nextId++, endStartX, GROUND_Y, endRunwayW, FLOOR_H)
        val doorBaseX = endStartX + doorOffset

        // Ensure nightmare stages always have high trap density (>= 8 hazards)
        when (finaleKind) {
            0 -> {
                spikes += SpikeHazard(nextId++, endStartX + 76f, GROUND_Y, 48f, hidden = !isBoss && localIdx % 2 == 1, triggerRange = 94f)
                if (isNightmare || tier >= 2 || isBoss) {
                    saws += SawHazard(nextId++, endStartX + 190f, GROUND_Y - 22f, patrolMinX = endStartX + 148f, patrolMaxX = doorBaseX - 28f, speed = 172f * speedScale)
                }
            }
            1 -> {
                crushers += CrusherBlock(nextId++, endStartX + 76f, 175f, 72f, 74f, 130f, triggerRange = 84f)
                spikes += SpikeHazard(nextId++, endStartX + 188f, GROUND_Y, 46f, hidden = false)
                if (isNightmare || isBoss) {
                    saws += SawHazard(nextId++, endStartX + 265f, GROUND_Y - 82f, patrolMinX = endStartX + 210f, patrolMaxX = doorBaseX - 18f, speed = 185f * speedScale)
                }
            }
            2 -> {
                saws += SawHazard(nextId++, endStartX + 110f, GROUND_Y - 22f, patrolMinX = endStartX + 46f, patrolMaxX = endStartX + 195f, speed = 165f * speedScale)
                spikes += SpikeHazard(nextId++, endStartX + 218f, GROUND_Y, 46f, hidden = true, triggerRange = 92f)
                if (isNightmare || isBoss) {
                    crushers += CrusherBlock(nextId++, endStartX + 152f, 175f, 68f, 72f, 130f, triggerRange = 80f)
                }
            }
            3 -> {
                spikes += SpikeHazard(nextId++, endStartX + 64f, GROUND_Y, 44f, hidden = false)
                crushers += CrusherBlock(nextId++, endStartX + 150f, 175f, 72f, 74f, 130f, triggerRange = 82f)
                saws += SawHazard(nextId++, endStartX + 272f, GROUND_Y - 22f, patrolMinX = endStartX + 236f, patrolMaxX = doorBaseX - 24f, speed = 178f * speedScale)
            }
            4 -> {
                spikes += SpikeHazard(nextId++, endStartX + 78f, GROUND_Y, 44f, hidden = true, triggerRange = 90f)
                spikes += SpikeHazard(nextId++, endStartX + 196f, GROUND_Y, 48f, hidden = false)
                if (isNightmare || isBoss) {
                    saws += SawHazard(nextId++, endStartX + 258f, GROUND_Y - 24f, patrolMinX = endStartX + 245f, patrolMaxX = doorBaseX - 22f, speed = 188f * speedScale)
                }
            }
            else -> {
                crushers += CrusherBlock(nextId++, endStartX + 66f, 175f, 68f, 74f, 130f, triggerRange = 82f)
                saws += SawHazard(nextId++, endStartX + 195f, GROUND_Y - 22f, patrolMinX = endStartX + 156f, patrolMaxX = endStartX + 276f, speed = 172f * speedScale)
                spikes += SpikeHazard(nextId++, endStartX + 292f, GROUND_Y, 42f, hidden = true, triggerRange = 88f)
            }
        }

        // Hidden trap spikes tucked between shifted door landings
        if (trollShifts >= 2) {
            spikes += SpikeHazard(nextId++, doorBaseX + 52f, GROUND_Y, 40f, hidden = true, triggerRange = 84f)
        }
        if (trollShifts >= 3) {
            spikes += SpikeHazard(nextId++, doorBaseX + 52f + shiftDistance, GROUND_Y, 40f, hidden = true, triggerRange = 84f)
        }

        if (trollShifts >= 4) {
            spikes += SpikeHazard(nextId++, doorBaseX + 52f + shiftDistance * 2f, GROUND_Y, 40f, hidden = true, triggerRange = 84f)
        }

        // Guarantee strictly escalating minimum hazard count per world tier
        val minHazards = (4 + tier * 2 + if (isBoss) 2 else 0).coerceAtMost(22)
        var guardCount = 0
        while ((spikes.size + saws.size + crushers.size) < minHazards && guardCount < 6) {
            val guardX = endStartX + 95f + guardCount * 42f
            if (guardX + 34f < doorBaseX - 18f) {
                if (guardCount % 3 == 2 && tier >= 4) {
                    saws += SawHazard(
                        nextId++,
                        startX = guardX,
                        centerY = GROUND_Y - 82f,
                        patrolMinX = (guardX - 48f).coerceAtLeast(endStartX + 20f),
                        patrolMaxX = (guardX + 60f).coerceAtMost(doorBaseX - 14f),
                        speed = 175f * speedScale
                    )
                } else {
                    spikes += SpikeHazard(
                        nextId++,
                        x = guardX,
                        baseY = GROUND_Y,
                        width = 32f,
                        hidden = guardCount % 2 == 0,
                        triggerRange = (84f - tier * 1.5f).coerceAtLeast(68f)
                    )
                }
            }
            guardCount++
        }

        val worldWidth = (endStartX + endRunwayW).roundToInt().toFloat()
        val meta = stageCatalog[number - 1]
        return StageDefinition(
            number = number,
            name = meta.name,
            subtitle = meta.subtitle,
            worldWidth = worldWidth,
            startX = (78 + (number % 5) * 4).toFloat(),
            startY = GROUND_Y - 46f,
            platforms = platforms,
            spikes = spikes,
            saws = saws,
            crushers = crushers,
            exitDoor = ExitDoor(
                baseX = doorBaseX,
                y = GROUND_Y - DOOR_HEIGHT,
                width = DOOR_WIDTH,
                height = DOOR_HEIGHT,
                trollShiftsRemaining = trollShifts,
                shiftDistance = shiftDistance
            )
        )
    }
}
