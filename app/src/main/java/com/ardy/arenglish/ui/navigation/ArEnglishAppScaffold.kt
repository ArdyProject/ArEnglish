package com.ardy.arenglish.ui.navigation

import android.speech.tts.TextToSpeech
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ardy.arenglish.ui.screens.ContentManagerScreen
import com.ardy.arenglish.ui.screens.DictionaryScreen
import com.ardy.arenglish.ui.screens.LearnScreen
import com.ardy.arenglish.ui.screens.SettingsScreen
import com.ardy.arenglish.ui.screens.StatsScreen
import com.ardy.arenglish.ui.screens.StoriesScreen
import com.ardy.arenglish.ui.viewmodel.ContentManagerViewModel
import com.ardy.arenglish.ui.viewmodel.DictionaryViewModel
import com.ardy.arenglish.ui.viewmodel.LearnViewModel
import com.ardy.arenglish.ui.viewmodel.SettingsViewModel
import com.ardy.arenglish.ui.viewmodel.StatsViewModel
import com.ardy.arenglish.ui.viewmodel.StoriesViewModel
import java.util.Locale

sealed class TopRoute(val route: String, val label: String, val icon: ImageVector) {
    data object Learn : TopRoute("learn", "Learn", Icons.Default.School)
    data object Dictionary : TopRoute("dictionary", "Dictionary", Icons.Default.Book)
    data object Stories : TopRoute("stories", "Stories", Icons.AutoMirrored.Filled.MenuBook)
    data object Stats : TopRoute("stats", "Stats", Icons.Default.BarChart)
    data object Settings : TopRoute("settings", "Settings", Icons.Default.Settings)
}

private const val ROUTE_CONTENT_MANAGER = "content_manager"

@Composable
fun ArEnglishAppScaffold(
    settingsViewModel: SettingsViewModel
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    var ttsReady by remember { mutableStateOf(false) }

    val tts = remember {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.language = Locale.US
                ttsReady = true
            }
        }
        engine
    }

    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    fun speakOffline(text: String) {
        if (ttsReady) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "arenglish_${text.hashCode()}")
        }
    }

    val topRoutes = remember {
        listOf(
            TopRoute.Learn,
            TopRoute.Dictionary,
            TopRoute.Stories,
            TopRoute.Stats,
            TopRoute.Settings
        )
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val isTopRoute = topRoutes.any { route ->
        currentDestination?.hierarchy?.any { it.route == route.route } == true
    }

    fun navigateTop(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            bottomBar = {
                if (!useRail && isTopRoute) {
                    NavigationBar {
                        topRoutes.forEach { item ->
                            val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTop(item.route) },
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = { Text(item.label, maxLines = 1) }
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
                if (useRail && isTopRoute) {
                    NavigationRail {
                        topRoutes.forEach { item ->
                            val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTop(item.route) },
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = { Text(item.label, maxLines = 1) }
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = TopRoute.Learn.route,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(TopRoute.Learn.route) {
                        val vm: LearnViewModel = hiltViewModel()
                        val state by vm.uiState.collectAsStateWithLifecycle()
                        LearnScreen(
                            uiState = state,
                            onSelectSubMode = vm::setSubMode,
                            onSpeakWord = ::speakOffline,
                            onRateCard = vm::rateCurrentCard,
                            onQuizAnswer = vm::submitQuizAnswer,
                            onRestartQuiz = vm::regenerateQuiz,
                            onCompleteGrammar = vm::completeGrammarLesson
                        )
                    }

                    composable(TopRoute.Dictionary.route) {
                        val vm: DictionaryViewModel = hiltViewModel()
                        val query by vm.query.collectAsStateWithLifecycle()
                        val results by vm.results.collectAsStateWithLifecycle()
                        DictionaryScreen(
                            query = query,
                            results = results,
                            onQueryChange = vm::onQueryChange,
                            onSpeak = ::speakOffline
                        )
                    }

                    composable(TopRoute.Stories.route) {
                        val vm: StoriesViewModel = hiltViewModel()
                        val stories by vm.stories.collectAsStateWithLifecycle()
                        StoriesScreen(
                            stories = stories,
                            onMarkRead = vm::markStoryRead,
                            onSpeakStory = ::speakOffline,
                            onStopSpeak = { tts.stop() }
                        )
                    }

                    composable(TopRoute.Stats.route) {
                        val vm: StatsViewModel = hiltViewModel()
                        val stats by vm.stats.collectAsStateWithLifecycle()
                        StatsScreen(stats = stats)
                    }

                    composable(TopRoute.Settings.route) {
                        val settings by settingsViewModel.settings.collectAsStateWithLifecycle()
                        SettingsScreen(
                            settings = settings,
                            onSelectTheme = settingsViewModel::setThemeMode,
                            onSelectAccent = settingsViewModel::setCustomAccent,
                            onFontScaleChange = settingsViewModel::setFontScale,
                            onHighContrastChange = settingsViewModel::setHighContrast,
                            onIncludeAdverbsChange = settingsViewModel::setIncludeAdverbs,
                            onOpenContentManager = { navController.navigate(ROUTE_CONTENT_MANAGER) }
                        )
                    }

                    composable(ROUTE_CONTENT_MANAGER) {
                        val vm: ContentManagerViewModel = hiltViewModel()
                        val state by vm.uiState.collectAsStateWithLifecycle()
                        ContentManagerScreen(
                            uiState = state,
                            onRefreshCatalog = vm::refreshCatalog,
                            onDownloadPack = vm::downloadPack,
                            onDeletePack = vm::deletePack,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
