package com.aleksandergustavo.jogo_da_memoria.navigation

import android.media.MediaPlayer
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.aleksandergustavo.jogo_da_memoria.R
import com.aleksandergustavo.jogo_da_memoria.model.GameCategory
import com.aleksandergustavo.jogo_da_memoria.ui.screens.CategoryScreen
import com.aleksandergustavo.jogo_da_memoria.ui.screens.GameScreen
import com.aleksandergustavo.jogo_da_memoria.ui.screens.HomeScreen
import com.aleksandergustavo.jogo_da_memoria.ui.screens.RankingScreen
import com.aleksandergustavo.jogo_da_memoria.ui.screens.SplashScreen
import com.aleksandergustavo.jogo_da_memoria.ui.screens.VictoryScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aleksandergustavo.jogo_da_memoria.MemoryGameApplication
import com.aleksandergustavo.jogo_da_memoria.ui.viewmodel.RankingViewModel
import com.aleksandergustavo.jogo_da_memoria.ui.viewmodel.RankingViewModelFactory

private enum class Screen { SPLASH, HOME, CATEGORY, GAME, VICTORY, RANKING }

@Composable
fun AppNavigation() {
    var screen by remember { mutableStateOf(Screen.SPLASH) }
    var category by remember { mutableStateOf(GameCategory.ANIMALS) }
    var attempts by remember { mutableIntStateOf(0) }
    var timeSeconds by remember { mutableIntStateOf(0) }
    val context = LocalContext.current
    val application = context.applicationContext as MemoryGameApplication
    val rankingViewModel: RankingViewModel = viewModel(
        factory = RankingViewModelFactory(
            application.container.scoreRepository
        )
    )
    var isMuted by remember { mutableStateOf(false) }

    val mediaPlayer = remember {
        MediaPlayer.create(context, R.raw.happy_adventure).apply {
            isLooping = true
        }
    }

    LaunchedEffect(isMuted) {
        if (isMuted) {
            mediaPlayer.pause()
        } else {
            mediaPlayer.start()
        }
    }

    DisposableEffect(Unit) {
        onDispose { mediaPlayer.release() }
    }

    BackHandler(enabled = screen != Screen.HOME && screen != Screen.SPLASH) {
        screen = when (screen) {
            Screen.CATEGORY -> Screen.HOME
            Screen.GAME -> Screen.CATEGORY
            Screen.VICTORY -> Screen.CATEGORY
            Screen.RANKING -> Screen.CATEGORY
            else -> Screen.HOME
        }
    }

    when (screen) {
        Screen.SPLASH -> SplashScreen { screen = Screen.HOME }
        Screen.HOME -> HomeScreen { screen = Screen.CATEGORY }
        Screen.CATEGORY -> CategoryScreen(
            onSelect = {
                category = it
                screen = Screen.GAME
            },
            onStarClick = { screen = Screen.RANKING },
            onSoundClick = { isMuted = !isMuted }
        )
        Screen.GAME -> GameScreen(
            category = category,
            onBack = { screen = Screen.CATEGORY },
            onVictory = { att, time ->
                attempts = att
                timeSeconds = time
                screen = Screen.VICTORY
            }
        )
        Screen.VICTORY -> VictoryScreen(
            category = category,
            attempts = attempts,
            timeSeconds = timeSeconds,
            onReplay = { screen = Screen.GAME },
            onCategories = { screen = Screen.CATEGORY },
            onHome = { screen = Screen.HOME },
            rankingViewModel = rankingViewModel
        )
        Screen.RANKING -> RankingScreen(
            onBack = { screen = Screen.CATEGORY },
            rankingViewModel = rankingViewModel
        )
    }
}
