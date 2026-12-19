package com.example.model

import androidx.compose.ui.graphics.Color

enum class GameScreen {
    SPLASH,
    MAIN_MENU,
    MODE_SELECTION,
    LEVEL_SELECTION,
    GAMEPLAY,
    SHOP,
    DAILY_REWARDS,
    SETTINGS,
    LEADERBOARD,
    ACHIEVEMENTS
}

enum class GameMode(val title: String, val subtitle: String) {
    CLASSIC("Classic Mode", "50 handcrafted neon mazes"),
    TIME_ATTACK("Time Attack", "Beat the countdown clock"),
    ENDLESS("Endless Mode", "Infinite procedural hex mazes")
}

enum class GraphicsQuality(val label: String, val particleScale: Float, val glowPasses: Int) {
    LOW("Low", 0.45f, 1),
    MEDIUM("Medium", 0.8f, 2),
    HIGH("High", 1.25f, 3)
}

enum class Difficulty(val label: String) {
    EASY("Easy"),
    MEDIUM("Medium"),
    HARD("Hard"),
    EXPERT("Expert")
}

data class Vec2(val x: Float = 0f, val y: Float = 0f) {
    operator fun plus(o: Vec2) = Vec2(x + o.x, y + o.y)
    operator fun minus(o: Vec2) = Vec2(x - o.x, y - o.y)
    operator fun times(s: Float) = Vec2(x * s, y * s)
    fun dot(o: Vec2) = x * o.x + y * o.y
    fun lengthSq() = x * x + y * y
    fun length() = kotlin.math.sqrt(x * x + y * y)
    fun normalized(): Vec2 {
        val len = length()
        return if (len > 1e-6f) Vec2(x / len, y / len) else Vec2(0f, 0f)
    }
}

/** Coordinates are normalized inside a unit hexagon of outer radius = 1.0f */
data class WallSegment(
    val a: Vec2,
    val b: Vec2,
    val thickness: Float = 0.045f,
    val isBouncy: Boolean = false
)

data class Spike(
    val pos: Vec2,
    val radius: Float = 0.055f,
    val normalAngleDeg: Float = 0f
)

data class MovingGate(
    val aStart: Vec2,
    val bStart: Vec2,
    val slideOffset: Vec2,
    val speed: Float = 1.2f,
    val phase: Float = 0f,
    val thickness: Float = 0.042f
)

data class RotatingBarrier(
    val center: Vec2,
    val halfLength: Float,
    val angularSpeed: Float = 1.1f,
    val initialAngle: Float = 0f,
    val thickness: Float = 0.04f
)

data class LaserBarrier(
    val a: Vec2,
    val b: Vec2,
    val period: Float = 3.2f,
    val dutyCycle: Float = 0.45f,
    val phase: Float = 0f
)

data class DisappearingPlatform(
    val a: Vec2,
    val b: Vec2,
    val period: Float = 3.8f,
    val phase: Float = 0f,
    val thickness: Float = 0.042f
)

data class SpeedZone(
    val center: Vec2,
    val radius: Float = 0.14f,
    val forceDir: Vec2,
    val strength: Float = 2.4f, // negative slows, positive boosts
    val isBoost: Boolean = true
)

data class TeleportPortal(
    val id: Int,
    val entry: Vec2,
    val exit: Vec2,
    val radius: Float = 0.075f
)

data class OneWayPassage(
    val a: Vec2,
    val b: Vec2,
    val allowedNormal: Vec2, // unit direction ball IS allowed to pass through
    val thickness: Float = 0.036f
)

data class CoinItem(
    val id: Int,
    val pos: Vec2,
    val collected: Boolean = false
)

data class TimePickup(
    val id: Int,
    val pos: Vec2,
    val secondsBonus: Float = 6f,
    val collected: Boolean = false
)

data class LevelConfig(
    val levelNumber: Int,
    val mode: GameMode,
    val difficulty: Difficulty,
    val startPos: Vec2,
    val exitPos: Vec2,
    val exitRadius: Float = 0.105f,
    val timeLimitSec: Float = 45f,
    val targetTimeSec: Float = 22f,
    val initialRotationDeg: Float = 0f,
    val walls: List<WallSegment> = emptyList(),
    val spikes: List<Spike> = emptyList(),
    val movingGates: List<MovingGate> = emptyList(),
    val rotatingBarriers: List<RotatingBarrier> = emptyList(),
    val lasers: List<LaserBarrier> = emptyList(),
    val disappearingPlatforms: List<DisappearingPlatform> = emptyList(),
    val speedZones: List<SpeedZone> = emptyList(),
    val teleporters: List<TeleportPortal> = emptyList(),
    val oneWayPassages: List<OneWayPassage> = emptyList(),
    val coins: List<CoinItem> = emptyList(),
    val timePickups: List<TimePickup> = emptyList(),
    val isEndlessWave: Boolean = false
)

