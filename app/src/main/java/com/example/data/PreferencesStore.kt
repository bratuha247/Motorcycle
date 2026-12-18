package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.bikeRaceDataStore: DataStore<Preferences> by preferencesDataStore(name = "bike_race_prefs")

data class PlayerPreferences(
    val coins: Int = 1250,
    val gems: Int = 50,
    val xp: Int = 0,
    val equippedBikeId: Int = 1,
    val equippedOutfitId: String = "outfit_classic_red",
    val equippedHelmetId: String = "helmet_pro_red",
    val equippedColorId: String = "color_crimson",
    val equippedSkinId: String = "skin_standard",
    val musicEnabled: Boolean = true,
    val sfxEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val tiltControlsEnabled: Boolean = false,
    val language: String = "English",
    val dailyStreak: Int = 0,
    val lastDailyClaimEpochDay: Long = -1L,
    val totalFlips: Int = 0,
    val totalBackflips: Int = 0,
    val totalFrontflips: Int = 0,
    val totalWheelieMeters: Int = 0,
    val totalWins: Int = 0,
    val totalCrashes: Int = 0,
    val noCrashStreak: Int = 0,
    val totalCoinsCollected: Int = 0,
    val aiMusicPresetId: String = "preset_arcade_rock",
    val aiAnnouncerVoiceOn: Boolean = true,
    val seeded: Boolean = false
) {
    val playerLevel: Int get() = 1 + (xp / 250)
    val levelProgressFraction: Float get() = (xp % 250) / 250f
}

class PreferencesStore(private val context: Context) {

    private object Keys {
        val COINS = intPreferencesKey("coins")
        val GEMS = intPreferencesKey("gems")
        val XP = intPreferencesKey("xp")
        val EQUIPPED_BIKE_ID = intPreferencesKey("equipped_bike_id")
        val EQUIPPED_OUTFIT_ID = stringPreferencesKey("equipped_outfit_id")
        val EQUIPPED_HELMET_ID = stringPreferencesKey("equipped_helmet_id")
        val EQUIPPED_COLOR_ID = stringPreferencesKey("equipped_color_id")
        val EQUIPPED_SKIN_ID = stringPreferencesKey("equipped_skin_id")
        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val SFX_ENABLED = booleanPreferencesKey("sfx_enabled")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val TILT_CONTROLS_ENABLED = booleanPreferencesKey("tilt_controls_enabled")
        val LANGUAGE = stringPreferencesKey("language")
        val DAILY_STREAK = intPreferencesKey("daily_streak")
        val LAST_DAILY_CLAIM_DAY = longPreferencesKey("last_daily_claim_day")
        val TOTAL_FLIPS = intPreferencesKey("total_flips")
        val TOTAL_BACKFLIPS = intPreferencesKey("total_backflips")
        val TOTAL_FRONTFLIPS = intPreferencesKey("total_frontflips")
        val TOTAL_WHEELIE_METERS = intPreferencesKey("total_wheelie_meters")
        val TOTAL_WINS = intPreferencesKey("total_wins")
        val TOTAL_CRASHES = intPreferencesKey("total_crashes")
        val NO_CRASH_STREAK = intPreferencesKey("no_crash_streak")
        val TOTAL_COINS_COLLECTED = intPreferencesKey("total_coins_collected")
        val AI_MUSIC_PRESET = stringPreferencesKey("ai_music_preset")
        val AI_ANNOUNCER_VOICE_ON = booleanPreferencesKey("ai_announcer_voice_on")
        val SEEDED = booleanPreferencesKey("seeded")
    }

    val preferencesFlow: Flow<PlayerPreferences> = context.bikeRaceDataStore.data.map { prefs ->
        PlayerPreferences(
            coins = prefs[Keys.COINS] ?: 1250,
            gems = prefs[Keys.GEMS] ?: 50,
            xp = prefs[Keys.XP] ?: 0,
            equippedBikeId = prefs[Keys.EQUIPPED_BIKE_ID] ?: 1,
            equippedOutfitId = prefs[Keys.EQUIPPED_OUTFIT_ID] ?: "outfit_classic_red",
            equippedHelmetId = prefs[Keys.EQUIPPED_HELMET_ID] ?: "helmet_pro_red",
            equippedColorId = prefs[Keys.EQUIPPED_COLOR_ID] ?: "color_crimson",
            equippedSkinId = prefs[Keys.EQUIPPED_SKIN_ID] ?: "skin_standard",
            musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
            sfxEnabled = prefs[Keys.SFX_ENABLED] ?: true,
            vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
            tiltControlsEnabled = prefs[Keys.TILT_CONTROLS_ENABLED] ?: false,
            language = prefs[Keys.LANGUAGE] ?: "English",
            dailyStreak = prefs[Keys.DAILY_STREAK] ?: 0,
            lastDailyClaimEpochDay = prefs[Keys.LAST_DAILY_CLAIM_DAY] ?: -1L,
            totalFlips = prefs[Keys.TOTAL_FLIPS] ?: 0,
            totalBackflips = prefs[Keys.TOTAL_BACKFLIPS] ?: 0,
            totalFrontflips = prefs[Keys.TOTAL_FRONTFLIPS] ?: 0,
            totalWheelieMeters = prefs[Keys.TOTAL_WHEELIE_METERS] ?: 0,
            totalWins = prefs[Keys.TOTAL_WINS] ?: 0,
            totalCrashes = prefs[Keys.TOTAL_CRASHES] ?: 0,
            noCrashStreak = prefs[Keys.NO_CRASH_STREAK] ?: 0,
            totalCoinsCollected = prefs[Keys.TOTAL_COINS_COLLECTED] ?: 0,
            aiMusicPresetId = prefs[Keys.AI_MUSIC_PRESET] ?: "preset_arcade_rock",
            aiAnnouncerVoiceOn = prefs[Keys.AI_ANNOUNCER_VOICE_ON] ?: true,
            seeded = prefs[Keys.SEEDED] ?: false
        )
    }

