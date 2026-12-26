package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CoralRedAccent
import com.example.ui.theme.GoldenStar
import com.example.ui.theme.GrassGreenAccent
import com.example.ui.theme.LavenderAccent
import com.example.ui.theme.MintTealSecondary
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.SunnyAmberTertiary
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

data class RewardCelebrationEvent(
    val id: Long = System.currentTimeMillis(),
    val title: String,
    val subtitle: String,
    val starsEarned: Int = 1,
    val unlockedBadgeTitle: String? = null
)

private data class ConfettiParticle(
    val angleRad: Float,
    val speed: Float,
    val radius: Float,
    val color: Color,
    val shapeType: Int, // 0 = circle, 1 = ribbon rect, 2 = star
    val spinSpeed: Float,
    val startDelay: Float
)

/**
 * Rich, colorful, zero-audio-required visual reward overlay designed specifically
 * to celebrate correct answers and completed activities for hard-of-hearing children.
 */
@Composable
fun VisualRewardOverlay(
    event: RewardCelebrationEvent?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = event != null,
        enter = fadeIn(tween(180)) + scaleIn(
            initialScale = 0.8f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        ),
        exit = fadeOut(tween(220)) + scaleOut(targetScale = 0.85f),
        modifier = modifier
    ) {
        if (event != null) {
            CelebrationContent(
                event = event,
                onDismiss = onDismiss
            )
        }
    }
}

@Composable
private fun CelebrationContent(
    event: RewardCelebrationEvent,
    onDismiss: () -> Unit
) {
    val burstProgress = remember(event.id) { Animatable(0f) }
    val badgeScale = remember(event.id) { Animatable(0.2f) }

    val particles = remember(event.id) {
        val palette = listOf(
            GoldenStar,
            CoralRedAccent,
            SkyBlueLight,
            MintTealSecondary,
            LavenderAccent,
            GrassGreenAccent,
            SunnyAmberTertiary
        )
        val rng = Random(event.id)
        List(56) { idx ->
            ConfettiParticle(
                angleRad = (idx.toFloat() / 56f) * (2f * PI.toFloat()) + rng.nextFloat() * 0.25f,
                speed = 0.45f + rng.nextFloat() * 0.65f,
                radius = 7f + rng.nextFloat() * 9f,
                color = palette[idx % palette.size],
                shapeType = idx % 3,
                spinSpeed = (rng.nextFloat() - 0.5f) * 720f,
                startDelay = rng.nextFloat() * 0.12f
            )
        }
    }

    LaunchedEffect(event.id) {
        badgeScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    LaunchedEffect(event.id) {
        burstProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1900, easing = FastOutSlowInEasing)
        )
        delay(900)
        onDismiss()
    }

    val infiniteTransition = rememberInfiniteTransition(label = "rays")
    val rayRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ray_angle"
    )
    val starBounce by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 520, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "star_bounce"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x88101828))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .testTag("visual_reward_overlay"),
        contentAlignment = Alignment.Center
    ) {
        // Full-screen colorful confetti & rainbow ripple canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height * 0.44f)
            val maxDist = size.minDimension * 0.62f
            val t = burstProgress.value

            // Expanding rainbow shockwave rings
            val ringColors = listOf(GoldenStar, CoralRedAccent, SkyBlueLight, MintTealSecondary)
            ringColors.forEachIndexed { idx, ringColor ->
                val ringT = ((t - idx * 0.08f) / 0.7f).coerceIn(0f, 1f)
                if (ringT > 0f && ringT < 1f) {
                    drawCircle(
                        color = ringColor.copy(alpha = (1f - ringT) * 0.45f),
                        radius = maxDist * 0.9f * ringT,
                        center = center,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = (1f - ringT) * 14f)
                    )
                }
            }

            // Confetti particles bursting outward + gentle gravity drift
            particles.forEach { p ->
                val localT = ((t - p.startDelay) / (1f - p.startDelay)).coerceIn(0f, 1f)
                if (localT > 0f) {
                    val distance = maxDist * p.speed * localT
                    val gravity = 220f * localT * localT
                    val px = center.x + cos(p.angleRad) * distance
                    val py = center.y + sin(p.angleRad) * distance + gravity
                    val alpha = (1f - (localT * localT * 0.85f)).coerceIn(0f, 1f)
                    val color = p.color.copy(alpha = alpha)

                    rotate(degrees = p.spinSpeed * localT, pivot = Offset(px, py)) {
                        when (p.shapeType) {
                            0 -> drawCircle(
                                color = color,
                                radius = p.radius,
                                center = Offset(px, py)
                            )
                            1 -> drawRoundRect(
                                color = color,
                                topLeft = Offset(px - p.radius, py - p.radius * 0.55f),
                                size = Size(p.radius * 2.1f, p.radius * 1.1f),
                                cornerRadius = CornerRadius(4f, 4f)
                            )
                            else -> {
                                val starPath = Path().apply {
                                    val outer = p.radius * 1.35f
                                    val inner = p.radius * 0.55f
                                    for (pt in 0 until 10) {
                                        val r = if (pt % 2 == 0) outer else inner
                                        val a = (pt * 36.0 - 90.0) * PI / 180.0
                                        val x = px + (r * cos(a)).toFloat()
                                        val y = py + (r * sin(a)).toFloat()
                                        if (pt == 0) moveTo(x, y) else lineTo(x, y)
                                    }
                                    close()
                                }
                                drawPath(path = starPath, color = color)
                            }
                        }
                    }
                }
            }
        }

        // Foreground celebration card
        Surface(
            modifier = Modifier
                .padding(horizontal = 28.dp)
                .scale(badgeScale.value)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                ),
            shape = RoundedCornerShape(34.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 10.dp,
            shadowElevation = 18.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                GoldenStar.copy(alpha = 0.16f),
                                MaterialTheme.colorScheme.surface
                            )
                        )
                    )
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Rotating sunburst + bouncing golden star trophy
                Box(
                    modifier = Modifier.size(118.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .rotate(rayRotation)
                    ) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        for (i in 0 until 12) {
                            val angle = (i * 30f) * (PI / 180f).toFloat()
                            val start = Offset(
                                center.x + cos(angle) * 28f,
                                center.y + sin(angle) * 28f
                            )
                            val end = Offset(
                                center.x + cos(angle) * (size.minDimension * 0.48f),
                                center.y + sin(angle) * (size.minDimension * 0.48f)
                            )
                            drawLine(
                                color = if (i % 2 == 0) GoldenStar.copy(alpha = 0.55f) else CoralRedAccent.copy(alpha = 0.35f),
                                start = start,
                                end = end,
                                strokeWidth = 6f,
                                cap = androidx.compose.ui.graphics.StrokeCap.Round
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .scale(starBounce)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(Color(0xFFFFE066), GoldenStar)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = "نجمة مكافأة",
                            tint = Color.White,
                            modifier = Modifier.size(52.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = event.title,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = event.subtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Glowing "+Stars" pill
                Surface(
                    shape = RoundedCornerShape(50),
                    color = GoldenStar.copy(alpha = 0.22f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = SunnyAmberTertiary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "+${event.starsEarned} نجمة جديدة!",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Optional newly unlocked badge banner
                if (event.unlockedBadgeTitle != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = LavenderAccent.copy(alpha = 0.14f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = LavenderAccent
                            )
                            Text(
                                text = "وسام جديد: ${event.unlockedBadgeTitle}",
                                style = MaterialTheme.typography.labelLarge,
                                color = LavenderAccent
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("dismiss_reward_button"),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GrassGreenAccent,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "استمر في التعلّم! 🚀",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
