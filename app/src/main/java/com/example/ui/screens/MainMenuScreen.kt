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
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.data.CatalogData
import com.example.model.GameScreen
import com.example.model.PlayerSaveState
import com.example.ui.components.AdBannerBar
import com.example.ui.components.GlossyArcadeButton
import com.example.ui.components.HexBackground
import com.example.ui.components.HexCoinBadge
import com.example.ui.components.HexaLogo
import com.example.ui.theme.DangerRed
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonPurpleDark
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
fun MainMenuScreen(
    save: PlayerSaveState,
    dailyRewardAvailable: Boolean,
    onPlayClick: () -> Unit,
    onClassicClick: () -> Unit,
    onTimeAttackClick: () -> Unit,
    onEndlessClick: () -> Unit,
    onNavigate: (GameScreen) -> Unit,
    onFreeCoinsClick: () -> Unit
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
            // Top bar: Settings gear + Coin Pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = { onNavigate(GameScreen.SETTINGS) },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(SpaceCard.copy(alpha = 0.85f))
                        .border(1.4.dp, NeonCyan.copy(alpha = 0.5f), CircleShape)
                        .testTag("menu_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = "Settings",
                        tint = TextWhite
                    )
                }

                HexCoinBadge(
                    coins = save.coins,
                    onAddClick = onFreeCoinsClick
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Hero header: Logo + Best Score trophy badge
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    HexaLogo(
                        compact = true,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(SpaceCard.copy(alpha = 0.88f))
                            .border(1.5.dp, RewardGold.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = "Best Score",
                            tint = RewardGold,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = "Best",
                            fontFamily = PoppinsFontFamily,
                            fontSize = 10.sp,
                            color = TextMuted
                        )
                        Text(
                            text = "%,d".format(save.overallBestScore),
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = RewardGold
                        )
                    }
                }

                // Giant Golden Play button
                GlossyArcadeButton(
                    text = "PLAY",
                    icon = Icons.Filled.PlayArrow,
                    onClick = onPlayClick,
                    topColor = Color(0xFFFFE45E),
                    bottomColor = RewardAmber,
                    lipColor = Color(0xFFB45309),
                    borderColor = Color(0xFFFFF8C5),
                    textColor = SpaceVoid,
                    height = 62.dp,
                    fontSizeSp = 22f,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "play_button"
                )

                Spacer(Modifier.height(14.dp))

                GlossyArcadeButton(
                    text = "Classic Mode",
                    icon = Icons.Filled.Star,
                    onClick = onClassicClick,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "classic_mode_button"
                )
                Spacer(Modifier.height(10.dp))

                GlossyArcadeButton(
                    text = "Time Attack",
                    icon = Icons.Filled.Timer,
                    onClick = onTimeAttackClick,
                    topColor = Color(0xFF2563EB),
                    bottomColor = Color(0xFF1D4ED8),
                    lipColor = Color(0xFF172554),
                    borderColor = NeonCyan,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "time_attack_button"
                )
                Spacer(Modifier.height(10.dp))

                GlossyArcadeButton(
                    text = "Endless Mode",
                    icon = Icons.Filled.AllInclusive,
                    onClick = onEndlessClick,
                    topColor = Color(0xFF0EA5E9),
                    bottomColor = Color(0xFF1E40AF),
                    lipColor = Color(0xFF0F172A),
                    borderColor = Color(0xFF7DD3FC),
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "endless_mode_button"
                )
                Spacer(Modifier.height(10.dp))

                GlossyArcadeButton(
                    text = "Level Selection",
                    icon = Icons.Filled.GridView,
                    onClick = { onNavigate(GameScreen.LEVEL_SELECTION) },
                    topColor = SuccessGreen,
                    bottomColor = SuccessGreenDark,
                    lipColor = Color(0xFF064E3B),
                    borderColor = Color(0xFFA7F3D0),
                    textColor = SpaceVoid,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "level_selection_button"
                )
                Spacer(Modifier.height(10.dp))

                GlossyArcadeButton(
                    text = "Shop",
                    icon = Icons.Filled.ShoppingCart,
                    onClick = { onNavigate(GameScreen.SHOP) },
                    topColor = NeonPurple,
                    bottomColor = NeonPurpleDark,
                    lipColor = Color(0xFF3B0764),
                    borderColor = Color(0xFFE9D5FF),
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "shop_button"
                )

                Spacer(Modifier.height(16.dp))

                // Quick action row matching the montage
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickTileButton(
                        label = "Daily",
                        icon = Icons.Filled.CardGiftcard,
                        tint = RewardGold,
                        showDot = dailyRewardAvailable,
                        onClick = { onNavigate(GameScreen.DAILY_REWARDS) },
                        modifier = Modifier.weight(1f),
                        testTag = "daily_rewards_button"
                    )
                    QuickTileButton(
                        label = "Ranks",
                        icon = Icons.Filled.Leaderboard,
                        tint = NeonCyan,
                        onClick = { onNavigate(GameScreen.LEADERBOARD) },
                        modifier = Modifier.weight(1f),
                        testTag = "leaderboard_button"
                    )
                    QuickTileButton(
                        label = "Badges",
                        icon = Icons.Filled.EmojiEvents,
                        tint = NeonPurple,
                        onClick = { onNavigate(GameScreen.ACHIEVEMENTS) },
                        modifier = Modifier.weight(1f),
                        testTag = "achievements_button"
                    )
                }

                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Modes  ·  Level ${save.unlockedLevel} / 50  ·  ${save.totalStars} ★",
                    fontFamily = PoppinsFontFamily,
                    fontSize = 12.sp,
                    color = TextMuted,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onNavigate(GameScreen.MODE_SELECTION) }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                )
                Spacer(Modifier.height(8.dp))
            }

            // Real AdMob Banner anchored cleanly on menu screen (never during active gameplay!)
            AdBannerBar()
        }
    }
}

@Composable
private fun QuickTileButton(
    label: String,
    icon: ImageVector,
    tint: Color,
    showDot: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Box(
        modifier = modifier
            .height(58.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1E2E68), SpaceCard)
                )
            )
            .border(1.4.dp, tint.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = label,
                color = TextWhite,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp
            )
        }
        if (showDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(DangerRed)
            )
        }
    }
}
