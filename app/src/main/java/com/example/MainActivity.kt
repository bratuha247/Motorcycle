package com.example

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.FragmentContainerView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.badlogic.gdx.backends.android.AndroidFragmentApplication
import com.example.game.GdxGameFragment
import com.example.ui.AppScreen
import com.example.ui.MainViewModel
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.AiAudioStudioScreen
import com.example.ui.screens.DailyRewardsScreen
import com.example.ui.screens.GameplayHudOverlay
import com.example.ui.screens.GarageScreen
import com.example.ui.screens.LevelSelectScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.SettingsAndProfileScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.WorldsScreen
import com.example.ui.theme.ArcadeGoldTop
import com.example.ui.theme.BikeRaceTheme
import com.example.ui.theme.SurfaceCardBlue
import com.example.ui.theme.TextLight
import kotlinx.coroutines.delay

class MainActivity : FragmentActivity(), AndroidFragmentApplication.Callbacks {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // Ensure ViewModel & BikeRaceGdxGame exist before attaching GdxGameFragment
        val vm = viewModel

        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.navigationBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }

        val gdxContainerId = View.generateViewId()
        val root = FrameLayout(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        val gdxContainer = FragmentContainerView(this).apply {
            id = gdxContainerId
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }
        root.addView(gdxContainer)

        val composeOverlay = ComposeView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                BikeRaceTheme {
                    BikeRaceAppOverlay(activity = this@MainActivity, viewModel = vm)
                }
            }
        }
        root.addView(composeOverlay)
        setContentView(root)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(gdxContainerId, GdxGameFragment())
                .commitNow()
        }
    }

    override fun exit() {
        finish()
    }
}

