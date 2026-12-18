package com.example.game

enum class GameMode {
    ENDLESS,
    STAGE
}

enum class PlatformKind {
    SOLID,
    COLLAPSING,
    SLIDING
}

enum class SpikeDirection {
    UP,
    DOWN
}

data class PlatformSegment(
    val id: Int,
    val baseX: Float,
    val baseY: Float,
    val width: Float,
    val height: Float,
    val kind: PlatformKind = PlatformKind.SOLID,
    val triggerX: Float = Float.MAX_VALUE,
    val slideDeltaX: Float = 0f,
    val slideSpeed: Float = 260f,
    val collapseDelay: Float = 0.14f,
    var triggered: Boolean = false,
    var timer: Float = 0f,
    var offsetX: Float = 0f,
    var offsetY: Float = 0f
) {
    val x: Float get() = baseX + offsetX
    val y: Float get() = baseY + offsetY
}

data class SpikeHazard(
    val id: Int,
    val x: Float,
    val baseY: Float,
    val width: Float,
    val maxHeight: Float = 24f,
    val direction: SpikeDirection = SpikeDirection.UP,
    val hidden: Boolean = false,
    val triggerRange: Float = 105f,
    var triggered: Boolean = !hidden,
    var emergeProgress: Float = if (hidden) 0f else 1f
) {
    val activeHeight: Float get() = maxHeight * emergeProgress
}

data class SawHazard(
    val id: Int,
    val startX: Float,
    val centerY: Float,
    val radius: Float = 20f,
    val patrolMinX: Float,
    val patrolMaxX: Float,
    val speed: Float = 150f,
    var currentX: Float = startX,
    var direction: Float = 1f,
    var rotationDeg: Float = 0f
)

data class CrusherBlock(
    val id: Int,
    val x: Float,
    val startY: Float,
    val width: Float,
    val height: Float,
    val dropDistance: Float,
    val triggerRange: Float = 85f,
    var triggered: Boolean = false,
    var offsetY: Float = 0f
) {
    val y: Float get() = startY + offsetY
}

data class ScoreOrb(
    val id: Int,
    val x: Float,
    val y: Float,
    var collected: Boolean = false,
    var bobPhase: Float = 0f
)

data class ExitDoor(
    val baseX: Float,
    val y: Float,
    val width: Float = 40f,
    val height: Float = 56f,
    var currentX: Float = baseX,
    var trollShiftsRemaining: Int = 0,
    val shiftDistance: Float = 120f
)

data class PixelParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var size: Float,
    var life: Float,
    var maxLife: Float,
    val colorHex: Long
)

data class StageDefinition(
    val number: Int,
    val name: String,
    val subtitle: String,
    val worldWidth: Float,
    val startX: Float,
    val startY: Float,
    val platforms: List<PlatformSegment>,
    val spikes: List<SpikeHazard>,
    val saws: List<SawHazard>,
    val crushers: List<CrusherBlock>,
    val exitDoor: ExitDoor
)

data class GameInputState(
    val leftPressed: Boolean = false,
    val rightPressed: Boolean = false,
    val jumpHeld: Boolean = false
)

data class GameHudSnapshot(
    val mode: GameMode = GameMode.ENDLESS,
    val stageNumber: Int = 1,
    val stageName: String = "",
    val objectiveSubtitle: String = "Reach the Door",
    val score: Int = 0,
    val distanceMeters: Int = 0,
    val trapsCleared: Int = 0,
    val deathsThisSession: Int = 0,
    val hearts: Int = 1,
    val maxHearts: Int = 1,
    val isInvulnerable: Boolean = false,
    val progressSegmentsFilled: Int = 0,
    val elapsedMs: Long = 0L,
    val isPaused: Boolean = false,
    val isDead: Boolean = false,
    val isStageCleared: Boolean = false,
    val causeOfDeath: String = "",
    val speedMultiplier: Float = 1f,
    val noticeBanner: String = ""
)
