package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.RotateLeft
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CatalogData
import com.example.model.GameMode
import com.example.model.GameResult
import com.example.model.GameplayPhase
import com.example.model.LevelConfig
import com.example.model.LiveWorldState
import com.example.model.PlayerSaveState
import com.example.ui.components.HexBackground
import com.example.ui.components.MazeCanvas
import com.example.ui.theme.DangerRed
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.RewardGold
import com.example.ui.theme.SpaceCard
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite

@Composable
fun GameplayScreen(
    mode: GameMode,
    level: LevelConfig,
    world: LiveWorldState,
    save: PlayerSaveState,
    phase: GameplayPhase,
    result: GameResult?,
    onStepPhysics: (dt: Float, rotateDir: Float, swipeDeltaDeg: Float) -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onSettings: () -> Unit,
    onHome: () -> Unit,
    onNextLevel: () -> Unit,
    onShare: (Int) -> Unit,
    onReviveAd: () -> Unit,
    onDoubleCoinsAd: () -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onToggleSfx: (Boolean) -> Unit
) {
    val ballSkin = remember(save.equippedBall) { CatalogData.ballById(save.equippedBall) }
    val trailStyle = remember(save.equippedTrail) { CatalogData.trailById(save.equippedTrail) }
    val theme = remember(save.equippedTheme) { CatalogData.themeById(save.equippedTheme) }

    var holdLeft by remember { mutableStateOf(false) }
    var holdRight by remember { mutableStateOf(false) }
    var pendingSwipeDeg by remember { mutableFloatStateOf(0f) }

    val bestScore = when (mode) {
        GameMode.CLASSIC -> save.bestClassicScore
        GameMode.TIME_ATTACK -> save.bestTimeAttackScore
        GameMode.ENDLESS -> save.bestEndlessScore
    }

    // 60 FPS hardware-synced physics loop
    LaunchedEffect(phase, level.levelNumber, mode) {
        if (phase != GameplayPhase.PLAYING) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                if (lastNanos == 0L) {
                    lastNanos = nanos
                } else {
                    val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.045f)
                    lastNanos = nanos
                    val dir = (if (holdRight) 1f else 0f) - (if (holdLeft) 1f else 0f)
                    val swipe = pendingSwipeDeg
                    pendingSwipeDeg = 0f
                    onStepPhysics(dt, dir, swipe)
                }
            }
        }
    }

    HexBackground(theme = theme) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top HUD matching UI montage
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onPause,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(SpaceCard.copy(alpha = 0.88f))
                        .border(1.5.dp, NeonCyan.copy(alpha = 0.65f), CircleShape)
                        .testTag("pause_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Pause,
                        contentDescription = "Pause",
                        tint = TextWhite
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Score",
                        fontFamily = PoppinsFontFamily,
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                    Text(
                        text = "%,d".format(world.score),
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        color = TextWhite
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Best",
                        fontFamily = PoppinsFontFamily,
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                    Text(
                        text = "%,d".format(maxOf(bestScore, world.score)),
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        color = RewardGold
                    )
                }
            }

            // Secondary status pill row: Level/Wave + Coins + Timer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                HudPill(
                    text = when (mode) {
                        GameMode.CLASSIC -> "LVL ${level.levelNumber} · ${level.difficulty.label}"
                        GameMode.TIME_ATTACK -> "TIME LVL ${level.levelNumber}"
                        GameMode.ENDLESS -> "WAVE ${world.waveNumber}"
                    },
                    accent = theme.neonPrimary
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HudPill(
                        text = "${world.coinsCollectedCount}/${level.coins.size}",
                        icon = Icons.Filled.MonetizationOn,
                        accent = RewardGold
                    )
                    if (mode == GameMode.TIME_ATTACK) {
                        val lowTime = world.remainingTimeSec < 8f
                        HudPill(
                            text = "${world.remainingTimeSec.toInt()}s",
                            icon = Icons.Filled.Timer,
                            accent = if (lowTime) DangerRed else SuccessGreen
                        )
                    }
                }
            }

            // Central interactive Hexagonal Maze Canvas
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                MazeCanvas(
                    level = level,
                    world = world,
                    ballSkin = ballSkin,
                    trailStyle = trailStyle,
                    theme = theme,
                    quality = save.graphicsQuality,
                    onSwipeRotateDeg = { delta ->
                        pendingSwipeDeg += delta * (0.65f + save.rotationSensitivity * 0.7f)
                    }
                )
            }

            // Hint caption
            Text(
                text = "Hold buttons or swipe maze to rotate",
                fontFamily = PoppinsFontFamily,
                fontSize = 11.sp,
                color = TextMuted.copy(alpha = 0.75f)
            )
            Spacer(Modifier.height(8.dp))

            // Huge responsive Left / Right Rotation controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                RotateControlButton(
                    label = "Rotate\nLeft",
                    icon = Icons.AutoMirrored.Filled.RotateLeft,
                    pressed = holdLeft,
                    accent = theme.neonPrimary,
                    onPressChange = { holdLeft = it },
                    testTag = "rotate_left_button"
                )
                RotateControlButton(
                    label = "Rotate\nRight",
                    icon = Icons.AutoMirrored.Filled.RotateRight,
                    pressed = holdRight,
                    accent = theme.neonPrimary,
                    onPressChange = { holdRight = it },
                    testTag = "rotate_right_button"
                )
            }
        }

        // Overlays: Pause, Victory, Game Over
        when (phase) {
            GameplayPhase.PAUSED -> PauseOverlay(
                save = save,
                onResume = onResume,
                onRestart = onRestart,
                onSettings = onSettings,
                onHome = onHome,
                onToggleMusic = onToggleMusic,
                onToggleSfx = onToggleSfx
            )
            GameplayPhase.VICTORY -> result?.let {
                LevelCompleteOverlay(
                    result = it,
                    onNextLevel = onNextLevel,
                    onRetry = onRestart,
                    onHome = onHome,
                    onDoubleCoinsAd = onDoubleCoinsAd
                )
            }
            GameplayPhase.GAME_OVER -> result?.let {
                GameOverOverlay(
                    result = it,
                    onRetry = onRestart,
                    onHome = onHome,
                    onShare = { onShare(it.score) },
                    onReviveAd = onReviveAd
                )
            }
            GameplayPhase.PLAYING -> Unit
        }
    }
}

