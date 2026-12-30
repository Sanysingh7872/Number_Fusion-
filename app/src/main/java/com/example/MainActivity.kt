package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AnimationIntensity
import com.example.data.AppContainer
import com.example.data.LegalCopy
import com.example.engine.LevelCatalog
import com.example.ui.AppScreen
import com.example.ui.MainViewModel
import com.example.ui.UiEvent
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.GameplayScreen
import com.example.ui.screens.LegalDocumentScreen
import com.example.ui.screens.LevelSelectionScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShopAndRewardsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.ThemesScreen
import com.example.ui.theme.GameThemes
import com.example.ui.theme.NumberFusionTheme

class MainActivity : ComponentActivity() {
    private lateinit var appContainer: AppContainer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        appContainer = AppContainer(applicationContext)

        setContent {
            val viewModel: MainViewModel = viewModel(factory = MainViewModel.Factory(appContainer))
            NumberFusionApp(viewModel = viewModel)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::appContainer.isInitialized) {
            appContainer.soundEngine.release()
        }
    }
}

@Composable
fun NumberFusionApp(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val screen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val activeTheme = remember(state.prefs.selectedThemeId) {
        GameThemes.byId(state.prefs.selectedThemeId)
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val haptics = LocalHapticFeedback.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var latestScorePopup by remember { mutableStateOf<UiEvent.FloatingScore?>(null) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> viewModel.onAppForeground()
                Lifecycle.Event.ON_PAUSE -> viewModel.onAppBackground()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.Toast -> snackbarHostState.showSnackbar(event.message)
                is UiEvent.AchievementUnlocked ->
                    snackbarHostState.showSnackbar("Achievement: ${event.title} (+${event.reward} coins)")
                is UiEvent.FloatingScore -> latestScorePopup = event
                UiEvent.HapticLight -> haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                UiEvent.HapticSuccess -> haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            }
        }
    }

    // Handle system back cleanly on all secondary screens
    BackHandler(enabled = screen != AppScreen.Menu && screen != AppScreen.Splash && screen != AppScreen.Onboarding) {
        viewModel.navigateBack()
    }

    NumberFusionTheme(gameTheme = activeTheme) {
        Box(modifier = Modifier.fillMaxSize()) {
            val animDuration = when (state.prefs.animationIntensity) {
                AnimationIntensity.HIGH -> 240
                AnimationIntensity.NORMAL -> 150
                AnimationIntensity.REDUCED -> 0
            }

            Crossfade(
                targetState = screen,
                animationSpec = tween(durationMillis = animDuration),
                label = "screen_transition"
            ) { target ->
                when (target) {
                    AppScreen.Splash -> SplashScreen()

                    AppScreen.Onboarding -> OnboardingScreen(
                        onComplete = { viewModel.finishOnboarding() }
                    )

                    AppScreen.Menu -> MainMenuScreen(
                        coins = state.prefs.coins,
                        hasContinueGame = state.hasContinueGame,
                        continueLabel = state.continueLabel,
                        dailyCompletedToday = state.prefs.lastDailyCompletedDate == LevelCatalog.todayKey(),
                        animateBackground = state.prefs.animationIntensity != AnimationIntensity.REDUCED,
                        onPlayLevels = { viewModel.navigateTo(AppScreen.Levels) },
                        onContinue = { viewModel.continueLatestGame() },
                        onEndless = { viewModel.startEndless() },
                        onDailyChallenge = { viewModel.startDailyChallenge() },
                        onZenMode = { viewModel.startZen() },
                        onOpenThemes = { viewModel.navigateTo(AppScreen.Themes) },
                        onOpenAchievements = { viewModel.navigateTo(AppScreen.Achievements) },
                        onOpenStats = { viewModel.navigateTo(AppScreen.Stats) },
                        onOpenSettings = { viewModel.navigateTo(AppScreen.Settings) },
                        onOpenShop = { viewModel.navigateTo(AppScreen.Shop) }
                    )

                    AppScreen.Levels -> LevelSelectionScreen(
                        highestUnlockedLevel = state.prefs.highestUnlockedLevel,
                        levelProgress = state.levelProgress,
                        onBack = { viewModel.navigateBack() },
                        onSelectLevel = { levelId -> viewModel.startLevel(levelId) }
                    )

                    AppScreen.Game -> GameplayScreen(
                        gameState = state.gameState,
                        prefs = state.prefs,
                        pendingBooster = state.pendingBooster,
                        showPauseOverlay = state.showPauseOverlay,
                        lastRewardCoins = state.lastRewardCoins,
                        latestScorePopup = latestScorePopup,
                        onSwipe = { viewModel.onSwipe(it) },
                        onTileTapped = { r, c -> viewModel.onTileTapped(r, c) },
                        onCancelBooster = { viewModel.cancelPendingBooster() },
                        onBoosterClick = { viewModel.onBoosterClicked(it) },
                        onPauseToggle = { viewModel.togglePause() },
                        onRestart = { viewModel.restartCurrentGame() },
                        onBack = { viewModel.navigateBack() },
                        onReturnMenu = { viewModel.returnToMenu() },
                        onOpenSettings = { viewModel.navigateTo(AppScreen.Settings) },
                        onNextLevel = { viewModel.nextLevel() },
                        onReviveWithCoins = { viewModel.reviveWithCoins() },
                        onRescueZen = { viewModel.rescueZenBoard() }
                    )

                    AppScreen.Themes -> ThemesScreen(
                        prefs = state.prefs,
                        onBack = { viewModel.navigateBack() },
                        onSelectOrUnlockTheme = { viewModel.selectOrUnlockTheme(it) },
                        onOpenShop = { viewModel.navigateTo(AppScreen.Shop) }
                    )

                    AppScreen.Achievements -> AchievementsScreen(
                        unlockedIds = state.unlockedAchievementIds,
                        progressProvider = { viewModel.progressForAchievement(it) },
                        onBack = { viewModel.navigateBack() }
                    )

                    AppScreen.Stats -> StatsScreen(
                        prefs = state.prefs,
                        levelsCompleted = state.levelProgress.values.count { it.completed },
                        totalStars = state.levelProgress.values.sumOf { it.stars },
                        onBack = { viewModel.navigateBack() }
                    )

                    AppScreen.Shop -> ShopAndRewardsScreen(
                        prefs = state.prefs,
                        onBack = { viewModel.navigateBack() },
                        onClaimDailyReward = { viewModel.claimDailyLoginReward() },
                        onBuyBooster = { viewModel.buyBooster(it) }
                    )

                    AppScreen.Settings -> SettingsScreen(
                        prefs = state.prefs,
                        onBack = { viewModel.navigateBack() },
                        onMusicChange = { viewModel.setMusicEnabled(it) },
                        onSfxChange = { viewModel.setSfxEnabled(it) },
                        onHapticsChange = { viewModel.setHapticsEnabled(it) },
                        onAnimIntensityChange = { viewModel.setAnimationIntensity(it) },
                        onOpenThemes = { viewModel.navigateTo(AppScreen.Themes) },
                        onOpenPrivacyPolicy = { viewModel.navigateTo(AppScreen.PrivacyPolicy) },
                        onOpenTerms = { viewModel.navigateTo(AppScreen.TermsOfUse) },
                        onResetProgress = { viewModel.resetAllProgress() }
                    )

                    AppScreen.PrivacyPolicy -> LegalDocumentScreen(
                        title = "Privacy Policy",
                        content = LegalCopy.privacyPolicy,
                        onBack = { viewModel.navigateBack() }
                    )

                    AppScreen.TermsOfUse -> LegalDocumentScreen(
                        title = "Terms of Use",
                        content = LegalCopy.termsOfUse,
                        onBack = { viewModel.navigateBack() }
                    )
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 24.dp, start = 16.dp, end = 16.dp)
            )
        }
    }
}
