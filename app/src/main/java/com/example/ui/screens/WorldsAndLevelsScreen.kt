package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Factory
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LevelRecordEntity
import com.example.data.PlayerPreferences
import com.example.model.LevelCatalog
import com.example.model.WorldTheme
import com.example.ui.components.ScreenHeaderBar
import com.example.ui.theme.ArcadeGoldBottom
import com.example.ui.theme.ArcadeGoldTop
import com.example.ui.theme.CobaltDeep
import com.example.ui.theme.CobaltMid
import com.example.ui.theme.SkyRim
import com.example.ui.theme.SurfaceCardBlue
import com.example.ui.theme.TextLight
import com.example.ui.theme.TextMuted

@Composable
fun WorldsScreen(
    prefs: PlayerPreferences,
    levels: List<LevelRecordEntity>,
    onSelectWorld: (Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val totalStars = levels.sumOf { it.stars }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(CobaltDeep, CobaltMid, CobaltDeep)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp)
    ) {
        ScreenHeaderBar(title = "WORLDS", coins = prefs.coins, gems = prefs.gems, onBack = onBack)
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Choose a world to conquer 20 unique missions each",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Star, contentDescription = null, tint = ArcadeGoldTop, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("$totalStars / 300 Total Stars", style = MaterialTheme.typography.titleMedium, color = ArcadeGoldTop)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            items(WorldTheme.entries) { world ->
                val worldLevels = levels.filter { it.worldId == world.id }
                val earnedStars = worldLevels.sumOf { it.stars }
                val completedCount = worldLevels.count { it.completed }
                val unlocked = totalStars >= world.requiredStars

                val (gradTop, gradBottom, icon) = when (world) {
                    WorldTheme.GREEN_HILLS -> Triple(Color(0xFF38BDF8), Color(0xFF15803D), Icons.Rounded.Landscape)
                    WorldTheme.DESERT_ADVENTURE -> Triple(Color(0xFFF59E0B), Color(0xFF9A3412), Icons.Rounded.WbSunny)
                    WorldTheme.SNOW_MOUNTAINS -> Triple(Color(0xFF60A5FA), Color(0xFF1E3A8A), Icons.Rounded.Terrain)
                    WorldTheme.DANGEROUS_FACTORY -> Triple(Color(0xFF64748B), Color(0xFF1E293B), Icons.Rounded.Factory)
                    WorldTheme.VOLCANO_ISLAND -> Triple(Color(0xFFEF4444), Color(0xFF450A0A), Icons.Rounded.Whatshot)
                }

                Box(
                    modifier = Modifier
                        .width(172.dp)
                        .fillMaxHeight()
                        .testTag("world_card_${world.id}")
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.verticalGradient(listOf(gradTop, gradBottom)))
                        .border(2.5.dp, if (unlocked) ArcadeGoldTop else Color(0xFF64748B), RoundedCornerShape(18.dp))
                        .clickable(enabled = unlocked) { onSelectWorld(world.id) }
                        .padding(12.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                repeat(3) { idx ->
                                    val lit = earnedStars >= (idx + 1) * 15
                                    Icon(
                                        imageVector = if (lit) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                        contentDescription = null,
                                        tint = ArcadeGoldTop,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${world.id}. ${world.title}",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextLight,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(RoundedCornerShape(34.dp))
                                .background(Color.Black.copy(alpha = 0.28f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (unlocked) icon else Icons.Rounded.Lock,
                                contentDescription = world.title,
                                tint = if (unlocked) TextLight else ArcadeGoldTop,
                                modifier = Modifier.size(38.dp)
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            if (unlocked) {
                                Text("$completedCount / 20 Cleared", style = MaterialTheme.typography.bodyMedium, color = TextLight)
                                Text("$earnedStars / 60 Stars", style = MaterialTheme.typography.labelLarge, color = ArcadeGoldTop)
                            } else {
                                Text("Unlock at ${world.requiredStars} Stars", style = MaterialTheme.typography.bodyMedium, color = ArcadeGoldTop, textAlign = TextAlign.Center)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.Black.copy(alpha = 0.4f))
                                    .padding(vertical = 5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("20 Levels", style = MaterialTheme.typography.labelLarge, color = TextLight, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LevelSelectScreen(
    worldId: Int,
    prefs: PlayerPreferences,
    levels: List<LevelRecordEntity>,
    onStartLevel: (Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val world = WorldTheme.fromId(worldId)
    val worldLevels = levels.filter { it.worldId == worldId }.sortedBy { it.levelId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(CobaltDeep, CobaltMid, CobaltDeep)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp)
    ) {
        ScreenHeaderBar(
            title = "${world.id}. ${world.title.uppercase()}",
            coins = prefs.coins,
            gems = prefs.gems,
            onBack = onBack
        )
        Spacer(modifier = Modifier.height(10.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(5),
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(worldLevels) { rec ->
                val def = LevelCatalog.getLevel(rec.levelId)
                val bg = if (rec.unlocked) SurfaceCardBlue else Color(0xAA1E293B)
                val border = if (rec.completed) ArcadeGoldTop else if (rec.unlocked) SkyRim else Color(0xFF475569)

                Column(
                    modifier = Modifier
                        .height(82.dp)
                        .testTag("level_tile_${rec.levelId}")
                        .clip(RoundedCornerShape(14.dp))
                        .background(bg)
                        .border(2.dp, border, RoundedCornerShape(14.dp))
                        .clickable(enabled = rec.unlocked) { onStartLevel(rec.levelId) }
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${def.levelInWorld}",
                            style = MaterialTheme.typography.titleLarge,
                            color = if (rec.unlocked) TextLight else Color(0xFF94A3B8)
                        )
                        if (!rec.unlocked) {
                            Icon(Icons.Rounded.Lock, contentDescription = "Locked", tint = Color(0xFF94A3B8), modifier = Modifier.size(16.dp))
                        } else if (rec.bestTimeMs > 0L) {
                            Text(
                                text = String.format("%.1fs", rec.bestTimeMs / 1000f),
                                style = MaterialTheme.typography.bodyMedium,
                                fontSize = 10.sp,
                                color = TextMuted
                            )
                        }
                    }

                    Text(
                        text = def.title,
                        style = MaterialTheme.typography.bodyMedium,
                        fontSize = 10.sp,
                        color = if (rec.unlocked) TextMuted else Color(0xFF64748B),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        repeat(3) { s ->
                            Icon(
                                imageVector = if (s < rec.stars) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                contentDescription = null,
                                tint = if (s < rec.stars) ArcadeGoldBottom else Color(0xFF64748B),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
