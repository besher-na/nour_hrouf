package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Abc
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Pin
import androidx.compose.material.icons.rounded.Abc
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.model.LearningCategory
import com.example.ui.components.VisualRewardOverlay
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LettersScreen
import com.example.ui.screens.NumbersScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.SettingsBottomSheet
import com.example.ui.screens.WordsScreen
import com.example.ui.theme.NoorHuroofTheme
import com.example.ui.viewmodel.LearningViewModel

const val ROUTE_HOME = "home"
const val ROUTE_LETTERS = "letters"
const val ROUTE_NUMBERS = "numbers"
const val ROUTE_WORDS = "words"
const val ROUTE_QUIZ = "quiz"

private data class NavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NoorHuroofTheme {
                NoorHuroofApp()
            }
        }
    }
}

@Composable
fun NoorHuroofApp(
    viewModel: LearningViewModel = viewModel()
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val activeReward by viewModel.activeReward.collectAsStateWithLifecycle()
    val quizMode by viewModel.quizMode.collectAsStateWithLifecycle()
    val currentQuestion by viewModel.currentQuestion.collectAsStateWithLifecycle()
    val quizStreak by viewModel.quizStreak.collectAsStateWithLifecycle()
    val wrongAttemptIds by viewModel.wrongAttemptIds.collectAsStateWithLifecycle()
    val showHintBanner by viewModel.showHintBanner.collectAsStateWithLifecycle()

    var showSettings by remember { mutableStateOf(false) }

    val tabs = remember {
        listOf(
            NavTab(ROUTE_HOME, "الرئيسية", Icons.Rounded.Home, Icons.Outlined.Home),
            NavTab(ROUTE_LETTERS, "الحروف", Icons.Rounded.Abc, Icons.Outlined.Abc),
            NavTab(ROUTE_NUMBERS, "الأرقام", Icons.Rounded.Pin, Icons.Outlined.Pin),
            NavTab(ROUTE_WORDS, "الكلمات", Icons.Rounded.AutoStories, Icons.Outlined.AutoStories),
            NavTab(ROUTE_QUIZ, "الألعاب", Icons.Rounded.EmojiEvents, Icons.Outlined.EmojiEvents)
        )
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (!useNavRail) {
                        NavigationBar(
                            windowInsets = WindowInsets.navigationBars,
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            tabs.forEach { tab ->
                                val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    modifier = Modifier.testTag("nav_${tab.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            tabs.forEach { tab ->
                                val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    modifier = Modifier.testTag("rail_${tab.route}")
                                )
                            }
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_HOME,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                    ) {
                        composable(ROUTE_HOME) {
                            HomeScreen(
                                uiState = uiState,
                                onNavigateToLetters = { navigateToTab(ROUTE_LETTERS) },
                                onNavigateToNumbers = { navigateToTab(ROUTE_NUMBERS) },
                                onNavigateToWords = { navigateToTab(ROUTE_WORDS) },
                                onNavigateToQuiz = { navigateToTab(ROUTE_QUIZ) },
                                onOpenSettings = { showSettings = true }
                            )
                        }

                        composable(ROUTE_LETTERS) {
                            LettersScreen(
                                uiState = uiState,
                                onSelectLetter = { viewModel.onExploreLetter(it) },
                                onPlaySensory = { viewModel.onPlayLetterSensory(it) },
                                onTraceCompleted = { letter ->
                                    viewModel.onCompleteTrace(
                                        itemId = letter.id,
                                        category = LearningCategory.LETTER,
                                        label = letter.glyph
                                    )
                                }
                            )
                        }

                        composable(ROUTE_NUMBERS) {
                            NumbersScreen(
                                uiState = uiState,
                                onTapCountDot = { number, idx -> viewModel.onTapCountDot(number, idx) },
                                onCountCompleted = { number -> viewModel.onNumberCountCompleted(number) },
                                onTraceCompleted = { number ->
                                    val glyph = if (uiState.settings.useEasternDigits) {
                                        number.easternGlyph
                                    } else {
                                        number.westernGlyph
                                    }
                                    viewModel.onCompleteTrace(
                                        itemId = number.id,
                                        category = LearningCategory.NUMBER,
                                        label = glyph
                                    )
                                }
                            )
                        }

                        composable(ROUTE_WORDS) {
                            WordsScreen(
                                uiState = uiState,
                                onExploreWord = { viewModel.onExploreWord(it) },
                                onWordBuiltSuccess = { viewModel.onWordBuiltSuccess(it) },
                                onGentleHint = { viewModel.onGentleHint() }
                            )
                        }

                        composable(ROUTE_QUIZ) {
                            QuizScreen(
                                uiState = uiState,
                                quizMode = quizMode,
                                currentQuestion = currentQuestion,
                                quizStreak = quizStreak,
                                wrongAttemptIds = wrongAttemptIds,
                                showHintBanner = showHintBanner,
                                onSelectMode = { viewModel.setQuizMode(it) },
                                onSelectOption = { viewModel.submitQuizOption(it) },
                                onNextQuestion = { viewModel.generateNextQuestion() }
                            )
                        }
                    }
                }
            }
        }

        // Global Colorful Visual Reward Celebration Overlay
        VisualRewardOverlay(
            event = activeReward,
            onDismiss = { viewModel.dismissReward() }
        )

        if (showSettings) {
            SettingsBottomSheet(
                uiState = uiState,
                onUpdateSettings = { viewModel.updateSettings(it) },
                onResetProgress = { viewModel.resetAllProgress() },
                onDismiss = { showSettings = false }
            )
        }
    }
}
