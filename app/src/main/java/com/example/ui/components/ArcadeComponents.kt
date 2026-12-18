package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ArcadeGoldBottom
import com.example.ui.theme.ArcadeGoldTop
import com.example.ui.theme.ArcadeOrange
import com.example.ui.theme.CobaltBright
import com.example.ui.theme.CobaltDeep
import com.example.ui.theme.CobaltMid
import com.example.ui.theme.CrimsonBottom
import com.example.ui.theme.CrimsonTop
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.EmeraldBottom
import com.example.ui.theme.EmeraldTop
import com.example.ui.theme.SkyRim
import com.example.ui.theme.SurfaceCardBlue
import com.example.ui.theme.TextLight

enum class ArcadeButtonStyle {
    GOLD, BLUE, GREEN, RED
}

@Composable
fun ArcadeButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    style: ArcadeButtonStyle = ArcadeButtonStyle.BLUE,
    enabled: Boolean = true,
    testTag: String = ""
) {
    val (topColor, bottomColor, borderColor, textColor) = when (style) {
        ArcadeButtonStyle.GOLD -> listOf(ArcadeGoldTop, ArcadeGoldBottom, Color(0xFFFFF3C4), CobaltDeep)
        ArcadeButtonStyle.GREEN -> listOf(EmeraldTop, EmeraldBottom, Color(0xFFBBF7D0), Color(0xFF052E16))
        ArcadeButtonStyle.RED -> listOf(CrimsonTop, CrimsonBottom, Color(0xFFFECACA), TextLight)
        ArcadeButtonStyle.BLUE -> listOf(CobaltBright, CobaltMid, SkyRim, TextLight)
    }

    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = modifier
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .heightIn(min = 48.dp)
            .shadow(6.dp, shape)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    if (enabled) listOf(topColor, bottomColor)
                    else listOf(Color(0xFF475569), Color(0xFF334155))
                )
            )
            .border(2.dp, if (enabled) borderColor.copy(alpha = 0.75f) else Color(0xFF64748B), shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (enabled) textColor else Color(0xFFCBD5E1),
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (enabled) textColor else Color(0xFFCBD5E1),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun CurrencyPill(
    coins: Int,
    gems: Int,
    onSettingsClick: (() -> Unit)? = null,
    onCoinsClick: (() -> Unit)? = null
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(SurfaceCardBlue)
                .border(1.5.dp, SkyRim.copy(alpha = 0.6f), RoundedCornerShape(24.dp))
                .then(if (onCoinsClick != null) Modifier.clickable(onClick = onCoinsClick) else Modifier)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.MonetizationOn, contentDescription = "Coins", tint = ArcadeGoldTop, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = coins.toString(), style = MaterialTheme.typography.titleMedium, color = TextLight)
        }

        Row(
            modifier = Modifier
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(SurfaceCardBlue)
                .border(1.5.dp, SkyRim.copy(alpha = 0.6f), RoundedCornerShape(24.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.Diamond, contentDescription = "Gems", tint = DiamondCyan, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = gems.toString(), style = MaterialTheme.typography.titleMedium, color = TextLight)
        }

        if (onSettingsClick != null) {
            IconButton(
                onClick = onSettingsClick,
                modifier = Modifier
                    .testTag("top_settings_button")
                    .clip(CircleShape)
                    .background(SurfaceCardBlue)
                    .border(1.5.dp, SkyRim.copy(alpha = 0.6f), CircleShape)
            ) {
                Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = TextLight, modifier = Modifier.size(24.dp))
            }
        }
    }
}

@Composable
fun ScreenHeaderBar(
    title: String,
    coins: Int,
    gems: Int,
    onBack: () -> Unit,
    onCoinsClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .testTag("back_button")
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.verticalGradient(listOf(CobaltBright, CobaltMid)))
                    .border(2.dp, SkyRim.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = TextLight, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(SurfaceCardBlue)
                    .border(1.5.dp, SkyRim.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(text = title, style = MaterialTheme.typography.headlineMedium, color = TextLight)
            }
        }
        CurrencyPill(coins = coins, gems = gems, onCoinsClick = onCoinsClick)
    }
}

@Composable
fun StatBarRow(
    label: String,
    fraction: Float,
    tier: Int,
    icon: ImageVector,
    upgradeCost: Int?,
    canAfford: Boolean,
    onUpgrade: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(icon, contentDescription = null, tint = SkyRim, modifier = Modifier.size(18.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = TextLight)
                Text("Lv $tier/5", style = MaterialTheme.typography.bodyMedium, color = ArcadeGoldTop, fontSize = 11.sp)
            }
            Spacer(modifier = Modifier.height(3.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(CobaltDeep)
                    .border(1.dp, SkyRim.copy(alpha = 0.35f), RoundedCornerShape(5.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction.coerceIn(0.08f, 1f))
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(Brush.horizontalGradient(listOf(EmeraldBottom, EmeraldTop)))
                )
            }
        }
        if (onUpgrade != null && upgradeCost != null) {
            ArcadeButton(
                text = if (tier >= 5) "MAX" else "$upgradeCost",
                onClick = onUpgrade,
                enabled = tier < 5 && canAfford,
                style = if (tier >= 5) ArcadeButtonStyle.BLUE else ArcadeButtonStyle.GREEN,
                modifier = Modifier.height(48.dp)
            )
        }
    }
}
