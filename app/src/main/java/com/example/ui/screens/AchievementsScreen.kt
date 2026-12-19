package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CatalogData
import com.example.model.AchievementDef
import com.example.model.PlayerSaveState
import com.example.ui.components.HexBackground
import com.example.ui.components.ScreenHeader
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.RewardGold
import com.example.ui.theme.SpaceCard
import com.example.ui.theme.SpaceVoid
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite

@Composable
fun AchievementsScreen(
    save: PlayerSaveState,
    progressProvider: (AchievementDef) -> Int,
    onClaim: (AchievementDef) -> Unit,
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
            ScreenHeader(title = "Achievements", onBack = onBack, coins = save.coins)

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 540.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(CatalogData.achievements) { def ->
                    val prog = progressProvider(def)
                    val claimed = def.id in save.claimedAchievements
                    val ready = prog >= def.target && !claimed
                    val pct = (prog.toFloat() / def.target.coerceAtLeast(1)).coerceIn(0f, 1f)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.horizontalGradient(
                                    if (ready) listOf(Color(0xFF1A4335), SpaceCard)
                                    else listOf(Color(0xFF1B2B63), SpaceCard)
                                )
                            )
                            .border(
                                1.5.dp,
                                when {
                                    ready -> SuccessGreen
                                    claimed -> RewardGold.copy(alpha = 0.7f)
                                    else -> NeonCyan.copy(alpha = 0.35f)
                                },
                                RoundedCornerShape(20.dp)
                            )
                            .clickable(enabled = ready) { onClaim(def) }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = def.title,
                            tint = if (claimed || ready) RewardGold else TextMuted,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    if (claimed || ready) RewardGold.copy(alpha = 0.18f)
                                    else Color(0xFF0E1736)
                                )
                                .padding(10.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = def.title,
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = TextWhite
                            )
                            Text(
                                text = def.description,
                                fontFamily = PoppinsFontFamily,
                                fontSize = 11.sp,
                                color = TextMuted
                            )
                            Spacer(Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFF0B112B))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(pct)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (claimed || ready) SuccessGreen else NeonCyan)
                                )
                            }
                            Text(
                                text = "$prog / ${def.target}",
                                fontFamily = RajdhaniFontFamily,
                                fontSize = 12.sp,
                                color = TextMuted
                            )
                        }
                        Spacer(Modifier.width(10.dp))

                        if (claimed) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Claimed",
                                tint = SuccessGreen,
                                modifier = Modifier.size(28.dp)
                            )
                        } else if (ready) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(SuccessGreen)
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "CLAIM",
                                    color = SpaceVoid,
                                    fontFamily = OrbitronFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.MonetizationOn, null, tint = RewardGold, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    text = "+${def.rewardCoins}",
                                    fontFamily = RajdhaniFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = RewardGold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
