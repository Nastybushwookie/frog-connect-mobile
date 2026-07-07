package com.frogconnect2.model

import androidx.compose.ui.graphics.Color

/**
 * Represents a hole in the game grid where frogs need to be placed
 * Each hole has a unique color that determines which baby frogs belong there
 */
data class Hole(
    val id: Int,
    val color: Color,
    val x: Int,
    val y: Int,
    val size: Int = 1,
    val assignedFrogs: List<Int> = emptyList()  // Frog IDs that need to reach this hole
) {
    companion object {
        /**
         * Create a standard hole with brown color
         * @param color Color of the hole (determines frog colors)
         * @param x Grid column position
         * @param y Grid row position
         */
        fun create(color: Color = Color(0xFF8B4513), x: Int, y: Int): Hole {
            return Hole(
                id = x * 100 + y, 
                color = color, 
                x = x, 
                y = y
            )
        }
        
        /**
         * Factory function to create a hole with specific frog colors
         * @param color Color that determines which frogs match this hole
         * @param x Grid column position
         * @param y Grid row position
         */
        fun forFrogs(color: Color, x: Int, y: Int): Hole {
            return Hole(
                id = x * 100 + y, 
                color = color,  // This color determines frog colors!
                x = x, 
                y = y
            )
        }
    }
}
