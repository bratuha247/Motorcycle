package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BikeProgressEntity
import com.example.data.PlayerPreferences
import com.example.model.GameCatalog
import com.example.ui.components.ArcadeButton
import com.example.ui.components.ArcadeButtonStyle
import com.example.ui.components.ScreenHeaderBar
import com.example.ui.components.StatBarRow
import com.example.ui.theme.ArcadeGoldTop
import com.example.ui.theme.EmeraldTop
import com.example.ui.theme.SkyRim
import com.example.ui.theme.SurfaceCardBlue
import com.example.ui.theme.TextLight
import com.example.ui.theme.TextMuted

@Composable
fun GarageScreen(
    prefs: PlayerPreferences,
    bikes: List<BikeProgressEntity>,
    selectedBikeId: Int,
    upgradeCostProvider: (Int, Int) -> Int,
    onSelectBike: (Int) -> Unit,
    onBuyOrEquip: (Int) -> Unit,
    onUpgradeStat: (Int, String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val spec = GameCatalog.bikeById(selectedBikeId)
    val prog = bikes.firstOrNull { it.bikeId == selectedBikeId }
        ?: BikeProgressEntity(selectedBikeId, unlocked = selectedBikeId == 1)
    val isUnlocked = prog.unlocked
    val isEquipped = prefs.equippedBikeId == selectedBikeId

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenHeaderBar(title = "GARAGE", coins = prefs.coins, gems = prefs.gems, onBack = onBack)

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left side left open so LibGDX animated bike on glowing turntable shines through!
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.BottomStart
                ) {
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceCardBlue)
                            .border(1.dp, SkyRim.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(spec.name, style = MaterialTheme.typography.titleLarge, color = ArcadeGoldTop)
                        Text(spec.tagline, style = MaterialTheme.typography.bodyMedium, color = TextMuted, fontSize = 11.sp)
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Right-side Stats & Upgrades Panel matching storyboard
                Column(
                    modifier = Modifier
                        .width(340.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(18.dp))
                        .background(SurfaceCardBlue)
                        .border(2.dp, SkyRim.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(spec.name, style = MaterialTheme.typography.headlineMedium, color = TextLight)
                        Text("Weight ${(spec.baseWeight * 100).toInt()}kg", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                    }

                    StatBarRow(
                        label = "Speed",
                        fraction = spec.baseSpeed + (prog.speedTier - 1) * 0.04f,
                        tier = prog.speedTier,
                        icon = Icons.Rounded.Speed,
                        upgradeCost = if (isUnlocked) upgradeCostProvider(spec.id, prog.speedTier) else null,
                        canAfford = prefs.coins >= upgradeCostProvider(spec.id, prog.speedTier),
                        onUpgrade = if (isUnlocked) ({ onUpgradeStat(spec.id, "speed") }) else null
                    )
                    StatBarRow(
                        label = "Acceleration",
                        fraction = spec.baseAcceleration + (prog.accelTier - 1) * 0.04f,
                        tier = prog.accelTier,
                        icon = Icons.Rounded.Bolt,
                        upgradeCost = if (isUnlocked) upgradeCostProvider(spec.id, prog.accelTier) else null,
                        canAfford = prefs.coins >= upgradeCostProvider(spec.id, prog.accelTier),
                        onUpgrade = if (isUnlocked) ({ onUpgradeStat(spec.id, "accel") }) else null
                    )
                    StatBarRow(
                        label = "Handling",
                        fraction = spec.baseHandling + (prog.handlingTier - 1) * 0.04f,
                        tier = prog.handlingTier,
                        icon = Icons.Rounded.Tune,
                        upgradeCost = if (isUnlocked) upgradeCostProvider(spec.id, prog.handlingTier) else null,
                        canAfford = prefs.coins >= upgradeCostProvider(spec.id, prog.handlingTier),
                        onUpgrade = if (isUnlocked) ({ onUpgradeStat(spec.id, "handling") }) else null
                    )
                    StatBarRow(
                        label = "Jump",
                        fraction = spec.baseJump + (prog.jumpTier - 1) * 0.04f,
                        tier = prog.jumpTier,
                        icon = Icons.Rounded.FlightTakeoff,
                        upgradeCost = if (isUnlocked) upgradeCostProvider(spec.id, prog.jumpTier) else null,
                        canAfford = prefs.coins >= upgradeCostProvider(spec.id, prog.jumpTier),
                        onUpgrade = if (isUnlocked) ({ onUpgradeStat(spec.id, "jump") }) else null
                    )

                    ArcadeButton(
                        text = when {
                            isEquipped -> "EQUIPPED"
                            isUnlocked -> "SELECT BIKE"
                            else -> "UNLOCK (${spec.priceCoins} COINS)"
                        },
                        style = when {
                            isEquipped -> ArcadeButtonStyle.GREEN
                            isUnlocked -> ArcadeButtonStyle.BLUE
                            else -> ArcadeButtonStyle.GOLD
                        },
                        enabled = !isEquipped && (isUnlocked || prefs.coins >= spec.priceCoins),
                        onClick = { onBuyOrEquip(spec.id) },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "garage_select_buy_button"
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Bottom 15-Motorcycle Selector Carousel
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(GameCatalog.bikes) { bike ->
                    val unlocked = bikes.firstOrNull { it.bikeId == bike.id }?.unlocked ?: (bike.id == 1)
                    val selected = bike.id == selectedBikeId
                    val equipped = bike.id == prefs.equippedBikeId

                    Column(
                        modifier = Modifier
                            .width(114.dp)
                            .fillMaxHeight()
                            .testTag("garage_bike_item_${bike.id}")
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceCardBlue)
                            .border(
                                width = if (selected) 2.5.dp else 1.dp,
                                color = when {
                                    selected -> ArcadeGoldTop
                                    equipped -> EmeraldTop
                                    else -> SkyRim.copy(alpha = 0.5f)
                                },
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { onSelectBike(bike.id) }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (unlocked) Icons.Rounded.DirectionsBike else Icons.Rounded.Lock,
                                contentDescription = bike.name,
                                tint = Color(bike.defaultPrimaryHex),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "#${bike.id}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted,
                                fontSize = 11.sp
                            )
                        }
                        Text(
                            text = bike.name,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextLight,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
