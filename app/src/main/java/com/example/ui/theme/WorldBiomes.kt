package com.example.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Visual theme definition for each of the 10 Worlds (10 stages each = 100 levels).
 * Drives both the World Map cards and the live parallax Gameplay Arena!
 */
data class WorldBiome(
    val worldIndex: Int, // 0..9
    val name: String,
    val badge: String,
    val isHardcore: Boolean,
    val accent: Color,
    val skyTop: Color,
    val skyBottom: Color,
    val cloudColor: Color,
    val cloudShade: Color,
    val mountainFar: Color,
    val mountainNear: Color,
    val topCap: Color,
    val topEdge: Color,
    val bodyColor: Color,
    val bodySpeck: Color,
    val bodyTrim: Color
) {
    val startStage: Int get() = worldIndex * 10 + 1
    val endStage: Int get() = startStage + 9
}

object WorldBiomes {
    val all: List<WorldBiome> = listOf(
        WorldBiome(
            worldIndex = 0, name = "SUNLIT MEADOW", badge = "W1", isHardcore = false,
            accent = Color(0xFF34D399),
            skyTop = Color(0xFF1D8FE1), skyBottom = Color(0xFF9BE6FF),
            cloudColor = Color(0xFFF8FAFC), cloudShade = Color(0xFFD6EFFF),
            mountainFar = Color(0xFF56B4E9), mountainNear = Color(0xFF16A34A),
            topCap = Color(0xFF4ADE80), topEdge = Color(0xFF16A34A),
            bodyColor = Color(0xFFB45309), bodySpeck = Color(0xFF7C2D12), bodyTrim = Color(0xFF451A03)
        ),
        WorldBiome(
            worldIndex = 1, name = "GOLDEN CANYON", badge = "W2", isHardcore = false,
            accent = Color(0xFFFBBF24),
            skyTop = Color(0xFFD97706), skyBottom = Color(0xFFFDE68A),
            cloudColor = Color(0xFFFFFBEB), cloudShade = Color(0xFFFCD34D),
            mountainFar = Color(0xFFEA580C), mountainNear = Color(0xFF9A3412),
            topCap = Color(0xFFF59E0B), topEdge = Color(0xFFB45309),
            bodyColor = Color(0xFF92400E), bodySpeck = Color(0xFF5C2406), bodyTrim = Color(0xFF3B1504)
        ),
        WorldBiome(
            worldIndex = 2, name = "FROST PEAK", badge = "W3", isHardcore = false,
            accent = Color(0xFF38BDF8),
            skyTop = Color(0xFF0369A1), skyBottom = Color(0xFFBAE6FD),
            cloudColor = Color(0xFFF0F9FF), cloudShade = Color(0xFF7DD3FC),
            mountainFar = Color(0xFF38BDF8), mountainNear = Color(0xFF1E3A5F),
            topCap = Color(0xFFE0F2FE), topEdge = Color(0xFF7DD3FC),
            bodyColor = Color(0xFF334155), bodySpeck = Color(0xFF1E293B), bodyTrim = Color(0xFF0F172A)
        ),
        WorldBiome(
            worldIndex = 3, name = "JADE JUNGLE", badge = "W4", isHardcore = false,
            accent = Color(0xFF2DD4BF),
            skyTop = Color(0xFF0F766E), skyBottom = Color(0xFF99F6E4),
            cloudColor = Color(0xFFF0FDFA), cloudShade = Color(0xFF5EEAD4),
            mountainFar = Color(0xFF115E59), mountainNear = Color(0xFF134E4A),
            topCap = Color(0xFF2DD4BF), topEdge = Color(0xFF0D9488),
            bodyColor = Color(0xFF3F3F46), bodySpeck = Color(0xFF27272A), bodyTrim = Color(0xFF18181B)
        ),
        WorldBiome(
            worldIndex = 4, name = "DUSK CITADEL", badge = "W5", isHardcore = false,
            accent = Color(0xFFA78BFA),
            skyTop = Color(0xFF312E81), skyBottom = Color(0xFFC084FC),
            cloudColor = Color(0xFFEDE9FE), cloudShade = Color(0xFFA78BFA),
            mountainFar = Color(0xFF4C1D95), mountainNear = Color(0xFF1E1B4B),
            topCap = Color(0xFFC4B5FD), topEdge = Color(0xFF7C3AED),
            bodyColor = Color(0xFF334155), bodySpeck = Color(0xFF1E293B), bodyTrim = Color(0xFF0F172A)
        ),
        WorldBiome(
            worldIndex = 5, name = "EMBER FORGE", badge = "W6", isHardcore = true,
            accent = Color(0xFFFB923C),
            skyTop = Color(0xFF450A0A), skyBottom = Color(0xFFEA580C),
            cloudColor = Color(0xFFFED7AA), cloudShade = Color(0xFF9A3412),
            mountainFar = Color(0xFF7C2D12), mountainNear = Color(0xFF292524),
            topCap = Color(0xFFFB923C), topEdge = Color(0xFFC2410C),
            bodyColor = Color(0xFF292524), bodySpeck = Color(0xFF1C1917), bodyTrim = Color(0xFF0C0A09)
        ),
        WorldBiome(
            worldIndex = 6, name = "STORM SPIRE", badge = "W7", isHardcore = true,
            accent = Color(0xFF60A5FA),
            skyTop = Color(0xFF0F172A), skyBottom = Color(0xFF1D4ED8),
            cloudColor = Color(0xFFCBD5E1), cloudShade = Color(0xFF475569),
            mountainFar = Color(0xFF1E3A8A), mountainNear = Color(0xFF0F172A),
            topCap = Color(0xFF60A5FA), topEdge = Color(0xFF2563EB),
            bodyColor = Color(0xFF1E293B), bodySpeck = Color(0xFF0F172A), bodyTrim = Color(0xFF020617)
        ),
        WorldBiome(
            worldIndex = 7, name = "TOXIC HOLLOW", badge = "W8", isHardcore = true,
            accent = Color(0xFFA3E635),
            skyTop = Color(0xFF14281D), skyBottom = Color(0xFF3F6212),
            cloudColor = Color(0xFFECFCCB), cloudShade = Color(0xFF4D7C0F),
            mountainFar = Color(0xFF1A2E05), mountainNear = Color(0xFF0A140A),
            topCap = Color(0xFFA3E635), topEdge = Color(0xFF65A30D),
            bodyColor = Color(0xFF262626), bodySpeck = Color(0xFF171717), bodyTrim = Color(0xFF0A0A0A)
        ),
        WorldBiome(
            worldIndex = 8, name = "CRIMSON ABYSS", badge = "W9", isHardcore = true,
            accent = Color(0xFFFB7185),
            skyTop = Color(0xFF2A0510), skyBottom = Color(0xFF9F1239),
            cloudColor = Color(0xFFFECDD3), cloudShade = Color(0xFF881337),
            mountainFar = Color(0xFF4C0519), mountainNear = Color(0xFF18030A),
            topCap = Color(0xFFFB7185), topEdge = Color(0xFFBE123C),
            bodyColor = Color(0xFF1F1A24), bodySpeck = Color(0xFF120F16), bodyTrim = Color(0xFF09070B)
        ),
        WorldBiome(
            worldIndex = 9, name = "MYTHIC VOID", badge = "W10", isHardcore = true,
            accent = Color(0xFFFDE047),
            skyTop = Color(0xFF090D24), skyBottom = Color(0xFF4C1D95),
            cloudColor = Color(0xFFDDD6FE), cloudShade = Color(0xFF5B21B6),
            mountainFar = Color(0xFF1E1B4B), mountainNear = Color(0xFF0A0619),
            topCap = Color(0xFFFDE047), topEdge = Color(0xFFD97706),
            bodyColor = Color(0xFF1E1B4B), bodySpeck = Color(0xFF0F102A), bodyTrim = Color(0xFF050514)
        )
    )

    fun forWorldIndex(index: Int): WorldBiome = all[index.coerceIn(0, all.lastIndex)]
    fun forStage(stageNumber: Int): WorldBiome = forWorldIndex(((stageNumber - 1) / 10).coerceIn(0, all.lastIndex))
}
