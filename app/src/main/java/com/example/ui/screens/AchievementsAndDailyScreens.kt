package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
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
import com.example.data.AchievementProgressEntity
import com.example.data.PlayerPreferences
import com.example.model.GameCatalog
import com.example.ui.components.ArcadeButton
import com.example.ui.components.ArcadeButtonStyle
import com.example.ui.components.ScreenHeaderBar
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
fun AchievementsScreen(
    prefs: PlayerPreferences,
    progressList: List<AchievementProgressEntity>,
    onClaim: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val progMap = progressList.associateBy { it.achievementId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(CobaltDeep, CobaltMid, CobaltDeep)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp)
    ) {
        ScreenHeaderBar(title = "ACHIEVEMENTS", coins = prefs.coins, gems = prefs.gems, onBack = onBack)
        Spacer(modifier = Modifier.height(10.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(GameCatalog.achievements) { def ->
                val state = progMap[def.id]
                val cur = state?.progress ?: 0
                val unlocked = state?.unlocked ?: false
                val claimed = state?.claimed ?: false

                val icon = when (def.iconKey) {
                    "flag" -> Icons.Rounded.Flag
                    "trophy" -> Icons.Rounded.EmojiEvents
                    "crown" -> Icons.Rounded.WorkspacePremium
                    "medal" -> Icons.Rounded.MilitaryTech
                    "coins" -> Icons.Rounded.MonetizationOn
                    "jump", "flip" -> Icons.Rounded.FlightTakeoff
                    "shield" -> Icons.Rounded.Shield
                    "wrench" -> Icons.Rounded.Build
                    "bike" -> Icons.Rounded.DirectionsBike
                    else -> Icons.Rounded.Star
                }

                Column(
                    modifier = Modifier
                        .height(132.dp)
                        .testTag("achievement_card_${def.id}")
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceCardBlue)
                        .border(2.dp, if (unlocked) ArcadeGoldTop else SkyRim.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = def.title,
                            tint = if (unlocked) ArcadeGoldTop else Color(0xFF94A3B8),
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "${cur.coerceAtMost(def.targetCount)}/${def.targetCount}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (unlocked) EmeraldTop else TextMuted,
                            fontSize = 11.sp
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(def.title, style = MaterialTheme.typography.titleMedium, color = TextLight, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(def.description, style = MaterialTheme.typography.bodyMedium, color = TextMuted, fontSize = 10.sp, maxLines = 2, textAlign = TextAlign.Center)
                    }

                    when {
                        claimed -> Text("CLAIMED", style = MaterialTheme.typography.labelLarge, color = EmeraldTop, fontSize = 12.sp)
                        unlocked -> ArcadeButton(
                            text = "CLAIM +${def.rewardCoins}",
                            style = ArcadeButtonStyle.GOLD,
                            onClick = { onClaim(def.id) },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        )
                        else -> Text("+${def.rewardCoins} Coins", style = MaterialTheme.typography.bodyMedium, color = ArcadeGoldTop, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun DailyRewardsScreen(
    prefs: PlayerPreferences,
    canClaimToday: Boolean,
    onClaim: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(CobaltDeep, CobaltMid, CobaltDeep)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp)
    ) {
        ScreenHeaderBar(title = "DAILY REWARDS", coins = prefs.coins, gems = prefs.gems, onBack = onBack)
        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Current Streak: ${prefs.dailyStreak} Day(s) — Come back every day for bigger coin & gem rewards!",
            style = MaterialTheme.typography.titleMedium,
            color = TextMuted
        )
        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(GameCatalog.dailyRewards) { idx, (coins, gems) ->
                val dayNum = idx + 1
                val claimed = dayNum <= prefs.dailyStreak && (!canClaimToday || dayNum <= prefs.dailyStreak)
                val isToday = canClaimToday && dayNum == (prefs.dailyStreak % 7) + 1

                Column(
                    modifier = Modifier
                        .width(120.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SurfaceCardBlue)
                        .border(2.5.dp, if (isToday) EmeraldTop else if (claimed) ArcadeGoldTop else SkyRim.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("DAY $dayNum", style = MaterialTheme.typography.titleLarge, color = ArcadeGoldTop)
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (claimed) Icons.Rounded.CheckCircle else Icons.Rounded.CardGiftcard,
                            contentDescription = "Day $dayNum",
                            tint = if (claimed) EmeraldTop else ArcadeGoldTop,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = ArcadeGoldTop, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("+$coins", style = MaterialTheme.typography.titleMedium, color = TextLight)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Diamond, contentDescription = null, tint = DiamondCyan, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("+$gems", style = MaterialTheme.typography.bodyMedium, color = DiamondCyan)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        ArcadeButton(
            text = if (canClaimToday) "CLAIM TODAY'S REWARD" else "CLAIMED TODAY — COME BACK TOMORROW",
            icon = Icons.Rounded.CardGiftcard,
            style = if (canClaimToday) ArcadeButtonStyle.GREEN else ArcadeButtonStyle.BLUE,
            enabled = canClaimToday,
            onClick = onClaim,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            testTag = "claim_daily_reward_button"
        )
    }
}
