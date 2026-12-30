package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AchievementCatalog
import com.example.data.AchievementMetric
import com.example.data.AnimationIntensity
import com.example.data.AppContainer
import com.example.data.LevelProgressEntity
import com.example.data.UserPrefs
import com.example.engine.BoosterType
import com.example.engine.Direction
import com.example.engine.GameEngine
import com.example.engine.GameMode
import com.example.engine.GameState
import com.example.engine.GameStatus
import com.example.engine.GridPos
import com.example.engine.LevelCatalog
import com.example.engine.MergeEvent
import com.example.ui.theme.GameThemes
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface AppScreen {
    data object Splash : AppScreen
    data object Onboarding : AppScreen
    data object Menu : AppScreen
    data object Levels : AppScreen
    data object Game : AppScreen
    data object Themes : AppScreen
    data object Achievements : AppScreen
    data object Stats : AppScreen
    data object Shop : AppScreen
    data object Settings : AppScreen
    data object PrivacyPolicy : AppScreen
    data object TermsOfUse : AppScreen
}

sealed interface UiEvent {
    data class Toast(val message: String) : UiEvent
    data class AchievementUnlocked(val title: String, val reward: Int) : UiEvent
    data class FloatingScore(val points: Long, val row: Int, val col: Int, val key: Long) : UiEvent
    data object HapticLight : UiEvent
    data object HapticSuccess : UiEvent
}

data class ActiveBoosterSelection(
    val type: BoosterType? = null
)

data class AppUiState(
    val prefs: UserPrefs = UserPrefs(),
    val levelProgress: Map<Int, LevelProgressEntity> = emptyMap(),
    val unlockedAchievementIds: Set<String> = emptySet(),
    val hasContinueGame: Boolean = false,
    val continueLabel: String = "",
    val gameState: GameState = GameEngine.createNewGame(GameMode.LEVEL, LevelCatalog.getLevel(1)),
    val pendingBooster: BoosterType? = null,
    val lastRewardCoins: Int = 0,
    val showPauseOverlay: Boolean = false
)

