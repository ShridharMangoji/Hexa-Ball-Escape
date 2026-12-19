package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameResult
import com.example.model.PlayerSaveState
import com.example.ui.components.GlossyArcadeButton
import com.example.ui.theme.DangerRed
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonPurpleDark
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.RewardAmber
import com.example.ui.theme.RewardGold
import com.example.ui.theme.SpaceCard
import com.example.ui.theme.SpaceVoid
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenDark
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite

@Composable
fun PauseOverlay(
    save: PlayerSaveState,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onSettings: () -> Unit,
    onHome: () -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onToggleSfx: (Boolean) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC060919))
            .clickable(enabled = false) {},
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .widthIn(max = 400.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF1A295E), SpaceCard)))
                .border(2.dp, NeonCyan.copy(alpha = 0.75f), RoundedCornerShape(28.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Paused",
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontStyle = FontStyle.Italic,
                fontSize = 32.sp,
                color = TextWhite
            )
            Spacer(Modifier.height(18.dp))

            GlossyArcadeButton(
                text = "Resume",
                icon = Icons.Filled.PlayArrow,
                onClick = onResume,
                topColor = Color(0xFFFFE45E),
                bottomColor = RewardAmber,
                lipColor = Color(0xFFB45309),
                borderColor = Color(0xFFFFF8C5),
                textColor = SpaceVoid,
                modifier = Modifier.fillMaxWidth(),
                testTag = "resume_button"
            )
            Spacer(Modifier.height(12.dp))
            GlossyArcadeButton(
                text = "Restart",
                icon = Icons.Filled.Refresh,
                onClick = onRestart,
                modifier = Modifier.fillMaxWidth(),
                testTag = "restart_button"
            )
            Spacer(Modifier.height(12.dp))
            GlossyArcadeButton(
                text = "Settings",
                icon = Icons.Filled.Settings,
                onClick = onSettings,
                modifier = Modifier.fillMaxWidth(),
                testTag = "pause_settings_button"
            )
            Spacer(Modifier.height(12.dp))
            GlossyArcadeButton(
                text = "Home",
                icon = Icons.Filled.Home,
                onClick = onHome,
                modifier = Modifier.fillMaxWidth(),
                testTag = "pause_home_button"
            )
            Spacer(Modifier.height(16.dp))

            // Quick sound/music toggles
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                QuickAudioChip(
                    label = if (save.musicEnabled) "Music ON" else "Music OFF",
                    active = save.musicEnabled,
                    icon = if (save.musicEnabled) Icons.Filled.MusicNote else Icons.Filled.MusicOff,
                    onClick = { onToggleMusic(!save.musicEnabled) }
                )
                QuickAudioChip(
                    label = if (save.sfxEnabled) "SFX ON" else "SFX OFF",
                    active = save.sfxEnabled,
                    icon = if (save.sfxEnabled) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
                    onClick = { onToggleSfx(!save.sfxEnabled) }
                )
            }
        }
    }
}

