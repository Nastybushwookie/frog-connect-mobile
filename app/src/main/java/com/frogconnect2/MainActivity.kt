package com.frogconnect2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frogconnect2.ui.theme.FrogConnect2Theme
import com.frogconnect2.model.Point
import com.frogconnect2.model.Hole
import com.frogconnect2.model.Frog
import com.frogconnect2.model.Wall
import com.frogconnect2.repository.LevelRepository
import java.io.File
import java.util.*
import kotlin.math.abs
import kotlin.math.sign
import org.json.JSONObject

// ─── Level data loader (Godot JSON format) ──────────────────────────

data class GodotLevel(
    val width: Int, val height: Int,
    val obstacles: List<List<Int>>,
    val goals: List<JSONObject>,
    val tadpoles: List<JSONObject>
)

fun loadGodotLevel(path: String): GodotLevel {
    val json = JSONObject(File(path).readText())
    return GodotLevel(
        width = json.getInt("width"),
        height = json.getInt("height"),
        obstacles = json.getJSONArray("obstacles").let { arr ->
            (0 until arr.length()).map { i -> arr.getJSONArray(i).let { a -> listOf(a.getInt(0), a.getInt(1)) } }
        },
        goals = (0 until json.getJSONArray("goals").length()).map { i -> json.getJSONArray("goals").getJSONObject(i) },
        tadpoles = (0 until json.getJSONArray("tadpoles").length()).map { i -> json.getJSONArray("tadpoles").getJSONObject(i) }
    )
}

// ─── Game state ──────────────────────────────────────────────────────

data class TadpoleData(
    val id: String, val color: Color,
    val positions: MutableList<Point> = mutableListOf()
) {
    val head get() = positions.first()
    val tail get() = positions.last()
}

data class GameWorld(
    val width: Int, val height: Int,
    val obstacles: Set<Pair<Int, Int>>,
    val goals: List<GoalData>,
    val tadpoles: MutableList<TadpoleData>,
    var timer: Int = 180,
    var score: Int = 0,
    var level: Int = 1
) {
    data class GoalData(val x: Int, val y: Int, val color: String)

    fun clone(): GameWorld {
        return GameWorld(
            width, height, obstacles.toSet(), goals,
            tadpoles.map { it.copy(positions = it.positions.toMutableList()) }.toMutableList(),
            timer, score, level
        )
    }
}

fun buildWorld(godot: GodotLevel): GameWorld {
    return GameWorld(
        width = godot.width, height = godot.height,
        obstacles = godot.obstacles.map { Pair(it[0], it[1]) }.toSet(),
        goals = godot.goals.map { g ->
            GameWorld.GoalData(g.getInt("x"), g.getInt("y"), g.getString("color"))
        },
        tadpoles = godot.tadpoles.map { t ->
            TadpoleData(
                id = t.getString("id"),
                color = Color(android.graphics.Color.parseColor(t.getString("color"))),
                positions = t.getJSONArray("positions").let { pa ->
                    (0 until pa.length()).map { j ->
                        val p = pa.getJSONObject(j)
                        Point(p.getInt("x"), p.getInt("y"))
                    }.toMutableList()
                }
            )
        }.toMutableList()
    )
}

// ─── BFS hint solver ─────────────────────────────────────────────────

fun findHint(world: GameWorld, maxDepth: Int = 6, maxNodes: Int = 50000): List<Pair<Int, Point>>? {
    val initState = world.tadpoles.map { it.positions.toList() }
    if (checkGoal(world, initState)) return emptyList()

    data class NodeV(val state: List<List<Point>>, val seq: List<Pair<Int, Point>>)
    val q = ArrayDeque<NodeV>()
    q.add(NodeV(initState, emptyList()))
    val visited = mutableSetOf<String>()
    visited.add(serializeState(initState))

    while (q.isNotEmpty() && visited.size < maxNodes) {
        val cur = q.removeFirst()
        if (cur.seq.size >= maxDepth) continue
        for (i in cur.state.indices) {
            val head = cur.state[i].first()
            for (d in listOf(Point(1,0), Point(-1,0), Point(0,1), Point(0,-1))) {
                val target = Point(head.x + d.x, head.y + d.y)
                if (target.x !in 0 until world.width || target.y !in 0 until world.height) continue
                if (world.obstacles.contains(Pair(target.x, target.y))) continue
                val newSegs = cur.state[i].toMutableList()
                newSegs.add(0, target); newSegs.removeAt(newSegs.size - 1)
                val occ = mutableSetOf<Pair<Int,Int>>()
                for ((idx, segs) in cur.state.withIndex()) {
                    if (idx == i) { for (p in segs) if (p != newSegs.last()) occ.add(Pair(p.x,p.y)) }
                    else for (p in segs) occ.add(Pair(p.x,p.y))
                }
                if (newSegs.any { occ.contains(Pair(it.x, it.y)) }) continue
                val newState = cur.state.map { it.toList() }.toMutableList()
                newState[i] = newSegs
                val key = serializeState(newState)
                if (visited.contains(key)) continue
                visited.add(key)
                if (checkGoal(world, newState)) return cur.seq + Pair(i, target)
                q.add(NodeV(newState, cur.seq + Pair(i, target)))
            }
        }
    }
    return null
}

