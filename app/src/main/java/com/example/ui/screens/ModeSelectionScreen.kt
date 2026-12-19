package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ads.AdManager
import com.example.data.CatalogData
import com.example.model.PlayerSaveState
import com.example.ui.components.HexBackground
import com.example.ui.components.NativeAdCard
import com.example.ui.components.ScreenHeader
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.RewardGold
import com.example.ui.theme.SpaceCard
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite

@Composable
fun ModeSelectionScreen(
    save: PlayerSaveState,
    adManager: AdManager,
    onBack: () -> Unit,
    onSelectClassic: () -> Unit,
    onSelectTimeAttack: () -> Unit,
    onSelectEndless: () -> Unit
) {
    val theme = CatalogData.themeById(save.equippedTheme)

    HexBackground(theme = theme) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ScreenHeader(title = "Game Modes", onBack = onBack)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 540.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ModeCard(
                    title = "Classic Mode",
                    description = "50 handcrafted hexagonal mazes with progressive obstacles, coins & 3-star goals.",
                    bestText = "Best: ${"%,d".format(save.bestClassicScore)}  ·  Lvl ${save.unlockedLevel}/50",
                    icon = Icons.Filled.Star,
                    accent = RewardGold,
                    onClick = onSelectClassic,
                    testTag = "mode_card_classic"
                )
                ModeCard(
                    title = "Time Attack",
                    description = "Race the countdown clock! Grab emerald time crystals for +6s bonuses.",
                    bestText = "Best: ${"%,d".format(save.bestTimeAttackScore)}",
                    icon = Icons.Filled.Timer,
                    accent = NeonCyan,
                    onClick = onSelectTimeAttack,
                    testTag = "mode_card_time_attack"
                )
                ModeCard(
                    title = "Endless Mode",
                    description = "Procedurally generated hexagonal waves that grow tougher the longer you survive.",
                    bestText = "Best: ${"%,d".format(save.bestEndlessScore)}",
                    icon = Icons.Filled.AllInclusive,
                    accent = NeonPurple,
                    onClick = onSelectEndless,
                    testTag = "mode_card_endless"
                )
                Spacer(Modifier.height(4.dp))
                NativeAdCard(adManager = adManager)
            }
        }
    }
}

@Composable
private fun ModeCard(
    title: String,
    description: String,
    bestText: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(listOf(SpaceCard.copy(alpha = 0.95f), Color(0xFF1A2960)))
            )
            .border(1.8.dp, accent.copy(alpha = 0.72f), RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(18.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = accent,
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.16f))
                .padding(12.dp)
        )
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = TextWhite
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = description,
                fontFamily = PoppinsFontFamily,
                fontSize = 12.sp,
                color = TextMuted,
                lineHeight = 16.sp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = bestText,
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = accent
            )
        }
        Spacer(Modifier.width(8.dp))
        Icon(
            imageVector = Icons.Filled.PlayArrow,
            contentDescription = "Start $title",
            tint = SuccessGreen,
            modifier = Modifier.size(32.dp)
        )
    }
}
