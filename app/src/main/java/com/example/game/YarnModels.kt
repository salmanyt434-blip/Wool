package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.YarnBlack
import com.example.ui.theme.YarnBlackDark
import com.example.ui.theme.YarnBlackLight
import com.example.ui.theme.YarnBlue
import com.example.ui.theme.YarnBlueDark
import com.example.ui.theme.YarnBlueLight
import com.example.ui.theme.YarnBrown
import com.example.ui.theme.YarnBrownDark
import com.example.ui.theme.YarnBrownLight
import com.example.ui.theme.YarnCoral
import com.example.ui.theme.YarnCoralDark
import com.example.ui.theme.YarnCoralLight
import com.example.ui.theme.YarnCream
import com.example.ui.theme.YarnCreamDark
import com.example.ui.theme.YarnCreamLight
import com.example.ui.theme.YarnGreen
import com.example.ui.theme.YarnGreenDark
import com.example.ui.theme.YarnGreenLight
import com.example.ui.theme.YarnOrange
import com.example.ui.theme.YarnOrangeDark
import com.example.ui.theme.YarnOrangeLight
import com.example.ui.theme.YarnPeach
import com.example.ui.theme.YarnPeachDark
import com.example.ui.theme.YarnPeachLight
import com.example.ui.theme.YarnPink
import com.example.ui.theme.YarnPinkDark
import com.example.ui.theme.YarnPinkLight
import com.example.ui.theme.YarnPurple
import com.example.ui.theme.YarnPurpleDark
import com.example.ui.theme.YarnPurpleLight
import com.example.ui.theme.YarnRed
import com.example.ui.theme.YarnRedDark
import com.example.ui.theme.YarnRedLight
import com.example.ui.theme.YarnTeal
import com.example.ui.theme.YarnTealDark
import com.example.ui.theme.YarnTealLight
import com.example.ui.theme.YarnYellow
import com.example.ui.theme.YarnYellowDark
import com.example.ui.theme.YarnYellowLight

enum class YarnColor(
    val base: Color,
    val dark: Color,
    val light: Color,
    val label: String,
) {
    BLUE(YarnBlue, YarnBlueDark, YarnBlueLight, "Sky Blue"),
    ORANGE(YarnOrange, YarnOrangeDark, YarnOrangeLight, "Tangerine"),
    YELLOW(YarnYellow, YarnYellowDark, YarnYellowLight, "Sunshine"),
    RED(YarnRed, YarnRedDark, YarnRedLight, "Berry Red"),
    BLACK(YarnBlack, YarnBlackDark, YarnBlackLight, "Charcoal"),
    GREEN(YarnGreen, YarnGreenDark, YarnGreenLight, "Meadow"),
    CREAM(YarnCream, YarnCreamDark, YarnCreamLight, "Cream Wool"),
    PINK(YarnPink, YarnPinkDark, YarnPinkLight, "Blossom"),
    PEACH(YarnPeach, YarnPeachDark, YarnPeachLight, "Apricot"),
    PURPLE(YarnPurple, YarnPurpleDark, YarnPurpleLight, "Lavender"),
    BROWN(YarnBrown, YarnBrownDark, YarnBrownLight, "Chestnut"),
    TEAL(YarnTeal, YarnTealDark, YarnTealLight, "Ocean Teal"),
    CORAL(YarnCoral, YarnCoralDark, YarnCoralLight, "Reef Coral"),
}

enum class LevelCategory(val title: String) {
    ALL("All Styles"),
    OCEAN_REEF("Ocean Reef"),
    HOME_RIDES("Home & Rides"),
    FOOD_TREATS("Fruits & Treats"),
    ANIMALS("Cute Animals"),
    ART_SPACE("Art & Space"),
}

enum class BoardThemeStyle {
    WARM_STUDIO,
    OCEAN_REEF,
}

enum class TrayShape {
    GRID_COLUMNS,
    PENTAGON_REEF,
    STAR_REEF,
    SHIP_ANCHOR,
    FISH_REEF,
    PETAL_CIRCLES,
}

data class KnitCell(
    val row: Int,
    val col: Int,
    val color: YarnColor,
    val isUnraveled: Boolean = false,
)

data class SpoolItem(
    val id: Int,
    val color: YarnColor,
    val totalStitches: Int,
    val remainingStitches: Int,
    val columnIndex: Int,
    val depthIndex: Int,
) {
    val displayNumber: Int get() = remainingStitches * UNITS_PER_STITCH
    val fillFraction: Float
        get() = if (totalStitches <= 0) 0f else remainingStitches.toFloat() / totalStitches.toFloat()

    companion object {
        const val UNITS_PER_STITCH = 10
    }
}

data class ActiveSlot(
    val index: Int,
    val spool: SpoolItem? = null,
    val isExtraSlot: Boolean = false,
    val isUnlocked: Boolean = true,
    val isRolling: Boolean = false,
)

data class FlyingStrand(
    val id: Long,
    val fromRow: Int,
    val fromCol: Int,
    val toSlotIndex: Int,
    val color: YarnColor,
    val createdAtMs: Long,
)

data class CalloutBadge(
    val id: Long,
    val text: String,
    val color: YarnColor,
    val createdAtMs: Long,
)

data class KnitLevelDefinition(
    val levelNumber: Int,
    val title: String,
    val subtitle: String,
    val category: LevelCategory,
    val badgeColor: YarnColor,
    val patternRows: List<String>,
    val palette: Map<Char, YarnColor>,
    val themeStyle: BoardThemeStyle = BoardThemeStyle.WARM_STUDIO,
    val trayShape: TrayShape = TrayShape.GRID_COLUMNS,
) {
    val rows: Int get() = patternRows.size
    val cols: Int get() = patternRows.firstOrNull()?.length ?: 0
}

