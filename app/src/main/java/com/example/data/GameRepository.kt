package com.example.data

import com.example.model.GameCatalog
import com.example.model.ShopCategory
import com.example.model.ShopItem
import com.example.model.WorldTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.time.LocalDate

class GameRepository(
    private val dao: GameDao,
    private val prefs: PreferencesStore
) {
    val playerPrefs: Flow<PlayerPreferences> = prefs.preferencesFlow
    val allLevels: Flow<List<LevelRecordEntity>> = dao.observeAllLevels()
    val allBikes: Flow<List<BikeProgressEntity>> = dao.observeAllBikes()
    val ownedItems: Flow<List<OwnedItemEntity>> = dao.observeOwnedItems()
    val achievements: Flow<List<AchievementProgressEntity>> = dao.observeAchievements()

    suspend fun ensureSeeded() {
        val currentLevels = dao.getAllLevelsSnapshot()
        if (currentLevels.size < 100) {
            val seedLevels = (1..100).map { id ->
                val worldId = ((id - 1) / 20) + 1
                LevelRecordEntity(
                    levelId = id,
                    worldId = worldId,
                    unlocked = id == 1,
                    completed = false,
                    stars = 0,
                    bestTimeMs = 0L,
                    bestCoins = 0
                )
            }
            dao.upsertLevels(seedLevels)
        }

        if (dao.countUnlockedBikes() == 0) {
            val seedBikes = GameCatalog.bikes.map { bike ->
                BikeProgressEntity(
                    bikeId = bike.id,
                    unlocked = bike.id == 1,
                    speedTier = 1,
                    accelTier = 1,
                    handlingTier = 1,
                    jumpTier = 1
                )
            }
            dao.upsertBikes(seedBikes)
        }

        val currentAchievements = dao.getAchievementsSnapshot()
        if (currentAchievements.size < GameCatalog.achievements.size) {
            val seedAch = GameCatalog.achievements.map { def ->
                AchievementProgressEntity(
                    achievementId = def.id,
                    progress = 0,
                    unlocked = false,
                    claimed = false
                )
            }
            dao.upsertAchievements(seedAch)
        }

        dao.upsertOwnedItems(
            listOf(
                OwnedItemEntity("outfit_classic_red", ShopCategory.OUTFITS.name),
                OwnedItemEntity("helmet_pro_red", ShopCategory.HELMETS.name),
                OwnedItemEntity("color_crimson", ShopCategory.COLORS.name),
                OwnedItemEntity("skin_standard", ShopCategory.SKINS.name)
            )
        )
        prefs.setSeeded(true)
    }

    suspend fun recordRaceStarted() {
        incrementAchievement("ach_first_ride", 1)
    }

    suspend fun recordPerfectLanding() {
        incrementAchievement("ach_perfect_landing", 1)
    }

    suspend fun recordRaceVictory(
        levelId: Int,
        stars: Int,
        timeMs: Long,
        coinsPicked: Int,
        rewardCoins: Int,
        backflips: Int,
        frontflips: Int,
        wheelieMeters: Int,
        crashedThisRun: Boolean
    ) {
        val existing = dao.getLevel(levelId) ?: LevelRecordEntity(
            levelId = levelId,
            worldId = ((levelId - 1) / 20) + 1,
            unlocked = true,
            completed = false,
            stars = 0,
            bestTimeMs = 0L,
            bestCoins = 0
        )
        val updated = existing.copy(
            unlocked = true,
            completed = true,
            stars = maxOf(existing.stars, stars),
            bestTimeMs = if (existing.bestTimeMs == 0L) timeMs else minOf(existing.bestTimeMs, timeMs),
            bestCoins = maxOf(existing.bestCoins, coinsPicked)
        )
        dao.upsertLevel(updated)

        // Unlock next level within the same world, or check world star threshold for next world
        if (levelId < 100) {
            val nextLevel = dao.getLevel(levelId + 1)
            if (nextLevel != null && !nextLevel.unlocked) {
                val nextWorldId = ((levelId) / 20) + 1
                val isSameWorld = nextWorldId == updated.worldId
                if (isSameWorld) {
                    dao.upsertLevel(nextLevel.copy(unlocked = true))
                }
            }
        }

        prefs.recordRaceOutcome(
            won = true,
            crashedThisRun = crashedThisRun,
            coinsPickedInTrack = coinsPicked,
            backflips = backflips,
            frontflips = frontflips,
            wheelieMeters = wheelieMeters,
            rewardCoins = rewardCoins,
            rewardXp = 45 + stars * 25
        )

        unlockWorldsByStars()
        syncAllAchievements()
    }

    suspend fun recordRaceCrash(coinsPicked: Int, backflips: Int, frontflips: Int, wheelieMeters: Int) {
        prefs.recordRaceOutcome(
            won = false,
            crashedThisRun = true,
            coinsPickedInTrack = coinsPicked,
            backflips = backflips,
            frontflips = frontflips,
            wheelieMeters = wheelieMeters,
            rewardCoins = coinsPicked,
            rewardXp = 10
        )
        syncAllAchievements()
    }

    suspend fun unlockWorldsByStars() {
        val levels = dao.getAllLevelsSnapshot()
        val totalStars = levels.sumOf { it.stars }
        val toUpdate = mutableListOf<LevelRecordEntity>()
        WorldTheme.entries.forEach { world ->
            if (totalStars >= world.requiredStars) {
                val firstLevelId = (world.id - 1) * 20 + 1
                val firstLevel = levels.firstOrNull { it.levelId == firstLevelId }
                if (firstLevel != null && !firstLevel.unlocked) {
                    toUpdate.add(firstLevel.copy(unlocked = true))
                }
            }
        }
        if (toUpdate.isNotEmpty()) {
            dao.upsertLevels(toUpdate)
        }
    }

    suspend fun buyOrEquipBike(bikeId: Int): Boolean {
        val spec = GameCatalog.bikeById(bikeId)
        val currentBike = dao.getBike(bikeId) ?: return false
        if (currentBike.unlocked) {
            prefs.equipBike(bikeId)
            return true
        }
        val currentPrefs = prefs.preferencesFlow.first()
        if (currentPrefs.coins < spec.priceCoins) return false

        prefs.addCurrencies(deltaCoins = -spec.priceCoins, deltaXp = 60)
        dao.upsertBike(currentBike.copy(unlocked = true))
        prefs.equipBike(bikeId)
        syncAllAchievements()
        return true
    }

    suspend fun upgradeBikeStat(bikeId: Int, statKey: String): Boolean {
        val current = dao.getBike(bikeId) ?: return false
        if (!current.unlocked) return false
        val currentTier = when (statKey) {
            "speed" -> current.speedTier
            "accel" -> current.accelTier
            "handling" -> current.handlingTier
            "jump" -> current.jumpTier
            else -> return false
        }
        if (currentTier >= 5) return false
        val cost = upgradeCost(bikeId, currentTier)
        val currentPrefs = prefs.preferencesFlow.first()
        if (currentPrefs.coins < cost) return false

        val updated = when (statKey) {
            "speed" -> current.copy(speedTier = currentTier + 1)
            "accel" -> current.copy(accelTier = currentTier + 1)
            "handling" -> current.copy(handlingTier = currentTier + 1)
            "jump" -> current.copy(jumpTier = currentTier + 1)
            else -> current
        }
        prefs.addCurrencies(deltaCoins = -cost, deltaXp = 30)
        dao.upsertBike(updated)

        if (updated.speedTier == 5 && updated.accelTier == 5 && updated.handlingTier == 5 && updated.jumpTier == 5) {
            incrementAchievement("ach_max_upgrade", 1)
        }
        return true
    }

    fun upgradeCost(bikeId: Int, currentTier: Int): Int {
        return (180 + bikeId * 75) * currentTier
    }

    suspend fun buyOrEquipShopItem(item: ShopItem): Boolean {
        val currentPrefs = prefs.preferencesFlow.first()
        if (item.category == ShopCategory.COINS) {
            if (item.priceCoins <= 0) return false
            if (currentPrefs.gems < item.priceCoins) return false
            prefs.addCurrencies(deltaCoins = item.coinGrantAmount, deltaGems = -item.priceCoins, deltaXp = 40)
            return true
        }

        val owned = dao.observeOwnedItems().first().any { it.itemId == item.id }
        if (!owned) {
            if (currentPrefs.coins < item.priceCoins) return false
            prefs.addCurrencies(deltaCoins = -item.priceCoins, deltaXp = 35)
            dao.upsertOwnedItem(OwnedItemEntity(item.id, item.category.name))
        }

        when (item.category) {
            ShopCategory.OUTFITS -> prefs.equipOutfit(item.id)
            ShopCategory.HELMETS -> prefs.equipHelmet(item.id)
            ShopCategory.COLORS -> prefs.equipColor(item.id)
            ShopCategory.SKINS -> prefs.equipSkin(item.id)
            else -> Unit
        }
        return true
    }

    suspend fun grantAdBonusCoins(amount: Int, xp: Int = 25) {
        prefs.addCurrencies(deltaCoins = amount, deltaXp = xp)
        syncAllAchievements()
    }

    suspend fun claimDailyReward(): Pair<Int, Int>? {
        val currentPrefs = prefs.preferencesFlow.first()
        val today = LocalDate.now().toEpochDay()
        if (currentPrefs.lastDailyClaimEpochDay == today) return null

        val nextStreak = if (currentPrefs.lastDailyClaimEpochDay == today - 1L) {
            (currentPrefs.dailyStreak % 7) + 1
        } else {
            1
        }
        val (coins, gems) = GameCatalog.dailyRewards[(nextStreak - 1).coerceIn(0, 6)]
        prefs.recordDailyClaim(nextStreak, today, coins, gems)
        return coins to gems
    }

    suspend fun claimAchievementReward(achievementId: String): Int {
        val def = GameCatalog.achievements.firstOrNull { it.id == achievementId } ?: return 0
        val current = dao.getAchievementsSnapshot().firstOrNull { it.achievementId == achievementId } ?: return 0
        if (!current.unlocked || current.claimed) return 0
        dao.upsertAchievement(current.copy(claimed = true))
        prefs.addCurrencies(deltaCoins = def.rewardCoins, deltaXp = 50)
        return def.rewardCoins
    }

    suspend fun incrementAchievement(achievementId: String, amount: Int) {
        val def = GameCatalog.achievements.firstOrNull { it.id == achievementId } ?: return
        val existing = dao.getAchievementsSnapshot().firstOrNull { it.achievementId == achievementId }
            ?: AchievementProgressEntity(achievementId, 0, unlocked = false, claimed = false)
        val newProg = (existing.progress + amount).coerceAtMost(def.targetCount)
        dao.upsertAchievement(
            existing.copy(
                progress = newProg,
                unlocked = existing.unlocked || newProg >= def.targetCount
            )
        )
    }

    suspend fun syncAllAchievements() {
        val p = prefs.preferencesFlow.first()
        val levels = dao.getAllLevelsSnapshot()
        val completedCount = levels.count { it.completed }
        val totalStars = levels.sumOf { it.stars }
        val unlockedBikes = dao.countUnlockedBikes()
        val currentMap = dao.getAchievementsSnapshot().associateBy { it.achievementId }

        val updates = GameCatalog.achievements.map { def ->
            val old = currentMap[def.id] ?: AchievementProgressEntity(def.id, 0, unlocked = false, claimed = false)
            val measured = when (def.id) {
                "ach_first_victory" -> minOf(1, completedCount)
                "ach_5_levels", "ach_10_levels", "ach_25_levels", "ach_50_levels", "ach_75_levels", "ach_100_levels" -> completedCount
                "ach_coin_100", "ach_coin_1000", "ach_coin_5000" -> p.totalCoinsCollected
                "ach_backflip_1", "ach_backflip_15" -> p.totalBackflips
                "ach_frontflip_10" -> p.totalFrontflips
                "ach_wheelie_50" -> p.totalWheelieMeters
                "ach_no_crash_5" -> p.noCrashStreak
                "ach_stars_50", "ach_stars_150" -> totalStars
                "ach_bikes_5", "ach_bikes_15" -> unlockedBikes
                else -> old.progress
            }
            val clamped = measured.coerceAtLeast(old.progress).coerceAtMost(def.targetCount)
            old.copy(
                progress = clamped,
                unlocked = old.unlocked || clamped >= def.targetCount
            )
        }
        dao.upsertAchievements(updates)
    }

    suspend fun setMusicEnabled(enabled: Boolean) = prefs.setMusicEnabled(enabled)
    suspend fun setSfxEnabled(enabled: Boolean) = prefs.setSfxEnabled(enabled)
    suspend fun setVibrationEnabled(enabled: Boolean) = prefs.setVibrationEnabled(enabled)
    suspend fun setTiltEnabled(enabled: Boolean) = prefs.setTiltEnabled(enabled)
    suspend fun setLanguage(lang: String) = prefs.setLanguage(lang)
    suspend fun setAiMusicPreset(id: String) = prefs.setAiMusicPreset(id)
    suspend fun setAiAnnouncerVoice(on: Boolean) = prefs.setAiAnnouncerVoice(on)

    suspend fun resetAllProgress() {
        dao.clearLevels()
        dao.clearBikes()
        dao.clearOwnedItems()
        dao.clearAchievements()
        prefs.resetAll()
        ensureSeeded()
    }
}
