package com.example.model

enum class WorldTheme(
    val id: Int,
    val title: String,
    val subtitle: String,
    val requiredStars: Int,
    val gravity: Float,
    val baseFriction: Float
) {
    GREEN_HILLS(1, "Green Hills", "Rolling meadows & wooden bridges", 0, -18.0f, 0.92f),
    DESERT_ADVENTURE(2, "Desert Adventure", "Canyon dunes & cactus leaps", 18, -18.5f, 0.86f),
    SNOW_MOUNTAINS(3, "Snow Mountains", "Icy slopes & alpine chasms", 42, -17.5f, 0.56f),
    DANGEROUS_FACTORY(4, "Dangerous Factory", "Steel girders & turbo conveyors", 70, -19.0f, 0.95f),
    VOLCANO_ISLAND(5, "Volcano Island", "Obsidian ridges & magma jumps", 105, -19.5f, 0.90f);

    companion object {
        fun fromId(id: Int): WorldTheme = entries.firstOrNull { it.id == id } ?: GREEN_HILLS
    }
}

enum class BikeFrameStyle {
    DIRT_TRAIL,
    RACING_MOTO,
    SPORT_BIKE,
    SUPER_BIKE,
    MONSTER_BIKE,
    XTREME_BIKE,
    DUNE_RUNNER,
    FROST_ENDURO,
    TURBO_CHOPPER,
    CYBER_MOTO,
    MAGMA_HAWK,
    SHADOW_NINJA,
    VOLT_STRIKER,
    AERO_GP,
    APEX_LEGEND
}

data class BikeSpec(
    val id: Int,
    val name: String,
    val tagline: String,
    val style: BikeFrameStyle,
    val priceCoins: Int,
    val baseSpeed: Float,        // 0.35f .. 1.0f normalized UI & physics scalar
    val baseAcceleration: Float, // 0.35f .. 1.0f
    val baseHandling: Float,     // 0.35f .. 1.0f
    val baseWeight: Float,       // 0.35f .. 1.0f
    val baseJump: Float,         // 0.35f .. 1.0f
    val defaultPrimaryHex: Int,
    val defaultAccentHex: Int
)

enum class ShopCategory {
    MOTORCYCLES,
    OUTFITS,
    HELMETS,
    COLORS,
    SKINS,
    COINS
}

data class ShopItem(
    val id: String,
    val category: ShopCategory,
    val name: String,
    val description: String,
    val priceCoins: Int,
    val primaryColorHex: Int,
    val secondaryColorHex: Int = 0xFFFFFFFF.toInt(),
    val coinGrantAmount: Int = 0
)

data class AchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val targetCount: Int,
    val rewardCoins: Int,
    val iconKey: String
)

enum class SurfaceType {
    GRASS,
    WOOD_BRIDGE,
    SAND,
    ICE,
    STEEL,
    BOOST_PAD,
    OBSIDIAN
}

data class TerrainPoint(
    val x: Float,
    val y: Float,
    val surface: SurfaceType = SurfaceType.GRASS
)

data class CoinSpawn(
    val x: Float,
    val y: Float
)

data class CheckpointSpawn(
    val x: Float,
    val y: Float
)

data class HazardZone(
    val startX: Float,
    val endX: Float,
    val surfaceY: Float,
    val label: String
)

data class MovingPlatformDef(
    val centerX: Float,
    val centerY: Float,
    val halfWidth: Float,
    val amplitudeY: Float,
    val speed: Float
)

data class LevelDefinition(
    val id: Int,
    val world: WorldTheme,
    val levelInWorld: Int,
    val title: String,
    val points: List<TerrainPoint>,
    val coins: List<CoinSpawn>,
    val checkpoints: List<CheckpointSpawn>,
    val hazards: List<HazardZone>,
    val platforms: List<MovingPlatformDef>,
    val startX: Float,
    val startY: Float,
    val finishX: Float,
    val finishY: Float,
    val parTimeThreeStarsSec: Float,
    val parTimeTwoStarsSec: Float,
    val baseRewardCoins: Int
)

enum class RiderAnimState {
    IDLE,
    ACCELERATING,
    BRAKING,
    FRONT_WHEEL_LIFT,
    BACK_WHEEL_LIFT,
    JUMP,
    LANDING,
    ROTATE_FORWARD,
    ROTATE_BACKWARD,
    CRASH,
    VICTORY
}

enum class GameMode {
    MENU_SHOWCASE,
    GARAGE_SHOWCASE,
    RACING,
    PAUSED,
    CRASHED,
    REVIVE_COUNTDOWN,
    VICTORY
}

data class RaceHudSnapshot(
    val mode: GameMode = GameMode.MENU_SHOWCASE,
    val levelId: Int = 1,
    val worldId: Int = 1,
    val elapsedSec: Float = 0f,
    val speedKmh: Int = 0,
    val coinsCollected: Int = 0,
    val totalLevelCoins: Int = 0,
    val checkpointsReached: Int = 0,
    val totalCheckpoints: Int = 0,
    val flipsCount: Int = 0,
    val wheelieMeters: Int = 0,
    val stuntBanner: String = "",
    val reviveUsedInRun: Boolean = false,
    val countdownNumber: Int = 0,
    val starsEarned: Int = 0,
    val rewardCoinsEarned: Int = 0,
    val activeAnimState: RiderAnimState = RiderAnimState.IDLE,
    val progressFraction: Float = 0f
)