class MainViewModel(
    private val container: AppContainer
) : ViewModel() {

    private val gameRepo = container.gameRepository
    private val prefsRepo = container.prefsRepository
    val soundEngine = container.soundEngine
    val adManager = container.adManager

    private val _backStack = MutableStateFlow<List<AppScreen>>(listOf(AppScreen.Splash))
    val currentScreen: StateFlow<AppScreen> = MutableStateFlow<AppScreen>(AppScreen.Splash).also { flow ->
        viewModelScope.launch {
            _backStack.collect { stack -> flow.value = stack.lastOrNull() ?: AppScreen.Menu }
        }
    }

    private val _gameState = MutableStateFlow(
        GameEngine.createNewGame(GameMode.LEVEL, LevelCatalog.getLevel(1))
    )
    private val _pendingBooster = MutableStateFlow<BoosterType?>(null)
    private val _lastRewardCoins = MutableStateFlow(0)
    private val _showPause = MutableStateFlow(false)

    private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 16)
    val events = _events.asSharedFlow()

    private var scorePopupSeq = 1L
    private var prefsSnapshot = UserPrefs()
    private var levelProgressSnapshot: Map<Int, LevelProgressEntity> = emptyMap()
    private var achievementSnapshot: Set<String> = emptySet()

    val uiState: StateFlow<AppUiState> = combine(
        prefsRepo.prefsFlow,
        gameRepo.levelProgressFlow,
        gameRepo.achievementsFlow,
        gameRepo.latestSavedGameFlow,
        _gameState
    ) { prefs, levels, achievements, latestSave, game ->
        prefsSnapshot = prefs
        levelProgressSnapshot = levels.associateBy { it.levelId }
        achievementSnapshot = achievements.filter { it.unlocked }.map { it.id }.toSet()

        soundEngine.sfxEnabled = prefs.sfxEnabled
        soundEngine.musicEnabled = prefs.musicEnabled

        val continueLabel = latestSave?.let { save ->
            when (runCatching { GameMode.valueOf(save.modeName) }.getOrNull()) {
                GameMode.LEVEL -> "Level ${save.levelId}"
                GameMode.ENDLESS -> "Endless"
                GameMode.DAILY -> "Daily Puzzle"
                GameMode.ZEN -> "Zen Mode"
                null -> ""
            }
        } ?: ""

        AppUiState(
            prefs = prefs,
            levelProgress = levelProgressSnapshot,
            unlockedAchievementIds = achievementSnapshot,
            hasContinueGame = latestSave != null,
            continueLabel = continueLabel,
            gameState = game,
            pendingBooster = _pendingBooster.value,
            lastRewardCoins = _lastRewardCoins.value,
            showPauseOverlay = _showPause.value
        )
    }.combine(_pendingBooster) { state, booster ->
        state.copy(pendingBooster = booster)
    }.combine(_lastRewardCoins) { state, coins ->
        state.copy(lastRewardCoins = coins)
    }.combine(_showPause) { state, paused ->
        state.copy(showPauseOverlay = paused)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = AppUiState()
    )

    init {
        viewModelScope.launch {
            delay(950L)
            if (_backStack.value.lastOrNull() == AppScreen.Splash) {
                val target = if (prefsSnapshot.onboardingDone) AppScreen.Menu else AppScreen.Onboarding
                _backStack.value = listOf(target)
            }
        }
        // Track actual active play time safely every 5 seconds while playing
        viewModelScope.launch {
            while (true) {
                delay(5_000L)
                if (_backStack.value.lastOrNull() == AppScreen.Game &&
                    !_showPause.value &&
                    _gameState.value.status == GameStatus.PLAYING
                ) {
                    _gameState.update { it.copy(elapsedSeconds = it.elapsedSeconds + 5L) }
                    prefsRepo.update { it.copy(totalPlayTimeSeconds = it.totalPlayTimeSeconds + 5L) }
                }
            }
        }
    }

    fun navigateTo(screen: AppScreen) {
        soundEngine.playButton()
        _showPause.value = false
        _pendingBooster.value = null
        _backStack.update { stack ->
            if (stack.lastOrNull() == screen) stack else stack + screen
        }
    }

    fun navigateBack() {
        soundEngine.playButton()
        if (_showPause.value) {
            _showPause.value = false
            return
        }
        if (_backStack.value.lastOrNull() == AppScreen.Game) {
            persistCurrentGame()
        }
        _pendingBooster.value = null
        _backStack.update { stack ->
            if (stack.size > 1) stack.dropLast(1) else listOf(AppScreen.Menu)
        }
    }

    fun returnToMenu() {
        soundEngine.playButton()
        persistCurrentGame()
        _showPause.value = false
        _pendingBooster.value = null
        _backStack.value = listOf(AppScreen.Menu)
    }

    fun finishOnboarding() {
        soundEngine.playButton()
        viewModelScope.launch {
            prefsRepo.update { it.copy(onboardingDone = true) }
        }
        _backStack.value = listOf(AppScreen.Menu)
    }

    fun startLevel(levelId: Int, forceNew: Boolean = false) {
        soundEngine.playButton()
        val config = LevelCatalog.getLevel(levelId)
        val slot = gameRepo.slotKeyFor(GameMode.LEVEL, levelId, null)
        viewModelScope.launch {
            val saved = if (!forceNew) gameRepo.loadSavedGame(slot, levelProgressSnapshot[levelId]?.bestScore ?: 0L) else null
            val initial = saved ?: GameEngine.createNewGame(
                mode = GameMode.LEVEL,
                levelConfig = config,
                bestScore = levelProgressSnapshot[levelId]?.bestScore ?: 0L
            )
            if (saved == null) {
                prefsRepo.update { it.copy(totalGamesPlayed = it.totalGamesPlayed + 1L) }
                checkAndUnlockAchievements()
            }
            _gameState.value = initial
            _showPause.value = false
            _pendingBooster.value = null
            _lastRewardCoins.value = 0
            gameRepo.saveGameState(initial)
            _backStack.update { it + AppScreen.Game }
        }
    }

    fun startEndless(forceNew: Boolean = false) {
        soundEngine.playButton()
        val slot = gameRepo.slotKeyFor(GameMode.ENDLESS, 0, null)
        viewModelScope.launch {
            val saved = if (!forceNew) gameRepo.loadSavedGame(slot, prefsSnapshot.bestEndlessScore) else null
            val initial = saved ?: GameEngine.createNewGame(
                mode = GameMode.ENDLESS,
                levelConfig = null,
                bestScore = prefsSnapshot.bestEndlessScore
            )
            if (saved == null) {
                prefsRepo.update { it.copy(totalGamesPlayed = it.totalGamesPlayed + 1L) }
                checkAndUnlockAchievements()
            }
            _gameState.value = initial
            _showPause.value = false
            _pendingBooster.value = null
            gameRepo.saveGameState(initial)
            _backStack.update { it + AppScreen.Game }
        }
    }

    fun startZen(forceNew: Boolean = false) {
        soundEngine.playButton()
        val slot = gameRepo.slotKeyFor(GameMode.ZEN, 0, null)
        viewModelScope.launch {
            val saved = if (!forceNew) gameRepo.loadSavedGame(slot, prefsSnapshot.bestZenScore) else null
            val initial = saved ?: GameEngine.createNewGame(
                mode = GameMode.ZEN,
                levelConfig = null,
                bestScore = prefsSnapshot.bestZenScore
            )
            if (saved == null) {
                prefsRepo.update { it.copy(totalGamesPlayed = it.totalGamesPlayed + 1L) }
                checkAndUnlockAchievements()
            }
            _gameState.value = initial
            _showPause.value = false
            _pendingBooster.value = null
            gameRepo.saveGameState(initial)
            _backStack.update { it + AppScreen.Game }
        }
    }

    fun startDailyChallenge(forceNew: Boolean = false) {
        soundEngine.playButton()
        val (dateKey, config) = LevelCatalog.buildDailyChallenge()
        val slot = gameRepo.slotKeyFor(GameMode.DAILY, 0, dateKey)
        viewModelScope.launch {
            val saved = if (!forceNew) gameRepo.loadSavedGame(slot, prefsSnapshot.bestOverallScore) else null
            val initial = saved ?: GameEngine.createNewGame(
                mode = GameMode.DAILY,
                levelConfig = config,
                bestScore = prefsSnapshot.bestOverallScore,
                dailyDateKey = dateKey
            )
            if (saved == null) {
                prefsRepo.update { it.copy(totalGamesPlayed = it.totalGamesPlayed + 1L) }
                checkAndUnlockAchievements()
            }
            _gameState.value = initial
            _showPause.value = false
            _pendingBooster.value = null
            _lastRewardCoins.value = 0
            gameRepo.saveGameState(initial)
            _backStack.update { it + AppScreen.Game }
        }
    }

    fun continueLatestGame() {
        soundEngine.playButton()
        viewModelScope.launch {
            val targetLevel = prefsSnapshot.highestUnlockedLevel
            var loaded: GameState? = null
            val candidates = listOf(
                gameRepo.slotKeyFor(GameMode.LEVEL, targetLevel, null),
                gameRepo.slotKeyFor(GameMode.ENDLESS, 0, null),
                gameRepo.slotKeyFor(GameMode.DAILY, 0, LevelCatalog.todayKey()),
                gameRepo.slotKeyFor(GameMode.ZEN, 0, null)
            )
            for (key in candidates) {
                val g = gameRepo.loadSavedGame(key, prefsSnapshot.bestOverallScore)
                if (g != null) {
                    loaded = g
                    break
                }
            }
            if (loaded != null) {
                _gameState.value = loaded
                _showPause.value = false
                _pendingBooster.value = null
                _backStack.update { it + AppScreen.Game }
            } else {
                startLevel(targetLevel)
            }
        }
    }

    fun onSwipe(direction: Direction) {
        if (_showPause.value) return
        if (_pendingBooster.value != null) {
            _pendingBooster.value = null
        }
        val current = _gameState.value
        val result = GameEngine.move(current, direction)
        if (!result.moved) return

        val next = result.state
        _gameState.value = next

        if (result.merges.isNotEmpty()) {
            val bestMerge = result.merges.maxBy { it.value }
            soundEngine.playMerge(bestMerge.value)
            emitHaptic(success = bestMerge.value >= 128)
            _events.tryEmit(
                UiEvent.FloatingScore(
                    points = result.scoreGained,
                    row = bestMerge.row,
                    col = bestMerge.col,
                    key = scorePopupSeq++
                )
            )
        } else {
            soundEngine.playSlide()
            emitHaptic(success = false)
        }

        viewModelScope.launch {
            prefsRepo.update { prefs ->
                prefs.copy(
                    totalMerges = prefs.totalMerges + result.merges.size,
                    highestTileEver = maxOf(prefs.highestTileEver, next.highestTile),
                    bestOverallScore = maxOf(prefs.bestOverallScore, next.score),
                    bestEndlessScore = if (next.mode == GameMode.ENDLESS) maxOf(prefs.bestEndlessScore, next.score) else prefs.bestEndlessScore,
                    bestZenScore = if (next.mode == GameMode.ZEN) maxOf(prefs.bestZenScore, next.score) else prefs.bestZenScore
                )
            }

            if (next.status == GameStatus.VICTORY) {
                handleVictory(next)
            } else if (next.status == GameStatus.GAME_OVER) {
                soundEngine.playGameOver()
                gameRepo.saveGameState(next)
            } else {
                gameRepo.saveGameState(next)
            }

            checkAndUnlockAchievements()
        }
    }

    private suspend fun handleVictory(state: GameState) {
        soundEngine.playVictory()
        emitHaptic(success = true)
        val reward = state.levelConfig?.coinReward ?: 100
        _lastRewardCoins.value = reward

        if (state.mode == GameMode.LEVEL) {
            val levelId = state.levelConfig?.id ?: 1
            gameRepo.recordLevelVictory(levelId, state.starsEarned, state.score, state.moves)
            prefsRepo.update { prefs ->
                prefs.copy(
                    coins = prefs.coins + reward,
                    highestUnlockedLevel = maxOf(prefs.highestUnlockedLevel, (levelId + 1).coerceAtMost(100))
                )
            }
        } else if (state.mode == GameMode.DAILY) {
            val today = state.dailyDateKey ?: LevelCatalog.todayKey()
            val alreadyCompleted = prefsSnapshot.lastDailyCompletedDate == today
            prefsRepo.update { prefs ->
                prefs.copy(
                    coins = prefs.coins + if (alreadyCompleted) reward / 2 else reward,
                    dailyChallengesCompleted = if (alreadyCompleted) prefs.dailyChallengesCompleted else prefs.dailyChallengesCompleted + 1L,
                    dailyStreak = if (alreadyCompleted) prefs.dailyStreak else prefs.dailyStreak + 1,
                    lastDailyCompletedDate = today
                )
            }
        }
        gameRepo.saveGameState(state)
    }

    fun restartCurrentGame() {
        soundEngine.playButton()
        val cur = _gameState.value
        val fresh = GameEngine.createNewGame(
            mode = cur.mode,
            levelConfig = cur.levelConfig,
            bestScore = cur.bestScore,
            dailyDateKey = cur.dailyDateKey
        )
        _gameState.value = fresh
        _showPause.value = false
        _pendingBooster.value = null
        viewModelScope.launch {
            prefsRepo.update { it.copy(totalGamesPlayed = it.totalGamesPlayed + 1L) }
            gameRepo.saveGameState(fresh)
        }
    }

    fun nextLevel() {
        val currentId = _gameState.value.levelConfig?.id ?: 1
        val nextId = (currentId + 1).coerceAtMost(100)
        _backStack.update { stack ->
            if (stack.lastOrNull() == AppScreen.Game) stack.dropLast(1) else stack
        }
        startLevel(nextId, forceNew = true)
    }

    fun togglePause() {
        soundEngine.playButton()
        _showPause.update { !it }
    }

    fun onBoosterClicked(type: BoosterType) {
        val cur = _gameState.value
        if (cur.status != GameStatus.PLAYING) return

        val count = prefsSnapshot.countFor(type)
        if (count <= 0) {
            _events.tryEmit(UiEvent.Toast("No ${type.displayName} left — visit Shop to get more with coins!"))
            return
        }

        when (type) {
            BoosterType.UNDO -> {
                val undone = GameEngine.undo(cur)
                if (undone == null) {
                    _events.tryEmit(UiEvent.Toast("Nothing to undo yet"))
                    return
                }
                soundEngine.playBooster()
                _gameState.value = undone
                consumeBooster(type)
                persistCurrentGame()
            }
            BoosterType.SHUFFLE -> {
                val shuffled = GameEngine.applyShuffle(cur)
                if (shuffled == null) {
                    _events.tryEmit(UiEvent.Toast("Need at least two different unlocked tiles to shuffle"))
                    return
                }
                soundEngine.playBooster()
                _gameState.value = shuffled
                consumeBooster(type)
                persistCurrentGame()
            }
            BoosterType.DOUBLE_SCORE -> {
                soundEngine.playBooster()
                _gameState.value = GameEngine.applyDoubleScore(cur, moves = 10)
                consumeBooster(type)
                _events.tryEmit(UiEvent.Toast("2× Score active for next 10 moves!"))
                persistCurrentGame()
            }
            BoosterType.HAMMER, BoosterType.FREEZE -> {
                if (_pendingBooster.value == type) {
                    _pendingBooster.value = null
                } else {
                    soundEngine.playButton()
                    _pendingBooster.value = type
                    val actionWord = if (type == BoosterType.HAMMER) "remove" else "pin for 3 moves"
                    _events.tryEmit(UiEvent.Toast("Tap any tile to $actionWord"))
                }
            }
        }
    }

    fun onTileTapped(row: Int, col: Int) {
        val pending = _pendingBooster.value ?: return
        val target = GridPos(row, col)
        val cur = _gameState.value
        val updated = when (pending) {
            BoosterType.HAMMER -> GameEngine.applyHammer(cur, target)
            BoosterType.FREEZE -> GameEngine.applyFreeze(cur, target, turns = 3)
            else -> null
        }
        if (updated == null) {
            _events.tryEmit(UiEvent.Toast("Choose a tile on the board"))
            return
        }
        soundEngine.playBooster()
        emitHaptic(success = true)
        _gameState.value = updated
        _pendingBooster.value = null
        consumeBooster(pending)
        persistCurrentGame()
    }

    fun cancelPendingBooster() {
        _pendingBooster.value = null
    }

    fun rescueZenBoard() {
        soundEngine.playBooster()
        val rescued = GameEngine.revive(_gameState.value, extraMoves = 0)
        _gameState.value = rescued
        persistCurrentGame()
        _events.tryEmit(UiEvent.Toast("Cleared 2 smallest tiles — keep relaxing!"))
    }

    fun reviveWithCoins(cost: Int = 80) {
        if (prefsSnapshot.coins < cost) {
            _events.tryEmit(UiEvent.Toast("Need $cost coins to continue"))
            return
        }
        soundEngine.playBooster()
        val revived = GameEngine.revive(_gameState.value, extraMoves = 10)
        _gameState.value = revived
        viewModelScope.launch {
            prefsRepo.update { it.copy(coins = it.coins - cost) }
            gameRepo.saveGameState(revived)
        }
    }

    private fun consumeBooster(type: BoosterType) {
        viewModelScope.launch {
            prefsRepo.update { prefs ->
                when (type) {
                    BoosterType.UNDO -> prefs.copy(undoCount = prefs.undoCount - 1)
                    BoosterType.HAMMER -> prefs.copy(hammerCount = prefs.hammerCount - 1)
                    BoosterType.SHUFFLE -> prefs.copy(shuffleCount = prefs.shuffleCount - 1)
                    BoosterType.FREEZE -> prefs.copy(freezeCount = prefs.freezeCount - 1)
                    BoosterType.DOUBLE_SCORE -> prefs.copy(doubleScoreCount = prefs.doubleScoreCount - 1)
                }
            }
        }
    }

    fun selectOrUnlockTheme(themeId: String) {
        val theme = GameThemes.byId(themeId)
        viewModelScope.launch {
            val prefs = prefsSnapshot
            if (themeId in prefs.unlockedThemeIds) {
                soundEngine.playButton()
                prefsRepo.update { it.copy(selectedThemeId = themeId) }
                _events.tryEmit(UiEvent.Toast("${theme.name} applied"))
            } else if (prefs.coins >= theme.unlockCost) {
                soundEngine.playReward()
                prefsRepo.update {
                    it.copy(
                        coins = it.coins - theme.unlockCost,
                        unlockedThemeIds = it.unlockedThemeIds + themeId,
                        selectedThemeId = themeId
                    )
                }
                _events.tryEmit(UiEvent.Toast("Unlocked ${theme.name}!"))
            } else {
                _events.tryEmit(UiEvent.Toast("Need ${theme.unlockCost} coins to unlock ${theme.name}"))
            }
        }
    }

    fun buyBooster(type: BoosterType) {
        if (prefsSnapshot.coins < type.coinCost) {
            _events.tryEmit(UiEvent.Toast("Not enough coins for ${type.displayName}"))
            return
        }
        soundEngine.playReward()
        viewModelScope.launch {
            prefsRepo.update { prefs ->
                val deducted = prefs.copy(coins = prefs.coins - type.coinCost)
                when (type) {
                    BoosterType.UNDO -> deducted.copy(undoCount = deducted.undoCount + 1)
                    BoosterType.HAMMER -> deducted.copy(hammerCount = deducted.hammerCount + 1)
                    BoosterType.SHUFFLE -> deducted.copy(shuffleCount = deducted.shuffleCount + 1)
                    BoosterType.FREEZE -> deducted.copy(freezeCount = deducted.freezeCount + 1)
                    BoosterType.DOUBLE_SCORE -> deducted.copy(doubleScoreCount = deducted.doubleScoreCount + 1)
                }
            }
            _events.tryEmit(UiEvent.Toast("+1 ${type.displayName} added!"))
        }
    }

    fun claimDailyLoginReward() {
        val today = LevelCatalog.todayKey()
        if (prefsSnapshot.lastDailyRewardDate == today) {
            _events.tryEmit(UiEvent.Toast("Daily reward already claimed today!"))
            return
        }
        val nextDay = (prefsSnapshot.dailyRewardDay % 7) + 1
        val coinBonus = when (nextDay) {
            7 -> 250
            in 4..6 -> 100
            else -> 60
        }
        soundEngine.playReward()
        viewModelScope.launch {
            prefsRepo.update { prefs ->
                prefs.copy(
                    coins = prefs.coins + coinBonus,
                    lastDailyRewardDate = today,
                    dailyRewardDay = nextDay,
                    undoCount = if (nextDay == 3 || nextDay == 7) prefs.undoCount + 1 else prefs.undoCount,
                    hammerCount = if (nextDay == 5 || nextDay == 7) prefs.hammerCount + 1 else prefs.hammerCount
                )
            }
            _events.tryEmit(UiEvent.Toast("Day $nextDay bonus: +$coinBonus coins!"))
        }
    }

    fun setMusicEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.update { it.copy(musicEnabled = enabled) } }
    }

    fun setSfxEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.update { it.copy(sfxEnabled = enabled) } }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.update { it.copy(hapticsEnabled = enabled) } }
    }

    fun setAnimationIntensity(intensity: AnimationIntensity) {
        viewModelScope.launch { prefsRepo.update { it.copy(animationIntensity = intensity) } }
    }

    fun resetAllProgress() {
        soundEngine.playButton()
        viewModelScope.launch {
            gameRepo.clearAll()
            prefsRepo.resetProgressKeepSettings()
            _gameState.value = GameEngine.createNewGame(GameMode.LEVEL, LevelCatalog.getLevel(1))
            _events.tryEmit(UiEvent.Toast("All progress has been reset"))
        }
    }

    fun onAppForeground() {
        soundEngine.onForeground()
    }

    fun onAppBackground() {
        soundEngine.onBackground()
        persistCurrentGame()
    }

    private fun persistCurrentGame() {
        val current = _gameState.value
        viewModelScope.launch {
            gameRepo.saveGameState(current)
        }
    }

    private suspend fun checkAndUnlockAchievements() {
        val prefs = prefsSnapshot
        val completedLevels = levelProgressSnapshot.values.count { it.completed }.toLong()
        for (def in AchievementCatalog.all) {
            if (def.id in achievementSnapshot) continue
            val currentVal = when (def.metric) {
                AchievementMetric.TOTAL_MERGES -> prefs.totalMerges
                AchievementMetric.HIGHEST_TILE -> prefs.highestTileEver.toLong()
                AchievementMetric.LEVELS_COMPLETED -> completedLevels
                AchievementMetric.GAMES_PLAYED -> prefs.totalGamesPlayed
                AchievementMetric.BEST_SCORE -> prefs.bestOverallScore
                AchievementMetric.DAILY_COMPLETED -> prefs.dailyChallengesCompleted
            }
            if (currentVal >= def.target) {
                gameRepo.markAchievementUnlocked(def.id)
                prefsRepo.update { it.copy(coins = it.coins + def.coinReward) }
                achievementSnapshot = achievementSnapshot + def.id
                soundEngine.playReward()
                _events.tryEmit(UiEvent.AchievementUnlocked(def.title, def.coinReward))
            }
        }
    }

    private fun emitHaptic(success: Boolean) {
        if (!prefsSnapshot.hapticsEnabled) return
        _events.tryEmit(if (success) UiEvent.HapticSuccess else UiEvent.HapticLight)
    }

    fun progressForAchievement(metric: AchievementMetric): Long = when (metric) {
        AchievementMetric.TOTAL_MERGES -> prefsSnapshot.totalMerges
        AchievementMetric.HIGHEST_TILE -> prefsSnapshot.highestTileEver.toLong()
        AchievementMetric.LEVELS_COMPLETED -> levelProgressSnapshot.values.count { it.completed }.toLong()
        AchievementMetric.GAMES_PLAYED -> prefsSnapshot.totalGamesPlayed
        AchievementMetric.BEST_SCORE -> prefsSnapshot.bestOverallScore
        AchievementMetric.DAILY_COMPLETED -> prefsSnapshot.dailyChallengesCompleted
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(container) as T
        }
    }
}