@Composable
private fun HudPill(
    text: String,
    accent: Color,
    icon: ImageVector? = null
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(SpaceCard.copy(alpha = 0.85f))
            .border(1.2.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(4.dp))
        }
        Text(
            text = text,
            color = TextWhite,
            fontFamily = RajdhaniFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
    }
}

@Composable
private fun RotateControlButton(
    label: String,
    icon: ImageVector,
    pressed: Boolean,
    accent: Color,
    onPressChange: (Boolean) -> Unit,
    testTag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .scale(if (pressed) 0.92f else 1f)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    onPressChange(true)
                    try {
                        waitForUpOrCancellation()
                    } finally {
                        onPressChange(false)
                    }
                }
            }
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    if (pressed) {
                        Brush.verticalGradient(listOf(accent.copy(alpha = 0.55f), Color(0xFF1D4ED8)))
                    } else {
                        Brush.verticalGradient(listOf(Color(0xFF203A7E), SpaceCard))
                    }
                )
                .border(
                    width = if (pressed) 2.5.dp else 1.8.dp,
                    color = if (pressed) Color.White else accent.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(24.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label.replace("\n", " "),
                tint = if (pressed) Color.White else accent,
                modifier = Modifier.size(44.dp)
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            textAlign = TextAlign.Center,
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            lineHeight = 14.sp,
            color = TextWhite
        )
    }
}
