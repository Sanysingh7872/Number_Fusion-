package com.example

import com.example.engine.BOARD_SIZE
import com.example.engine.BoardSerializer
import com.example.engine.Direction
import com.example.engine.GameEngine
import com.example.engine.GameMode
import com.example.engine.GameState
import com.example.engine.GameStatus
import com.example.engine.GridPos
import com.example.engine.LevelCatalog
import com.example.engine.LevelConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GameEngineTest {

    private fun stateFromGrid(
        rows: List<List<Int>>,
        mode: GameMode = GameMode.ENDLESS,
        levelConfig: LevelConfig? = null,
        obstacles: Set<GridPos> = emptySet(),
        frozenTurns: List<List<Int>> = List(BOARD_SIZE) { List(BOARD_SIZE) { 0 } }
    ): GameState {
        var id = 1L
        val ids = List(BOARD_SIZE) { r ->
            List(BOARD_SIZE) { c -> if (rows[r][c] > 0) id++ else 0L }
        }
        return GameState(
            mode = mode,
            levelConfig = levelConfig,
            grid = rows,
            tileIds = ids,
            frozenTurns = frozenTurns,
            obstacles = obstacles,
            nextTileId = id,
            highestTile = rows.maxOf { it.maxOrNull() ?: 0 }
        )
    }

    @Test
    fun newGameStartsWithTwoTilesOn5x5Board() {
        val state = GameEngine.createNewGame(GameMode.ENDLESS, random = Random(123))
        assertEquals(BOARD_SIZE, state.grid.size)
        assertTrue(state.grid.all { it.size == BOARD_SIZE })
        val count = state.grid.sumOf { row -> row.count { it > 0 } }
        assertEquals(2, count)
        assertEquals(0L, state.score)
        assertEquals(0, state.moves)
    }

    @Test
    fun singleMergePerTilePerMoveLeft() {
        val initial = stateFromGrid(
            listOf(
                listOf(2, 2, 2, 2, 0),
                listOf(4, 4, 4, 0, 0),
                listOf(0, 0, 0, 0, 0),
                listOf(0, 0, 0, 0, 0),
                listOf(0, 0, 0, 0, 0)
            )
        )
        val result = GameEngine.move(initial, Direction.LEFT, random = Random(7))
        assertTrue(result.moved)
        assertEquals(listOf(4, 4), result.state.grid[0].take(2))
        assertEquals(listOf(8, 4), result.state.grid[1].take(2))
        assertEquals(16L, result.scoreGained) // 4 + 4 + 8
        assertEquals(3, result.merges.size)
    }

    @Test
    fun swipeRightUpDownWorkAccurately() {
        val rightInput = stateFromGrid(
            listOf(
                listOf(2, 0, 0, 2, 0),
                listOf(0, 0, 0, 0, 0),
                listOf(0, 0, 0, 0, 0),
                listOf(0, 0, 0, 0, 0),
                listOf(0, 0, 0, 0, 0)
            )
        )
        val rRes = GameEngine.move(rightInput, Direction.RIGHT, random = Random(1))
        assertTrue(rRes.moved)
        assertEquals(4, rRes.state.grid[0][4])

        val upInput = stateFromGrid(
            listOf(
                listOf(0, 0, 0, 0, 0),
                listOf(0, 0, 0, 0, 0),
                listOf(8, 0, 0, 0, 0),
                listOf(0, 0, 0, 0, 0),
                listOf(8, 0, 0, 0, 0)
            )
        )
        val uRes = GameEngine.move(upInput, Direction.UP, random = Random(2))
        assertTrue(uRes.moved)
        assertEquals(16, uRes.state.grid[0][0])

        val downInput = stateFromGrid(
            listOf(
                listOf(0, 4, 0, 0, 0),
                listOf(0, 0, 0, 0, 0),
                listOf(0, 4, 0, 0, 0),
                listOf(0, 0, 0, 0, 0),
                listOf(0, 0, 0, 0, 0)
            )
        )
        val dRes = GameEngine.move(downInput, Direction.DOWN, random = Random(3))
        assertTrue(dRes.moved)
        assertEquals(8, dRes.state.grid[4][1])
    }

    @Test
    fun invalidMoveDoesNotSpawnOrIncrementMoves() {
        val initial = stateFromGrid(
            listOf(
                listOf(2, 4, 0, 0, 0),
                listOf(0, 0, 0, 0, 0),
                listOf(0, 0, 0, 0, 0),
                listOf(0, 0, 0, 0, 0),
                listOf(0, 0, 0, 0, 0)
            )
        )
        val res = GameEngine.move(initial, Direction.LEFT, random = Random(5))
        assertFalse(res.moved)
        assertNull(res.spawnedPosition)
        assertEquals(0, res.state.moves)
        assertEquals(initial.grid, res.state.grid)
        assertTrue(res.state.undoStack.isEmpty())
    }

    @Test
    fun obstaclesBlockSlidingWithoutLosingValues() {
        val obs = setOf(GridPos(0, 2))
        val initial = stateFromGrid(
            rows = listOf(
                listOf(2, 2, 0, 4, 4),
                listOf(0, 0, 0, 0, 0),
                listOf(0, 0, 0, 0, 0),
                listOf(0, 0, 0, 0, 0),
                listOf(0, 0, 0, 0, 0)
            ),
            obstacles = obs
        )
        val res = GameEngine.move(initial, Direction.LEFT, random = Random(11))
        assertTrue(res.moved)
        assertEquals(4, res.state.grid[0][0])
        assertEquals(0, res.state.grid[0][2]) // obstacle stays empty
        assertEquals(8, res.state.grid[0][3])
    }

    @Test
    fun undoRestoresPreviousBoardAndScore() {
        val initial = stateFromGrid(
            listOf(
                listOf(2, 2, 0, 0, 0),
                listOf(0, 0, 0, 0, 0),
                listOf(0, 0, 0, 0, 0),
                listOf(0, 0, 0, 0, 0),
                listOf(0, 0, 0, 0, 0)
            )
        )
        val moved = GameEngine.move(initial, Direction.LEFT, random = Random(4)).state
        assertEquals(4L, moved.score)
        assertEquals(1, moved.moves)

        val undone = GameEngine.undo(moved)
        assertNotNull(undone)
        assertEquals(initial.grid, undone!!.grid)
        assertEquals(0L, undone.score)
        assertEquals(0, undone.moves)
    }

    @Test
    fun shufflePreservesExactMultisetOfValues() {
        val initial = stateFromGrid(
            listOf(
                listOf(2, 4, 8, 16, 32),
                listOf(64, 128, 0, 0, 0),
                listOf(0, 0, 0, 0, 0),
                listOf(0, 0, 0, 0, 0),
                listOf(0, 0, 0, 0, 0)
            )
        )
        val beforeValues = initial.grid.flatten().filter { it > 0 }.sorted()
        val shuffled = GameEngine.applyShuffle(initial, Random(42))
        assertNotNull(shuffled)
        val afterValues = shuffled!!.grid.flatten().filter { it > 0 }.sorted()
        assertEquals(beforeValues, afterValues)
    }

    @Test
    fun freezePinsTileInPlaceAndCountsDown() {
        val initial = stateFromGrid(
            listOf(
                listOf(16, 2, 2, 0, 0),
                listOf(0, 0, 0, 0, 0),
                listOf(0, 0, 0, 0, 0),
                listOf(0, 0, 0, 0, 0),
                listOf(0, 0, 0, 0, 0)
            )
        )
        val frozen = GameEngine.applyFreeze(initial, GridPos(0, 0), turns = 3)!!
        val res = GameEngine.move(frozen, Direction.RIGHT, random = Random(9))
        assertTrue(res.moved)
        // Frozen 16 must remain pinned at (0, 0)
        assertEquals(16, res.state.grid[0][0])
        assertEquals(2, res.state.frozenTurns[0][0])
        // The two 2s merged to the right
        assertEquals(4, res.state.grid[0][4])
    }

    @Test
    fun hammerRemovesSelectedTileAndSupportsUndo() {
        val initial = stateFromGrid(
            listOf(
                listOf(2, 64, 0, 0, 0),
                listOf(0, 0, 0, 0, 0),
                listOf(0, 0, 0, 0, 0),
                listOf(0, 0, 0, 0, 0),
                listOf(0, 0, 0, 0, 0)
            )
        )
        val afterHammer = GameEngine.applyHammer(initial, GridPos(0, 1))!!
        assertEquals(0, afterHammer.grid[0][1])
        val restored = GameEngine.undo(afterHammer)!!
        assertEquals(64, restored.grid[0][1])
    }

    @Test
    fun doubleScoreMultipliesMergePoints() {
        val initial = GameEngine.applyDoubleScore(
            stateFromGrid(
                listOf(
                    listOf(8, 8, 0, 0, 0),
                    listOf(0, 0, 0, 0, 0),
                    listOf(0, 0, 0, 0, 0),
                    listOf(0, 0, 0, 0, 0),
                    listOf(0, 0, 0, 0, 0)
                )
            ),
            moves = 3
        )
        val res = GameEngine.move(initial, Direction.LEFT, random = Random(10))
        assertEquals(32L, res.scoreGained) // 16 * 2x
        assertEquals(2, res.state.doubleScoreMovesLeft)
    }

    @Test
    fun gameOverDetectedWhenBoardCompletelyLocked() {
        val lockedGrid = List(BOARD_SIZE) { r ->
            List(BOARD_SIZE) { c -> if ((r + c) % 2 == 0) 2 else 4 }
        }
        assertFalse(GameEngine.hasValidMoves(lockedGrid))
        val state = stateFromGrid(lockedGrid)
        val res = GameEngine.move(state, Direction.LEFT)
        assertFalse(res.moved)
    }

    @Test
    fun victoryTriggersWhenTargetTileReached() {
        val cfg = LevelCatalog.getLevel(1) // target 32
        val initial = stateFromGrid(
            rows = listOf(
                listOf(16, 16, 0, 0, 0),
                listOf(0, 0, 0, 0, 0),
                listOf(0, 0, 0, 0, 0),
                listOf(0, 0, 0, 0, 0),
                listOf(0, 0, 0, 0, 0)
            ),
            mode = GameMode.LEVEL,
            levelConfig = cfg
        )
        val res = GameEngine.move(initial, Direction.LEFT, random = Random(1))
        assertEquals(GameStatus.VICTORY, res.state.status)
        assertTrue(res.state.starsEarned in 1..3)
    }

    @Test
    fun boardSerializerRoundTripsAndRejectsCorruptedInput() {
        val grid = listOf(
            listOf(2, 4, 8, 16, 32),
            listOf(0, 0, 64, 0, 0),
            listOf(0, 128, 0, 256, 0),
            listOf(0, 0, 512, 0, 0),
            listOf(1024, 2048, 0, 0, 4096)
        )
        val encoded = BoardSerializer.serializeGrid(grid)
        assertEquals(grid, BoardSerializer.deserializeGrid(encoded))
        assertNull(BoardSerializer.deserializeGrid("not,a,valid,board"))
        assertNull(BoardSerializer.deserializeGrid("3,3,3,3,3;0,0,0,0,0;0,0,0,0,0;0,0,0,0,0;0,0,0,0,0"))
    }

    @Test
    fun all100HandcraftedLevelsAreValidAndConsistent() {
        val levels = LevelCatalog.allLevels
        assertEquals(100, levels.size)
        levels.forEachIndexed { idx, lvl ->
            assertEquals(idx + 1, lvl.id)
            assertTrue("Target must be power of 2", GameEngine.isValidTileValue(lvl.targetTile))
            assertTrue("Move limit must be positive", (lvl.moveLimit ?: 0) > 0)
            assertTrue("Coin reward must be positive", lvl.coinReward > 0)
            val created = GameEngine.createNewGame(GameMode.LEVEL, lvl)
            assertTrue("Level ${lvl.id} must have valid initial state", BoardSerializer.isValidState(created.grid, created.obstacles))
            assertTrue("Level ${lvl.id} must have valid opening move", GameEngine.hasValidMoves(created.grid, created.obstacles, created.frozenTurns))
        }
    }

    @Test
    fun dailyChallengeIsDeterministicForSameDate() {
        val (k1, c1) = LevelCatalog.buildDailyChallenge("2026-12-29")
        val (k2, c2) = LevelCatalog.buildDailyChallenge("2026-12-29")
        assertEquals(k1, k2)
        assertEquals(c1.seed, c2.seed)
        assertEquals(c1.targetTile, c2.targetTile)
        assertEquals(c1.obstacles, c2.obstacles)
    }
}
