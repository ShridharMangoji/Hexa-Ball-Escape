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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CatalogData
import com.example.model.BallSkin
import com.example.model.MazeTheme
import com.example.model.PlayerSaveState
import com.example.model.TrailStyle
import com.example.ui.components.AdBannerBar
import com.example.ui.components.GlossyArcadeButton
import com.example.ui.components.HexBackground
import com.example.ui.components.NeonBallPreview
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
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite

@Composable
fun ShopScreen(
    save: PlayerSaveState,
    onBack: () -> Unit,
    onBuyOrEquipBall: (BallSkin) -> Unit,
    onBuyOrEquipTrail: (TrailStyle) -> Unit,
    onBuyOrEquipTheme: (MazeTheme) -> Unit,
    onFreeCoinsAd: () -> Unit
) {
    val activeTheme = CatalogData.themeById(save.equippedTheme)
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Balls", "Trails", "Themes")

    var previewBall by remember { mutableStateOf(CatalogData.ballById(save.equippedBall)) }
    var previewTrail by remember { mutableStateOf(CatalogData.trailById(save.equippedTrail)) }
    var previewTheme by remember { mutableStateOf(CatalogData.themeById(save.equippedTheme)) }

    HexBackground(theme = activeTheme) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ScreenHeader(
                title = "Shop",
                onBack = onBack,
                coins = save.coins,
                onAddCoins = onFreeCoinsAd
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 540.dp)
                    .padding(horizontal = 16.dp)
            ) {
                // Tab bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tabs.forEachIndexed { idx, label ->
                        val active = idx == selectedTab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (active) Brush.verticalGradient(listOf(RewardGold, RewardAmber))
                                    else Brush.verticalGradient(listOf(SpaceCard, Color(0xFF0E1638)))
                                )
                                .border(
                                    1.4.dp,
                                    if (active) Color.White else NeonCyan.copy(alpha = 0.4f),
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable { selectedTab = idx }
                                .testTag("shop_tab_${label.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = if (active) SpaceVoid else TextWhite,
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }

                // Item Grid
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (selectedTab) {
                        0 -> items(CatalogData.ballSkins) { skin ->
                            val owned = skin.id in save.ownedBalls
                            val equipped = skin.id == save.equippedBall
                            val selected = skin.id == previewBall.id
                            ShopItemCard(
                                selected = selected,
                                owned = owned,
                                equipped = equipped,
                                price = skin.price,
                                onClick = { previewBall = skin }
                            ) {
                                NeonBallPreview(skin = skin, size = 56.dp)
                            }
                        }
                        1 -> items(CatalogData.trailStyles) { trail ->
                            val owned = trail.id in save.ownedTrails
                            val equipped = trail.id == save.equippedTrail
                            val selected = trail.id == previewTrail.id
                            ShopItemCard(
                                selected = selected,
                                owned = owned,
                                equipped = equipped,
                                price = trail.price,
                                onClick = { previewTrail = trail }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .padding(6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(16.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                if (trail.isRainbow) {
                                                    Brush.horizontalGradient(
                                                        listOf(NeonCyan, NeonPurple, RewardGold, SuccessGreen)
                                                    )
                                                } else {
                                                    Brush.horizontalGradient(
                                                        listOf(trail.primaryColor, trail.secondaryColor)
                                                    )
                                                }
                                            )
                                    )
                                }
                            }
                        }
                        else -> items(CatalogData.mazeThemes) { th ->
                            val owned = th.id in save.ownedThemes
                            val equipped = th.id == save.equippedTheme
                            val selected = th.id == previewTheme.id
                            ShopItemCard(
                                selected = selected,
                                owned = owned,
                                equipped = equipped,
                                price = th.price,
                                onClick = { previewTheme = th }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Brush.verticalGradient(listOf(th.bgTop, th.mazeWall)))
                                        .border(2.5.dp, th.neonPrimary, RoundedCornerShape(14.dp))
                                )
                            }
                        }
                    }
                }

                // Bottom preview & action card matching UI montage
                val actionLabel: String
                val actionPriceText: String
                val previewTitle: String
                val onAction: () -> Unit

                when (selectedTab) {
                    0 -> {
                        val owned = previewBall.id in save.ownedBalls
                        val equipped = previewBall.id == save.equippedBall
                        previewTitle = previewBall.name
                        actionLabel = when {
                            equipped -> "Equipped"
                            owned -> "Equip"
                            else -> "Buy · ${previewBall.price}"
                        }
                        actionPriceText = if (owned) "Unlocked" else "Cosmetic Ball Skin"
                        onAction = { onBuyOrEquipBall(previewBall) }
                    }
                    1 -> {
                        val owned = previewTrail.id in save.ownedTrails
                        val equipped = previewTrail.id == save.equippedTrail
                        previewTitle = previewTrail.name
                        actionLabel = when {
                            equipped -> "Equipped"
                            owned -> "Equip"
                            else -> "Buy · ${previewTrail.price}"
                        }
                        actionPriceText = if (owned) "Unlocked" else "Glowing Ball Trail"
                        onAction = { onBuyOrEquipTrail(previewTrail) }
                    }
                    else -> {
                        val owned = previewTheme.id in save.ownedThemes
                        val equipped = previewTheme.id == save.equippedTheme
                        previewTitle = previewTheme.name
                        actionLabel = when {
                            equipped -> "Equipped"
                            owned -> "Equip"
                            else -> "Buy · ${previewTheme.price}"
                        }
                        actionPriceText = if (owned) "Unlocked" else "Neon Maze Theme"
                        onAction = { onBuyOrEquipTheme(previewTheme) }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF1F1654), SpaceCard)))
                        .border(1.8.dp, NeonPurple.copy(alpha = 0.75f), RoundedCornerShape(22.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (selectedTab == 0) {
                        NeonBallPreview(skin = previewBall, size = 56.dp)
                    } else {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (selectedTab == 1) previewTrail.primaryColor.copy(alpha = 0.4f)
                                    else previewTheme.mazeWall
                                )
                                .border(
                                    2.dp,
                                    if (selectedTab == 1) previewTrail.secondaryColor else previewTheme.neonPrimary,
                                    RoundedCornerShape(14.dp)
                                )
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = previewTitle,
                            fontFamily = OrbitronFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = TextWhite,
                            maxLines = 1
                        )
                        Text(
                            text = actionPriceText,
                            fontFamily = PoppinsFontFamily,
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                    }
                    GlossyArcadeButton(
                        text = actionLabel,
                        onClick = onAction,
                        topColor = if (actionLabel == "Equipped") SuccessGreen else Color(0xFFFFE45E),
                        bottomColor = if (actionLabel == "Equipped") Color(0xFF059669) else RewardAmber,
                        lipColor = if (actionLabel == "Equipped") Color(0xFF064E3B) else Color(0xFFB45309),
                        borderColor = Color.White,
                        textColor = SpaceVoid,
                        height = 48.dp,
                        fontSizeSp = 13f,
                        testTag = "shop_action_button"
                    )
                }
            }

            AdBannerBar()
        }
    }
}

@Composable
private fun ShopItemCard(
    selected: Boolean,
    owned: Boolean,
    equipped: Boolean,
    price: Int,
    onClick: () -> Unit,
    preview: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(
                    listOf(if (selected) Color(0xFF282068) else Color(0xFF192759), SpaceCard)
                )
            )
            .border(
                width = if (selected) 2.2.dp else 1.2.dp,
                color = when {
                    equipped -> SuccessGreen
                    selected -> RewardGold
                    else -> NeonCyan.copy(alpha = 0.4f)
                },
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            preview()
            Spacer(Modifier.height(6.dp))
            if (owned) {
                Text(
                    text = if (equipped) "EQUIPPED" else "OWNED",
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = if (equipped) SuccessGreen else NeonCyan,
                    textAlign = TextAlign.Center
                )
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.MonetizationOn, null, tint = RewardGold, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = "$price",
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = RewardGold
                    )
                }
            }
        }
        if (equipped) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(SuccessGreen),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Check, contentDescription = "Equipped", tint = SpaceVoid, modifier = Modifier.size(12.dp))
            }
        }
    }
}
