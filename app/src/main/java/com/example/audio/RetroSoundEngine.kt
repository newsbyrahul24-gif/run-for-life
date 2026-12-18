package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.SoundPool
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sin

enum class RetroSoundEffect {
    JUMP,
    LAND,
    SPIKE_HIT,
    FLOOR_COLLAPSE,
    TRAP_TRIGGER,
    DEATH,
    MILESTONE,
    STAGE_CLEAR
}

class RetroSoundEngine(
    context: Context? = null,
    private val onSoundEvent: ((RetroSoundEffect) -> Unit)? = null
) {
    @Volatile
    var enabled: Boolean = true

    private val sampleRate = 44100
    private val audioExecutor = Executors.newFixedThreadPool(4) { runnable ->
        Thread(runnable, "RetroSoundEngine").apply { isDaemon = true }
    }

    private val jumpPcm by lazy { synthesizeJump() }
    private val landPcm by lazy { synthesizeLand() }
    private val spikeHitPcm by lazy { synthesizeSpikeHit() }
    private val floorCollapsePcm by lazy { synthesizeFloorCollapse() }
    private val trapPcm by lazy { synthesizeTrapTrigger() }
    private val deathPcm by lazy { synthesizeDeath() }
    private val milestonePcm by lazy { synthesizeMilestone() }
    private val clearPcm by lazy { synthesizeStageClear() }

    private var soundPool: SoundPool? = null
    private val soundIds = ConcurrentHashMap<RetroSoundEffect, Int>()
    private val loadedSoundIds = ConcurrentHashMap.newKeySet<Int>()

    init {
        if (context != null) {
            initSoundPool(context.applicationContext)
        }
    }

    private fun initSoundPool(appContext: Context) {
        try {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            val pool = SoundPool.Builder()
                .setMaxStreams(8)
                .setAudioAttributes(attrs)
                .build()
            pool.setOnLoadCompleteListener { _, sampleId, status ->
                if (status == 0) {
                    loadedSoundIds.add(sampleId)
                }
            }
            soundPool = pool

            audioExecutor.execute {
                try {
                    val sfxDir = File(appContext.cacheDir, "retro_sfx_v2").apply { mkdirs() }
                    RetroSoundEffect.entries.forEach { effect ->
                        val pcm = pcmFor(effect)
                        val wavFile = File(sfxDir, "${effect.name.lowercase()}.wav")
                        writeWavFile(wavFile, pcm)
                        val sid = pool.load(wavFile.absolutePath, 1)
                        if (sid > 0) {
                            soundIds[effect] = sid
                        }
                    }
                } catch (_: Throwable) {
                    // Fallback to AudioTrack streaming if cache/SoundPool init fails
                }
            }
        } catch (_: Throwable) {
            soundPool = null
        }
    }

    fun playJump() = playEffect(RetroSoundEffect.JUMP)
    fun playLand() = playEffect(RetroSoundEffect.LAND)
    fun playSpikeHit() = playEffect(RetroSoundEffect.SPIKE_HIT)
    fun playFloorCollapse() = playEffect(RetroSoundEffect.FLOOR_COLLAPSE)
    fun playTrapTrigger() = playEffect(RetroSoundEffect.TRAP_TRIGGER)
    fun playDeath() = playEffect(RetroSoundEffect.DEATH)
    fun playMilestone() = playEffect(RetroSoundEffect.MILESTONE)
    fun playStageClear() = playEffect(RetroSoundEffect.STAGE_CLEAR)

    fun release() {
        try {
            soundPool?.release()
        } catch (_: Throwable) {
        }
        soundPool = null
        soundIds.clear()
        loadedSoundIds.clear()
        try {
            audioExecutor.shutdownNow()
        } catch (_: Throwable) {
        }
    }

    internal fun clipForTest(effect: RetroSoundEffect): ShortArray = pcmFor(effect)

    private fun pcmFor(effect: RetroSoundEffect): ShortArray = when (effect) {
        RetroSoundEffect.JUMP -> jumpPcm
        RetroSoundEffect.LAND -> landPcm
        RetroSoundEffect.SPIKE_HIT -> spikeHitPcm
        RetroSoundEffect.FLOOR_COLLAPSE -> floorCollapsePcm
        RetroSoundEffect.TRAP_TRIGGER -> trapPcm
        RetroSoundEffect.DEATH -> deathPcm
        RetroSoundEffect.MILESTONE -> milestonePcm
        RetroSoundEffect.STAGE_CLEAR -> clearPcm
    }

    private fun playEffect(effect: RetroSoundEffect) {
        if (!enabled) return
        onSoundEvent?.invoke(effect)

        val pool = soundPool
        val sid = soundIds[effect]
        if (pool != null && sid != null && loadedSoundIds.contains(sid)) {
            try {
                val streamId = pool.play(sid, 1.0f, 1.0f, 1, 0, 1.0f)
                if (streamId != 0) return
            } catch (_: Throwable) {
                // Fall through to AudioTrack fallback
            }
        }
        playPcmStreamFallback(pcmFor(effect))
    }

    private fun playPcmStreamFallback(pcm: ShortArray) {
        if (!enabled || pcm.isEmpty()) return
        try {
            audioExecutor.execute {
                var track: AudioTrack? = null
                try {
                    val minBuf = AudioTrack.getMinBufferSize(
                        sampleRate,
                        AudioFormat.CHANNEL_OUT_MONO,
                        AudioFormat.ENCODING_PCM_16BIT
                    ).coerceAtLeast(4096)
                    // Pad trailing silence so AudioFlinger drains the full clip before stop()
                    val padded = ShortArray(pcm.size + (sampleRate / 12))
                    pcm.copyInto(padded)
                    val bufferBytes = maxOf(minBuf, minOf(padded.size * 2, minBuf * 2))

                    track = AudioTrack.Builder()
                        .setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_GAME)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                .build()
                        )
                        .setAudioFormat(
                            AudioFormat.Builder()
                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                .setSampleRate(sampleRate)
                                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                .build()
                        )
                        .setBufferSizeInBytes(bufferBytes)
                        .setTransferMode(AudioTrack.MODE_STREAM)
                        .build()

                    if (track.state == AudioTrack.STATE_INITIALIZED) {
                        track.play()
                        var written = 0
                        while (written < padded.size) {
                            val res = track.write(padded, written, padded.size - written)
                            if (res <= 0) break
                            written += res
                        }
                        Thread.sleep(90L)
                        track.stop()
                    }
                } catch (_: Throwable) {
                    // Ignore audio hardware/stub failures in muted, headless, or JVM test environments
                } finally {
                    try {
                        track?.release()
                    } catch (_: Throwable) {
                    }
                }
            }
        } catch (_: Throwable) {
            // Ignore rejected execution if engine is released
        }
    }

    private fun writeWavFile(file: File, pcm: ShortArray) {
        val dataBytes = pcm.size * 2
        val totalBytes = 44 + dataBytes
        val bytes = ByteArray(totalBytes)
        // "RIFF"
        bytes[0] = 'R'.code.toByte()
        bytes[1] = 'I'.code.toByte()
        bytes[2] = 'F'.code.toByte()
        bytes[3] = 'F'.code.toByte()
        writeIntLe(bytes, 4, 36 + dataBytes)
        // "WAVEfmt "
        bytes[8] = 'W'.code.toByte()
        bytes[9] = 'A'.code.toByte()
        bytes[10] = 'V'.code.toByte()
        bytes[11] = 'E'.code.toByte()
        bytes[12] = 'f'.code.toByte()
        bytes[13] = 'm'.code.toByte()
        bytes[14] = 't'.code.toByte()
        bytes[15] = ' '.code.toByte()
        writeIntLe(bytes, 16, 16) // PCM chunk size
        writeShortLe(bytes, 20, 1) // PCM format
        writeShortLe(bytes, 22, 1) // Mono
        writeIntLe(bytes, 24, sampleRate)
        writeIntLe(bytes, 28, sampleRate * 2)
        writeShortLe(bytes, 32, 2)
        writeShortLe(bytes, 34, 16)
        // "data"
        bytes[36] = 'd'.code.toByte()
        bytes[37] = 'a'.code.toByte()
        bytes[38] = 't'.code.toByte()
        bytes[39] = 'a'.code.toByte()
        writeIntLe(bytes, 40, dataBytes)
        var offset = 44
        for (sample in pcm) {
            val s = sample.toInt()
            bytes[offset++] = (s and 0xFF).toByte()
            bytes[offset++] = ((s ushr 8) and 0xFF).toByte()
        }
        FileOutputStream(file).use { it.write(bytes) }
    }

    private fun writeIntLe(buf: ByteArray, offset: Int, value: Int) {
        buf[offset] = (value and 0xFF).toByte()
        buf[offset + 1] = ((value ushr 8) and 0xFF).toByte()
        buf[offset + 2] = ((value ushr 16) and 0xFF).toByte()
        buf[offset + 3] = ((value ushr 24) and 0xFF).toByte()
    }

    private fun writeShortLe(buf: ByteArray, offset: Int, value: Int) {
        buf[offset] = (value and 0xFF).toByte()
        buf[offset + 1] = ((value ushr 8) and 0xFF).toByte()
    }

    // Crisp 8-bit rising spring jump (25% NES pulse + warm triangle body)
    private fun synthesizeJump(): ShortArray {
        val durationMs = 140
        val count = (sampleRate * durationMs) / 1000
        val out = DoubleArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val freq = if (t < 0.14) {
                220.0 + (350.0 - 220.0) * (t / 0.14)
            } else {
                val u = (t - 0.14) / 0.86
                350.0 * (920.0 / 350.0).pow(u.pow(0.82))
            }
            phase += freq / sampleRate
            val wave = pulseWave(phase, duty = 0.25) * 0.72 + triangleWave(phase) * 0.28
            val env = adsrEnvelope(i, count, attackMs = 3, releaseMs = 24) * (1.0 - t * 0.30)
            out[i] = wave * env * 0.68
        }
        return encodePcm(out)
    }

    // Tactile grounded footstep thud + soft filtered 8-bit dust puff
    private fun synthesizeLand(): ShortArray {
        val durationMs = 88
        val count = (sampleRate * durationMs) / 1000
        val out = DoubleArray(count)
        var phase = 0.0
        var lfsr = 0x7ACE
        var noiseLp = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val freq = 195.0 * (58.0 / 195.0).pow(t.pow(0.65))
            phase += freq / sampleRate
            val body = triangleWave(phase) * 0.85 + pulseWave(phase * 0.5, duty = 0.5) * 0.15

            lfsr = stepLfsr(lfsr)
            val rawNoise = if ((lfsr and 1) == 0) 1.0 else -1.0
            noiseLp += (rawNoise - noiseLp) * 0.20
            val puffEnv = if (t < 0.45) (1.0 - t / 0.45) else 0.0

            val bodyEnv = adsrEnvelope(i, count, attackMs = 2, releaseMs = 28) * (1.0 - t * 0.50)
            out[i] = (body * bodyEnv * 0.70) + (noiseLp * puffEnv * 0.28)
        }
        return encodePcm(out)
    }

    // Sharp metallic spike stab + 8-bit noise crunch + dissonant descending sting
    private fun synthesizeSpikeHit(): ShortArray {
        val durationMs = 260
        val count = (sampleRate * durationMs) / 1000
        val out = DoubleArray(count)
        var phaseA = 0.0
        var phaseB = 0.0
        var lfsr = 0x51F3
        for (i in 0 until count) {
            val t = i.toDouble() / count
            if (i % 3 == 0) lfsr = stepLfsr(lfsr)
            val noise = if ((lfsr and 1) == 0) 1.0 else -1.0

            val sample = if (t < 0.22) {
                val u = t / 0.22
                val stabFreq = 1620.0 * (580.0 / 1620.0).pow(u)
                phaseA += stabFreq / sampleRate
                val bite = pulseWave(phaseA, duty = 0.125)
                val crunchEnv = 1.0 - u * 0.45
                (bite * 0.65 + noise * 0.45) * crunchEnv
            } else {
                val u = (t - 0.22) / 0.78
                val f1 = 466.16 * (116.54 / 466.16).pow(u.pow(0.75))
                val f2 = 329.63 * (82.41 / 329.63).pow(u.pow(0.75))
                phaseA += f1 / sampleRate
                phaseB += f2 / sampleRate
                val sting = pulseWave(phaseA, duty = 0.25) * 0.55 + pulseWave(phaseB, duty = 0.5) * 0.35
                (sting + noise * (1.0 - u) * 0.22) * (1.0 - u * 0.80)
            }
            val env = adsrEnvelope(i, count, attackMs = 2, releaseMs = 30)
            out[i] = sample * env * 0.76
        }
        return encodePcm(out)
    }

    // Two-stage crumbling stone crackle + hollow downward fall rumble
    private fun synthesizeFloorCollapse(): ShortArray {
        val durationMs = 280
        val count = (sampleRate * durationMs) / 1000
        val out = DoubleArray(count)
        var phase = 0.0
        var subPhase = 0.0
        var lfsr = 0x3D91
        var gravelLp = 0.0

        for (i in 0 until count) {
            val t = i.toDouble() / count
            if (i % 4 == 0) lfsr = stepLfsr(lfsr)
            val rawNoise = if ((lfsr and 1) == 0) 1.0 else -1.0
            gravelLp += (rawNoise - gravelLp) * 0.32

            val sample = if (t < 0.38) {
                val crackPhase = (t / 0.38) * 3.0
                val localCrack = crackPhase - crackPhase.toInt()
                val crackEnv = if (localCrack < 0.65) (1.0 - localCrack / 0.65) else 0.12
                val clickFreq = 250.0 - crackPhase.toInt() * 35.0
                phase += clickFreq / sampleRate
                (pulseWave(phase, duty = 0.5) * 0.45 + gravelLp * 0.70) * crackEnv
            } else {
                val u = (t - 0.38) / 0.62
                val dropFreq = 195.0 * (48.0 / 195.0).pow(u.pow(0.85))
                phase += dropFreq / sampleRate
                subPhase += (dropFreq * 0.5) / sampleRate
                val rumble = triangleWave(phase) * 0.55 + pulseWave(subPhase, duty = 0.5) * 0.25
                (rumble + gravelLp * 0.42 * (1.0 - u * 0.5)) * (1.0 - u * 0.72)
            }
            val env = adsrEnvelope(i, count, attackMs = 2, releaseMs = 28)
            out[i] = sample * env * 0.74
        }
        return encodePcm(out)
    }

    // Sneaky trap snap / pop-up / door-shift boing
    private fun synthesizeTrapTrigger(): ShortArray {
        val durationMs = 115
        val count = (sampleRate * durationMs) / 1000
        val out = DoubleArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val freq = if (t < 0.42) {
                310.0 + (650.0 - 310.0) * (t / 0.42)
            } else {
                540.0 - (540.0 - 210.0) * ((t - 0.42) / 0.58)
            }
            phase += freq / sampleRate
            val env = adsrEnvelope(i, count, attackMs = 2, releaseMs = 18) * (1.0 - t * 0.35)
            out[i] = pulseWave(phase, duty = 0.25) * env * 0.64
        }
        return encodePcm(out)
    }

    // Dramatic NES defeat cascade (for saw, crusher, or abyss)
    private fun synthesizeDeath(): ShortArray {
        val notes = listOf(440.0 to 70, 392.0 to 70, 349.23 to 70, 196.0 to 145)
        val total = notes.sumOf { (sampleRate * it.second) / 1000 }
        val out = DoubleArray(total)
        var offset = 0
        var phase = 0.0
        notes.forEachIndexed { idx, (baseFreq, ms) ->
            val count = (sampleRate * ms) / 1000
            for (i in 0 until count) {
                val t = i.toDouble() / count
                val freq = if (idx == notes.lastIndex) {
                    baseFreq * (1.0 - t * 0.48) + sin(t * 28.0) * 8.0
                } else {
                    baseFreq
                }
                phase += freq / sampleRate
                val env = adsrEnvelope(i, count, attackMs = 2, releaseMs = 15) * (1.0 - t * 0.40)
                out[offset + i] = (pulseWave(phase, duty = 0.5) * 0.72 + triangleWave(phase * 0.5) * 0.28) * env * 0.74
            }
            offset += count
        }
        return encodePcm(out)
    }

    // Bright dual-note coin / milestone sparkle
    private fun synthesizeMilestone(): ShortArray {
        val notes = listOf(987.77 to 55, 1318.51 to 115)
        val total = notes.sumOf { (sampleRate * it.second) / 1000 }
        val out = DoubleArray(total)
        var offset = 0
        var phase = 0.0
        for ((freq, ms) in notes) {
            val count = (sampleRate * ms) / 1000
            for (i in 0 until count) {
                val t = i.toDouble() / count
                phase += freq / sampleRate
                val env = adsrEnvelope(i, count, attackMs = 2, releaseMs = 18) * (1.0 - t * 0.50)
                out[offset + i] = pulseWave(phase, duty = 0.25) * env * 0.62
            }
            offset += count
        }
        return encodePcm(out)
    }

    // Triumphant 2-voice chiptune victory fanfare
    private fun synthesizeStageClear(): ShortArray {
        val notes = listOf(
            523.25 to 85,
            659.25 to 85,
            783.99 to 85,
            1046.50 to 250
        )
        val total = notes.sumOf { (sampleRate * it.second) / 1000 }
        val out = DoubleArray(total)
        var offset = 0
        var leadPhase = 0.0
        var bassPhase = 0.0
        notes.forEachIndexed { idx, (freq, ms) ->
            val count = (sampleRate * ms) / 1000
            for (i in 0 until count) {
                val t = i.toDouble() / count
                val vib = if (idx == notes.lastIndex && t > 0.25) sin(t * 24.0) * 6.0 else 0.0
                leadPhase += (freq + vib) / sampleRate
                bassPhase += (freq * 0.5) / sampleRate
                val env = adsrEnvelope(i, count, attackMs = 3, releaseMs = 24) * (1.0 - t * 0.30)
                val mix = pulseWave(leadPhase, duty = 0.25) * 0.65 + triangleWave(bassPhase) * 0.35
                out[offset + i] = mix * env * 0.68
            }
            offset += count
        }
        return encodePcm(out)
    }

    private fun pulseWave(phase: Double, duty: Double): Double {
        val frac = phase - floor(phase)
        return if (frac < duty) 1.0 else -1.0
    }

    private fun triangleWave(phase: Double): Double {
        val frac = phase - floor(phase)
        return 1.0 - 4.0 * abs(frac - 0.5)
    }

    private fun stepLfsr(state: Int): Int {
        val bit = ((state ushr 0) xor (state ushr 1)) and 1
        return ((state ushr 1) or (bit shl 14)).coerceAtLeast(1)
    }

    private fun adsrEnvelope(index: Int, totalCount: Int, attackMs: Int, releaseMs: Int): Double {
        val attackSamples = ((sampleRate * attackMs) / 1000).coerceAtLeast(1)
        val releaseSamples = ((sampleRate * releaseMs) / 1000).coerceAtLeast(1)
        val attack = if (index < attackSamples) index.toDouble() / attackSamples else 1.0
        val remaining = totalCount - 1 - index
        val release = if (remaining < releaseSamples) remaining.toDouble() / releaseSamples else 1.0
        return minOf(attack, release).coerceIn(0.0, 1.0)
    }

    private fun encodePcm(samples: DoubleArray): ShortArray {
        val padSamples = (sampleRate * 18) / 1000 // 18ms trailing silence prevents WAV/HAL end pop
        val pcm = ShortArray(samples.size + padSamples)
        for (i in samples.indices) {
            val clamped = samples[i].coerceIn(-0.96, 0.96)
            pcm[i] = (clamped * Short.MAX_VALUE).toInt().toShort()
        }
        return pcm
    }
}
