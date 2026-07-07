package com.frogconnect2.model

import androidx.compose.ui.graphics.Color

/**
 * Configuration for a game level
 * Defines grid size, number of frogs/holes, difficulty, and color palette
 */
data class LevelConfig(
    val levelNumber: Int,
    val gridWidth: Int = 10,
    val gridHeight: Int = 8,
    val numBabyFrogs: Int = 3,
    val numHoles: Int = 4,
    val wallDensity: Float = 0.3f,
    val timeLimit: Int = 60,
    val difficulty: Difficulty = Difficulty.MEDIUM,
    val holeColors: List<Color> = emptyList()  // Colors for each hole (determines frog colors)
) {
    /**
     * Difficulty levels that affect game parameters
     */
    enum class Difficulty {
        EASY,   // More time, fewer walls, simpler layouts
        MEDIUM, // Balanced difficulty
        HARD    // Less time, more walls, complex layouts
    }
}
