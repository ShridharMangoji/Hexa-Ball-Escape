package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BallSkin
import com.example.model.MazeTheme
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.RewardAmber
import com.example.ui.theme.RewardGold
import com.example.ui.theme.SpaceCard
import com.example.ui.theme.SpaceVoid
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextWhite
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HexBackground(
    theme: MazeTheme? = null,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val topColor = theme?.bgTop ?: Color(0xFF0E1842)
    val bottomColor = theme?.bgBottom ?: SpaceVoid
    val glowPrimary = theme?.neonPrimary ?: NeonCyan
    val glowSecondary = theme?.neonSecondary ?: NeonPurple

    val infinite = rememberInfiniteTransition(label = "bg_pulse")
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Reverse),
        label = "pulse"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(topColor, bottomColor, Color(0xFF060818))
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Soft neon nebula glows
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glowPrimary.copy(alpha = 0.22f + pulse * 0.08f), Color.Transparent),
                    center = Offset(size.width * 0.16f, size.height * 0.18f),
                    radius = size.width * 0.72f
                ),
                center = Offset(size.width * 0.16f, size.height * 0.18f),
                radius = size.width * 0.72f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glowSecondary.copy(alpha = 0.24f + (1f - pulse) * 0.07f), Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.76f),
                    radius = size.width * 0.78f
                ),
                center = Offset(size.width * 0.85f, size.height * 0.76f),
                radius = size.width * 0.78f
            )

            // Crisp faint hexagonal grid pattern
            val r = size.width / 8.5f
            val hStep = r * 1.5f
            val vStep = r * kotlin.math.sqrt(3.0).toFloat()
            val cols = (size.width / hStep).toInt() + 2
            val rows = (size.height / vStep).toInt() + 2
            val path = Path()

            for (col in -1..cols) {
                for (row in -1..rows) {
                    val cx = col * hStep
                    val cy = row * vStep + if (col % 2 != 0) vStep * 0.5f else 0f
                    path.reset()
                    for (i in 0..5) {
                        val a = ((i * 60) * PI / 180.0).toFloat()
                        val vx = cx + cos(a) * r
                        val vy = cy + sin(a) * r
                        if (i == 0) path.moveTo(vx, vy) else path.lineTo(vx, vy)
                    }
                    path.close()

                    val hash = (col * 31 + row * 17) and 15
                    if (hash == 2 || hash == 11) {
                        drawPath(
                            path = path,
                            color = glowPrimary.copy(alpha = 0.055f + pulse * 0.03f)
                        )
                    } else if (hash == 6 || hash == 13) {
                        drawPath(
                            path = path,
                            color = glowSecondary.copy(alpha = 0.05f + (1f - pulse) * 0.03f)
                        )
                    }
                    drawPath(
                        path = path,
                        color = glowPrimary.copy(alpha = 0.065f),
                        style = Stroke(width = 1.2f, join = StrokeJoin.Round)
                    )
                }
            }
        }
        content()
    }
}

@Composable
fun HexaLogo(
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Hexa-Ball",
            fontFamily = OrbitronFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontStyle = FontStyle.Italic,
            fontSize = if (compact) 28.sp else 36.sp,
            letterSpacing = 1.2.sp,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.displayLarge.copy(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White, Color(0xFF9AF2FF), NeonCyan)
                ),
                shadow = Shadow(
                    color = NeonCyan.copy(alpha = 0.85f),
                    offset = Offset(0f, 4f),
                    blurRadius = 22f
                )
            )
        )
        Text(
            text = "ESCAPE",
            fontFamily = OrbitronFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontStyle = FontStyle.Italic,
            fontSize = if (compact) 24.sp else 32.sp,
            letterSpacing = 3.5.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.offset(y = (-6).dp),
            style = MaterialTheme.typography.displayMedium.copy(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFF4B8), RewardGold, RewardAmber)
                ),
                shadow = Shadow(
                    color = RewardAmber.copy(alpha = 0.85f),
                    offset = Offset(0f, 4f),
                    blurRadius = 20f
                )
            )
        )
    }
}

