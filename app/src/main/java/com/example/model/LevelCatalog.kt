package com.example.model

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

object LevelCatalog {

    private val worldNames = mapOf(
        1 to listOf(
            "Meadow Start", "Pine Valley", "Wooden Crossing", "Twin Hills", "Clover Jump",
            "River Plank", "Breezy Ridge", "Sunnyside Dip", "Oak Trail", "Hilltop Dash",
            "Green Loop", "Timber Leap", "Rolling Crest", "Creek Hop", "Forest Sprint",
            "Emerald Bowl", "Highland Ramp", "Bridge Gauntlet", "Summit Surge", "Valley Finale"
        ),
        2 to listOf(
            "Canyon Entry", "Dune Rider", "Cactus Hop", "Red Mesa", "Dust Bowl",
            "Scorpion Ridge", "Sunbaked Drop", "Oasis Leap", "Sandstone Climb", "Arroyo Dash",
            "Coyote Gap", "Mirage Ramp", "Rattlesnake Dip", "Saguaro Trail", "Badlands Rush",
            "Canyon Bridge", "Solar Crest", "Red Rock Plunge", "Dune Tornado", "Mesa King"
        ),
        3 to listOf(
            "Frostbite Path", "Snowdrift", "Glacier Slide", "Icicle Ridge", "Alpine Drop",
            "Blizzard Gap", "Frozen Creek", "Powder Bowl", "Tundra Climb", "Avalanche Run",
            "Pine Frost", "Ice Bridge", "Summit Chill", "Crystal Crest", "Polar Leap",
            "Frost Canyon", "Sleet Sprint", "Yeti Peak", "Zero Friction", "Glacier Crown"
        ),
        4 to listOf(
            "Iron Gate", "Conveyor Belt", "Girder Hop", "Steam Pipe", "Piston Lift",
            "Foundry Drop", "Spark Alley", "Crusher Gap", "Turbo Ramp", "Crane Bridge",
            "Smelter Run", "Gearshift", "Hazard Zone", "Steel Spine", "Volt Conveyor",
            "Furnace Leap", "Catwalk Dash", "Alloy Crest", "Core Reactor", "Factory Boss"
        ),
        5 to listOf(
            "Ash Shore", "Obsidian Trail", "Magma Leap", "Basalt Steps", "Crater Rim",
            "Ember Slope", "Lava Bridge", "Sulfur Dip", "Caldera Climb", "Cinder Gap",
            "Tectonic Drop", "Molten Surge", "Pyro Ramp", "Inferno Crest", "Eruption Run",
            "Searing Gorge", "Phoenix Leap", "Obsidian Crown", "Doomsday Ridge", "Volcano Apex"
        )
    )

    val allLevels: List<LevelDefinition> by lazy {
        (1..100).map { id -> buildLevel(id) }
    }

    fun getLevel(levelId: Int): LevelDefinition {
        val clamped = levelId.coerceIn(1, 100)
        return allLevels[clamped - 1]
    }

