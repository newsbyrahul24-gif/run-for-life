package com.example.game

object StageDefinitions {

    const val TOTAL_STAGES = 100
    private const val GROUND_Y = 380f
    private const val FLOOR_H = 180f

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
        ) + (11..50).map { buildAdvancedStage(it) } + (51..TOTAL_STAGES).map { buildNightmareStage(it) }
    }

    fun getAllStages(): List<StageDefinition> = stages

    fun getStage(number: Int): StageDefinition =
        stages.getOrElse((number - 1).coerceIn(0, stages.lastIndex)) { stages.first() }

    // Stage 1: Matches reference screen — grassy earth strip, 3 visible red spikes, golden exit door
    private fun stage1() = StageDefinition(
        number = 1,
        name = "FIRST STEPS",
        subtitle = "Reach the Door",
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
        exitDoor = ExitDoor(baseX = 815f, y = GROUND_Y - 58f, width = 44f, height = 58f)
    )

    // Stage 2: Collapsing bridge + hidden pop-up spikes right before the door
    private fun stage2() = StageDefinition(
        number = 2,
        name = "TRUST ISSUES",
        subtitle = "Not everything solid stays solid.",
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
        exitDoor = ExitDoor(baseX = 1070f, y = GROUND_Y - 56f)
    )

    // Stage 3: Sliding pit! The safe platform slides right as you jump onto it
    private fun stage3() = StageDefinition(
        number = 3,
        name = "SHIFTING GROUND",
        subtitle = "Keep your eyes on the ledge.",
        worldWidth = 1260f,
        startX = 95f,
        startY = GROUND_Y - 46f,
        platforms = listOf(
            PlatformSegment(1, 0f, GROUND_Y, 370f, FLOOR_H),
            PlatformSegment(
                id = 2,
                baseX = 480f,
                baseY = GROUND_Y,
                width = 160f,
                height = FLOOR_H,
                kind = PlatformKind.SLIDING,
                triggerX = 330f,
                slideDeltaX = 115f,
                slideSpeed = 290f
            ),
            PlatformSegment(3, 820f, GROUND_Y, 440f, FLOOR_H)
        ),
        spikes = listOf(
            SpikeHazard(1, x = 930f, baseY = GROUND_Y, width = 48f, hidden = false)
        ),
        saws = emptyList(),
        crushers = emptyList(),
        exitDoor = ExitDoor(baseX = 1120f, y = GROUND_Y - 56f)
    )

    // Stage 4: Overhead crusher block + sneaky floor spike
    private fun stage4() = StageDefinition(
        number = 4,
        name = "SKY FALL",
        subtitle = "Look up before you dash.",
        worldWidth = 1320f,
        startX = 95f,
        startY = GROUND_Y - 46f,
        platforms = listOf(
            PlatformSegment(1, 0f, GROUND_Y, 540f, FLOOR_H),
            PlatformSegment(2, 650f, GROUND_Y, 210f, FLOOR_H),
            PlatformSegment(3, 960f, GROUND_Y, 360f, FLOOR_H)
        ),
        spikes = listOf(
            SpikeHazard(1, x = 735f, baseY = GROUND_Y, width = 44f, hidden = true, triggerRange = 95f)
        ),
        saws = emptyList(),
        crushers = listOf(
            CrusherBlock(1, x = 330f, startY = 175f, width = 88f, height = 75f, dropDistance = 130f, triggerRange = 85f)
        ),
        exitDoor = ExitDoor(baseX = 1180f, y = GROUND_Y - 56f)
    )

    // Stage 5: Door Shy — the exit door leaps away once!
    private fun stage5() = StageDefinition(
        number = 5,
        name = "DOOR SHY",
        subtitle = "Almost doesn't count.",
        worldWidth = 1380f,
        startX = 95f,
        startY = GROUND_Y - 46f,
        platforms = listOf(
            PlatformSegment(1, 0f, GROUND_Y, 340f, FLOOR_H),
            PlatformSegment(2, 440f, GROUND_Y, 130f, FLOOR_H, PlatformKind.COLLAPSING, collapseDelay = 0.10f),
            PlatformSegment(3, 670f, GROUND_Y, 710f, FLOOR_H)
        ),
        spikes = listOf(
            SpikeHazard(1, x = 790f, baseY = GROUND_Y, width = 50f, hidden = true, triggerRange = 100f),
            SpikeHazard(2, x = 1090f, baseY = GROUND_Y, width = 44f, hidden = true, triggerRange = 90f)
        ),
        saws = emptyList(),
        crushers = emptyList(),
        exitDoor = ExitDoor(baseX = 1010f, y = GROUND_Y - 56f, trollShiftsRemaining = 1, shiftDistance = 175f)
    )

    // Stage 6: Saw Gauntlet
    private fun stage6() = StageDefinition(
        number = 6,
        name = "BLADE ALLEY",
        subtitle = "Time the spin, stick the landing.",
        worldWidth = 1440f,
        startX = 95f,
        startY = GROUND_Y - 46f,
        platforms = listOf(
            PlatformSegment(1, 0f, GROUND_Y, 460f, FLOOR_H),
            PlatformSegment(2, 570f, GROUND_Y - 45f, 310f, FLOOR_H + 45f),
            PlatformSegment(3, 985f, GROUND_Y, 455f, FLOOR_H)
        ),
        spikes = listOf(
            SpikeHazard(1, x = 1080f, baseY = GROUND_Y, width = 48f, hidden = true, triggerRange = 95f)
        ),
        saws = listOf(
            SawHazard(1, startX = 320f, centerY = GROUND_Y - 22f, patrolMinX = 240f, patrolMaxX = 430f, speed = 165f),
            SawHazard(2, startX = 720f, centerY = GROUND_Y - 67f, patrolMinX = 600f, patrolMaxX = 850f, speed = 190f)
        ),
        crushers = emptyList(),
        exitDoor = ExitDoor(baseX = 1310f, y = GROUND_Y - 56f)
    )

    // Stage 7: Fake Safety — raised island drops away + spikes below
    private fun stage7() = StageDefinition(
        number = 7,
        name = "FALSE REFUGE",
        subtitle = "The high road is a lie.",
        worldWidth = 1460f,
        startX = 95f,
        startY = GROUND_Y - 46f,
        platforms = listOf(
            PlatformSegment(1, 0f, GROUND_Y, 350f, FLOOR_H),
            PlatformSegment(2, 435f, GROUND_Y - 65f, 150f, 34f, PlatformKind.COLLAPSING, collapseDelay = 0.08f),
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
        exitDoor = ExitDoor(baseX = 1345f, y = GROUND_Y - 56f)
    )

    // Stage 8: Stepping Stones over the Abyss
    private fun stage8() = StageDefinition(
        number = 8,
        name = "CRUMBLE CANYON",
        subtitle = "Don't linger on the stones.",
        worldWidth = 1520f,
        startX = 95f,
        startY = GROUND_Y - 46f,
        platforms = listOf(
            PlatformSegment(1, 0f, GROUND_Y, 290f, FLOOR_H),
            PlatformSegment(2, 390f, GROUND_Y - 25f, 110f, 32f, PlatformKind.COLLAPSING, collapseDelay = 0.14f),
            PlatformSegment(3, 595f, GROUND_Y - 55f, 110f, 32f, PlatformKind.COLLAPSING, collapseDelay = 0.14f),
            PlatformSegment(
                id = 4,
                baseX = 800f,
                baseY = GROUND_Y - 25f,
                width = 130f,
                height = 32f,
                kind = PlatformKind.SLIDING,
                triggerX = 640f,
                slideDeltaX = 85f,
                slideSpeed = 240f
            ),
            PlatformSegment(5, 1090f, GROUND_Y, 430f, FLOOR_H)
        ),
        spikes = listOf(
            SpikeHazard(1, x = 1200f, baseY = GROUND_Y, width = 46f, hidden = true, triggerRange = 95f)
        ),
        saws = listOf(
            SawHazard(1, startX = 650f, centerY = GROUND_Y - 125f, patrolMinX = 480f, patrolMaxX = 860f, speed = 210f)
        ),
        crushers = emptyList(),
        exitDoor = ExitDoor(baseX = 1390f, y = GROUND_Y - 56f)
    )

    // Stage 9: Double Bait Corridor
    private fun stage9() = StageDefinition(
        number = 9,
        name = "NO MERCY",
        subtitle = "Every tile hides a grudge.",
        worldWidth = 1580f,
        startX = 95f,
        startY = GROUND_Y - 46f,
        platforms = listOf(
            PlatformSegment(1, 0f, GROUND_Y, 260f, FLOOR_H),
            PlatformSegment(2, 260f, GROUND_Y, 115f, FLOOR_H, PlatformKind.COLLAPSING, collapseDelay = 0.07f),
            PlatformSegment(3, 475f, GROUND_Y, 320f, FLOOR_H),
            PlatformSegment(
                id = 4,
                baseX = 890f,
                baseY = GROUND_Y,
                width = 150f,
                height = FLOOR_H,
                kind = PlatformKind.SLIDING,
                triggerX = 760f,
                slideDeltaX = 110f,
                slideSpeed = 300f
            ),
            PlatformSegment(5, 1210f, GROUND_Y, 370f, FLOOR_H)
        ),
        spikes = listOf(
            SpikeHazard(1, x = 580f, baseY = GROUND_Y, width = 52f, hidden = true, triggerRange = 100f),
            SpikeHazard(2, x = 1310f, baseY = GROUND_Y, width = 48f, hidden = true, triggerRange = 95f)
        ),
        saws = listOf(
            SawHazard(1, startX = 680f, centerY = GROUND_Y - 22f, patrolMinX = 635f, patrolMaxX = 775f, speed = 200f)
        ),
        crushers = listOf(
            CrusherBlock(1, x = 490f, startY = 175f, width = 76f, height = 75f, dropDistance = 130f, triggerRange = 80f)
        ),
        exitDoor = ExitDoor(baseX = 1465f, y = GROUND_Y - 56f)
    )

    // Stage 10: Horned Devil Boss Gauntlet!
    private fun stage10() = StageDefinition(
        number = 10,
        name = "DEVIL'S EXIT",
        subtitle = "Beat the final gauntlet.",
        worldWidth = 1780f,
        startX = 95f,
        startY = GROUND_Y - 46f,
        platforms = listOf(
            PlatformSegment(1, 0f, GROUND_Y, 280f, FLOOR_H),
            PlatformSegment(2, 370f, GROUND_Y - 30f, 115f, 32f, PlatformKind.COLLAPSING, collapseDelay = 0.11f),
            PlatformSegment(3, 575f, GROUND_Y, 270f, FLOOR_H),
            PlatformSegment(
                id = 4,
                baseX = 935f,
                baseY = GROUND_Y,
                width = 145f,
                height = FLOOR_H,
                kind = PlatformKind.SLIDING,
                triggerX = 810f,
                slideDeltaX = 105f,
                slideSpeed = 310f
            ),
            PlatformSegment(5, 1240f, GROUND_Y, 540f, FLOOR_H)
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
        exitDoor = ExitDoor(baseX = 1595f, y = GROUND_Y - 56f, trollShiftsRemaining = 1, shiftDistance = 110f)
    )

    // Handcrafted procedural builder for Stages 11..50 with World 2..5 progression
    private fun buildAdvancedStage(number: Int): StageDefinition {
        val tier = (number - 1) / 10 // 1=W2(11-20), 2=W3(21-30), 3=W4(31-40), 4=W5(41-50)
        val localIdx = (number - 1) % 10 // 0..9
        val isBoss = number % 10 == 0
        val speedScale = 1f + tier * 0.14f + localIdx * 0.015f

        val platforms = mutableListOf<PlatformSegment>()
        val spikes = mutableListOf<SpikeHazard>()
        val saws = mutableListOf<SawHazard>()
        val crushers = mutableListOf<CrusherBlock>()

        var nextId = 1
        var cursorX = 0f

        // Safe starter island
        val startRunwayW = 280f + (if (localIdx % 2 == 0) 30f else 0f)
        platforms += PlatformSegment(nextId++, cursorX, GROUND_Y, startRunwayW, FLOOR_H)
        if (tier >= 2 && localIdx >= 3) {
            spikes += SpikeHazard(
                id = nextId++,
                x = 185f,
                baseY = GROUND_Y,
                width = 48f,
                hidden = localIdx % 2 == 1,
                triggerRange = 95f
            )
        }
        cursorX += startRunwayW

        // 3 to 5 obstacle zones depending on world tier & stage index
        val moduleCount = (3 + tier / 2 + if (isBoss) 1 else 0).coerceAtMost(5)
        for (m in 0 until moduleCount) {
            val pattern = (number * 3 + m * 5) % 6
            val gap = (82f + ((number + m) % 3) * 10f).coerceAtMost(104f)
            cursorX += gap

            when (pattern) {
                // 0: Twin crumbling stepping stones
                0 -> {
                    val stone1W = 115f
                    val stone2W = 115f
                    val y1 = GROUND_Y - 22f
                    val y2 = GROUND_Y - 42f
                    platforms += PlatformSegment(
                        nextId++, cursorX, y1, stone1W, 34f,
                        PlatformKind.COLLAPSING, collapseDelay = (0.15f - tier * 0.015f).coerceAtLeast(0.08f)
                    )
                    cursorX += stone1W + 84f
                    platforms += PlatformSegment(
                        nextId++, cursorX, y2, stone2W, 34f,
                        PlatformKind.COLLAPSING, collapseDelay = (0.14f - tier * 0.015f).coerceAtLeast(0.08f)
                    )
                    if (tier >= 2) {
                        saws += SawHazard(
                            nextId++,
                            startX = cursorX + 10f,
                            centerY = y2 - 74f,
                            patrolMinX = cursorX - 75f,
                            patrolMaxX = cursorX + stone2W + 40f,
                            speed = 165f * speedScale
                        )
                    }
                    cursorX += stone2W
                }

                // 1: Sliding bridge + elevated hazard
                1 -> {
                    val slideW = 145f
                    val slideDelta = 80f + tier * 8f
                    platforms += PlatformSegment(
                        id = nextId++,
                        baseX = cursorX,
                        baseY = GROUND_Y,
                        width = slideW,
                        height = FLOOR_H,
                        kind = PlatformKind.SLIDING,
                        triggerX = cursorX - 45f,
                        slideDeltaX = slideDelta,
                        slideSpeed = 240f * speedScale
                    )
                    cursorX += slideW + slideDelta + 20f
                }

                // 2: Saw patrol deck with sneaky spike
                2 -> {
                    val deckW = 340f
                    val deckY = if (m % 2 == 0) GROUND_Y - 30f else GROUND_Y
                    platforms += PlatformSegment(nextId++, cursorX, deckY, deckW, FLOOR_H + 30f)
                    saws += SawHazard(
                        nextId++,
                        startX = cursorX + deckW * 0.45f,
                        centerY = deckY - 22f,
                        patrolMinX = cursorX + 45f,
                        patrolMaxX = cursorX + deckW - 45f,
                        speed = 175f * speedScale
                    )
                    if (localIdx % 2 == 0) {
                        spikes += SpikeHazard(
                            nextId++,
                            x = cursorX + deckW * 0.72f,
                            baseY = deckY,
                            width = 48f,
                            hidden = true,
                            triggerRange = 92f
                        )
                    }
                    cursorX += deckW
                }

                // 3: Crusher corridor + floor spikes
                3 -> {
                    val hallW = 350f
                    platforms += PlatformSegment(nextId++, cursorX, GROUND_Y, hallW, FLOOR_H)
                    crushers += CrusherBlock(
                        id = nextId++,
                        x = cursorX + 95f,
                        startY = 175f,
                        width = 80f,
                        height = 75f,
                        dropDistance = 130f,
                        triggerRange = 86f
                    )
                    spikes += SpikeHazard(
                        id = nextId++,
                        x = cursorX + 230f,
                        baseY = GROUND_Y,
                        width = 56f,
                        hidden = m % 2 == 1,
                        triggerRange = 98f
                    )
                    cursorX += hallW
                }

                // 4: Split-tier bridge (solid deck + optional collapsing upper coin path)
                4 -> {
                    val spanW = 310f
                    platforms += PlatformSegment(nextId++, cursorX, GROUND_Y, spanW, FLOOR_H)
                    platforms += PlatformSegment(
                        nextId++, cursorX + 85f, GROUND_Y - 72f, 130f, 30f,
                        PlatformKind.COLLAPSING, collapseDelay = 0.09f
                    )
                    spikes += SpikeHazard(
                        nextId++,
                        x = cursorX + 125f,
                        baseY = GROUND_Y,
                        width = 60f,
                        hidden = false
                    )
                    cursorX += spanW
                }

                // 5: Rapid triple mini-island hop
                else -> {
                    val islandW = 110f
                    platforms += PlatformSegment(nextId++, cursorX, GROUND_Y, islandW, FLOOR_H)
                    cursorX += islandW + 82f
                    platforms += PlatformSegment(
                        nextId++, cursorX, GROUND_Y - 26f, islandW, FLOOR_H + 26f,
                        PlatformKind.COLLAPSING, collapseDelay = 0.13f
                    )
                    cursorX += islandW + 82f
                    platforms += PlatformSegment(nextId++, cursorX, GROUND_Y, islandW + 30f, FLOOR_H)
                    if (tier >= 1) {
                        crushers += CrusherBlock(
                            nextId++,
                            x = cursorX + 35f,
                            startY = 175f,
                            width = 72f,
                            height = 75f,
                            dropDistance = 130f,
                            triggerRange = 82f
                        )
                    }
                    cursorX += islandW + 30f
                }
            }
        }

        // Final exit runway & door
        cursorX += 86f
        val endRunwayW = if (isBoss) 500f else 410f
        platforms += PlatformSegment(nextId++, cursorX, GROUND_Y, endRunwayW, FLOOR_H)

        // Final pre-door trap
        spikes += SpikeHazard(
            id = nextId++,
            x = cursorX + 120f,
            baseY = GROUND_Y,
            width = 52f,
            hidden = !isBoss && localIdx % 2 == 1,
            triggerRange = 94f
        )
        if (tier >= 2 || isBoss) {
            saws += SawHazard(
                id = nextId++,
                startX = cursorX + 225f,
                centerY = GROUND_Y - 24f,
                patrolMinX = cursorX + 185f,
                patrolMaxX = cursorX + 290f,
                speed = 180f * speedScale
            )
        }

        val trollShifts = when {
            number == 50 -> 2
            isBoss || localIdx == 5 || localIdx == 8 -> 1
            else -> 0
        }
        val doorBaseX = cursorX + (if (trollShifts > 0) 275f else 310f)
        val worldWidth = (cursorX + endRunwayW + if (trollShifts > 0) 150f else 0f)
        if (trollShifts > 0) {
            // Extend final platform safely so shifted door stays on solid ground
            platforms[platforms.lastIndex] = platforms.last().copy(width = endRunwayW + 220f)
        }

        val (title, subtitle) = stageLabelFor(number, isBoss)
        return StageDefinition(
            number = number,
            name = title,
            subtitle = subtitle,
            worldWidth = worldWidth,
            startX = 95f,
            startY = GROUND_Y - 46f,
            platforms = platforms,
            spikes = spikes,
            saws = saws,
            crushers = crushers,
            exitDoor = ExitDoor(
                baseX = doorBaseX,
                y = GROUND_Y - 58f,
                width = 44f,
                height = 58f,
                trollShiftsRemaining = trollShifts,
                shiftDistance = 95f
            )
        )
    }

    // Extreme Hardcore builder for Stages 51..100 (Worlds 6..10: Nightmare -> Apocalypse)
    private fun buildNightmareStage(number: Int): StageDefinition {
        val tier = (number - 1) / 10 // 5=W6(51-60), 6=W7(61-70), 7=W8(71-80), 8=W9(81-90), 9=W10(91-100)
        val hardTier = (tier - 5).coerceIn(0, 4)
        val localIdx = (number - 1) % 10
        val isBoss = number % 10 == 0
        val speedScale = 1.68f + hardTier * 0.17f + localIdx * 0.024f
        val crumbleDelay = (0.072f - hardTier * 0.006f - (localIdx / 4) * 0.003f).coerceAtLeast(0.044f)

        val platforms = mutableListOf<PlatformSegment>()
        val spikes = mutableListOf<SpikeHazard>()
        val saws = mutableListOf<SawHazard>()
        val crushers = mutableListOf<CrusherBlock>()

        var nextId = 1
        var cursorX = 0f

        // Short high-tension starter runway with frequent early ambush
        val startRunwayW = 220f + (if (localIdx % 3 == 0) 15f else 0f)
        platforms += PlatformSegment(nextId++, cursorX, GROUND_Y, startRunwayW, FLOOR_H)
        if (number % 2 == 0 || hardTier >= 2) {
            spikes += SpikeHazard(
                id = nextId++,
                x = 148f,
                baseY = GROUND_Y,
                width = 42f,
                maxHeight = 26f,
                hidden = number % 3 != 0,
                triggerRange = 94f
            )
        }
        cursorX += startRunwayW

        // 6 to 8 relentless trap modules per stage
        val moduleCount = (6 + hardTier / 2 + if (isBoss) 1 else 0).coerceAtMost(8)
        for (m in 0 until moduleCount) {
            val pattern = (number * 5 + m * 3 + hardTier) % 8
            val gap = (102f + hardTier * 4f + ((number + m) % 3) * 7f).coerceAtMost(128f)
            cursorX += gap

            when (pattern) {
                // 0: Razor Crumble Trio + Aerial Saw Sweep
                0 -> {
                    val s1W = (88f - hardTier * 2f).coerceAtLeast(76f)
                    val s2W = (84f - hardTier * 2f).coerceAtLeast(74f)
                    val s3W = (86f - hardTier * 2f).coerceAtLeast(76f)
                    val y1 = GROUND_Y - 20f
                    val y2 = GROUND_Y - 46f
                    val y3 = GROUND_Y - 24f
                    val hopGap1 = (104f + hardTier * 3f).coerceAtMost(118f)
                    val hopGap2 = (108f + hardTier * 3f).coerceAtMost(122f)

                    platforms += PlatformSegment(
                        nextId++, cursorX, y1, s1W, 30f,
                        PlatformKind.COLLAPSING, collapseDelay = crumbleDelay
                    )
                    cursorX += s1W + hopGap1
                    platforms += PlatformSegment(
                        nextId++, cursorX, y2, s2W, 30f,
                        PlatformKind.COLLAPSING, collapseDelay = crumbleDelay
                    )
                    val sawMin = cursorX - 35f
                    cursorX += s2W + hopGap2
                    platforms += PlatformSegment(
                        nextId++, cursorX, y3, s3W, 30f,
                        PlatformKind.COLLAPSING, collapseDelay = crumbleDelay
                    )
                    saws += SawHazard(
                        id = nextId++,
                        startX = cursorX - 15f,
                        centerY = y2 - 74f,
                        patrolMinX = sawMin,
                        patrolMaxX = cursorX + s3W + 15f,
                        speed = 165f * speedScale
                    )
                    cursorX += s3W
                }

                // 1: Betrayal Slide Ledge + Crusher Landing Pad
                1 -> {
                    val slideW = (124f - hardTier * 3f).coerceAtLeast(108f)
                    val slideDelta = 105f + hardTier * 7f
                    platforms += PlatformSegment(
                        id = nextId++,
                        baseX = cursorX,
                        baseY = GROUND_Y,
                        width = slideW,
                        height = FLOOR_H,
                        kind = PlatformKind.SLIDING,
                        triggerX = cursorX - 40f,
                        slideDeltaX = slideDelta,
                        slideSpeed = 270f * speedScale
                    )
                    cursorX += slideW + slideDelta + (96f + hardTier * 3f).coerceAtMost(112f)
                    val landW = 160f
                    platforms += PlatformSegment(nextId++, cursorX, GROUND_Y, landW, FLOOR_H)
                    crushers += CrusherBlock(
                        id = nextId++,
                        x = cursorX + 46f,
                        startY = 175f,
                        width = 74f,
                        height = 74f,
                        dropDistance = 130f,
                        triggerRange = 84f
                    )
                    cursorX += landW
                }

                // 2: Twin Counter-Saws & Bait-Spike Deck
                2 -> {
                    val deckW = 370f
                    val deckY = if (m % 2 == 0) GROUND_Y - 28f else GROUND_Y
                    platforms += PlatformSegment(nextId++, cursorX, deckY, deckW, FLOOR_H + 28f)
                    saws += SawHazard(
                        id = nextId++,
                        startX = cursorX + 115f,
                        centerY = deckY - 22f,
                        patrolMinX = cursorX + 42f,
                        patrolMaxX = cursorX + 175f,
                        speed = 170f * speedScale
                    )
                    spikes += SpikeHazard(
                        id = nextId++,
                        x = cursorX + 215f,
                        baseY = deckY,
                        width = 50f,
                        maxHeight = 26f,
                        hidden = true,
                        triggerRange = 98f
                    )
                    saws += SawHazard(
                        id = nextId++,
                        startX = cursorX + 305f,
                        centerY = deckY - 94f,
                        patrolMinX = cursorX + 195f,
                        patrolMaxX = cursorX + deckW - 32f,
                        speed = 185f * speedScale
                    )
                    cursorX += deckW
                }

                // 3: Double Crusher & Spike Gauntlet
                3 -> {
                    val hallW = 415f
                    platforms += PlatformSegment(nextId++, cursorX, GROUND_Y, hallW, FLOOR_H)
                    crushers += CrusherBlock(
                        id = nextId++,
                        x = cursorX + 55f,
                        startY = 175f,
                        width = 72f,
                        height = 74f,
                        dropDistance = 130f,
                        triggerRange = 84f
                    )
                    spikes += SpikeHazard(
                        id = nextId++,
                        x = cursorX + 192f,
                        baseY = GROUND_Y,
                        width = 48f,
                        maxHeight = 26f,
                        hidden = false
                    )
                    crushers += CrusherBlock(
                        id = nextId++,
                        x = cursorX + 298f,
                        startY = 175f,
                        width = 74f,
                        height = 74f,
                        dropDistance = 130f,
                        triggerRange = 80f
                    )
                    cursorX += hallW
                }

                // 4: High-Road Fakeout with Lower Spike & Exit Saw
                4 -> {
                    val entryW = 115f
                    platforms += PlatformSegment(nextId++, cursorX, GROUND_Y, entryW, FLOOR_H)
                    platforms += PlatformSegment(
                        nextId++, cursorX + 115f, GROUND_Y - 70f, 102f, 28f,
                        PlatformKind.COLLAPSING, collapseDelay = crumbleDelay
                    )
                    val midGap = 86f
                    val midW = 145f
                    platforms += PlatformSegment(nextId++, cursorX + entryW + midGap, GROUND_Y, midW, FLOOR_H)
                    spikes += SpikeHazard(
                        id = nextId++,
                        x = cursorX + entryW + midGap + 42f,
                        baseY = GROUND_Y,
                        width = 52f,
                        maxHeight = 26f,
                        hidden = true,
                        triggerRange = 98f
                    )
                    saws += SawHazard(
                        id = nextId++,
                        startX = cursorX + entryW + midGap + midW - 24f,
                        centerY = GROUND_Y - 22f,
                        patrolMinX = cursorX + entryW + midGap + 95f,
                        patrolMaxX = cursorX + entryW + midGap + midW - 14f,
                        speed = 160f * speedScale
                    )
                    cursorX += entryW + midGap + midW
                }

                // 5: Precision Island Ambush & Crumble Leap
                5 -> {
                    val islandW = 128f
                    platforms += PlatformSegment(nextId++, cursorX, GROUND_Y, islandW, FLOOR_H)
                    spikes += SpikeHazard(
                        id = nextId++,
                        x = cursorX + 44f,
                        baseY = GROUND_Y,
                        width = 44f,
                        maxHeight = 26f,
                        hidden = true,
                        triggerRange = 96f
                    )
                    cursorX += islandW + (108f + hardTier * 4f).coerceAtMost(124f)
                    val crumbleW = (92f - hardTier * 2f).coerceAtLeast(80f)
                    platforms += PlatformSegment(
                        nextId++, cursorX, GROUND_Y - 30f, crumbleW, 30f,
                        PlatformKind.COLLAPSING, collapseDelay = crumbleDelay
                    )
                    cursorX += crumbleW
                }

                // 6: Saw-Sky Elevated Gauntlet
                6 -> {
                    val step1W = 96f
                    val step2W = 90f
                    val deckW = 165f
                    platforms += PlatformSegment(nextId++, cursorX, GROUND_Y - 36f, step1W, FLOOR_H + 36f)
                    cursorX += step1W + 104f
                    platforms += PlatformSegment(
                        nextId++, cursorX, GROUND_Y - 62f, step2W, 28f,
                        PlatformKind.COLLAPSING, collapseDelay = crumbleDelay
                    )
                    saws += SawHazard(
                        id = nextId++,
                        startX = cursorX + 20f,
                        centerY = GROUND_Y - 126f,
                        patrolMinX = cursorX - 65f,
                        patrolMaxX = cursorX + step2W + 75f,
                        speed = 180f * speedScale
                    )
                    cursorX += step2W + 106f
                    platforms += PlatformSegment(nextId++, cursorX, GROUND_Y, deckW, FLOOR_H)
                    saws += SawHazard(
                        id = nextId++,
                        startX = cursorX + deckW * 0.5f,
                        centerY = GROUND_Y - 22f,
                        patrolMinX = cursorX + 28f,
                        patrolMaxX = cursorX + deckW - 28f,
                        speed = 168f * speedScale
                    )
                    cursorX += deckW
                }

                // 7: Crumble Entry into Crusher & Edge Spike Deck
                else -> {
                    val entryCrumbleW = 90f
                    platforms += PlatformSegment(
                        nextId++, cursorX, GROUND_Y, entryCrumbleW, 32f,
                        PlatformKind.COLLAPSING, collapseDelay = crumbleDelay
                    )
                    cursorX += entryCrumbleW + 102f
                    val deckW = 295f
                    platforms += PlatformSegment(nextId++, cursorX, GROUND_Y, deckW, FLOOR_H)
                    spikes += SpikeHazard(
                        id = nextId++,
                        x = cursorX + 54f,
                        baseY = GROUND_Y,
                        width = 44f,
                        maxHeight = 26f,
                        hidden = false
                    )
                    crushers += CrusherBlock(
                        id = nextId++,
                        x = cursorX + 142f,
                        startY = 175f,
                        width = 72f,
                        height = 74f,
                        dropDistance = 130f,
                        triggerRange = 80f
                    )
                    spikes += SpikeHazard(
                        id = nextId++,
                        x = cursorX + 236f,
                        baseY = GROUND_Y,
                        width = 42f,
                        maxHeight = 26f,
                        hidden = true,
                        triggerRange = 94f
                    )
                    cursorX += deckW
                }
            }
        }

        // Brutal Final Exit Runway with Multi-Troll Shifting Door & Guardian Traps
        cursorX += 104f
        val trollShifts = when {
            isBoss || hardTier >= 3 || localIdx == 4 || localIdx == 8 -> 3
            else -> 2
        }
        val shiftDistance = 95f
        val doorBaseX = cursorX + 355f
        val endRunwayW = 355f + trollShifts * shiftDistance + 165f
        platforms += PlatformSegment(nextId++, cursorX, GROUND_Y, endRunwayW, FLOOR_H)

        // Pre-door gauntlet: spikes + crusher + patrolling saw
        spikes += SpikeHazard(
            id = nextId++,
            x = cursorX + 68f,
            baseY = GROUND_Y,
            width = 48f,
            maxHeight = 26f,
            hidden = false
        )
        crushers += CrusherBlock(
            id = nextId++,
            x = cursorX + 162f,
            startY = 175f,
            width = 72f,
            height = 74f,
            dropDistance = 130f,
            triggerRange = 82f
        )
        saws += SawHazard(
            id = nextId++,
            startX = cursorX + 285f,
            centerY = GROUND_Y - 22f,
            patrolMinX = cursorX + 245f,
            patrolMaxX = doorBaseX - 24f,
            speed = 175f * speedScale
        )

        // Hidden trap spikes tucked between shifted door landings
        spikes += SpikeHazard(
            id = nextId++,
            x = doorBaseX + 52f,
            baseY = GROUND_Y,
            width = 42f,
            maxHeight = 26f,
            hidden = true,
            triggerRange = 86f
        )
        if (trollShifts >= 3) {
            spikes += SpikeHazard(
                id = nextId++,
                x = doorBaseX + 150f,
                baseY = GROUND_Y,
                width = 42f,
                maxHeight = 26f,
                hidden = true,
                triggerRange = 86f
            )
        }

        val worldWidth = cursorX + endRunwayW
        val (title, subtitle) = stageLabelFor(number, isBoss)
        return StageDefinition(
            number = number,
            name = title,
            subtitle = subtitle,
            worldWidth = worldWidth,
            startX = 75f,
            startY = GROUND_Y - 46f,
            platforms = platforms,
            spikes = spikes,
            saws = saws,
            crushers = crushers,
            exitDoor = ExitDoor(
                baseX = doorBaseX,
                y = GROUND_Y - 58f,
                width = 44f,
                height = 58f,
                trollShiftsRemaining = trollShifts,
                shiftDistance = shiftDistance
            )
        )
    }

    private fun stageLabelFor(number: Int, isBoss: Boolean): Pair<String, String> {
        val names = listOf(
            "SKYWARD DASH" to "Reach the Door",
            "TRAP BRIDGE" to "Watch every step.",
            "IRON SLIDE" to "Time the moving ledge.",
            "BLADE RIDGE" to "Leap over the buzz.",
            "PHANTOM EXIT" to "Don't trust the door.",
            "CRUSHER DROP" to "Keep moving forward.",
            "SPIKE GARDEN" to "Mind the hidden teeth.",
            "TWIN CHASM" to "Chain the mid-air hops.",
            "RAZOR RUN" to "Stay light on your feet.",
            "FORTRESS GATE" to "Conquer the castle!"
        )
        val nightmareNames = listOf(
            "NIGHTMARE STEP" to "One slip ends it all.",
            "HELLFIRE BRIDGE" to "Zero room for hesitation.",
            "VOID SHIFT" to "Nothing stays beneath you.",
            "DOOM BLADE" to "Thread the spinning steel.",
            "MIRAGE EXIT" to "The door hunts your nerves.",
            "IRON GUILLOTINE" to "Move before the sky drops.",
            "VENOM SPIRE" to "Every shadow hides steel.",
            "ABYSS CHAIN" to "Fly across the crumbling void.",
            "SOUL GRINDER" to "Pure precision or perish.",
            "APOCALYPSE GATE" to "Only legends survive."
        )
        val idx = (number - 1) % 10
        val worldNum = ((number - 1) / 10) + 1
        val (baseName, baseSub) = if (number > 50) nightmareNames[idx] else names[idx]
        return when (number) {
            20 -> "SKY CITADEL" to "Beat World 2 Boss!"
            30 -> "BLADE BASTION" to "Beat World 3 Boss!"
            40 -> "CRUSHER KEEP" to "Beat World 4 Boss!"
            50 -> "INFERNO CROWN" to "Beat World 5 Boss!"
            60 -> "NIGHTMARE THRONE" to "Beat World 6 Boss!"
            70 -> "HELLFIRE CITADEL" to "Beat World 7 Boss!"
            80 -> "PHANTOM ABYSS" to "Beat World 8 Boss!"
            90 -> "DOOMSANCTUM" to "Beat World 9 Boss!"
            100 -> "ULTIMATE DOOM" to "Conquer All 100 Levels!"
            else -> if (isBoss) "WORLD $worldNum BOSS" to baseSub else "$baseName $worldNum" to baseSub
        }
    }
}
