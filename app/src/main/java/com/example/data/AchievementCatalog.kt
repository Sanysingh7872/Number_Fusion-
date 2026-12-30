package com.example.data

enum class AchievementMetric {
    TOTAL_MERGES,
    HIGHEST_TILE,
    LEVELS_COMPLETED,
    GAMES_PLAYED,
    BEST_SCORE,
    DAILY_COMPLETED
}

data class AchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val metric: AchievementMetric,
    val target: Long,
    val coinReward: Int
)

object AchievementCatalog {
    val all: List<AchievementDef> = listOf(
        AchievementDef(
            id = "first_merge",
            title = "First Merge",
            description = "Combine your first matching tiles",
            metric = AchievementMetric.TOTAL_MERGES,
            target = 1L,
            coinReward = 25
        ),
        AchievementDef(
            id = "tile_128",
            title = "Reach 128",
            description = "Create a 128 tile in any mode",
            metric = AchievementMetric.HIGHEST_TILE,
            target = 128L,
            coinReward = 50
        ),
        AchievementDef(
            id = "tile_512",
            title = "Reach 512",
            description = "Create a 512 tile in any mode",
            metric = AchievementMetric.HIGHEST_TILE,
            target = 512L,
            coinReward = 100
        ),
        AchievementDef(
            id = "tile_1024",
            title = "Reach 1024",
            description = "Create a 1024 tile in any mode",
            metric = AchievementMetric.HIGHEST_TILE,
            target = 1024L,
            coinReward = 175
        ),
        AchievementDef(
            id = "tile_2048",
            title = "Reach 2048",
            description = "Create the iconic 2048 tile",
            metric = AchievementMetric.HIGHEST_TILE,
            target = 2048L,
            coinReward = 300
        ),
        AchievementDef(
            id = "levels_10",
            title = "Complete 10 Levels",
            description = "Clear 10 handcrafted levels",
            metric = AchievementMetric.LEVELS_COMPLETED,
            target = 10L,
            coinReward = 100
        ),
        AchievementDef(
            id = "levels_50",
            title = "Complete 50 Levels",
            description = "Reach halfway through the journey",
            metric = AchievementMetric.LEVELS_COMPLETED,
            target = 50L,
            coinReward = 250
        ),
        AchievementDef(
            id = "levels_100",
            title = "Complete 100 Levels",
            description = "Master every single level",
            metric = AchievementMetric.LEVELS_COMPLETED,
            target = 100L,
            coinReward = 600
        ),
        AchievementDef(
            id = "games_100",
            title = "Dedicated Player",
            description = "Play 100 games across any mode",
            metric = AchievementMetric.GAMES_PLAYED,
            target = 100L,
            coinReward = 250
        ),
        AchievementDef(
            id = "score_100k",
            title = "Grand Scorer",
            description = "Earn 100,000 points in one game",
            metric = AchievementMetric.BEST_SCORE,
            target = 100_000L,
            coinReward = 400
        ),
        AchievementDef(
            id = "daily_first",
            title = "Daily Challenger",
            description = "Complete your first Daily Challenge",
            metric = AchievementMetric.DAILY_COMPLETED,
            target = 1L,
            coinReward = 100
        )
    )
}
