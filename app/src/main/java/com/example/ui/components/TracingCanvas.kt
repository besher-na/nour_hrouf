package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.CoralRedAccent
import com.example.ui.theme.GrassGreenAccent
import com.example.ui.theme.LavenderAccent
import com.example.ui.theme.MintTealSecondary
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.SunnyAmberTertiary

private data class DrawnStroke(
    val points: List<Offset>,
    val color: Color
)

@Composable
fun InteractiveTracingPad(
    guideText: String,
    accentColor: Color,
    onTraceCompleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    val crayonColors = listOf(
        SkyBluePrimary,
        CoralRedAccent,
        MintTealSecondary,
        SunnyAmberTertiary,
        LavenderAccent
    )
    var selectedColor by remember { mutableStateOf(accentColor) }
    val completedStrokes = remember(guideText) { mutableStateListOf<DrawnStroke>() }
    val currentPoints = remember(guideText) { mutableStateListOf<Offset>() }
    var totalPointsDrawn by remember(guideText) { mutableStateOf(0) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Crayon color picker row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "تتبّع الشكل بإصبعك ✏️",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                crayonColors.forEachIndexed { idx, color ->
                    val isSelected = selectedColor == color
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (isSelected) 3.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.White,
                                shape = CircleShape
                            )
                            .clickable { selectedColor = color }
                            .testTag("trace_color_$idx")
                    )
                }
            }
        }

        // Drawing canvas with faint Arabic guide glyph behind
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(
                    width = 2.dp,
                    color = accentColor.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(26.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            // Subtle notebook guide lines
            Canvas(modifier = Modifier.fillMaxSize()) {
                val midY = size.height / 2f
                drawLine(
                    color = accentColor.copy(alpha = 0.14f),
                    start = Offset(24f, midY),
                    end = Offset(size.width - 24f, midY),
                    strokeWidth = 3f
                )
            }

            // Translucent letter/number guide
            Text(
                text = guideText,
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 136.sp,
                color = accentColor.copy(alpha = 0.16f)
            )

            // Finger-drawing surface
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("tracing_canvas")
                    .pointerInput(guideText, selectedColor) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                currentPoints.clear()
                                currentPoints.add(offset)
                                totalPointsDrawn++
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                currentPoints.add(change.position)
                                totalPointsDrawn++
                            },
                            onDragEnd = {
                                if (currentPoints.isNotEmpty()) {
                                    completedStrokes.add(
                                        DrawnStroke(
                                            points = currentPoints.toList(),
                                            color = selectedColor
                                        )
                                    )
                                    currentPoints.clear()
                                }
                            }
                        )
                    }
            ) {
                fun drawStrokePath(points: List<Offset>, color: Color) {
                    if (points.size < 2) {
                        points.firstOrNull()?.let { pt ->
                            drawCircle(color = color, radius = 10f, center = pt)
                        }
                        return
                    }
                    val path = Path().apply {
                        moveTo(points.first().x, points.first().y)
                        for (i in 1 until points.size) {
                            val prev = points[i - 1]
                            val curr = points[i]
                            quadraticTo(prev.x, prev.y, (prev.x + curr.x) / 2f, (prev.y + curr.y) / 2f)
                        }
                    }
                    drawPath(
                        path = path,
                        color = color,
                        style = Stroke(
                            width = 20f,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }

                completedStrokes.forEach { stroke ->
                    drawStrokePath(stroke.points, stroke.color)
                }
                if (currentPoints.isNotEmpty()) {
                    drawStrokePath(currentPoints, selectedColor)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = {
                    completedStrokes.clear()
                    currentPoints.clear()
                    totalPointsDrawn = 0
                },
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("clear_trace_button"),
                shape = RoundedCornerShape(18.dp)
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("مسح", style = MaterialTheme.typography.labelLarge)
            }

            Button(
                onClick = onTraceCompleted,
                enabled = totalPointsDrawn >= 5,
                modifier = Modifier
                    .weight(1.5f)
                    .height(52.dp)
                    .testTag("complete_trace_button"),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GrassGreenAccent,
                    contentColor = Color.White
                )
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("أحسنت! تم التتبع", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