@Composable
private fun BikeRaceAppOverlay(activity: MainActivity, viewModel: MainViewModel) {
    val screen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val prefs by viewModel.playerPrefs.collectAsStateWithLifecycle()
    val levels by viewModel.levels.collectAsStateWithLifecycle()
    val bikes by viewModel.bikes.collectAsStateWithLifecycle()
    val ownedItems by viewModel.ownedItems.collectAsStateWithLifecycle()
    val achievements by viewModel.achievements.collectAsStateWithLifecycle()
    val selectedWorldId by viewModel.selectedWorldId.collectAsStateWithLifecycle()
    val garageBikeId by viewModel.garageBikeId.collectAsStateWithLifecycle()
    val shopCategory by viewModel.shopCategory.collectAsStateWithLifecycle()
    val hud by viewModel.hudSnapshot.collectAsStateWithLifecycle()
    val bannerMessage by viewModel.bannerMessage.collectAsStateWithLifecycle()
    val doubleRewardClaimed by viewModel.doubleRewardClaimed.collectAsStateWithLifecycle()
    val isAdReady by viewModel.adManager.isRewardedReady.collectAsStateWithLifecycle()

    LaunchedEffect(bannerMessage) {
        if (bannerMessage != null) {
            delay(2800L)
            viewModel.dismissBanner()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (screen) {
            AppScreen.MAIN_MENU -> MainMenuScreen(
                prefs = prefs,
                canClaimDaily = viewModel.canClaimDailyToday(),
                onPlay = { viewModel.startQuickPlay() },
                onNavigate = { viewModel.navigateTo(it) }
            )
            AppScreen.WORLDS -> WorldsScreen(
                prefs = prefs,
                levels = levels,
                onSelectWorld = { viewModel.openWorldLevels(it) },
                onBack = { viewModel.navigateTo(AppScreen.MAIN_MENU) }
            )
            AppScreen.LEVEL_SELECT -> LevelSelectScreen(
                worldId = selectedWorldId,
                prefs = prefs,
                levels = levels,
                onStartLevel = { viewModel.startLevel(it) },
                onBack = { viewModel.navigateTo(AppScreen.WORLDS) }
            )
            AppScreen.GARAGE -> GarageScreen(
                prefs = prefs,
                bikes = bikes,
                selectedBikeId = garageBikeId,
                upgradeCostProvider = { id, tier -> viewModel.upgradeCost(id, tier) },
                onSelectBike = { viewModel.selectGarageBike(it) },
                onBuyOrEquip = { viewModel.buyOrEquipGarageBike(it) },
                onUpgradeStat = { id, stat -> viewModel.upgradeGarageStat(id, stat) },
                onBack = { viewModel.navigateTo(AppScreen.MAIN_MENU) }
            )
            AppScreen.SHOP -> ShopScreen(
                prefs = prefs,
                bikes = bikes,
                ownedItems = ownedItems,
                activeCategory = shopCategory,
                onSelectCategory = { viewModel.setShopCategory(it) },
                onBuyOrEquipBike = { viewModel.buyOrEquipGarageBike(it) },
                onBuyOrEquipItem = { viewModel.buyOrEquipShopItem(it) },
                onWatchAdForCoins = { viewModel.watchShopAdForCoins(activity) },
                onBack = { viewModel.navigateTo(AppScreen.MAIN_MENU) }
            )
            AppScreen.ACHIEVEMENTS -> AchievementsScreen(
                prefs = prefs,
                progressList = achievements,
                onClaim = { viewModel.claimAchievement(it) },
                onBack = { viewModel.navigateTo(AppScreen.MAIN_MENU) }
            )
            AppScreen.DAILY_REWARDS -> DailyRewardsScreen(
                prefs = prefs,
                canClaimToday = viewModel.canClaimDailyToday(),
                onClaim = { viewModel.claimDailyReward() },
                onBack = { viewModel.navigateTo(AppScreen.MAIN_MENU) }
            )
            AppScreen.SETTINGS -> SettingsAndProfileScreen(
                prefs = prefs,
                levels = levels,
                bikes = bikes,
                onMusicChanged = { viewModel.setMusicEnabled(it) },
                onSfxChanged = { viewModel.setSfxEnabled(it) },
                onVibrationChanged = { viewModel.setVibrationEnabled(it) },
                onTiltChanged = { viewModel.setTiltEnabled(it) },
                onLanguageChanged = { viewModel.setLanguage(it) },
                onResetProgress = { viewModel.resetProgress() },
                onBack = { viewModel.navigateTo(AppScreen.MAIN_MENU) }
            )
            AppScreen.AI_AUDIO_STUDIO -> AiAudioStudioScreen(
                prefs = prefs,
                presets = viewModel.getMusicPresets(),
                announcerSamples = viewModel.getAnnouncerSamples(),
                onSelectMusicPreset = { viewModel.setAiMusicPreset(it) },
                onToggleAnnouncer = { viewModel.setAiAnnouncerVoice(it) },
                onPreviewLine = { viewModel.previewAnnouncerLine(it) },
                onBack = { viewModel.navigateTo(AppScreen.MAIN_MENU) }
            )
            AppScreen.GAMEPLAY -> GameplayHudOverlay(
                hud = hud,
                prefs = prefs,
                doubleRewardClaimed = doubleRewardClaimed,
                isAdReady = isAdReady,
                onAccelerateChanged = { viewModel.gdxGame.inputAccelerate = it },
                onBrakeChanged = { viewModel.gdxGame.inputBrake = it },
                onLeanBackChanged = { viewModel.gdxGame.inputLeanBack = it },
                onLeanForwardChanged = { viewModel.gdxGame.inputLeanForward = it },
                onPause = { viewModel.gdxGame.pauseRace() },
                onResume = { viewModel.gdxGame.resumeRace() },
                onWatchAdRevive = { viewModel.watchAdToRevive(activity) },
                onWatchAdDoubleReward = { viewModel.watchAdForDoubleReward(activity) },
                onRestart = { viewModel.restartCurrentLevel() },
                onNextLevel = { viewModel.nextLevelAfterVictory(activity) },
                onHome = { viewModel.returnHomeFromRace() }
            )
        }

        // Non-blocking toast banner
        AnimatedVisibility(
            visible = bannerMessage != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 18.dp)
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(SurfaceCardBlue)
                    .border(2.dp, ArcadeGoldTop, RoundedCornerShape(14.dp))
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Info, contentDescription = null, tint = ArcadeGoldTop)
                Spacer(modifier = Modifier.width(8.dp))
                Text(bannerMessage.orEmpty(), style = MaterialTheme.typography.titleMedium, color = TextLight)
            }
        }
    }
}
