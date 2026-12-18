package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {

    @Query("SELECT * FROM level_records ORDER BY levelId ASC")
    fun observeAllLevels(): Flow<List<LevelRecordEntity>>

    @Query("SELECT * FROM level_records WHERE levelId = :levelId")
    suspend fun getLevel(levelId: Int): LevelRecordEntity?

    @Query("SELECT * FROM level_records ORDER BY levelId ASC")
    suspend fun getAllLevelsSnapshot(): List<LevelRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLevels(levels: List<LevelRecordEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLevel(level: LevelRecordEntity)

    @Query("SELECT * FROM bike_progress ORDER BY bikeId ASC")
    fun observeAllBikes(): Flow<List<BikeProgressEntity>>

    @Query("SELECT * FROM bike_progress WHERE bikeId = :bikeId")
    suspend fun getBike(bikeId: Int): BikeProgressEntity?

    @Query("SELECT COUNT(*) FROM bike_progress WHERE unlocked = 1")
    suspend fun countUnlockedBikes(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBikes(bikes: List<BikeProgressEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBike(bike: BikeProgressEntity)

    @Query("SELECT * FROM owned_items")
    fun observeOwnedItems(): Flow<List<OwnedItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOwnedItems(items: List<OwnedItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOwnedItem(item: OwnedItemEntity)

    @Query("SELECT * FROM achievement_progress")
    fun observeAchievements(): Flow<List<AchievementProgressEntity>>

    @Query("SELECT * FROM achievement_progress")
    suspend fun getAchievementsSnapshot(): List<AchievementProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAchievements(items: List<AchievementProgressEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAchievement(item: AchievementProgressEntity)

    @Query("DELETE FROM level_records")
    suspend fun clearLevels()

    @Query("DELETE FROM bike_progress")
    suspend fun clearBikes()

    @Query("DELETE FROM owned_items")
    suspend fun clearOwnedItems()

    @Query("DELETE FROM achievement_progress")
    suspend fun clearAchievements()
}
