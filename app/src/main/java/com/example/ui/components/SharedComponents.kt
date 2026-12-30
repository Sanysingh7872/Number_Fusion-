package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinGoldDark
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.LocalGameTheme
import com.example.ui.theme.MountainFar
import com.example.ui.theme.MountainMid
import com.example.ui.theme.MountainNear
import com.example.ui.theme.RibbonCoral
import com.example.ui.theme.TwilightGlow
import com.example.ui.theme.TwilightHorizon
import com.example.ui.theme.TwilightMid
import com.example.ui.theme.TwilightTop
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun TwilightMountainBackground(
    modifier: Modifier = Modifier,
    animateStars: Boolean = true
) {
    val infinite = rememberInfiniteTransition(label = "twilight_stars")
    val twinkle by if (animateStars) {
        infinite.animateFloat(
            initialValue = 0.45f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(2600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "star_alpha"
        )
    } else {
        remember { androidx.compose.runtime.mutableFloatStateOf(0.85f) }
    }

    val stars = remember {
        val rng = Random(2048)
        List(28) {
            Triple(rng.nextFloat(), rng.nextFloat() * 0.56f, 1.4f + rng.nextFloat() * 2.8f)
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(
                0f to TwilightTop,
                0.38f to TwilightMid,
                0.68f to TwilightGlow,
                0.86f to TwilightHorizon,
                1f to MountainFar
            )
        )

        // Subtle moon glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x55FFF1D0), Color(0x00FFF1D0)),
                center = Offset(w * 0.80f, h * 0.16f),
                radius = w * 0.28f
            ),
            center = Offset(w * 0.80f, h * 0.16f),
            radius = w * 0.28f
        )

        // Stars
        stars.forEachIndexed { idx, (sx, sy, sr) ->
            val phase = if (idx % 2 == 0) twinkle else 1.4f - twinkle
            drawCircle(
                color = Color.White.copy(alpha = phase.coerceIn(0.2f, 0.9f)),
                radius = sr * density * 0.8f,
                center = Offset(sx * w, sy * h)
            )
        }

        // Far mountain range
        val farPath = Path().apply {
            moveTo(0f, h)
            lineTo(0f, h * 0.68f)
            lineTo(w * 0.18f, h * 0.56f)
            lineTo(w * 0.36f, h * 0.66f)
            lineTo(w * 0.58f, h * 0.52f)
            lineTo(w * 0.78f, h * 0.63f)
            lineTo(w, h * 0.55f)
            lineTo(w, h)
            close()
        }
        drawPath(farPath, color = MountainFar.copy(alpha = 0.82f))

        // Mid rolling hills
        val midPath = Path().apply {
            moveTo(0f, h)
            lineTo(0f, h * 0.76f)
            quadraticTo(w * 0.24f, h * 0.66f, w * 0.52f, h * 0.76f)
            quadraticTo(w * 0.78f, h * 0.84f, w, h * 0.70f)
            lineTo(w, h)
            close()
        }
        drawPath(midPath, color = MountainMid.copy(alpha = 0.92f))

        // Foreground hills
        val nearPath = Path().apply {
            moveTo(0f, h)
            lineTo(0f, h * 0.86f)
            quadraticTo(w * 0.22f, h * 0.79f, w * 0.48f, h * 0.89f)
            quadraticTo(w * 0.76f, h * 0.96f, w, h * 0.82f)
            lineTo(w, h)
            close()
        }
        drawPath(nearPath, color = MountainNear)
    }
}

@Composable
fun NumberFusionLogo(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Floating playful mini tiles accent above title
        Row(
            horizontalArrangement = Arrangement.spacedBy((-4).dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MiniEmblemTile(value = "2", colorTop = Color(0xFFF68F6F), colorBottom = Color(0xFFE86A50), size = if (compact) 28.dp else 34.dp)
            MiniEmblemTile(value = "4", colorTop = Color(0xFFFADE62), colorBottom = Color(0xFFF2BE29), textDark = true, size = if (compact) 32.dp else 40.dp)
            MiniEmblemTile(value = "8", colorTop = Color(0xFFE772D6), colorBottom = Color(0xFFC442B4), size = if (compact) 28.dp else 34.dp)
        }
        Spacer(modifier = Modifier.height(if (compact) 6.dp else 10.dp))
        Text(
            text = "Number",
            fontFamily = FredokaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = if (compact) 34.sp else 44.sp,
            lineHeight = if (compact) 36.sp else 46.sp,
            color = Color.White,
            style = MaterialTheme.typography.displayLarge.copy(
                shadow = androidx.compose.ui.graphics.Shadow(
                    color = Color(0xFF281845),
                    offset = Offset(0f, 6f),
                    blurRadius = 10f
                )
            )
        )
        Text(
            text = "Fusion",
            fontFamily = FredokaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = if (compact) 38.sp else 48.sp,
            lineHeight = if (compact) 40.sp else 50.sp,
            color = Color(0xFFFFE57F),
            style = MaterialTheme.typography.displayLarge.copy(
                shadow = androidx.compose.ui.graphics.Shadow(
                    color = Color(0xFF311B54),
                    offset = Offset(0f, 6f),
                    blurRadius = 10f
                )
            ),
            modifier = Modifier.offset(y = (-6).dp)
        )
        // Coral ribbon pill
        Surface(
            color = RibbonCoral,
            shape = RoundedCornerShape(50),
            shadowElevation = 6.dp,
            modifier = Modifier
                .offset(y = (-4).dp)
                .border(2.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(50))
        ) {
            Text(
                text = "Merge & Evolve",
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = if (compact) 13.sp else 15.sp,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 5.dp)
            )
        }
    }
}

