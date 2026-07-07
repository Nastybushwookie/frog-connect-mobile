package com.frogconnect2.repository

import androidx.compose.ui.graphics.Color
import com.frogconnect2.model.Frog
import com.frogconnect2.model.GridState
import com.frogconnect2.model.Hole
import com.frogconnect2.model.LevelConfig
import com.frogconnect2.model.Point
import com.frogconnect2.model.Wall
import java.util.Random

/**
 * Repository for loading and generating game levels
 * Creates color-matched frogs and diverse level layouts
 */
object LevelRepository {
    
    /**
     * Load a level by number (generates new random layout each time)
     * @param levelNumber The level number (1, 2, 3, ...)
     * @return Complete GridState with all game elements
     */
    fun loadLevel(levelNumber: Int): GridState {
        val config = generateLevelConfig(levelNumber)
        return generateGameState(config)
    }
    
    /**
     * Generate configuration for a specific level number
     */
    private fun generateLevelConfig(levelNumber: Int): LevelConfig {
        val baseDifficulty = when (levelNumber / 5) {
            in 0..2 -> LevelConfig.Difficulty.EASY
            in 3..7 -> LevelConfig.Difficulty.MEDIUM
            else -> LevelConfig.Difficulty.HARD
        }
        
        // Generate diverse hole colors for visual variety
        val holeColors = generateHoleColors(levelNumber)
        
        return LevelConfig(
            levelNumber = levelNumber,
            gridWidth = 10 + (levelNumber / 5) * 2,      // Grid grows with level
            gridHeight = 8 + (levelNumber / 5),          // Height increases
            numBabyFrogs = holeColors.size.coerceAtMost(3 + (levelNumber / 5)),
            numHoles = holeColors.size,
            wallDensity = 0.3f + ((levelNumber % 5) * 0.05f),  // More walls per level
            timeLimit = if (30 > 60 - (levelNumber / 10) * 2) 30 else 60 - (levelNumber / 10) * 2, // Less time per level
            difficulty = baseDifficulty,
            holeColors = holeColors
        )
    }
    
    /**
     * Generate a diverse palette of frog-friendly colors for this level
     * Each color will be used for holes and their matching frogs
     */
    private fun generateHoleColors(levelNumber: Int): List<Color> {
        val random = Random(levelNumber.toLong())
        val colors = mutableListOf<Color>()
        
        // Define a palette of frog-friendly green/yellow colors
        val colorPalette = listOf(
            Color(0xFF7CFC00),  // Lime green
            Color(0xFF98FB98),  // Pale green
            Color(0xFFADFF2F),  // Yellow-green
            Color(0xFF32CD32),  // Lime
            Color(0xFF00FA9A),  // Medium aquamarine
            Color(0xFF7FFF00),  // Chartreuse
            Color(0xFFBDB76B),  // Dark khaki
            Color(0xFF9ACD32),  // Olive drab
        )
        
        // Generate unique colors for each hole
        while (colors.size < 8) {
            val r = random.nextInt(0xFF)
            val g = random.nextInt(0xFF)
            val b = random.nextInt(0xFF)
            val a = 0xFF
            val randomColor = Color(((a.toLong() and 0xFF) shl 24) or ((r.toLong() and 0xFF) shl 16) or ((g.toLong() and 0xFF) shl 8) or (b.toLong() and 0xFF))
            if (!colors.any { it.value == randomColor.value }) {
                colors.add(randomColor)
            }
        }
        
        return colors.take(6)  // Use up to 6 colors per level for variety
    }
    
    /**
     * Generate complete game state with color-matched frogs and holes
     */
    private fun generateGameState(config: LevelConfig): GridState {
        val random = Random(config.levelNumber.toLong())
        
        // Create mama frog at starting position (top-left)
        val mamaFrog = Frog.mama()
        
        // Create holes with their colors first
        val holes = mutableListOf<Hole>()
        var holeId = 0
        
        for (i in 0 until config.numHoles) {
            val x = random.nextInt(config.gridWidth)
            val y = random.nextInt(config.gridHeight)
            
            // Avoid placing holes on top of each other
            val isOverlapping = holes.any { existingHole ->
                existingHole.x == x && existingHole.y == y
            }
            
            if (!isOverlapping) {
                val holeColor = config.holeColors[i % config.holeColors.size]
                holes.add(Hole.forFrogs(
                    color = holeColor, 
                    x = x, 
                    y = y
                ))
                holeId++
            }
        }
        
        // Create baby frogs - each frog matches its target hole's color!
        val babyFrogs = mutableListOf<Frog>()
        var frogId = 1
        
        for (hole in holes) {
            // Create one or more baby frogs for this hole (matching its color)
            val numFrogsForHole = random.nextInt(2) + 1  // 1-2 frogs per hole
            
            for (j in 0 until numFrogsForHole) {
                babyFrogs.add(Frog.forHole(
                    holeColor = hole.color,  // Frog matches hole color exactly!
                    id = frogId
                ))
                frogId++
            }
        }
        
        // Create walls based on density (avoid placing on holes or frogs)
        val totalCells = config.gridWidth * config.gridHeight
        val numWalls = (totalCells * config.wallDensity).toInt()
        
        val walls = mutableListOf<Wall>()
        var wallId = 0
        
        while (walls.size < numWalls) {
            val x = random.nextInt(config.gridWidth)
            val y = random.nextInt(config.gridHeight)
            
            // Avoid placing walls on top of holes or frogs
            val isOverlapping = holes.any { hole -> 
                hole.x == x && hole.y == y 
            } || babyFrogs.any { frog ->
                frog.x == x && frog.y == y
            }
            
            if (!isOverlapping) {
                val wallShape = listOf(
                    Wall.Point(x, y),
                    Wall.Point(x + 1, y),
                    Wall.Point(x, y + 1)
                )
                walls.add(Wall(id = wallId++, shape = wallShape))
            }
        }
        
        return GridState(
            width = config.gridWidth,
            height = config.gridHeight,
            frogs = listOf(mamaFrog) + babyFrogs,
            holes = holes,
            walls = walls,
            startTime = System.currentTimeMillis()
        )
    }
}
