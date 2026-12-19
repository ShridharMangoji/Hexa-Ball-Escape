package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.model.CoinItem
import com.example.model.DisappearingPlatform
import com.example.model.LaserBarrier
import com.example.model.LevelConfig
import com.example.model.LiveWorldState
import com.example.model.MovingGate
import com.example.model.OneWayPassage
import com.example.model.Particle
import com.example.model.RotatingBarrier
import com.example.model.TrailPoint
import com.example.model.Vec2
import com.example.ui.theme.DangerRed
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.RewardGold
import com.example.ui.theme.SuccessGreen
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

sealed interface PhysicsEvent {
    data class WallBounce(val intensity: Float) : PhysicsEvent
    data class CoinCollected(val coinId: Int, val pos: Vec2) : PhysicsEvent
    data class TimeBonus(val pickupId: Int, val seconds: Float, val pos: Vec2) : PhysicsEvent
    data class Teleported(val from: Vec2, val to: Vec2) : PhysicsEvent
    data class HazardHit(val pos: Vec2, val reason: String) : PhysicsEvent
    data object ExitReached : PhysicsEvent
    data object TimeExpired : PhysicsEvent
}

data class PhysicsStepResult(
    val state: LiveWorldState,
    val events: List<PhysicsEvent>
)

object PhysicsEngine {
    const val HEX_RADIUS = 0.96f
    const val BALL_RADIUS = 0.066f
    private const val GRAVITY = 2.15f
    private const val MAX_SPEED = 2.45f
    private const val DRAG = 0.992f
    private const val WALL_RESTITUTION = 0.42f
    private const val BOUNCY_RESTITUTION = 0.92f
    private const val SUBSTEPS = 8

    /** Pointy-top hexagon vertices inside radius HEX_RADIUS */
    val hexVertices: List<Vec2> = (0 until 6).map { i ->
        val rad = ((30 + i * 60) * PI / 180.0)
        Vec2((cos(rad) * HEX_RADIUS).toFloat(), (sin(rad) * HEX_RADIUS).toFloat())
    }

    fun movingGateEndpoints(gate: MovingGate, simTime: Float): Pair<Vec2, Vec2> {
        val factor = ((sin(simTime * gate.speed + gate.phase) + 1f) * 0.5f)
        val delta = gate.slideOffset * factor
        return (gate.aStart + delta) to (gate.bStart + delta)
    }

    fun rotatingBarrierEndpoints(bar: RotatingBarrier, simTime: Float): Pair<Vec2, Vec2> {
        val angle = bar.initialAngle + simTime * bar.angularSpeed
        val dir = Vec2(cos(angle), sin(angle)) * bar.halfLength
        return (bar.center - dir) to (bar.center + dir)
    }

    /** Returns (isLethal, isWarning) */
    fun laserState(laser: LaserBarrier, simTime: Float): Pair<Boolean, Boolean> {
        val cycle = ((simTime + laser.phase) % laser.period + laser.period) % laser.period
        val normalized = cycle / laser.period
        val isLethal = normalized < laser.dutyCycle
        val isWarning = !isLethal && normalized > (1f - 0.18f)
        return isLethal to isWarning
    }

    /** Returns alpha visibility in 0..1; solid when > 0.35f */
    fun platformAlpha(platform: DisappearingPlatform, simTime: Float): Float {
        val cycle = ((simTime + platform.phase) % platform.period + platform.period) % platform.period
        val norm = cycle / platform.period
        return when {
            norm < 0.52f -> 1f
            norm < 0.68f -> 1f - (norm - 0.52f) / 0.16f // fading out
            norm < 0.90f -> 0.08f // gone
            else -> (norm - 0.90f) / 0.10f // fading back in
        }
    }

