package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.data.model.ArticulationType
import com.example.ui.theme.CoralRedAccent
import com.example.ui.theme.GoldenStar
import com.example.ui.theme.MintTealSecondary
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.SunnyAmberTertiary
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws an animated visual mouth/articulation guide tailored to how the Arabic sound is produced,
 * helping hard-of-hearing children observe lip shape, tongue position, and airflow/vibration.
 */
@Composable
fun ArticulationMouthVisual(
    articulationType: ArticulationType,
    isPulsing: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "mouth_pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.0f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isPulsing) 550 else 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_value"
    )

    Box(
        modifier = modifier
            .size(92.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(accentColor.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f

            // Pulsing sensory halo
            val haloAlpha = if (isPulsing) 0.25f + pulse * 0.35f else 0.12f + pulse * 0.12f
            drawCircle(
                color = accentColor.copy(alpha = haloAlpha),
                radius = (w.coerceAtMost(h) * 0.45f) + (pulse * 6f),
                center = Offset(cx, cy)
            )

            // Outer lips outline
            val mouthOpenY = when (articulationType) {
                ArticulationType.LIPS -> 6f + pulse * 8f
                ArticulationType.TONGUE_TIP -> 12f + pulse * 6f
                ArticulationType.TONGUE_BACK -> 15f + pulse * 6f
                ArticulationType.THROAT -> 18f + pulse * 8f
            }

            // Inner oral cavity
            drawOval(
                color = Color(0xFF88292F),
                topLeft = Offset(cx - w * 0.28f, cy - mouthOpenY * 0.8f),
                size = Size(w * 0.56f, mouthOpenY * 1.6f)
            )

            // Upper teeth
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(cx - w * 0.18f, cy - mouthOpenY * 0.72f),
                size = Size(w * 0.36f, h * 0.08f),
                cornerRadius = CornerRadius(4f, 4f)
            )

            // Tongue indicator depending on articulation type
            when (articulationType) {
                ArticulationType.TONGUE_TIP -> {
                    // Tongue tip forward
                    drawOval(
                        color = Color(0xFFFF8A80),
                        topLeft = Offset(cx - w * 0.14f, cy - mouthOpenY * 0.1f),
                        size = Size(w * 0.28f, h * 0.18f)
                    )
                }
                ArticulationType.TONGUE_BACK -> {
                    // Raised back/middle tongue arch
                    drawOval(
                        color = Color(0xFFFF8A80),
                        topLeft = Offset(cx - w * 0.18f, cy + mouthOpenY * 0.05f),
                        size = Size(w * 0.36f, h * 0.18f)
                    )
                }
                ArticulationType.LIPS -> {
                    // Lip vibration highlight dots
                    drawCircle(
                        color = GoldenStar,
                        radius = 4f + pulse * 2f,
                        center = Offset(cx, cy - mouthOpenY * 0.8f)
                    )
                }
                ArticulationType.THROAT -> {
                    // Throat vibration rings at bottom
                    drawArc(
                        color = SunnyAmberTertiary,
                        startAngle = 20f,
                        sweepAngle = 140f,
                        useCenter = false,
                        topLeft = Offset(cx - w * 0.22f, cy + h * 0.16f),
                        size = Size(w * 0.44f, h * 0.22f),
                        style = Stroke(width = 3.5f, cap = StrokeCap.Round)
                    )
                }
            }

            // Friendly curved lips
            val lipPath = Path().apply {
                moveTo(cx - w * 0.32f, cy)
                quadraticTo(cx, cy - mouthOpenY * 1.35f, cx + w * 0.32f, cy)
                quadraticTo(cx, cy + mouthOpenY * 1.35f, cx - w * 0.32f, cy)
                close()
            }
            drawPath(
                path = lipPath,
                color = CoralRedAccent,
                style = Stroke(width = 5f, cap = StrokeCap.Round)
            )

            // Visual airflow lines when pulsing
            if (isPulsing) {
                for (i in -1..1) {
                    val startX = cx + w * 0.36f
                    val endX = startX + 10f + pulse * 10f
                    val y = cy + i * 9f
                    drawLine(
                        color = accentColor,
                        start = Offset(startX, y),
                        end = Offset(endX, y + i * 3f),
                        strokeWidth = 3f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}

/**
 * Draws friendly stylized counting hands (1 hand for 0-5, 2 hands for 6-10)
 * so the child visually associates the Arabic numeral with raised fingers.
 */
@Composable
fun FingerCountingHandVisual(
    count: Int,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val clamped = count.coerceIn(0, 10)
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (clamped <= 5) {
            SingleHandCanvas(raisedFingers = clamped, accentColor = accentColor, isMirrored = false)
        } else {
            SingleHandCanvas(raisedFingers = 5, accentColor = accentColor, isMirrored = false)
            SingleHandCanvas(raisedFingers = clamped - 5, accentColor = accentColor, isMirrored = true)
        }
    }
}

@Composable
private fun SingleHandCanvas(
    raisedFingers: Int,
    accentColor: Color,
    isMirrored: Boolean
) {
    val palmColor = Color(0xFFFFCC99)
    val palmBorder = Color(0xFFE0A370)

    Canvas(modifier = Modifier.size(90.dp)) {
        val w = size.width
        val h = size.height
        val cx = w / 2f

        // Palm base
        drawRoundRect(
            color = palmColor,
            topLeft = Offset(cx - w * 0.24f, h * 0.46f),
            size = Size(w * 0.48f, h * 0.40f),
            cornerRadius = CornerRadius(24f, 24f)
        )
        drawRoundRect(
            color = palmBorder,
            topLeft = Offset(cx - w * 0.24f, h * 0.46f),
            size = Size(w * 0.48f, h * 0.40f),
            cornerRadius = CornerRadius(24f, 24f),
            style = Stroke(width = 2.5f)
        )

        // Finger specs: 4 upper fingers + thumb
        val fingerXOffsets = listOf(-0.18f, -0.06f, 0.06f, 0.18f)
        val fingerHeights = listOf(0.28f, 0.34f, 0.31f, 0.24f)

        // Raise fingers in natural counting order: index(0 or 3), middle, ring, pinky, then thumb
        val order = if (!isMirrored) listOf(0, 1, 2, 3) else listOf(3, 2, 1, 0)
        val raisedIndices = mutableSetOf<Int>()
        for (i in 0 until raisedFingers.coerceAtMost(4)) {
            raisedIndices.add(order[i])
        }
        val thumbRaised = raisedFingers >= 5

        // Draw 4 main fingers
        for (i in 0..3) {
            val fx = cx + w * fingerXOffsets[i]
            val isUp = raisedIndices.contains(i)
            val fh = if (isUp) h * fingerHeights[i] else h * 0.11f
            val fy = if (isUp) h * 0.49f - fh else h * 0.44f

            drawRoundRect(
                color = if (isUp) palmColor else Color(0xFFF3B785),
                topLeft = Offset(fx - w * 0.052f, fy),
                size = Size(w * 0.104f, fh),
                cornerRadius = CornerRadius(14f, 14f)
            )
            drawRoundRect(
                color = palmBorder,
                topLeft = Offset(fx - w * 0.052f, fy),
                size = Size(w * 0.104f, fh),
                cornerRadius = CornerRadius(14f, 14f),
                style = Stroke(width = 2f)
            )

            if (isUp) {
                drawCircle(
                    color = accentColor,
                    radius = 5.5f,
                    center = Offset(fx, fy - 7f)
                )
            }
        }

        // Thumb
        val thumbSide = if (!isMirrored) -1f else 1f
        val thumbStart = Offset(cx + thumbSide * w * 0.22f, h * 0.65f)
        val thumbEnd = if (thumbRaised) {
            Offset(cx + thumbSide * w * 0.40f, h * 0.46f)
        } else {
            Offset(cx + thumbSide * w * 0.10f, h * 0.60f)
        }
        drawLine(
            color = if (thumbRaised) palmColor else Color(0xFFF3B785),
            start = thumbStart,
            end = thumbEnd,
            strokeWidth = w * 0.11f,
            cap = StrokeCap.Round
        )
        if (thumbRaised) {
            drawCircle(
                color = accentColor,
                radius = 5.5f,
                center = Offset(thumbEnd.x + thumbSide * 6f, thumbEnd.y - 6f)
            )
        }

        // If 0 fingers raised, draw a soft closed-fist highlight badge
        if (raisedFingers == 0) {
            drawCircle(
                color = accentColor.copy(alpha = 0.25f),
                radius = w * 0.14f,
                center = Offset(cx, h * 0.65f)
            )
        }
    }
}

/**
 * Animated rainbow soundwave / rhythm visualizer bar.
 * Makes rhythm and speech visible for hard-of-hearing learners.
 */
@Composable
fun VisualSoundWaveBar(
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "wave")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )
    val barColors = listOf(SkyBlueLight, MintTealSecondary, SunnyAmberTertiary, CoralRedAccent, SkyBlueLight)

    Row(
        modifier = modifier.height(26.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        barColors.forEachIndexed { index, color ->
            val factor = if (isActive) {
                0.35f + 0.65f * ((sin(phase + index * 0.9f) + 1f) / 2f)
            } else {
                0.28f + 0.08f * cos(index.toFloat())
            }
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height((24f * factor).dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (isActive) color else color.copy(alpha = 0.45f))
            )
        }
    }
}
