package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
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
import androidx.compose.material.icons.automirrored.rounded.RotateLeft
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PlayerPreferences
import com.example.model.GameMode
import com.example.model.LevelCatalog
import com.example.model.RaceHudSnapshot
import com.example.ui.components.ArcadeButton
import com.example.ui.components.ArcadeButtonStyle
import com.example.ui.theme.ArcadeGoldBottom
import com.example.ui.theme.ArcadeGoldTop
import com.example.ui.theme.CobaltBright
import com.example.ui.theme.CobaltDeep
import com.example.ui.theme.CobaltMid
import com.example.ui.theme.CrimsonBottom
import com.example.ui.theme.CrimsonTop
import com.example.ui.theme.EmeraldBottom
import com.example.ui.theme.EmeraldTop
import com.example.ui.theme.SkyRim
import com.example.ui.theme.SurfaceCardBlue
import com.example.ui.theme.SurfaceDarkGlass
import com.example.ui.theme.TextLight
import com.example.ui.theme.TextMuted

@Composable
fun GameplayHudOverlay(
    hud: RaceHudSnapshot,
    prefs: PlayerPreferences,
    doubleRewardClaimed: Boolean,
    isAdReady: Boolean,
    onAccelerateChanged: (Boolean) -> Unit,
    onBrakeChanged: (Boolean) -> Unit,
    onLeanBackChanged: (Boolean) -> Unit,
    onLeanForwardChanged: (Boolean) -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onWatchAdRevive: () -> Unit,
    onWatchAdDoubleReward: () -> Unit,
    onRestart: () -> Unit,
    onNextLevel: () -> Unit,
    onHome: () -> Unit
) {
    BackHandler {
        when (hud.mode) {
            GameMode.RACING -> onPause()
            GameMode.PAUSED -> onResume()
            else -> onHome()
        }
    }

    val levelDef = remember(hud.levelId) { LevelCatalog.getLevel(hud.levelId) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        // TOP HUD BAR
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Pause + Level Info
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                IconButton(
                    onClick = onPause,
                    modifier = Modifier
                        .testTag("pause_button")
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.verticalGradient(listOf(CobaltBright, CobaltMid)))
                        .border(2.dp, SkyRim.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                ) {
                    Icon(Icons.Rounded.Pause, contentDescription = "Pause", tint = TextLight, modifier = Modifier.size(26.dp))
                }

                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceDarkGlass)
                        .border(1.dp, SkyRim.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "Level ${hud.levelId} • ${levelDef.title}",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextLight
                    )
                    Text(
                        text = String.format("%.1fs  •  %d km/h", hud.elapsedSec, hud.speedKmh),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                }
            }

            // Center: Live 3-Star Pace + Track Progress
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                val projStars = when {
                    hud.elapsedSec <= levelDef.parTimeThreeStarsSec -> 3
                    hud.elapsedSec <= levelDef.parTimeTwoStarsSec -> 2
                    else -> 1
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(3) { i ->
                        Icon(
                            imageVector = if (i < projStars) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                            contentDescription = null,
                            tint = if (i < projStars) ArcadeGoldTop else Color(0xFF94A3B8),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Box(
                    modifier = Modifier
                        .width(150.dp)
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(SurfaceDarkGlass)
                        .border(1.dp, SkyRim.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(hud.progressFraction.coerceIn(0.02f, 1f))
                            .fillMaxHeight()
                            .background(Brush.horizontalGradient(listOf(EmeraldBottom, ArcadeGoldTop)))
                    )
                }
            }

            // Right: Coins & Checkpoints
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(SurfaceDarkGlass)
                    .border(1.5.dp, SkyRim.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.MonetizationOn, contentDescription = "Coins", tint = ArcadeGoldTop, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("${hud.coinsCollected}/${hud.totalLevelCoins}", style = MaterialTheme.typography.titleMedium, color = TextLight)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Flag, contentDescription = "Checkpoints", tint = EmeraldTop, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("${hud.checkpointsReached}/${hud.totalCheckpoints}", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                }
            }
        }

        // STUNT CALLOUT BANNER
        AnimatedVisibility(
            visible = hud.stuntBanner.isNotEmpty() && hud.mode == GameMode.RACING,
            enter = fadeIn(tween(150)),
            exit = fadeOut(tween(250)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 64.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.horizontalGradient(listOf(ArcadeGoldBottom, ArcadeGoldTop)))
                    .border(2.dp, Color.White, RoundedCornerShape(14.dp))
                    .padding(horizontal = 18.dp, vertical = 6.dp)
            ) {
                Text(hud.stuntBanner, style = MaterialTheme.typography.titleLarge, color = CobaltDeep)
            }
        }

        // REVIVE COUNTDOWN OVERLAY (3, 2, 1, GO!)
        if (hud.mode == GameMode.REVIVE_COUNTDOWN) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .background(SurfaceDarkGlass)
                        .border(2.dp, SkyRim, RoundedCornerShape(24.dp))
                        .padding(horizontal = 36.dp, vertical = 20.dp)
                ) {
                    Text("REVIVED AT CHECKPOINT!", style = MaterialTheme.typography.titleLarge, color = EmeraldTop)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (hud.countdownNumber > 0) "${hud.countdownNumber}" else "GO!",
                        style = MaterialTheme.typography.displayMedium.copy(fontSize = 62.sp),
                        color = ArcadeGoldTop
                    )
                }
            }
        }

        // BOTTOM TOUCH CONTROLS (Only during active Racing)
        if (hud.mode == GameMode.RACING) {
            // Left Side: Brake + Lean Back / Lean Forward
            Row(
                modifier = Modifier.align(Alignment.BottomStart),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                HoldPedalButton(
                    label = stringResource(R.string.label_brake),
                    icon = Icons.Rounded.StopCircle,
                    topColor = CrimsonTop,
                    bottomColor = CrimsonBottom,
                    sizeDp = 82,
                    testTag = "brake_pedal",
                    onHoldChanged = onBrakeChanged
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        HoldPedalButton(
                            label = "BACK",
                            icon = Icons.AutoMirrored.Rounded.RotateLeft,
                            topColor = CobaltBright,
                            bottomColor = CobaltMid,
                            sizeDp = 64,
                            testTag = "lean_back_button",
                            onHoldChanged = onLeanBackChanged
                        )
                        HoldPedalButton(
                            label = "FWD",
                            icon = Icons.AutoMirrored.Rounded.RotateRight,
                            topColor = CobaltBright,
                            bottomColor = CobaltMid,
                            sizeDp = 64,
                            testTag = "lean_forward_button",
                            onHoldChanged = onLeanForwardChanged
                        )
                    }
                    if (prefs.tiltControlsEnabled) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(SurfaceDarkGlass)
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.ScreenRotation, contentDescription = null, tint = EmeraldTop, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Tilt Active", style = MaterialTheme.typography.bodyMedium, color = EmeraldTop, fontSize = 10.sp)
                        }
                    }
                }
            }

            // Right Side: Large Accelerate Pedal
            Box(modifier = Modifier.align(Alignment.BottomEnd)) {
                HoldPedalButton(
                    label = stringResource(R.string.label_accelerate),
                    icon = Icons.Rounded.PlayArrow,
                    topColor = EmeraldTop,
                    bottomColor = EmeraldBottom,
                    sizeDp = 92,
                    testTag = "accelerate_pedal",
                    onHoldChanged = onAccelerateChanged
                )
            }
        }

        // PAUSE MODAL
        if (hud.mode == GameMode.PAUSED) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .width(340.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(SurfaceCardBlue)
                        .border(2.dp, SkyRim, RoundedCornerShape(22.dp))
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("PAUSED", style = MaterialTheme.typography.headlineMedium, color = ArcadeGoldTop)
                    Text("Level ${hud.levelId} • ${levelDef.title}", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                    ArcadeButton(text = "RESUME", icon = Icons.Rounded.PlayArrow, style = ArcadeButtonStyle.GREEN, onClick = onResume, modifier = Modifier.fillMaxWidth(), testTag = "resume_button")
                    ArcadeButton(text = stringResource(R.string.action_restart), icon = Icons.Rounded.Refresh, style = ArcadeButtonStyle.BLUE, onClick = onRestart, modifier = Modifier.fillMaxWidth(), testTag = "pause_restart_button")
                    ArcadeButton(text = stringResource(R.string.action_home), icon = Icons.Rounded.Home, style = ArcadeButtonStyle.GOLD, onClick = onHome, modifier = Modifier.fillMaxWidth(), testTag = "pause_home_button")
                }
            }
        }

        // CRASH / GAME OVER MODAL (Storyboard Revive Flow)
        if (hud.mode == GameMode.CRASHED) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.62f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .width(380.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(SurfaceCardBlue)
                        .border(2.5.dp, CrimsonTop, RoundedCornerShape(22.dp))
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(stringResource(R.string.label_game_over), style = MaterialTheme.typography.displayMedium, color = CrimsonTop)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(CobaltDeep)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Level ${hud.levelId}", style = MaterialTheme.typography.titleMedium, color = TextLight)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = ArcadeGoldTop, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("${hud.coinsCollected} Coins", style = MaterialTheme.typography.titleMedium, color = ArcadeGoldTop)
                        }
                    }

                    if (!hud.reviveUsedInRun) {
                        ArcadeButton(
                            text = if (isAdReady) stringResource(R.string.action_watch_revive) else "WATCH VIDEO & REVIVE",
                            icon = Icons.Rounded.PlayCircle,
                            style = ArcadeButtonStyle.GREEN,
                            onClick = onWatchAdRevive,
                            modifier = Modifier.fillMaxWidth().height(54.dp),
                            testTag = "watch_ad_revive_button"
                        )
                        if (!isAdReady) {
                            Text(
                                text = stringResource(R.string.msg_ad_unavailable),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted,
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        Text(
                            text = "Revive already used in this level attempt.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ArcadeGoldTop,
                            textAlign = TextAlign.Center
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ArcadeButton(
                            text = stringResource(R.string.action_restart),
                            icon = Icons.Rounded.Refresh,
                            style = ArcadeButtonStyle.GOLD,
                            onClick = onRestart,
                            modifier = Modifier.weight(1f),
                            testTag = "gameover_restart_button"
                        )
                        ArcadeButton(
                            text = stringResource(R.string.action_home),
                            icon = Icons.Rounded.Home,
                            style = ArcadeButtonStyle.BLUE,
                            onClick = onHome,
                            modifier = Modifier.weight(1f),
                            testTag = "gameover_home_button"
                        )
                    }
                }
            }
        }

        // VICTORY MODAL
        if (hud.mode == GameMode.VICTORY) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.58f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .width(390.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(SurfaceCardBlue)
                        .border(2.5.dp, ArcadeGoldTop, RoundedCornerShape(22.dp))
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(stringResource(R.string.label_victory), style = MaterialTheme.typography.headlineMedium, color = ArcadeGoldTop)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        repeat(3) { idx ->
                            val earned = idx < hud.starsEarned
                            Icon(
                                imageVector = if (earned) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                contentDescription = null,
                                tint = if (earned) ArcadeGoldTop else Color(0xFF64748B),
                                modifier = Modifier.size(44.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(CobaltDeep)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(String.format("Time: %.2fs", hud.elapsedSec), style = MaterialTheme.typography.titleMedium, color = TextLight)
                        Text("+${hud.rewardCoinsEarned} Coins", style = MaterialTheme.typography.titleMedium, color = ArcadeGoldTop)
                    }

                    if (!doubleRewardClaimed) {
                        ArcadeButton(
                            text = "WATCH AD FOR 2X COINS",
                            icon = Icons.Rounded.PlayCircle,
                            style = ArcadeButtonStyle.GREEN,
                            onClick = onWatchAdDoubleReward,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "victory_double_coins_button"
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ArcadeButton(
                            text = stringResource(R.string.action_home),
                            icon = Icons.Rounded.Home,
                            style = ArcadeButtonStyle.BLUE,
                            onClick = onHome,
                            modifier = Modifier.weight(1f),
                            testTag = "victory_home_button"
                        )
                        ArcadeButton(
                            text = "REPLAY",
                            icon = Icons.Rounded.Refresh,
                            style = ArcadeButtonStyle.BLUE,
                            onClick = onRestart,
                            modifier = Modifier.weight(1f),
                            testTag = "victory_replay_button"
                        )
                        ArcadeButton(
                            text = "NEXT",
                            icon = Icons.Rounded.SkipNext,
                            style = ArcadeButtonStyle.GOLD,
                            onClick = onNextLevel,
                            modifier = Modifier.weight(1f),
                            testTag = "victory_next_button"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HoldPedalButton(
    label: String,
    icon: ImageVector,
    topColor: Color,
    bottomColor: Color,
    sizeDp: Int,
    testTag: String,
    onHoldChanged: (Boolean) -> Unit
) {
    var pressed by remember { mutableStateOf(false) }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(sizeDp.dp)
                .testTag(testTag)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        if (pressed) listOf(bottomColor, topColor) else listOf(topColor.copy(alpha = 0.88f), bottomColor.copy(alpha = 0.92f))
                    )
                )
                .border(if (pressed) 3.5.dp else 2.5.dp, Color.White.copy(alpha = 0.85f), CircleShape)
                .pointerInput(Unit) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        pressed = true
                        onHoldChanged(true)
                        waitForUpOrCancellation()
                        pressed = false
                        onHoldChanged(false)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size((sizeDp * 0.48f).dp))
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextLight, fontSize = 10.sp)
    }
}
