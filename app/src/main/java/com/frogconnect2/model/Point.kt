package com.frogconnect2.model

/**
 * Represents a coordinate in the game grid
 */
data class Point(
    val x: Int,
    val y: Int
) {
    companion object {
        fun fromPair(pair: Pair<Int, Int>): Point = Point(pair.first, pair.second)
    }
}
