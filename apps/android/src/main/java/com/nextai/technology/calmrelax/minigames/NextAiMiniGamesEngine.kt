package com.nextai.technology.calmrelax.minigames

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nextai.technology.calmrelax.data.model.RelaxingToy
import com.nextai.technology.calmrelax.media.NextAiAsmrAudioEngine
import com.nextai.technology.calmrelax.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

/**
 * Pure algorithmic helper for Minimax Tic-Tac-Toe AI & Crocodile Dentist probabilities
 * (also verified by JUnit tests).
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
        return if (board.none { it == 0 }) 3 else 0 // 3 = Draw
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
}

@Composable
fun NextAiInteractiveToyStage(
    toy: RelaxingToy,
    audioEngine: NextAiAsmrAudioEngine,
    soundEnabled: Boolean,
    hapticEnabled: Boolean,
    onInteractionPoints: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(NextAiBgSurfaceCard)
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(20.dp))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (toy.toyCode) {
            "popit_rainbow_3d", "bubble_wrap_pop", "simple_dimple_keychain", "bean_squeeze_toy" ->
                PopItAndFidgetStage(toy, audioEngine, soundEnabled, hapticEnabled, onInteractionPoints)
            "soap_cutting_asmr", "kinetic_sand_slice", "hydraulic_press_3d", "shredder_machine_asmr", "glass_bulb_smash" ->
                SlicingAndCrushingStage(toy, audioEngine, soundEnabled, hapticEnabled, onInteractionPoints)
            "super_slime_galaxy", "magic_fluid_pond" ->
                SlimeAndFluidStage(toy, audioEngine, soundEnabled, hapticEnabled, onInteractionPoints)
            "kalimba_zen_bowl", "bamboo_xylophone", "rain_thunder_soundboard" ->
                ZenInstrumentStage(toy, audioEngine, soundEnabled, hapticEnabled, onInteractionPoints)
            "tic_tac_toe_wooden" ->
                WoodenTicTacToeStage(audioEngine, soundEnabled, hapticEnabled, onInteractionPoints)
            "crocodile_dentist" ->
                CrocodileDentistStage(audioEngine, soundEnabled, hapticEnabled, onInteractionPoints)
            "air_hockey_glow" ->
                GlowAirHockeyStage(audioEngine, soundEnabled, hapticEnabled, onInteractionPoints)
            "fidget_spinner_neon", "zen_mech_switch", "claw_machine_plush" ->
                MechanicalAndSpinnerStage(toy, audioEngine, soundEnabled, hapticEnabled, onInteractionPoints)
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
        color = NextAiSecondaryTeal,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp
    )
    Spacer(modifier = Modifier.height(12.dp))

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
                        .size(if (gridSize <= 4) 68.dp else 46.dp)
                        .padding(4.dp)
                        .clip(CircleShape)
                        .background(if (isPopped) rowColor.copy(alpha = 0.28f) else rowColor)
                        .border(2.dp, Color.White.copy(alpha = if (isPopped) 0.2f else 0.65f), CircleShape)
                        .clickable {
                            popped[idx] = !popped[idx]
                            audio.playAsmrPop(220f + r * 28f, sound, haptic)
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
        text = "${toy.titleVi} — Kéo thanh dao/máy ép để cắt từng lớp (${cubes.count { !it }}/48)",
        color = NextAiAccentAmber,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp
    )
    Spacer(modifier = Modifier.height(10.dp))

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(NextAiBgDeepZen, RoundedCornerShape(14.dp))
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
                            .size(34.dp)
                            .padding(2.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                if (intact) Color(toy.accentHex) else Color.White.copy(alpha = 0.06f)
                            )
                            .clickable {
                                if (cubes[idx]) {
                                    cubes[idx] = false
                                    sliceCombo++
                                    audio.playSoapCrunch(sound, haptic)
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
                audio.playSoapCrunch(sound, haptic)
                onPoints(10)
            },
            colors = ButtonDefaults.buttonColors(containerColor = NextAiPrimaryIndigo)
        ) {
            Text("Cắt / Nghiền Lớp Tiếp Theo (Combo: $sliceCombo)")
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
    val ripples = remember { mutableStateListOf<Offset>() }

    Text(
        text = "${toy.titleVi} — Chạm & Kéo để tạo sóng Slime / Chất lỏng phản quang",
        color = NextAiSecondaryTeal,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp
    )
    Spacer(modifier = Modifier.height(10.dp))

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(toy.accentHex).copy(alpha = 0.65f), NextAiBgDeepZen)
                )
            )
            .pointerInput(toy.toyCode) {
                detectDragGestures(
                    onDragStart = { pos ->
                        ripples.add(pos)
                        if (ripples.size > 25) ripples.removeAt(0)
                        audio.playAsmrPop(180f, sound, haptic)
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
                    audio.playAsmrPop(210f, sound, haptic)
                    onPoints(3)
                }
            }
    ) {
        ripples.forEachIndexed { idx, center ->
            val radius = 18f + (ripples.size - idx) * 6f
            val color = PopItRainbowColors[idx % PopItRainbowColors.size]
            drawCircle(
                color = color.copy(alpha = 0.45f),
                radius = radius,
                center = center,
                style = Stroke(width = 5f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.35f),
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
        text = "${toy.titleVi} — Gõ phím Ngũ Cung & Chuông Xoay Tây Tạng 432Hz",
        color = NextAiAccentAmber,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp
    )
    Spacer(modifier = Modifier.height(12.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Top
    ) {
        notes.forEachIndexed { idx, (label, freq) ->
            val barHeight = (135 - idx * 8).dp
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
    Spacer(modifier = Modifier.height(14.dp))
    Button(
        onClick = {
            resonanceCount++
            audio.playSingingBowl432Hz(sound, haptic)
            onPoints(8)
        },
        colors = ButtonDefaults.buttonColors(containerColor = NextAiSecondaryTeal)
    ) {
        Text(
            text = "🔔 Thỉnh Chuông Xoay Tây Tạng 432 Hz (Vang: $resonanceCount)",
            color = NextAiBgDeepZen,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun WoodenTicTacToeStage(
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
        Text(statusText, color = NextAiAccentAmber, fontWeight = FontWeight.Bold, fontSize = 13.sp)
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
                        .size(72.dp)
                        .padding(4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(NextAiBgSurfaceElevated)
                        .border(1.dp, NextAiAccentAmber.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .clickable {
                            if (board[idx] == 0 && NextAiMiniGameAlgorithms.checkWinner(board.toIntArray()) == 0) {
                                board[idx] = currentTurn
                                audio.playAsmrPop(310f, sound, haptic)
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
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedButton(onClick = {
        for (i in 0..8) board[i] = 0
        currentTurn = 1
        statusText = "Ván mới — Lượt của X"
    }) {
        Text("Chơi Ván Mới", color = NextAiTextPrimary)
    }
}

@Composable
private fun CrocodileDentistStage(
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
        text = if (snapped) "🐊 PHẬP! Chạm trúng răng đau! (Nhấn Đặt Lại)"
        else "🐊 Khám Răng Cá Sấu — Xác suất sập hàm: $prob%",
        color = if (snapped) NextAiDangerCoral else NextAiSuccessEmerald,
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
                        .size(48.dp)
                        .padding(4.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            when {
                                snapped && idx == soreTooth -> NextAiDangerCoral
                                isDown -> NextAiBgDeepZen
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
                                    audio.playAsmrPop(340f, sound, haptic)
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
private fun GlowAirHockeyStage(
    audio: NextAiAsmrAudioEngine,
    sound: Boolean,
    haptic: Boolean,
    onPoints: (Int) -> Unit
) {
    var puckPos by remember { mutableStateOf(Offset(300f, 200f)) }
    var puckVel by remember { mutableStateOf(Offset(9f, 7f)) }
    var playerScore by remember { mutableIntStateOf(0) }
    var aiScore by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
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
        text = "🏒 Khúc Côn Cầu Neon — Bạn: $playerScore | AI Bot: $aiScore (Chạm để đánh Puck)",
        color = NextAiSecondaryTeal,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp
    )
    Spacer(modifier = Modifier.height(8.dp))
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(NextAiBgDeepZen)
            .border(2.dp, NextAiSecondaryTeal, RoundedCornerShape(14.dp))
            .pointerInput(Unit) {
                detectTapGestures { tap ->
                    puckVel = Offset((tap.x - puckPos.x).coerceIn(-14f, 14f), -11f)
                    audio.playAsmrPop(420f, sound, haptic)
                    onPoints(5)
                }
            }
    ) {
        drawCircle(
            color = NextAiAccentAmber,
            radius = 22f,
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
        text = "${toy.titleVi} — Tốc độ quay: $rpm RPM | Trạng thái: ${if (switchOn) "ACTIVE" else "STANDBY"}",
        color = NextAiSuccessEmerald,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp
    )
    Spacer(modifier = Modifier.height(10.dp))

    Canvas(
        modifier = Modifier
            .size(170.dp)
            .clip(CircleShape)
            .background(NextAiBgDeepZen)
            .clickable {
                rpm = (rpm + 450).coerceAtMost(2400)
                switchOn = !switchOn
                audio.playAsmrPop(360f, sound, haptic)
                onPoints(6)
            }
    ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        for (i in 0..2) {
            val rad = (angle + i * 120f) * (PI / 180.0)
            val lx = cx + (cos(rad) * 52f).toFloat()
            val ly = cy + (sin(rad) * 52f).toFloat()
            drawCircle(color = PopItRainbowColors[i * 2], radius = 26f, center = Offset(lx, ly))
        }
        drawCircle(color = Color.White, radius = 18f, center = Offset(cx, cy))
    }
    Spacer(modifier = Modifier.height(8.dp))
    Button(
        onClick = {
            rpm = (rpm + 600).coerceAtMost(3000)
            switchOn = !switchOn
            audio.playAsmrPop(400f, sound, haptic)
            onPoints(8)
        },
        colors = ButtonDefaults.buttonColors(containerColor = NextAiPrimaryIndigo)
    ) {
        Text("Quay Mạnh / Bật Công Tắc Cơ Học (+600 RPM)")
    }
}
