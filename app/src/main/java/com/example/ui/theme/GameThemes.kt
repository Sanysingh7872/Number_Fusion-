package com.example.ui.theme

import androidx.compose.ui.graphics.Color

data class TileStyle(
    val bgTop: Color,
    val bgBottom: Color,
    val bevel: Color,
    val textColor: Color
)

data class GameThemeSpec(
    val id: String,
    val name: String,
    val subtitle: String,
    val isDark: Boolean,
    val unlockCost: Int,
    val background: Color,
    val backgroundSecondary: Color,
    val cardSurface: Color,
    val boardOuter: Color,
    val boardBorder: Color,
    val emptyCell: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accentPrimary: Color,
    val accentSecondary: Color,
    val accentGold: Color,
    val tilePalette: Map<Int, TileStyle>,
    val previewSwatches: List<Color>
) {
    fun tileStyleFor(value: Int): TileStyle {
        tilePalette[value]?.let { return it }
        // Fallback for 8192+ ultra-high tiles
        return TileStyle(
            bgTop = if (isDark) Color(0xFF9E56FF) else Color(0xFF4A336D),
            bgBottom = if (isDark) Color(0xFF5D21B8) else Color(0xFF2B1A45),
            bevel = if (isDark) Color(0xFF3E1280) else Color(0xFF1D1030),
            textColor = Color.White
        )
    }
}

private fun makeTile(top: Long, bottom: Long, bevel: Long, darkText: Boolean = false) = TileStyle(
    bgTop = Color(top),
    bgBottom = Color(bottom),
    bevel = Color(bevel),
    textColor = if (darkText) Color(0xFF292929) else Color.White
)

private val classicCreamTiles = mapOf(
    2 to makeTile(0xFFF68F6F, 0xFFE86A50, 0xFFBC4B37),
    4 to makeTile(0xFFF9C88F, 0xFFF29F5B, 0xFFC97837),
    8 to makeTile(0xFFFADE62, 0xFFF2BE29, 0xFFC99614, darkText = true),
    16 to makeTile(0xFFFB7B86, 0xFFEA4C61, 0xFFB83044),
    32 to makeTile(0xFFE772D6, 0xFFC442B4, 0xFF96258A),
    64 to makeTile(0xFF9E7DF5, 0xFF724DE0, 0xFF502EB0),
    128 to makeTile(0xFF69C6EE, 0xFF339DD1, 0xFF1E719B),
    256 to makeTile(0xFF6FD6A7, 0xFF39B07F, 0xFF218059),
    512 to makeTile(0xFFFFA552, 0xFFE6761E, 0xFFB3530C),
    1024 to makeTile(0xFFFFC93C, 0xFFE89B10, 0xFFB37000, darkText = true),
    2048 to makeTile(0xFFFFD84D, 0xFFF29F05, 0xFFB86E00, darkText = true),
    4096 to makeTile(0xFF7D62F5, 0xFF472BB8, 0xFF2C1780)
)

private val oceanBlueTiles = mapOf(
    2 to makeTile(0xFFB5E6F5, 0xFF7CC7E3, 0xFF529AB5, darkText = true),
    4 to makeTile(0xFF78D0ED, 0xFF3FA8D1, 0xFF247A9E),
    8 to makeTile(0xFF56B7E8, 0xFF2682C7, 0xFF18588A),
    16 to makeTile(0xFF4CE0D2, 0xFF1FAF9F, 0xFF137D71),
    32 to makeTile(0xFF5694F7, 0xFF2B60C9, 0xFF1B3F8A),
    64 to makeTile(0xFF8387FA, 0xFF4E4ED4, 0xFF313194),
    128 to makeTile(0xFFFFBC6B, 0xFFEB892A, 0xFFB56212),
    256 to makeTile(0xFFFF8BA0, 0xFFE3526E, 0xFFA8334A),
    512 to makeTile(0xFF6CF2D5, 0xFF1FC4A3, 0xFF0E8C72, darkText = true),
    1024 to makeTile(0xFFFFD452, 0xFFED9E12, 0xFFB37100, darkText = true),
    2048 to makeTile(0xFF8CE7FF, 0xFF2EA9E6, 0xFF1572A1, darkText = true),
    4096 to makeTile(0xFFB888FF, 0xFF7B44E3, 0xFF5022A6)
)