@Composable
private fun MiniEmblemTile(
    value: String,
    colorTop: Color,
    colorBottom: Color,
    size: Dp,
    textDark: Boolean = false
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .shadow(4.dp, RoundedCornerShape(10.dp))
            .clip(RoundedCornerShape(10.dp))
            .background(Brush.verticalGradient(listOf(colorTop, colorBottom)))
            .border(1.5.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
    ) {
        Text(
            text = value,
            fontFamily = FredokaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.48f).sp,
            color = if (textDark) Color(0xFF292929) else Color.White
        )
    }
}

@Composable
fun GlossyPillButton(
    text: String,
    onClick: () -> Unit,
    topColor: Color,
    bottomColor: Color,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    subtitle: String? = null,
    contentColor: Color = Color.White,
    height: Dp = 60.dp,
    testTag: String = ""
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "pill_scale"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .height(height)
            .shadow(elevation = if (pressed) 2.dp else 8.dp, shape = RoundedCornerShape(50))
            .clip(RoundedCornerShape(50))
            .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
            .border(2.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(50))
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = Color.White.copy(alpha = 0.35f)),
                onClick = onClick
            )
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .padding(horizontal = 22.dp),
        contentAlignment = Alignment.Center
    ) {
        // Subtle glossy top specular band
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth(0.86f)
                .height(height * 0.36f)
                .padding(top = 4.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.18f))
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f, fill = false)
            ) {
                Text(
                    text = text,
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = contentColor,
                    maxLines = 1
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = contentColor.copy(alpha = 0.88f),
                        maxLines = 1
                    )
                }
            }
            if (trailingIcon != null) {
                Spacer(modifier = Modifier.width(10.dp))
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun CoinBadge(
    coins: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = Color(0xCC2B1D4A),
        shadowElevation = 4.dp,
        modifier = modifier
            .border(1.5.dp, CoinGold.copy(alpha = 0.65f), RoundedCornerShape(50))
            .testTag("coin_badge_button")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 8.dp, end = 6.dp, top = 6.dp, bottom = 6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.MonetizationOn,
                contentDescription = "Coins",
                tint = CoinGold,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "%,d".format(coins),
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Color.White
            )
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF4CD964))
                    .border(1.dp, Color.White, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Open shop and rewards",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun ScreenTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    val theme = LocalGameTheme.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(48.dp)
                .shadow(3.dp, CircleShape)
                .clip(CircleShape)
                .background(theme.cardSurface)
                .border(1.dp, theme.boardBorder.copy(alpha = 0.6f), CircleShape)
                .testTag("top_back_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Go back",
                tint = theme.textPrimary
            )
        }
        Text(
            text = title,
            fontFamily = FredokaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            color = theme.textPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp)
        )
        if (trailing != null) {
            trailing()
        } else {
            Spacer(modifier = Modifier.size(48.dp))
        }
    }
}

@Composable
fun StarRow(
    stars: Int,
    maxStars: Int = 3,
    starSize: Dp = 20.dp,
    filledColor: Color = CoinGold,
    emptyColor: Color = Color(0xFFBDB3A3),
    animate: Boolean = false
) {
    val scale = remember { Animatable(if (animate) 0.3f else 1f) }
    LaunchedEffect(animate, stars) {
        if (animate) {
            scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
        }
    }

    Row(
        horizontalArrangement = Arrangement.spacedBy(if (starSize >= 32.dp) 8.dp else 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.scale(scale.value)
    ) {
        for (i in 1..maxStars) {
            val isEarned = i <= stars
            val isMiddle = maxStars == 3 && i == 2 && starSize >= 32.dp
            Icon(
                imageVector = if (isEarned) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                contentDescription = if (isEarned) "Earned star" else "Empty star",
                tint = if (isEarned) filledColor else emptyColor,
                modifier = Modifier
                    .size(if (isMiddle) starSize + 10.dp else starSize)
                    .offset(y = if (isMiddle) (-6).dp else 0.dp)
            )
        }
    }
}

@Composable
fun ConfettiBurst(
    modifier: Modifier = Modifier,
    active: Boolean = true
) {
    if (!active) return
    val infinite = rememberInfiniteTransition(label = "confetti")
    val progress by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "confetti_fall"
    )

    val particles = remember {
        val rng = Random(99)
        val palette = listOf(
            Color(0xFFFFC93C),
            Color(0xFFF47E68),
            Color(0xFF47C7D4),
            Color(0xFF9C6BFF),
            Color(0xFFF78AB3),
            Color(0xFF6FD6A7)
        )
        List(38) {
            ConfettiPiece(
                x = rng.nextFloat(),
                startY = -rng.nextFloat(),
                speed = 0.6f + rng.nextFloat() * 0.9f,
                drift = (rng.nextFloat() - 0.5f) * 0.14f,
                size = 6f + rng.nextFloat() * 9f,
                color = palette[it % palette.size]
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        particles.forEach { p ->
            val yNorm = ((p.startY + progress * p.speed * 1.8f) % 1.25f)
            if (yNorm in -0.05f..1.05f) {
                val xPos = (p.x + sin((progress * 2 * PI).toFloat()) * p.drift) * w
                val yPos = yNorm * h
                drawRoundRect(
                    color = p.color,
                    topLeft = Offset(xPos, yPos),
                    size = androidx.compose.ui.geometry.Size(p.size * density, p.size * 0.55f * density)
                )
            }
        }
    }
}

private data class ConfettiPiece(
    val x: Float,
    val startY: Float,
    val speed: Float,
    val drift: Float,
    val size: Float,
    val color: Color
)