    suspend fun update(transform: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        context.bikeRaceDataStore.edit(transform)
    }

    suspend fun setSeeded(value: Boolean) {
        context.bikeRaceDataStore.edit { it[Keys.SEEDED] = value }
    }

    suspend fun addCurrencies(deltaCoins: Int, deltaGems: Int = 0, deltaXp: Int = 0) {
        context.bikeRaceDataStore.edit { prefs ->
            val currentCoins = prefs[Keys.COINS] ?: 1250
            val currentGems = prefs[Keys.GEMS] ?: 50
            val currentXp = prefs[Keys.XP] ?: 0
            prefs[Keys.COINS] = (currentCoins + deltaCoins).coerceAtLeast(0)
            prefs[Keys.GEMS] = (currentGems + deltaGems).coerceAtLeast(0)
            prefs[Keys.XP] = (currentXp + deltaXp).coerceAtLeast(0)
        }
    }

    suspend fun equipBike(bikeId: Int) {
        context.bikeRaceDataStore.edit { it[Keys.EQUIPPED_BIKE_ID] = bikeId }
    }

    suspend fun equipOutfit(id: String) {
        context.bikeRaceDataStore.edit { it[Keys.EQUIPPED_OUTFIT_ID] = id }
    }

    suspend fun equipHelmet(id: String) {
        context.bikeRaceDataStore.edit { it[Keys.EQUIPPED_HELMET_ID] = id }
    }

    suspend fun equipColor(id: String) {
        context.bikeRaceDataStore.edit { it[Keys.EQUIPPED_COLOR_ID] = id }
    }

    suspend fun equipSkin(id: String) {
        context.bikeRaceDataStore.edit { it[Keys.EQUIPPED_SKIN_ID] = id }
    }

    suspend fun setMusicEnabled(enabled: Boolean) {
        context.bikeRaceDataStore.edit { it[Keys.MUSIC_ENABLED] = enabled }
    }

    suspend fun setSfxEnabled(enabled: Boolean) {
        context.bikeRaceDataStore.edit { it[Keys.SFX_ENABLED] = enabled }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.bikeRaceDataStore.edit { it[Keys.VIBRATION_ENABLED] = enabled }
    }

    suspend fun setTiltEnabled(enabled: Boolean) {
        context.bikeRaceDataStore.edit { it[Keys.TILT_CONTROLS_ENABLED] = enabled }
    }

    suspend fun setLanguage(language: String) {
        context.bikeRaceDataStore.edit { it[Keys.LANGUAGE] = language }
    }

    suspend fun setAiMusicPreset(presetId: String) {
        context.bikeRaceDataStore.edit { it[Keys.AI_MUSIC_PRESET] = presetId }
    }

    suspend fun setAiAnnouncerVoice(enabled: Boolean) {
        context.bikeRaceDataStore.edit { it[Keys.AI_ANNOUNCER_VOICE_ON] = enabled }
    }

    suspend fun recordDailyClaim(newStreak: Int, epochDay: Long, coinsEarned: Int, gemsEarned: Int) {
        context.bikeRaceDataStore.edit { prefs ->
            prefs[Keys.DAILY_STREAK] = newStreak
            prefs[Keys.LAST_DAILY_CLAIM_DAY] = epochDay
            prefs[Keys.COINS] = (prefs[Keys.COINS] ?: 1250) + coinsEarned
            prefs[Keys.GEMS] = (prefs[Keys.GEMS] ?: 50) + gemsEarned
        }
    }

    suspend fun recordRaceOutcome(
        won: Boolean,
        crashedThisRun: Boolean,
        coinsPickedInTrack: Int,
        backflips: Int,
        frontflips: Int,
        wheelieMeters: Int,
        rewardCoins: Int,
        rewardXp: Int
    ) {
        context.bikeRaceDataStore.edit { prefs ->
            prefs[Keys.COINS] = (prefs[Keys.COINS] ?: 1250) + rewardCoins
            prefs[Keys.XP] = (prefs[Keys.XP] ?: 0) + rewardXp
            prefs[Keys.TOTAL_COINS_COLLECTED] = (prefs[Keys.TOTAL_COINS_COLLECTED] ?: 0) + coinsPickedInTrack
            prefs[Keys.TOTAL_BACKFLIPS] = (prefs[Keys.TOTAL_BACKFLIPS] ?: 0) + backflips
            prefs[Keys.TOTAL_FRONTFLIPS] = (prefs[Keys.TOTAL_FRONTFLIPS] ?: 0) + frontflips
            prefs[Keys.TOTAL_FLIPS] = (prefs[Keys.TOTAL_FLIPS] ?: 0) + backflips + frontflips
            prefs[Keys.TOTAL_WHEELIE_METERS] = (prefs[Keys.TOTAL_WHEELIE_METERS] ?: 0) + wheelieMeters
            if (won) {
                prefs[Keys.TOTAL_WINS] = (prefs[Keys.TOTAL_WINS] ?: 0) + 1
                if (!crashedThisRun) {
                    prefs[Keys.NO_CRASH_STREAK] = (prefs[Keys.NO_CRASH_STREAK] ?: 0) + 1
                } else {
                    prefs[Keys.NO_CRASH_STREAK] = 0
                }
            } else {
                prefs[Keys.TOTAL_CRASHES] = (prefs[Keys.TOTAL_CRASHES] ?: 0) + 1
                prefs[Keys.NO_CRASH_STREAK] = 0
            }
        }
    }

    suspend fun resetAll() {
        context.bikeRaceDataStore.edit { it.clear() }
    }
}
