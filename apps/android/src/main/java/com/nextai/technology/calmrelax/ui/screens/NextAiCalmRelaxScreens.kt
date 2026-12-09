package com.nextai.technology.calmrelax.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.nextai.technology.calmrelax.data.local.NextAiLocalStorage
import com.nextai.technology.calmrelax.data.model.NextAiToyCatalog
import com.nextai.technology.calmrelax.media.NextAiAsmrAudioEngine
import com.nextai.technology.calmrelax.minigames.NextAiInteractiveToyStage
import com.nextai.technology.calmrelax.minigames.rememberAssetImageBitmap
import com.nextai.technology.calmrelax.sdk.ads.NextAiDynamicAdEngine
import com.nextai.technology.calmrelax.sdk.billing.NextAiBillingManager
import com.nextai.technology.calmrelax.system.NextAiDeviceProfiler

/**
 * Defines an untouched original Wooden Shelf Row (`shelf_row_01.jpg`..`shelf_row_15.jpg`)
 * from `play_cdn_08.jpg` (Rows 1..6), `utd_cdn_07.jpg` (Rows 7..11), and `utd_cdn_15.jpg` (Rows 12..15).
 */
private data class AuthenticShelfRowSpec(
    val rowAsset: String,
    val aspectRatio: Float,
    val toyNumbers: List<Int>
)

private val AUTHENTIC_WOODEN_SHELF_ROWS = listOf(
    // Rows 01..06: play_cdn_08.jpg (1242x368 each, 4 toys/row -> 6 rows = exact 1242x2208 9:16 screen)
    AuthenticShelfRowSpec("nextai_pack_v1/shelf/shelf_row_01.jpg", 1242f / 368f, listOf(1, 9, 21, 3)),
    AuthenticShelfRowSpec("nextai_pack_v1/shelf/shelf_row_02.jpg", 1242f / 368f, listOf(27, 29, 13, 45)),
    AuthenticShelfRowSpec("nextai_pack_v1/shelf/shelf_row_03.jpg", 1242f / 368f, listOf(6, 12, 11, 31)),
    AuthenticShelfRowSpec("nextai_pack_v1/shelf/shelf_row_04.jpg", 1242f / 368f, listOf(14, 26, 15, 17)),
    AuthenticShelfRowSpec("nextai_pack_v1/shelf/shelf_row_05.jpg", 1242f / 368f, listOf(22, 40, 2, 16)),
    AuthenticShelfRowSpec("nextai_pack_v1/shelf/shelf_row_06.jpg", 1242f / 368f, listOf(41, 23, 18, 20)),
    // Rows 07..14: play_cdn_01.jpg (1242x368 each, 4 toys/row -> exact same light-oak 4-col shelf, distinct rows first)
    AuthenticShelfRowSpec("nextai_pack_v1/shelf/shelf_row_13.jpg", 1242f / 368f, listOf(38, 39, 7, 40)),
    AuthenticShelfRowSpec("nextai_pack_v1/shelf/shelf_row_12.jpg", 1242f / 368f, listOf(35, 9, 36, 37)),
    AuthenticShelfRowSpec("nextai_pack_v1/shelf/shelf_row_09.jpg", 1242f / 368f, listOf(27, 28, 29, 30)),
    AuthenticShelfRowSpec("nextai_pack_v1/shelf/shelf_row_10.jpg", 1242f / 368f, listOf(31, 22, 5, 32)),
    AuthenticShelfRowSpec("nextai_pack_v1/shelf/shelf_row_11.jpg", 1242f / 368f, listOf(33, 34, 12, 2)),
    AuthenticShelfRowSpec("nextai_pack_v1/shelf/shelf_row_08.jpg", 1242f / 368f, listOf(23, 4, 13, 24)),
    AuthenticShelfRowSpec("nextai_pack_v1/shelf/shelf_row_14.jpg", 1242f / 368f, listOf(41, 42, 19, 15)),
    AuthenticShelfRowSpec("nextai_pack_v1/shelf/shelf_row_07.jpg", 1242f / 368f, listOf(8, 3, 26, 43))
)

