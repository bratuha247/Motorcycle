package com.example.ui

import android.app.Activity
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ads.AdConfig
import com.example.ads.AdManager
import com.example.audio.AiAudioRepository
import com.example.audio.AnnouncerSample
import com.example.audio.GameAudioEngine
import com.example.audio.OfflineSampleAiAudioRepository
import com.example.audio.SynthMusicPreset
import com.example.data.AchievementProgressEntity
import com.example.data.BikeProgressEntity
import com.example.data.GameDatabase
import com.example.data.GameRepository
import com.example.data.LevelRecordEntity
import com.example.data.OwnedItemEntity
import com.example.data.PlayerPreferences
import com.example.data.PreferencesStore
import com.example.game.BikeRaceGdxGame
import com.example.game.GameEngineHolder
import com.example.game.RaceEventListener
import com.example.game.VisualLoadoutConfig
import com.example.model.GameCatalog
import com.example.model.GameMode
import com.example.model.RaceHudSnapshot
import com.example.model.ShopCategory
import com.example.model.ShopItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

enum class AppScreen {
    MAIN_MENU,
    WORLDS,
    LEVEL_SELECT,
    GARAGE,
    SHOP,
    ACHIEVEMENTS,
    DAILY_REWARDS,
    SETTINGS,
    AI_AUDIO_STUDIO,
    GAMEPLAY
}

class MainViewModel(application: Application) : AndroidViewModel(application), RaceEventListener {

    private val db = GameDatabase.getInstance(application)
    private val prefsStore = PreferencesStore(application)
    private val repository = GameRepository(db.gameDao(), prefsStore)
    val audioEngine = GameAudioEngine(application)
    val adManager = AdManager(application)
    val aiAudioRepo: AiAudioRepository = OfflineSampleAiAudioRepository(application)

    private val _currentScreen = MutableStateFlow(AppScreen.MAIN_MENU)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _selectedWorldId = MutableStateFlow(1)
    val selectedWorldId: StateFlow<Int> = _selectedWorldId.asStateFlow()

    private val _garageBikeId = MutableStateFlow(1)
    val garageBikeId: StateFlow<Int> = _garageBikeId.asStateFlow()

    private val _shopCategory = MutableStateFlow(ShopCategory.MOTORCYCLES)
    val shopCategory: StateFlow<ShopCategory> = _shopCategory.asStateFlow()

    private val _hudSnapshot = MutableStateFlow(RaceHudSnapshot())
    val hudSnapshot: StateFlow<RaceHudSnapshot> = _hudSnapshot.asStateFlow()

    private val _bannerMessage = MutableStateFlow<String?>(null)
    val bannerMessage: StateFlow<String?> = _bannerMessage.asStateFlow()

    private val _doubleRewardClaimed = MutableStateFlow(false)
    val doubleRewardClaimed: StateFlow<Boolean> = _doubleRewardClaimed.asStateFlow()

    private var crashedInCurrentLevel = false

    val playerPrefs: StateFlow<PlayerPreferences> = repository.playerPrefs.stateIn(
        viewModelScope, SharingStarted.Eagerly, PlayerPreferences()
    )
    val levels: StateFlow<List<LevelRecordEntity>> = repository.allLevels.stateIn(
        viewModelScope, SharingStarted.Eagerly, emptyList()
    )
    val bikes: StateFlow<List<BikeProgressEntity>> = repository.allBikes.stateIn(
        viewModelScope, SharingStarted.Eagerly, emptyList()
    )
    val ownedItems: StateFlow<List<OwnedItemEntity>> = repository.ownedItems.stateIn(
        viewModelScope, SharingStarted.Eagerly, emptyList()
    )
    val achievements: StateFlow<List<AchievementProgressEntity>> = repository.achievements.stateIn(
        viewModelScope, SharingStarted.Eagerly, emptyList()
    )

