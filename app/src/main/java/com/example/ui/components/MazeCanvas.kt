package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import com.example.game.PhysicsEngine
import com.example.model.BallSkin
import com.example.model.GraphicsQuality
import com.example.model.LevelConfig
import com.example.model.LiveWorldState
import com.example.model.MazeTheme
import com.example.model.TrailStyle
import com.example.model.Vec2
import com.example.ui.theme.DangerRed
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.RewardAmber
import com.example.ui.theme.RewardGold
import com.example.ui.theme.SuccessGreen
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun MazeCanvas(
    level: LevelConfig,
    world: LiveWorldState,
    ballSkin: BallSkin,
    trailStyle: TrailStyle,
    theme: MazeTheme,
    quality: GraphicsQuality,
    onSwipeRotateDeg: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var lastDragAngleDeg by remember { mutableStateOf<Float?>(null) }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { canvasSize = it }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { start ->
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        lastDragAngleDeg = (atan2(start.y - cy, start.x - cx) * 180.0 / PI).toFloat()
                    },
                    onDragEnd = { lastDragAngleDeg = null },
                    onDragCancel = { lastDragAngleDeg = null },
                    onDrag = { change, _ ->
                        change.consume()
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val curr = (atan2(change.position.y - cy, change.position.x - cx) * 180.0 / PI).toFloat()
                        val prev = lastDragAngleDeg
                        if (prev != null) {
                            var delta = curr - prev
                            while (delta > 180f) delta -= 360f
                            while (delta < -180f) delta += 360f
                            onSwipeRotateDeg(delta * 0.9f)
                        }
                        lastDragAngleDeg = curr
                    }
                )
            }
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val unitRadius = size.minDimension * 0.44f

        fun toScreen(v: Vec2) = Offset(v.x * unitRadius, v.y * unitRadius)

        // Subtle ambient halo behind the entire maze
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(theme.neonPrimary.copy(alpha = 0.24f), Color.Transparent),
                center = center,
                radius = unitRadius * 1.28f
            ),
            radius = unitRadius * 1.28f,
            center = center
        )

        rotate(degrees = world.mazeAngleDeg, pivot = center) {
            drawContext.canvas.save()
            drawContext.canvas.translate(center.x, center.y)

            // Build outer hexagon path
            val hexPath = Path().apply {
                PhysicsEngine.hexVertices.forEachIndexed { idx, v ->
                    val p = toScreen(v)
                    if (idx == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
                }
                close()
            }

            // 3D extruded bevel base beneath hexagon
            val depthOffset = unitRadius * 0.055f
            val baseHexPath = Path().apply {
                PhysicsEngine.hexVertices.forEachIndexed { idx, v ->
                    val p = toScreen(v)
                    if (idx == 0) moveTo(p.x, p.y + depthOffset) else lineTo(p.x, p.y + depthOffset)
                }
                close()
            }
            drawPath(
                path = baseHexPath,
                color = Color(0xFF0A122B),
                style = Stroke(width = unitRadius * 0.09f, join = StrokeJoin.Round)
            )
            drawPath(
                path = baseHexPath,
                color = theme.neonSecondary.copy(alpha = 0.35f),
                style = Stroke(width = unitRadius * 0.045f, join = StrokeJoin.Round)
            )

            // Maze interior floor
            drawPath(
                path = hexPath,
                brush = Brush.radialGradient(
                    colors = listOf(theme.mazeWall.copy(alpha = 0.85f), theme.mazeFloor),
                    center = Offset.Zero,
                    radius = unitRadius
                )
            )

            // Subtle internal hex blueprint lines
            drawCircle(
                color = theme.neonPrimary.copy(alpha = 0.09f),
                radius = unitRadius * 0.62f,
                center = Offset.Zero,
                style = Stroke(width = 1.5f)
            )
            drawCircle(
                color = theme.neonPrimary.copy(alpha = 0.07f),
                radius = unitRadius * 0.32f,
                center = Offset.Zero,
                style = Stroke(width = 1.5f)
            )

            // 1. Speed Zones
            for (zone in level.speedZones) {
                val c = toScreen(zone.center)
                val zr = zone.radius * unitRadius
                val zColor = if (zone.isBoost) NeonCyan else RewardAmber
                drawCircle(
                    brush = Brush.radialGradient(listOf(zColor.copy(alpha = 0.32f), Color.Transparent), c, zr),
                    radius = zr,
                    center = c
                )
                drawCircle(
                    color = zColor.copy(alpha = 0.55f),
                    radius = zr * 0.82f,
                    center = c,
                    style = Stroke(width = 2.5f)
                )
                val dir = zone.forceDir.normalized()
                val arrowEnd = c + Offset(dir.x * zr * 0.48f, dir.y * zr * 0.48f)
                val arrowStart = c - Offset(dir.x * zr * 0.38f, dir.y * zr * 0.38f)
                drawLine(zColor, arrowStart, arrowEnd, strokeWidth = 5f, cap = StrokeCap.Round)
            }

            // 2. Teleport Portals
            for (tp in level.teleporters) {
                drawPortalRing(toScreen(tp.entry), tp.radius * unitRadius, NeonCyan, NeonPurple, world.portalPulse)
                drawPortalRing(toScreen(tp.exit), tp.radius * unitRadius, NeonPurple, NeonCyan, -world.portalPulse)
            }

            // 3. Escape Portal
            drawEscapePortal(
                pos = toScreen(level.exitPos),
                radius = level.exitRadius * unitRadius,
                primary = theme.exitColor,
                secondary = theme.neonPrimary,
                pulse = world.portalPulse
            )

            // 4. Static & Bouncy Walls
            for (w in level.walls) {
                val p1 = toScreen(w.a)
                val p2 = toScreen(w.b)
                val strokeW = w.thickness * unitRadius
                val glowColor = if (w.isBouncy) RewardGold else theme.neonPrimary
                if (quality.glowPasses >= 2) {
                    drawLine(
                        color = glowColor.copy(alpha = 0.25f),
                        start = p1,
                        end = p2,
                        strokeWidth = strokeW * 1.9f,
                        cap = StrokeCap.Round
                    )
                }
                drawLine(
                    color = Color(0xFF0A1432),
                    start = p1,
                    end = p2,
                    strokeWidth = strokeW * 1.25f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = if (w.isBouncy) RewardAmber else theme.mazeWall,
                    start = p1,
                    end = p2,
                    strokeWidth = strokeW,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = glowColor.copy(alpha = 0.95f),
                    start = p1,
                    end = p2,
                    strokeWidth = strokeW * 0.34f,
                    cap = StrokeCap.Round
                )
            }

            // 5. One-Way Passages
            for (ow in level.oneWayPassages) {
                drawLine(
                    color = RewardGold.copy(alpha = 0.72f),
                    start = toScreen(ow.a),
                    end = toScreen(ow.b),
                    strokeWidth = ow.thickness * unitRadius,
                    cap = StrokeCap.Round
                )
            }

            // 6. Disappearing Platforms
            for (plat in level.disappearingPlatforms) {
                val alpha = PhysicsEngine.platformAlpha(plat, world.simTime)
                val p1 = toScreen(plat.a)
                val p2 = toScreen(plat.b)
                drawLine(
                    color = NeonPurple.copy(alpha = alpha * 0.9f),
                    start = p1,
                    end = p2,
                    strokeWidth = plat.thickness * unitRadius,
                    cap = StrokeCap.Round
                )
                if (alpha > 0.35f) {
                    drawLine(
                        color = Color.White.copy(alpha = alpha * 0.65f),
                        start = p1,
                        end = p2,
                        strokeWidth = plat.thickness * unitRadius * 0.28f,
                        cap = StrokeCap.Round
                    )
                }
            }

            // 7. Moving Gates
            for (gate in level.movingGates) {
                val (ga, gb) = PhysicsEngine.movingGateEndpoints(gate, world.simTime)
                val p1 = toScreen(ga)
                val p2 = toScreen(gb)
                val sw = gate.thickness * unitRadius
                drawLine(NeonCyan.copy(alpha = 0.28f), p1, p2, sw * 1.9f, cap = StrokeCap.Round)
                drawLine(Color(0xFF1E3A8A), p1, p2, sw, cap = StrokeCap.Round)
                drawLine(NeonCyan, p1, p2, sw * 0.38f, cap = StrokeCap.Round)
            }

            // 8. Rotating Barriers
            for (bar in level.rotatingBarriers) {
                val (ba, bb) = PhysicsEngine.rotatingBarrierEndpoints(bar, world.simTime)
                val p1 = toScreen(ba)
                val p2 = toScreen(bb)
                val sw = bar.thickness * unitRadius
                drawLine(NeonPurple.copy(alpha = 0.3f), p1, p2, sw * 1.9f, cap = StrokeCap.Round)
                drawLine(Color(0xFF4C1D95), p1, p2, sw, cap = StrokeCap.Round)
                drawLine(Color(0xFFE879F9), p1, p2, sw * 0.35f, cap = StrokeCap.Round)
                drawCircle(RewardGold, radius = sw * 0.55f, center = toScreen(bar.center))
            }

            // 9. Pulsing Laser Barriers
            for (laser in level.lasers) {
                val (isLethal, isWarning) = PhysicsEngine.laserState(laser, world.simTime)
                val p1 = toScreen(laser.a)
                val p2 = toScreen(laser.b)
                // Emitter nodes
                drawCircle(Color(0xFF334155), radius = unitRadius * 0.032f, center = p1)
                drawCircle(Color(0xFF334155), radius = unitRadius * 0.032f, center = p2)
                if (isLethal) {
                    drawLine(DangerRed.copy(alpha = 0.42f), p1, p2, unitRadius * 0.068f, cap = StrokeCap.Round)
                    drawLine(DangerRed, p1, p2, unitRadius * 0.028f, cap = StrokeCap.Round)
                    drawLine(Color.White, p1, p2, unitRadius * 0.01f, cap = StrokeCap.Round)
                } else if (isWarning) {
                    val blink = (sin(world.simTime * 28f) > 0f)
                    if (blink) {
                        drawLine(RewardGold.copy(alpha = 0.7f), p1, p2, unitRadius * 0.015f, cap = StrokeCap.Round)
                    }
                }
            }

            // 10. Static Spikes
            for (spike in level.spikes) {
                val sp = toScreen(spike.pos)
                val sr = spike.radius * unitRadius
                val spikePath = Path().apply {
                    moveTo(sp.x, sp.y - sr * 1.15f)
                    lineTo(sp.x + sr * 0.9f, sp.y + sr * 0.65f)
                    lineTo(sp.x - sr * 0.9f, sp.y + sr * 0.65f)
                    close()
                }
                drawCircle(DangerRed.copy(alpha = 0.25f), radius = sr * 1.25f, center = sp)
                drawPath(spikePath, color = DangerRed)
                drawPath(spikePath, color = Color(0xFFFFB4C4), style = Stroke(width = 2.2f, join = StrokeJoin.Round))
            }

            // 11. Collectible Coins
            val coinBob = sin(world.simTime * 5f) * unitRadius * 0.009f
            for (c in level.coins) {
                if (c.id !in world.collectedCoinIds) {
                    val cp = toScreen(c.pos) + Offset(0f, coinBob)
                    val cr = unitRadius * 0.052f
                    drawCircle(RewardGold.copy(alpha = 0.30f), radius = cr * 1.7f, center = cp)
                    drawCircle(
                        brush = Brush.radialGradient(listOf(Color(0xFFFFF5B8), RewardGold, RewardAmber), cp, cr),
                        radius = cr,
                        center = cp
                    )
                    drawCircle(Color.White.copy(alpha = 0.8f), radius = cr * 0.55f, center = cp, style = Stroke(width = 2f))
                }
            }

            // 12. Time Attack Pickups
            for (tp in level.timePickups) {
                if (tp.id !in world.collectedTimeIds) {
                    val pos = toScreen(tp.pos)
                    val tr = unitRadius * 0.058f
                    drawCircle(SuccessGreen.copy(alpha = 0.32f), radius = tr * 1.7f, center = pos)
                    drawCircle(SuccessGreen, radius = tr, center = pos)
                    drawCircle(Color.White, radius = tr * 0.65f, center = pos, style = Stroke(width = 2.5f))
                }
            }

            // 13. Outer glowing hexagon rim
            if (quality.glowPasses >= 2) {
                drawPath(
                    path = hexPath,
                    color = theme.neonPrimary.copy(alpha = 0.28f),
                    style = Stroke(width = unitRadius * 0.095f, join = StrokeJoin.Round)
                )
            }
            drawPath(
                path = hexPath,
                brush = Brush.linearGradient(
                    colors = listOf(theme.neonPrimary, theme.neonSecondary, theme.neonPrimary),
                    start = Offset(-unitRadius, -unitRadius),
                    end = Offset(unitRadius, unitRadius)
                ),
                style = Stroke(width = unitRadius * 0.048f, join = StrokeJoin.Round)
            )
            drawPath(
                path = hexPath,
                color = Color.White.copy(alpha = 0.65f),
                style = Stroke(width = 2.5f, join = StrokeJoin.Round)
            )

            // 14. Ball Trail
            world.trail.forEachIndexed { idx, pt ->
                val tColor = if (trailStyle.isRainbow) {
                    val hue = ((idx * 32f + world.simTime * 160f) % 360f)
                    Color.hsl(hue, 0.95f, 0.62f)
                } else {
                    if (idx % 2 == 0) trailStyle.primaryColor else trailStyle.secondaryColor
                }
                val tr = PhysicsEngine.BALL_RADIUS * unitRadius * (0.25f + pt.alpha * 0.68f)
                drawCircle(
                    color = tColor.copy(alpha = pt.alpha * 0.42f),
                    radius = tr,
                    center = Offset(pt.x * unitRadius, pt.y * unitRadius)
                )
            }

            // 15. Burst Particles
            for (p in world.particles) {
                val frac = (p.life / p.maxLife).coerceIn(0f, 1f)
                drawCircle(
                    color = p.color.copy(alpha = frac),
                    radius = p.size * unitRadius * (0.6f + frac * 0.5f),
                    center = Offset(p.x * unitRadius, p.y * unitRadius)
                )
            }

            // 16. The Physics Ball!
            val bp = toScreen(world.ballPos)
            val br = PhysicsEngine.BALL_RADIUS * unitRadius
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(ballSkin.glowColor.copy(alpha = 0.55f), Color.Transparent),
                    center = bp,
                    radius = br * 1.95f
                ),
                radius = br * 1.95f,
                center = bp
            )
            val ballBrush = if (ballSkin.isRainbow) {
                Brush.sweepGradient(
                    listOf(NeonCyan, NeonPurple, DangerRed, RewardGold, SuccessGreen, NeonCyan),
                    center = bp
                )
            } else {
                Brush.radialGradient(
                    colors = listOf(ballSkin.highlightColor, ballSkin.coreColor, ballSkin.rimColor, Color(0xFF0A1024)),
                    center = Offset(bp.x - br * 0.32f, bp.y - br * 0.32f),
                    radius = br * 1.45f
                )
            }
            drawCircle(brush = ballBrush, radius = br, center = bp)
            drawCircle(ballSkin.rimColor.copy(alpha = 0.9f), radius = br, center = bp, style = Stroke(width = 2.4f))
            // Glossy specular dot
            drawCircle(
                color = Color.White.copy(alpha = 0.9f),
                radius = br * 0.25f,
                center = Offset(bp.x - br * 0.32f, bp.y - br * 0.32f)
            )

            drawContext.canvas.restore()
        }

        // Screen-space hazard/warp flash feedback
        if (world.hitFlashAlpha > 0.02f) {
            drawRect(color = DangerRed.copy(alpha = world.hitFlashAlpha * 0.32f))
        }
        if (world.warpFlashAlpha > 0.02f) {
            drawRect(color = NeonCyan.copy(alpha = world.warpFlashAlpha * 0.22f))
        }
    }
}

