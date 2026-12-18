package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class GameAudioEngine(private val context: Context) {

    private val sampleRate = 22050
    private val soundPool: SoundPool
    private var sfxCoin = 0
    private var sfxJump = 0
    private var sfxLanding = 0
    private var sfxCrash = 0
    private var sfxCheckpoint = 0
    private var sfxVictory = 0
    private var sfxBrake = 0
    private var sfxClick = 0
    private var sfxBeep = 0
    private var sfxGo = 0

    @Volatile var musicEnabled: Boolean = true
        set(value) {
            field = value
            if (!value) stopMusic() else startMusic(isRacingMusic)
        }
    @Volatile var sfxEnabled: Boolean = true
    @Volatile var vibrationEnabled: Boolean = true
    @Volatile var currentMusicPresetId: String = "preset_arcade_rock"

    @Volatile private var engineRunning = false
    @Volatile private var targetRpmNorm = 0.15f
    @Volatile private var engineThrottleActive = false
    @Volatile private var engineActiveInScene = false
    private var engineThread: Thread? = null

    @Volatile private var musicRunning = false
    @Volatile private var isRacingMusic = false
    private var musicThread: Thread? = null

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    init {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        soundPool = SoundPool.Builder()
            .setMaxStreams(10)
            .setAudioAttributes(attrs)
            .build()

        synthesizeAllSfx()
    }

    private fun synthesizeAllSfx() {
        sfxCoin = loadPcmAsSfx("coin.wav", generateCoinSamples())
        sfxJump = loadPcmAsSfx("jump.wav", generateSweepSamples(210f, 540f, 0.20f, 0.55f))
        sfxLanding = loadPcmAsSfx("land.wav", generateThudSamples(135f, 0.18f, 0.65f))
        sfxCrash = loadPcmAsSfx("crash.wav", generateCrashSamples())
        sfxCheckpoint = loadPcmAsSfx("checkpoint.wav", generateArpSamples(floatArrayOf(523.25f, 659.25f, 783.99f, 1046.5f), 0.08f))
        sfxVictory = loadPcmAsSfx("victory.wav", generateArpSamples(floatArrayOf(523.25f, 659.25f, 783.99f, 1046.5f, 1318.5f), 0.11f))
        sfxBrake = loadPcmAsSfx("brake.wav", generateSkidSamples())
        sfxClick = loadPcmAsSfx("click.wav", generateSweepSamples(680f, 440f, 0.06f, 0.35f))
        sfxBeep = loadPcmAsSfx("beep.wav", generateSweepSamples(440f, 440f, 0.13f, 0.45f))
        sfxGo = loadPcmAsSfx("go.wav", generateSweepSamples(880f, 1046f, 0.24f, 0.55f))
    }

    private fun loadPcmAsSfx(name: String, samples: ShortArray): Int {
        val file = File(context.cacheDir, "sfx_$name")
        writeWavFile(file, samples, sampleRate)
        return soundPool.load(file.absolutePath, 1)
    }

    fun startEngineLoop() {
        engineActiveInScene = true
        if (engineRunning) return
        engineRunning = true
        engineThread = thread(start = true, name = "BikeEngineAudio") {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(1024)

            val track = AudioTrack.Builder()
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
                .setBufferSizeInBytes(minBuf)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            val chunk = ShortArray(512)
            var phase = 0f
            var currentRpm = 0.15f
            try {
                track.play()
                while (engineRunning) {
                    val goal = if (engineActiveInScene && sfxEnabled) targetRpmNorm else 0f
                    currentRpm += (targetRpmNorm - currentRpm) * 0.14f
                    val baseFreq = 42f + currentRpm * 135f
                    val amp = if (engineActiveInScene && sfxEnabled) {
                        if (engineThrottleActive) 0.24f else 0.11f
                    } else 0f

                    for (i in chunk.indices) {
                        phase += baseFreq / sampleRate
                        if (phase >= 1f) phase -= 1f
                        // Warm 2-stroke dirt bike harmonic pulse + sub rumble
                        val harmonic1 = sin(phase * 2.0 * PI)
                        val harmonic2 = 0.55 * sin(phase * 4.0 * PI)
                        val harmonic3 = 0.25 * sin(phase * 6.0 * PI)
                        val raw = ((harmonic1 + harmonic2 + harmonic3) / 1.8) * amp
                        chunk[i] = (raw * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
                    }
                    track.write(chunk, 0, chunk.size)
                }
            } catch (_: Exception) {
            } finally {
                try {
                    track.stop()
                    track.release()
                } catch (_: Exception) {
                }
            }
        }
    }

    fun updateEngineTelemetry(speedNorm: Float, throttleActive: Boolean, activeInRace: Boolean) {
        engineActiveInScene = activeInRace
        engineThrottleActive = throttleActive
        targetRpmNorm = (speedNorm.coerceIn(0f, 1f) * 0.8f + if (throttleActive) 0.25f else 0.08f).coerceIn(0.1f, 1.0f)
    }

    fun stopEngineLoop() {
        engineActiveInScene = false
        engineRunning = false
        engineThread = null
    }

    fun startMusic(racing: Boolean) {
        isRacingMusic = racing
        if (!musicEnabled) return
        if (musicRunning) return
        musicRunning = true
        musicThread = thread(start = true, name = "BikeMusicSynth") {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(2048)

            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBuf)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            val stepSamples = sampleRate / 6 // ~180 BPM eighth-note grid
            val buffer = ShortArray(stepSamples)
            var stepIndex = 0
            try {
                track.play()
                while (musicRunning && musicEnabled) {
                    val notes = notesForPreset(currentMusicPresetId, isRacingMusic)
                    val bass = bassForPreset(currentMusicPresetId)
                    val leadFreq = notes[stepIndex % notes.size]
                    val bassFreq = bass[(stepIndex / 2) % bass.size]
                    val vol = if (isRacingMusic) 0.10f else 0.12f

                    for (i in buffer.indices) {
                        val t = i.toFloat() / sampleRate
                        val env = exp(-t * 9.5f)
                        val lead = sin(2.0 * PI * leadFreq * t) * 0.55 * env
                        val sub = sin(2.0 * PI * bassFreq * t) * 0.45 * exp(-t * 4.5f)
                        buffer[i] = ((lead + sub) * vol * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
                    }
                    track.write(buffer, 0, buffer.size)
                    stepIndex++
                }
            } catch (_: Exception) {
            } finally {
                try {
                    track.stop()
                    track.release()
                } catch (_: Exception) {
                }
            }
        }
    }

    fun stopMusic() {
        musicRunning = false
        musicThread = null
    }

    fun playCoin() = playSfx(sfxCoin, 0.85f)
    fun playJump() = playSfx(sfxJump, 0.65f)
    fun playLanding(intensity: Float = 1f) {
        playSfx(sfxLanding, intensity.coerceIn(0.3f, 1.0f))
        vibrate(28L)
    }
    fun playCrash() {
        playSfx(sfxCrash, 0.95f)
        vibrate(140L)
    }
    fun playCheckpoint() = playSfx(sfxCheckpoint, 0.8f)
    fun playVictory() {
        playSfx(sfxVictory, 0.9f)
        vibrate(70L)
    }
    fun playBrake() = playSfx(sfxBrake, 0.35f)
    fun playClick() = playSfx(sfxClick, 0.6f)
    fun playCountdown(isGo: Boolean) = playSfx(if (isGo) sfxGo else sfxBeep, 0.85f)

    private fun playSfx(soundId: Int, volume: Float) {
        if (!sfxEnabled || soundId == 0) return
        soundPool.play(soundId, volume, volume, 1, 0, 1.0f)
    }

    private fun vibrate(ms: Long) {
        if (!vibrationEnabled) return
        try {
            vibrator?.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
        } catch (_: Exception) {
        }
    }

    fun release() {
        stopEngineLoop()
        stopMusic()
        soundPool.release()
    }

    private fun notesForPreset(presetId: String, racing: Boolean): FloatArray {
        return when (presetId) {
            "preset_desert_groove" -> floatArrayOf(293.66f, 349.23f, 440f, 392f, 293.66f, 440f, 523.25f, 440f)
            "preset_alpine_synth" -> floatArrayOf(329.63f, 392f, 493.88f, 659.25f, 493.88f, 392f, 587.33f, 493.88f)
            "preset_industrial_bass" -> floatArrayOf(196f, 220f, 261.63f, 196f, 311.13f, 293.66f, 261.63f, 220f)
            "preset_volcano_metal" -> floatArrayOf(220f, 233.08f, 329.63f, 220f, 349.23f, 329.63f, 293.66f, 261.63f)
            else -> if (racing) {
                floatArrayOf(261.63f, 329.63f, 392f, 523.25f, 392f, 440f, 523.25f, 587.33f)
            } else {
                floatArrayOf(261.63f, 329.63f, 392f, 329.63f, 293.66f, 349.23f, 440f, 392f)
            }
        }
    }

    private fun bassForPreset(presetId: String): FloatArray {
        return when (presetId) {
            "preset_desert_groove" -> floatArrayOf(146.83f, 146.83f, 110f, 130.81f)
            "preset_alpine_synth" -> floatArrayOf(164.81f, 130.81f, 146.83f, 123.47f)
            "preset_industrial_bass" -> floatArrayOf(98f, 98f, 116.54f, 130.81f)
            "preset_volcano_metal" -> floatArrayOf(110f, 116.54f, 110f, 146.83f)
            else -> floatArrayOf(130.81f, 130.81f, 146.83f, 196f)
        }
    }

    private fun generateCoinSamples(): ShortArray {
        val len = (sampleRate * 0.22f).toInt()
        return ShortArray(len) { i ->
            val t = i.toFloat() / sampleRate
            val freq = if (t < 0.08f) 987.77f else 1318.51f
            val env = exp(-t * 12f)
            (sin(2.0 * PI * freq * t) * env * 0.65 * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private fun generateSweepSamples(f0: Float, f1: Float, dur: Float, vol: Float): ShortArray {
        val len = (sampleRate * dur).toInt()
        var phase = 0.0
        return ShortArray(len) { i ->
            val progress = i.toFloat() / len
            val freq = f0 + (f1 - f0) * progress
            phase += freq / sampleRate
            val env = (1f - progress)
            (sin(phase * 2.0 * PI) * env * vol * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private fun generateThudSamples(freq: Float, dur: Float, vol: Float): ShortArray {
        val len = (sampleRate * dur).toInt()
        return ShortArray(len) { i ->
            val t = i.toFloat() / sampleRate
            val env = exp(-t * 22f)
            val noise = ((i * 1103515245 + 12345) and 0x7fff) / 32768.0 - 0.5
            ((sin(2.0 * PI * freq * exp(-t * 6f) * t) * 0.7 + noise * 0.3) * env * vol * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private fun generateCrashSamples(): ShortArray {
        val len = (sampleRate * 0.42f).toInt()
        var seed = 42
        return ShortArray(len) { i ->
            val t = i.toFloat() / sampleRate
            seed = (seed * 1664525 + 1013904223)
            val noise = ((seed shr 16) and 0x7fff) / 16384.0 - 1.0
            val boom = sin(2.0 * PI * 75f * exp(-t * 4f) * t)
            val env = exp(-t * 7.5f)
            ((noise * 0.65 + boom * 0.35) * env * 0.75 * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
        }
    }

    private fun generateSkidSamples(): ShortArray {
        val len = (sampleRate * 0.14f).toInt()
        var seed = 99
        return ShortArray(len) { i ->
            val t = i.toFloat() / sampleRate
            seed = (seed * 1664525 + 1013904223)
            val noise = ((seed shr 16) and 0x7fff) / 16384.0 - 1.0
            (noise * exp(-t * 10f) * 0.4 * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private fun generateArpSamples(freqs: FloatArray, stepSec: Float): ShortArray {
        val stepLen = (sampleRate * stepSec).toInt()
        val out = ShortArray(stepLen * freqs.size)
        freqs.forEachIndexed { idx, freq ->
            for (i in 0 until stepLen) {
                val t = i.toFloat() / sampleRate
                val env = exp(-t * 11f)
                out[idx * stepLen + i] = (sin(2.0 * PI * freq * t) * env * 0.55 * Short.MAX_VALUE).toInt().toShort()
            }
        }
        return out
    }

    private fun writeWavFile(file: File, samples: ShortArray, sampleRate: Int) {
        val dataSize = samples.size * 2
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray())
            putInt(36 + dataSize)
            put("WAVE".toByteArray())
            put("fmt ".toByteArray())
            putInt(16)
            putShort(1)
            putShort(1)
            putInt(sampleRate)
            putInt(sampleRate * 2)
            putShort(2)
            putShort(16)
            put("data".toByteArray())
            putInt(dataSize)
        }.array()

        val pcmBytes = ByteBuffer.allocate(dataSize).order(ByteOrder.LITTLE_ENDIAN).apply {
            samples.forEach { putShort(it) }
        }.array()

        FileOutputStream(file).use { out ->
            out.write(header)
            out.write(pcmBytes)
        }
    }
}
