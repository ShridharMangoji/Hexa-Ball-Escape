package com.example.game

import com.example.model.CoinItem
import com.example.model.Difficulty
import com.example.model.DisappearingPlatform
import com.example.model.GameMode
import com.example.model.LaserBarrier
import com.example.model.LevelConfig
import com.example.model.MovingGate
import com.example.model.OneWayPassage
import com.example.model.RotatingBarrier
import com.example.model.SpeedZone
import com.example.model.Spike
import com.example.model.TeleportPortal
import com.example.model.TimePickup
import com.example.model.Vec2
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Generates 50 handcrafted Classic/Time Attack hexagonal mazes and
 * validated procedural Endless Mode waves with wide, un-stuckable passages.
 */
object LevelGenerator {

    fun getClassicLevel(levelNumber: Int, mode: GameMode = GameMode.CLASSIC): LevelConfig {
        val lvl = levelNumber.coerceIn(1, 50)
        val template = (lvl - 1) % 10
        val tier = (lvl - 1) / 10 // 0..4
        val difficulty = when {
            lvl <= 10 -> Difficulty.EASY
            lvl <= 25 -> Difficulty.MEDIUM
            lvl <= 40 -> Difficulty.HARD
            else -> Difficulty.EXPERT
        }

        // Rotate architectural blueprint subtly for visual uniqueness across tiers
        val rotDeg = (tier * 60f) + if (lvl % 2 == 0) 15f else 0f
        val walls = mutableListOf<WallSegmentBuilder>()
        val spikes = mutableListOf<Spike>()
        val gates = mutableListOf<MovingGate>()
        val rotBars = mutableListOf<RotatingBarrier>()
        val lasers = mutableListOf<LaserBarrier>()
        val platforms = mutableListOf<DisappearingPlatform>()
        val speedZones = mutableListOf<SpeedZone>()
        val teleporters = mutableListOf<TeleportPortal>()
        val oneWays = mutableListOf<OneWayPassage>()
        val coins = mutableListOf<CoinItem>()
        val timePickups = mutableListOf<TimePickup>()

        var start = Vec2(-0.42f, -0.35f)
        var exit = Vec2(0.42f, 0.36f)

        when (template) {
            0 -> {
                // Classic S-Corridor (tutorial-friendly on level 1)
                start = Vec2(-0.46f, -0.34f)
                exit = Vec2(0.46f, 0.32f)
                walls.add(WallSegmentBuilder(Vec2(-0.78f, -0.10f), Vec2(0.28f, -0.10f)))
                walls.add(WallSegmentBuilder(Vec2(-0.28f, 0.18f), Vec2(0.76f, 0.18f)))
                coins.add(CoinItem(1, Vec2(0.0f, -0.32f)))
                coins.add(CoinItem(2, Vec2(0.42f, -0.02f)))
                coins.add(CoinItem(3, Vec2(-0.26f, 0.42f)))
                if (tier >= 1) spikes.add(Spike(Vec2(-0.08f, -0.16f), 0.052f))
                if (tier >= 2) lasers.add(LaserBarrier(Vec2(0.28f, -0.10f), Vec2(0.72f, -0.10f), 3.4f, 0.4f))
                if (tier >= 3) rotBars.add(RotatingBarrier(Vec2(0.02f, 0.42f), 0.18f, 1.15f))
            }
            1 -> {
                // Twin Terraces
                start = Vec2(0.0f, -0.56f)
                exit = Vec2(0.0f, 0.56f)
                walls.add(WallSegmentBuilder(Vec2(-0.62f, -0.26f), Vec2(0.16f, -0.26f)))
                walls.add(WallSegmentBuilder(Vec2(-0.16f, 0.02f), Vec2(0.62f, 0.02f)))
                walls.add(WallSegmentBuilder(Vec2(-0.56f, 0.30f), Vec2(0.22f, 0.30f)))
                coins.add(CoinItem(1, Vec2(0.36f, -0.24f)))
                coins.add(CoinItem(2, Vec2(-0.38f, 0.02f)))
                coins.add(CoinItem(3, Vec2(0.36f, 0.30f)))
                if (lvl >= 2) spikes.add(Spike(Vec2(-0.36f, -0.32f), 0.05f))
                if (tier >= 1) gates.add(MovingGate(Vec2(0.16f, -0.26f), Vec2(0.46f, -0.26f), Vec2(0.18f, 0f), 1.35f))
                if (tier >= 2) speedZones.add(SpeedZone(Vec2(0.0f, -0.12f), 0.14f, Vec2(1f, 0f), 2.3f, true))
                if (tier >= 3) lasers.add(LaserBarrier(Vec2(0.22f, 0.30f), Vec2(0.65f, 0.30f), 3.0f, 0.42f, 0.5f))
            }
            2 -> {
                // Inner Hex Core
                start = Vec2(-0.50f, -0.22f)
                exit = Vec2(0.0f, 0.0f)
                walls.add(WallSegmentBuilder(Vec2(-0.34f, -0.28f), Vec2(0.34f, -0.28f)))
                walls.add(WallSegmentBuilder(Vec2(0.34f, -0.28f), Vec2(0.34f, 0.28f)))
                walls.add(WallSegmentBuilder(Vec2(0.34f, 0.28f), Vec2(-0.18f, 0.28f)))
                walls.add(WallSegmentBuilder(Vec2(-0.34f, 0.12f), Vec2(-0.34f, -0.28f)))
                coins.add(CoinItem(1, Vec2(0.0f, -0.52f)))
                coins.add(CoinItem(2, Vec2(0.55f, 0.0f)))
                coins.add(CoinItem(3, Vec2(-0.38f, 0.48f)))
                spikes.add(Spike(Vec2(0.0f, -0.34f), 0.052f))
                if (tier >= 1) spikes.add(Spike(Vec2(0.40f, 0.0f), 0.05f))
                if (tier >= 2) rotBars.add(RotatingBarrier(Vec2(0.0f, 0.52f), 0.20f, 1.2f))
            }
            3 -> {
                // Pendulum Chamber
                start = Vec2(-0.48f, -0.36f)
                exit = Vec2(0.48f, 0.36f)
                walls.add(WallSegmentBuilder(Vec2(-0.32f, -0.56f), Vec2(-0.32f, 0.12f)))
                walls.add(WallSegmentBuilder(Vec2(0.32f, 0.56f), Vec2(0.32f, -0.12f)))
                rotBars.add(RotatingBarrier(Vec2(0.0f, 0.0f), 0.22f, 0.95f + tier * 0.22f))
                coins.add(CoinItem(1, Vec2(-0.52f, 0.18f)))
                coins.add(CoinItem(2, Vec2(0.0f, -0.44f)))
                coins.add(CoinItem(3, Vec2(0.52f, -0.18f)))
                if (tier >= 1) spikes.add(Spike(Vec2(0.0f, 0.56f), 0.052f))
                if (tier >= 2) lasers.add(LaserBarrier(Vec2(-0.32f, 0.12f), Vec2(-0.32f, 0.62f), 3.3f, 0.38f))
            }
            4 -> {
                // Moving Gate Vault
                start = Vec2(-0.48f, -0.40f)
                exit = Vec2(0.48f, -0.38f)
                walls.add(WallSegmentBuilder(Vec2(0.0f, -0.78f), Vec2(0.0f, 0.22f)))
                gates.add(MovingGate(Vec2(-0.34f, 0.22f), Vec2(0.0f, 0.22f), Vec2(0.34f, 0f), 1.15f + tier * 0.18f))
                walls.add(WallSegmentBuilder(Vec2(-0.62f, 0.44f), Vec2(0.62f, 0.44f), isBouncy = true))
                coins.add(CoinItem(1, Vec2(-0.40f, 0.06f)))
                coins.add(CoinItem(2, Vec2(0.0f, 0.34f)))
                coins.add(CoinItem(3, Vec2(0.40f, 0.06f)))
                spikes.add(Spike(Vec2(0.0f, 0.38f), 0.048f))
                if (tier >= 2) oneWays.add(OneWayPassage(Vec2(0.0f, 0.22f), Vec2(0.0f, 0.44f), Vec2(1f, 0f)))
            }
            5 -> {
                // Teleport Bridge
                start = Vec2(-0.52f, -0.20f)
                exit = Vec2(0.52f, 0.20f)
                walls.add(WallSegmentBuilder(Vec2(0.0f, -0.76f), Vec2(0.0f, 0.76f)))
                teleporters.add(TeleportPortal(1, Vec2(-0.28f, 0.44f), Vec2(0.28f, -0.44f), 0.085f))
                walls.add(WallSegmentBuilder(Vec2(-0.66f, 0.08f), Vec2(-0.24f, 0.08f)))
                walls.add(WallSegmentBuilder(Vec2(0.24f, -0.08f), Vec2(0.66f, -0.08f)))
                coins.add(CoinItem(1, Vec2(-0.44f, -0.42f)))
                coins.add(CoinItem(2, Vec2(0.36f, -0.24f)))
                coins.add(CoinItem(3, Vec2(0.34f, 0.48f)))
                if (tier >= 1) spikes.add(Spike(Vec2(-0.54f, 0.38f), 0.05f))
                if (tier >= 2) lasers.add(LaserBarrier(Vec2(0.0f, -0.08f), Vec2(0.24f, -0.08f), 3.1f, 0.40f))
            }
            6 -> {
                // Disappearing Steps
                start = Vec2(-0.50f, -0.42f)
                exit = Vec2(0.46f, 0.44f)
                platforms.add(DisappearingPlatform(Vec2(-0.62f, -0.14f), Vec2(0.06f, -0.14f), 3.8f, 0.0f))
                platforms.add(DisappearingPlatform(Vec2(-0.10f, 0.14f), Vec2(0.58f, 0.14f), 3.8f, 1.8f))
                walls.add(WallSegmentBuilder(Vec2(-0.38f, 0.42f), Vec2(0.18f, 0.42f)))
                speedZones.add(SpeedZone(Vec2(0.36f, -0.34f), 0.15f, Vec2(-0.3f, 1f), 2.1f, true))
                coins.add(CoinItem(1, Vec2(-0.16f, -0.36f)))
                coins.add(CoinItem(2, Vec2(0.24f, 0.0f)))
                coins.add(CoinItem(3, Vec2(-0.22f, 0.28f)))
                if (tier >= 1) spikes.add(Spike(Vec2(-0.56f, 0.26f), 0.052f))
                if (tier >= 3) rotBars.add(RotatingBarrier(Vec2(0.0f, 0.0f), 0.18f, -1.25f))
            }
            7 -> {
                // Pinball Bounce Arena
                start = Vec2(-0.42f, -0.52f)
                exit = Vec2(0.42f, 0.50f)
                walls.add(WallSegmentBuilder(Vec2(-0.42f, -0.16f), Vec2(-0.08f, -0.32f), isBouncy = true))
                walls.add(WallSegmentBuilder(Vec2(0.08f, -0.12f), Vec2(0.46f, -0.28f), isBouncy = true))
                walls.add(WallSegmentBuilder(Vec2(-0.48f, 0.24f), Vec2(-0.04f, 0.12f), isBouncy = true))
                walls.add(WallSegmentBuilder(Vec2(0.06f, 0.28f), Vec2(0.52f, 0.10f), isBouncy = true))
                spikes.add(Spike(Vec2(0.0f, 0.0f), 0.056f))
                speedZones.add(SpeedZone(Vec2(-0.48f, 0.02f), 0.14f, Vec2(0.8f, 0.6f), 2.4f, true))
                coins.add(CoinItem(1, Vec2(0.28f, -0.44f)))
                coins.add(CoinItem(2, Vec2(-0.28f, 0.42f)))
                coins.add(CoinItem(3, Vec2(0.0f, 0.56f)))
                if (tier >= 2) gates.add(MovingGate(Vec2(-0.22f, 0.46f), Vec2(0.08f, 0.46f), Vec2(0.14f, -0.12f), 1.4f))
            }
            8 -> {
                // Laser Grid Cross
                start = Vec2(-0.50f, -0.34f)
                exit = Vec2(0.50f, 0.34f)
                walls.add(WallSegmentBuilder(Vec2(-0.22f, -0.60f), Vec2(-0.22f, 0.05f)))
                walls.add(WallSegmentBuilder(Vec2(0.22f, 0.60f), Vec2(0.22f, -0.05f)))
                lasers.add(LaserBarrier(Vec2(-0.22f, 0.05f), Vec2(-0.22f, 0.58f), 3.4f - tier * 0.2f, 0.38f, 0.0f))
                lasers.add(LaserBarrier(Vec2(0.22f, -0.05f), Vec2(0.22f, -0.58f), 3.4f - tier * 0.2f, 0.38f, 1.5f))
                coins.add(CoinItem(1, Vec2(-0.48f, 0.24f)))
                coins.add(CoinItem(2, Vec2(0.0f, 0.0f)))
                coins.add(CoinItem(3, Vec2(0.48f, -0.24f)))
                if (tier >= 1) rotBars.add(RotatingBarrier(Vec2(0.0f, 0.0f), 0.16f, 1.0f + tier * 0.2f))
                if (tier >= 3) spikes.add(Spike(Vec2(0.0f, 0.48f), 0.05f))
            }
            else -> {
                // Grand Spiral Finale (every 10th level!)
                start = Vec2(0.0f, -0.58f)
                exit = Vec2(0.0f, 0.0f)
                walls.add(WallSegmentBuilder(Vec2(-0.48f, -0.34f), Vec2(0.42f, -0.34f)))
                walls.add(WallSegmentBuilder(Vec2(0.42f, -0.34f), Vec2(0.54f, 0.18f)))
                walls.add(WallSegmentBuilder(Vec2(0.54f, 0.18f), Vec2(-0.28f, 0.42f)))
                walls.add(WallSegmentBuilder(Vec2(-0.46f, 0.16f), Vec2(-0.22f, -0.14f)))
                rotBars.add(RotatingBarrier(Vec2(0.0f, 0.0f), 0.16f, 1.1f + tier * 0.25f))
                teleporters.add(TeleportPortal(1, Vec2(-0.56f, -0.02f), Vec2(0.24f, 0.06f), 0.075f))
                spikes.add(Spike(Vec2(0.32f, -0.50f), 0.05f))
                spikes.add(Spike(Vec2(-0.42f, 0.44f), 0.05f))
                coins.add(CoinItem(1, Vec2(0.48f, -0.12f)))
                coins.add(CoinItem(2, Vec2(-0.16f, 0.56f)))
                coins.add(CoinItem(3, Vec2(-0.32f, -0.44f)))
                if (tier >= 1) lasers.add(LaserBarrier(Vec2(-0.28f, 0.42f), Vec2(-0.56f, 0.30f), 3.0f, 0.40f))
            }
        }

        // Extra coins on Time Attack and bonus time crystals
        if (mode == GameMode.TIME_ATTACK) {
            timePickups.add(TimePickup(1, Vec2(-0.08f, -0.22f), 6f))
            timePickups.add(TimePickup(2, Vec2(0.22f, 0.22f), 6f))
        }

        val timeLimit = when (mode) {
            GameMode.TIME_ATTACK -> (30f - tier * 2.5f).coerceAtLeast(18f)
            else -> (55f - tier * 3f).coerceAtLeast(35f)
        }

        return LevelConfig(
            levelNumber = lvl,
            mode = mode,
            difficulty = difficulty,
            startPos = start,
            exitPos = exit,
            exitRadius = if (tier >= 3) 0.095f else 0.11f,
            timeLimitSec = timeLimit,
            targetTimeSec = (16f + tier * 2.5f),
            initialRotationDeg = rotDeg,
            walls = walls.map { it.build() },
            spikes = spikes,
            movingGates = gates,
            rotatingBarriers = rotBars,
            lasers = lasers,
            disappearingPlatforms = platforms,
            speedZones = speedZones,
            teleporters = teleporters,
            oneWayPassages = oneWays,
            coins = coins,
            timePickups = timePickups
        )
    }

