package com.example.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "level_progress")
data class LevelProgressEntity(
    @PrimaryKey val levelId: Int,
    val completed: Boolean = false,
    val stars: Int = 0,
    val bestScore: Long = 0L,
    val bestMoves: Int = Int.MAX_VALUE
)

@Entity(tableName = "saved_games")
data class SavedGameEntity(
    @PrimaryKey val slotKey: String,
    val modeName: String,
    val levelId: Int,
    val gridData: String,
    val frozenData: String,
    val obstaclesData: String,
    val score: Long,
    val moves: Int,
    val totalMerges: Int,
    val highestTile: Int,
    val doubleScoreLeft: Int,
    val dailyDateKey: String?,
    val elapsedSeconds: Long,
    val updatedAtMs: Long
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val id: String,
    val unlocked: Boolean,
    val unlockedAtMs: Long
)

@Dao
interface GameDao {
    @Query("SELECT * FROM level_progress ORDER BY levelId ASC")
    fun observeAllLevelProgress(): Flow<List<LevelProgressEntity>>

    @Query("SELECT * FROM level_progress WHERE levelId = :levelId LIMIT 1")
    suspend fun getLevelProgress(levelId: Int): LevelProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLevelProgress(entity: LevelProgressEntity)

    @Query("SELECT * FROM saved_games WHERE slotKey = :slotKey LIMIT 1")
    suspend fun getSavedGame(slotKey: String): SavedGameEntity?

    @Query("SELECT * FROM saved_games ORDER BY updatedAtMs DESC LIMIT 1")
    fun observeLatestSavedGame(): Flow<SavedGameEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSavedGame(entity: SavedGameEntity)

    @Query("DELETE FROM saved_games WHERE slotKey = :slotKey")
    suspend fun deleteSavedGame(slotKey: String)

    @Query("SELECT * FROM achievements")
    fun observeAchievements(): Flow<List<AchievementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAchievement(entity: AchievementEntity)

    @Query("DELETE FROM level_progress")
    suspend fun clearLevelProgress()

    @Query("DELETE FROM saved_games")
    suspend fun clearSavedGames()

    @Query("DELETE FROM achievements")
    suspend fun clearAchievements()
}

@Database(
    entities = [LevelProgressEntity::class, SavedGameEntity::class, AchievementEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao
}
