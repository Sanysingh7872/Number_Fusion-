package com.example.engine

import kotlin.random.Random

/**
 * Pure, deterministic, UI-independent 5x5 2048-style game engine.
 *
 * Guarantees:
 * - Each tile merges at most once per move.
 * - New tiles spawn ONLY after a valid move (board changed).
 * - Fixed obstacles and frozen tiles act as clean barriers without duplicating or losing values.
 * - Undo restores the exact previous board, score, moves, merges, and active multiplier turns.
 */
object GameEngine {

    private const val MAX_UNDO_STACK = 15

    fun createNewGame(
        mode: GameMode,
        levelConfig: LevelConfig? = null,
        bestScore: Long = 0L,
        dailyDateKey: String? = null,
        random: Random = Random(levelConfig?.seed ?: System.currentTimeMillis())
    ): GameState {
        val values = MutableList(BOARD_SIZE) { MutableList(BOARD_SIZE) { 0 } }
        val ids = MutableList(BOARD_SIZE) { MutableList(BOARD_SIZE) { 0L } }
        val frozen = MutableList(BOARD_SIZE) { MutableList(BOARD_SIZE) { 0 } }
        val obstacles = levelConfig?.obstacles ?: emptySet()
        var nextId = 1L

        val initialTiles = levelConfig?.initialTiles.orEmpty()
        var highest = 0
        for ((r, c, v) in initialTiles) {
            if (r in 0 until BOARD_SIZE && c in 0 until BOARD_SIZE &&
                GridPos(r, c) !in obstacles && isValidTileValue(v)
            ) {
                values[r][c] = v
                ids[r][c] = nextId++
                if (v > highest) highest = v
            }
        }

        // Fixed classic gameplay decision: start with two tiles if no preset layout is provided.
        val countExisting = values.sumOf { row -> row.count { it > 0 } }
        val tilesToSpawn = (2 - countExisting).coerceAtLeast(0)
        var lastSpawn: GridPos? = null
        repeat(tilesToSpawn) {
            val spawned = spawnTile(values, ids, obstacles, nextId, random)
            if (spawned != null) {
                values[spawned.first.row][spawned.first.col] = spawned.second
                ids[spawned.first.row][spawned.first.col] = nextId++
                lastSpawn = spawned.first
                if (spawned.second > highest) highest = spawned.second
            }
        }

        return GameState(
            mode = mode,
            levelConfig = levelConfig,
            grid = values.map { it.toList() },
            tileIds = ids.map { it.toList() },
            frozenTurns = frozen.map { it.toList() },
            obstacles = obstacles,
            nextTileId = nextId,
            score = 0L,
            bestScore = bestScore,
            moves = 0,
            totalMerges = 0,
            highestTile = highest,
            doubleScoreMovesLeft = 0,
            status = GameStatus.PLAYING,
            starsEarned = 0,
            lastMergedPositions = emptySet(),
            lastSpawnedPosition = lastSpawn,
            lastDirection = null,
            undoStack = emptyList(),
            dailyDateKey = dailyDateKey
        )
    }

