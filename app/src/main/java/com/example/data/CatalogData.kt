package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.model.AchievementDef
import com.example.model.BallSkin
import com.example.model.DailyRewardDef
import com.example.model.MazeTheme
import com.example.model.TrailStyle
import com.example.ui.theme.DangerRed
import com.example.ui.theme.MazeFloor
import com.example.ui.theme.MazeNavy
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.RewardAmber
import com.example.ui.theme.RewardGold
import com.example.ui.theme.RewardOrange
import com.example.ui.theme.SpaceDeep
import com.example.ui.theme.SpaceVoid
import com.example.ui.theme.SuccessGreen

object CatalogData {

    val ballSkins: List<BallSkin> = listOf(
        BallSkin(
            id = "classic_white",
            name = "Classic Chrome",
            price = 0,
            coreColor = Color(0xFFDCE8FF),
            highlightColor = Color.White,
            rimColor = Color(0xFF7D95C4),
            glowColor = Color(0xFFB5D2FF)
        ),
        BallSkin(
            id = "neon_blue",
            name = "Neon Blue",
            price = 400,
            coreColor = Color(0xFF009BFF),
            highlightColor = Color(0xFFB8F7FF),
            rimColor = Color(0xFF00D9FF),
            glowColor = NeonCyan
        ),
        BallSkin(
            id = "purple_energy",
            name = "Purple Energy",
            price = 800,
            coreColor = Color(0xFF8B35F7),
            highlightColor = Color(0xFFF3C8FF),
            rimColor = Color(0xFFD946EF),
            glowColor = NeonPurple
        ),
        BallSkin(
            id = "fire_ball",
            name = "Inferno Core",
            price = 1000,
            coreColor = Color(0xFFFF4D2D),
            highlightColor = Color(0xFFFFE066),
            rimColor = RewardOrange,
            glowColor = DangerRed
        ),
        BallSkin(
            id = "ice_ball",
            name = "Cryo Crystal",
            price = 1200,
            coreColor = Color(0xFF38BDF8),
            highlightColor = Color(0xFFE0F7FF),
            rimColor = Color(0xFF7DD3FC),
            glowColor = Color(0xFF22D3EE)
        ),
        BallSkin(
            id = "rainbow_ball",
            name = "Prism Nova",
            price = 1500,
            coreColor = NeonCyan,
            highlightColor = Color.White,
            rimColor = NeonMagenta,
            glowColor = NeonPurple,
            isRainbow = true
        ),
        BallSkin(
            id = "golden_ball",
            name = "Royal Gold",
            price = 1800,
            coreColor = RewardAmber,
            highlightColor = Color(0xFFFFF7C2),
            rimColor = RewardGold,
            glowColor = RewardGold
        ),
        BallSkin(
            id = "electric_ball",
            name = "Volt Surge",
            price = 2000,
            coreColor = Color(0xFF22C55E),
            highlightColor = Color(0xFFECFF70),
            rimColor = SuccessGreen,
            glowColor = Color(0xFF4ADE80)
        )
    )

    val trailStyles: List<TrailStyle> = listOf(
        TrailStyle("cyan_glow", "Cyan Pulse", 0, NeonCyan, NeonBlue),
        TrailStyle("purple_mist", "Violet Plasma", 450, NeonPurple, NeonMagenta),
        TrailStyle("solar_blaze", "Solar Flame", 650, RewardGold, DangerRed),
        TrailStyle("emerald_arc", "Emerald Stream", 750, SuccessGreen, NeonCyan),
        TrailStyle("prism_tail", "Rainbow Drift", 1100, NeonCyan, NeonMagenta, isRainbow = true),
        TrailStyle("gold_dust", "Starlight Gold", 1300, RewardGold, RewardAmber)
    )

    val mazeThemes: List<MazeTheme> = listOf(
        MazeTheme(
            id = "cyber_navy",
            name = "Cyber Navy",
            price = 0,
            bgTop = SpaceDeep,
            bgBottom = SpaceVoid,
            mazeFloor = MazeFloor,
            mazeWall = MazeNavy,
            neonPrimary = NeonCyan,
            neonSecondary = NeonPurple,
            exitColor = SuccessGreen
        ),
        MazeTheme(
            id = "synth_violet",
            name = "Synth Violet",
            price = 900,
            bgTop = Color(0xFF1A0F3B),
            bgBottom = Color(0xFF0A061C),
            mazeFloor = Color(0xFF21124A),
            mazeWall = Color(0xFF391E72),
            neonPrimary = Color(0xFFE879F9),
            neonSecondary = Color(0xFF38BDF8),
            exitColor = RewardGold
        ),
        MazeTheme(
            id = "solar_grid",
            name = "Solar Grid",
            price = 1200,
            bgTop = Color(0xFF231120),
            bgBottom = Color(0xFF0D0712),
            mazeFloor = Color(0xFF2B1323),
            mazeWall = Color(0xFF4B2133),
            neonPrimary = RewardOrange,
            neonSecondary = DangerRed,
            exitColor = RewardGold
        ),
        MazeTheme(
            id = "matrix_mint",
            name = "Matrix Pulse",
            price = 1400,
            bgTop = Color(0xFF082223),
            bgBottom = Color(0xFF040F12),
            mazeFloor = Color(0xFF0C2E2F),
            mazeWall = Color(0xFF144A48),
            neonPrimary = SuccessGreen,
            neonSecondary = NeonCyan,
            exitColor = RewardGold
        ),
        MazeTheme(
            id = "royal_obsidian",
            name = "Royal Gold",
            price = 1800,
            bgTop = Color(0xFF161A2C),
            bgBottom = Color(0xFF070910),
            mazeFloor = Color(0xFF1E2338),
            mazeWall = Color(0xFF353D5E),
            neonPrimary = RewardGold,
            neonSecondary = NeonCyan,
            exitColor = SuccessGreen
        )
    )

    val dailyRewards: List<DailyRewardDef> = listOf(
        DailyRewardDef(1, 100, "100"),
        DailyRewardDef(2, 200, "200"),
        DailyRewardDef(3, 300, "300"),
        DailyRewardDef(4, 400, "400"),
        DailyRewardDef(5, 500, "500"),
        DailyRewardDef(6, 750, "750", isSpecial = true),
        DailyRewardDef(7, 1500, "MEGA", isSpecial = true)
    )

    val achievements: List<AchievementDef> = listOf(
        AchievementDef("first_escape", "First Escape", "Complete your first level", 100, 1),
        AchievementDef("perfect_explorer", "Perfect Explorer", "Earn 3 stars on 10 levels", 250, 10),
        AchievementDef("ten_levels", "Rising Runner", "Complete 10 Classic levels", 200, 10),
        AchievementDef("fifty_levels", "Hexa Master", "Complete all 50 levels", 1000, 50),
        AchievementDef("coin_collector", "Coin Collector", "Earn 1,000 total coins", 300, 1000),
        AchievementDef("endless_survivor", "Endless Survivor", "Reach 2,500 Endless score", 400, 2500),
        AchievementDef("speed_master", "Speed Master", "Escape a level under 8 sec", 350, 1)
    )

    fun ballById(id: String): BallSkin = ballSkins.find { it.id == id } ?: ballSkins.first()
    fun trailById(id: String): TrailStyle = trailStyles.find { it.id == id } ?: trailStyles.first()
    fun themeById(id: String): MazeTheme = mazeThemes.find { it.id == id } ?: mazeThemes.first()
}
