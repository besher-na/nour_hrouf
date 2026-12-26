package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.ArabicCurriculum
import com.example.data.model.ArabicNumber
import com.example.ui.components.FingerCountingHandVisual
import com.example.ui.components.InteractiveTracingPad
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.GoldenStar
import com.example.ui.theme.GrassGreenAccent
import com.example.ui.theme.SunnyAmberTertiary
import com.example.ui.viewmodel.LearningUiState

@Composable
fun NumbersScreen(
    uiState: LearningUiState,
    onTapCountDot: (ArabicNumber, Int) -> Unit,
    onCountCompleted: (ArabicNumber) -> Unit,
    onTraceCompleted: (ArabicNumber) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedNumber by remember { mutableStateOf<ArabicNumber?>(null) }

    BackHandler(enabled = selectedNumber != null) {
        selectedNumber = null
    }

    AnimatedContent(
        targetState = selectedNumber,
        label = "numbers_transition",
        modifier = modifier.fillMaxSize()
    ) { activeNumber ->
        if (activeNumber == null) {
            Column(modifier = Modifier.fillMaxSize()) {
                Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
                    Text(
                        text = "عالم الأرقام الممتعة 🔢",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "تعلّم العدّ بالأصابع التفاعلية والأشكال المضيئة",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 112.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(ArabicCurriculum.numbers, key = { it.id }) { number ->
                        val stars = uiState.progressMap[number.id]?.stars ?: 0
                        val accent = Color(number.accentHex)
                        val glyph = if (uiState.settings.useEasternDigits) {
                            number.easternGlyph
                        } else {
                            number.westernGlyph
                        }

                        Card(
                            onClick = { selectedNumber = number },
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                            modifier = Modifier
                                .height(132.dp)
                                .testTag("number_tile_${number.value}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .border(
                                        width = if (stars > 0) 2.dp else 1.dp,
                                        color = if (stars > 0) accent.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                        shape = RoundedCornerShape(24.dp)
                                    )
                                    .padding(10.dp)
                            ) {
                                if (stars > 0) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = "مكتمل",
                                        tint = GoldenStar,
                                        modifier = Modifier
                                            .size(18.dp)
                                            .align(Alignment.TopEnd)
                                    )
                                }

                                Column(
                                    modifier = Modifier.align(Alignment.Center),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = glyph,
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 44.sp,
                                        color = accent
                                    )
                                    Text(
                                        text = "${number.objectEmoji} ${number.wordName}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            NumberDetailContent(
                number = activeNumber,
                uiState = uiState,
                onBack = { selectedNumber = null },
                onTapCountDot = { idx -> onTapCountDot(activeNumber, idx) },
                onCountCompleted = { onCountCompleted(activeNumber) },
                onTraceCompleted = { onTraceCompleted(activeNumber) }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NumberDetailContent(
    number: ArabicNumber,
    uiState: LearningUiState,
    onBack: () -> Unit,
    onTapCountDot: (Int) -> Unit,
    onCountCompleted: () -> Unit,
    onTraceCompleted: () -> Unit
) {
    val accent = Color(number.accentHex)
    val glyph = if (uiState.settings.useEasternDigits) number.easternGlyph else number.westernGlyph
    val stars = uiState.progressMap[number.id]?.stars ?: 0
    val scrollState = rememberScrollState()

    var tappedIndices by remember(number.id) { mutableStateOf(setOf<Int>()) }
    var countRewarded by remember(number.id) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .testTag("number_back_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع للأرقام")
            }

            Text(
                text = "الرقم ${number.wordName}",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            Surface(
                shape = RoundedCornerShape(50),
                color = GoldenStar.copy(alpha = 0.2f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    repeat(3) { idx ->
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = if (idx < stars) SunnyAmberTertiary else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Giant Number + Visual Finger Counting Hands
        Card(
            shape = RoundedCornerShape(30.dp),
            colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.10f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(106.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(2.5.dp, accent, RoundedCornerShape(26.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = glyph,
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 60.sp,
                            color = accent
                        )
                    }

                    FingerCountingHandVisual(
                        count = number.value,
                        accentColor = accent
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PanTool,
                            contentDescription = null,
                            tint = SunnyAmberTertiary,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = "إشارة اليد للرقم",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = number.signHint,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Interactive Tap-to-Count Objects
        if (number.value > 0) {
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "اضغط على كل شكل لتعدّها (${tappedIndices.size}/${number.value})",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        OutlinedButton(
                            onClick = {
                                tappedIndices = emptySet()
                                countRewarded = false
                            },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "إعادة العد", modifier = Modifier.size(16.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        repeat(number.value) { idx ->
                            val isTapped = tappedIndices.contains(idx)
                            val scale by animateFloatAsState(
                                targetValue = if (isTapped) 1.12f else 1f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                label = "dot_scale"
                            )
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .scale(scale)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(
                                        if (isTapped) GrassGreenAccent.copy(alpha = 0.18f)
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .border(
                                        width = 2.dp,
                                        color = if (isTapped) GrassGreenAccent else accent.copy(alpha = 0.35f),
                                        shape = RoundedCornerShape(18.dp)
                                    )
                                    .clickable {
                                        if (!isTapped) {
                                            val updated = tappedIndices + idx
                                            tappedIndices = updated
                                            onTapCountDot(idx)
                                            if (updated.size == number.value && !countRewarded) {
                                                countRewarded = true
                                                onCountCompleted()
                                            }
                                        }
                                    }
                                    .testTag("count_item_$idx"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = number.objectEmoji,
                                    fontSize = 30.sp,
                                    modifier = Modifier.alpha(if (isTapped) 1f else 0.45f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Interactive Tracing Pad
        InteractiveTracingPad(
            guideText = glyph,
            accentColor = accent,
            onTraceCompleted = onTraceCompleted
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}
