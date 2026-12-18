package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.BikeProgressEntity
import com.example.data.LevelRecordEntity
import com.example.data.PlayerPreferences
import com.example.ui.components.ArcadeButton
import com.example.ui.components.ArcadeButtonStyle
import com.example.ui.components.ScreenHeaderBar
import com.example.ui.theme.ArcadeGoldTop
import com.example.ui.theme.CobaltDeep
import com.example.ui.theme.CobaltMid
import com.example.ui.theme.EmeraldTop
import com.example.ui.theme.SkyRim
import com.example.ui.theme.SurfaceCardBlue
import com.example.ui.theme.TextLight
import com.example.ui.theme.TextMuted

@Composable
fun SettingsAndProfileScreen(
    prefs: PlayerPreferences,
    levels: List<LevelRecordEntity>,
    bikes: List<BikeProgressEntity>,
    onMusicChanged: (Boolean) -> Unit,
    onSfxChanged: (Boolean) -> Unit,
    onVibrationChanged: (Boolean) -> Unit,
    onTiltChanged: (Boolean) -> Unit,
    onLanguageChanged: (String) -> Unit,
    onResetProgress: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var showResetConfirm by remember { mutableStateOf(false) }
    var showPrivacyPolicy by remember { mutableStateOf(false) }
    val languages = listOf("English", "Español", "Français", "Deutsch")

    val totalStars = levels.sumOf { it.stars }
    val levelsCleared = levels.count { it.completed }
    val bikesUnlocked = bikes.count { it.unlocked }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(CobaltDeep, CobaltMid, CobaltDeep)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp)
    ) {
        ScreenHeaderBar(title = "SETTINGS & PROFILE", coins = prefs.coins, gems = prefs.gems, onBack = onBack)
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Left: Controls & Audio Settings matching storyboard
            Column(
                modifier = Modifier
                    .weight(1.2f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(18.dp))
                    .background(SurfaceCardBlue)
                    .border(2.dp, SkyRim.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SettingToggleRow(Icons.Rounded.MusicNote, "Music", prefs.musicEnabled, onMusicChanged, "toggle_music")
                SettingToggleRow(Icons.AutoMirrored.Rounded.VolumeUp, "Sound Effects", prefs.sfxEnabled, onSfxChanged, "toggle_sfx")
                SettingToggleRow(Icons.Rounded.Vibration, "Vibration", prefs.vibrationEnabled, onVibrationChanged, "toggle_vibration")
                SettingToggleRow(Icons.Rounded.ScreenRotation, "Device Tilt Controls", prefs.tiltControlsEnabled, onTiltChanged, "toggle_tilt")

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CobaltDeep)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Language, contentDescription = null, tint = SkyRim, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Language", style = MaterialTheme.typography.titleMedium, color = TextLight)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = {
                            val idx = (languages.indexOf(prefs.language) - 1 + languages.size) % languages.size
                            onLanguageChanged(languages[idx])
                        }) {
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Prev language", tint = TextLight)
                        }
                        Text(prefs.language, style = MaterialTheme.typography.titleMedium, color = ArcadeGoldTop)
                        IconButton(onClick = {
                            val idx = (languages.indexOf(prefs.language) + 1) % languages.size
                            onLanguageChanged(languages[idx])
                        }) {
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next language", tint = TextLight)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ArcadeButton(
                        text = "RESET PROGRESS",
                        icon = Icons.Rounded.RestartAlt,
                        style = ArcadeButtonStyle.BLUE,
                        onClick = { showResetConfirm = true },
                        modifier = Modifier.weight(1f),
                        testTag = "reset_progress_button"
                    )
                    ArcadeButton(
                        text = "PRIVACY POLICY",
                        icon = Icons.Rounded.Policy,
                        style = ArcadeButtonStyle.GOLD,
                        onClick = { showPrivacyPolicy = true },
                        modifier = Modifier.weight(1f),
                        testTag = "privacy_policy_button"
                    )
                }
            }

            // Right: Rider Profile & Lifetime Telemetry Card
            Column(
                modifier = Modifier
                    .weight(0.9f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(18.dp))
                    .background(SurfaceCardBlue)
                    .border(2.dp, ArcadeGoldTop.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Person, contentDescription = "Rider Profile", tint = ArcadeGoldTop, modifier = Modifier.size(34.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("RIDER PROFILE", style = MaterialTheme.typography.titleLarge, color = ArcadeGoldTop)
                        Text("Level ${prefs.playerLevel} • ${prefs.xp} XP", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                    }
                }

                ProfileStatLine("Levels Completed", "$levelsCleared / 100")
                ProfileStatLine("Total Stars Earned", "$totalStars / 300")
                ProfileStatLine("Motorcycles Unlocked", "$bikesUnlocked / 15")
                ProfileStatLine("Backflips / Frontflips", "${prefs.totalBackflips} / ${prefs.totalFrontflips}")
                ProfileStatLine("Wheelie Distance", "${prefs.totalWheelieMeters} m")
                ProfileStatLine("Total Wins / Crashes", "${prefs.totalWins} / ${prefs.totalCrashes}")
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset All Progress?") },
            text = { Text("This clears all unlocked levels, motorcycles, coins, and achievements locally on this device.") },
            confirmButton = {
                TextButton(onClick = {
                    showResetConfirm = false
                    onResetProgress()
                }) { Text("Reset", color = ArcadeGoldTop) }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Cancel") }
            }
        )
    }

    if (showPrivacyPolicy) {
        AlertDialog(
            onDismissRequest = { showPrivacyPolicy = false },
            title = { Text("Privacy Policy") },
            text = {
                Text(
                    "Bike Race stores all gameplay progress, levels, motorcycles, and preferences locally on your device. " +
                        "Rewarded and interstitial advertisements are provided by Google AdMob when network connectivity is available."
                )
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyPolicy = false }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun SettingToggleRow(
    icon: ImageVector,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CobaltDeep)
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = SkyRim, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text(label, style = MaterialTheme.typography.titleMedium, color = TextLight)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(checkedThumbColor = TextLight, checkedTrackColor = EmeraldTop)
        )
    }
}

@Composable
private fun ProfileStatLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(CobaltDeep)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextMuted)
        Text(value, style = MaterialTheme.typography.titleMedium, color = TextLight)
    }
}