    fun move(
        state: GameState,
        direction: Direction,
        random: Random = Random.Default
    ): MoveResult {
        if (state.status != GameStatus.PLAYING) {
            return MoveResult(state, moved = false, emptyList(), null, 0, 0L)
        }

        val newGrid = state.grid.map { it.toMutableList() }
        val newIds = state.tileIds.map { it.toMutableList() }
        val newFrozen = state.frozenTurns.map { it.toMutableList() }
        var nextId = state.nextTileId

        val merges = mutableListOf<MergeEvent>()
        val mergedPositions = mutableSetOf<GridPos>()
        var anyMoved = false
        val scoreMultiplier = if (state.doubleScoreMovesLeft > 0) 2L else 1L

        // Helper processes a single ordered line of coordinates from target edge -> far edge.
        fun processLine(coords: List<GridPos>) {
            val segments = mutableListOf<List<GridPos>>()
            var current = mutableListOf<GridPos>()
            for (pos in coords) {
                if (pos in state.obstacles || state.frozenTurns[pos.row][pos.col] > 0) {
                    if (current.isNotEmpty()) {
                        segments.add(current)
                        current = mutableListOf()
                    }
                } else {
                    current.add(pos)
                }
            }
            if (current.isNotEmpty()) {
                segments.add(current)
            }

            for (segment in segments) {
                val nonEmpty = mutableListOf<Pair<Int, Long>>()
                for (pos in segment) {
                    val v = state.grid[pos.row][pos.col]
                    if (v > 0) {
                        nonEmpty.add(v to state.tileIds[pos.row][pos.col])
                    }
                }

                val result = mutableListOf<Pair<Int, Long>>()
                var i = 0
                var outIndex = 0
                while (i < nonEmpty.size) {
                    if (i + 1 < nonEmpty.size && nonEmpty[i].first == nonEmpty[i + 1].first) {
                        val mergedValue = nonEmpty[i].first * 2
                        val targetPos = segment[outIndex]
                        result.add(mergedValue to nextId++)
                        merges.add(
                            MergeEvent(
                                value = mergedValue,
                                row = targetPos.row,
                                col = targetPos.col,
                                pointsEarned = mergedValue.toLong() * scoreMultiplier
                            )
                        )
                        mergedPositions.add(targetPos)
                        i += 2
                    } else {
                        result.add(nonEmpty[i])
                        i += 1
                    }
                    outIndex += 1
                }

                for (idx in segment.indices) {
                    val pos = segment[idx]
                    val (newVal, newTileId) = result.getOrNull(idx) ?: (0 to 0L)
                    if (state.grid[pos.row][pos.col] != newVal) {
                        anyMoved = true
                    }
                    newGrid[pos.row][pos.col] = newVal
                    newIds[pos.row][pos.col] = newTileId
                }
            }
        }

        when (direction) {
            Direction.LEFT -> {
                for (r in 0 until BOARD_SIZE) {
                    processLine((0 until BOARD_SIZE).map { c -> GridPos(r, c) })
                }
            }
            Direction.RIGHT -> {
                for (r in 0 until BOARD_SIZE) {
                    processLine((BOARD_SIZE - 1 downTo 0).map { c -> GridPos(r, c) })
                }
            }
            Direction.UP -> {
                for (c in 0 until BOARD_SIZE) {
                    processLine((0 until BOARD_SIZE).map { r -> GridPos(r, c) })
                }
            }
            Direction.DOWN -> {
                for (c in 0 until BOARD_SIZE) {
                    processLine((BOARD_SIZE - 1 downTo 0).map { r -> GridPos(r, c) })
                }
            }
        }

        if (!anyMoved) {
            return MoveResult(state, moved = false, emptyList(), null, 0, 0L)
        }

        // Save snapshot BEFORE applying the move results
        val snapshot = BoardSnapshot(
            values = state.grid,
            frozenTurns = state.frozenTurns,
            score = state.score,
            moves = state.moves,
            totalMerges = state.totalMerges,
            doubleScoreMovesLeft = state.doubleScoreMovesLeft
        )
        val updatedUndo = (state.undoStack + snapshot).takeLast(MAX_UNDO_STACK)

        // Decrement active freeze turns after a valid move
        for (r in 0 until BOARD_SIZE) {
            for (c in 0 until BOARD_SIZE) {
                if (newFrozen[r][c] > 0) {
                    newFrozen[r][c] = (newFrozen[r][c] - 1).coerceAtLeast(0)
                }
            }
        }

        val scoreGained = merges.sumOf { it.pointsEarned }
        val newScore = state.score + scoreGained
        val newBest = maxOf(state.bestScore, newScore)
        val newMoves = state.moves + 1
        val newTotalMerges = state.totalMerges + merges.size
        val newDoubleScoreLeft = (state.doubleScoreMovesLeft - 1).coerceAtLeast(0)

        // Spawn exactly one new tile in a random empty non-obstacle cell
        val spawned = spawnTile(newGrid, newIds, state.obstacles, nextId, random)
        var spawnedPos: GridPos? = null
        var spawnedVal = 0
        if (spawned != null) {
            spawnedPos = spawned.first
            spawnedVal = spawned.second
            newGrid[spawnedPos.row][spawnedPos.col] = spawnedVal
            newIds[spawnedPos.row][spawnedPos.col] = nextId++
        }

        var highestTile = 0
        for (r in 0 until BOARD_SIZE) {
            for (c in 0 until BOARD_SIZE) {
                if (newGrid[r][c] > highestTile) highestTile = newGrid[r][c]
            }
        }

        val immutableGrid = newGrid.map { it.toList() }
        val immutableIds = newIds.map { it.toList() }
        val immutableFrozen = newFrozen.map { it.toList() }

        val reachedGoal = isVictoryReached(
            mode = state.mode,
            levelConfig = state.levelConfig,
            highestTile = highestTile,
            score = newScore
        )

        val movesExhausted = state.levelConfig?.moveLimit?.let { newMoves >= it } ?: false
        val canMove = hasValidMoves(immutableGrid, state.obstacles, immutableFrozen)

        val newStatus = when {
            reachedGoal -> GameStatus.VICTORY
            movesExhausted -> GameStatus.GAME_OVER
            !canMove && state.mode != GameMode.ZEN -> GameStatus.GAME_OVER
            else -> GameStatus.PLAYING
        }

        val stars = if (newStatus == GameStatus.VICTORY) {
            calculateStars(state.levelConfig, newMoves, newScore)
        } else {
            state.starsEarned
        }

        val nextState = state.copy(
            grid = immutableGrid,
            tileIds = immutableIds,
            frozenTurns = immutableFrozen,
            nextTileId = nextId,
            score = newScore,
            bestScore = newBest,
            moves = newMoves,
            totalMerges = newTotalMerges,
            highestTile = maxOf(state.highestTile, highestTile),
            doubleScoreMovesLeft = newDoubleScoreLeft,
            status = newStatus,
            starsEarned = stars,
            lastMergedPositions = mergedPositions,
            lastSpawnedPosition = spawnedPos,
            lastDirection = direction,
            undoStack = updatedUndo
        )

        return MoveResult(
            state = nextState,
            moved = true,
            merges = merges,
            spawnedPosition = spawnedPos,
            spawnedValue = spawnedVal,
            scoreGained = scoreGained
        )
    }

