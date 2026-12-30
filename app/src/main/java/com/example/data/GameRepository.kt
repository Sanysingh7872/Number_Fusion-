package com.example.data

import com.example.engine.BoardSerializer
import com.example.engine.BOARD_SIZE
import com.example.engine.GameMode
import com.example.engine.GameState
import com.example.engine.GameStatus
import com.example.engine.LevelCatalog
import kotlinx.coroutines.flow.Flow

class GameRepository(private val dao: GameDao) {

    val levelProgressFlow: Flow<List<LevelProgressEntity>> = dao.observeAllLevelProgress()
    val achievementsFlow: Flow<List<AchievementEntity>> = dao.observeAchievements()
    val latestSavedGameFlow: Flow<SavedGameEntity?> = dao.observeLatestSavedGame()

    fun slotKeyFor(mode: GameMode, levelId: Int, dailyKey: String?): String = when (mode) {
        GameMode.LEVEL -> "level_$levelId"
        GameMode.ENDLESS -> "endless"
        GameMode.DAILY -> "daily_${dailyKey ?: LevelCatalog.todayKey()}"
        GameMode.ZEN -> "zen"
    }

    suspend fun saveGameState(state: GameState) {
        val levelId = state.levelConfig?.id ?: 0
        val slotKey = slotKeyFor(state.mode, levelId, state.dailyDateKey)
        if (state.status == GameStatus.VICTORY || state.status == GameStatus.GAME_OVER) {
            dao.deleteSavedGame(slotKey)
            return
        }
        val entity = SavedGameEntity(
            slotKey = slotKey,
            modeName = state.mode.name,
            levelId = levelId,
            gridData = BoardSerializer.serializeGrid(state.grid),
            frozenData = BoardSerializer.serializeFrozen(state.frozenTurns),
            obstaclesData = BoardSerializer.serializeObstacles(state.obstacles),
            score = state.score,
            moves = state.moves,
            totalMerges = state.totalMerges,
            highestTile = state.highestTile,
            doubleScoreLeft = state.doubleScoreMovesLeft,
            dailyDateKey = state.dailyDateKey,
            elapsedSeconds = state.elapsedSeconds,
            updatedAtMs = System.currentTimeMillis()
        )
        dao.upsertSavedGame(entity)
    }

    suspend fun loadSavedGame(slotKey: String, bestScore: Long): GameState? {
        val entity = dao.getSavedGame(slotKey) ?: return null
        val mode = runCatching { GameMode.valueOf(entity.modeName) }.getOrNull() ?: return null
        val grid = BoardSerializer.deserializeGrid(entity.gridData) ?: return null
        val obstacles = BoardSerializer.deserializeObstacles(entity.obstaclesData)
        if (!BoardSerializer.isValidState(grid, obstacles)) {
            dao.deleteSavedGame(slotKey)
            return null
        }
        val frozen = BoardSerializer.deserializeFrozen(entity.frozenData)
        val levelConfig = when (mode) {
            GameMode.LEVEL -> LevelCatalog.getLevel(entity.levelId)
            GameMode.DAILY -> LevelCatalog.buildDailyChallenge(entity.dailyDateKey ?: LevelCatalog.todayKey()).second
            else -> null
        }
        var nextId = 1L
        val ids = List(BOARD_SIZE) { r ->
            List(BOARD_SIZE) { c ->
                if (grid[r][c] > 0) nextId++ else 0L
            }
        }
        return GameState(
            mode = mode,
            levelConfig = levelConfig,
            grid = grid,
            tileIds = ids,
            frozenTurns = frozen,
            obstacles = obstacles,
            nextTileId = nextId,
            score = entity.score.coerceAtLeast(0L),
            bestScore = maxOf(bestScore, entity.score.coerceAtLeast(0L)),
            moves = entity.moves.coerceAtLeast(0),
            totalMerges = entity.totalMerges.coerceAtLeast(0),
            highestTile = maxOf(entity.highestTile, grid.maxOf { row -> row.maxOrNull() ?: 0 }),
            doubleScoreMovesLeft = entity.doubleScoreLeft.coerceAtLeast(0),
            status = GameStatus.PLAYING,
            dailyDateKey = entity.dailyDateKey,
            elapsedSeconds = entity.elapsedSeconds.coerceAtLeast(0L)
        )
    }

    suspend fun deleteSavedGame(slotKey: String) {
        dao.deleteSavedGame(slotKey)
    }

    suspend fun recordLevelVictory(
        levelId: Int,
        stars: Int,
        score: Long,
        moves: Int
    ) {
        val prev = dao.getLevelProgress(levelId)
        dao.upsertLevelProgress(
            LevelProgressEntity(
                levelId = levelId,
                completed = true,
                stars = maxOf(prev?.stars ?: 0, stars.coerceIn(1, 3)),
                bestScore = maxOf(prev?.bestScore ?: 0L, score),
                bestMoves = minOf(prev?.bestMoves ?: Int.MAX_VALUE, moves)
            )
        )
    }

    suspend fun markAchievementUnlocked(id: String) {
        dao.upsertAchievement(
            AchievementEntity(
                id = id,
                unlocked = true,
                unlockedAtMs = System.currentTimeMillis()
            )
        )
    }

    suspend fun clearAll() {
        dao.clearLevelProgress()
        dao.clearSavedGames()
        dao.clearAchievements()
    }
}
