package com.example.data

import android.content.Context
import androidx.room.Room
import com.example.audio.SoundEngine
import com.example.monetization.AdManager
import com.example.monetization.UnconfiguredAdManager

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: AppDatabase = Room.databaseBuilder(
        appContext,
        AppDatabase::class.java,
        "number_fusion.db"
    ).fallbackToDestructiveMigration(true)
        .build()

    val gameRepository: GameRepository = GameRepository(database.gameDao())
    val prefsRepository: UserPreferencesRepository = UserPreferencesRepository(appContext)
    val soundEngine: SoundEngine = SoundEngine()
    val adManager: AdManager = UnconfiguredAdManager()
}