private fun serializeState(s: List<List<Point>>) = s.joinToString("|") { seg -> seg.joinToString(",") { "${it.x}:${it.y}" } }
private fun checkGoal(w: GameWorld, pos: List<List<Point>>): Boolean {
    for (g in w.goals) for ((i, segs) in pos.withIndex()) if (segs.first().x == g.x && segs.first().y == g.y && w.tadpoles[i].color == Color(android.graphics.Color.parseColor(g.color))) return true
    return false
}

// ─── Compose drawing helpers ─────────────────────────────────────────

private fun DrawScope.drawGrid(cellW: Float, cellH: Float, w: Int, h: Int) {
    for (x in 0..w) drawLine(Color(0xFFBBDEFB), Offset(x*cellW, 0f), Offset(x*cellW, size.height), 1f)
    for (y in 0..h) drawLine(Color(0xFFBBDEFB), Offset(0f, y*cellH), Offset(size.width, y*cellH), 1f)
}

private fun DrawScope.drawGoal(cx: Float, cy: Float, r: Float, color: Color) {
    drawCircle(color.copy(alpha = 0.3f), r+4f, Offset(cx,cy))
    drawCircle(color, r, Offset(cx,cy))
    drawCircle(Color.White.copy(alpha = 0.4f), r*0.6f, Offset(cx, cy-r*0.2f))
}

private fun DrawScope.drawObstacle(cx: Float, cy: Float, sz: Float) {
    drawCircle(Color(0xFF4CAF50), sz*0.9f, Offset(cx,cy))
    drawCircle(Color(0xFF388E3C), sz*0.6f, Offset(cx,cy))
}

private fun DrawScope.drawTadpole(tad: TadpoleData, cellW: Float, cellH: Float) {
    val gs = cellW
    for (i in tad.positions.size-1 downTo 0) {
        val p = tad.positions[i]
        val pos = Offset(p.x*gs + gs*0.5f, p.y*gs + gs*0.5f)
        val r = gs*0.42f - i*(gs*0.06f)
        drawCircle(tad.color, r, pos)
        drawCircle(Color.Black, r, pos, style = Stroke(2f))
    }
    val h = tad.head
    drawCircle(Color.White, gs*0.08f, Offset(h.x*gs + gs*0.72f, h.y*gs + gs*0.28f))
}

private fun DrawScope.drawCollectible(cx: Float, cy: Float, r: Float, color: Color) {
    drawCircle(color.copy(alpha = 0.3f), r+4f, Offset(cx,cy))
    drawCircle(color, r, Offset(cx,cy))
    drawCircle(Color.White.copy(alpha = 0.5f), r*0.5f, Offset(cx-r*0.3f, cy-r*0.3f))
}

// ─── Main composable ─────────────────────────────────────────────────

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { FrogConnect2Theme { GameScreen() } }
    }
}