private val sunsetOrangeTiles = mapOf(
    2 to makeTile(0xFFFFD099, 0xFFF7A65E, 0xFFC77938, darkText = true),
    4 to makeTile(0xFFFFAD73, 0xFFF07B43, 0xFFB85426),
    8 to makeTile(0xFFFF8A6B, 0xFFE85441, 0xFFB03425),
    16 to makeTile(0xFFFF6D8B, 0xFFE03E63, 0xFFA62241),
    32 to makeTile(0xFFD660B8, 0xFFA6348F, 0xFF781E66),
    64 to makeTile(0xFF9159C7, 0xFF613194, 0xFF401B69),
    128 to makeTile(0xFFFFC852, 0xFFF0961A, 0xFFBA6D08, darkText = true),
    256 to makeTile(0xFFFF984A, 0xFFE05E19, 0xFFA33E0A),
    512 to makeTile(0xFFE84F6B, 0xFFB52643, 0xFF801228),
    1024 to makeTile(0xFFFFDB58, 0xFFF5A900, 0xFFBA7800, darkText = true),
    2048 to makeTile(0xFFFFAE42, 0xFFEB6B09, 0xFFB04900),
    4096 to makeTile(0xFFC24CF5, 0xFF821EC4, 0xFF530B85)
)

private val midnightDarkTiles = mapOf(
    2 to makeTile(0xFF5C6C8F, 0xFF3E4B69, 0xFF283147),
    4 to makeTile(0xFF6778B5, 0xFF48558F, 0xFF2F3963),
    8 to makeTile(0xFF5CA6E6, 0xFF3276BA, 0xFF1E4E80),
    16 to makeTile(0xFF44C7B3, 0xFF218F81, 0xFF125E55),
    32 to makeTile(0xFFA074F2, 0xFF6D42BF, 0xFF482787),
    64 to makeTile(0xFFEB6CA7, 0xFFBD3C7B, 0xFF872053),
    128 to makeTile(0xFFFFA552, 0xFFD9721A, 0xFF9C4D09),
    256 to makeTile(0xFFFFD14D, 0xFFD99A14, 0xFF9E6B00, darkText = true),
    512 to makeTile(0xFF72E08A, 0xFF32A852, 0xFF1E7034, darkText = true),
    1024 to makeTile(0xFF67DDFC, 0xFF2196C4, 0xFF106385, darkText = true),
    2048 to makeTile(0xFFFFE066, 0xFFF2A40C, 0xFFAD6F00, darkText = true),
    4096 to makeTile(0xFFDC73FF, 0xFF9A30CC, 0xFF65168C)
)

private val forestGreenTiles = mapOf(
    2 to makeTile(0xFFBBE0BA, 0xFF89BF88, 0xFF60945F, darkText = true),
    4 to makeTile(0xFF95D18F, 0xFF61A65D, 0xFF40783D),
    8 to makeTile(0xFF61B88E, 0xFF348C63, 0xFF1E5E40),
    16 to makeTile(0xFF53C2BA, 0xFF27918B, 0xFF16615D),
    32 to makeTile(0xFFD6BA6B, 0xFFB08E3A, 0xFF806420, darkText = true),
    64 to makeTile(0xFFF09D65, 0xFFCC723B, 0xFF994E22),
    128 to makeTile(0xFFE0736E, 0xFFB84441, 0xFF852826),
    256 to makeTile(0xFF93BA54, 0xFF638A2A, 0xFF425E18),
    512 to makeTile(0xFF6FD49E, 0xFF359E69, 0xFF1E6B44),
    1024 to makeTile(0xFFFFC852, 0xFFDE9518, 0xFFA36808, darkText = true),
    2048 to makeTile(0xFFE8DA54, 0xFFB8A21A, 0xFF827008, darkText = true),
    4096 to makeTile(0xFF83B8FA, 0xFF4478D1, 0xFF284F94)
)