    fun step(
        level: LevelConfig,
        current: LiveWorldState,
        dtRaw: Float,
        targetRotateDir: Float, // -1f left, +1f right, 0f idle
        swipeDeltaDeg: Float,
        sensitivity: Float,
        isTimedMode: Boolean,
        trailColor: Color,
        particleScale: Float
    ): PhysicsStepResult {
        val dt = dtRaw.coerceIn(0.001f, 0.045f)
        val events = mutableListOf<PhysicsEvent>()

        val maxAngVel = 105f + sensitivity * 115f // deg/sec
        val targetAngVel = targetRotateDir * maxAngVel
        val nextAngVel = current.mazeAngularVelDeg + (targetAngVel - current.mazeAngularVelDeg) * (dt * 12f).coerceAtMost(1f)
        val nextAngleDeg = current.mazeAngleDeg + nextAngVel * dt + swipeDeltaDeg
        val omegaRad = (nextAngVel * PI / 180.0).toFloat()

        var pos = current.ballPos
        var vel = current.ballVel
        var simTime = current.simTime
        var hitCooldown = false
        var bounceMaxIntensity = 0f
        var collectedCoins = current.collectedCoinIds
        var collectedTimes = current.collectedTimeIds
        var coinsCount = current.coinsCollectedCount
        var score = current.score
        var remaining = current.remainingTimeSec
        var teleportCd = (current.teleportCooldown - dt).coerceAtLeast(0f)
        var warpFlash = (current.warpFlashAlpha - dt * 3.2f).coerceAtLeast(0f)
        var hitFlash = (current.hitFlashAlpha - dt * 3.0f).coerceAtLeast(0f)
        val newParticles = current.particles.mapNotNull { p ->
            val nl = p.life - dt
            if (nl <= 0f) null
            else p.copy(
                x = p.x + p.vx * dt,
                y = p.y + p.vy * dt,
                vy = p.vy + 0.35f * dt,
                life = nl
            )
        }.toMutableList()

        val subDt = dt / SUBSTEPS
        var exitHit = false
        var hazardEvent: PhysicsEvent.HazardHit? = null

        val angleRad = (nextAngleDeg * PI / 180.0).toFloat()
        val gx = GRAVITY * sin(angleRad)
        val gy = GRAVITY * cos(angleRad)

        for (stepIdx in 0 until SUBSTEPS) {
            simTime += subDt

            // Apply gravity in maze-local reference frame
            vel = Vec2(vel.x + gx * subDt, vel.y + gy * subDt)

            // Apply gentle Coriolis/rotational feel so spinning slings/rolls the ball naturally
            val coriolisScale = 0.28f
            vel = Vec2(
                vel.x + (2f * omegaRad * vel.y * coriolisScale) * subDt,
                vel.y - (2f * omegaRad * vel.x * coriolisScale) * subDt
            )

            // Speed zones
            for (zone in level.speedZones) {
                if ((pos - zone.center).length() < zone.radius) {
                    val push = zone.forceDir.normalized() * zone.strength
                    vel = Vec2(
                        vel.x + push.x * subDt,
                        vel.y + push.y * subDt
                    )
                    if (!zone.isBoost) {
                        vel = vel * 0.96f
                    }
                }
            }

            // Clamp speed & damping
            vel = vel * DRAG
            val spd = vel.length()
            if (spd > MAX_SPEED) {
                vel = vel * (MAX_SPEED / spd)
            }

            // Integrate position
            pos = pos + vel * subDt

            // Outer hexagon walls
            for (i in 0 until 6) {
                val a = hexVertices[i]
                val b = hexVertices[(i + 1) % 6]
                val res = resolveCircleSegment(pos, vel, a, b, 0.032f, WALL_RESTITUTION)
                pos = res.first
                vel = res.second
                if (res.third > bounceMaxIntensity) bounceMaxIntensity = res.third
            }

            // Internal static walls
            for (w in level.walls) {
                val rest = if (w.isBouncy) BOUNCY_RESTITUTION else WALL_RESTITUTION
                val res = resolveCircleSegment(pos, vel, w.a, w.b, w.thickness * 0.5f, rest)
                pos = res.first
                vel = res.second
                if (res.third > bounceMaxIntensity) bounceMaxIntensity = res.third
            }

            // Moving gates
            for (gate in level.movingGates) {
                val (ga, gb) = movingGateEndpoints(gate, simTime)
                val res = resolveCircleSegment(pos, vel, ga, gb, gate.thickness * 0.5f, WALL_RESTITUTION)
                pos = res.first
                vel = res.second
                if (res.third > bounceMaxIntensity) bounceMaxIntensity = res.third
            }

            // Rotating barriers
            for (bar in level.rotatingBarriers) {
                val (ba, bb) = rotatingBarrierEndpoints(bar, simTime)
                val res = resolveCircleSegment(pos, vel, ba, bb, bar.thickness * 0.5f, 0.62f)
                pos = res.first
                vel = res.second
                if (res.third > bounceMaxIntensity) bounceMaxIntensity = res.third
            }

            // Disappearing platforms
            for (plat in level.disappearingPlatforms) {
                if (platformAlpha(plat, simTime) > 0.35f) {
                    val res = resolveCircleSegment(pos, vel, plat.a, plat.b, plat.thickness * 0.5f, WALL_RESTITUTION)
                    pos = res.first
                    vel = res.second
                    if (res.third > bounceMaxIntensity) bounceMaxIntensity = res.third
                }
            }

            // One-way passages
            for (ow in level.oneWayPassages) {
                val n = ow.allowedNormal.normalized()
                // Only block if ball is approaching opposite to allowedNormal
                if (vel.dot(n) < 0f) {
                    val res = resolveCircleSegment(pos, vel, ow.a, ow.b, ow.thickness * 0.5f, WALL_RESTITUTION)
                    pos = res.first
                    vel = res.second
                }
            }

            // Teleport portals
            if (teleportCd <= 0f) {
                for (tp in level.teleporters) {
                    if ((pos - tp.entry).length() < tp.radius + BALL_RADIUS * 0.45f) {
                        val from = pos
                        pos = tp.exit
                        teleportCd = 0.85f
                        warpFlash = 0.7f
                        events.add(PhysicsEvent.Teleported(from, tp.exit))
                        spawnBurst(newParticles, tp.exit, NeonCyan, 14, particleScale)
                        break
                    }
                }
            }

            // Collectible coins
            for (c in level.coins) {
                if (c.id !in collectedCoins && (pos - c.pos).length() < BALL_RADIUS + 0.058f) {
                    collectedCoins = collectedCoins + c.id
                    coinsCount += 1
                    score += 10
                    events.add(PhysicsEvent.CoinCollected(c.id, c.pos))
                    spawnBurst(newParticles, c.pos, RewardGold, 10, particleScale)
                }
            }

            // Time Attack pickups
            if (isTimedMode) {
                for (t in level.timePickups) {
                    if (t.id !in collectedTimes && (pos - t.pos).length() < BALL_RADIUS + 0.062f) {
                        collectedTimes = collectedTimes + t.id
                        remaining += t.secondsBonus
                        score += 25
                        events.add(PhysicsEvent.TimeBonus(t.id, t.secondsBonus, t.pos))
                        spawnBurst(newParticles, t.pos, SuccessGreen, 12, particleScale)
                    }
                }
            }

            // Hazards: Static spikes
            if (!hitCooldown) {
                for (spike in level.spikes) {
                    if ((pos - spike.pos).length() < BALL_RADIUS + spike.radius * 0.62f) {
                        hazardEvent = PhysicsEvent.HazardHit(pos, "Spikes")
                        hitCooldown = true
                        hitFlash = 0.9f
                        spawnBurst(newParticles, pos, DangerRed, 18, particleScale)
                        break
                    }
                }
            }

            // Hazards: Pulsing lasers
            if (!hitCooldown) {
                for (laser in level.lasers) {
                    val (isLethal, _) = laserState(laser, simTime)
                    if (isLethal && distancePointToSegment(pos, laser.a, laser.b) < BALL_RADIUS + 0.018f) {
                        hazardEvent = PhysicsEvent.HazardHit(pos, "Laser")
                        hitCooldown = true
                        hitFlash = 0.9f
                        spawnBurst(newParticles, pos, DangerRed, 18, particleScale)
                        break
                    }
                }
            }

            // Escape portal
            if (!hitCooldown && (pos - level.exitPos).length() < level.exitRadius + BALL_RADIUS * 0.35f) {
                exitHit = true
                spawnBurst(newParticles, level.exitPos, SuccessGreen, 26, particleScale)
                break
            }
        }

        // Wall bounce audio/particles
        if (bounceMaxIntensity > 0.28f) {
            events.add(PhysicsEvent.WallBounce(bounceMaxIntensity.coerceIn(0f, 1f)))
            if (bounceMaxIntensity > 0.55f) {
                spawnBurst(newParticles, pos, trailColor, 5, particleScale * 0.7f)
            }
        }

        // Keep ball strictly inside hexagon safety fallback
        val radialLen = pos.length()
        if (radialLen > HEX_RADIUS * 0.93f) {
            pos = pos.normalized() * (HEX_RADIUS * 0.90f)
        }

        // Rolling angle
        val ballAngle = current.ballAngle + (vel.x * 120f + vel.y * 40f) * dt

        // Update trail
        val updatedTrail = buildList {
            for (pt in current.trail) {
                val na = pt.alpha - dt * 3.1f
                if (na > 0.04f) add(pt.copy(alpha = na))
            }
            if (vel.length() > 0.08f) {
                add(TrailPoint(pos.x, pos.y, 0.95f))
            }
        }.takeLast(if (particleScale < 0.6f) 10 else 20)

        // Update timers
        val nextElapsed = current.elapsedPlaySec + dt
        if (isTimedMode && !exitHit && hazardEvent == null) {
            remaining = (remaining - dt).coerceAtLeast(0f)
            if (remaining <= 0f) {
                events.add(PhysicsEvent.TimeExpired)
            }
        }

        hazardEvent?.let { events.add(it) }
        if (exitHit) events.add(PhysicsEvent.ExitReached)

        return PhysicsStepResult(
            state = current.copy(
                ballPos = pos,
                ballVel = vel,
                ballAngle = ballAngle,
                mazeAngleDeg = nextAngleDeg,
                mazeAngularVelDeg = nextAngVel,
                simTime = simTime,
                elapsedPlaySec = nextElapsed,
                remainingTimeSec = remaining,
                score = score,
                coinsCollectedCount = coinsCount,
                collectedCoinIds = collectedCoins,
                collectedTimeIds = collectedTimes,
                trail = updatedTrail,
                particles = newParticles.takeLast(if (particleScale < 0.6f) 40 else 95),
                hitFlashAlpha = hitFlash,
                warpFlashAlpha = warpFlash,
                teleportCooldown = teleportCd,
                portalPulse = (current.portalPulse + dt * 3.4f) % (2f * PI.toFloat())
            ),
            events = events
        )
    }

