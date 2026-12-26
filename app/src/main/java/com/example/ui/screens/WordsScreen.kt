package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.ArabicCurriculum
import com.example.data.model.ArabicWord
import com.example.data.model.WordCategory
import com.example.ui.components.VisualSoundWaveBar
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.GoldenStar
import com.example.ui.theme.GrassGreenAccent
import com.example.ui.theme.SunnyAmberTertiary
import com.example.ui.viewmodel.LearningUiState

@Composable
fun WordsScreen(
    uiState: LearningUiState,
    onExploreWord: (ArabicWord) -> Unit,
    onWordBuiltSuccess: (ArabicWord) -> Unit,
    onGentleHint: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf<WordCategory?>(null) }
    var activeWord by remember { mutableStateOf<ArabicWord?>(null) }

    BackHandler(enabled = activeWord != null) {
        activeWord = null
    }

    AnimatedContent(
        targetState = activeWord,
        label = "words_transition",
        modifier = modifier.fillMaxSize()
    ) { word ->
        if (word == null) {
            val filteredWords = remember(selectedCategory) {
                if (selectedCategory == null) ArabicCurriculum.words
                else ArabicCurriculum.words.filter { it.category == selectedCategory }
            }

            Column(modifier = Modifier.fillMaxSize()) {
                Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
                    Text(
                        text = "عالم الكلمات المصوّرة 📖",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "تعلّم الإشارة وركّب الحروف لتكوين الكلمة",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Category Chips
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text("الكل ✨") }
                        )
                    }
                    items(WordCategory.entries) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text("${cat.emoji} ${cat.titleAr}") }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredWords, key = { it.id }) { item ->
                        val stars = uiState.progressMap[item.id]?.stars ?: 0
                        val accent = Color(item.accentHex)

                        Card(
                            onClick = {
                                activeWord = item
                                onExploreWord(item)
                            },
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("word_card_${item.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(accent.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = item.emoji, fontSize = 38.sp)
                                }

                                Spacer(modifier = Modifier.width(14.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.word,
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 24.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = item.visualCue,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        item.letters.forEach { ch ->
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = accent.copy(alpha = 0.14f)
                                            ) {
                                                Text(
                                                    text = ch,
                                                    fontFamily = CairoFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    color = accent,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                if (stars > 0) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = "مكتمل",
                                        tint = GoldenStar,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            WordBuilderDetailContent(
                word = word,
                uiState = uiState,
                onBack = { activeWord = null },
                onPlaySensory = { onExploreWord(word) },
                onWordBuiltSuccess = { onWordBuiltSuccess(word) },
                onGentleHint = onGentleHint
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WordBuilderDetailContent(
    word: ArabicWord,
    uiState: LearningUiState,
    onBack: () -> Unit,
    onPlaySensory: () -> Unit,
    onWordBuiltSuccess: () -> Unit,
    onGentleHint: () -> Unit
) {
    val accent = Color(word.accentHex)
    val scrollState = rememberScrollState()

    // Indexed tiles so duplicate letters (like ب in باب) work accurately!
    val indexedShuffledTiles = remember(word.id) {
        word.letters.mapIndexed { idx, ch -> idx to ch }.shuffled()
    }
    var placedIndices by remember(word.id) { mutableStateOf(listOf<Int>()) }
    var wrongTileNotice by remember(word.id) { mutableStateOf<String?>(null) }
    var completed by remember(word.id) { mutableStateOf(false) }

    val nextExpectedPosition = placedIndices.size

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
                    .testTag("word_back_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع للكلمات")
            }

            Text(
                text = word.category.titleAr,
                style = MaterialTheme.typography.titleLarge,
                color = accent
            )

            Box(modifier = Modifier.size(48.dp))
        }

        // Visual Picture & Sign Language Card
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
                Text(text = word.emoji, fontSize = 76.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = word.word,
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 40.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = word.visualCue,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    shape = RoundedCornerShape(18.dp),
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
                            tint = SunnyAmberTertiary
                        )
                        Column {
                            Text(
                                text = "إشارة الكلمة بلغة الإشارة",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = word.signHint,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onPlaySensory,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accent)
                    ) {
                        Icon(
                            imageVector = if (uiState.settings.soundAssistEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.Rounded.Vibration,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("نطق وإيقاع", style = MaterialTheme.typography.labelLarge)
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.height(50.dp)
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            VisualSoundWaveBar(isActive = uiState.isSpeaking)
                        }
                    }
                }
            }
        }

        // Interactive Word Builder Game
        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ركّب حروف الكلمة بالترتيب 🧩",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    OutlinedButton(
                        onClick = {
                            placedIndices = emptyList()
                            wrongTileNotice = null
                            completed = false
                        },
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "إعادة", modifier = Modifier.size(16.dp))
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Target Letter Slots (naturally flows Right-to-Left in RTL Theme!)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    word.letters.forEachIndexed { pos, expectedLetter ->
                        val isFilled = pos < placedIndices.size
                        val isCurrentSlot = pos == nextExpectedPosition && !completed
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    when {
                                        isFilled -> GrassGreenAccent.copy(alpha = 0.18f)
                                        isCurrentSlot -> accent.copy(alpha = 0.12f)
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }
                                )
                                .border(
                                    width = if (isCurrentSlot || isFilled) 2.5.dp else 1.dp,
                                    color = when {
                                        isFilled -> GrassGreenAccent
                                        isCurrentSlot -> accent
                                        else -> MaterialTheme.colorScheme.outline
                                    },
                                    shape = RoundedCornerShape(16.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isFilled) expectedLetter else "•",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 28.sp,
                                color = if (isFilled) GrassGreenAccent else accent.copy(alpha = 0.45f)
                            )
                        }
                    }
                }

                if (wrongTileNotice != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = wrongTileNotice!!,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SunnyAmberTertiary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Selectable Shuffled Letter Tiles
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    indexedShuffledTiles.forEach { (tileId, letterGlyph) ->
                        val alreadyUsed = placedIndices.contains(tileId)
                        Button(
                            onClick = {
                                if (!alreadyUsed && !completed && nextExpectedPosition < word.letters.size) {
                                    val expected = word.letters[nextExpectedPosition]
                                    if (letterGlyph == expected) {
                                        val updated = placedIndices + tileId
                                        placedIndices = updated
                                        wrongTileNotice = null
                                        if (updated.size == word.letters.size) {
                                            completed = true
                                            onWordBuiltSuccess()
                                        }
                                    } else {
                                        wrongTileNotice = "ابحث عن حرف «$expected» أولاً 💡"
                                        onGentleHint()
                                    }
                                }
                            },
                            enabled = !alreadyUsed && !completed,
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accent,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .size(width = 66.dp, height = 56.dp)
                                .testTag("word_tile_$tileId")
                        ) {
                            Text(
                                text = letterGlyph,
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 24.sp
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