@Composable
fun GameScreen() {
    var levelNum by remember { mutableStateOf(1) }
    var world by remember { mutableStateOf(buildWorld(loadGodotLevel("/data/local/tmp/frog/levels/level1.json"))) }
    var selectedTad by remember { mutableStateOf<Int?>(null) }
    var dragTarget by remember { mutableStateOf<Point?>(null) }
    var isPaused by remember { mutableStateOf(false) }
    var showHint by remember { mutableStateOf<List<Pair<Int,Point>>>(emptyList()) }
    var showLevelComplete by remember { mutableStateOf(false) }

    LaunchedEffect(levelNum) {
        world = buildWorld(loadGodotLevel("/data/local/tmp/frog/levels/level1.json"))
        showHint = emptyList()
    }

    LaunchedEffect(world.timer, isPaused) {
        if (!isPaused && world.timer > 0) {
            kotlinx.coroutines.delay(1000)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFFE8F5E9)).padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Top bar
        Row(modifier = Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(12.dp)).padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween) {
            Box(modifier = Modifier.background(Color(0xFFFFEB3B), RoundedCornerShape(8.dp)).padding(8.dp)) {
                Text("Level $levelNum", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Box(modifier = Modifier.background(Color(0xFF2196F3), RoundedCornerShape(8.dp)).padding(8.dp)) {
                Text("${world.timer / 60}:${world.timer % 60}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Box(modifier = Modifier.background(Color(0xFFFF9800), RoundedCornerShape(8.dp)).padding(8.dp)) {
                Text("Score: ${world.score}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }

        // Game canvas
        Box(modifier = Modifier.fillMaxWidth().weight(1f).background(Color(0xFFE3F2FD), RoundedCornerShape(12.dp)).padding(4.dp)) {
            Canvas(modifier = Modifier.fillMaxSize().pointerInput(world) {
                detectDragGestures { change, dragAmount ->
                    val gx = (change.position.x / (size.width / world.width)).toInt().coerceIn(0, world.width-1)
                    val gy = (change.position.y / (size.height / world.height)).toInt().coerceIn(0, world.height-1)
                    dragTarget = Point(gx, gy)
                }
            }) {
                val cellW = size.width / world.width
                val cellH = size.height / world.height
                drawGrid(cellW, cellH, world.width, world.height)

                // Goals
                world.goals.forEach { g ->
                    drawGoal(g.x*cellW+cellW/2f, g.y*cellH+cellH/2f, cellW/2.5f, Color(android.graphics.Color.parseColor(g.color)))
                }

                // Obstacles
                world.obstacles.forEach { (ox, oy) ->
                    drawObstacle(ox*cellW+cellW/2f, oy*cellH+cellH/2f, cellW/2f)
                }

                // Tadpoles
                world.tadpoles.forEachIndexed { i, tad ->
                    drawTadpole(tad, cellW, cellH)
                    if (selectedTad == i) {
                        val h = tad.head
                        drawCircle(Color(0xFFFFEB3B).copy(alpha = 0.5f), cellW/3f+6f, Offset(h.x*cellW+cellW/2f, h.y*cellH+cellH/2f), style = Stroke(3f))
                    }
                }

                // Collectibles
                world.goals.forEachIndexed { i, g ->
                    if (i < 3) {
                        drawCollectible(g.x*cellW+cellW/2f+20f, g.y*cellH+cellH/2f-20f, cellW/6f, Color(android.graphics.Color.parseColor(g.color)))
                    }
                }

                // Drag preview
                if (dragTarget != null && selectedTad != null) {
                    val tad = world.tadpoles[selectedTad!!]
                    val head = tad.head
                    val path = Path().apply {
                        moveTo(head.x*cellW+cellW/2f, head.y*cellH+cellH/2f)
                        val dx = sign((dragTarget!!.x - head.x).toDouble()).toInt()
                        val dy = sign((dragTarget!!.y - head.y).toDouble()).toInt()
                        var cur = head
                        val steps = abs(dragTarget!!.x - head.x) + abs(dragTarget!!.y - head.y)
                        for (s in 0 until steps) {
                            cur = Point(cur.x + dx.toInt(), cur.y + dy.toInt())
                            lineTo(cur.x*cellW+cellW/2f, cur.y*cellH+cellH/2f)
                        }
                    }
                    drawPath(path, Color(0xFF4CAF50).copy(alpha = 0.5f), style = Stroke(4f))
                }
            }
        }

        // Controls
        Row(modifier = Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(12.dp)).padding(8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly) {
            IconButton(onClick = { isPaused = !isPaused }) { Text(if (isPaused) "▶" else "⏸", fontSize = 24.sp) }
            IconButton(onClick = { world = buildWorld(loadGodotLevel("/data/local/tmp/frog/levels/level1.json")); showHint = emptyList() }) { Icon(Icons.Default.Refresh, "Replay", tint = Color.Gray) }
            IconButton(onClick = { showHint = findHint(world) ?: emptyList() }) { Icon(Icons.Default.Info, "Hint", tint = Color.Gray) }
            IconButton(onClick = { if (showHint.isNotEmpty()) { val mv = showHint.first(); tryApplyMove(world, mv); showHint = showHint.drop(1) } }) { Text("↩", fontSize = 24.sp) }
            Button(onClick = {
                val breakable = world.obstacles.iterator()
                if (breakable.hasNext()) {
                    val (ox, oy) = breakable.next()
                    world = world.copy(obstacles = world.obstacles - Pair(ox, oy))
                    world.score += 10
                }
            }) { Text("Hammer") }
        }
    }

    if (showLevelComplete) {
        AlertDialog(onDismissRequest = { showLevelComplete = false }, title = { Text("Level Complete!") },
            text = { Text("All tadpoles reached their goals! 🐸") },
            confirmButton = { Button(onClick = { levelNum++; showLevelComplete = false }) { Text("Next Level") } })
    }
}

// ─── Game actions ────────────────────────────────────────────────────

fun tryApplyMove(world: GameWorld, move: Pair<Int, Point>) {
    val (idx, target) = move
    val tad = world.tadpoles[idx]
    val head = tad.head
    if (head.x != target.x && head.y != target.y) return
    val dx = sign((target.x - head.x).toDouble()).toInt()
    val dy = sign((target.y - head.y).toDouble()).toInt()
    val steps = abs(target.x - head.x) + abs(target.y - head.y)
    var cur = head
    for (s in 0 until steps) {
        cur = Point(cur.x + dx, cur.y + dy)
        if (world.obstacles.contains(Pair(cur.x, cur.y))) return
    }
    tad.positions.add(0, target)
    tad.positions.removeAt(tad.positions.size - 1)
    world.score += 5
}

fun onTadpoleTap(selectedTad: MutableState<Int?>, idx: Int) {
    selectedTad.value = if (selectedTad.value == idx) null else idx
}
