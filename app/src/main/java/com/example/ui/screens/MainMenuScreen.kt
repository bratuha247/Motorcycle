package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PlayerPreferences
import com.example.ui.AppScreen
import com.example.ui.components.ArcadeButton
import com.example.ui.components.ArcadeButtonStyle
import com.example.ui.components.CurrencyPill
import com.example.ui.theme.ArcadeGoldBottom
import com.example.ui.theme.ArcadeGoldTop
import com.example.ui.theme.CobaltBright
import com.example.ui.theme.CobaltDeep
import com.example.ui.theme.SkyRim
import com.example.ui.theme.SurfaceCardBlue
import com.example.ui.theme.TextLight
import com.example.ui.theme.TextMuted

@Composable
fun MainMenuScreen(
    prefs: PlayerPreferences,
    canClaimDaily: Boolean,
    onPlay: () -> Unit,
    onNavigate: (AppScreen) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        // Top-Left: Arcade Logo Banner
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.horizontalGradient(listOf(CobaltDeep.copy(alpha = 0.85f), Color.Transparent)))
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Text(
                text = "BIKE RACE",
                style = MaterialTheme.typography.displayMedium.copy(
                    fontSize = 36.sp,
                    fontStyle = FontStyle.Italic
                ),
                color = ArcadeGoldTop
            )
            Text(
                text = "MOTORCYCLE GAMES",
                style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.sp),
                color = TextLight
            )
        }

        // Top-Right: Currency & Quick Settings
        Box(modifier = Modifier.align(Alignment.TopEnd)) {
            CurrencyPill(
                coins = prefs.coins,
                gems = prefs.gems,
                onCoinsClick = { onNavigate(AppScreen.SHOP) },
                onSettingsClick = { onNavigate(AppScreen.SETTINGS) }
            )
        }

        // Bottom-Left: Player Profile Badge
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .testTag("profile_badge_button")
                .clip(RoundedCornerShape(16.dp))
                .background(SurfaceCardBlue)
                .border(1.5.dp, SkyRim.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                .clickable { onNavigate(AppScreen.SETTINGS) }
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(CobaltBright, CobaltDeep)))
                    .border(2.dp, ArcadeGoldTop, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Person, contentDescription = "Player Profile", tint = TextLight, modifier = Modifier.size(26.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text("Rider Level ${prefs.playerLevel}", style = MaterialTheme.typography.titleMedium, color = TextLight)
                Text("${prefs.totalWins} Wins • ${prefs.totalFlips} Flips", style = MaterialTheme.typography.bodyMedium, color = TextMuted, fontSize = 11.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .width(120.dp)
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(CobaltDeep)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(prefs.levelProgressFraction.coerceIn(0.08f, 1f))
                            .fillMaxHeight()
                            .background(Brush.horizontalGradient(listOf(ArcadeGoldBottom, ArcadeGoldTop)))
                    )
                }
            }
        }

        // Right-Side Main Navigation Stack + Bottom Row
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(top = 42.dp)
                .width(280.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.End
        ) {
            ArcadeButton(
                text = stringResource(R.string.action_play),
                icon = Icons.Rounded.PlayArrow,
                style = ArcadeButtonStyle.GOLD,
                onClick = onPlay,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                testTag = "play_button"
            )
            ArcadeButton(
                text = stringResource(R.string.action_garage),
                icon = Icons.Rounded.DirectionsBike,
                style = ArcadeButtonStyle.BLUE,
                onClick = { onNavigate(AppScreen.GARAGE) },
                modifier = Modifier.fillMaxWidth(),
                testTag = "garage_button"
            )
            ArcadeButton(
                text = stringResource(R.string.action_shop),
                icon = Icons.Rounded.ShoppingCart,
                style = ArcadeButtonStyle.BLUE,
                onClick = { onNavigate(AppScreen.SHOP) },
                modifier = Modifier.fillMaxWidth(),
                testTag = "shop_button"
            )
            ArcadeButton(
                text = stringResource(R.string.action_worlds),
                icon = Icons.Rounded.Public,
                style = ArcadeButtonStyle.BLUE,
                onClick = { onNavigate(AppScreen.WORLDS) },
                modifier = Modifier.fillMaxWidth(),
                testTag = "worlds_button"
            )
            ArcadeButton(
                text = stringResource(R.string.action_achievements),
                icon = Icons.Rounded.EmojiEvents,
                style = ArcadeButtonStyle.BLUE,
                onClick = { onNavigate(AppScreen.ACHIEVEMENTS) },
                modifier = Modifier.fillMaxWidth(),
                testTag = "achievements_button"
            )
        }

        // Bottom-Center Utility Bar (Daily Rewards, AI Audio, Settings)
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(start = 110.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ArcadeButton(
                text = if (canClaimDaily) "DAILY !" else "DAILY",
                icon = Icons.Rounded.CardGiftcard,
                style = if (canClaimDaily) ArcadeButtonStyle.GREEN else ArcadeButtonStyle.BLUE,
                onClick = { onNavigate(AppScreen.DAILY_REWARDS) },
                testTag = "daily_rewards_button"
            )
            ArcadeButton(
                text = stringResource(R.string.action_ai_studio),
                icon = Icons.Rounded.GraphicEq,
                style = ArcadeButtonStyle.BLUE,
                onClick = { onNavigate(AppScreen.AI_AUDIO_STUDIO) },
                testTag = "ai_audio_button"
            )
            ArcadeButton(
                text = stringResource(R.string.action_settings),
                icon = Icons.Rounded.Settings,
                style = ArcadeButtonStyle.GOLD,
                onClick = { onNavigate(AppScreen.SETTINGS) },
                testTag = "settings_button"
            )
        }
    }
}
