package com.example

import com.example.game.LevelCatalog
import com.example.game.PuzzleGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun allLevelsHaveConsistentStitchConservationAndImmediateRollingStart() {
        assertEquals(21, LevelCatalog.levels.size)
        for (level in LevelCatalog.levels) {
            assertTrue(
                "Level ${level.levelNumber} rows must have uniform width",
                level.patternRows.all { it.length == level.cols },
            )
            val board = PuzzleGenerator.generate(level)
            val totalSpoolStitches = board.columns.flatten().sumOf { it.totalStitches }
            assertEquals(
                "Level ${level.levelNumber} (${level.title}) must conserve all stitches",
                board.totalStitches,
                totalSpoolStitches,
            )
            assertTrue(
                "Level ${level.levelNumber} must have non-empty spool columns",
                board.columns.any { it.isNotEmpty() },
            )
            val cellMap = board.cells.associateBy { it.row * board.cols + it.col }
            val exposedColors = board.cells.filter { cell ->
                val r = cell.row
                val c = cell.col
                r == board.rows - 1 ||
                    (r + 1 < board.rows && cellMap[(r + 1) * board.cols + c] == null) ||
                    (r - 1 >= 0 && cellMap[(r - 1) * board.cols + c] == null) ||
                    (c - 1 >= 0 && cellMap[r * board.cols + (c - 1)] == null) ||
                    (c + 1 < board.cols && cellMap[r * board.cols + (c + 1)] == null)
            }.map { it.color }.toSet()
            val frontSpoolColors = board.columns.mapNotNull { it.firstOrNull()?.color }
            assertTrue(
                "Level ${level.levelNumber} front row should allow immediate rolling",
                frontSpoolColors.any { it in exposedColors },
            )
        }
    }
}
