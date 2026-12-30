package com.example.engine

/**
 * Compact, reflection-free, corruption-safe serializer for 5x5 board state.
 * Validated on restore so corrupted local storage never crashes the app.
 */
object BoardSerializer {

    fun serializeGrid(grid: List<List<Int>>): String =
        grid.joinToString(";") { row -> row.joinToString(",") }

    fun deserializeGrid(raw: String?): List<List<Int>>? {
        if (raw.isNullOrBlank()) return null
        return runCatching {
            val rows = raw.split(";")
            if (rows.size != BOARD_SIZE) return null
            rows.map { rowStr ->
                val cols = rowStr.split(",")
                if (cols.size != BOARD_SIZE) return null
                cols.map { token ->
                    val value = token.toInt()
                    if (!GameEngine.isValidTileValue(value)) return null
                    value
                }
            }
        }.getOrNull()
    }

    fun serializeFrozen(frozen: List<List<Int>>): String =
        frozen.joinToString(";") { row -> row.joinToString(",") }

    fun deserializeFrozen(raw: String?): List<List<Int>> {
        if (raw.isNullOrBlank()) return List(BOARD_SIZE) { List(BOARD_SIZE) { 0 } }
        return runCatching {
            val rows = raw.split(";")
            if (rows.size != BOARD_SIZE) return List(BOARD_SIZE) { List(BOARD_SIZE) { 0 } }
            rows.map { rowStr ->
                val cols = rowStr.split(",")
                if (cols.size != BOARD_SIZE) return List(BOARD_SIZE) { List(BOARD_SIZE) { 0 } }
                cols.map { it.toInt().coerceIn(0, 10) }
            }
        }.getOrDefault(List(BOARD_SIZE) { List(BOARD_SIZE) { 0 } })
    }

    fun serializeObstacles(obstacles: Set<GridPos>): String =
        obstacles.joinToString(";") { "${it.row},${it.col}" }

    fun deserializeObstacles(raw: String?): Set<GridPos> {
        if (raw.isNullOrBlank()) return emptySet()
        return runCatching {
            raw.split(";").mapNotNull { pair ->
                val parts = pair.split(",")
                if (parts.size != 2) return@mapNotNull null
                val r = parts[0].toInt()
                val c = parts[1].toInt()
                if (r in 0 until BOARD_SIZE && c in 0 until BOARD_SIZE) GridPos(r, c) else null
            }.toSet()
        }.getOrDefault(emptySet())
    }

    fun isValidState(grid: List<List<Int>>, obstacles: Set<GridPos>): Boolean {
        if (grid.size != BOARD_SIZE) return false
        for (r in 0 until BOARD_SIZE) {
            if (grid[r].size != BOARD_SIZE) return false
            for (c in 0 until BOARD_SIZE) {
                val value = grid[r][c]
                if (!GameEngine.isValidTileValue(value)) return false
                if (GridPos(r, c) in obstacles && value != 0) return false
            }
        }
        return true
    }
}
