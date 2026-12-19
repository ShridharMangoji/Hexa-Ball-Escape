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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CatalogData
import com.example.model.GraphicsQuality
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
fun SettingsScreen(
    save: PlayerSaveState,
    onBack: () -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onToggleSfx: (Boolean) -> Unit,
    onToggleVibration: (Boolean) -> Unit,
    onSensitivityChange: (Float) -> Unit,
    onGraphicsQuality: (GraphicsQuality) -> Unit,
    onLanguageChange: (String) -> Unit
) {
    val theme = CatalogData.themeById(save.equippedTheme)
    var showPrivacy by remember { mutableStateOf(false) }
    var showTerms by remember { mutableStateOf(false) }
    val languages = listOf("English", "Español", "Français", "Deutsch", "हिन्दी")

    HexBackground(theme = theme) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ScreenHeader(title = "Settings", onBack = onBack)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SettingsToggleRow(
                    title = "Music",
                    icon = Icons.Filled.MusicNote,
                    checked = save.musicEnabled,
                    onCheckedChange = onToggleMusic,
                    testTag = "settings_music_switch"
                )
                SettingsToggleRow(
                    title = "Sound Effects",
                    icon = Icons.Filled.VolumeUp,
                    checked = save.sfxEnabled,
                    onCheckedChange = onToggleSfx,
                    testTag = "settings_sfx_switch"
                )
                SettingsToggleRow(
                    title = "Vibration",
                    icon = Icons.Filled.Vibration,
                    checked = save.vibrationEnabled,
                    onCheckedChange = onToggleVibration,
                    testTag = "settings_vibration_switch"
                )

                // Rotation Sensitivity Slider
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(SpaceCard.copy(alpha = 0.9f))
                        .border(1.2.dp, NeonCyan.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Rotation Sensitivity",
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = TextWhite
                        )
                        Text(
                            text = "${(save.rotationSensitivity * 100).toInt()}%",
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = NeonCyan
                        )
                    }
                    Slider(
                        value = save.rotationSensitivity,
                        onValueChange = onSensitivityChange,
                        valueRange = 0.3f..1.0f,
                        colors = SliderDefaults.colors(
                            thumbColor = RewardGold,
                            activeTrackColor = NeonCyan,
                            inactiveTrackColor = Color(0xFF283A6E)
                        )
                    )
                }

                // Graphics Quality Selector
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(SpaceCard.copy(alpha = 0.9f))
                        .border(1.2.dp, NeonCyan.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Graphics Quality",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = TextWhite
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GraphicsQuality.entries.forEach { q ->
                            val active = save.graphicsQuality == q
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (active) RewardGold else Color(0xFF1F2F63))
                                    .clickable { onGraphicsQuality(q) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = q.label,
                                    color = if (active) SpaceVoid else TextWhite,
                                    fontFamily = OrbitronFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                // Language Selector
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(SpaceCard.copy(alpha = 0.9f))
                        .border(1.2.dp, NeonCyan.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                        .clickable {
                            val idx = languages.indexOf(save.language)
                            onLanguageChange(languages[(idx + 1) % languages.size])
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Language, null, tint = NeonCyan, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "Language",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = TextWhite,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${save.language}  ›",
                        fontFamily = PoppinsFontFamily,
                        fontSize = 13.sp,
                        color = RewardGold
                    )
                }

                Spacer(Modifier.height(10.dp))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Privacy Policy",
                        color = NeonCyan,
                        fontFamily = PoppinsFontFamily,
                        textDecoration = TextDecoration.Underline,
                        fontSize = 13.sp,
                        modifier = Modifier
                            .clickable { showPrivacy = true }
                            .padding(8.dp)
                    )
                    Text(
                        text = "Terms & Conditions",
                        color = NeonCyan,
                        fontFamily = PoppinsFontFamily,
                        textDecoration = TextDecoration.Underline,
                        fontSize = 13.sp,
                        modifier = Modifier
                            .clickable { showTerms = true }
                            .padding(8.dp)
                    )
                    Text(
                        text = "Hexa-Ball Escape · v1.0.0",
                        color = TextMuted,
                        fontFamily = PoppinsFontFamily,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }

    if (showPrivacy) {
        AlertDialog(
            onDismissRequest = { showPrivacy = false },
            containerColor = SpaceCard,
            title = { Text("Privacy Policy", color = TextWhite, fontFamily = OrbitronFontFamily) },
            text = {
                Text(
                    "Hexa-Ball Escape stores all game progress, scores, coins, unlocked cosmetics, and preferences locally on your device. " +
                        "Google AdMob is used to serve optional rewarded, banner, and frequency-capped interstitial advertisements. " +
                        "No personal account data is required to play offline.",
                    color = TextMuted,
                    fontFamily = PoppinsFontFamily,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showPrivacy = false }) {
                    Text("Close", color = NeonCyan)
                }
            }
        )
    }

    if (showTerms) {
        AlertDialog(
            onDismissRequest = { showTerms = false },
            containerColor = SpaceCard,
            title = { Text("Terms & Conditions", color = TextWhite, fontFamily = OrbitronFontFamily) },
            text = {
                Text(
                    "Virtual coins, skins, trails, and themes earned or unlocked in Hexa-Ball Escape have no real-world monetary value and cannot be exchanged for cash. " +
                        "Gameplay features are provided as-is for entertainment.",
                    color = TextMuted,
                    fontFamily = PoppinsFontFamily,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showTerms = false }) {
                    Text("Close", color = NeonCyan)
                }
            }
        )
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(SpaceCard.copy(alpha = 0.9f))
            .border(1.2.dp, NeonCyan.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = NeonCyan, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(12.dp))
        Text(
            text = title,
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = TextWhite,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = SuccessGreen,
                uncheckedThumbColor = TextMuted,
                uncheckedTrackColor = Color(0xFF1E293B)
            )
        )
    }
}
