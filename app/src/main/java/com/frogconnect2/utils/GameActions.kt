package com.frogconnect2.utils

import androidx.compose.ui.graphics.Color
import com.frogconnect2.model.Frog
import com.frogconnect2.model.GridState
import com.frogconnect2.model.Hole
import com.frogconnect2.model.Wall

/**
 * Utility for handling game actions like movement, wall breaking, and level completion
 */
object GameActions {
    
    /**
     * Move a frog to a new position
     * @param gameState Current game state
     * @param frogId ID of the frog to move
     * @param newX New X coordinate
     * @param newY New Y coordinate
     * @return Pair of (newGameState, wasSuccessful)
     */
    fun moveFrog(
        gameState: GridState,
        frogId: Int,
        newX: Int,
        newY: Int
    ): Pair<GridState, Boolean> {
        
        val frog = gameState.frogs.find { it.id == frogId }
        if (frog == null) return gameState to false
        
        // Check if move is valid (adjacent cell only)
        val currentPosX = frog.x
        val currentPosY = frog.y
        
        if (!isAdjacent(currentPosX, currentPosY, newX, newY)) {
            return gameState to false
        }
        
        // Create new state with frog at new position
        val newFrogs = gameState.frogs.map { f ->
            if (f.id == frogId) f.copy(x = newX, y = newY) else f
        }
        
        val newState = gameState.copy(frogs = newFrogs)
        return newState to true
    }
    
    /**
     * Break a wall using the hammer tool
     * @param gameState Current game state
     * @param wallId ID of the wall to break
     * @return Pair of (newGameState, wasSuccessful)
     */
    fun breakWall(
        gameState: GridState,
        wallId: Int
    ): Pair<GridState, Boolean> {
        
        if (!gameState.canBreakWall(wallId)) {
            return gameState to false
        }
        
        val newState = gameState.breakWall(wallId)
        return newState to true
    }
    
    /**
     * Check if level is complete
     * @param gameState Current game state
     * @param mamaFrogId ID of the mama frog (default: 0)
     * @return true if all baby frogs are in matching holes
     */
    fun checkLevelComplete(
        gameState: GridState,
        mamaFrogId: Int = 0
    ): Boolean {
        return LevelCompletionChecker.checkLevelComplete(gameState, mamaFrogId)
    }
    
    /**
     * Get frogs still needing to be saved
     * @param gameState Current game state
     * @param mamaFrogId ID of the mama frog (default: 0)
     * @return List of baby frogs not yet in matching holes
     */
    fun getFrogsStillToSave(
        gameState: GridState,
        mamaFrogId: Int = 0
    ): List<Frog> {
        return LevelCompletionChecker.getFrogsStillToSave(gameState, mamaFrogId)
    }
    
    /**
     * Check if two positions are adjacent (can move between them)
     */
    private fun isAdjacent(
        x1: Int, 
        y1: Int, 
        x2: Int, 
        y2: Int
    ): Boolean {
        val dx = kotlin.math.abs(x1 - x2)
        val dy = kotlin.math.abs(y1 - y2)
        return dx <= 1 && dy <= 1 && (dx + dy > 0)
    }
    
    /**
     * Get all frogs currently in matching holes
     * @param gameState Current game state
     * @param mamaFrogId ID of the mama frog (default: 0)
     * @return List of frogs that have reached their target holes
     */
    fun getFrogsInHoles(
        gameState: GridState,
        mamaFrogId: Int = 0
    ): List<Frog> {
        val babyFrogs = gameState.frogs.filter { !it.isMama }
        
        return babyFrogs.filter { frog ->
            gameState.holes.any { hole ->
                hole.color == frog.color && 
                hole.x == frog.x && 
                hole.y == frog.y
            }
        }
    }
}
