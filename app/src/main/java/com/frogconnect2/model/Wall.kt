package com.frogconnect2.model

import androidx.compose.ui.graphics.Color

/**
 * Represents a wall/obstacle in the game grid
 * Walls can be broken using the hammer tool to create new paths
 */
data class Wall(
    val id: Int,
    val shape: List<Point>,
    val color: Color = Color(0xFFFFFF),
    val isBreakable: Boolean = true
) {
    /**
     * Point represents a coordinate in the grid
     */
    data class Point(val x: Int, val y: Int)
    
    companion object {
        /**
         * Create an L-shaped wall (common obstacle shape)
         * @param x Grid column position
         * @param y Grid row position
         */
        fun createLShape(x: Int, y: Int): Wall {
            return Wall(
                id = x * 100 + y,
                shape = listOf(
                    Point(x, y),      // Corner point
                    Point(x + 1, y),  // Right extension
                    Point(x, y + 1)   // Down extension
                ),
                color = Color(0xFFFFFF)
            )
        }
        
        /**
         * Create a rectangular wall block
         * @param x Grid column position
         * @param y Grid row position
         */
        fun createBlock(x: Int, y: Int): Wall {
            return Wall(
                id = x * 100 + y,
                shape = listOf(
                    Point(x, y),
                    Point(x + 1, y),
                    Point(x + 1, y + 1),
                    Point(x, y + 1)
                ),
                color = Color(0xFFFFFF)
            )
        }
    }
}