@Composable
fun GlossyArcadeButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    topColor: Color = Color(0xFF2E79FF),
    bottomColor: Color = Color(0xFF1538A6),
    lipColor: Color = Color(0xFF0D226A),
    borderColor: Color = Color(0xFF7BE8FF),
    textColor: Color = TextWhite,
    icon: ImageVector? = null,
    height: Dp = 54.dp,
    fontSizeSp: Float = 17f,
    testTag: String = ""
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale = if (pressed) 0.96f else 1f
    val shape = RoundedCornerShape(18.dp)

    Box(
        modifier = modifier
            .scale(scale)
            .heightIn(min = height)
            .clip(shape)
            .background(lipColor)
            .padding(bottom = if (pressed) 2.dp else 5.dp)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
            .border(1.8.dp, borderColor.copy(alpha = 0.9f), shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .let { if (testTag.isNotEmpty()) it.testTag(testTag) else it },
        contentAlignment = Alignment.Center
    ) {
        // Glossy top specular strip
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth(0.92f)
                .padding(top = 3.dp)
                .height(height * 0.34f)
                .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomStart = 20.dp, bottomEnd = 20.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.36f), Color.Transparent)
                    )
                )
        )

        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(10.dp))
            }
            Text(
                text = text,
                color = textColor,
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = fontSizeSp.sp,
                letterSpacing = 0.6.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
fun HexCoinBadge(
    coins: Int,
    onAddClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .heightIn(min = 42.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(SpaceCard.copy(alpha = 0.92f))
            .border(1.5.dp, RewardGold.copy(alpha = 0.7f), RoundedCornerShape(22.dp))
            .padding(start = 10.dp, end = if (onAddClick != null) 4.dp else 14.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.MonetizationOn,
            contentDescription = "Coins",
            tint = RewardGold,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = "%,d".format(coins),
            fontFamily = RajdhaniFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = TextWhite
        )
        if (onAddClick != null) {
            Spacer(Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(SuccessGreen, Color(0xFF059669))))
                    .clickable(onClick = onAddClick)
                    .testTag("add_free_coins_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Watch ad for free coins",
                    tint = SpaceVoid,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun ScreenHeader(
    title: String,
    onBack: () -> Unit,
    coins: Int? = null,
    onAddCoins: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(SpaceCard.copy(alpha = 0.8f))
                .border(1.4.dp, NeonCyan.copy(alpha = 0.5f), CircleShape)
                .testTag("back_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = TextWhite
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = title,
            fontFamily = OrbitronFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = TextWhite,
            modifier = Modifier.weight(1f),
            maxLines = 1
        )
        if (coins != null) {
            HexCoinBadge(coins = coins, onAddClick = onAddCoins)
        }
    }
}

@Composable
fun NeonBallPreview(
    skin: BallSkin,
    size: Dp = 54.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val c = Offset(this.size.width / 2f, this.size.height / 2f)
        val r = this.size.minDimension * 0.36f

        // Outer neon aura
        drawCircle(
            brush = Brush.radialGradient(
                listOf(skin.glowColor.copy(alpha = 0.65f), Color.Transparent),
                center = c,
                radius = r * 1.45f
            ),
            radius = r * 1.45f,
            center = c
        )

        // Core sphere shading
        val ballBrush = if (skin.isRainbow) {
            Brush.sweepGradient(
                listOf(
                    Color(0xFF00D9FF),
                    Color(0xFFA855F7),
                    Color(0xFFFF3F67),
                    Color(0xFFFFD34E),
                    Color(0xFF36E89A),
                    Color(0xFF00D9FF)
                ),
                center = c
            )
        } else {
            Brush.radialGradient(
                colors = listOf(skin.highlightColor, skin.coreColor, skin.rimColor, Color(0xFF090D20)),
                center = Offset(c.x - r * 0.3f, c.y - r * 0.3f),
                radius = r * 1.45f
            )
        }
        drawCircle(brush = ballBrush, radius = r, center = c)
        drawCircle(color = skin.rimColor.copy(alpha = 0.85f), radius = r, center = c, style = Stroke(width = 2.5f))

        // Crisp specular highlight
        drawCircle(
            color = Color.White.copy(alpha = 0.85f),
            radius = r * 0.24f,
            center = Offset(c.x - r * 0.34f, c.y - r * 0.34f)
        )
    }
}

