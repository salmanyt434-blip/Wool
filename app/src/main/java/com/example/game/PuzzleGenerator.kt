package com.example.game

import kotlin.random.Random

data class GeneratedBoard(
    val cells: List<KnitCell>,
    val rows: Int,
    val cols: Int,
    val columns: List<List<SpoolItem>>,
    val totalStitches: Int,
)

object PuzzleGenerator {
    private const val COLUMN_COUNT = 5

    fun generate(level: KnitLevelDefinition): GeneratedBoard {
        val rows = level.rows
        val cols = level.cols
        val grid = Array(rows) { r ->
            val rowStr = level.patternRows[r]
            Array<YarnColor?>(cols) { c ->
                val ch = rowStr[c]
                if (ch == '.') null else (level.palette[ch] ?: YarnColor.CREAM)
            }
        }

        val initialCells = buildList {
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    val color = grid[r][c] ?: continue
                    add(KnitCell(row = r, col = c, color = color, isUnraveled = false))
                }
            }
        }

        val simGrid = Array(rows) { r -> Array(cols) { c -> grid[r][c] } }
        val rng = Random(level.levelNumber * 7919 + 42)
        val orderedBatches = mutableListOf<Pair<YarnColor, Int>>()
        var remainingTotal = initialCells.size

        // Track colors initially exposed on the outer silhouette / bottom edge so Wave 0 starts rolling immediately
        val initialExposedColors = buildSet {
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    val color = grid[r][c] ?: continue
                    if (isCellExposedInArray(grid, rows, cols, r, c)) {
                        add(color)
                    }
                }
            }
        }

        while (remainingTotal > 0) {
            val exposedByColor = mutableMapOf<YarnColor, MutableList<Pair<Int, Int>>>()
            for (r in rows - 1 downTo 0) {
                for (c in 0 until cols) {
                    val color = simGrid[r][c] ?: continue
                    if (isCellExposedInArray(simGrid, rows, cols, r, c)) {
                        exposedByColor.getOrPut(color) { mutableListOf() }.add(r to c)
                    }
                }
            }

            if (exposedByColor.isEmpty()) break

            // For the very first 5 spools, prioritize colors exposed at the very start
            val candidateEntries = if (orderedBatches.size < COLUMN_COUNT) {
                val edgeReady = exposedByColor.entries.filter { it.key in initialExposedColors }
                edgeReady.ifEmpty { exposedByColor.entries.toList() }
            } else {
                exposedByColor.entries.toList()
            }

            val chosenEntry = candidateEntries
                .sortedByDescending { it.value.size }
                .take(2)
                .random(rng)
            val color = chosenEntry.key

            val batchLimit = rng.nextInt(14, 28)
            var peeled = 0
            while (peeled < batchLimit) {
                val newlyExposed = mutableListOf<Pair<Int, Int>>()
                for (r in rows - 1 downTo 0) {
                    for (c in 0 until cols) {
                        if (simGrid[r][c] == color && isCellExposedInArray(simGrid, rows, cols, r, c)) {
                            newlyExposed.add(r to c)
                        }
                    }
                }
                if (newlyExposed.isEmpty()) break
                for ((pr, pc) in newlyExposed) {
                    if (peeled >= batchLimit) break
                    simGrid[pr][pc] = null
                    peeled++
                    remainingTotal--
                }
            }

            val remainingOfColor = countColor(simGrid, rows, cols, color)
            if (remainingOfColor in 1..4) {
                var absorbed = true
                while (absorbed) {
                    absorbed = false
                    for (r in rows - 1 downTo 0) {
                        for (c in 0 until cols) {
                            if (simGrid[r][c] == color && isCellExposedInArray(simGrid, rows, cols, r, c)) {
                                simGrid[r][c] = null
                                peeled++
                                remainingTotal--
                                absorbed = true
                            }
                        }
                    }
                }
            }

            if (peeled > 0) {
                orderedBatches.add(color to peeled)
            }
        }

        val columnBuckets = List(COLUMN_COUNT) { mutableListOf<SpoolItem>() }
        var spoolId = 1
        val chunks = orderedBatches.chunked(COLUMN_COUNT)
        chunks.forEach { wave ->
            val colIndices = (0 until COLUMN_COUNT).shuffled(rng)
            wave.forEachIndexed { idx, (color, count) ->
                val col = colIndices[idx]
                val depth = columnBuckets[col].size
                columnBuckets[col].add(
                    SpoolItem(
                        id = spoolId++,
                        color = color,
                        totalStitches = count,
                        remainingStitches = count,
                        columnIndex = col,
                        depthIndex = depth,
                    ),
                )
            }
        }

        return GeneratedBoard(
            cells = initialCells,
            rows = rows,
            cols = cols,
            columns = columnBuckets,
            totalStitches = initialCells.size,
        )
    }

    private fun isCellExposedInArray(
        grid: Array<Array<YarnColor?>>,
        rows: Int,
        cols: Int,
        row: Int,
        col: Int,
    ): Boolean {
        if (row == rows - 1) return true
        if (row + 1 < rows && grid[row + 1][col] == null) return true
        if (row - 1 >= 0 && grid[row - 1][col] == null) return true
        if (col - 1 >= 0 && grid[row][col - 1] == null) return true
        if (col + 1 < cols && grid[row][col + 1] == null) return true
        return false
    }

    private fun countColor(
        grid: Array<Array<YarnColor?>>,
        rows: Int,
        cols: Int,
        color: YarnColor,
    ): Int {
        var c = 0
        for (r in 0 until rows) {
            for (col in 0 until cols) {
                if (grid[r][col] == color) c++
            }
        }
        return c
    }
}