@Composable
fun NextAiCalmRelaxRootScreen(
    storage: NextAiLocalStorage,
    @Suppress("UNUSED_PARAMETER") profiler: NextAiDeviceProfiler,
    @Suppress("UNUSED_PARAMETER") adEngine: NextAiDynamicAdEngine,
    audioEngine: NextAiAsmrAudioEngine,
    @Suppress("UNUSED_PARAMETER") billingManager: NextAiBillingManager
) {
    var isInGameStage by remember { mutableStateOf(false) }
    var activeToy by remember { mutableStateOf(NextAiToyCatalog.toys.first()) }
    var soundEnabled by remember { mutableStateOf(storage.isSoundEnabled) }
    var hapticEnabled by remember { mutableStateOf(storage.isHapticEnabled) }
    var showSettingsModal by remember { mutableStateOf(false) }

    BackHandler(enabled = isInGameStage) {
        audioEngine.playAsmrPop(340f, soundEnabled, hapticEnabled)
        isInGameStage = false
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF5D3415))
    ) {
        if (!isInGameStage) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(0.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                itemsIndexed(AUTHENTIC_WOODEN_SHELF_ROWS) { _, rowSpec ->
                    AuthenticFullWidthShelfRow(
                        rowSpec = rowSpec,
                        onSelectToyNumber = { toyNum ->
                            val chosen = NextAiToyCatalog.toys.getOrElse(toyNum - 1) { NextAiToyCatalog.toys.first() }
                            activeToy = chosen
                            isInGameStage = true
                            audioEngine.playToyAssetSound(chosen.wavAsset, 280f, soundEnabled, hapticEnabled)
                        }
                    )
                }
            }
        } else {
            NextAiInteractiveToyStage(
                toy = activeToy,
                audioEngine = audioEngine,
                soundEnabled = soundEnabled,
                hapticEnabled = hapticEnabled,
                onInteractionPoints = { pts ->
                    storage.totalCalmPoints += pts
                },
                onOpenSettings = {
                    audioEngine.playAsmrPop(320f, soundEnabled, hapticEnabled)
                    showSettingsModal = true
                },
                onReturnHomeShelf = {
                    audioEngine.playAsmrPop(360f, soundEnabled, hapticEnabled)
                    isInGameStage = false
                }
            )
        }
    }

    // Clean Original Wooden Settings Dialog
    if (showSettingsModal) {
        Dialog(onDismissRequest = { showSettingsModal = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.86f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF8D5524), Color(0xFF5D3415))
                        )
                    )
                    .border(4.dp, Color(0xFFC68642), RoundedCornerShape(22.dp))
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "SETTINGS",
                    color = Color(0xFFFFF8E7),
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Black
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF2D1608).copy(alpha = 0.55f))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Sound", color = Color(0xFFFFF8E7), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Button(
                        onClick = {
                            soundEnabled = !soundEnabled
                            storage.isSoundEnabled = soundEnabled
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (soundEnabled) Color(0xFF2E7D32) else Color(0xFF5D4037)
                        )
                    ) {
                        Text(if (soundEnabled) "ON" else "OFF", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF2D1608).copy(alpha = 0.55f))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Vibration", color = Color(0xFFFFF8E7), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Button(
                        onClick = {
                            hapticEnabled = !hapticEnabled
                            storage.isHapticEnabled = hapticEnabled
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (hapticEnabled) Color(0xFF2E7D32) else Color(0xFF5D4037)
                        )
                    ) {
                        Text(if (hapticEnabled) "ON" else "OFF", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                Button(
                    onClick = { showSettingsModal = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("OK", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

@Composable
private fun AuthenticFullWidthShelfRow(
    rowSpec: AuthenticShelfRowSpec,
    onSelectToyNumber: (Int) -> Unit
) {
    val rowBitmap = rememberAssetImageBitmap(rowSpec.rowAsset)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(rowSpec.aspectRatio)
            .background(Color(0xFF5D3415))
    ) {
        if (rowBitmap != null) {
            Image(
                bitmap = rowBitmap,
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize()
            )
        }
        Row(modifier = Modifier.fillMaxSize()) {
            rowSpec.toyNumbers.forEach { toyNumber ->
                val interactionSource = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null
                        ) {
                            onSelectToyNumber(toyNumber)
                        }
                )
            }
        }
    }
}
