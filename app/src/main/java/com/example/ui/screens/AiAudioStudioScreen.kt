package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.AnnouncerSample
import com.example.audio.SynthMusicPreset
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
fun AiAudioStudioScreen(
    prefs: PlayerPreferences,
    presets: List<SynthMusicPreset>,
    announcerSamples: List<AnnouncerSample>,
    onSelectMusicPreset: (String) -> Unit,
    onToggleAnnouncer: (Boolean) -> Unit,
    onPreviewLine: (String) -> Unit,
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
        ScreenHeaderBar(title = "AUDIO & ANNOUNCER STUDIO", coins = prefs.coins, gems = prefs.gems, onBack = onBack)
        Spacer(modifier = Modifier.height(8.dp))

        // Honest notice when Firebase AI Logic is disabled
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(SurfaceCardBlue)
                .border(1.5.dp, ArcadeGoldTop.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.Info, contentDescription = null, tint = ArcadeGoldTop, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.msg_ai_requires_firebase),
                style = MaterialTheme.typography.bodyMedium,
                color = TextLight,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left: Synth Soundtrack Presets
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SurfaceCardBlue)
                    .border(1.5.dp, SkyRim.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                    .padding(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = ArcadeGoldTop)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Race Soundtrack Synth Presets", style = MaterialTheme.typography.titleLarge, color = TextLight)
                }
                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(presets) { preset ->
                        val active = prefs.aiMusicPresetId == preset.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(CobaltDeep)
                                .border(1.5.dp, if (active) EmeraldTop else SkyRim.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                .clickable { onSelectMusicPreset(preset.id) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(preset.title, style = MaterialTheme.typography.titleMedium, color = TextLight)
                                Text("${preset.mood} • ${preset.bpm} BPM", style = MaterialTheme.typography.bodyMedium, color = TextMuted, fontSize = 11.sp)
                            }
                            if (active) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "Active", tint = EmeraldTop)
                            }
                        }
                    }
                }
            }

            // Right: Race Announcer Voice Samples
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SurfaceCardBlue)
                    .border(1.5.dp, SkyRim.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, tint = ArcadeGoldTop)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Race Announcer Voice", style = MaterialTheme.typography.titleLarge, color = TextLight)
                    }
                    Switch(
                        checked = prefs.aiAnnouncerVoiceOn,
                        onCheckedChange = onToggleAnnouncer,
                        colors = SwitchDefaults.colors(checkedTrackColor = EmeraldTop)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(announcerSamples) { sample ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(CobaltDeep)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(sample.label, style = MaterialTheme.typography.titleMedium, color = ArcadeGoldTop)
                                Text("\"${sample.script}\"", style = MaterialTheme.typography.bodyMedium, color = TextMuted, fontSize = 11.sp)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            ArcadeButton(
                                text = "TEST",
                                icon = Icons.Rounded.PlayArrow,
                                style = ArcadeButtonStyle.BLUE,
                                onClick = { onPreviewLine(sample.script) }
                            )
                        }
                    }
                }
            }
        }
    }
}
