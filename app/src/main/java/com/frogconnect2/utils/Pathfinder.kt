package com.frogconnect2.utils

import androidx.compose.ui.graphics.Color
import com.frogconnect2.model.Frog
import com.frogconnect2.model.Hole
import com.frogconnect2.model.Wall
import kotlin.math.abs

/**
 * A* Pathfinding Algorithm for moving frogs to their target holes
 * Efficient pathfinding that avoids walls and finds optimal routes
 */
object Pathfinder {
    
    /**
     * Find a path from a frog's current position to a target hole
     * @param startFrog The frog trying to move
     * @param targetHole The destination hole (must match frog's color)
     * @param walls List of walls that block movement
     * @param gridSize Grid dimensions (width, height)
     * @return List of points representing the path, or null if no path exists
     */
    fun findPath(
        startFrog: Frog,
        targetHole: Hole,
        walls: List<Wall>,
        gridSize: Pair<Int, Int>
    ): List<Wall.Point>? {
        
        val (width, height) = gridSize
        
        // Create a grid for collision detection with walls
        val grid = Array(height) { Array(width) { false } }
        walls.forEach { wall ->
            wall.shape.forEach { point ->
                if (point.x in 0 until width && point.y in 0 until height) {
                    grid[point.y][point.x] = true
                }
            }
        }
        
        // A* algorithm implementation
        val openSet = mutableListOf<Node>()
        val closedSet = mutableSetOf<Wall.Point>()
        val cameFrom = mutableMapOf<Wall.Point, Wall.Point?>()
        val gScore = mutableMapOf<Wall.Point, Int>()
        val fScore = mutableMapOf<Wall.Point, Int>()
        
        // Start node
        val startNode = Node(startFrog.x, startFrog.y, 0, null)
        val targetPoint = Wall.Point(targetHole.x, targetHole.y)
        
        openSet.add(startNode)
        gScore[startPoint(startFrog.x, startFrog.y)] = 0
        fScore[startPoint(startFrog.x, startFrog.y)] = heuristic(
            startPoint(startFrog.x, startFrog.y), targetPoint
        )
        
        // Main search loop
        while (openSet.isNotEmpty()) {
            // Get node with lowest fScore
            val current = openSet.minByOrNull { 
                fScore[it.point] ?: Int.MAX_VALUE 
            } ?: return null
            
            // Check if reached target
            if (current.point == targetPoint) {
                return reconstructPath(cameFrom, current.point)
            }
            
            openSet.remove(current)
            closedSet.add(current.point)
            
            // Explore neighbors
            val neighbors = getNeighbors(
                current.point, width, height, grid
            )
            
            for (neighbor in neighbors) {
                if (closedSet.contains(neighbor)) continue
                
                val currentPoint = current.point
                val tentativeGScore = 
                    gScore[currentPoint] ?: 0 + 1
                
                if (!gScore.containsKey(neighbor) || 
                    tentativeGScore < gScore[neighbor] ?: Int.MAX_VALUE) {
                    
                    cameFrom[neighbor] = currentPoint
                    gScore[neighbor] = tentativeGScore
                    fScore[neighbor] = tentativeGScore + heuristic(
                        neighbor, targetPoint
                    )
                    
                    if (!openSet.any { it.point == neighbor }) {
                        openSet.add(Node(neighbor.x, neighbor.y, tentativeGScore, current))
                    }
                }
            }
        }
        
        return null  // No path found
    }
    
    private fun startPoint(x: Int, y: Int): Wall.Point = Wall.Point(x, y)
    
    /**
     * Heuristic function: Manhattan distance (good for grid movement)
     */
    private fun heuristic(a: Wall.Point, b: Wall.Point): Int {
        return abs(a.x - b.x) + abs(a.y - b.y)
    }
    
    /**
     * Get valid neighboring cells (up, down, left, right)
     */
    private fun getNeighbors(
        point: Wall.Point, 
        width: Int, 
        height: Int, 
        grid: Array<Array<Boolean>>
    ): List<Wall.Point> {
        val neighbors = mutableListOf<Wall.Point>()
        val directions = listOf(
            Wall.Point(0, -1),  // Up
            Wall.Point(0, 1),   // Down
            Wall.Point(-1, 0),  // Left
            Wall.Point(1, 0)    // Right
        )
        
        for (dir in directions) {
            val newX = point.x + dir.x
            val newY = point.y + dir.y
            
            if (newX in 0 until width && newY in 0 until height && !grid[newY][newX]) {
                neighbors.add(Wall.Point(newX, newY))
            }
        }
        
        return neighbors
    }
    
    /**
     * Reconstruct the path from start to end using cameFrom map
     */
    private fun reconstructPath(
        cameFrom: Map<Wall.Point, Wall.Point?>, 
        end: Wall.Point
    ): List<Wall.Point> {
        val path = mutableListOf(end)
        var current = end
        
        while (cameFrom[current] != null) {
            current = cameFrom[current]!!
            path.add(0, current)
        }
        
        return path
    }
    
    /**
     * Node class for A* algorithm
     */
    private data class Node(
        val x: Int,
        val y: Int,
        val cost: Int = 0,
        val parent: Node? = null
    ) {
        val point: Wall.Point
            get() = Wall.Point(x, y)
    }
}