private val lavenderDreamTiles = mapOf(
    2 to makeTile(0xFFD8C9FA, 0xFFB199E8, 0xFF876EC2, darkText = true),
    4 to makeTile(0xFFF2C2E3, 0xFFDC91C5, 0xFFB06398, darkText = true),
    8 to makeTile(0xFFB39EF5, 0xFF8468DE, 0xFF5C42B0),
    16 to makeTile(0xFFEC8CE6, 0xFFC75BC2, 0xFF943690),
    32 to makeTile(0xFF959DF5, 0xFF616BD9, 0xFF3E47A3),
    64 to makeTile(0xFF7FD1F5, 0xFF46A3D4, 0xFF29739C),
    128 to makeTile(0xFFFF9FB8, 0xFFE36889, 0xFFB04160),
    256 to makeTile(0xFF9BE6CC, 0xFF55BA9A, 0xFF30876C, darkText = true),
    512 to makeTile(0xFFFFC387, 0xFFF09148, 0xFFBD6524),
    1024 to makeTile(0xFFFFD866, 0xFFEDAA1C, 0xFFB57C08, darkText = true),
    2048 to makeTile(0xFFBA75FA, 0xFF813AD6, 0xFF541C9C),
    4096 to makeTile(0xFFFF75D6, 0xFFD433A6, 0xFF961872)
)

private val neonFusionTiles = mapOf(
    2 to makeTile(0xFF3CF2FF, 0xFF00B8D4, 0xFF007A8F, darkText = true),
    4 to makeTile(0xFF6DFF9C, 0xFF00CC5A, 0xFF00873B, darkText = true),
    8 to makeTile(0xFFFFEE58, 0xFFFFB300, 0xFFC48100, darkText = true),
    16 to makeTile(0xFFFF80AB, 0xFFF50057, 0xFFB0003E),
    32 to makeTile(0xFFEA80FC, 0xFFAA00FF, 0xFF7200AB),
    64 to makeTile(0xFF82B1FF, 0xFF2962FF, 0xFF143CB0),
    128 to makeTile(0xFFFF9E80, 0xFFFF3D00, 0xFFB82A00),
    256 to makeTile(0xFF84FFFF, 0xFF00E5FF, 0xFF0099AB, darkText = true),
    512 to makeTile(0xFFCCFF90, 0xFF76FF03, 0xFF4BA800, darkText = true),
    1024 to makeTile(0xFFFFD740, 0xFFFFAB00, 0xFFB87800, darkText = true),
    2048 to makeTile(0xFFFF4081, 0xFFC51162, 0xFF82073F),
    4096 to makeTile(0xFFB388FF, 0xFF651FFF, 0xFF3E08B0)
)

private val minimalWhiteTiles = mapOf(
    2 to makeTile(0xFFECEFF4, 0xFFD8DEE9, 0xFFB9C2D1, darkText = true),
    4 to makeTile(0xFFE0E7FF, 0xFFC7D2FE, 0xFF9EAEEB, darkText = true),
    8 to makeTile(0xFFBFDBFE, 0xFF93C5FD, 0xFF639BE0, darkText = true),
    16 to makeTile(0xFF99F6E4, 0xFF5EEAD4, 0xFF32B8A4, darkText = true),
    32 to makeTile(0xFFBBF7D0, 0xFF86EFAC, 0xFF4EC279, darkText = true),
    64 to makeTile(0xFFFEF08A, 0xFFFDE047, 0xFFD4B51E, darkText = true),
    128 to makeTile(0xFFFED7AA, 0xFFFDBA74, 0xFFD68D45, darkText = true),
    256 to makeTile(0xFFFECACA, 0xFFFCA5A5, 0xFFD47474, darkText = true),
    512 to makeTile(0xFFE9D5FF, 0xFFD8B4FE, 0xFFAC81DB, darkText = true),
    1024 to makeTile(0xFF334155, 0xFF1E293B, 0xFF0F172A),
    2048 to makeTile(0xFF111827, 0xFF030712, 0xFF000000),
    4096 to makeTile(0xFF4F46E5, 0xFF3730A3, 0xFF1E1B4B)
)

