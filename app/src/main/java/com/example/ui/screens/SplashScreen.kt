package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.HexBackground
import com.example.ui.components.HexaLogo
import com.example.ui.theme.DangerRed
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.RewardAmber
import com.example.ui.theme.RewardGold
import com.example.ui.theme.SpaceCard
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextWhite
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val progress = remember { Animatable(0f) }
    val infinite = rememberInfiniteTransition(label = "splash")
    val spin by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing)),
        label = "spin"
    )
    val bob by infinite.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Reverse),
        label = "bob"
    )

    LaunchedEffect(Unit) {
        progress.animateTo(1f, animationSpec = tween(1900))
        delay(220)
        onFinished()
    }

    HexBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 28.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            HexaLogo(compact = false)
            Spacer(Modifier.height(28.dp))

            // Animated rainbow neon hexagon with glossy metallic ball
            Canvas(modifier = Modifier.size(230.dp)) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val outerR = size.minDimension * 0.42f

                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(NeonPurple.copy(alpha = 0.45f), NeonCyan.copy(alpha = 0.18f), Color.Transparent),
                        center = center,
                        radius = outerR * 1.35f
                    ),
                    radius = outerR * 1.35f,
                    center = center
                )

                rotate(spin * 0.35f, pivot = center) {
                    val hexPath = Path().apply {
                        for (i in 0..5) {
                            val a = ((30 + i * 60) * PI / 180.0).toFloat()
                            val pt = Offset(center.x + cos(a) * outerR, center.y + sin(a) * outerR)
                            if (i == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                        }
                        close()
                    }
                    drawPath(hexPath, color = Color(0xFF10183B))
                    drawPath(
                        path = hexPath,
                        brush = Brush.sweepGradient(
                            listOf(NeonCyan, NeonPurple, DangerRed, RewardGold, SuccessGreen, NeonCyan),
                            center = center
                        ),
                        style = Stroke(width = 22f, join = StrokeJoin.Round)
                    )
                    drawPath(
                        path = hexPath,
                        color = Color.White.copy(alpha = 0.7f),
                        style = Stroke(width = 4f, join = StrokeJoin.Round)
                    )
                }

                // Floating chrome ball inside
                val ballCenter = Offset(center.x, center.y + bob)
                val ballR = outerR * 0.46f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White, Color(0xFF9DE4FF), Color(0xFF2858B8), Color(0xFF0A1230)),
                        center = Offset(ballCenter.x - ballR * 0.3f, ballCenter.y - ballR * 0.3f),
                        radius = ballR * 1.45f
                    ),
                    radius = ballR,
                    center = ballCenter
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.9f),
                    radius = ballR * 0.24f,
                    center = Offset(ballCenter.x - ballR * 0.34f, ballCenter.y - ballR * 0.34f)
                )
            }

            Spacer(Modifier.height(44.dp))

            // Glossy gold loading progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.84f)
                    .height(20.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SpaceCard)
                    .border(1.5.dp, NeonCyan.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                    .padding(3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(progress.value.coerceIn(0.05f, 1f))
                        .clip(RoundedCornerShape(9.dp))
                        .background(
                            Brush.horizontalGradient(listOf(RewardGold, RewardAmber, NeonCyan))
                        )
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Loading... ${(progress.value * 100).toInt()}%",
                color = TextWhite,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Rotate · Navigate · Escape",
                color = NeonCyan.copy(alpha = 0.85f),
                fontFamily = PoppinsFontFamily,
                fontSize = 12.sp
            )
        }
    }
}
