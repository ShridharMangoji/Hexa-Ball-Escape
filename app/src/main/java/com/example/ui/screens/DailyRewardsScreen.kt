package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CatalogData
import com.example.model.DailyRewardDef
import com.example.model.PlayerSaveState
import com.example.ui.components.GlossyArcadeButton
import com.example.ui.components.HexBackground
import com.example.ui.components.ScreenHeader
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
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
fun DailyRewardsScreen(
    save: PlayerSaveState,
    canClaim: Boolean,
    nextDayIndex: Int,
    onClaim: () -> Unit,
    onBack: () -> Unit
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
            ScreenHeader(title = "Daily Rewards", onBack = onBack, coins = save.coins)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Filled.CardGiftcard,
                    contentDescription = "Daily Gift",
                    tint = RewardGold,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Login 7 Days for Big Rewards!",
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = TextWhite,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Current Streak: ${save.dailyStreak} day(s)",
                    fontFamily = PoppinsFontFamily,
                    fontSize = 12.sp,
                    color = NeonCyan
                )
                Spacer(Modifier.height(22.dp))

                // Row 1: Days 1-4
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CatalogData.dailyRewards.take(4).forEach { reward ->
                        DailyTile(
                            reward = reward,
                            claimed = if (canClaim) reward.day < nextDayIndex else reward.day <= save.dailyStreak,
                            isToday = canClaim && reward.day == nextDayIndex,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))

                // Row 2: Days 5-7
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CatalogData.dailyRewards.drop(4).forEach { reward ->
                        DailyTile(
                            reward = reward,
                            claimed = if (canClaim) reward.day < nextDayIndex else reward.day <= save.dailyStreak,
                            isToday = canClaim && reward.day == nextDayIndex,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(Modifier.weight(1f))

                GlossyArcadeButton(
                    text = if (canClaim) "Claim Reward" else "Claimed Today",
                    onClick = onClaim,
                    topColor = if (canClaim) SuccessGreen else Color(0xFF475569),
                    bottomColor = if (canClaim) SuccessGreenDark else Color(0xFF1E293B),
                    lipColor = if (canClaim) Color(0xFF064E3B) else Color(0xFF0F172A),
                    borderColor = if (canClaim) Color(0xFFA7F3D0) else TextMuted,
                    textColor = if (canClaim) SpaceVoid else TextWhite,
                    height = 58.dp,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "claim_daily_reward_button"
                )
                Spacer(Modifier.height(18.dp))
            }
        }
    }
}

@Composable
private fun DailyTile(
    reward: DailyRewardDef,
    claimed: Boolean,
    isToday: Boolean,
    modifier: Modifier = Modifier
) {
    val borderColor = when {
        isToday -> RewardGold
        claimed -> SuccessGreen
        reward.isSpecial -> NeonPurple
        else -> NeonCyan.copy(alpha = 0.45f)
    }

    Box(
        modifier = modifier
            .height(112.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(
                    if (isToday) listOf(Color(0xFF3E3512), SpaceCard)
                    else listOf(Color(0xFF1A2960), SpaceCard)
                )
            )
            .border(if (isToday) 2.2.dp else 1.4.dp, borderColor, RoundedCornerShape(18.dp))
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Day ${reward.day}",
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = if (isToday) RewardGold else TextMuted
            )
            Spacer(Modifier.height(8.dp))
            Icon(
                imageVector = when {
                    claimed -> Icons.Filled.CheckCircle
                    reward.day == 7 -> Icons.Filled.WorkspacePremium
                    reward.day == 6 -> Icons.Filled.Diamond
                    else -> Icons.Filled.MonetizationOn
                },
                contentDescription = null,
                tint = when {
                    claimed -> SuccessGreen
                    reward.day == 6 -> NeonPurple
                    else -> RewardGold
                },
                modifier = Modifier.size(30.dp)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (claimed) "DONE" else reward.label,
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = if (claimed) SuccessGreen else TextWhite
            )
            if (reward.day == 7 && !claimed) {
                Text(
                    text = "+1,500",
                    fontFamily = RajdhaniFontFamily,
                    fontSize = 11.sp,
                    color = RewardAmber
                )
            }
        }
    }
}
