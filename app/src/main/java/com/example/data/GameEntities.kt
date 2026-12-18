package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "level_records")
data class LevelRecordEntity(
    @PrimaryKey val levelId: Int,
    val worldId: Int,
    val unlocked: Boolean,
    val completed: Boolean,
    val stars: Int,
    val bestTimeMs: Long,
    val bestCoins: Int
)

@Entity(tableName = "bike_progress")
data class BikeProgressEntity(
    @PrimaryKey val bikeId: Int,
    val unlocked: Boolean,
    val speedTier: Int = 1,
    val accelTier: Int = 1,
    val handlingTier: Int = 1,
    val jumpTier: Int = 1
)

@Entity(tableName = "owned_items")
data class OwnedItemEntity(
    @PrimaryKey val itemId: String,
    val category: String
)

@Entity(tableName = "achievement_progress")
data class AchievementProgressEntity(
    @PrimaryKey val achievementId: String,
    val progress: Int,
    val unlocked: Boolean,
    val claimed: Boolean
)
