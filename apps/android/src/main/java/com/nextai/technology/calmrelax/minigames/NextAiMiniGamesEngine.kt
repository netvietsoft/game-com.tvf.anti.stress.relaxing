package com.nextai.technology.calmrelax.minigames

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.nextai.technology.calmrelax.data.model.RelaxingToy
import com.nextai.technology.calmrelax.media.NextAiAsmrAudioEngine
import kotlinx.coroutines.delay

/**
 * Pure algorithmic helper for Minimax Tic-Tac-Toe AI, Crocodile Dentist probabilities,
 * 2048 Cube Merge row compression, and Dalgona Candy carving progress (verified by JUnit tests).
 */
object NextAiMiniGameAlgorithms {
    private val winLines = arrayOf(
        intArrayOf(0, 1, 2), intArrayOf(3, 4, 5), intArrayOf(6, 7, 8),
        intArrayOf(0, 3, 6), intArrayOf(1, 4, 7), intArrayOf(2, 5, 8),
        intArrayOf(0, 4, 8), intArrayOf(2, 4, 6)
    )

    fun checkWinner(board: IntArray): Int {
        for (line in winLines) {
            val a = board[line[0]]
            if (a != 0 && a == board[line[1]] && a == board[line[2]]) return a
        }
        return if (board.none { it == 0 }) 3 else 0
    }

    fun computeBestMinimaxMove(board: IntArray, aiPlayer: Int = 2): Int {
        var bestScore = Int.MIN_VALUE
        var bestMove = -1
        for (i in 0..8) {
            if (board[i] == 0) {
                board[i] = aiPlayer
                val score = minimax(board, 0, false, aiPlayer)
                board[i] = 0
                if (score > bestScore) {
                    bestScore = score
                    bestMove = i
                }
            }
        }
        return bestMove
    }

    private fun minimax(board: IntArray, depth: Int, isMaximizing: Boolean, aiPlayer: Int): Int {
        val human = if (aiPlayer == 2) 1 else 2
        when (checkWinner(board)) {
            aiPlayer -> return 10 - depth
            human -> return depth - 10
            3 -> return 0
        }
        if (isMaximizing) {
            var best = Int.MIN_VALUE
            for (i in 0..8) {
                if (board[i] == 0) {
                    board[i] = aiPlayer
                    best = maxOf(best, minimax(board, depth + 1, false, aiPlayer))
                    board[i] = 0
                }
            }
            return best
        } else {
            var best = Int.MAX_VALUE
            for (i in 0..8) {
                if (board[i] == 0) {
                    board[i] = human
                    best = minOf(best, minimax(board, depth + 1, true, aiPlayer))
                    board[i] = 0
                }
            }
            return best
        }
    }

    fun crocodileSnapProbability(totalTeeth: Int, pressedSafeTeeth: Int): Double {
        val remaining = (totalTeeth - pressedSafeTeeth).coerceAtLeast(1)
        return 1.0 / remaining.toDouble()
    }

    fun merge2048Row(row: IntArray): IntArray {
        val nonZero = row.filter { it != 0 }.toMutableList()
        val merged = mutableListOf<Int>()
        var i = 0
        while (i < nonZero.size) {
            if (i + 1 < nonZero.size && nonZero[i] == nonZero[i + 1]) {
                merged.add(nonZero[i] * 2)
                i += 2
            } else {
                merged.add(nonZero[i])
                i += 1
            }
        }
        while (merged.size < row.size) merged.add(0)
        return merged.toIntArray()
    }

    fun dalgonaCarveCompletionPercent(carvedNodes: Int, totalContourNodes: Int): Int {
        if (totalContourNodes <= 0) return 100
        return ((carvedNodes.coerceIn(0, totalContourNodes) * 100.0) / totalContourNodes).toInt()
    }
}

@Composable
fun rememberAssetImageBitmap(assetPath: String): ImageBitmap? {
    val context = LocalContext.current
    return remember(assetPath) {
        try {
            context.assets.open(assetPath).use { stream ->
                BitmapFactory.decodeStream(stream)?.asImageBitmap()
            }
        } catch (_: Exception) {
            null
        }
    }
}

private data class TouchRipple(
    val x: Float,
    val y: Float,
    val radius: Float,
    val alpha: Float
)

/**
 * 100% Authentic Original In-Game Stage (Zero Fake HUD Overlays, Zero 2D Clutter).
 * Renders the untouched full-screen original stage image (`toy_stage_01..45.jpg`)
 * which already contains the native top-left Gear, top-right Home, and native HUD.
 */