private fun DrawScope.drawEscapePortal(
    pos: Offset,
    radius: Float,
    primary: Color,
    secondary: Color,
    pulse: Float
) {
    val scale = 0.94f + sin(pulse) * 0.09f
    drawCircle(
        brush = Brush.radialGradient(
            listOf(primary.copy(alpha = 0.6f), secondary.copy(alpha = 0.28f), Color.Transparent),
            center = pos,
            radius = radius * 1.65f * scale
        ),
        radius = radius * 1.65f * scale,
        center = pos
    )
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color.White, primary, secondary),
            center = pos,
            radius = radius * scale
        ),
        radius = radius * 0.85f * scale,
        center = pos
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.9f),
        radius = radius * 1.04f,
        center = pos,
        style = Stroke(width = 3.2f)
    )
    // Spinning chevron ring dots
    for (i in 0 until 6) {
        val a = pulse + (i * PI / 3.0).toFloat()
        val dot = Offset(pos.x + cos(a) * radius * 0.98f, pos.y + sin(a) * radius * 0.98f)
        drawCircle(color = RewardGold, radius = radius * 0.13f, center = dot)
    }
}

private fun DrawScope.drawPortalRing(
    pos: Offset,
    radius: Float,
    inner: Color,
    outer: Color,
    pulse: Float
) {
    drawCircle(
        brush = Brush.radialGradient(listOf(inner.copy(alpha = 0.7f), outer.copy(alpha = 0.2f), Color.Transparent), pos, radius * 1.5f),
        radius = radius * 1.5f,
        center = pos
    )
    drawCircle(outer, radius = radius, center = pos, style = Stroke(width = 4.5f))
    drawCircle(inner, radius = radius * (0.62f + sin(pulse) * 0.08f), center = pos, style = Stroke(width = 3f))
}