    val gdxGame: BikeRaceGdxGame = BikeRaceGdxGame(application, audioEngine, this).also {
        GameEngineHolder.gdxGame = it
    }

    init {
        adManager.initialize()
        viewModelScope.launch {
            repository.ensureSeeded()
        }
        viewModelScope.launch {
            combine(playerPrefs, bikes, _garageBikeId, _currentScreen) { prefs, bikeList, previewId, screen ->
                audioEngine.musicEnabled = prefs.musicEnabled
                audioEngine.sfxEnabled = prefs.sfxEnabled
                audioEngine.vibrationEnabled = prefs.vibrationEnabled
                audioEngine.currentMusicPresetId = prefs.aiMusicPresetId
                gdxGame.tiltEnabled = prefs.tiltControlsEnabled

                val targetBikeId = if (screen == AppScreen.GARAGE) previewId else prefs.equippedBikeId
                val spec = GameCatalog.bikeById(targetBikeId)
                val bikeProg = bikeList.firstOrNull { it.bikeId == targetBikeId }
                val colorItem = GameCatalog.colors.firstOrNull { it.id == prefs.equippedColorId }
                val outfitItem = GameCatalog.outfits.firstOrNull { it.id == prefs.equippedOutfitId }
                val helmetItem = GameCatalog.helmets.firstOrNull { it.id == prefs.equippedHelmetId }

                val useSpecColors = prefs.equippedColorId == "color_crimson" && spec.id > 1
                VisualLoadoutConfig(
                    bikeSpec = spec,
                    bikeProgress = bikeProg,
                    bikePrimaryColor = if (useSpecColors) spec.defaultPrimaryHex else (colorItem?.primaryColorHex ?: spec.defaultPrimaryHex),
                    bikeAccentColor = if (useSpecColors) spec.defaultAccentHex else (colorItem?.secondaryColorHex ?: spec.defaultAccentHex),
                    skinId = prefs.equippedSkinId,
                    outfitPrimaryColor = outfitItem?.primaryColorHex ?: 0xFFE53935.toInt(),
                    outfitSecondaryColor = outfitItem?.secondaryColorHex ?: 0xFF1E293B.toInt(),
                    helmetPrimaryColor = helmetItem?.primaryColorHex ?: 0xFFD32F2F.toInt(),
                    helmetVisorColor = helmetItem?.secondaryColorHex ?: 0xFF111827.toInt()
                )
            }.collect { cfg ->
                gdxGame.updateVisualLoadout(cfg)
            }
        }
    }

    fun navigateTo(screen: AppScreen) {
        audioEngine.playClick()
        _currentScreen.value = screen
        when (screen) {
            AppScreen.GARAGE -> {
                _garageBikeId.value = playerPrefs.value.equippedBikeId
                gdxGame.showGarageShowcase()
            }
            AppScreen.MAIN_MENU -> gdxGame.showMenuShowcase()
            else -> Unit
        }
    }

    fun openWorldLevels(worldId: Int) {
        audioEngine.playClick()
        _selectedWorldId.value = worldId
        _currentScreen.value = AppScreen.LEVEL_SELECT
    }

    fun startQuickPlay() {
        val nextLevel = levels.value.lastOrNull { it.unlocked }?.levelId ?: 1
        startLevel(nextLevel)
    }

    fun startLevel(levelId: Int) {
        audioEngine.playClick()
        crashedInCurrentLevel = false
        _doubleRewardClaimed.value = false
        _currentScreen.value = AppScreen.GAMEPLAY
        gdxGame.startLevel(levelId)
    }

    fun restartCurrentLevel() {
        val id = _hudSnapshot.value.levelId.coerceIn(1, 100)
        startLevel(id)
    }

    fun nextLevelAfterVictory(activity: Activity?) {
        val nextId = (_hudSnapshot.value.levelId + 1).coerceAtMost(100)
        adManager.maybeShowInterstitialAfterLevel(activity) {
            val nextRecord = levels.value.firstOrNull { it.levelId == nextId }
            if (nextRecord?.unlocked == true) {
                startLevel(nextId)
            } else {
                navigateTo(AppScreen.WORLDS)
            }
        }
    }