    fun undo(state: GameState): GameState? {
        val last = state.undoStack.lastOrNull() ?: return null
        var nextId = state.nextTileId
        val restoredIds = List(BOARD_SIZE) { r ->
            List(BOARD_SIZE) { c ->
                if (last.values[r][c] > 0) nextId++ else 0L
            }
        }
        val highest = last.values.maxOf { row -> row.maxOrNull() ?: 0 }
        return state.copy(
            grid = last.values,
            tileIds = restoredIds,
            frozenTurns = last.frozenTurns,
            nextTileId = nextId,
            score = last.score,
            moves = last.moves,
            totalMerges = last.totalMerges,
            highestTile = highest,
            doubleScoreMovesLeft = last.doubleScoreMovesLeft,
            status = GameStatus.PLAYING,
            lastMergedPositions = emptySet(),
            lastSpawnedPosition = null,
            undoStack = state.undoStack.dropLast(1)
        )
    }

    /**
     * Hammer booster: removes one non-empty, non-obstacle tile cleanly.
     */
    fun applyHammer(state: GameState, target: GridPos): GameState? {
        if (state.status != GameStatus.PLAYING) return null
        if (target in state.obstacles) return null
        if (state.grid[target.row][target.col] == 0) return null

        val snapshot = BoardSnapshot(
            values = state.grid,
            frozenTurns = state.frozenTurns,
            score = state.score,
            moves = state.moves,
            totalMerges = state.totalMerges,
            doubleScoreMovesLeft = state.doubleScoreMovesLeft
        )
        val newGrid = state.grid.map { it.toMutableList() }
        val newIds = state.tileIds.map { it.toMutableList() }
        val newFrozen = state.frozenTurns.map { it.toMutableList() }
        newGrid[target.row][target.col] = 0
        newIds[target.row][target.col] = 0L
        newFrozen[target.row][target.col] = 0

        val highest = newGrid.maxOf { row -> row.maxOrNull() ?: 0 }
        return state.copy(
            grid = newGrid.map { it.toList() },
            tileIds = newIds.map { it.toList() },
            frozenTurns = newFrozen.map { it.toList() },
            highestTile = highest,
            lastMergedPositions = emptySet(),
            lastSpawnedPosition = null,
            undoStack = (state.undoStack + snapshot).takeLast(MAX_UNDO_STACK)
        )
    }