@Composable
fun NextAiInteractiveToyStage(
    toy: RelaxingToy,
    audioEngine: NextAiAsmrAudioEngine,
    soundEnabled: Boolean,
    hapticEnabled: Boolean,
    onInteractionPoints: (Int) -> Unit,
    onOpenSettings: () -> Unit = {},
    onReturnHomeShelf: () -> Unit = {}
) {
    val toyIndex = remember(toy.toyId) { toy.toyId.coerceIn(1, 45) }
    val toyNumPad = remember(toyIndex) { "%02d".format(toyIndex) }

    val variantAssets = remember(toyIndex) {
        when (toyIndex) {
            1 -> listOf("toy_stage_01.jpg", "toy_stage_08.jpg", "prop_popit_fries.jpg", "prop_popit_unicorn.jpg", "prop_popit_sodacan.jpg")
            8 -> listOf("toy_stage_08.jpg", "toy_stage_01.jpg", "prop_popit_fries.jpg", "prop_popit_unicorn.jpg", "prop_popit_sodacan.jpg")
            3 -> listOf("toy_stage_03.jpg", "toy_stage_10.jpg")
            10 -> listOf("toy_stage_10.jpg", "toy_stage_03.jpg")
            21 -> listOf("toy_stage_21.jpg", "toy_stage_38.jpg", "toy_stage_43.jpg")
            38 -> listOf("toy_stage_38.jpg", "toy_stage_21.jpg", "toy_stage_43.jpg")
            else -> listOf("toy_stage_$toyNumPad.jpg")
        }
    }

    val traySlotCount = remember(toyIndex) {
        when (toyIndex) {
            1, 8, 23 -> 3
            2, 15, 21, 38 -> 4
            3, 10 -> 2
            else -> 0
        }
    }

    var activeVariantIdx by remember(toyIndex) { mutableIntStateOf(0) }
    val currentStageFile = variantAssets[activeVariantIdx % variantAssets.size]
    val stageBitmap = rememberAssetImageBitmap("nextai_pack_v1/stages/$currentStageFile")

    var ripples by remember(toyIndex) { mutableStateOf<List<TouchRipple>>(emptyList()) }

    LaunchedEffect(ripples.isNotEmpty()) {
        while (ripples.isNotEmpty()) {
            delay(16L)
            ripples = ripples.mapNotNull { r ->
                val nextAlpha = r.alpha - 0.05f
                if (nextAlpha <= 0f) null
                else r.copy(radius = r.radius + 7f, alpha = nextAlpha)
            }
        }
    }

    fun triggerInteraction(x: Float, y: Float, pitch: Float = 1.0f) {
        ripples = (ripples + TouchRipple(x, y, 16f, 0.55f)).takeLast(5)
        onInteractionPoints(1)
        audioEngine.playToyAssetSound(toy.wavAsset, 260f * pitch, soundEnabled, hapticEnabled)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF5D3415))
    ) {
        // 1. Full-Screen Authentic Original Stage Image
        if (stageBitmap != null) {
            Image(
                bitmap = stageBitmap,
                contentDescription = toy.titleEn,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize()
            )
        }

        // 2. Interactive Touch Layer + Subtle Fast-Fading Ripple
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(toy.toyId) {
                    detectTapGestures { offset ->
                        val pitch = 0.94f + (offset.y / size.height.coerceAtLeast(1)) * 0.14f
                        triggerInteraction(offset.x, offset.y, pitch)
                    }
                }
                .pointerInput(toy.toyId, "drag") {
                    detectDragGestures { change, _ ->
                        change.consume()
                        if (ripples.size < 3) {
                            triggerInteraction(change.position.x, change.position.y, 1.0f)
                        }
                    }
                }
        ) {
            ripples.forEach { rp ->
                drawCircle(
                    color = Color(0xFFFFF8E1).copy(alpha = rp.alpha),
                    radius = rp.radius,
                    center = Offset(rp.x, rp.y),
                    style = Stroke(width = 4f)
                )
            }
        }

        // 3. Transparent Hitboxes over Native Top-Left Gear and Top-Right Home Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.11f)
                .align(Alignment.TopCenter)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.20f)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onOpenSettings() }
            )
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.25f)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onReturnHomeShelf() }
            )
        }

        // 4. Transparent Hitboxes over Native Bottom Variant Selector Tray
        if (traySlotCount > 0) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.17f)
                    .align(Alignment.BottomCenter)
            ) {
                for (slot in 0 until traySlotCount) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                activeVariantIdx = (activeVariantIdx + 1) % variantAssets.size
                                onInteractionPoints(2)
                                audioEngine.playToyAssetSound(toy.wavAsset, 280f + slot * 18f, soundEnabled, hapticEnabled)
                            }
                    )
                }
            }
        }
    }
}