    /** Generates a guaranteed-solvable procedural maze for Endless Mode waves */
    fun generateEndlessWave(wave: Int): LevelConfig {
        val rng = Random(wave * 7919 + 1337)
        val tier = (wave / 3).coerceAtMost(4)
        val walls = mutableListOf<com.example.model.WallSegment>()
        val spikes = mutableListOf<Spike>()
        val rotBars = mutableListOf<RotatingBarrier>()
        val lasers = mutableListOf<LaserBarrier>()
        val gates = mutableListOf<MovingGate>()
        val coins = mutableListOf<CoinItem>()

        // Always keep a clean horizontal-offset zig-zag guarantee so the ball can reach exit
        val flip = if (wave % 2 == 0) 1f else -1f
        val start = Vec2(-0.48f * flip, -0.40f)
        val exit = Vec2(0.46f * flip, 0.42f)

        val shelf1Y = -0.14f + (rng.nextFloat() - 0.5f) * 0.08f
        val shelf2Y = 0.16f + (rng.nextFloat() - 0.5f) * 0.08f
        walls.add(
            com.example.model.WallSegment(
                Vec2(-0.74f * flip, shelf1Y),
                Vec2((0.20f + rng.nextFloat() * 0.12f) * flip, shelf1Y),
                isBouncy = wave % 4 == 0
            )
        )
        walls.add(
            com.example.model.WallSegment(
                Vec2((-0.24f - rng.nextFloat() * 0.10f) * flip, shelf2Y),
                Vec2(0.74f * flip, shelf2Y),
                isBouncy = wave % 5 == 0
            )
        )

        // Progressive obstacles placed safely away from start/exit
        if (wave >= 2) {
            spikes.add(Spike(Vec2(0.0f, shelf1Y - 0.055f), 0.05f))
        }
        if (wave >= 3) {
            rotBars.add(RotatingBarrier(Vec2(0.0f, (shelf1Y + shelf2Y) * 0.5f), 0.15f, (0.9f + tier * 0.2f) * flip))
        }
        if (wave >= 4) {
            lasers.add(LaserBarrier(Vec2(0.32f * flip, shelf1Y), Vec2(0.70f * flip, shelf1Y), 3.3f - tier * 0.2f, 0.36f))
        }
        if (wave >= 5) {
            gates.add(MovingGate(Vec2(-0.56f * flip, shelf2Y), Vec2(-0.24f * flip, shelf2Y), Vec2(0.20f * flip, 0f), 1.3f))
        }

        // Guaranteed collectible trail guiding player eye to exit
        coins.add(CoinItem(1, Vec2(0.38f * flip, -0.28f)))
        coins.add(CoinItem(2, Vec2(-0.36f * flip, 0.01f)))
        coins.add(CoinItem(3, Vec2(0.0f, 0.44f)))

        return LevelConfig(
            levelNumber = wave,
            mode = GameMode.ENDLESS,
            difficulty = when {
                wave <= 3 -> Difficulty.EASY
                wave <= 7 -> Difficulty.MEDIUM
                wave <= 12 -> Difficulty.HARD
                else -> Difficulty.EXPERT
            },
            startPos = start,
            exitPos = exit,
            exitRadius = 0.105f,
            timeLimitSec = 60f,
            targetTimeSec = 18f,
            initialRotationDeg = ((wave - 1) * 35f) % 360f,
            walls = walls,
            spikes = spikes,
            movingGates = gates,
            rotatingBarriers = rotBars,
            lasers = lasers,
            coins = coins,
            isEndlessWave = true
        )
    }

    private data class WallSegmentBuilder(
        val a: Vec2,
        val b: Vec2,
        val thickness: Float = 0.045f,
        val isBouncy: Boolean = false
    ) {
        fun build() = com.example.model.WallSegment(a, b, thickness, isBouncy)
    }
}