    /**
     * Shuffle booster: randomly permutes tile values across occupied non-obstacle,
     * non-frozen positions, guaranteeing zero duplicated or lost tile values.
     */
    fun applyShuffle(state: GameState, random: Random = Random.Default): GameState? {
        if (state.status != GameStatus.PLAYING) return null
        val movablePositions = mutableListOf<GridPos>()
        val movableValues = mutableListOf<Int>()
        for (r in 0 until BOARD_SIZE) {
            for (c in 0 until BOARD_SIZE) {
                val pos = GridPos(r, c)
                val v = state.grid[r][c]
                if (v > 0 && pos !in state.obstacles && state.frozenTurns[r][c] == 0) {
                    movablePositions.add(pos)
                    movableValues.add(v)
                }
            }
        }
        if (movablePositions.size < 2 || movableValues.distinct().size < 2) return null

        val snapshot = BoardSnapshot(
            values = state.grid,
            frozenTurns = state.frozenTurns,
            score = state.score,
            moves = state.moves,
            totalMerges = state.totalMerges,
            doubleScoreMovesLeft = state.doubleScoreMovesLeft
        )

        var shuffled = movableValues.shuffled(random)
        var attempts = 0
        while (shuffled == movableValues && attempts < 8) {
            shuffled = movableValues.shuffled(random)
            attempts++
        }

        val newGrid = state.grid.map { it.toMutableList() }
        val newIds = state.tileIds.map { it.toMutableList() }
        var nextId = state.nextTileId
        movablePositions.forEachIndexed { index, pos ->
            newGrid[pos.row][pos.col] = shuffled[index]
            newIds[pos.row][pos.col] = nextId++
        }

        return state.copy(
            grid = newGrid.map { it.toList() },
            tileIds = newIds.map { it.toList() },
            nextTileId = nextId,
            lastMergedPositions = emptySet(),
            lastSpawnedPosition = null,
            undoStack = (state.undoStack + snapshot).takeLast(MAX_UNDO_STACK)
        )
    }

    /**
     * Freeze booster: pins a selected tile in place for [turns] valid moves so it
     * stays safely anchored while surrounding tiles merge around it.
     */
    fun applyFreeze(state: GameState, target: GridPos, turns: Int = 3): GameState? {
        if (state.status != GameStatus.PLAYING) return null
        if (target in state.obstacles) return null
        if (state.grid[target.row][target.col] == 0) return null

        val newFrozen = state.frozenTurns.map { it.toMutableList() }
        newFrozen[target.row][target.col] = turns
        return state.copy(
            frozenTurns = newFrozen.map { it.toList() }
        )
    }

    /**
     * Double Score booster: doubles points earned from merges for the next [moves] valid moves.
     */
    fun applyDoubleScore(state: GameState, moves: Int = 10): GameState {
        return state.copy(doubleScoreMovesLeft = state.doubleScoreMovesLeft + moves)
    }

    /**
     * Gentle board rescue for Zen mode or player-triggered revive after Game Over.
     * Clears up to 2 smallest non-obstacle tiles and grants optional extra moves.
     */
    fun revive(state: GameState, extraMoves: Int = 8): GameState {
        val newGrid = state.grid.map { it.toMutableList() }
        val newIds = state.tileIds.map { it.toMutableList() }
        val newFrozen = state.frozenTurns.map { it.toMutableList() }

        val candidates = mutableListOf<Pair<GridPos, Int>>()
        for (r in 0 until BOARD_SIZE) {
            for (c in 0 until BOARD_SIZE) {
                val pos = GridPos(r, c)
                val v = newGrid[r][c]
                if (v > 0 && pos !in state.obstacles) {
                    candidates.add(pos to v)
                }
            }
        }
        candidates.sortBy { it.second }
        candidates.take(2).forEach { (pos, _) ->
            newGrid[pos.row][pos.col] = 0
            newIds[pos.row][pos.col] = 0L
            newFrozen[pos.row][pos.col] = 0
        }

        val updatedConfig = state.levelConfig?.let { cfg ->
            if (cfg.moveLimit != null) {
                cfg.copy(moveLimit = maxOf(cfg.moveLimit, state.moves) + extraMoves)
            } else {
                cfg
            }
        }

        return state.copy(
            levelConfig = updatedConfig,
            grid = newGrid.map { it.toList() },
            tileIds = newIds.map { it.toList() },
            frozenTurns = newFrozen.map { it.toList() },
            status = GameStatus.PLAYING,
            lastMergedPositions = emptySet(),
            lastSpawnedPosition = null
        )
    }