    private fun buildLevel(levelId: Int): LevelDefinition {
        val worldId = ((levelId - 1) / 20) + 1
        val levelInWorld = ((levelId - 1) % 20) + 1
        val world = WorldTheme.fromId(worldId)
        val rng = Random(levelId * 7919 + worldId * 313)

        val difficulty = (levelId - 1) / 99f // 0.0f .. 1.0f
        val worldSurface = when (world) {
            WorldTheme.GREEN_HILLS -> SurfaceType.GRASS
            WorldTheme.DESERT_ADVENTURE -> SurfaceType.SAND
            WorldTheme.SNOW_MOUNTAINS -> SurfaceType.ICE
            WorldTheme.DANGEROUS_FACTORY -> SurfaceType.STEEL
            WorldTheme.VOLCANO_ISLAND -> SurfaceType.OBSIDIAN
        }

        val points = mutableListOf<TerrainPoint>()
        val coins = mutableListOf<CoinSpawn>()
        val checkpoints = mutableListOf<CheckpointSpawn>()
        val hazards = mutableListOf<HazardZone>()
        val platforms = mutableListOf<MovingPlatformDef>()

        // Flat launch pad
        var x = -8f
        var y = 0f
        while (x <= 12f) {
            points.add(TerrainPoint(x, 0f, worldSurface))
            x += 2.5f
        }
        x = 12f

        val featureCount = 6 + (levelInWorld / 3) + worldId
        val checkpointIndexes = if (featureCount >= 9) setOf(featureCount / 3, (featureCount * 2) / 3) else setOf(featureCount / 2)

        for (step in 0 until featureCount) {
            // Choose a distinct terrain motif deterministically per level & step
            val motif = (step * 3 + levelId * 5 + rng.nextInt(4)) % 7
            val amp = 1.6f + difficulty * 2.6f + rng.nextFloat() * 1.4f
            val stepLen = 16f + rng.nextFloat() * 12f

            when (motif) {
                0 -> {
                    // Smooth rolling hill + coin arc
                    val segs = 10
                    val dx = stepLen / segs
                    val peakH = amp * 1.1f
                    for (i in 1..segs) {
                        val t = i.toFloat() / segs
                        val ny = y + sin(t * PI.toFloat()) * peakH
                        x += dx
                        points.add(TerrainPoint(x, ny, worldSurface))
                        if (i in listOf(3, 5, 7)) {
                            coins.add(CoinSpawn(x, ny + 1.9f))
                        }
                    }
                    y = points.last().y
                }
                1 -> {
                    // Launch ramp + chasm/gap (or hazard pit in Desert/Volcano/Factory)
                    val rampSegs = 5
                    val rampDx = 2.4f
                    val startRampY = y
                    for (i in 1..rampSegs) {
                        val t = i.toFloat() / rampSegs
                        x += rampDx
                        y = startRampY + t * t * (1.8f + difficulty * 1.8f)
                        val surf = if (world == WorldTheme.DANGEROUS_FACTORY && rng.nextBoolean()) SurfaceType.BOOST_PAD else worldSurface
                        points.add(TerrainPoint(x, y, surf))
                    }
                    val gapWidth = 4.5f + difficulty * 5.2f + (if (levelId <= 2) -1.8f else 0f)
                    val dropY = startRampY - (1.0f + rng.nextFloat() * 1.5f)
                    // Coins arcing over the gap
                    val gapStart = x
                    for (c in 1..3) {
                        val ct = c / 4f
                        coins.add(CoinSpawn(gapStart + gapWidth * ct, y + 2.2f + sin(ct * PI.toFloat()) * 1.6f))
                    }

                    // Pit floor below so falling triggers hazard or deep valley
                    val pitY = y - 6.5f
                    points.add(TerrainPoint(x + 0.6f, pitY, worldSurface))
                    points.add(TerrainPoint(x + gapWidth - 0.6f, pitY, worldSurface))
                    if (world == WorldTheme.VOLCANO_ISLAND || world == WorldTheme.DANGEROUS_FACTORY || levelInWorld > 4) {
                        hazards.add(
                            HazardZone(
                                startX = x + 0.5f,
                                endX = x + gapWidth - 0.5f,
                                surfaceY = pitY + 0.8f,
                                label = when (world) {
                                    WorldTheme.VOLCANO_ISLAND -> "LAVA"
                                    WorldTheme.DANGEROUS_FACTORY -> "ACID"
                                    WorldTheme.SNOW_MOUNTAINS -> "CHASM"
                                    else -> "PIT"
                                }
                            )
                        )
                    }

                    x += gapWidth
                    y = dropY
                    points.add(TerrainPoint(x, y, worldSurface))
                    // Landing slope
                    for (i in 1..4) {
                        x += 2.6f
                        y -= 0.35f
                        points.add(TerrainPoint(x, y, worldSurface))
                    }
                }
                2 -> {
                    // Wooden/Steel bridge crossing over valley
                    val bridgeLen = 14f + rng.nextFloat() * 8f
                    val bridgeSurf = when (world) {
                        WorldTheme.DANGEROUS_FACTORY -> SurfaceType.STEEL
                        WorldTheme.VOLCANO_ISLAND -> SurfaceType.OBSIDIAN
                        else -> SurfaceType.WOOD_BRIDGE
                    }
                    // Entry approach
                    x += 3f
                    y += 0.6f
                    points.add(TerrainPoint(x, y, worldSurface))

                    val sag = 0.7f + rng.nextFloat() * 0.8f
                    val segs = 7
                    for (i in 1..segs) {
                        val t = i.toFloat() / segs
                        x += bridgeLen / segs
                        val ny = y - sin(t * PI.toFloat()) * sag
                        points.add(TerrainPoint(x, ny, bridgeSurf))
                        if (i == 2 || i == 4 || i == 6) {
                            coins.add(CoinSpawn(x, ny + 1.8f))
                        }
                    }
                    y = points.last().y
                }
                3 -> {
                    // Steep uphill climb followed by thrilling downhill descent
                    val climbSegs = 6
                    for (i in 1..climbSegs) {
                        x += 2.5f
                        y += 0.65f + difficulty * 0.45f
                        val surf = if (i == climbSegs - 1 && worldId >= 3) SurfaceType.BOOST_PAD else worldSurface
                        points.add(TerrainPoint(x, y, surf))
                    }
                    coins.add(CoinSpawn(x, y + 2.5f))
                    val dropSegs = 7
                    for (i in 1..dropSegs) {
                        x += 2.8f
                        y -= 0.7f + difficulty * 0.45f
                        points.add(TerrainPoint(x, y, worldSurface))
                        if (i == 4) coins.add(CoinSpawn(x, y + 1.7f))
                    }
                }
                4 -> {
                    // Tabletop jump plateau
                    for (i in 1..4) {
                        x += 2.2f
                        y += 0.75f + difficulty * 0.35f
                        points.add(TerrainPoint(x, y, worldSurface))
                    }
                    val plateauLen = 9f + rng.nextFloat() * 4f
                    val topY = y
                    x += plateauLen * 0.5f
                    points.add(TerrainPoint(x, topY, worldSurface))
                    coins.add(CoinSpawn(x, topY + 2.1f))
                    x += plateauLen * 0.5f
                    points.add(TerrainPoint(x, topY, worldSurface))
                    for (i in 1..4) {
                        x += 2.4f
                        y -= 0.7f
                        points.add(TerrainPoint(x, y, worldSurface))
                    }
                }
                5 -> {
                    // Whoop-de-doos / double bump rhythm section
                    val bumps = 3
                    val baseWhoopY = y
                    for (b in 0 until bumps) {
                        for (i in 1..4) {
                            val t = i / 4f
                            x += 2.2f
                            y = baseWhoopY + sin(t * PI.toFloat()) * (1.2f + difficulty * 1.1f)
                            points.add(TerrainPoint(x, y, worldSurface))
                        }
                        coins.add(CoinSpawn(x - 4.4f, baseWhoopY + 2.8f))
                    }
                    y = baseWhoopY
                }
                else -> {
                    // Factory/Volcano moving platform gap OR boost kicker
                    if (worldId >= 4 && step > 0) {
                        val gapStart = x
                        val pitY = y - 6.0f
                        points.add(TerrainPoint(gapStart + 0.5f, pitY, worldSurface))
                        val platCenterX = gapStart + 6.5f
                        val platY = y + 0.4f
                        platforms.add(
                            MovingPlatformDef(
                                centerX = platCenterX,
                                centerY = platY,
                                halfWidth = 3.2f,
                                amplitudeY = 1.4f + difficulty * 0.9f,
                                speed = 1.6f + difficulty * 0.8f
                            )
                        )
                        coins.add(CoinSpawn(platCenterX, platY + 2.6f))
                        hazards.add(HazardZone(gapStart + 0.5f, gapStart + 12.5f, pitY + 0.7f, if (worldId == 5) "LAVA" else "ACID"))
                        x = gapStart + 13f
                        points.add(TerrainPoint(x - 0.5f, pitY, worldSurface))
                        points.add(TerrainPoint(x, y, worldSurface))
                    } else {
                        // Boost kicker
                        for (i in 1..4) {
                            x += 2.4f
                            y += 0.45f
                            points.add(TerrainPoint(x, y, if (i >= 2) SurfaceType.BOOST_PAD else worldSurface))
                        }
                        coins.add(CoinSpawn(x + 2f, y + 2.6f))
                        for (i in 1..4) {
                            x += 2.8f
                            y -= 0.45f
                            points.add(TerrainPoint(x, y, worldSurface))
                        }
                    }
                }
            }

            // Flat stabilization + optional checkpoint
            x += 4.5f
            points.add(TerrainPoint(x, y, worldSurface))
            if (step in checkpointIndexes) {
                checkpoints.add(CheckpointSpawn(x - 1.5f, y))
            }
            x += 4.0f
            points.add(TerrainPoint(x, y, worldSurface))
        }

        // Smooth finish runway
        val finishX = x + 12f
        val finishY = y
        var fx = x + 3f
        while (fx <= finishX + 24f) {
            points.add(TerrainPoint(fx, finishY, worldSurface))
            fx += 3f
        }

        val trackLength = max(120f, finishX)
        val parThree = (trackLength / (11.5f + worldId * 1.1f)).coerceAtLeast(12f)
        val parTwo = parThree * 1.42f

        val names = worldNames[worldId] ?: emptyList()
        val levelName = names.getOrElse(levelInWorld - 1) { "Stage $levelInWorld" }

        return LevelDefinition(
            id = levelId,
            world = world,
            levelInWorld = levelInWorld,
            title = levelName,
            points = points,
            coins = coins.take(12),
            checkpoints = checkpoints,
            hazards = hazards,
            platforms = platforms,
            startX = 2.0f,
            startY = 1.6f,
            finishX = finishX,
            finishY = finishY,
            parTimeThreeStarsSec = parThree,
            parTimeTwoStarsSec = parTwo,
            baseRewardCoins = 80 + (worldId - 1) * 35 + levelInWorld * 5
        )
    }
}
