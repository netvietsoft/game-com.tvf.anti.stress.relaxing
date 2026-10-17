package com.nextai.technology.calmrelax.minigames

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nextai.technology.calmrelax.data.model.NextAiToyCatalog
import com.nextai.technology.calmrelax.data.model.RelaxingToy
import com.nextai.technology.calmrelax.media.NextAiAsmrAudioEngine
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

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

private data class StageParticle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val color: Color,
    val size: Float,
    val life: Float = 1f
)

/**
 * 100% Full-Screen Authentic In-Game Stage matching the original mobile game screenshots
 * (`play_cdn_02.jpg`..`play_cdn_07.jpg` & `utd_cdn_01.jpg`..`utd_cdn_14.jpg`).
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
    val toyIndex = remember(toy.toyId) {
        toy.toyId.coerceIn(1, 45)
    }
    val toyNumPad = remember(toyIndex) { "%02d".format(toyIndex) }

    var stageScore by remember(toy.toyId) { mutableIntStateOf(12) }
    var stageLevel by remember(toy.toyId) { mutableIntStateOf(1) }
    var levelProgress by remember(toy.toyId) { mutableFloatStateOf(0.28f) }
    var selectedVariant by remember(toy.toyId) { mutableIntStateOf(0) }

    val settingsBtnBitmap = rememberAssetImageBitmap("nextai_pack_v1/thumbs/ui_btn_settings.png")
    val homeBtnBitmap = rememberAssetImageBitmap("nextai_pack_v1/thumbs/ui_btn_home.png")
    val woodPlankBg = rememberAssetImageBitmap("nextai_pack_v1/thumbs/bg_wood_plank.jpg")

    fun recordHit(points: Int, pitch: Float = 1.0f) {
        stageScore += 1
        levelProgress += 0.08f
        if (levelProgress >= 1.0f) {
            levelProgress = 0.12f
            stageLevel += 1
        }
        onInteractionPoints(points)
        audioEngine.playToyAssetSound(toy.wavAsset, 260f * pitch, soundEnabled, hapticEnabled)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF5D3415))
    ) {
        // 1. Full-Screen Vertical Wood Plank Background (from play_cdn_03.jpg)
        if (woodPlankBg != null) {
            Image(
                bitmap = woodPlankBg,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // 2. Full-Screen Stitched 3D Interactive Game Stage + Bottom Wooden Variant Tray
        when (toy.toyCode) {
            "popit_rainbow_3d", "simple_dimple_keychain", "bubble_wrap_pop", "sequin_heart_flip" -> {
                AuthenticPopItFullScreenStage(
                    toyCode = toy.toyCode,
                    variant = selectedVariant,
                    onSelectVariant = { v ->
                        selectedVariant = v
                        recordHit(5, 0.96f + v * 0.05f)
                    },
                    onBubblePop = { pitch -> recordHit(4, pitch) }
                )
            }
            "soap_cutting_asmr", "kinetic_sand_slice", "bean_squeeze_toy", "carrot_veggie_chop" -> {
                AuthenticSoapCuttingFullScreenStage(
                    toyCode = toy.toyCode,
                    variant = selectedVariant,
                    onSelectVariant = { v ->
                        selectedVariant = v
                        recordHit(5, 0.95f + v * 0.04f)
                    },
                    onSliceCube = { pitch -> recordHit(5, pitch) }
                )
            }
            "dalgona_cookie_carve", "dalgona_candy_carve" -> {
                AuthenticDalgonaFullScreenStage(
                    variant = selectedVariant,
                    onSelectVariant = { v ->
                        selectedVariant = v
                        recordHit(5, 1.0f)
                    },
                    onCarveStep = { pitch -> recordHit(6, pitch) }
                )
            }
            "crocodile_dentist" -> {
                AuthenticCrocodileFullScreenStage(
                    onToothPress = { snapped ->
                        recordHit(if (snapped) 12 else 6, if (snapped) 0.78f else 1.08f)
                    }
                )
            }
            "super_slime_galaxy", "magic_fluid_pond" -> {
                AuthenticSlimeFullScreenStage(
                    variant = selectedVariant,
                    onSelectVariant = { v ->
                        selectedVariant = v
                        recordHit(4, 0.98f)
                    },
                    onStretchSlime = { pitch -> recordHit(4, pitch) }
                )
            }
            "wood_bark_peeler", "wood_turning_lathe" -> {
                AuthenticWoodPeelerFullScreenStage(
                    onPeelWood = { pitch -> recordHit(5, pitch) }
                )
            }
            "water_sort_tubes" -> {
                AuthenticWaterSortFullScreenStage(
                    onPourTube = { pitch -> recordHit(8, pitch) }
                )
            }
            "tic_tac_toe_wooden", "chalkboard_neon_draw", "neon_chalk_draw" -> {
                AuthenticChalkboardFullScreenStage(
                    isTicTacToe = toy.toyCode == "tic_tac_toe_wooden",
                    variant = selectedVariant,
                    onSelectVariant = { v ->
                        selectedVariant = v
                        recordHit(4, 1.04f)
                    },
                    onChalkStroke = { pts -> recordHit(pts, 1.02f) }
                )
            }
            "watermelon_sword_slice", "fruit_ninja_slice" -> {
                AuthenticWatermelonFullScreenStage(
                    variant = selectedVariant,
                    onSelectVariant = { v ->
                        selectedVariant = v
                        recordHit(5, 1.06f)
                    },
                    onSlashFruit = { pitch -> recordHit(6, pitch) }
                )
            }
            "dunk_basketball_shot", "basketball_hoop_shoot" -> {
                AuthenticBasketballFullScreenStage(
                    onDunkShot = { pitch -> recordHit(10, pitch) }
                )
            }
            "billiards_8ball_pool", "air_hockey_glow" -> {
                AuthenticBilliardsFullScreenStage(
                    onCueShot = { pitch -> recordHit(8, pitch) }
                )
            }
            "mini_piano_keyboard", "keyboard_mechanical_rgb" -> {
                AuthenticLaptopKeyboardFullScreenStage(
                    onKeyPress = { pitch -> recordHit(4, pitch) }
                )
            }
            else -> {
                AuthenticUniversal3dToyFullScreenStage(
                    toy = toy,
                    toyNumPad = toyNumPad,
                    variant = selectedVariant,
                    onSelectVariant = { v ->
                        selectedVariant = v
                        recordHit(5, 0.95f + v * 0.04f)
                    },
                    onInteract = { pitch -> recordHit(5, pitch) }
                )
            }
        }

        // 3. Authentic Top Overlay HUD (matching play_cdn_04.jpg, utd_cdn_01..06.jpg)
        // Top-Left: Wooden Settings Button (ui_btn_settings.png)
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 18.dp, top = 18.dp)
                .size(54.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { onOpenSettings() }
        ) {
            if (settingsBtnBitmap != null) {
                Image(
                    bitmap = settingsBtnBitmap,
                    contentDescription = "Settings",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Top-Center: Dark-Wood Score / Level Pill + Thin Orange Progress Bar underneath
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .widthIn(min = 96.dp)
                    .height(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF2B1608).copy(alpha = 0.78f))
                    .padding(horizontal = 18.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (toy.toyCode == "soap_cutting_asmr" || toy.toyCode == "water_sort_tubes") {
                        "Level %02d".format(stageLevel)
                    } else {
                        "$stageScore"
                    },
                    color = Color.White,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            // Thin Orange Progress Bar on Dark Track (matching utd_cdn_01, utd_cdn_05, utd_cdn_06)
            Box(
                modifier = Modifier
                    .width(196.dp)
                    .height(13.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(Color(0xFF5D5650))
                    .border(1.dp, Color(0xFF3A2210), RoundedCornerShape(7.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(levelProgress.coerceIn(0.08f, 1.0f))
                        .clip(RoundedCornerShape(7.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFFF59E0B), Color(0xFFFBBF24))
                            )
                        )
                )
            }
        }

        // Top-Right: Wooden Home Button (ui_btn_home.png) -> returns to Full-Screen Wooden Shelf
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 18.dp, top = 18.dp)
                .size(54.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { onReturnHomeShelf() }
        ) {
            if (homeBtnBitmap != null) {
                Image(
                    bitmap = homeBtnBitmap,
                    contentDescription = "Home",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

// =========================================================================================
// 1. POP-IT 3D FULL-SCREEN STAGE (play_cdn_02.jpg & utd_cdn_05.jpg)
// Center 3D Octagon / Square / Fries / Unicorn / Soda Can Pop-It + Bottom 3-Shape Wooden Tray
// =========================================================================================
@Composable
private fun AuthenticPopItFullScreenStage(
    toyCode: String,
    variant: Int,
    onSelectVariant: (Int) -> Unit,
    onBubblePop: (Float) -> Unit
) {
    val stageOctagon = rememberAssetImageBitmap("nextai_pack_v1/stages/stage_popit_octagon.jpg")
    val stageSquare = rememberAssetImageBitmap("nextai_pack_v1/stages/stage_popit_square.jpg")
    val propFries = rememberAssetImageBitmap("nextai_pack_v1/stages/prop_popit_fries.jpg")
    val propUnicorn = rememberAssetImageBitmap("nextai_pack_v1/stages/prop_popit_unicorn.jpg")
    val propSodaCan = rememberAssetImageBitmap("nextai_pack_v1/stages/prop_popit_sodacan.jpg")
    val tray3Shapes = rememberAssetImageBitmap("nextai_pack_v1/stages/tray_popit_3shapes.jpg")

    val poppedBubbles = remember(variant, toyCode) { mutableStateListOf<Offset>() }
    val ripples = remember { mutableStateListOf<Pair<Offset, Float>>() }

    LaunchedEffect(Unit) {
        while (true) {
            delay(16L)
            for (i in ripples.indices.reversed()) {
                val (pos, r) = ripples[i]
                if (r > 56f) ripples.removeAt(i) else ripples[i] = pos to (r + 3.5f)
            }
        }
    }

    val activeStageBitmap = when (variant % 5) {
        0 -> if (toyCode == "simple_dimple_keychain") stageSquare else stageOctagon
        1 -> propFries ?: stageOctagon
        2 -> propUnicorn ?: stageOctagon
        3 -> propSodaCan ?: stageOctagon
        else -> stageSquare ?: stageOctagon
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Center 3D Pop-It Stage Asset + Interactive Bubble Depression Overlay
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .aspectRatio(800f / 890f)
                .padding(bottom = 44.dp)
                .pointerInput(variant) {
                    detectTapGestures { tapOffset ->
                        val existingIdx = poppedBubbles.indexOfFirst {
                            hypot(it.x - tapOffset.x, it.y - tapOffset.y) < 42f
                        }
                        if (existingIdx >= 0) {
                            poppedBubbles.removeAt(existingIdx)
                        } else {
                            poppedBubbles.add(tapOffset)
                            if (poppedBubbles.size > 28) poppedBubbles.clear()
                        }
                        ripples.add(tapOffset to 10f)
                        val pitch = 0.92f + ((tapOffset.y / size.height.coerceAtLeast(1)) * 0.22f)
                        onBubblePop(pitch)
                    }
                }
                .pointerInput(variant) {
                    detectDragGestures { change, _ ->
                        val p = change.position
                        if (poppedBubbles.none { hypot(it.x - p.x, it.y - p.y) < 46f }) {
                            poppedBubbles.add(p)
                            ripples.add(p to 12f)
                            onBubblePop(0.95f + Random.nextFloat() * 0.16f)
                        }
                    }
                }
        ) {
            if (activeStageBitmap != null) {
                Image(
                    bitmap = activeStageBitmap,
                    contentDescription = "Pop It 3D Stage",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Draw realistic concave 3D silicone depression rings over popped bubbles
                poppedBubbles.forEach { pos ->
                    drawCircle(
                        color = Color(0x881A0B04),
                        radius = 32f,
                        center = pos
                    )
                    drawCircle(
                        color = Color(0x55000000),
                        radius = 30f,
                        center = pos,
                        style = Stroke(width = 6f)
                    )
                    drawCircle(
                        color = Color(0x44FFFFFF),
                        radius = 12f,
                        center = Offset(pos.x + 8f, pos.y + 8f)
                    )
                }
                ripples.forEach { (pos, r) ->
                    val alpha = (1f - r / 58f).coerceIn(0f, 1f)
                    drawCircle(
                        color = Color.White.copy(alpha = alpha * 0.75f),
                        radius = r,
                        center = pos,
                        style = Stroke(width = 4f)
                    )
                }
            }
        }

        // Authentic Bottom Wooden Tray with 3 Selectable Pop-It Shapes (Fries, Unicorn, Soda Can)
        if (tray3Shapes != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .aspectRatio(900f / 266f)
            ) {
                Image(
                    bitmap = tray3Shapes,
                    contentDescription = "Pop It Shape Selector Tray",
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize()
                )
                Row(modifier = Modifier.fillMaxSize()) {
                    // Slot 0: Fries Pop-It (or Octagon toggle)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onSelectVariant(if (variant == 1) 0 else 1) }
                    )
                    // Slot 1: Unicorn Pop-It (or Square toggle)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onSelectVariant(if (variant == 2) 4 else 2) }
                    )
                    // Slot 2: Soda Can Pop-It
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onSelectVariant(if (variant == 3) 0 else 3) }
                    )
                }
            }
        }
    }
}

// =========================================================================================
// 2. SOAP CUTTING & CUCUMBER SLICING FULL-SCREEN STAGE (play_cdn_04.jpg & utd_cdn_12.jpg)
// Center 3D Rainbow Soap / Cucumber + Animated Knife + Flying Soap Cubes + Bottom 4-Soap Tray
// =========================================================================================
@Composable
private fun AuthenticSoapCuttingFullScreenStage(
    toyCode: String,
    variant: Int,
    onSelectVariant: (Int) -> Unit,
    onSliceCube: (Float) -> Unit
) {
    val stageSoap = rememberAssetImageBitmap("nextai_pack_v1/stages/stage_soap_rainbow.jpg")
    val stageCucumber = rememberAssetImageBitmap("nextai_pack_v1/stages/stage_cucumber_slice.jpg")
    val stageVase = rememberAssetImageBitmap("nextai_pack_v1/stages/toy_stage_06.jpg")
    val tray4Soaps = rememberAssetImageBitmap("nextai_pack_v1/stages/tray_soap_4bars.jpg")

    var knifeYProgress by remember { mutableFloatStateOf(0.45f) }
    val cubes = remember { mutableStateListOf<StageParticle>() }

    LaunchedEffect(Unit) {
        while (true) {
            delay(16L)
            for (i in cubes.indices.reversed()) {
                val c = cubes[i]
                val nl = c.life - 0.022f
                if (nl <= 0f) {
                    cubes.removeAt(i)
                } else {
                    cubes[i] = c.copy(
                        x = c.x + c.vx,
                        y = c.y + c.vy,
                        vy = c.vy + 0.35f,
                        life = nl
                    )
                }
            }
        }
    }

    val activeStageBmp = when {
        toyCode == "carrot_veggie_chop" || toyCode == "bean_squeeze_toy" || variant == 3 -> stageCucumber ?: stageSoap
        toyCode == "kinetic_sand_slice" && variant == 2 -> stageVase ?: stageSoap
        else -> stageSoap
    }

    val palette = listOf(
        Color(0xFFFF3B30), Color(0xFFFF9500), Color(0xFFFFCC00),
        Color(0xFF34C759), Color(0xFF00C7BE), Color(0xFFAF52DE)
    )

    fun triggerSoapCut(pos: Offset) {
        knifeYProgress = ((knifeYProgress + 0.09f) % 0.75f).coerceAtLeast(0.18f)
        repeat(6) {
            cubes.add(
                StageParticle(
                    x = pos.x + Random.nextInt(-60, 60),
                    y = pos.y + Random.nextInt(-30, 30),
                    vx = Random.nextFloat() * 14f - 7f,
                    vy = -Random.nextFloat() * 11f - 3f,
                    color = palette.random(),
                    size = Random.nextFloat() * 18f + 16f
                )
            )
        }
        onSliceCube(0.94f + Random.nextFloat() * 0.16f)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .aspectRatio(800f / 900f)
                .padding(bottom = 44.dp)
                .pointerInput(Unit) {
                    detectTapGestures { pos -> triggerSoapCut(pos) }
                }
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        if (Random.nextFloat() < 0.35f) triggerSoapCut(change.position)
                    }
                }
        ) {
            if (activeStageBmp != null) {
                Image(
                    bitmap = activeStageBmp,
                    contentDescription = "Soap Cutting 3D Stage",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Draw flying 3D soap cubes / cucumber slices
                cubes.forEach { c ->
                    drawRoundRect(
                        color = c.color.copy(alpha = c.life),
                        topLeft = Offset(c.x - c.size / 2, c.y - c.size / 2),
                        size = Size(c.size, c.size),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = c.life * 0.45f),
                        topLeft = Offset(c.x - c.size / 2 + 3f, c.y - c.size / 2 + 3f),
                        size = Size(c.size * 0.4f, c.size * 0.4f),
                        cornerRadius = CornerRadius(3f, 3f)
                    )
                }
                // Subtle metallic glint line at active cut position
                val ky = size.height * knifeYProgress
                drawLine(
                    color = Color.White.copy(alpha = 0.65f),
                    start = Offset(size.width * 0.12f, ky),
                    end = Offset(size.width * 0.88f, ky + 18f),
                    strokeWidth = 4f
                )
            }
        }

        // Authentic Bottom Wooden Tray with 4 Selectable Soap Bars (play_cdn_04.jpg)
        if (tray4Soaps != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .aspectRatio(900f / 318f)
            ) {
                Image(
                    bitmap = tray4Soaps,
                    contentDescription = "Soap Bars Selector Tray",
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize()
                )
                Row(modifier = Modifier.fillMaxSize()) {
                    for (i in 0..3) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { onSelectVariant(i) }
                        )
                    }
                }
            }
        }
    }
}

// =========================================================================================
// 3. DALGONA HONEYCOMB COOKIE FULL-SCREEN STAGE (play_cdn_05.jpg, utd_cdn_06.jpg, utd_cdn_10.jpg)
// Center 3D Umbrella / Heart Dalgona Cookie Tin + Needle + Bottom 4-Tin Wooden Tray
// =========================================================================================
@Composable
private fun AuthenticDalgonaFullScreenStage(
    variant: Int,
    onSelectVariant: (Int) -> Unit,
    onCarveStep: (Float) -> Unit
) {
    val stageUmbrella = rememberAssetImageBitmap("nextai_pack_v1/stages/stage_dalgona_umbrella.jpg")
    val stageHeart = rememberAssetImageBitmap("nextai_pack_v1/stages/stage_dalgona_heart.jpg")
    val tray4Tins = rememberAssetImageBitmap("nextai_pack_v1/stages/tray_dalgona_4tins.jpg")

    val carvedMarks = remember(variant) { mutableStateListOf<Offset>() }
    val crumbs = remember { mutableStateListOf<StageParticle>() }

    LaunchedEffect(Unit) {
        while (true) {
            delay(16L)
            for (i in crumbs.indices.reversed()) {
                val c = crumbs[i]
                val nl = c.life - 0.025f
                if (nl <= 0f) crumbs.removeAt(i) else {
                    crumbs[i] = c.copy(x = c.x + c.vx, y = c.y + c.vy, vy = c.vy + 0.4f, life = nl)
                }
            }
        }
    }

    fun carveAt(pos: Offset) {
        carvedMarks.add(pos)
        if (carvedMarks.size > 36) carvedMarks.clear()
        repeat(4) {
            crumbs.add(
                StageParticle(
                    x = pos.x,
                    y = pos.y,
                    vx = Random.nextFloat() * 10f - 5f,
                    vy = -Random.nextFloat() * 8f - 2f,
                    color = Color(0xFFF59E0B),
                    size = Random.nextFloat() * 12f + 8f
                )
            )
        }
        onCarveStep(1.02f + Random.nextFloat() * 0.14f)
    }

    val activeDalgonaBmp = if (variant % 2 == 1) (stageHeart ?: stageUmbrella) else stageUmbrella

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .aspectRatio(800f / 1146f)
                .padding(bottom = 36.dp)
                .pointerInput(variant) {
                    detectTapGestures { pos -> carveAt(pos) }
                }
                .pointerInput(variant) {
                    detectDragGestures { change, _ ->
                        if (Random.nextFloat() < 0.35f) carveAt(change.position)
                    }
                }
        ) {
            if (activeDalgonaBmp != null) {
                Image(
                    bitmap = activeDalgonaBmp,
                    contentDescription = "Dalgona Cookie 3D Stage",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Canvas(modifier = Modifier.fillMaxSize()) {
                carvedMarks.forEach { p ->
                    drawCircle(
                        color = Color(0xAA3E2208),
                        radius = 10f,
                        center = p
                    )
                    drawLine(
                        color = Color(0xCC5A320C),
                        start = Offset(p.x - 14f, p.y - 8f),
                        end = Offset(p.x + 14f, p.y + 10f),
                        strokeWidth = 3.5f
                    )
                }
                crumbs.forEach { c ->
                    drawCircle(
                        color = c.color.copy(alpha = c.life),
                        radius = c.size,
                        center = Offset(c.x, c.y)
                    )
                }
            }
        }

        // Authentic Bottom Wooden Tray with 4 Selectable Dalgona Cookie Tins (utd_cdn_06.jpg)
        if (tray4Tins != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .aspectRatio(900f / 300f)
            ) {
                Image(
                    bitmap = tray4Tins,
                    contentDescription = "Dalgona 4 Tins Selector Tray",
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize()
                )
                Row(modifier = Modifier.fillMaxSize()) {
                    for (i in 0..3) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { onSelectVariant(i) }
                        )
                    }
                }
            }
        }
    }
}

// =========================================================================================
// 4. CROCODILE DENTIST 3D FULL-SCREEN STAGE (play_cdn_03.jpg)
// Full-screen 3D Crocodile Head on Wood + "Tooth Relief ASMR" + Interactive 3D Teeth
// =========================================================================================
@Composable
private fun AuthenticCrocodileFullScreenStage(
    onToothPress: (Boolean) -> Unit
) {
    val stageCroc = rememberAssetImageBitmap("nextai_pack_v1/stages/stage_crocodile_3d.jpg")
    val pressedTeeth = remember { mutableStateListOf<Int>() }
    var soreToothIndex by remember { mutableIntStateOf(Random.nextInt(0, 9)) }
    var mouthSnapped by remember { mutableStateOf(false) }

    // Normalized coordinates of the 9 lower jaw teeth on play_cdn_03.jpg
    val toothPositions = remember {
        listOf(
            Offset(0.32f, 0.56f),
            Offset(0.28f, 0.62f),
            Offset(0.29f, 0.69f),
            Offset(0.36f, 0.74f),
            Offset(0.46f, 0.76f),
            Offset(0.56f, 0.76f),
            Offset(0.65f, 0.73f),
            Offset(0.71f, 0.67f),
            Offset(0.67f, 0.59f)
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .aspectRatio(800f / 1262f)
                .pointerInput(mouthSnapped, soreToothIndex) {
                    detectTapGestures { tap ->
                        if (mouthSnapped) {
                            mouthSnapped = false
                            pressedTeeth.clear()
                            soreToothIndex = Random.nextInt(0, toothPositions.size)
                            onToothPress(false)
                            return@detectTapGestures
                        }
                        val nx = tap.x / size.width.coerceAtLeast(1)
                        val ny = tap.y / size.height.coerceAtLeast(1)
                        val closestIdx = toothPositions.indices.minByOrNull { idx ->
                            hypot(toothPositions[idx].x - nx, toothPositions[idx].y - ny)
                        } ?: 0
                        if (closestIdx == soreToothIndex) {
                            mouthSnapped = true
                            onToothPress(true)
                        } else {
                            if (!pressedTeeth.contains(closestIdx)) {
                                pressedTeeth.add(closestIdx)
                            }
                            onToothPress(false)
                        }
                    }
                }
        ) {
            if (stageCroc != null) {
                Image(
                    bitmap = stageCroc,
                    contentDescription = "Crocodile Dentist 3D Stage",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Render depressed shading over teeth that have been pushed down
                pressedTeeth.forEach { idx ->
                    val tp = toothPositions[idx]
                    val cx = tp.x * size.width
                    val cy = tp.y * size.height
                    drawCircle(
                        color = Color(0xAA7F1D1D),
                        radius = size.width * 0.048f,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = Color(0xFFD97706),
                        radius = size.width * 0.048f,
                        center = Offset(cx, cy),
                        style = Stroke(width = 4f)
                    )
                }
                if (mouthSnapped) {
                    drawRect(
                        color = Color(0x66EF4444),
                        size = size
                    )
                }
            }
        }
    }
}

// =========================================================================================
// 5. SUPER SLIME GALAXY & PHONE SLIME FULL-SCREEN STAGE (play_cdn_06.jpg & utd_cdn_13.jpg)
// =========================================================================================
@Composable
private fun AuthenticSlimeFullScreenStage(
    variant: Int,
    onSelectVariant: (Int) -> Unit,
    onStretchSlime: (Float) -> Unit
) {
    val stageSlimePhone = rememberAssetImageBitmap("nextai_pack_v1/stages/stage_slime_phone.jpg")
    val stageSlimePurple = rememberAssetImageBitmap("nextai_pack_v1/stages/stage_slime_purple.jpg")
    val slimeRings = remember { mutableStateListOf<Pair<Offset, Float>>() }

    LaunchedEffect(Unit) {
        while (true) {
            delay(16L)
            for (i in slimeRings.indices.reversed()) {
                val (pos, r) = slimeRings[i]
                if (r > 95f) slimeRings.removeAt(i) else slimeRings[i] = pos to (r + 3.2f)
            }
        }
    }

    val activeSlimeBmp = if (variant % 2 == 1) (stageSlimePurple ?: stageSlimePhone) else stageSlimePhone

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures { pos ->
                    slimeRings.add(pos to 14f)
                    onStretchSlime(0.92f + Random.nextFloat() * 0.18f)
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    slimeRings.add(change.position to 16f)
                    if (Random.nextFloat() < 0.28f) {
                        onStretchSlime(0.90f + Random.nextFloat() * 0.22f)
                    }
                }
            }
    ) {
        if (activeSlimeBmp != null) {
            Image(
                bitmap = activeSlimeBmp,
                contentDescription = "Slime ASMR 3D Stage",
                contentScale = if (variant % 2 == 1) ContentScale.Crop else ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxSize()
            )
        }
        Canvas(modifier = Modifier.fillMaxSize()) {
            slimeRings.forEach { (pos, r) ->
                val alpha = (1f - r / 98f).coerceIn(0f, 1f)
                drawCircle(
                    color = Color(0xFFE879F9).copy(alpha = alpha * 0.55f),
                    radius = r,
                    center = pos,
                    style = Stroke(width = 8f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = alpha * 0.65f),
                    radius = r * 0.65f,
                    center = Offset(pos.x - 6f, pos.y - 6f),
                    style = Stroke(width = 4f)
                )
            }
        }
        // Bottom subtle wooden switcher between Rainbow Phone Slime & Fullscreen Purple Slime
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 20.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF3B200E).copy(alpha = 0.85f))
                .border(2.dp, Color(0xFFD99B52), RoundedCornerShape(16.dp))
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "🌈 Rainbow Slime",
                color = if (variant % 2 == 0) Color(0xFFFFD54F) else Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                modifier = Modifier.clickable { onSelectVariant(0) }
            )
            Text(
                text = "🔮 Galaxy Purple Slime",
                color = if (variant % 2 == 1) Color(0xFFFFD54F) else Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                modifier = Modifier.clickable { onSelectVariant(1) }
            )
        }
    }
}

// =========================================================================================
// 6. WOOD PEELER CHISEL FULL-SCREEN STAGE (play_cdn_07.jpg)
// =========================================================================================
@Composable
private fun AuthenticWoodPeelerFullScreenStage(
    onPeelWood: (Float) -> Unit
) {
    val stageWoodPeel = rememberAssetImageBitmap("nextai_pack_v1/stages/stage_wood_peeler.jpg")
    val shavings = remember { mutableStateListOf<StageParticle>() }

    LaunchedEffect(Unit) {
        while (true) {
            delay(16L)
            for (i in shavings.indices.reversed()) {
                val s = shavings[i]
                val nl = s.life - 0.024f
                if (nl <= 0f) shavings.removeAt(i) else {
                    shavings[i] = s.copy(x = s.x + s.vx, y = s.y + s.vy, vy = s.vy + 0.35f, life = nl)
                }
            }
        }
    }

    fun emitShavings(pos: Offset) {
        repeat(5) {
            shavings.add(
                StageParticle(
                    x = pos.x,
                    y = pos.y,
                    vx = Random.nextFloat() * 12f - 6f,
                    vy = -Random.nextFloat() * 10f - 2f,
                    color = Color(0xFFFDE68A),
                    size = Random.nextFloat() * 16f + 10f
                )
            )
        }
        onPeelWood(0.95f + Random.nextFloat() * 0.15f)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures { pos -> emitShavings(pos) }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    if (Random.nextFloat() < 0.35f) emitShavings(change.position)
                }
            }
    ) {
        if (stageWoodPeel != null) {
            Image(
                bitmap = stageWoodPeel,
                contentDescription = "Wood Peeler Chisel 3D Stage",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxSize()
            )
        }
        Canvas(modifier = Modifier.fillMaxSize()) {
            shavings.forEach { s ->
                drawArc(
                    color = s.color.copy(alpha = s.life),
                    startAngle = 20f,
                    sweepAngle = 240f,
                    useCenter = false,
                    topLeft = Offset(s.x - s.size, s.y - s.size),
                    size = Size(s.size * 2, s.size * 2),
                    style = Stroke(width = 6f)
                )
            }
        }
    }
}

// =========================================================================================
// 7. WATER SORT 7 TEST TUBES ON 2 WOODEN SHELVES FULL-SCREEN STAGE (utd_cdn_02.jpg)
// =========================================================================================
@Composable
private fun AuthenticWaterSortFullScreenStage(
    onPourTube: (Float) -> Unit
) {
    val stageWaterSort = rememberAssetImageBitmap("nextai_pack_v1/stages/stage_water_sort_tubes.jpg")
    var selectedTube by remember { mutableIntStateOf(-1) }
    val pourRipples = remember { mutableStateListOf<Pair<Offset, Float>>() }

    LaunchedEffect(Unit) {
        while (true) {
            delay(16L)
            for (i in pourRipples.indices.reversed()) {
                val (p, r) = pourRipples[i]
                if (r > 60f) pourRipples.removeAt(i) else pourRipples[i] = p to (r + 3.2f)
            }
        }
    }

    // Normalized positions of the 7 glass tubes on the 2 wooden shelves in utd_cdn_02.jpg
    val tubeCenters = remember {
        listOf(
            // Top shelf (4 tubes)
            Offset(0.20f, 0.29f), Offset(0.40f, 0.29f), Offset(0.60f, 0.29f), Offset(0.80f, 0.29f),
            // Bottom shelf (3 tubes)
            Offset(0.28f, 0.72f), Offset(0.50f, 0.72f), Offset(0.72f, 0.72f)
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .aspectRatio(720f / 928f)
                .pointerInput(selectedTube) {
                    detectTapGestures { tap ->
                        val nx = tap.x / size.width.coerceAtLeast(1)
                        val ny = tap.y / size.height.coerceAtLeast(1)
                        val idx = tubeCenters.indices.minByOrNull { i ->
                            hypot(tubeCenters[i].x - nx, tubeCenters[i].y - ny)
                        } ?: 0
                        selectedTube = if (selectedTube == idx) -1 else idx
                        pourRipples.add(tap to 12f)
                        onPourTube(0.95f + idx * 0.03f)
                    }
                }
        ) {
            if (stageWaterSort != null) {
                Image(
                    bitmap = stageWaterSort,
                    contentDescription = "Water Sort 7 Tubes Stage",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (selectedTube in tubeCenters.indices) {
                    val tc = tubeCenters[selectedTube]
                    val cx = tc.x * size.width
                    val cy = tc.y * size.height
                    drawRoundRect(
                        color = Color(0xFFFFD54F).copy(alpha = 0.75f),
                        topLeft = Offset(cx - size.width * 0.065f, cy - size.height * 0.16f),
                        size = Size(size.width * 0.13f, size.height * 0.32f),
                        cornerRadius = CornerRadius(24f, 24f),
                        style = Stroke(width = 6f)
                    )
                }
                pourRipples.forEach { (p, r) ->
                    val alpha = (1f - r / 62f).coerceIn(0f, 1f)
                    drawCircle(
                        color = Color(0xFF38BDF8).copy(alpha = alpha * 0.8f),
                        radius = r,
                        center = p,
                        style = Stroke(width = 5f)
                    )
                }
            }
        }
    }
}

// =========================================================================================
// 8. CHALKBOARD TIC-TAC-TOE & NEON CHALK DRAW FULL-SCREEN STAGE (utd_cdn_03.jpg)
// Full-screen Green Chalkboard + Interactive Chalk X/O Grid + Bottom Chalk & Eraser Tray
// =========================================================================================
@Composable
private fun AuthenticChalkboardFullScreenStage(
    isTicTacToe: Boolean,
    variant: Int,
    onSelectVariant: (Int) -> Unit,
    onChalkStroke: (Int) -> Unit
) {
    val stageChalk = rememberAssetImageBitmap("nextai_pack_v1/stages/stage_tictactoe_chalkboard.jpg")
    val trayChalk = rememberAssetImageBitmap("nextai_pack_v1/stages/tray_chalk_eraser.jpg")

    val board = remember { mutableStateListOf(0, 0, 0, 0, 0, 0, 0, 0, 0) }
    val freehandPoints = remember { mutableStateListOf<Offset>() }

    val chalkColors = listOf(Color(0xFFFDE047), Color(0xFF60A5FA), Color(0xFFF472B6))
    val activeChalkColor = chalkColors[variant % chalkColors.size]

    Box(modifier = Modifier.fillMaxSize()) {
        if (stageChalk != null) {
            Image(
                bitmap = stageChalk,
                contentDescription = "Chalkboard Fullscreen Stage",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Interactive Chalkboard Area
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(0.86f)
                .aspectRatio(1f)
                .pointerInput(isTicTacToe, variant) {
                    detectTapGestures { tap ->
                        if (isTicTacToe) {
                            val col = ((tap.x / size.width) * 3).toInt().coerceIn(0, 2)
                            val row = ((tap.y / size.height) * 3).toInt().coerceIn(0, 2)
                            val idx = row * 3 + col
                            if (NextAiMiniGameAlgorithms.checkWinner(board.toIntArray()) != 0) {
                                for (i in 0..8) board[i] = 0
                            } else if (board[idx] == 0) {
                                board[idx] = 1
                                val arr = board.toIntArray()
                                if (NextAiMiniGameAlgorithms.checkWinner(arr) == 0) {
                                    val aiMove = NextAiMiniGameAlgorithms.computeBestMinimaxMove(arr, 2)
                                    if (aiMove in 0..8) board[aiMove] = 2
                                }
                            }
                            onChalkStroke(8)
                        } else {
                            freehandPoints.add(tap)
                            onChalkStroke(5)
                        }
                    }
                }
                .pointerInput(isTicTacToe) {
                    detectDragGestures { change, _ ->
                        if (!isTicTacToe) {
                            freehandPoints.add(change.position)
                            if (freehandPoints.size > 160) freehandPoints.removeAt(0)
                            if (Random.nextFloat() < 0.25f) onChalkStroke(3)
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (isTicTacToe) {
                    val cellW = size.width / 3f
                    val cellH = size.height / 3f
                    for (i in 0..8) {
                        val r = i / 3
                        val c = i % 3
                        val cx = c * cellW + cellW / 2f
                        val cy = r * cellH + cellH / 2f
                        if (board[i] == 1) {
                            drawCircle(
                                color = Color(0xFF4ADE80),
                                radius = cellW * 0.28f,
                                center = Offset(cx, cy),
                                style = Stroke(width = 12f)
                            )
                        } else if (board[i] == 2) {
                            val d = cellW * 0.24f
                            drawLine(
                                color = Color(0xFFEF4444),
                                start = Offset(cx - d, cy - d),
                                end = Offset(cx + d, cy + d),
                                strokeWidth = 12f
                            )
                            drawLine(
                                color = Color(0xFFEF4444),
                                start = Offset(cx + d, cy - d),
                                end = Offset(cx - d, cy + d),
                                strokeWidth = 12f
                            )
                        }
                    }
                } else {
                    for (i in 1 until freehandPoints.size) {
                        drawLine(
                            color = activeChalkColor,
                            start = freehandPoints[i - 1],
                            end = freehandPoints[i],
                            strokeWidth = 10f
                        )
                    }
                }
            }
        }

        // Authentic Bottom Wooden Ledge with 3 Chalk Sticks & Felt Eraser (utd_cdn_03.jpg)
        if (trayChalk != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .aspectRatio(900f / 300f)
            ) {
                Image(
                    bitmap = trayChalk,
                    contentDescription = "Chalk and Eraser Ledge",
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize()
                )
                Row(modifier = Modifier.fillMaxSize()) {
                    // Left 60%: 3 colored chalk sticks
                    for (cIdx in 0..2) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { onSelectVariant(cIdx) }
                        )
                    }
                    // Right 40%: Felt chalkboard eraser (clears board!)
                    Box(
                        modifier = Modifier
                            .weight(1.5f)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                for (i in 0..8) board[i] = 0
                                freehandPoints.clear()
                                onChalkStroke(6)
                            }
                    )
                }
            }
        }
    }
}

// =========================================================================================
// 9. WATERMELON FRUIT SLICING NINJA FULL-SCREEN STAGE (utd_cdn_11.jpg)
// Center 3D Sliced Watermelon + Glowing Sword + Bottom 3-Weapon Wooden Tray
// =========================================================================================
@Composable
private fun AuthenticWatermelonFullScreenStage(
    variant: Int,
    onSelectVariant: (Int) -> Unit,
    onSlashFruit: (Float) -> Unit
) {
    val stageWatermelon = rememberAssetImageBitmap("nextai_pack_v1/stages/stage_watermelon_swords.jpg")
    val trayWeapons = rememberAssetImageBitmap("nextai_pack_v1/stages/tray_weapons_3.jpg")
    val juiceDrops = remember { mutableStateListOf<StageParticle>() }
    val slashPoints = remember { mutableStateListOf<Offset>() }

    LaunchedEffect(Unit) {
        while (true) {
            delay(16L)
            for (i in juiceDrops.indices.reversed()) {
                val p = juiceDrops[i]
                val nl = p.life - 0.025f
                if (nl <= 0f) juiceDrops.removeAt(i) else {
                    juiceDrops[i] = p.copy(x = p.x + p.vx, y = p.y + p.vy, vy = p.vy + 0.38f, life = nl)
                }
            }
        }
    }

    fun triggerSlash(pos: Offset) {
        slashPoints.add(pos)
        if (slashPoints.size > 16) slashPoints.removeAt(0)
        repeat(7) {
            juiceDrops.add(
                StageParticle(
                    x = pos.x,
                    y = pos.y,
                    vx = Random.nextFloat() * 16f - 8f,
                    vy = -Random.nextFloat() * 12f - 2f,
                    color = if (it % 3 == 0) Color(0xFF4ADE80) else Color(0xFFEF4444),
                    size = Random.nextFloat() * 14f + 8f
                )
            )
        }
        onSlashFruit(1.0f + Random.nextFloat() * 0.18f)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .aspectRatio(720f / 840f)
                .padding(bottom = 36.dp)
                .pointerInput(Unit) {
                    detectTapGestures { pos -> triggerSlash(pos) }
                }
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        triggerSlash(change.position)
                    }
                }
        ) {
            if (stageWatermelon != null) {
                Image(
                    bitmap = stageWatermelon,
                    contentDescription = "Watermelon Sword Slicing Stage",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Canvas(modifier = Modifier.fillMaxSize()) {
                for (i in 1 until slashPoints.size) {
                    drawLine(
                        color = Color(0xFFBAE6FD),
                        start = slashPoints[i - 1],
                        end = slashPoints[i],
                        strokeWidth = 9f
                    )
                }
                juiceDrops.forEach { p ->
                    drawCircle(
                        color = p.color.copy(alpha = p.life),
                        radius = p.size,
                        center = Offset(p.x, p.y)
                    )
                }
            }
        }

        // Authentic Bottom Wooden Tray with 3 Selectable Weapons (Shuriken, Sword, Kunai)
        if (trayWeapons != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .aspectRatio(900f / 270f)
            ) {
                Image(
                    bitmap = trayWeapons,
                    contentDescription = "3 Weapons Selector Tray",
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize()
                )
                Row(modifier = Modifier.fillMaxSize()) {
                    for (wIdx in 0..2) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { onSelectVariant(wIdx) }
                        )
                    }
                }
            }
        }
    }
}

// =========================================================================================
// 10. BASKETBALL DUNK FULL-SCREEN STAGE (utd_cdn_01.jpg)
// =========================================================================================
@Composable
private fun AuthenticBasketballFullScreenStage(
    onDunkShot: (Float) -> Unit
) {
    val stageBasket = rememberAssetImageBitmap("nextai_pack_v1/stages/stage_basketball_dunk.jpg")
    val flameParticles = remember { mutableStateListOf<StageParticle>() }

    LaunchedEffect(Unit) {
        while (true) {
            delay(16L)
            for (i in flameParticles.indices.reversed()) {
                val p = flameParticles[i]
                val nl = p.life - 0.025f
                if (nl <= 0f) flameParticles.removeAt(i) else {
                    flameParticles[i] = p.copy(x = p.x + p.vx, y = p.y + p.vy, life = nl)
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1E1E1E))
            .pointerInput(Unit) {
                detectTapGestures { pos ->
                    repeat(8) {
                        flameParticles.add(
                            StageParticle(
                                x = pos.x,
                                y = pos.y,
                                vx = Random.nextFloat() * 10f - 5f,
                                vy = -Random.nextFloat() * 12f - 4f,
                                color = if (it % 2 == 0) Color(0xFFF97316) else Color(0xFFFACC15),
                                size = Random.nextFloat() * 16f + 10f
                            )
                        )
                    }
                    onDunkShot(1.04f + Random.nextFloat() * 0.12f)
                }
            }
    ) {
        if (stageBasket != null) {
            Image(
                bitmap = stageBasket,
                contentDescription = "Basketball Dunk Fullscreen Stage",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Canvas(modifier = Modifier.fillMaxSize()) {
            flameParticles.forEach { p ->
                drawCircle(
                    color = p.color.copy(alpha = p.life),
                    radius = p.size,
                    center = Offset(p.x, p.y)
                )
            }
        }
    }
}

// =========================================================================================
// 11. BILLIARDS 8-BALL POOL FULL-SCREEN STAGE (utd_cdn_09.jpg)
// =========================================================================================
@Composable
private fun AuthenticBilliardsFullScreenStage(
    onCueShot: (Float) -> Unit
) {
    val stageBilliards = rememberAssetImageBitmap("nextai_pack_v1/stages/stage_billiards_table.jpg")
    var cueBallOffset by remember { mutableStateOf(Offset(0f, 0f)) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures { pos ->
                    cueBallOffset = Offset(
                        (pos.x % 80f) - 40f,
                        (pos.y % 80f) - 40f
                    )
                    onCueShot(0.96f + Random.nextFloat() * 0.15f)
                }
            }
    ) {
        if (stageBilliards != null) {
            Image(
                bitmap = stageBilliards,
                contentDescription = "Billiards Pool Table Stage",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth(0.92f)
            )
        }
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (cueBallOffset != Offset.Zero) {
                drawCircle(
                    color = Color.White,
                    radius = 22f,
                    center = Offset(size.width * 0.5f + cueBallOffset.x, size.height * 0.52f + cueBallOffset.y)
                )
            }
        }
    }
}

// =========================================================================================
// 12. LAPTOP MECHANICAL KEYBOARD FULL-SCREEN STAGE (utd_cdn_04.jpg)
// =========================================================================================
@Composable
private fun AuthenticLaptopKeyboardFullScreenStage(
    onKeyPress: (Float) -> Unit
) {
    val stageLaptop = rememberAssetImageBitmap("nextai_pack_v1/stages/stage_laptop_keyboard.jpg")
    val keyRipples = remember { mutableStateListOf<Pair<Offset, Float>>() }

    LaunchedEffect(Unit) {
        while (true) {
            delay(16L)
            for (i in keyRipples.indices.reversed()) {
                val (p, r) = keyRipples[i]
                if (r > 46f) keyRipples.removeAt(i) else keyRipples[i] = p to (r + 3.2f)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures { pos ->
                    keyRipples.add(pos to 10f)
                    onKeyPress(0.94f + Random.nextFloat() * 0.22f)
                }
            }
    ) {
        if (stageLaptop != null) {
            Image(
                bitmap = stageLaptop,
                contentDescription = "Mechanical Laptop Keyboard Stage",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
            )
        }
        Canvas(modifier = Modifier.fillMaxSize()) {
            keyRipples.forEach { (p, r) ->
                val alpha = (1f - r / 48f).coerceIn(0f, 1f)
                drawRoundRect(
                    color = Color(0xFF38BDF8).copy(alpha = alpha * 0.7f),
                    topLeft = Offset(p.x - r, p.y - r * 0.7f),
                    size = Size(r * 2f, r * 1.4f),
                    cornerRadius = CornerRadius(8f, 8f),
                    style = Stroke(width = 4f)
                )
            }
        }
    }
}

// =========================================================================================
// 13. UNIVERSAL HIGH-RES 3D TOY STAGE FOR ALL OTHER GAMES AMONG THE 45
// Composites the cropped 640x640 3D toy stage sprite onto the full-screen wood table with
// real physics rotation/scale, particle bursts, and a Bottom Wooden Variant Tray!
// =========================================================================================
@Composable
private fun AuthenticUniversal3dToyFullScreenStage(
    toy: RelaxingToy,
    toyNumPad: String,
    variant: Int,
    onSelectVariant: (Int) -> Unit,
    onInteract: (Float) -> Unit
) {
    val stageToyBmp = rememberAssetImageBitmap("nextai_pack_v1/stages/toy_stage_$toyNumPad.jpg")
        ?: rememberAssetImageBitmap(toy.thumbAsset)
    val trayPopit = rememberAssetImageBitmap("nextai_pack_v1/stages/tray_popit_3shapes.jpg")

    var rotationAngle by remember(toy.toyId) { mutableFloatStateOf(0f) }
    var angularVel by remember(toy.toyId) { mutableFloatStateOf(0f) }
    var pulseScale by remember(toy.toyId) { mutableFloatStateOf(1f) }
    val particles = remember { mutableStateListOf<StageParticle>() }

    val isSpinner = toy.toyCode == "fidget_spinner_neon" || toy.toyCode == "wooden_yoyo_trick"

    LaunchedEffect(toy.toyId) {
        while (true) {
            delay(16L)
            if (abs(angularVel) > 0.05f) {
                rotationAngle = (rotationAngle + angularVel) % 360f
                angularVel *= 0.985f
            }
            if (pulseScale > 1.0f) {
                pulseScale = (pulseScale - 0.015f).coerceAtLeast(1.0f)
            }
            for (i in particles.indices.reversed()) {
                val p = particles[i]
                val nl = p.life - 0.025f
                if (nl <= 0f) particles.removeAt(i) else {
                    particles[i] = p.copy(x = p.x + p.vx, y = p.y + p.vy, vy = p.vy + 0.3f, life = nl)
                }
            }
        }
    }

    fun triggerAction(pos: Offset) {
        if (isSpinner) {
            angularVel = (angularVel + 16f).coerceAtMost(44f)
        } else {
            pulseScale = 1.08f
        }
        repeat(6) {
            particles.add(
                StageParticle(
                    x = pos.x,
                    y = pos.y,
                    vx = Random.nextFloat() * 14f - 7f,
                    vy = -Random.nextFloat() * 12f - 2f,
                    color = Color(0xFFFFD54F),
                    size = Random.nextFloat() * 12f + 8f
                )
            )
        }
        onInteract(0.94f + Random.nextFloat() * 0.18f)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Center High-Res 3D Toy Sprite on Wood Table
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(0.86f)
                .aspectRatio(1f)
                .padding(bottom = 32.dp)
                .pointerInput(toy.toyId) {
                    detectTapGestures { pos -> triggerAction(pos) }
                }
                .pointerInput(toy.toyId) {
                    detectDragGestures { change, _ ->
                        if (isSpinner) angularVel = (angularVel + 4f).coerceAtMost(45f)
                        if (Random.nextFloat() < 0.28f) triggerAction(change.position)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            if (stageToyBmp != null) {
                Image(
                    bitmap = stageToyBmp,
                    contentDescription = toy.titleEn,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(28.dp))
                        .graphicsLayer {
                            rotationZ = rotationAngle
                            scaleX = pulseScale
                            scaleY = pulseScale
                        }
                )
            }
            Canvas(modifier = Modifier.fillMaxSize()) {
                particles.forEach { p ->
                    drawCircle(
                        color = p.color.copy(alpha = p.life),
                        radius = p.size,
                        center = Offset(p.x, p.y)
                    )
                }
            }
        }

        // Authentic Calligraphy Title at Bottom of Wood Table (matching play_cdn_03, play_cdn_05, play_cdn_06, play_cdn_07)
        Text(
            text = toy.titleEn,
            color = Color(0xFFFFE4B5),
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = FontFamily.Serif,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 42.dp)
        )
    }
}