@Composable
fun LevelCompleteOverlay(
    result: GameResult,
    onNextLevel: () -> Unit,
    onRetry: () -> Unit,
    onHome: () -> Unit,
    onDoubleCoinsAd: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xD2060919))
            .clickable(enabled = false) {},
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .widthIn(max = 410.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF15365F), SpaceCard)))
                .border(2.2.dp, SuccessGreen.copy(alpha = 0.85f), RoundedCornerShape(28.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "ESCAPED!",
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontStyle = FontStyle.Italic,
                fontSize = 30.sp,
                color = SuccessGreen
            )
            Text(
                text = "Level ${result.levelNumber} Completed",
                fontFamily = PoppinsFontFamily,
                fontSize = 13.sp,
                color = TextMuted
            )
            Spacer(Modifier.height(14.dp))

            // Animated Stars Row
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (i in 1..3) {
                    Icon(
                        imageVector = if (i <= result.stars) Icons.Filled.Star else Icons.Outlined.StarOutline,
                        contentDescription = null,
                        tint = if (i <= result.stars) RewardGold else TextMuted.copy(alpha = 0.4f),
                        modifier = Modifier.size(if (i == 2) 52.dp else 44.dp)
                    )
                }
            }
            Spacer(Modifier.height(14.dp))

            ResultStatRow("Score", "%,d".format(result.score), TextWhite)
            ResultStatRow("Best Score", "%,d".format(result.bestScore), RewardGold)
            ResultStatRow("Clear Time", "%.1fs".format(result.elapsedSec), NeonCyan)
            ResultStatRow("Coins Earned", "+${result.coinsEarned}", RewardGold)

            Spacer(Modifier.height(16.dp))

            if (!result.doubleCoinsClaimed) {
                GlossyArcadeButton(
                    text = "Watch Ad · 2× Coins",
                    icon = Icons.Filled.OndemandVideo,
                    onClick = onDoubleCoinsAd,
                    topColor = NeonPurple,
                    bottomColor = NeonPurpleDark,
                    lipColor = Color(0xFF3B0764),
                    borderColor = Color(0xFFE9D5FF),
                    fontSizeSp = 14f,
                    height = 48.dp,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "double_coins_ad_button"
                )
                Spacer(Modifier.height(10.dp))
            }

            GlossyArcadeButton(
                text = "Next Level",
                icon = Icons.Filled.PlayArrow,
                onClick = onNextLevel,
                topColor = SuccessGreen,
                bottomColor = SuccessGreenDark,
                lipColor = Color(0xFF064E3B),
                borderColor = Color(0xFFA7F3D0),
                textColor = SpaceVoid,
                modifier = Modifier.fillMaxWidth(),
                testTag = "next_level_button"
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlossyArcadeButton(
                    text = "Retry",
                    icon = Icons.Filled.Refresh,
                    onClick = onRetry,
                    height = 48.dp,
                    fontSizeSp = 14f,
                    modifier = Modifier.weight(1f)
                )
                GlossyArcadeButton(
                    text = "Home",
                    icon = Icons.Filled.Home,
                    onClick = onHome,
                    height = 48.dp,
                    fontSizeSp = 14f,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun GameOverOverlay(
    result: GameResult,
    onRetry: () -> Unit,
    onHome: () -> Unit,
    onShare: () -> Unit,
    onReviveAd: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xD809071A))
            .clickable(enabled = false) {},
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .widthIn(max = 400.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF3E1638), SpaceCard)))
                .border(2.2.dp, DangerRed.copy(alpha = 0.85f), RoundedCornerShape(28.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Game Over",
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontStyle = FontStyle.Italic,
                fontSize = 30.sp,
                color = DangerRed
            )
            Spacer(Modifier.height(16.dp))

            Text("Score", fontFamily = PoppinsFontFamily, fontSize = 13.sp, color = TextMuted)
            Text(
                text = "%,d".format(result.score),
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 38.sp,
                color = TextWhite
            )
            Spacer(Modifier.height(8.dp))

            ResultStatRow("Best Score", "%,d".format(result.bestScore), RewardGold)
            ResultStatRow("Time Survived", "%.1fs".format(result.elapsedSec), NeonCyan)
            Row(
                modifier = Modifier.padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.MonetizationOn, null, tint = RewardGold, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Coins Earned  +${result.coinsEarned}",
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = RewardGold
                )
            }

            Spacer(Modifier.height(16.dp))
            GlossyArcadeButton(
                text = "Retry",
                icon = Icons.Filled.Refresh,
                onClick = onRetry,
                topColor = Color(0xFFFFE45E),
                bottomColor = RewardAmber,
                lipColor = Color(0xFFB45309),
                borderColor = Color(0xFFFFF8C5),
                textColor = SpaceVoid,
                modifier = Modifier.fillMaxWidth(),
                testTag = "gameover_retry_button"
            )
            Spacer(Modifier.height(10.dp))
            GlossyArcadeButton(
                text = "Home",
                icon = Icons.Filled.Home,
                onClick = onHome,
                modifier = Modifier.fillMaxWidth(),
                testTag = "gameover_home_button"
            )
            Spacer(Modifier.height(10.dp))
            GlossyArcadeButton(
                text = "Share",
                icon = Icons.Filled.Share,
                onClick = onShare,
                topColor = NeonPurple,
                bottomColor = NeonPurpleDark,
                lipColor = Color(0xFF3B0764),
                borderColor = Color(0xFFE9D5FF),
                height = 48.dp,
                fontSizeSp = 15f,
                modifier = Modifier.fillMaxWidth()
            )

            if (!result.usedRevive) {
                Spacer(Modifier.height(10.dp))
                GlossyArcadeButton(
                    text = "Watch Ad for Revive",
                    icon = Icons.Filled.OndemandVideo,
                    onClick = onReviveAd,
                    topColor = Color(0xFF9333EA),
                    bottomColor = Color(0xFF4C1D95),
                    lipColor = Color(0xFF2E1065),
                    borderColor = NeonCyan,
                    height = 48.dp,
                    fontSizeSp = 13f,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "watch_ad_revive_button"
                )
            }
        }
    }
}

@Composable
private fun ResultStatRow(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontFamily = PoppinsFontFamily, fontSize = 13.sp, color = TextMuted)
        Text(
            text = value,
            fontFamily = RajdhaniFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 19.sp,
            color = valueColor
        )
    }
}

@Composable
private fun QuickAudioChip(
    label: String,
    active: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (active) NeonCyan.copy(alpha = 0.2f) else Color(0xFF1A2242))
            .border(1.2.dp, if (active) NeonCyan else TextMuted.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = label, tint = if (active) NeonCyan else TextMuted, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, fontFamily = PoppinsFontFamily, fontSize = 12.sp, color = TextWhite)
    }
}