    fun hasValidMoves(
        grid: List<List<Int>>,
        obstacles: Set<GridPos> = emptySet(),
        frozenTurns: List<List<Int>> = List(BOARD_SIZE) { List(BOARD_SIZE) { 0 } }
    ): Boolean {
        for (r in 0 until BOARD_SIZE) {
            for (c in 0 until BOARD_SIZE) {
                val pos = GridPos(r, c)
                if (pos in obstacles) continue
                val value = grid[r][c]
                if (value == 0) return true
                if (frozenTurns[r][c] > 0) continue

                // Check right neighbor
                if (c + 1 < BOARD_SIZE) {
                    val right = GridPos(r, c + 1)
                    if (right !in obstacles && frozenTurns[r][c + 1] == 0 && grid[r][c + 1] == value) {
                        return true
                    }
                }
                // Check bottom neighbor
                if (r + 1 < BOARD_SIZE) {
                    val down = GridPos(r + 1, c)
                    if (down !in obstacles && frozenTurns[r + 1][c] == 0 && grid[r + 1][c] == value) {
                        return true
                    }
                }
            }
        }
        return false
    }

    fun calculateStars(config: LevelConfig?, movesUsed: Int, score: Long): Int {
        if (config == null) return 1
        val three = config.threeStarMoveBudget
        val two = config.twoStarMoveBudget
        return when {
            three != null && movesUsed <= three -> 3
            two != null && movesUsed <= two -> 2
            config.targetScore > 0L && score >= config.targetScore * 2 -> 3
            config.targetScore > 0L && score >= (config.targetScore * 3) / 2 -> 2
            else -> if (config.moveLimit != null && movesUsed <= (config.moveLimit * 0.72).toInt()) 3
            else if (config.moveLimit != null && movesUsed <= (config.moveLimit * 0.88).toInt()) 2
            else 1
        }
    }

    fun isVictoryReached(
        mode: GameMode,
        levelConfig: LevelConfig?,
        highestTile: Int,
        score: Long
    ): Boolean {
        if (mode == GameMode.ENDLESS || mode == GameMode.ZEN) return false
        val config = levelConfig ?: return false
        val tileOk = config.targetTile <= 0 || highestTile >= config.targetTile
        val scoreOk = config.targetScore <= 0L || score >= config.targetScore
        return tileOk && scoreOk
    }

    fun isValidTileValue(value: Int): Boolean {
        if (value == 0) return true
        if (value < 2) return false
        return (value and (value - 1)) == 0
    }

    private fun spawnTile(
        grid: List<MutableList<Int>>,
        @Suppress("UNUSED_PARAMETER") ids: List<MutableList<Long>>,
        obstacles: Set<GridPos>,
        @Suppress("UNUSED_PARAMETER") nextId: Long,
        random: Random
    ): Pair<GridPos, Int>? {
        val emptyCells = mutableListOf<GridPos>()
        for (r in 0 until BOARD_SIZE) {
            for (c in 0 until BOARD_SIZE) {
                val pos = GridPos(r, c)
                if (pos !in obstacles && grid[r][c] == 0) {
                    emptyCells.add(pos)
                }
            }
        }
        if (emptyCells.isEmpty()) return null
        val chosen = emptyCells[random.nextInt(emptyCells.size)]
        val value = if (random.nextDouble() < 0.90) 2 else 4
        return chosen to value
    }
}