    fun returnHomeFromRace() {
        audioEngine.playClick()
        navigateTo(AppScreen.MAIN_MENU)
    }

    fun selectGarageBike(bikeId: Int) {
        audioEngine.playClick()
        _garageBikeId.value = bikeId
    }

    fun buyOrEquipGarageBike(bikeId: Int) {
        viewModelScope.launch {
            val ok = repository.buyOrEquipBike(bikeId)
            if (ok) {
                audioEngine.playCheckpoint()
                showBanner("Motorcycle ready!")
            } else {
                showBanner("Not enough coins!")
            }
        }
    }

    fun upgradeGarageStat(bikeId: Int, statKey: String) {
        viewModelScope.launch {
            val ok = repository.upgradeBikeStat(bikeId, statKey)
            if (ok) {
                audioEngine.playCheckpoint()
            } else {
                showBanner("Need more coins to upgrade!")
            }
        }
    }

    fun setShopCategory(category: ShopCategory) {
        audioEngine.playClick()
        _shopCategory.value = category
    }

    fun buyOrEquipShopItem(item: ShopItem) {
        viewModelScope.launch {
            val ok = repository.buyOrEquipShopItem(item)
            if (ok) {
                audioEngine.playCoin()
                showBanner("${item.name} equipped!")
            } else {
                showBanner(if (item.category == ShopCategory.COINS) "Not enough Gems!" else "Not enough Coins!")
            }
        }
    }

    fun watchShopAdForCoins(activity: Activity?) {
        adManager.showRewardedAd(
            activity = activity,
            adUnitId = AdConfig.REWARDED_SHOP_COINS_AD_UNIT_ID,
            onRewardEarned = {
                viewModelScope.launch {
                    repository.grantAdBonusCoins(250)
                    audioEngine.playCoin()
                    showBanner("+250 Free Coins earned!")
                }
            },
            onUnavailable = {
                showBanner("No video ad available right now. Try again later.")
            }
        )
    }

    fun watchAdToRevive(activity: Activity?) {
        if (_hudSnapshot.value.reviveUsedInRun) {
            showBanner("Only 1 ad revive is allowed per level run.")
            return
        }
        adManager.showRewardedAd(
            activity = activity,
            adUnitId = AdConfig.REWARDED_REVIVE_AD_UNIT_ID,
            onRewardEarned = {
                gdxGame.triggerAdMobRevive()
            },
            onUnavailable = {
                showBanner("No video ad available right now. You can restart immediately.")
            }
        )
    }

    fun watchAdForDoubleReward(activity: Activity?) {
        if (_doubleRewardClaimed.value) return
        val bonus = _hudSnapshot.value.rewardCoinsEarned
        if (bonus <= 0) return
        adManager.showRewardedAd(
            activity = activity,
            adUnitId = AdConfig.REWARDED_DOUBLE_REWARD_AD_UNIT_ID,
            onRewardEarned = {
                _doubleRewardClaimed.value = true
                viewModelScope.launch {
                    repository.grantAdBonusCoins(bonus)
                    audioEngine.playVictory()
                    showBanner("Doubled! +$bonus bonus coins!")
                }
            },
            onUnavailable = {
                showBanner("No video ad available right now.")
            }
        )
    }

    fun claimDailyReward() {
        viewModelScope.launch {
            val res = repository.claimDailyReward()
            if (res != null) {
                audioEngine.playVictory()
                showBanner("Claimed +${res.first} Coins & +${res.second} Gems!")
            } else {
                showBanner("Today's reward already claimed!")
            }
        }
    }

    fun canClaimDailyToday(): Boolean {
        return playerPrefs.value.lastDailyClaimEpochDay != LocalDate.now().toEpochDay()
    }

