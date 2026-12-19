package com.example

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.GameScreen
import com.example.model.GameplayPhase
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.DailyRewardsScreen
import com.example.ui.screens.GameplayScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.LevelSelectionScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.ModeSelectionScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.HexaBallTheme
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.SpaceCard
import com.example.ui.theme.TextWhite
import com.example.viewmodel.GameViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    private var gameViewModel: GameViewModel? = null
    private var wentToBackground = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            HexaBallTheme {
                val vm: GameViewModel = viewModel()
                gameViewModel = vm
                HexaBallApp(vm)
            }
        }
    }

    override fun onStop() {
        super.onStop()
        wentToBackground = true
    }

    override fun onStart() {
        super.onStart()
        if (wentToBackground) {
            wentToBackground = false
            gameViewModel?.onAppForegrounded(this)
        }
    }

    override fun onPause() {
        super.onPause()
        gameViewModel?.let { vm ->
            vm.soundManager.stopAmbientMusic()
            if (vm.screen.value == GameScreen.GAMEPLAY && vm.phase.value == GameplayPhase.PLAYING) {
                vm.pauseGame()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        gameViewModel?.let { vm ->
            if (vm.save.value.musicEnabled && vm.screen.value != GameScreen.SPLASH) {
                vm.soundManager.startAmbientMusic()
            }
        }
    }
}

@Composable
private fun HexaBallApp(vm: GameViewModel) {
    val screen by vm.screen.collectAsStateWithLifecycle()
    val save by vm.save.collectAsStateWithLifecycle()
    val mode by vm.activeMode.collectAsStateWithLifecycle()
    val level by vm.currentLevel.collectAsStateWithLifecycle()
    val world by vm.world.collectAsStateWithLifecycle()
    val phase by vm.phase.collectAsStateWithLifecycle()
    val result by vm.result.collectAsStateWithLifecycle()
    val toast by vm.toastMessage.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val activity = context as? Activity

    // Handle Android back button properly on every secondary screen
    BackHandler(enabled = screen != GameScreen.MAIN_MENU && screen != GameScreen.SPLASH) {
        vm.navigateBack()
    }

    // Auto-dismiss floating toast notifications
    LaunchedEffect(toast) {
        if (toast != null) {
            delay(2200)
            vm.clearToast()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (screen) {
            GameScreen.SPLASH -> SplashScreen(
                onFinished = { vm.finishSplash(activity) }
            )
            GameScreen.MAIN_MENU -> MainMenuScreen(
                save = save,
                dailyRewardAvailable = vm.canClaimDailyReward(),
                onPlayClick = { vm.startClassic(save.unlockedLevel) },
                onClassicClick = { vm.startClassic(save.unlockedLevel) },
                onTimeAttackClick = { vm.startTimeAttack(1) },
                onEndlessClick = { vm.startEndless() },
                onNavigate = vm::navigateTo,
                onFreeCoinsClick = { vm.watchAdForFreeCoins(activity) }
            )
            GameScreen.MODE_SELECTION -> ModeSelectionScreen(
                save = save,
                adManager = vm.adManager,
                onBack = vm::navigateBack,
                onSelectClassic = { vm.startClassic(save.unlockedLevel) },
                onSelectTimeAttack = { vm.startTimeAttack(1) },
                onSelectEndless = { vm.startEndless() }
            )
            GameScreen.LEVEL_SELECTION -> LevelSelectionScreen(
                save = save,
                onBack = vm::navigateBack,
                onSelectLevel = { lvl -> vm.startClassic(lvl) }
            )
            GameScreen.GAMEPLAY -> GameplayScreen(
                mode = mode,
                level = level,
                world = world,
                save = save,
                phase = phase,
                result = result,
                onStepPhysics = vm::stepPhysics,
                onPause = vm::pauseGame,
                onResume = vm::resumeGame,
                onRestart = { vm.restartLevel(activity) },
                onSettings = vm::openSettingsFromPause,
                onHome = { vm.goHomeFromGame(activity) },
                onNextLevel = { vm.nextLevel(activity) },
                onShare = { score ->
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(
                            Intent.EXTRA_TEXT,
                            context.getString(R.string.share_score_template, score)
                        )
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share Score"))
                },
                onReviveAd = { vm.watchAdToRevive(activity) },
                onDoubleCoinsAd = { vm.watchAdForDoubleCoins(activity) },
                onToggleMusic = vm::toggleMusic,
                onToggleSfx = vm::toggleSfx
            )
            GameScreen.SHOP -> ShopScreen(
                save = save,
                onBack = vm::navigateBack,
                onBuyOrEquipBall = vm::buyOrEquipBall,
                onBuyOrEquipTrail = vm::buyOrEquipTrail,
                onBuyOrEquipTheme = vm::buyOrEquipTheme,
                onFreeCoinsAd = { vm.watchAdForFreeCoins(activity) }
            )
            GameScreen.DAILY_REWARDS -> DailyRewardsScreen(
                save = save,
                canClaim = vm.canClaimDailyReward(),
                nextDayIndex = vm.nextDailyDayIndex(),
                onClaim = vm::claimDailyReward,
                onBack = vm::navigateBack
            )
            GameScreen.SETTINGS -> SettingsScreen(
                save = save,
                onBack = vm::navigateBack,
                onToggleMusic = vm::toggleMusic,
                onToggleSfx = vm::toggleSfx,
                onToggleVibration = vm::toggleVibration,
                onSensitivityChange = vm::setSensitivity,
                onGraphicsQuality = vm::setGraphicsQuality,
                onLanguageChange = vm::setLanguage
            )
            GameScreen.LEADERBOARD -> LeaderboardScreen(
                save = save,
                onBack = vm::navigateBack
            )
            GameScreen.ACHIEVEMENTS -> AchievementsScreen(
                save = save,
                progressProvider = vm::achievementProgress,
                onClaim = vm::claimAchievement,
                onBack = vm::navigateBack
            )
        }

        // Sleek floating neon toast notification
        AnimatedVisibility(
            visible = toast != null,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 12.dp, start = 24.dp, end = 24.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(SpaceCard.copy(alpha = 0.96f))
                    .border(1.5.dp, NeonCyan.copy(alpha = 0.85f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Text(
                    text = toast.orEmpty(),
                    color = TextWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
            }
        }
    }
}
