package com.frogconnect2.model

import androidx.compose.ui.graphics.Color

/**
 * Represents the complete game state at any moment
 * Contains all frogs, holes, walls, and timing information
 */
data class GridState(
    val width: Int = 10,
    val height: Int = 8,
    val frogs: List<Frog> = emptyList(),
    val holes: List<Hole> = emptyList(),
    val walls: List<Wall> = emptyList(),
    val startTime: Long = System.currentTimeMillis(),
    val elapsedTime: Long = 0,
    val brokenWalls: Set<Int> = emptySet()  // IDs of walls that have been broken
) {
    /**
     * Check if a wall can be broken (not already broken)
     */
    fun canBreakWall(wallId: Int): Boolean {
        return wallId !in brokenWalls && walls.any { it.id == wallId }
    }
    
    /**
     * Break a wall and return the new game state
     */
    fun breakWall(wallId: Int): GridState {
        val newWalls = walls.filter { it.id != wallId }
        return this.copy(
            walls = newWalls, 
            brokenWalls = brokenWalls + wallId
        )
    }
    
    /**
     * Add a frog to the grid state
     */
    fun addFrog(frog: Frog): GridState {
        return this.copy(frogs = frogs + frog)
    }
    
    /**
     * Add a hole to the grid state
     */
    fun addHole(hole: Hole): GridState {
        return this.copy(holes = holes + hole)
    }
    
    /**
     * Add a wall to the grid state
     */
    fun addWall(wall: Wall): GridState {
        return this.copy(walls = walls + wall)
    }
    
    /**
     * Get all baby frogs (not mama)
     */
    val babyFrogs: List<Frog>
        get() = frogs.filter { !it.isMama }
    
    /**
     * Get the mama frog
     */
    val mamaFrog: Frog?
        get() = frogs.find { it.isMama }
    
    /**
     * Check if level is complete (all baby frogs in matching holes)
     */
    fun isLevelComplete(): Boolean {
        return babyFrogs.all { frog ->
            // Find a hole that matches this frog's color and position
            holes.any { hole ->
                hole.color == frog.color && 
                hole.x == frog.x && 
                hole.y == frog.y
            }
        }
    }
}