    fun claimAchievement(id: String) {
        viewModelScope.launch {
            val coins = repository.claimAchievementReward(id)
            if (coins > 0) {
                audioEngine.playCoin()
                showBanner("Achievement reward: +$coins Coins!")
            }
        }
    }

    fun setMusicEnabled(enabled: Boolean) = viewModelScope.launch { repository.setMusicEnabled(enabled) }
    fun setSfxEnabled(enabled: Boolean) = viewModelScope.launch { repository.setSfxEnabled(enabled) }
    fun setVibrationEnabled(enabled: Boolean) = viewModelScope.launch { repository.setVibrationEnabled(enabled) }
    fun setTiltEnabled(enabled: Boolean) = viewModelScope.launch { repository.setTiltEnabled(enabled) }
    fun setLanguage(lang: String) = viewModelScope.launch { repository.setLanguage(lang) }
    fun setAiMusicPreset(id: String) = viewModelScope.launch {
        repository.setAiMusicPreset(id)
        audioEngine.currentMusicPresetId = id
        audioEngine.stopMusic()
        audioEngine.startMusic(_currentScreen.value == AppScreen.GAMEPLAY)
    }
    fun setAiAnnouncerVoice(on: Boolean) = viewModelScope.launch { repository.setAiAnnouncerVoice(on) }

    fun getMusicPresets(): List<SynthMusicPreset> = aiAudioRepo.getMusicPresets()
    fun getAnnouncerSamples(): List<AnnouncerSample> = aiAudioRepo.getAnnouncerSamples()
    fun previewAnnouncerLine(line: String) = aiAudioRepo.previewAnnouncerLine(line)

    fun resetProgress() {
        viewModelScope.launch {
            repository.resetAllProgress()
            showBanner("Progress reset to fresh start.")
        }
    }

    fun showBanner(msg: String) {
        _bannerMessage.value = msg
    }

    fun dismissBanner() {
        _bannerMessage.value = null
    }

    fun upgradeCost(bikeId: Int, tier: Int): Int = repository.upgradeCost(bikeId, tier)

    // RaceEventListener callbacks from LibGDX thread
    override fun onHudUpdated(snapshot: RaceHudSnapshot) {
        _hudSnapshot.value = snapshot
    }

    override fun onRaceStarted(levelId: Int) {
        viewModelScope.launch {
            repository.recordRaceStarted()
            if (playerPrefs.value.aiAnnouncerVoiceOn) {
                aiAudioRepo.previewAnnouncerLine("Level $levelId! Full throttle!")
            }
        }
    }

    override fun onPerfectLanding() {
        viewModelScope.launch { repository.recordPerfectLanding() }
    }

    override fun onRaceCrashed(snapshot: RaceHudSnapshot, backflips: Int, frontflips: Int) {
        crashedInCurrentLevel = true
        viewModelScope.launch {
            repository.recordRaceCrash(
                coinsPicked = snapshot.coinsCollected,
                backflips = backflips,
                frontflips = frontflips,
                wheelieMeters = snapshot.wheelieMeters
            )
        }
    }

    override fun onRaceVictory(snapshot: RaceHudSnapshot, backflips: Int, frontflips: Int) {
        viewModelScope.launch {
            repository.recordRaceVictory(
                levelId = snapshot.levelId,
                stars = snapshot.starsEarned,
                timeMs = (snapshot.elapsedSec * 1000f).toLong(),
                coinsPicked = snapshot.coinsCollected,
                rewardCoins = snapshot.rewardCoinsEarned,
                backflips = backflips,
                frontflips = frontflips,
                wheelieMeters = snapshot.wheelieMeters,
                crashedThisRun = crashedInCurrentLevel
            )
            if (playerPrefs.value.aiAnnouncerVoiceOn) {
                aiAudioRepo.previewAnnouncerLine("Level complete! ${snapshot.starsEarned} stars!")
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.release()
        aiAudioRepo.shutdown()
    }
}
