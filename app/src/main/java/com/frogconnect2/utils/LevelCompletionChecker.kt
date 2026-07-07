package com.frogconnect2.utils

import com.frogconnect2.model.Frog
import com.frogconnect2.model.GridState
import com.frogconnect2.model.Hole

/**
 * Utility for checking level completion status
 * Verifies that all baby frogs are in their color-matched holes
 */
object LevelCompletionChecker {
    
    /**
     * Check if the level is complete
     * @param gameState Current game state
     * @param mamaFrogId ID of the mama frog (default: 0)
     * @return true if all baby frogs are in matching holes
     */
    fun checkLevelComplete(
        gameState: GridState,
        mamaFrogId: Int = 0
    ): Boolean {
        val mamaFrog = gameState.frogs.find { it.id == mamaFrogId } ?: return false
        
        // Get all baby frogs (not mama)
        val babyFrogs = gameState.frogs.filter { !it.isMama }
        
        // Count how many baby frogs are in holes matching their color
        var frogsInCorrectHoles = 0
        
        for (frog in babyFrogs) {
            // Find a hole that matches this frog's color and position
            val matchingHole = gameState.holes.find { hole ->
                hole.color == frog.color && 
                hole.x == frog.x && 
                hole.y == frog.y
            }
            
            if (matchingHole != null) {
                frogsInCorrectHoles++
            }
        }
        
        // Level complete when all baby frogs are in color-matched holes
        return frogsInCorrectHoles == babyFrogs.size
    }
    
    /**
     * Get list of frogs that still need to be saved
     * @param gameState Current game state
     * @param mamaFrogId ID of the mama frog (default: 0)
     * @return List of baby frogs not yet in matching holes
     */
    fun getFrogsStillToSave(
        gameState: GridState,
        mamaFrogId: Int = 0
    ): List<Frog> {
        val mamaFrog = gameState.frogs.find { it.id == mamaFrogId } ?: return emptyList()
        val babyFrogs = gameState.frogs.filter { !it.isMama }
        
        // Filter out frogs already in matching holes
        val frogsInHoles = babyFrogs.filter { frog ->
            gameState.holes.any { hole ->
                hole.color == frog.color && 
                hole.x == frog.x && 
                hole.y == frog.y
            }
        }
        
        return babyFrogs - frogsInHoles.toSet()
    }
    
    /**
     * Get progress as a percentage
     * @param gameState Current game state
     * @param mamaFrogId ID of the mama frog (default: 0)
     * @return Progress percentage (0.0 to 100.0)
     */
    fun getProgressPercentage(
        gameState: GridState,
        mamaFrogId: Int = 0
    ): Float {
        val babyFrogs = gameState.frogs.filter { !it.isMama }
        if (babyFrogs.isEmpty()) return 100f
        
        val frogsInHoles = babyFrogs.count { frog ->
            gameState.holes.any { hole ->
                hole.color == frog.color && 
                hole.x == frog.x && 
                hole.y == frog.y
            }
        }
        
        return (frogsInHoles.toFloat() / babyFrogs.size) * 100f
    }
}
