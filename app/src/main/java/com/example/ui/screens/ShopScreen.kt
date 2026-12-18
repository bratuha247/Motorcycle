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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.SportsMotorsports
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
import com.example.data.BikeProgressEntity
import com.example.data.OwnedItemEntity
import com.example.data.PlayerPreferences
import com.example.model.GameCatalog
import com.example.model.ShopCategory
import com.example.model.ShopItem
import com.example.ui.components.ArcadeButton
import com.example.ui.components.ArcadeButtonStyle
import com.example.ui.components.ScreenHeaderBar
import com.example.ui.theme.ArcadeGoldBottom
import com.example.ui.theme.ArcadeGoldTop
import com.example.ui.theme.CobaltDeep
import com.example.ui.theme.CobaltMid
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.EmeraldTop
import com.example.ui.theme.SkyRim
import com.example.ui.theme.SurfaceCardBlue
import com.example.ui.theme.TextLight
import com.example.ui.theme.TextMuted

@Composable
fun ShopScreen(
    prefs: PlayerPreferences,
    bikes: List<BikeProgressEntity>,
    ownedItems: List<OwnedItemEntity>,
    activeCategory: ShopCategory,
    onSelectCategory: (ShopCategory) -> Unit,
    onBuyOrEquipBike: (Int) -> Unit,
    onBuyOrEquipItem: (ShopItem) -> Unit,
    onWatchAdForCoins: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val tabs = listOf(
        Triple(ShopCategory.MOTORCYCLES, "Motorcycles", Icons.Rounded.DirectionsBike),
        Triple(ShopCategory.OUTFITS, "Outfits", Icons.Rounded.Checkroom),
        Triple(ShopCategory.HELMETS, "Helmets", Icons.Rounded.SportsMotorsports),
        Triple(ShopCategory.COLORS, "Colors", Icons.Rounded.Palette),
        Triple(ShopCategory.SKINS, "Skins", Icons.Rounded.AutoAwesome),
        Triple(ShopCategory.COINS, "Coins", Icons.Rounded.MonetizationOn)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(CobaltDeep, CobaltMid, CobaltDeep)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp)
    ) {
        ScreenHeaderBar(title = "SHOP", coins = prefs.coins, gems = prefs.gems, onBack = onBack)
        Spacer(modifier = Modifier.height(10.dp))

        // Category Tab Bar
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(tabs) { (cat, label, icon) ->
                val active = cat == activeCategory
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("shop_tab_${cat.name.lowercase()}")
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (active) Brush.verticalGradient(listOf(ArcadeGoldTop, ArcadeGoldBottom))
                            else Brush.verticalGradient(listOf(SurfaceCardBlue, CobaltDeep))
                        )
                        .border(1.5.dp, if (active) Color(0xFFFFF3C4) else SkyRim.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .clickable { onSelectCategory(cat) }
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(icon, contentDescription = null, tint = if (active) CobaltDeep else TextLight, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(label, style = MaterialTheme.typography.labelLarge, color = if (active) CobaltDeep else TextLight)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Horizontal Showcase Cards matching storyboard
        if (activeCategory == ShopCategory.MOTORCYCLES) {
            LazyRow(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(GameCatalog.bikes) { bike ->
                    val unlocked = bikes.firstOrNull { it.bikeId == bike.id }?.unlocked ?: (bike.id == 1)
                    val equipped = prefs.equippedBikeId == bike.id

                    Column(
                        modifier = Modifier
                            .width(164.dp)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(16.dp))
                            .background(SurfaceCardBlue)
                            .border(2.dp, if (equipped) EmeraldTop else ArcadeGoldTop.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(Color(bike.defaultPrimaryHex).copy(alpha = 0.25f))
                                .border(2.dp, Color(bike.defaultPrimaryHex), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.DirectionsBike, contentDescription = bike.name, tint = Color(bike.defaultPrimaryHex), modifier = Modifier.size(44.dp))
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(bike.name, style = MaterialTheme.typography.titleLarge, color = TextLight, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("Speed ${(bike.baseSpeed * 100).toInt()} • Jump ${(bike.baseJump * 100).toInt()}", style = MaterialTheme.typography.bodyMedium, color = TextMuted, fontSize = 11.sp)
                        }

                        ArcadeButton(
                            text = when {
                                equipped -> "EQUIPPED"
                                unlocked -> "EQUIP"
                                else -> "${bike.priceCoins}"
                            },
                            icon = if (!unlocked) Icons.Rounded.MonetizationOn else null,
                            style = when {
                                equipped -> ArcadeButtonStyle.GREEN
                                unlocked -> ArcadeButtonStyle.BLUE
                                else -> ArcadeButtonStyle.GOLD
                            },
                            enabled = !equipped && (unlocked || prefs.coins >= bike.priceCoins),
                            onClick = { onBuyOrEquipBike(bike.id) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        } else {
            val items = when (activeCategory) {
                ShopCategory.OUTFITS -> GameCatalog.outfits
                ShopCategory.HELMETS -> GameCatalog.helmets
                ShopCategory.COLORS -> GameCatalog.colors
                ShopCategory.SKINS -> GameCatalog.skins
                ShopCategory.COINS -> GameCatalog.coinPackages
                else -> emptyList()
            }
            val ownedIds = ownedItems.map { it.itemId }.toSet()

            LazyRow(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(items) { item ->
                    val isAdPack = item.id == "coin_ad_free"
                    val isCoinPack = item.category == ShopCategory.COINS
                    val owned = !isCoinPack && (item.id in ownedIds || item.priceCoins == 0)
                    val equipped = when (item.category) {
                        ShopCategory.OUTFITS -> prefs.equippedOutfitId == item.id
                        ShopCategory.HELMETS -> prefs.equippedHelmetId == item.id
                        ShopCategory.COLORS -> prefs.equippedColorId == item.id
                        ShopCategory.SKINS -> prefs.equippedSkinId == item.id
                        else -> false
                    }

                    Column(
                        modifier = Modifier
                            .width(172.dp)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(16.dp))
                            .background(SurfaceCardBlue)
                            .border(2.dp, if (equipped) EmeraldTop else SkyRim.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(item.primaryColorHex), Color(item.secondaryColorHex))
                                    )
                                )
                                .border(2.5.dp, Color.White.copy(alpha = 0.8f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isAdPack) Icons.Rounded.PlayCircle else Icons.Rounded.MonetizationOn,
                                contentDescription = item.name,
                                tint = if (isCoinPack) Color.White else Color.Transparent,
                                modifier = Modifier.size(38.dp)
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(item.name, style = MaterialTheme.typography.titleLarge, color = TextLight, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(item.description, style = MaterialTheme.typography.bodyMedium, color = TextMuted, fontSize = 11.sp, textAlign = TextAlign.Center, maxLines = 2)
                        }

                        if (isAdPack) {
                            ArcadeButton(
                                text = "WATCH AD",
                                icon = Icons.Rounded.PlayCircle,
                                style = ArcadeButtonStyle.GREEN,
                                onClick = onWatchAdForCoins,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "shop_watch_ad_button"
                            )
                        } else if (isCoinPack) {
                            ArcadeButton(
                                text = "${item.priceCoins} GEMS",
                                style = ArcadeButtonStyle.GOLD,
                                enabled = prefs.gems >= item.priceCoins,
                                onClick = { onBuyOrEquipItem(item) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            ArcadeButton(
                                text = when {
                                    equipped -> "EQUIPPED"
                                    owned -> "EQUIP"
                                    else -> "${item.priceCoins}"
                                },
                                icon = if (!owned) Icons.Rounded.MonetizationOn else null,
                                style = when {
                                    equipped -> ArcadeButtonStyle.GREEN
                                    owned -> ArcadeButtonStyle.BLUE
                                    else -> ArcadeButtonStyle.GOLD
                                },
                                enabled = !equipped && (owned || prefs.coins >= item.priceCoins),
                                onClick = { onBuyOrEquipItem(item) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}