    private fun resolveCircleSegment(
        center: Vec2,
        vel: Vec2,
        a: Vec2,
        b: Vec2,
        segRadius: Float,
        restitution: Float
    ): Triple<Vec2, Vec2, Float> {
        val ab = b - a
        val abLenSq = ab.lengthSq()
        val t = if (abLenSq > 1e-8f) ((center - a).dot(ab) / abLenSq).coerceIn(0f, 1f) else 0f
        val closest = a + ab * t
        val diff = center - closest
        val dist = diff.length()
        val minDist = BALL_RADIUS + segRadius

        if (dist >= minDist) return Triple(center, vel, 0f)

        val normal = if (dist > 1e-5f) diff * (1f / dist) else Vec2(0f, -1f)
        val penetration = minDist - dist
        val pushedPos = center + normal * penetration

        val vn = vel.dot(normal)
        return if (vn < 0f) {
            val impact = abs(vn)
            val tangent = Vec2(-normal.y, normal.x)
            val vt = vel.dot(tangent) * 0.96f // smooth rolling friction
            val newVn = if (impact > 0.14f) -vn * restitution else 0f
            val newVel = normal * newVn + tangent * vt
            Triple(pushedPos, newVel, (impact / 1.8f).coerceIn(0f, 1f))
        } else {
            Triple(pushedPos, vel, 0f)
        }
    }

    private fun distancePointToSegment(p: Vec2, a: Vec2, b: Vec2): Float {
        val ab = b - a
        val lenSq = ab.lengthSq()
        val t = if (lenSq > 1e-8f) ((p - a).dot(ab) / lenSq).coerceIn(0f, 1f) else 0f
        val closest = a + ab * t
        return hypot(p.x - closest.x, p.y - closest.y)
    }

    private fun spawnBurst(
        target: MutableList<Particle>,
        origin: Vec2,
        color: Color,
        count: Int,
        scale: Float
    ) {
        val actualCount = (count * scale).toInt().coerceAtLeast(2)
        repeat(actualCount) {
            val angle = Random.nextFloat() * 2f * PI.toFloat()
            val speed = 0.25f + Random.nextFloat() * 0.85f
            target.add(
                Particle(
                    x = origin.x,
                    y = origin.y,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed,
                    life = 0.35f + Random.nextFloat() * 0.4f,
                    maxLife = 0.75f,
                    size = 0.014f + Random.nextFloat() * 0.022f,
                    color = color
                )
            )
        }
    }
}
