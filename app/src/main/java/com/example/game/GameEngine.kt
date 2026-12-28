package com.example.game

import com.example.audio.RetroSoundEngine
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

class GameEngine(
    private val soundEngine: RetroSoundEngine
) {
    companion object {
        const val PLAYER_WIDTH = 28f
        const val PLAYER_HEIGHT = 46f
        const val GROUND_Y = 380f
        const val ABYSS_Y = 580f
        const val GRAVITY = 2050f
        const val JUMP_VELOCITY = -730f
        const val STAGE_MOVE_SPEED = 275f
        const val ENDLESS_BASE_SPEED = 305f
        const val ENDLESS_MAX_SPEED = 550f
        const val COYOTE_TIME = 0.11f
        const val JUMP_BUFFER = 0.12f
    }

    var mode: GameMode = GameMode.ENDLESS
        private set
    var stageNumber: Int = 1
        private set
    var stageName: String = "ENDLESS RUN"
        private set

    // Player physics state
    var playerX: Float = 100f
        private set
    var playerY: Float = GROUND_Y - PLAYER_HEIGHT
        private set
    var playerVx: Float = 0f
        private set
    var playerVy: Float = 0f
        private set
    var facingRight: Boolean = true
        private set
    var onGround: Boolean = false
        private set
    var runAnimPhase: Float = 0f
        private set
    var cameraX: Float = 0f
        private set
    var screenShake: Float = 0f
        private set
    var squashX: Float = 1f
        private set
    var squashY: Float = 1f
        private set

    var hearts: Int = 1
        private set
    var maxHearts: Int = 1
        private set
    var invulnerableTimer: Float = 0f
        private set
    var objectiveSubtitle: String = "Reach the Door"
        private set

    private var coyoteTimer: Float = 0f
    private var jumpBufferTimer: Float = 0f
    private var wasJumpHeld: Boolean = false
    private var airJumpsLeft: Int = 0
    private var lastSafeX: Float = 100f
    private var lastSafeY: Float = GROUND_Y - PLAYER_HEIGHT

    // World objects
    val platforms = mutableListOf<PlatformSegment>()
    val spikes = mutableListOf<SpikeHazard>()
    val saws = mutableListOf<SawHazard>()
    val crushers = mutableListOf<CrusherBlock>()
    val orbs = mutableListOf<ScoreOrb>()
    val particles = mutableListOf<PixelParticle>()
    var exitDoor: ExitDoor? = null
        private set

    // Session metrics
    var isPaused: Boolean = false
    var isDead: Boolean = false
        private set
    var isStageCleared: Boolean = false
        private set
    var causeOfDeath: String = ""
        private set
    var deathsThisSession: Int = 0
        private set
    var elapsedMs: Long = 0L
        private set

    // Endless generator state
    private var generatedUntilX: Float = 0f
    private var nextId: Int = 100
    private var startX: Float = 100f
    private var bonusScore: Int = 0
    private var trapsCleared: Int = 0
    private var lastMilestoneIndex: Int = 0
    private var noticeBanner: String = ""
    private var noticeTimer: Float = 0f
    private var deathRestartTimer: Float = 0f
    private val clearedHazardIds = HashSet<Int>()

    private var onEndlessGameOver: ((score: Int, distanceMeters: Int, trapsCleared: Int, durationSec: Int, cause: String) -> Unit)? = null
    private var onStageOutcome: ((stageNumber: Int, cleared: Boolean, timeMs: Long) -> Unit)? = null

    fun setCallbacks(
        onEndlessGameOver: (score: Int, distanceMeters: Int, trapsCleared: Int, durationSec: Int, cause: String) -> Unit,
        onStageOutcome: (stageNumber: Int, cleared: Boolean, timeMs: Long) -> Unit
    ) {
        this.onEndlessGameOver = onEndlessGameOver
        this.onStageOutcome = onStageOutcome
    }

    fun startEndless(resetSessionDeaths: Boolean = true) {
        mode = GameMode.ENDLESS
        stageNumber = 0
        stageName = "ENDLESS RUN"
        objectiveSubtitle = "Outrun the Traps"
        if (resetSessionDeaths) deathsThisSession = 0
        resetCommonState()
        startX = 110f
        playerX = startX
        playerY = GROUND_Y - PLAYER_HEIGHT
        lastSafeX = playerX
        lastSafeY = playerY
        airJumpsLeft = 1

        // Safe starter runway so the player sees the iconic corridor first
        platforms.add(
            PlatformSegment(
                id = nextId++,
                baseX = -120f,
                baseY = GROUND_Y,
                width = 760f,
                height = 200f,
                kind = PlatformKind.SOLID
            )
        )
        generatedUntilX = 640f
        ensureEndlessChunksAhead()
        showNotice("RUN FOR LIFE!")
    }

    fun startStage(number: Int, resetSessionDeaths: Boolean = true) {
        mode = GameMode.STAGE
        stageNumber = number.coerceIn(1, StageDefinitions.TOTAL_STAGES)
        if (resetSessionDeaths) deathsThisSession = 0
        loadCurrentStage()
    }

    private fun loadCurrentStage() {
        val def = StageDefinitions.getStage(stageNumber)
        stageName = "STAGE ${def.number}: ${def.name}"
        objectiveSubtitle = def.subtitle
        resetCommonState()
        startX = def.startX
        playerX = def.startX
        playerY = def.startY
        lastSafeX = playerX
        lastSafeY = playerY
        airJumpsLeft = 0

        platforms.addAll(def.platforms.map { it.copy() })
        spikes.addAll(def.spikes.map { it.copy() })
        saws.addAll(def.saws.map { it.copy() })
        crushers.addAll(def.crushers.map { it.copy() })
        exitDoor = def.exitDoor.copy()
        showNotice(def.subtitle)
    }

    private fun resetCommonState() {
        platforms.clear()
        spikes.clear()
        saws.clear()
        crushers.clear()
        orbs.clear()
        particles.clear()
        clearedHazardIds.clear()
        exitDoor = null
        playerVx = 0f
        playerVy = 0f
        facingRight = true
        onGround = false
        coyoteTimer = 0f
        jumpBufferTimer = 0f
        wasJumpHeld = false
        squashX = 1f
        squashY = 1f
        maxHearts = if (mode == GameMode.ENDLESS) 2 else 1
        hearts = maxHearts
        invulnerableTimer = 0f
        isPaused = false
        isDead = false
        isStageCleared = false
        causeOfDeath = ""
        elapsedMs = 0L
        bonusScore = 0
        trapsCleared = 0
        lastMilestoneIndex = 0
        cameraX = 0f
        screenShake = 0f
        deathRestartTimer = 0f
        nextId = 100
    }

    private fun showNotice(text: String) {
        noticeBanner = text
        noticeTimer = 2.4f
    }

    fun grantAdBonusHeart() {
        if (isDead || isStageCleared) return
        maxHearts = 2
        hearts = 2
        isPaused = false
        invulnerableTimer = 0.8f
        soundEngine.playMilestone()
        spawnBurst(playerX + PLAYER_WIDTH / 2f, playerY + PLAYER_HEIGHT / 2f, 16, 0xFFFFD426)
        showNotice("SHIELD HEART ACTIVE!")
    }

    fun reviveEndlessWithExtraLife() {
        if (mode != GameMode.ENDLESS || !isDead) return
        isDead = false
        isPaused = false
        causeOfDeath = ""
        playerX = lastSafeX
        playerY = lastSafeY
        playerVx = 0f
        playerVy = 0f
        airJumpsLeft = 1
        maxHearts = 2
        hearts = 2
        invulnerableTimer = 2.0f
        soundEngine.playMilestone()
        spawnBurst(playerX + PLAYER_WIDTH / 2f, playerY + PLAYER_HEIGHT / 2f, 20, 0xFFFFD426)
        showNotice("REVIVED! EXTRA LIFE!")
    }

    fun update(dtSeconds: Float, input: GameInputState, viewportWorldWidth: Float) {
        val dt = dtSeconds.coerceIn(0.001f, 0.035f)

        // Update particles, timers, and squash-stretch even during death pause
        updateParticles(dt)
        if (screenShake > 0f) {
            screenShake = max(0f, screenShake - dt * 28f)
        }
        if (invulnerableTimer > 0f) {
            invulnerableTimer = max(0f, invulnerableTimer - dt)
        }
        val squashLerp = min(1f, dt * 14f)
        squashX += (1f - squashX) * squashLerp
        squashY += (1f - squashY) * squashLerp

        if (noticeTimer > 0f) {
            noticeTimer = max(0f, noticeTimer - dt)
            if (noticeTimer == 0f) noticeBanner = ""
        }

        if (isPaused || isStageCleared) return

        if (isDead) {
            if (mode == GameMode.STAGE) {
                deathRestartTimer -= dt
                if (deathRestartTimer <= 0f) {
                    loadCurrentStage()
                }
            }
            return
        }

        elapsedMs += (dt * 1000f).toLong()

        // Jump edge detection & buffer
        val jumpJustPressed = input.jumpHeld && !wasJumpHeld
        val jumpJustReleased = !input.jumpHeld && wasJumpHeld
        wasJumpHeld = input.jumpHeld

        if (jumpJustPressed) {
            jumpBufferTimer = JUMP_BUFFER
        } else {
            jumpBufferTimer = max(0f, jumpBufferTimer - dt)
        }

        // Horizontal speed (100% manual button control in both Stage & Endless modes)
        val distanceMeters = currentDistanceMeters()
        val moveSpeed = if (mode == GameMode.ENDLESS) {
            min(STAGE_MOVE_SPEED + 40f, STAGE_MOVE_SPEED + distanceMeters * 0.12f)
        } else {
            STAGE_MOVE_SPEED
        }
        playerVx = when {
            input.leftPressed && !input.rightPressed -> {
                facingRight = false
                -moveSpeed
            }
            input.rightPressed && !input.leftPressed -> {
                facingRight = true
                moveSpeed
            }
            else -> 0f
        }

        // Execute jump from ground/coyote or double-jump in Endless
        if (jumpBufferTimer > 0f) {
            if (onGround || coyoteTimer > 0f) {
                playerVy = JUMP_VELOCITY
                onGround = false
                coyoteTimer = 0f
                jumpBufferTimer = 0f
                squashX = 0.82f
                squashY = 1.22f
                spawnDust(playerX + PLAYER_WIDTH / 2f, playerY + PLAYER_HEIGHT, 6)
                soundEngine.playJump()
            } else if (mode == GameMode.ENDLESS && airJumpsLeft > 0) {
                playerVy = JUMP_VELOCITY * 0.92f
                airJumpsLeft--
                jumpBufferTimer = 0f
                squashX = 0.82f
                squashY = 1.22f
                spawnDust(playerX + PLAYER_WIDTH / 2f, playerY + PLAYER_HEIGHT, 7)
                soundEngine.playJump()
            }
        }

        // Variable jump height cut
        if (jumpJustReleased && playerVy < -240f) {
            playerVy *= 0.55f
        }

        // Apply gravity
        playerVy = min(1150f, playerVy + GRAVITY * dt)

        // Update dynamic platforms & traps BEFORE collision resolution
        updateWorldHazards(dt)

        // Move X and resolve horizontal collisions
        val prevX = playerX
        playerX += playerVx * dt
        if (playerX < 0f) {
            playerX = 0f
        }
        val stageLimit = if (mode == GameMode.STAGE) StageDefinitions.getStage(stageNumber).worldWidth - PLAYER_WIDTH else Float.MAX_VALUE
        if (playerX > stageLimit) {
            playerX = stageLimit
        }

        for (plat in platforms) {
            if (plat.offsetY > 140f) continue
            if (rectsOverlap(playerX, playerY + 4f, PLAYER_WIDTH, PLAYER_HEIGHT - 8f, plat.x, plat.y, plat.width, plat.height)) {
                if (prevX + PLAYER_WIDTH <= plat.x + 6f) {
                    playerX = plat.x - PLAYER_WIDTH
                } else if (prevX >= plat.x + plat.width - 6f) {
                    playerX = plat.x + plat.width
                }
            }
        }

        // Move Y and resolve vertical collisions
        val prevY = playerY
        playerY += playerVy * dt
        var landedThisFrame = false
        var landingImpactVy = 0f
        var standingPlatform: PlatformSegment? = null
        for (plat in platforms) {
            if (plat.offsetY > 140f) continue
            if (rectsOverlap(playerX + 2f, playerY, PLAYER_WIDTH - 4f, PLAYER_HEIGHT, plat.x, plat.y, plat.width, plat.height)) {
                if (playerVy >= 0f && prevY + PLAYER_HEIGHT <= plat.y + 18f) {
                    landingImpactVy = max(landingImpactVy, playerVy)
                    playerY = plat.y - PLAYER_HEIGHT
                    playerVy = 0f
                    landedThisFrame = true
                    standingPlatform = plat
                    // Trigger collapsing platform when stepped on
                    if (plat.kind == PlatformKind.COLLAPSING && !plat.triggered) {
                        plat.triggered = true
                        plat.timer = 0f
                        soundEngine.playFloorCollapse()
                    }
                } else if (playerVy < 0f && prevY >= plat.y + plat.height - 14f) {
                    playerY = plat.y + plat.height
                    playerVy = 0f
                }
            }
        }

        if (landedThisFrame) {
            if (!onGround) {
                squashX = 1.24f
                squashY = 0.78f
                spawnDust(playerX + PLAYER_WIDTH / 2f, playerY + PLAYER_HEIGHT, 4)
                if (landingImpactVy > 140f) {
                    soundEngine.playLand()
                }
            }
            onGround = true
            coyoteTimer = COYOTE_TIME
            if (mode == GameMode.ENDLESS) {
                airJumpsLeft = 1
            }
            standingPlatform?.let { plat ->
                if (plat.kind == PlatformKind.SOLID && plat.width >= 60f) {
                    val safeMinX = plat.x + 12f
                    val safeMaxX = plat.x + plat.width - PLAYER_WIDTH - 12f
                    if (safeMaxX >= safeMinX && playerX in safeMinX..safeMaxX) {
                        val nearSpike = spikes.any { spike ->
                            rectsOverlap(
                                playerX - 16f, playerY, PLAYER_WIDTH + 32f, PLAYER_HEIGHT,
                                spike.x, spike.baseY - spike.maxHeight, spike.width, spike.maxHeight
                            )
                        }
                        if (!nearSpike) {
                            lastSafeX = playerX
                            lastSafeY = plat.y - PLAYER_HEIGHT
                        }
                    }
                }
            }
        } else {
            onGround = false
            coyoteTimer = max(0f, coyoteTimer - dt)
        }

        // Running legs animation
        if (onGround && abs(playerVx) > 10f) {
            runAnimPhase += dt * (abs(playerVx) / 26f)
        } else if (onGround) {
            runAnimPhase = 0f
        }

        // Collect orbs in Endless Mode
        for (orb in orbs) {
            orb.bobPhase += dt * 4.5f
            if (!orb.collected && rectsOverlap(playerX, playerY, PLAYER_WIDTH, PLAYER_HEIGHT, orb.x - 12f, orb.y - 12f, 24f, 24f)) {
                orb.collected = true
                bonusScore += 50
                soundEngine.playMilestone()
                spawnBurst(orb.x, orb.y, 8, 0xFFFBF068)
            }
        }

        // Count traps cleared in Endless Mode
        if (mode == GameMode.ENDLESS) {
            for (spike in spikes) {
                if (!clearedHazardIds.contains(spike.id) && playerX > spike.x + spike.width) {
                    clearedHazardIds.add(spike.id)
                    trapsCleared++
                }
            }
            for (saw in saws) {
                if (!clearedHazardIds.contains(saw.id + 50000) && playerX > saw.currentX + saw.radius) {
                    clearedHazardIds.add(saw.id + 50000)
                    trapsCleared++
                }
            }
            for (crusher in crushers) {
                if (!clearedHazardIds.contains(crusher.id + 100000) && playerX > crusher.x + crusher.width) {
                    clearedHazardIds.add(crusher.id + 100000)
                    trapsCleared++
                }
            }

            // Milestone chime every 100m
            val milestoneIdx = distanceMeters / 100
            if (milestoneIdx > lastMilestoneIndex) {
                lastMilestoneIndex = milestoneIdx
                bonusScore += 100
                showNotice("${milestoneIdx * 100}M REACHED! +100")
                soundEngine.playMilestone()
            }

            // Procedural chunk generation and cleanup
            ensureEndlessChunksAhead()
            pruneEndlessBehindCamera()
        }

        // Check hazards / death
        checkHazardCollisions()

        // Check exit door in Stage Mode
        val door = exitDoor
        if (mode == GameMode.STAGE && !isDead && door != null) {
            val playerCenter = playerX + PLAYER_WIDTH / 2f
            if (door.trollShiftsRemaining > 0 && abs(playerCenter - (door.currentX + door.width / 2f)) < 58f) {
                door.trollShiftsRemaining--
                door.currentX += door.shiftDistance
                showNotice("NICE TRY!")
                soundEngine.playTrapTrigger()
                spawnBurst(door.currentX, door.y + door.height / 2f, 10, 0xFFF7BC6B)
            } else if (rectsOverlap(playerX, playerY, PLAYER_WIDTH, PLAYER_HEIGHT, door.currentX + 6f, door.y + 6f, door.width - 12f, door.height - 6f)) {
                isStageCleared = true
                soundEngine.playStageClear()
                spawnBurst(door.currentX + door.width / 2f, door.y + door.height / 2f, 18, 0xFFFBF068)
                onStageOutcome?.invoke(stageNumber, true, elapsedMs)
            }
        }

        // Smooth camera tracking
        val targetCam = if (mode == GameMode.ENDLESS) {
            max(0f, playerX - viewportWorldWidth * 0.27f)
        } else {
            val stageW = StageDefinitions.getStage(stageNumber).worldWidth
            (playerX - viewportWorldWidth * 0.35f).coerceIn(0f, max(0f, stageW - viewportWorldWidth))
        }
        cameraX += (targetCam - cameraX) * min(1f, dt * 11f)
    }

    private fun updateWorldHazards(dt: Float) {
        val playerCenterX = playerX + PLAYER_WIDTH / 2f

        for (plat in platforms) {
            when (plat.kind) {
                PlatformKind.SOLID -> Unit
                PlatformKind.COLLAPSING -> {
                    // For Stage 1 first pit, trigger slightly early if player walks close!
                    if (!plat.triggered && mode == GameMode.STAGE && stageNumber == 1 &&
                        playerCenterX >= plat.baseX - 8f
                    ) {
                        plat.triggered = true
                        soundEngine.playFloorCollapse()
                    }
                    if (plat.triggered) {
                        plat.timer += dt
                        if (plat.timer >= plat.collapseDelay) {
                            plat.offsetY += 560f * dt
                        } else {
                            // Subtle shake cue before drop
                            plat.offsetX = if (((plat.timer * 80f).toInt() % 2) == 0) 2.5f else -2.5f
                        }
                    }
                }
                PlatformKind.SLIDING -> {
                    if (!plat.triggered && playerCenterX >= plat.triggerX) {
                        plat.triggered = true
                        soundEngine.playTrapTrigger()
                    }
                    if (plat.triggered) {
                        val target = plat.slideDeltaX
                        if (abs(plat.offsetX - target) > 2f) {
                            val dir = if (target > plat.offsetX) 1f else -1f
                            val step = dir * plat.slideSpeed * dt
                            plat.offsetX = if (abs(target - plat.offsetX) <= abs(step)) target else plat.offsetX + step
                        }
                    }
                }
            }
        }

        for (spike in spikes) {
            if (spike.hidden && !spike.triggered) {
                val spikeCenter = spike.x + spike.width / 2f
                if (abs(playerCenterX - spikeCenter) <= spike.triggerRange && playerY + PLAYER_HEIGHT >= spike.baseY - 90f) {
                    spike.triggered = true
                    soundEngine.playTrapTrigger()
                }
            }
            if (spike.triggered && spike.emergeProgress < 1f) {
                spike.emergeProgress = min(1f, spike.emergeProgress + dt * 11f)
            }
        }

        for (saw in saws) {
            saw.currentX += saw.direction * saw.speed * dt
            if (saw.currentX >= saw.patrolMaxX) {
                saw.currentX = saw.patrolMaxX
                saw.direction = -1f
            } else if (saw.currentX <= saw.patrolMinX) {
                saw.currentX = saw.patrolMinX
                saw.direction = 1f
            }
            saw.rotationDeg = (saw.rotationDeg + dt * 420f) % 360f
        }

        for (crusher in crushers) {
            val crusherCenter = crusher.x + crusher.width / 2f
            if (!crusher.triggered && abs(playerCenterX - crusherCenter) <= crusher.triggerRange) {
                crusher.triggered = true
                soundEngine.playTrapTrigger()
            }
            if (crusher.triggered && crusher.offsetY < crusher.dropDistance) {
                crusher.offsetY = min(crusher.dropDistance, crusher.offsetY + 620f * dt)
            }
        }
    }

    private fun checkHazardCollisions() {
        // Abyss fall
        if (playerY > ABYSS_Y) {
            if (hearts > 1) {
                hearts--
                playerX = lastSafeX
                playerY = lastSafeY
                playerVx = 0f
                playerVy = 0f
                invulnerableTimer = 1.2f
                screenShake = 8f
                soundEngine.playTrapTrigger()
                spawnBurst(playerX + PLAYER_WIDTH / 2f, playerY + PLAYER_HEIGHT / 2f, 10, 0xFFFF2E2E)
                showNotice("FELL! $hearts HEARTS LEFT")
            } else {
                hearts = 0
                triggerDeath("Abyss Fall")
            }
            return
        }

        if (invulnerableTimer > 0f) return

        // Spikes (forgiving 4px inner hitbox)
        for (spike in spikes) {
            if (spike.emergeProgress < 0.2f) continue
            val h = spike.activeHeight
            val sy = if (spike.direction == SpikeDirection.UP) spike.baseY - h else spike.baseY
            if (rectsOverlap(
                    playerX + 4f, playerY + 4f, PLAYER_WIDTH - 8f, PLAYER_HEIGHT - 6f,
                    spike.x + 4f, sy + 4f, spike.width - 8f, h - 4f
                )
            ) {
                handleHazardHit(if (spike.hidden) "Pop-Up Spikes" else "Floor Spikes")
                return
            }
        }

        // Saws (circle vs AABB approximation)
        val pxCenter = playerX + PLAYER_WIDTH / 2f
        val pyCenter = playerY + PLAYER_HEIGHT / 2f
        for (saw in saws) {
            val closestX = pxCenter.coerceIn(saw.currentX - saw.radius * 0.78f, saw.currentX + saw.radius * 0.78f)
            val closestY = pyCenter.coerceIn(saw.centerY - saw.radius * 0.78f, saw.centerY + saw.radius * 0.78f)
            val dx = closestX - pxCenter
            val dy = closestY - pyCenter
            if (dx * dx + dy * dy < 15f * 15f) {
                handleHazardHit("Spinning Saw")
                return
            }
        }

        // Crushers
        for (crusher in crushers) {
            if (rectsOverlap(
                    playerX + 3f, playerY + 3f, PLAYER_WIDTH - 6f, PLAYER_HEIGHT - 6f,
                    crusher.x + 2f, crusher.y + 2f, crusher.width - 4f, crusher.height - 2f
                )
            ) {
                handleHazardHit("Ceiling Crusher")
                return
            }
        }
    }

    private fun handleHazardHit(cause: String) {
        if (hearts > 1) {
            hearts--
            invulnerableTimer = 1.2f
            playerVy = -420f
            onGround = false
            squashX = 0.80f
            squashY = 1.20f
            screenShake = 8f
            if (cause.contains("Spike", ignoreCase = true)) {
                soundEngine.playSpikeHit()
            } else {
                soundEngine.playTrapTrigger()
            }
            spawnBurst(playerX + PLAYER_WIDTH / 2f, playerY + PLAYER_HEIGHT / 2f, 12, 0xFFFF2E2E)
            showNotice("OUCH! $hearts LEFT")
        } else {
            hearts = 0
            triggerDeath(cause)
        }
    }

    private fun triggerDeath(cause: String) {
        if (isDead) return
        isDead = true
        causeOfDeath = cause
        deathsThisSession++
        screenShake = 12f
        deathRestartTimer = 0.48f
        if (cause.contains("Spike", ignoreCase = true)) {
            soundEngine.playSpikeHit()
        } else {
            soundEngine.playDeath()
        }
        spawnBurst(playerX + PLAYER_WIDTH / 2f, playerY + PLAYER_HEIGHT / 2f, 22, 0xFF100C08)
        spawnBurst(playerX + PLAYER_WIDTH / 2f, playerY + PLAYER_HEIGHT / 2f, 10, 0xFFD9361C)

        if (mode == GameMode.ENDLESS) {
            onEndlessGameOver?.invoke(
                currentScore(),
                currentDistanceMeters(),
                trapsCleared,
                (elapsedMs / 1000L).toInt(),
                cause
            )
        } else {
            onStageOutcome?.invoke(stageNumber, false, elapsedMs)
        }
    }

    private fun ensureEndlessChunksAhead() {
        while (generatedUntilX < playerX + 2000f) {
            spawnNextEndlessChunk()
        }
    }

    private fun spawnNextEndlessChunk() {
        val difficulty = min(1f, currentDistanceMeters() / 600f)
        val chunkType = Random.nextInt(0, 6)
        val x0 = generatedUntilX

        when (chunkType) {
            // 0: Collapsing bridge over pit
            0 -> {
                val safeLead = 180f
                val bridgeLen = 115f
                val tailLen = 220f
                platforms.add(PlatformSegment(nextId++, x0, GROUND_Y, safeLead, 200f))
                platforms.add(
                    PlatformSegment(
                        nextId++, x0 + safeLead, GROUND_Y, bridgeLen, 200f,
                        kind = PlatformKind.COLLAPSING,
                        collapseDelay = 0.14f - difficulty * 0.05f
                    )
                )
                platforms.add(PlatformSegment(nextId++, x0 + safeLead + bridgeLen + 70f, GROUND_Y, tailLen, 200f))
                orbs.add(ScoreOrb(nextId++, x0 + safeLead + bridgeLen / 2f, GROUND_Y - 78f))
                generatedUntilX = x0 + safeLead + bridgeLen + 70f + tailLen
            }
            // 1: Pop-up spike corridor + elevated bonus orb
            1 -> {
                val segLen = 460f
                platforms.add(PlatformSegment(nextId++, x0, GROUND_Y, segLen, 200f))
                val spikeX = x0 + 185f
                spikes.add(
                    SpikeHazard(
                        nextId++, x = spikeX, baseY = GROUND_Y, width = 50f,
                        hidden = Random.nextFloat() < 0.7f,
                        triggerRange = 135f
                    )
                )
                orbs.add(ScoreOrb(nextId++, spikeX + 25f, GROUND_Y - 88f))
                generatedUntilX = x0 + segLen
            }
            // 2: Double pit leap with mid stepping stone
            2 -> {
                val gap1 = 95f + difficulty * 30f
                val stoneW = 120f
                val gap2 = 95f + difficulty * 30f
                val tail = 210f
                platforms.add(PlatformSegment(nextId++, x0, GROUND_Y, 130f, 200f))
                platforms.add(
                    PlatformSegment(
                        nextId++, x0 + 130f + gap1, GROUND_Y - 24f, stoneW, 34f,
                        kind = if (Random.nextBoolean()) PlatformKind.COLLAPSING else PlatformKind.SOLID,
                        collapseDelay = 0.16f
                    )
                )
                orbs.add(ScoreOrb(nextId++, x0 + 130f + gap1 + stoneW / 2f, GROUND_Y - 96f))
                platforms.add(PlatformSegment(nextId++, x0 + 130f + gap1 + stoneW + gap2, GROUND_Y, tail, 200f))
                generatedUntilX = x0 + 130f + gap1 + stoneW + gap2 + tail
            }
            // 3: Sliding platform + spike
            3 -> {
                val lead = 150f
                val slideStart = x0 + lead + 85f
                platforms.add(PlatformSegment(nextId++, x0, GROUND_Y, lead, 200f))
                platforms.add(
                    PlatformSegment(
                        nextId++, baseX = slideStart, baseY = GROUND_Y, width = 145f, height = 200f,
                        kind = PlatformKind.SLIDING,
                        triggerX = x0 + lead - 25f,
                        slideDeltaX = 75f,
                        slideSpeed = 240f + difficulty * 80f
                    )
                )
                platforms.add(PlatformSegment(nextId++, slideStart + 280f, GROUND_Y, 220f, 200f))
                orbs.add(ScoreOrb(nextId++, slideStart + 110f, GROUND_Y - 80f))
                generatedUntilX = slideStart + 500f
            }
            // 4: Spinning Saw Patrol
            4 -> {
                val segLen = 500f
                platforms.add(PlatformSegment(nextId++, x0, GROUND_Y, segLen, 200f))
                saws.add(
                    SawHazard(
                        nextId++,
                        startX = x0 + 250f,
                        centerY = GROUND_Y - 22f,
                        patrolMinX = x0 + 150f,
                        patrolMaxX = x0 + 350f,
                        speed = 155f + difficulty * 80f
                    )
                )
                orbs.add(ScoreOrb(nextId++, x0 + 250f, GROUND_Y - 96f))
                generatedUntilX = x0 + segLen
            }
            // 5: Ceiling Crusher & elevated coin platform
            else -> {
                val segLen = 520f
                platforms.add(PlatformSegment(nextId++, x0, GROUND_Y, segLen, 200f))
                platforms.add(PlatformSegment(nextId++, x0 + 140f, GROUND_Y - 95f, 120f, 24f))
                orbs.add(ScoreOrb(nextId++, x0 + 200f, GROUND_Y - 135f))
                crushers.add(
                    CrusherBlock(
                        nextId++,
                        x = x0 + 310f,
                        startY = 175f,
                        width = 80f,
                        height = 75f,
                        dropDistance = 130f,
                        triggerRange = 105f
                    )
                )
                generatedUntilX = x0 + segLen
            }
        }
    }

    private fun pruneEndlessBehindCamera() {
        val cutoff = cameraX - 420f
        platforms.removeAll { it.x + it.width < cutoff }
        spikes.removeAll { it.x + it.width < cutoff }
        saws.removeAll { it.patrolMaxX + it.radius < cutoff }
        crushers.removeAll { it.x + it.width < cutoff }
        orbs.removeAll { it.x < cutoff || it.collected }
    }

    private fun updateParticles(dt: Float) {
        val iter = particles.iterator()
        while (iter.hasNext()) {
            val p = iter.next()
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.vy += 650f * dt
            p.life -= dt
            if (p.life <= 0f) iter.remove()
        }
    }

    private fun spawnDust(x: Float, y: Float, count: Int) {
        repeat(count) {
            particles.add(
                PixelParticle(
                    x = x + Random.nextFloat() * 14f - 7f,
                    y = y - 2f,
                    vx = Random.nextFloat() * 90f - 45f,
                    vy = -Random.nextFloat() * 90f - 20f,
                    size = Random.nextFloat() * 4f + 3f,
                    life = 0.28f,
                    maxLife = 0.28f,
                    colorHex = 0xFFF7BC6B
                )
            )
        }
    }

    private fun spawnBurst(x: Float, y: Float, count: Int, colorHex: Long) {
        repeat(count) {
            particles.add(
                PixelParticle(
                    x = x,
                    y = y,
                    vx = Random.nextFloat() * 340f - 170f,
                    vy = -Random.nextFloat() * 320f - 40f,
                    size = Random.nextFloat() * 6f + 4f,
                    life = 0.45f,
                    maxLife = 0.45f,
                    colorHex = colorHex
                )
            )
        }
    }

    fun currentDistanceMeters(): Int =
        max(0, ((playerX - startX) / 22f).toInt())

    fun currentScore(): Int =
        currentDistanceMeters() * 3 + bonusScore

    fun snapshot(): GameHudSnapshot {
        val dist = currentDistanceMeters()
        val segments = if (mode == GameMode.ENDLESS) {
            ((dist % 100) / 20).coerceIn(0, 5)
        } else {
            val doorX = exitDoor?.currentX ?: 1000f
            val ratio = ((playerX - startX) / max(1f, doorX - startX)).coerceIn(0f, 1f)
            (ratio * 5f).toInt().coerceIn(0, 5)
        }
        return GameHudSnapshot(
            mode = mode,
            stageNumber = stageNumber,
            stageName = stageName,
            objectiveSubtitle = objectiveSubtitle,
            score = currentScore(),
            distanceMeters = dist,
            trapsCleared = trapsCleared,
            deathsThisSession = deathsThisSession,
            hearts = hearts,
            maxHearts = maxHearts,
            isInvulnerable = invulnerableTimer > 0f,
            progressSegmentsFilled = segments,
            elapsedMs = elapsedMs,
            isPaused = isPaused,
            isDead = isDead,
            isStageCleared = isStageCleared,
            causeOfDeath = causeOfDeath,
            speedMultiplier = (playerVx / ENDLESS_BASE_SPEED).coerceAtLeast(1f),
            noticeBanner = noticeBanner
        )
    }

    private fun rectsOverlap(
        ax: Float, ay: Float, aw: Float, ah: Float,
        bx: Float, by: Float, bw: Float, bh: Float
    ): Boolean {
        return ax < bx + bw && ax + aw > bx && ay < by + bh && ay + ah > by
    }
}
