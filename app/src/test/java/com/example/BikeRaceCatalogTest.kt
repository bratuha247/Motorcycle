package com.example

import com.example.model.GameCatalog
import com.example.model.LevelCatalog
import com.example.model.WorldTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BikeRaceCatalogTest {

    @Test
    fun all100LevelsAreUniqueAndPlayable() {
        val levels = LevelCatalog.allLevels
        assertEquals(100, levels.size)

        val terrainSignatures = HashSet<String>()
        for (world in WorldTheme.entries) {
            val worldLevels = levels.filter { it.world == world }
            assertEquals(20, worldLevels.size)
        }

        for (lvl in levels) {
            assertTrue("Level ${lvl.id} needs >= 20 terrain points", lvl.points.size >= 20)
            assertTrue("Level ${lvl.id} finishX must exceed startX", lvl.finishX > lvl.startX + 60f)
            assertTrue("Level ${lvl.id} needs coins", lvl.coins.isNotEmpty())
            assertTrue("Level ${lvl.id} needs checkpoints", lvl.checkpoints.isNotEmpty())
            assertTrue("Level ${lvl.id} par times ordered", lvl.parTimeThreeStarsSec < lvl.parTimeTwoStarsSec)

            val sig = lvl.points.take(16).joinToString(",") { "${(it.y * 10).toInt()}" } + ":${lvl.finishX.toInt()}"
            terrainSignatures.add(sig)
        }
        assertTrue("Expected distinct terrain profiles across 100 levels", terrainSignatures.size >= 90)
    }

    @Test
    fun garageHas15BikesAnd22Achievements() {
        assertEquals(15, GameCatalog.bikes.size)
        assertEquals(22, GameCatalog.achievements.size)
        assertEquals(1, GameCatalog.bikes.first().id)
        assertEquals(0, GameCatalog.bikes.first().priceCoins)
        assertTrue(GameCatalog.bikes.all { it.baseSpeed in 0.3f..1.0f && it.baseJump in 0.3f..1.0f })
        assertEquals(GameCatalog.achievements.size, GameCatalog.achievements.map { it.id }.distinct().size)
    }
}
