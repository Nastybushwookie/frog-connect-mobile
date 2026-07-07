package com.frogconnect2.model

import androidx.compose.ui.graphics.Color

/**
 * Represents a frog in the game (mama or baby)
 * Each frog has a color that must match its target hole's color
 */
data class Frog(
    val id: Int,
    val color: Color,
    val x: Int,
    val y: Int,
    val isMama: Boolean = false,
    val babyFrogs: List<Frog> = emptyList(),
    val targetHoleId: Int? = null  // Which hole this frog needs to reach
) {
    companion object {
        /**
         * Create a mama frog (the parent that trails baby frogs)
         * @param color Color of the mama frog (typically lime green)
         */
        fun mama(color: Color = Color(0xFF7CFC00)): Frog {
            return Frog(
                id = 0, 
                color = color, 
                x = 0, 
                y = 0, 
                isMama = true
            )
        }
        
        /**
         * Create a baby frog with specific color
         * @param color Color that matches the target hole
         * @param id Unique identifier for this frog
         */
        fun baby(color: Color, id: Int): Frog {
            return Frog(
                id = id, 
                color = color,  // This color must match target hole
                x = 0, 
                y = 0, 
                isMama = false
            )
        }
        
        /**
         * Factory function to create a frog that matches a specific hole's color
         * @param holeColor The color of the target hole (determines frog color)
         * @param id Unique identifier for this frog
         */
        fun forHole(holeColor: Color, id: Int): Frog {
            return Frog(
                id = id, 
                color = holeColor,  // Frog matches hole color exactly!
                x = 0, 
                y = 0, 
                isMama = false,
                targetHoleId = null
            )
        }
    }
}