data class BallSkin(
    val id: String,
    val name: String,
    val price: Int,
    val coreColor: Color,
    val highlightColor: Color,
    val rimColor: Color,
    val glowColor: Color,
    val isRainbow: Boolean = false
)

data class TrailStyle(
    val id: String,
    val name: String,
    val price: Int,
    val primaryColor: Color,
    val secondaryColor: Color,
    val isRainbow: Boolean = false
)

data class MazeTheme(
    val id: String,
    val name: String,
    val price: Int,
    val bgTop: Color,
    val bgBottom: Color,
    val mazeFloor: Color,
    val mazeWall: Color,
    val neonPrimary: Color,
    val neonSecondary: Color,
    val exitColor: Color
)

data class AchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val rewardCoins: Int,
    val target: Int
)

data class DailyRewardDef(
    val day: Int,
    val coins: Int,
    val label: String,
    val isSpecial: Boolean = false
)

data class Particle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val life: Float,
    val maxLife: Float,
    val size: Float,
    val color: Color
)

data class TrailPoint(
    val x: Float,
    val y: Float,
    val alpha: Float
)

data class PlayerSaveState(
    val coins: Int = 1200,
    val gems: Int = 1,
    val bestClassicScore: Int = 0,
    val bestTimeAttackScore: Int = 0,
    val bestEndlessScore: Int = 0,
    val unlockedLevel: Int = 1,
    val levelStars: Map<Int, Int> = emptyMap(),
    val totalLevelsCompleted: Int = 0,
    val totalCoinsEarned: Int = 0,
    val ownedBalls: Set<String> = setOf("classic_white", "neon_blue"),
    val equippedBall: String = "neon_blue",
    val ownedTrails: Set<String> = setOf("cyan_glow"),
    val equippedTrail: String = "cyan_glow",
    val ownedThemes: Set<String> = setOf("cyber_navy"),
    val equippedTheme: String = "cyber_navy",
    val claimedAchievements: Set<String> = emptySet(),
    val dailyStreak: Int = 0,
    val lastDailyClaimEpochDay: Long = -1L,
    val musicEnabled: Boolean = true,
    val sfxEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val rotationSensitivity: Float = 0.72f,
    val graphicsQuality: GraphicsQuality = GraphicsQuality.HIGH,
    val language: String = "English",
    val fastestClearSec: Float = 999f,
    val noDamageClears: Int = 0
) {
    val overallBestScore: Int
        get() = maxOf(bestClassicScore, bestTimeAttackScore, bestEndlessScore)
    val totalStars: Int
        get() = levelStars.values.sum()
}

data class GameResult(
    val isVictory: Boolean,
    val mode: GameMode,
    val levelNumber: Int,
    val score: Int,
    val bestScore: Int,
    val coinsEarned: Int,
    val elapsedSec: Float,
    val stars: Int,
    val usedRevive: Boolean,
    val tookDamage: Boolean,
    val waveReached: Int = 1,
    val doubleCoinsClaimed: Boolean = false
)

enum class GameplayPhase {
    PLAYING,
    PAUSED,
    VICTORY,
    GAME_OVER
}

data class LiveWorldState(
    val ballPos: Vec2 = Vec2(0f, 0f),
    val ballVel: Vec2 = Vec2(0f, 0f),
    val ballAngle: Float = 0f,
    val mazeAngleDeg: Float = 0f,
    val mazeAngularVelDeg: Float = 0f,
    val simTime: Float = 0f,
    val elapsedPlaySec: Float = 0f,
    val remainingTimeSec: Float = 45f,
    val score: Int = 0,
    val coinsCollectedCount: Int = 0,
    val collectedCoinIds: Set<Int> = emptySet(),
    val collectedTimeIds: Set<Int> = emptySet(),
    val trail: List<TrailPoint> = emptyList(),
    val particles: List<Particle> = emptyList(),
    val hitFlashAlpha: Float = 0f,
    val warpFlashAlpha: Float = 0f,
    val waveNumber: Int = 1,
    val hasRevived: Boolean = false,
    val tookDamage: Boolean = false,
    val teleportCooldown: Float = 0f,
    val portalPulse: Float = 0f
)