object GameThemes {
    val classicCream = GameThemeSpec(
        id = "classic_cream",
        name = "Classic Cream",
        subtitle = "Warm pastel comfort",
        isDark = false,
        unlockCost = 0,
        background = CreamBackground,
        backgroundSecondary = Color(0xFFF1E9DA),
        cardSurface = Color(0xFFFFFCF7),
        boardOuter = BeigeSurface,
        boardBorder = Color(0xFFD6C7AE),
        emptyCell = BeigeEmptyCell,
        textPrimary = InkDark,
        textSecondary = InkMuted,
        accentPrimary = CoralPrimary,
        accentSecondary = LavenderAccent,
        accentGold = SunnyYellow,
        tilePalette = classicCreamTiles,
        previewSwatches = listOf(Color(0xFFF68F6F), Color(0xFFF9C88F), Color(0xFFFADE62), Color(0xFFFB7B86))
    )

    val oceanBlue = GameThemeSpec(
        id = "ocean_blue",
        name = "Ocean Blue",
        subtitle = "Crisp coastal breeze",
        isDark = false,
        unlockCost = 0,
        background = Color(0xFFEEF7FC),
        backgroundSecondary = Color(0xFFD9EEF9),
        cardSurface = Color(0xFFF8FCFF),
        boardOuter = Color(0xFFC2E0F2),
        boardBorder = Color(0xFF9AC5E0),
        emptyCell = Color(0xFFAAD0E8),
        textPrimary = Color(0xFF173247),
        textSecondary = Color(0xFF4A6B82),
        accentPrimary = Color(0xFF2682C7),
        accentSecondary = Color(0xFF1FAF9F),
        accentGold = Color(0xFFFFC845),
        tilePalette = oceanBlueTiles,
        previewSwatches = listOf(Color(0xFF7CC7E3), Color(0xFF3FA8D1), Color(0xFF1FAF9F), Color(0xFF2B60C9))
    )

    val sunsetOrange = GameThemeSpec(
        id = "sunset_orange",
        name = "Sunset Orange",
        subtitle = "Golden hour warmth",
        isDark = false,
        unlockCost = 200,
        background = Color(0xFFFFF3EB),
        backgroundSecondary = Color(0xFFFBE1D0),
        cardSurface = Color(0xFFFFFAF6),
        boardOuter = Color(0xFFF2CCB3),
        boardBorder = Color(0xFFDEAE8E),
        emptyCell = Color(0xFFE5B89A),
        textPrimary = Color(0xFF3D2119),
        textSecondary = Color(0xFF7A5246),
        accentPrimary = Color(0xFFE85441),
        accentSecondary = Color(0xFFF07B43),
        accentGold = Color(0xFFFFC852),
        tilePalette = sunsetOrangeTiles,
        previewSwatches = listOf(Color(0xFFF7A65E), Color(0xFFF07B43), Color(0xFFE85441), Color(0xFFA6348F))
    )

    val midnightDark = GameThemeSpec(
        id = "midnight_dark",
        name = "Midnight Dark",
        subtitle = "Easy on the eyes at night",
        isDark = true,
        unlockCost = 300,
        background = Color(0xFF17182B),
        backgroundSecondary = Color(0xFF20223A),
        cardSurface = Color(0xFF252842),
        boardOuter = Color(0xFF1E2138),
        boardBorder = Color(0xFF383C5E),
        emptyCell = Color(0xFF2D314F),
        textPrimary = Color(0xFFF2F3FA),
        textSecondary = Color(0xFFA8AEC9),
        accentPrimary = Color(0xFF8B6CFF),
        accentSecondary = Color(0xFF44C7B3),
        accentGold = Color(0xFFFFD14D),
        tilePalette = midnightDarkTiles,
        previewSwatches = listOf(Color(0xFF3E4B69), Color(0xFF3276BA), Color(0xFF6D42BF), Color(0xFFBD3C7B))
    )

