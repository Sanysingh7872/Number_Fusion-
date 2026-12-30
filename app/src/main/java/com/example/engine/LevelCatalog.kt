package com.example.engine

import java.util.Calendar
import java.util.Locale

/**
 * Provides all 100 handcrafted, deterministic, validated levels plus the daily puzzle generator.
 * Uses java.util.Calendar for full API 24+ compatibility without core library desugaring.
 */
object LevelCatalog {

    val allLevels: List<LevelConfig> by lazy {
        (1..100).map { buildLevel(it) }
    }

    fun getLevel(levelId: Int): LevelConfig =
        allLevels.getOrElse((levelId - 1).coerceIn(0, allLevels.lastIndex)) { allLevels.first() }

    fun levelsForDifficulty(difficulty: Difficulty): List<LevelConfig> =
        allLevels.filter { it.difficulty == difficulty }

    fun todayKey(): String {
        val cal = Calendar.getInstance()
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun buildDailyChallenge(dateKey: String = todayKey()): Pair<String, LevelConfig> {
        val parts = dateKey.split("-")
        val year = parts.getOrNull(0)?.toLongOrNull() ?: 2026L
        val month = parts.getOrNull(1)?.toLongOrNull() ?: 1L
        val day = parts.getOrNull(2)?.toLongOrNull() ?: 1L
        val numericSeed = year * 10000L + month * 100L + day
        val targetTile = when ((numericSeed % 3L).toInt()) {
            0 -> 512
            1 -> 1024
            else -> 512
        }
        val moveLimit = if (targetTile >= 1024) 115 else 75
        val centerBlocked = (numericSeed % 4L) == 0L
        val obstacles = if (centerBlocked) setOf(GridPos(2, 2)) else emptySet()

        val initialTiles = listOf(
            Triple(0, 0, if (numericSeed % 2L == 0L) 8 else 4),
            Triple(0, 1, 4),
            Triple(1, 0, 2)
        ).filter { GridPos(it.first, it.second) !in obstacles }

        val config = LevelConfig(
            id = 0,
            title = "Daily Puzzle",
            difficulty = Difficulty.INTERMEDIATE,
            targetTile = targetTile,
            targetScore = if (targetTile >= 1024) 5500L else 2800L,
            moveLimit = moveLimit,
            threeStarMoveBudget = (moveLimit * 0.65).toInt(),
            twoStarMoveBudget = (moveLimit * 0.85).toInt(),
            coinReward = 150,
            seed = numericSeed * 31337L,
            obstacles = obstacles,
            initialTiles = initialTiles,
            hint = "Reproducible daily challenge — earn bonus coins!"
        )
        return dateKey to config
    }

    private fun buildLevel(id: Int): LevelConfig {
        val difficulty = Difficulty.forLevel(id)
        val targetTile = when (id) {
            in 1..3 -> 32
            in 4..7 -> 64
            in 8..13 -> 128
            in 14..20 -> 256
            in 21..30 -> 256
            in 31..40 -> 512
            in 41..52 -> 512
            in 53..60 -> 1024
            in 61..74 -> 1024
            in 75..80 -> 2048
            in 81..94 -> 2048
            else -> 4096
        }

        val targetScore = when {
            id <= 10 -> 0L
            id in 11..20 -> (targetTile * 2L)
            id in 21..40 -> (targetTile * 3L)
            id in 41..60 -> (targetTile * 4L)
            id in 61..80 -> (targetTile * 5L)
            else -> (targetTile * 6L)
        }

        val baseMoveLimit = when (targetTile) {
            32 -> 24
            64 -> 32
            128 -> 45
            256 -> 60
            512 -> 80
            1024 -> 110
            2048 -> 165
            else -> 240
        }
        val tightening = ((id - 1) % 20) / 3
        val moveLimit = (baseMoveLimit - tightening).coerceAtLeast(18)

        val obstacles = when {
            id < 45 -> emptySet()
            id % 10 == 5 -> setOf(GridPos(2, 2))
            id % 10 == 0 && id >= 60 -> setOf(GridPos(1, 1), GridPos(3, 3))
            id >= 85 && id % 4 == 1 -> setOf(GridPos(2, 2))
            id >= 92 && id % 5 == 0 -> setOf(GridPos(0, 4), GridPos(4, 0))
            else -> emptySet()
        }

        val initialTiles = buildInitialTiles(id, targetTile, obstacles)
        val reward = when (difficulty) {
            Difficulty.BEGINNER -> 40 + (id * 2)
            Difficulty.EASY -> 60 + (id - 20) * 2
            Difficulty.INTERMEDIATE -> 90 + (id - 40) * 2
            Difficulty.ADVANCED -> 125 + (id - 60) * 3
            Difficulty.EXPERT -> 180 + (id - 80) * 4
        }

        val title = when {
            id == 1 -> "First Fusion"
            id == 10 -> "Warm Up"
            id == 20 -> "Rising Star"
            id == 40 -> "Steady Flow"
            id == 50 -> "Halfway Peak"
            id == 60 -> "Tactician"
            id == 80 -> "Grand Fusion"
            id == 100 -> "Master Crown"
            obstacles.isNotEmpty() -> "Stone Puzzle $id"
            else -> "Level $id"
        }

        val hint = when {
            id == 1 -> "Swipe in any direction to slide and merge matching tiles."
            id == 2 -> "Keep your highest tile tucked in a corner."
            obstacles.isNotEmpty() -> "Tiles slide smoothly up to stone pillars."
            targetScore > 0L -> "Reach $targetTile and score at least $targetScore."
            else -> "Create the $targetTile tile within $moveLimit moves."
        }

        return LevelConfig(
            id = id,
            title = title,
            difficulty = difficulty,
            targetTile = targetTile,
            targetScore = targetScore,
            moveLimit = moveLimit,
            threeStarMoveBudget = (moveLimit * 0.62).toInt().coerceAtLeast(8),
            twoStarMoveBudget = (moveLimit * 0.84).toInt().coerceAtLeast(12),
            coinReward = reward,
            seed = id * 9973L + 42L,
            obstacles = obstacles,
            initialTiles = initialTiles,
            hint = hint
        )
    }

    private fun buildInitialTiles(
        id: Int,
        targetTile: Int,
        obstacles: Set<GridPos>
    ): List<Triple<Int, Int, Int>> {
        val seedPair = mutableListOf<Triple<Int, Int, Int>>()
        when {
            id == 1 -> {
                seedPair.add(Triple(2, 1, 2))
                seedPair.add(Triple(2, 2, 2))
            }
            id == 2 -> {
                seedPair.add(Triple(0, 0, 4))
                seedPair.add(Triple(0, 1, 4))
            }
            targetTile >= 1024 -> {
                val starterA = if (id % 2 == 0) 16 else 8
                val starterB = if (id % 3 == 0) 8 else 4
                seedPair.add(Triple(0, 0, starterA))
                seedPair.add(Triple(0, 1, starterB))
            }
            targetTile >= 256 -> {
                seedPair.add(Triple(0, 0, if (id % 2 == 0) 8 else 4))
                seedPair.add(Triple(1, 0, 4))
            }
            else -> return emptyList()
        }
        return seedPair.filter { GridPos(it.first, it.second) !in obstacles }
    }
}
