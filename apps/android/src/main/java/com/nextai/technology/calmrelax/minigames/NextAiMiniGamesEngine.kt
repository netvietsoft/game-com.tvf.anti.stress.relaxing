package com.nextai.technology.calmrelax.minigames

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nextai.technology.calmrelax.data.model.RelaxingToy
import com.nextai.technology.calmrelax.media.NextAiAsmrAudioEngine
import com.nextai.technology.calmrelax.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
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

@Composable
fun NextAiInteractiveToyStage(
    toy: RelaxingToy,
    audioEngine: NextAiAsmrAudioEngine,
    soundEnabled: Boolean,
    hapticEnabled: Boolean,
    onInteractionPoints: (Int) -> Unit
) {
    val thumbBitmap = rememberAssetImageBitmap(toy.thumbAsset)
    val woodWoodBg = Brush.verticalGradient(
        colors = listOf(Color(0xFF7B4A22), Color(0xFF5A3314), Color(0xFF42240C))
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(woodWoodBg)
            .border(3.dp, Color(0xFFC88A4B), RoundedCornerShape(20.dp))
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Wooden Stage Top Bar with 3D Toy Thumbnail Preview & Audio Bank Status
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF3A1F0B).copy(alpha = 0.85f))
                .border(1.dp, Color(0xFFD99B52).copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (thumbBitmap != null) {
                Image(
                    bitmap = thumbBitmap,
                    contentDescription = toy.titleVi,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(2.dp, Color(0xFFFFD54F), RoundedCornerShape(12.dp))
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Game #${toy.toyId} • ${toy.titleVi}",
                    color = Color(0xFFFFF8E7),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp
                )
                Text(
                    text = "${toy.titleEn} • ${toy.physicsMode}",
                    color = Color(0xFFE6C29F),
                    fontSize = 11.sp
                )
                Text(
                    text = "🔊 Bank: ${toy.asmrSoundBank} (44.1kHz PCM)",
                    color = Color(0xFFFFD54F),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (toy.toyCode) {
            // 1. Tactile Fidget & Pop-It family (9 toys)
            "popit_rainbow_3d", "bubble_wrap_pop", "simple_dimple_keychain", "bean_squeeze_toy", "sequin_heart_flip" ->
                PopItAndFidgetStage(toy, audioEngine, soundEnabled, hapticEnabled, onInteractionPoints)
            "money_gun_shooter" ->
                MoneyGunShooterStage(toy, audioEngine, soundEnabled, hapticEnabled, onInteractionPoints)
            "time_bomb_defuse" ->
                TimeBombDefuseStage(toy, audioEngine, soundEnabled, hapticEnabled, onInteractionPoints)
            "fidget_spinner_neon", "zen_mech_switch", "claw_machine_plush" ->
                MechanicalAndSpinnerStage(toy, audioEngine, soundEnabled, hapticEnabled, onInteractionPoints)

            // 2. ASMR Slicing, Carving & Crushing family (10 toys)
            "dalgona_cookie_carve" ->
                DalgonaCookieCarveStage(toy, audioEngine, soundEnabled, hapticEnabled, onInteractionPoints)
            "soap_cutting_asmr", "kinetic_sand_slice", "hydraulic_press_3d", "shredder_machine_asmr",
            "glass_bulb_smash", "wood_bark_peeler", "watermelon_sword_slice", "carrot_veggie_chop", "broken_screen_crack" ->
                SlicingAndCrushingStage(toy, audioEngine, soundEnabled, hapticEnabled, onInteractionPoints)

            // 3. Slime, Fluid & DIY Sculpting family (5 toys)
            "water_sort_tubes" ->
                WaterSortTubesStage(toy, audioEngine, soundEnabled, hapticEnabled, onInteractionPoints)
            "super_slime_galaxy", "magic_fluid_pond", "ice_cream_swirl_diy", "pottery_clay_wheel" ->
                SlimeAndFluidStage(toy, audioEngine, soundEnabled, hapticEnabled, onInteractionPoints)

            // 4. Musical Zen & Glow Drawing family (8 toys)
            "kalimba_zen_bowl", "bamboo_xylophone", "rain_thunder_soundboard", "mini_piano_keyboard", "newtons_cradle_balls" ->
                ZenInstrumentStage(toy, audioEngine, soundEnabled, hapticEnabled, onInteractionPoints)
            "one_line_glow_puzzle", "draw_one_part_puzzle", "chalkboard_neon_draw", "draw_save_stickman" ->
                GlowAndChalkDrawingStage(toy, audioEngine, soundEnabled, hapticEnabled, onInteractionPoints)

            // 5. 2P & Arcade Physics family (13 toys)
            "tic_tac_toe_wooden" ->
                WoodenTicTacToeStage(toy, audioEngine, soundEnabled, hapticEnabled, onInteractionPoints)
            "crocodile_dentist" ->
                CrocodileDentistStage(toy, audioEngine, soundEnabled, hapticEnabled, onInteractionPoints)
            "merge_2048_cubes", "block_puzzle_jewel" ->
                Merge2048AndBlockStage(toy, audioEngine, soundEnabled, hapticEnabled, onInteractionPoints)
            "knife_hit_wood_target" ->
                KnifeHitWoodTargetStage(toy, audioEngine, soundEnabled, hapticEnabled, onInteractionPoints)
            "air_hockey_glow", "mr_bullet_ricochet", "cup_pong_trickshot", "bowling_3d_strike",
            "billiards_8ball_pool", "dunk_basketball_shot" ->
                GlowAirHockeyAndArcadeStage(toy, audioEngine, soundEnabled, hapticEnabled, onInteractionPoints)

            else ->
                PopItAndFidgetStage(toy, audioEngine, soundEnabled, hapticEnabled, onInteractionPoints)
        }
    }
}

@Composable
private fun PopItAndFidgetStage(
    toy: RelaxingToy,
    audio: NextAiAsmrAudioEngine,
    sound: Boolean,
    haptic: Boolean,
    onPoints: (Int) -> Unit
) {
    val gridSize = when (toy.toyCode) {
        "simple_dimple_keychain" -> 3
        "bean_squeeze_toy" -> 4
        else -> 6
    }
    val total = gridSize * gridSize
    val popped = remember(toy.toyCode) { mutableStateListOf<Boolean>().apply { repeat(total) { add(false) } } }
    var flipCount by remember { mutableIntStateOf(0) }

    Text(
        text = "${toy.titleVi} — Đã bấm: ${popped.count { it }}/$total (Lật bàn: $flipCount)",
        color = Color(0xFFFFE082),
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp
    )
    Spacer(modifier = Modifier.height(10.dp))

    for (r in 0 until gridSize) {
        val rowColor = PopItRainbowColors[r % PopItRainbowColors.size]
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            for (c in 0 until gridSize) {
                val idx = r * gridSize + c
                val isPopped = popped[idx]
                Box(
                    modifier = Modifier
                        .size(if (gridSize <= 4) 64.dp else 44.dp)
                        .padding(3.dp)
                        .clip(CircleShape)
                        .background(if (isPopped) rowColor.copy(alpha = 0.28f) else rowColor)
                        .border(2.dp, Color.White.copy(alpha = if (isPopped) 0.25f else 0.75f), CircleShape)
                        .clickable {
                            popped[idx] = !popped[idx]
                            audio.playToyAssetSound(toy.wavAsset, 240f + r * 28f, sound, haptic)
                            onPoints(2)
                            if (popped.all { it }) {
                                flipCount++
                                for (k in 0 until total) popped[k] = false
                                audio.playSingingBowl432Hz(sound, haptic)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isPopped) "✓" else "●",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun DalgonaCookieCarveStage(
    toy: RelaxingToy,
    audio: NextAiAsmrAudioEngine,
    sound: Boolean,
    haptic: Boolean,
    onPoints: (Int) -> Unit
) {
    val totalPins = 16
    val carved = remember(toy.toyCode) { mutableStateListOf<Boolean>().apply { repeat(totalPins) { add(false) } } }
    var cookiesCompleted by remember { mutableIntStateOf(0) }
    val pct = NextAiMiniGameAlgorithms.dalgonaCarveCompletionPercent(carved.count { it }, totalPins)

    Text(
        text = "🍪 Tách Kẹo Đường Dalgona — Đã khắc kim: $pct% (Hoàn thành: $cookiesCompleted)",
        color = Color(0xFFFFD54F),
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp
    )
    Spacer(modifier = Modifier.height(10.dp))

    Box(
        modifier = Modifier
            .size(210.dp)
            .clip(CircleShape)
            .background(Brush.radialGradient(listOf(Color(0xFFFFCA28), Color(0xFFE68A00))))
            .border(5.dp, Color(0xFFB0BEC5), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            for (r in 0..3) {
                Row {
                    for (c in 0..3) {
                        val idx = r * 4 + c
                        val done = carved[idx]
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .padding(3.dp)
                                .clip(CircleShape)
                                .background(if (done) Color(0xFF4E342E) else Color(0xFFFFE082))
                                .border(1.5.dp, Color(0xFF8D4E00), CircleShape)
                                .clickable {
                                    if (!carved[idx]) {
                                        carved[idx] = true
                                        audio.playToyAssetSound(toy.wavAsset, 680f, sound, haptic)
                                        onPoints(4)
                                        if (carved.all { it }) {
                                            cookiesCompleted++
                                            for (k in 0 until totalPins) carved[k] = false
                                            audio.playSingingBowl432Hz(sound, haptic)
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(if (done) "✨" else "🪡", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MoneyGunShooterStage(
    toy: RelaxingToy,
    audio: NextAiAsmrAudioEngine,
    sound: Boolean,
    haptic: Boolean,
    onPoints: (Int) -> Unit
) {
    var billsFired by remember { mutableIntStateOf(0) }
    Text(
        text = "💵 Súng Bắn Tiền Đô La ASMR — Đã bắn: \$${billsFired}00",
        color = Color(0xFF69F0AE),
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp
    )
    Spacer(modifier = Modifier.height(10.dp))
    Button(
        onClick = {
            billsFired += 5
            audio.playToyAssetSound(toy.wavAsset, 610f, sound, haptic)
            onPoints(5)
        },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00C853)),
        modifier = Modifier.fillMaxWidth(0.85f).height(56.dp)
    ) {
        Text("🔫 Bóp Cò Phun Mưa Tiền Đô La (+ $500)", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
    }
}

@Composable
private fun TimeBombDefuseStage(
    toy: RelaxingToy,
    audio: NextAiAsmrAudioEngine,
    sound: Boolean,
    haptic: Boolean,
    onPoints: (Int) -> Unit
) {
    val wires = listOf("Dây Đỏ 🔴" to Color(0xFFFF1744), "Dây Xanh 🔵" to Color(0xFF00B0FF), "Dây Vàng 🟡" to Color(0xFFFFD600), "Dây Lục 🟢" to Color(0xFF00E676))
    var safeWire by remember { mutableIntStateOf(Random.nextInt(wires.size)) }
    var status by remember { mutableStateOf("💣 Chọn cắt đúng dây nguồn để gỡ bom hẹn giờ!") }

    Text(status, color = Color(0xFFFFE082), fontWeight = FontWeight.Bold, fontSize = 13.sp)
    Spacer(modifier = Modifier.height(10.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        wires.forEachIndexed { idx, (name, col) ->
            Button(
                onClick = {
                    audio.playToyAssetSound(toy.wavAsset, 740f, sound, haptic)
                    if (idx == safeWire) {
                        status = "✅ Gỡ bom thành công! +10 Điểm Thiền"
                        onPoints(10)
                    } else {
                        status = "💥 BÙM ASMR! Đã tạo lại mạch bom mới!"
                        onPoints(3)
                    }
                    safeWire = Random.nextInt(wires.size)
                },
                colors = ButtonDefaults.buttonColors(containerColor = col)
            ) {
                Text(name, color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun WaterSortTubesStage(
    toy: RelaxingToy,
    audio: NextAiAsmrAudioEngine,
    sound: Boolean,
    haptic: Boolean,
    onPoints: (Int) -> Unit
) {
    var pours by remember { mutableIntStateOf(0) }
    val tubeColors = listOf(Color(0xFFFF4081), Color(0xFF00E5FF), Color(0xFFFFD740), Color(0xFF69F0AE))
    Text(
        text = "🧪 Rót Nước Phân Màu Ống Nghiệm — Lượt rót: $pours",
        color = Color(0xFF80D8FF),
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp
    )
    Spacer(modifier = Modifier.height(10.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        tubeColors.forEachIndexed { idx, col ->
            Box(
                modifier = Modifier
                    .width(52.dp)
                    .height(130.dp)
                    .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp, topStart = 6.dp, topEnd = 6.dp))
                    .background(Color(0xFF1E293B))
                    .border(2.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp, topStart = 6.dp, topEnd = 6.dp))
                    .clickable {
                        pours++
                        audio.playToyAssetSound(toy.wavAsset, 360f + idx * 45f, sound, haptic)
                        onPoints(4)
                    },
                contentAlignment = Alignment.BottomCenter
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((40 + ((pours + idx) % 3) * 32).dp)
                        .background(col)
                )
            }
        }
    }
}

@Composable
private fun GlowAndChalkDrawingStage(
    toy: RelaxingToy,
    audio: NextAiAsmrAudioEngine,
    sound: Boolean,
    haptic: Boolean,
    onPoints: (Int) -> Unit
) {
    val points = remember(toy.toyCode) { mutableStateListOf<Offset>() }
    Text(
        text = "✨ ${toy.titleVi} — Vẽ đường phát sáng trên bảng (${points.size} điểm)",
        color = Color(0xFFFFF59D),
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp
    )
    Spacer(modifier = Modifier.height(8.dp))
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF1A2E26))
            .border(2.dp, Color(0xFFD7CCC8), RoundedCornerShape(14.dp))
            .pointerInput(toy.toyCode) {
                detectDragGestures(
                    onDragStart = { pos ->
                        points.add(pos)
                        audio.playToyAssetSound(toy.wavAsset, 470f, sound, haptic)
                        onPoints(3)
                    },
                    onDrag = { change, _ ->
                        points.add(change.position)
                        if (points.size > 120) points.removeAt(0)
                    }
                )
            }
            .pointerInput(Unit) {
                detectTapGestures { pos ->
                    points.add(pos)
                    audio.playToyAssetSound(toy.wavAsset, 520f, sound, haptic)
                    onPoints(2)
                }
            }
    ) {
        if (points.size > 1) {
            val path = Path().apply {
                moveTo(points.first().x, points.first().y)
                for (i in 1 until points.size) {
                    lineTo(points[i].x, points[i].y)
                }
            }
            drawPath(path, color = Color(toy.accentHex), style = Stroke(width = 9f))
        }
    }
    Spacer(modifier = Modifier.height(6.dp))
    TextButton(onClick = { points.clear() }) {
        Text("🧽 Lau Bảng / Vẽ Lại", color = Color(0xFFFFE082))
    }
}

@Composable
private fun Merge2048AndBlockStage(
    toy: RelaxingToy,
    audio: NextAiAsmrAudioEngine,
    sound: Boolean,
    haptic: Boolean,
    onPoints: (Int) -> Unit
) {
    val grid = remember(toy.toyCode) {
        mutableStateListOf(2, 2, 4, 8, 4, 8, 16, 32, 2, 4, 64, 128, 2, 2, 256, 512)
    }
    Text(
        text = "🎲 ${toy.titleVi} — Chạm ô để nhân đôi khối 2048 (Max: ${grid.maxOrNull() ?: 2})",
        color = Color(0xFFFFE082),
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp
    )
    Spacer(modifier = Modifier.height(8.dp))
    for (r in 0..3) {
        Row(horizontalArrangement = Arrangement.Center) {
            for (c in 0..3) {
                val idx = r * 4 + c
                val v = grid[idx]
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .padding(3.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(PopItRainbowColors[(r + c) % PopItRainbowColors.size])
                        .clickable {
                            grid[idx] = if (v >= 2048) 2 else v * 2
                            audio.playToyAssetSound(toy.wavAsset, 520f, sound, haptic)
                            onPoints(4)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text("$v", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
private fun KnifeHitWoodTargetStage(
    toy: RelaxingToy,
    audio: NextAiAsmrAudioEngine,
    sound: Boolean,
    haptic: Boolean,
    onPoints: (Int) -> Unit
) {
    var knivesStuck by remember { mutableIntStateOf(0) }
    var logBroken by remember { mutableIntStateOf(0) }
    Text(
        text = "🔪 Phóng Dao Gỗ — Dao cắm: $knivesStuck/7 (Khúc gỗ vỡ: $logBroken)",
        color = Color(0xFFFFD54F),
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp
    )
    Spacer(modifier = Modifier.height(10.dp))
    Box(
        modifier = Modifier
            .size(160.dp)
            .clip(CircleShape)
            .background(Color(0xFFA1887F))
            .border(8.dp, Color(0xFF5D4037), CircleShape)
            .clickable {
                knivesStuck++
                audio.playToyAssetSound(toy.wavAsset, 280f, sound, haptic)
                onPoints(4)
                if (knivesStuck >= 7) {
                    knivesStuck = 0
                    logBroken++
                    audio.playSingingBowl432Hz(sound, haptic)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Text("🪵 x$knivesStuck 🔪", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
    }
}

@Composable
private fun SlicingAndCrushingStage(
    toy: RelaxingToy,
    audio: NextAiAsmrAudioEngine,
    sound: Boolean,
    haptic: Boolean,
    onPoints: (Int) -> Unit
) {
    val cubes = remember(toy.toyCode) { mutableStateListOf<Boolean>().apply { repeat(48) { add(true) } } }
    var sliceCombo by remember { mutableIntStateOf(0) }

    Text(
        text = "${toy.titleVi} — Chạm hoặc nhấn nút để cắt/nghiền từng lớp (${cubes.count { !it }}/48)",
        color = Color(0xFFFFE082),
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp
    )
    Spacer(modifier = Modifier.height(10.dp))

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF3A1F0B), RoundedCornerShape(14.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        for (r in 0 until 6) {
            Row(horizontalArrangement = Arrangement.Center) {
                for (c in 0 until 8) {
                    val idx = r * 8 + c
                    val intact = cubes[idx]
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .padding(2.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                if (intact) Color(toy.accentHex) else Color.White.copy(alpha = 0.08f)
                            )
                            .clickable {
                                if (cubes[idx]) {
                                    cubes[idx] = false
                                    sliceCombo++
                                    audio.playToyAssetSound(toy.wavAsset, 340f, sound, haptic)
                                    onPoints(3)
                                    if (cubes.none { it }) {
                                        for (k in 0 until 48) cubes[k] = true
                                    }
                                }
                            }
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = {
                var cutAny = false
                for (i in 0 until 48) {
                    if (cubes[i]) {
                        cubes[i] = false
                        cutAny = true
                        if (i % 8 == 7) break
                    }
                }
                if (!cutAny) {
                    for (k in 0 until 48) cubes[k] = true
                }
                sliceCombo++
                audio.playToyAssetSound(toy.wavAsset, 360f, sound, haptic)
                onPoints(10)
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706))
        ) {
            Text("🔪 Cắt / Nghiền Lớp Tiếp Theo (Combo: $sliceCombo)")
        }
    }
}

@Composable
private fun SlimeAndFluidStage(
    toy: RelaxingToy,
    audio: NextAiAsmrAudioEngine,
    sound: Boolean,
    haptic: Boolean,
    onPoints: (Int) -> Unit
) {
    val ripples = remember(toy.toyCode) { mutableStateListOf<Offset>() }

    Text(
        text = "${toy.titleVi} — Chạm & Kéo để nhào Slime / Kem / Gốm 3D",
        color = Color(0xFFFFE082),
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp
    )
    Spacer(modifier = Modifier.height(10.dp))

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(toy.accentHex).copy(alpha = 0.75f), Color(0xFF2B1608))
                )
            )
            .pointerInput(toy.toyCode) {
                detectDragGestures(
                    onDragStart = { pos ->
                        ripples.add(pos)
                        if (ripples.size > 25) ripples.removeAt(0)
                        audio.playToyAssetSound(toy.wavAsset, 220f, sound, haptic)
                        onPoints(2)
                    },
                    onDrag = { change, _ ->
                        ripples.add(change.position)
                        if (ripples.size > 25) ripples.removeAt(0)
                    }
                )
            }
            .pointerInput(Unit) {
                detectTapGestures { pos ->
                    ripples.add(pos)
                    if (ripples.size > 25) ripples.removeAt(0)
                    audio.playToyAssetSound(toy.wavAsset, 250f, sound, haptic)
                    onPoints(3)
                }
            }
    ) {
        ripples.forEachIndexed { idx, center ->
            val radius = 18f + (ripples.size - idx) * 6f
            val color = PopItRainbowColors[idx % PopItRainbowColors.size]
            drawCircle(
                color = color.copy(alpha = 0.55f),
                radius = radius,
                center = center,
                style = Stroke(width = 5f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.4f),
                radius = 8f,
                center = center
            )
        }
    }
}

@Composable
private fun ZenInstrumentStage(
    toy: RelaxingToy,
    audio: NextAiAsmrAudioEngine,
    sound: Boolean,
    haptic: Boolean,
    onPoints: (Int) -> Unit
) {
    val notes = listOf(
        "C4" to 261.6f, "D4" to 293.7f, "E4" to 329.6f, "G4" to 392.0f,
        "A4" to 440.0f, "C5" to 523.3f, "D5" to 587.3f, "E5" to 659.3f
    )
    var resonanceCount by remember { mutableIntStateOf(0) }

    Text(
        text = "${toy.titleVi} — Gõ phím nhạc cụ & Chuông Xoay 432Hz",
        color = Color(0xFFFFE082),
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp
    )
    Spacer(modifier = Modifier.height(10.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Top
    ) {
        notes.forEachIndexed { idx, (label, freq) ->
            val barHeight = (130 - idx * 7).dp
            Box(
                modifier = Modifier
                    .width(34.dp)
                    .height(barHeight)
                    .clip(RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp, topStart = 4.dp, topEnd = 4.dp))
                    .background(PopItRainbowColors[idx % PopItRainbowColors.size])
                    .clickable {
                        resonanceCount++
                        audio.playKalimbaNote(freq, sound, haptic)
                        onPoints(4)
                    },
                contentAlignment = Alignment.BottomCenter
            ) {
                Text(
                    text = label,
                    color = NextAiBgDeepZen,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
        }
    }
    Spacer(modifier = Modifier.height(12.dp))
    Button(
        onClick = {
            resonanceCount++
            audio.playToyAssetSound(toy.wavAsset, 432f, sound, haptic)
            onPoints(8)
        },
        colors = ButtonDefaults.buttonColors(containerColor = NextAiSecondaryTeal)
    ) {
        Text(
            text = "🔔 Phát Hợp Âm Chuông Thiền 432 Hz (Vang: $resonanceCount)",
            color = NextAiBgDeepZen,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun WoodenTicTacToeStage(
    toy: RelaxingToy,
    audio: NextAiAsmrAudioEngine,
    sound: Boolean,
    haptic: Boolean,
    onPoints: (Int) -> Unit
) {
    val board = remember { mutableStateListOf(0, 0, 0, 0, 0, 0, 0, 0, 0) }
    var vsAi by remember { mutableStateOf(true) }
    var currentTurn by remember { mutableIntStateOf(1) }
    var statusText by remember { mutableStateOf("Lượt của bạn (X) — Đấu với Minimax AI") }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(statusText, color = Color(0xFFFFE082), fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Spacer(modifier = Modifier.width(8.dp))
        TextButton(onClick = {
            vsAi = !vsAi
            for (i in 0..8) board[i] = 0
            currentTurn = 1
            statusText = if (vsAi) "Chế độ: Đấu Minimax AI" else "Chế độ: 2 Người Chơi"
        }) {
            Text(if (vsAi) "Đổi 2P" else "Đổi AI", color = NextAiSecondaryTeal)
        }
    }

    for (r in 0..2) {
        Row(horizontalArrangement = Arrangement.Center) {
            for (c in 0..2) {
                val idx = r * 3 + c
                val cell = board[idx]
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .padding(4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF4E2A10))
                        .border(2.dp, Color(0xFFD99B52), RoundedCornerShape(12.dp))
                        .clickable {
                            if (board[idx] == 0 && NextAiMiniGameAlgorithms.checkWinner(board.toIntArray()) == 0) {
                                board[idx] = currentTurn
                                audio.playToyAssetSound(toy.wavAsset, 310f, sound, haptic)
                                onPoints(5)
                                val win = NextAiMiniGameAlgorithms.checkWinner(board.toIntArray())
                                if (win != 0) {
                                    statusText = when (win) {
                                        1 -> "🎉 Người chơi X chiến thắng!"
                                        2 -> "🤖 Minimax AI / O chiến thắng!"
                                        else -> "🤝 Hòa cờ! Nhấn Ván Mới."
                                    }
                                } else if (vsAi) {
                                    val aiMove = NextAiMiniGameAlgorithms.computeBestMinimaxMove(board.toIntArray(), 2)
                                    if (aiMove in 0..8) {
                                        board[aiMove] = 2
                                        val winAfterAi = NextAiMiniGameAlgorithms.checkWinner(board.toIntArray())
                                        statusText = when (winAfterAi) {
                                            2 -> "🤖 Minimax AI chiến thắng!"
                                            3 -> "🤝 Hòa cờ với Minimax AI!"
                                            else -> "Lượt của bạn (X)"
                                        }
                                    }
                                } else {
                                    currentTurn = if (currentTurn == 1) 2 else 1
                                    statusText = "Lượt của người chơi ${if (currentTurn == 1) "X" else "O"}"
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when (cell) {
                            1 -> "X"
                            2 -> "O"
                            else -> ""
                        },
                        color = if (cell == 1) NextAiSecondaryTeal else NextAiDangerCoral,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun CrocodileDentistStage(
    toy: RelaxingToy,
    audio: NextAiAsmrAudioEngine,
    sound: Boolean,
    haptic: Boolean,
    onPoints: (Int) -> Unit
) {
    val teethCount = 12
    var soreTooth by remember { mutableIntStateOf(Random.nextInt(teethCount)) }
    val pressed = remember { mutableStateListOf<Boolean>().apply { repeat(teethCount) { add(false) } } }
    var snapped by remember { mutableStateOf(false) }

    val safePressed = pressed.count { it }
    val prob = (NextAiMiniGameAlgorithms.crocodileSnapProbability(teethCount, safePressed) * 100).toInt()

    Text(
        text = if (snapped) "🐊 PHẬP! Chạm trúng răng đau!"
        else "🐊 Khám Răng Cá Sấu — Xác suất sập hàm: $prob%",
        color = if (snapped) NextAiDangerCoral else Color(0xFF69F0AE),
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp
    )
    Spacer(modifier = Modifier.height(10.dp))

    for (row in 0..1) {
        Row(horizontalArrangement = Arrangement.Center) {
            for (col in 0..5) {
                val idx = row * 6 + col
                val isDown = pressed[idx]
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .padding(3.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            when {
                                snapped && idx == soreTooth -> NextAiDangerCoral
                                isDown -> Color(0xFF3A1F0B)
                                else -> Color.White
                            }
                        )
                        .clickable {
                            if (!snapped && !pressed[idx]) {
                                pressed[idx] = true
                                if (idx == soreTooth) {
                                    snapped = true
                                    audio.playSingingBowl432Hz(sound, haptic)
                                } else {
                                    audio.playToyAssetSound(toy.wavAsset, 340f, sound, haptic)
                                    onPoints(4)
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (snapped && idx == soreTooth) "💥" else "🦷",
                        fontSize = 18.sp
                    )
                }
            }
        }
    }
    Spacer(modifier = Modifier.height(8.dp))
    Button(onClick = {
        for (i in 0 until teethCount) pressed[i] = false
        soreTooth = Random.nextInt(teethCount)
        snapped = false
    }) {
        Text("Mở Hàm Cá Sấu Mới")
    }
}

@Composable
private fun GlowAirHockeyAndArcadeStage(
    toy: RelaxingToy,
    audio: NextAiAsmrAudioEngine,
    sound: Boolean,
    haptic: Boolean,
    onPoints: (Int) -> Unit
) {
    var puckPos by remember { mutableStateOf(Offset(300f, 200f)) }
    var puckVel by remember { mutableStateOf(Offset(9f, 7f)) }
    var playerScore by remember { mutableIntStateOf(0) }
    var aiScore by remember { mutableIntStateOf(0) }

    LaunchedEffect(toy.toyCode) {
        while (true) {
            delay(16L)
            var nx = puckPos.x + puckVel.x
            var ny = puckPos.y + puckVel.y
            var vx = puckVel.x
            var vy = puckVel.y
            if (nx < 30f || nx > 570f) vx = -vx
            if (ny < 30f) {
                playerScore++
                ny = 200f
                vy = 7f
            } else if (ny > 370f) {
                aiScore++
                ny = 200f
                vy = -7f
            }
            puckPos = Offset(nx.coerceIn(30f, 570f), ny.coerceIn(30f, 370f))
            puckVel = Offset(vx, vy)
        }
    }

    Text(
        text = "🎯 ${toy.titleVi} — Điểm: $playerScore | Mục tiêu: $aiScore (Chạm bàn để bắn/đánh)",
        color = Color(0xFFFFE082),
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp
    )
    Spacer(modifier = Modifier.height(8.dp))
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(185.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF1B3B2B))
            .border(2.dp, Color(0xFFFFD54F), RoundedCornerShape(14.dp))
            .pointerInput(toy.toyCode) {
                detectTapGestures { tap ->
                    puckVel = Offset((tap.x - puckPos.x).coerceIn(-14f, 14f), -11f)
                    audio.playToyAssetSound(toy.wavAsset, 420f, sound, haptic)
                    onPoints(5)
                }
            }
    ) {
        drawCircle(
            color = Color(toy.accentHex),
            radius = 24f,
            center = Offset(
                (puckPos.x / 600f) * size.width,
                (puckPos.y / 400f) * size.height
            )
        )
    }
}

@Composable
private fun MechanicalAndSpinnerStage(
    toy: RelaxingToy,
    audio: NextAiAsmrAudioEngine,
    sound: Boolean,
    haptic: Boolean,
    onPoints: (Int) -> Unit
) {
    var angle by remember { mutableFloatStateOf(0f) }
    var rpm by remember { mutableIntStateOf(0) }
    var switchOn by remember { mutableStateOf(true) }

    LaunchedEffect(rpm) {
        while (rpm > 0) {
            delay(16L)
            angle = (angle + rpm * 0.15f) % 360f
            rpm = (rpm - 2).coerceAtLeast(0)
        }
    }

    Text(
        text = "${toy.titleVi} — Tốc độ: $rpm RPM | Trạng thái: ${if (switchOn) "ON" else "OFF"}",
        color = Color(0xFF69F0AE),
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp
    )
    Spacer(modifier = Modifier.height(10.dp))

    Canvas(
        modifier = Modifier
            .size(160.dp)
            .clip(CircleShape)
            .background(Color(0xFF3A1F0B))
            .clickable {
                rpm = (rpm + 450).coerceAtMost(2400)
                switchOn = !switchOn
                audio.playToyAssetSound(toy.wavAsset, 360f, sound, haptic)
                onPoints(6)
            }
    ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        for (i in 0..2) {
            val rad = (angle + i * 120f) * (PI / 180.0)
            val lx = cx + (cos(rad) * 48f).toFloat()
            val ly = cy + (sin(rad) * 48f).toFloat()
            drawCircle(color = PopItRainbowColors[i * 2], radius = 24f, center = Offset(lx, ly))
        }
        drawCircle(color = Color.White, radius = 16f, center = Offset(cx, cy))
    }
}