    val forestGreen = GameThemeSpec(
        id = "forest_green",
        name = "Forest Green",
        subtitle = "Calm woodland sanctuary",
        isDark = false,
        unlockCost = 250,
        background = Color(0xFFF1F7F1),
        backgroundSecondary = Color(0xFFDCEBDB),
        cardSurface = Color(0xFFFAFDF9),
        boardOuter = Color(0xFFC5DAC4),
        boardBorder = Color(0xFFA3C2A2),
        emptyCell = Color(0xFFB3CCB2),
        textPrimary = Color(0xFF1E3321),
        textSecondary = Color(0xFF4E6B52),
        accentPrimary = Color(0xFF348C63),
        accentSecondary = Color(0xFF61A65D),
        accentGold = Color(0xFFDE9518),
        tilePalette = forestGreenTiles,
        previewSwatches = listOf(Color(0xFF89BF88), Color(0xFF61A65D), Color(0xFF348C63), Color(0xFFB08E3A))
    )

    val lavenderDream = GameThemeSpec(
        id = "lavender_dream",
        name = "Lavender Dream",
        subtitle = "Soft dreamy twilight",
        isDark = false,
        unlockCost = 350,
        background = Color(0xFFF6F1FC),
        backgroundSecondary = Color(0xFFE7DCF7),
        cardSurface = Color(0xFFFCF9FF),
        boardOuter = Color(0xFFD8C9ED),
        boardBorder = Color(0xFFBDA8DB),
        emptyCell = Color(0xFFCBB8E3),
        textPrimary = Color(0xFF2D2142),
        textSecondary = Color(0xFF675882),
        accentPrimary = Color(0xFF8468DE),
        accentSecondary = Color(0xFFDC91C5),
        accentGold = Color(0xFFEDAA1C),
        tilePalette = lavenderDreamTiles,
        previewSwatches = listOf(Color(0xFFB199E8), Color(0xFFDC91C5), Color(0xFF8468DE), Color(0xFF46A3D4))
    )

    val neonFusion = GameThemeSpec(
        id = "neon_fusion",
        name = "Neon Fusion",
        subtitle = "Electric arcade glow",
        isDark = true,
        unlockCost = 500,
        background = Color(0xFF0E0B1E),
        backgroundSecondary = Color(0xFF171230),
        cardSurface = Color(0xFF1C1638),
        boardOuter = Color(0xFF141029),
        boardBorder = Color(0xFF3C2D75),
        emptyCell = Color(0xFF241C47),
        textPrimary = Color(0xFFF5F2FF),
        textSecondary = Color(0xFFA9A0CF),
        accentPrimary = Color(0xFFFF4081),
        accentSecondary = Color(0xFF00E5FF),
        accentGold = Color(0xFFFFD740),
        tilePalette = neonFusionTiles,
        previewSwatches = listOf(Color(0xFF00B8D4), Color(0xFF00CC5A), Color(0xFFF50057), Color(0xFFAA00FF))
    )

    val minimalWhite = GameThemeSpec(
        id = "minimal_white",
        name = "Minimal White",
        subtitle = "Ultra-clean studio focus",
        isDark = false,
        unlockCost = 400,
        background = Color(0xFFF9FAFB),
        backgroundSecondary = Color(0xFFF1F5F9),
        cardSurface = Color(0xFFFFFFFF),
        boardOuter = Color(0xFFE2E8F0),
        boardBorder = Color(0xFFCBD5E1),
        emptyCell = Color(0xFFCBD5E1),
        textPrimary = Color(0xFF0F172A),
        textSecondary = Color(0xFF64748B),
        accentPrimary = Color(0xFF334155),
        accentSecondary = Color(0xFF4F46E5),
        accentGold = Color(0xFFF59E0B),
        tilePalette = minimalWhiteTiles,
        previewSwatches = listOf(Color(0xFFD8DEE9), Color(0xFF93C5FD), Color(0xFF5EEAD4), Color(0xFF1E293B))
    )

    val all: List<GameThemeSpec> = listOf(
        classicCream,
        oceanBlue,
        sunsetOrange,
        midnightDark,
        forestGreen,
        lavenderDream,
        neonFusion,
        minimalWhite
    )

    fun byId(id: String): GameThemeSpec = all.firstOrNull { it.id == id } ?: classicCream
}
