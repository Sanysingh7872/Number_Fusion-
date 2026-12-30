package com.example.engine

const val BOARD_SIZE = 5

enum class Direction {
    LEFT, RIGHT, UP, DOWN
}

enum class GameMode(val displayName: String) {
    LEVEL("Levels"),
    ENDLESS("Endless"),
    DAILY("Daily"),
    ZEN("Zen")
}

enum class Difficulty(
    val displayName: String,
    val rangeLabel: String,
    val startLevel: Int,
    val endLevel: Int
) {
    BEGINNER("Beginner", "1–20", 1, 20),
    EASY("Easy", "21–40", 21, 40),
    INTERMEDIATE("Intermediate", "41–60", 41, 60),
    ADVANCED("Advanced", "61–80", 61, 80),
    EXPERT("Expert", "81–100", 81, 100);

    companion object {
        fun forLevel(levelId: Int): Difficulty =
            entries.firstOrNull { levelId in it.startLevel..it.endLevel } ?: EXPERT
    }
}

enum class GameStatus {
    PLAYING,
    PAUSED,
    VICTORY,
    GAME_OVER
}

enum class BoosterType(
    val displayName: String,
    val description: String,
    val coinCost: Int
) {
    UNDO("Undo", "Reverse your previous move", 40),
    HAMMER("Hammer", "Tap any tile to remove it", 75),
    SHUFFLE("Shuffle", "Rearrange tiles without losing values", 90),
    FREEZE("Freeze", "Pin a tile in place for 3 moves", 65),
    DOUBLE_SCORE("2× Score", "Double merge points for 10 moves", 85)
}

data class GridPos(val row: Int, val col: Int) {
    init {
        require(row in 0 until BOARD_SIZE && col in 0 until BOARD_SIZE) {
            "GridPos out of bounds: ($row, $col)"
        }
    }
}

data class TileCell(
    val id: Long,
    val value: Int,
    val row: Int,
    val col: Int,
    val isNew: Boolean = false,
    val isMerged: Boolean = false,
    val frozenTurns: Int = 0
)

data class MergeEvent(
    val value: Int,
    val row: Int,
    val col: Int,
    val pointsEarned: Long
)

data class BoardSnapshot(
    val values: List<List<Int>>,
    val frozenTurns: List<List<Int>>,
    val score: Long,
    val moves: Int,
    val totalMerges: Int,
    val doubleScoreMovesLeft: Int
)

data class LevelConfig(
    val id: Int,
    val title: String,
    val difficulty: Difficulty,
    val targetTile: Int,
    val targetScore: Long = 0L,
    val moveLimit: Int? = null,
    val threeStarMoveBudget: Int? = null,
    val twoStarMoveBudget: Int? = null,
    val coinReward: Int = 50,
    val seed: Long = id * 7919L,
    val obstacles: Set<GridPos> = emptySet(),
    val initialTiles: List<Triple<Int, Int, Int>> = emptyList(), // (row, col, value)
    val hint: String = ""
)

data class GameState(
    val mode: GameMode = GameMode.LEVEL,
    val levelConfig: LevelConfig? = null,
    val grid: List<List<Int>> = List(BOARD_SIZE) { List(BOARD_SIZE) { 0 } },
    val tileIds: List<List<Long>> = List(BOARD_SIZE) { List(BOARD_SIZE) { 0L } },
    val frozenTurns: List<List<Int>> = List(BOARD_SIZE) { List(BOARD_SIZE) { 0 } },
    val obstacles: Set<GridPos> = emptySet(),
    val nextTileId: Long = 1L,
    val score: Long = 0L,
    val bestScore: Long = 0L,
    val moves: Int = 0,
    val totalMerges: Int = 0,
    val highestTile: Int = 0,
    val doubleScoreMovesLeft: Int = 0,
    val status: GameStatus = GameStatus.PLAYING,
    val starsEarned: Int = 0,
    val lastMergedPositions: Set<GridPos> = emptySet(),
    val lastSpawnedPosition: GridPos? = null,
    val lastDirection: Direction? = null,
    val undoStack: List<BoardSnapshot> = emptyList(),
    val dailyDateKey: String? = null,
    val elapsedSeconds: Long = 0L
) {
    val movesRemaining: Int?
        get() = levelConfig?.moveLimit?.let { (it - moves).coerceAtLeast(0) }

    val targetTile: Int?
        get() = levelConfig?.targetTile?.takeIf { it > 0 }

    val targetScore: Long?
        get() = levelConfig?.targetScore?.takeIf { it > 0L }

    val canUndo: Boolean
        get() = undoStack.isNotEmpty() && status == GameStatus.PLAYING

    fun tiles(): List<TileCell> {
        val result = ArrayList<TileCell>(BOARD_SIZE * BOARD_SIZE)
        for (r in 0 until BOARD_SIZE) {
            for (c in 0 until BOARD_SIZE) {
                val value = grid[r][c]
                if (value > 0) {
                    val pos = GridPos(r, c)
                    result.add(
                        TileCell(
                            id = tileIds[r][c],
                            value = value,
                            row = r,
                            col = c,
                            isNew = lastSpawnedPosition == pos,
                            isMerged = pos in lastMergedPositions,
                            frozenTurns = frozenTurns[r][c]
                        )
                    )
                }
            }
        }
        return result
    }
}

data class MoveResult(
    val state: GameState,
    val moved: Boolean,
    val merges: List<MergeEvent>,
    val spawnedPosition: GridPos?,
    val spawnedValue: Int,
    val scoreGained: Long
)
