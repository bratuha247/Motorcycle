package com.example.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

data class SynthMusicPreset(
    val id: String,
    val title: String,
    val mood: String,
    val bpm: Int
)

data class AnnouncerSample(
    val id: String,
    val label: String,
    val script: String
)

interface AiAudioRepository {
    val isCloudFirebaseConnected: Boolean
    fun getMusicPresets(): List<SynthMusicPreset>
    fun getAnnouncerSamples(): List<AnnouncerSample>
    fun previewAnnouncerLine(line: String, pitch: Float = 1.05f, rate: Float = 1.08f)
    fun shutdown()
}

/**
 * Local fallback implementation used when Firebase AI Logic is not enabled.
 * Uses Android's on-device TextToSpeech for sample announcer previews and offline synth presets,
 * while surfacing clearly in UI that cloud Gemini TTS & music generation require Firebase.
 */
class OfflineSampleAiAudioRepository(context: Context) : AiAudioRepository {

    override val isCloudFirebaseConnected: Boolean = false

    private var tts: TextToSpeech? = null
    private var ttsReady = false

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
                ttsReady = true
            }
        }
    }

    override fun getMusicPresets(): List<SynthMusicPreset> = listOf(
        SynthMusicPreset("preset_arcade_rock", "Arcade Nitro (Sample)", "Upbeat racing synth", 180),
        SynthMusicPreset("preset_desert_groove", "Canyon Drift (Sample)", "Warm desert bass groove", 170),
        SynthMusicPreset("preset_alpine_synth", "Glacier Rush (Sample)", "Crisp alpine arpeggio", 175),
        SynthMusicPreset("preset_industrial_bass", "Foundry Drive (Sample)", "Heavy factory pulse", 185),
        SynthMusicPreset("preset_volcano_metal", "Magma Fury (Sample)", "Intense volcano riff", 190)
    )

    override fun getAnnouncerSamples(): List<AnnouncerSample> = listOf(
        AnnouncerSample("start", "Race Start Hype", "Engines ready! Three, two, one, full throttle!"),
        AnnouncerSample("flip", "Stunt Backflip Callout", "Incredible backflip! Pure aerial precision!"),
        AnnouncerSample("revive", "Checkpoint Revive", "Back in the saddle! Push for the checkered flag!"),
        AnnouncerSample("victory", "Finish Line Victory", "Checkered flag! What a championship ride!")
    )

    override fun previewAnnouncerLine(line: String, pitch: Float, rate: Float) {
        if (!ttsReady) return
        tts?.setPitch(pitch)
        tts?.setSpeechRate(rate)
        tts?.speak(line, TextToSpeech.QUEUE_FLUSH, null, "announcer_${System.currentTimeMillis()}")
    }

    override fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
