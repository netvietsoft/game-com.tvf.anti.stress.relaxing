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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.nextai.technology.calmrelax.BuildConfig
import com.nextai.technology.calmrelax.data.local.NextAiLocalStorage
import com.nextai.technology.calmrelax.data.model.NextAiToyCatalog
import com.nextai.technology.calmrelax.data.model.RelaxingToy
import com.nextai.technology.calmrelax.media.NextAiAsmrAudioEngine
import com.nextai.technology.calmrelax.minigames.NextAiInteractiveToyStage
import com.nextai.technology.calmrelax.minigames.rememberAssetImageBitmap
import com.nextai.technology.calmrelax.sdk.ads.NextAiAdFormat
import com.nextai.technology.calmrelax.sdk.ads.NextAiDynamicAdEngine
import com.nextai.technology.calmrelax.sdk.billing.NextAiBillingManager
import com.nextai.technology.calmrelax.system.NextAiDeviceProfiler
import kotlinx.coroutines.delay

/**
 * Defines a full-width authentic Wooden Bookcase Shelf Row (`shelf_row_01.jpg`..`shelf_row_17.jpg`)
 * and the exact Toy IDs (`1..45`) sitting on that shelf row from left to right.
 */
private data class AuthenticShelfRowSpec(
    val rowAsset: String,
    val toyNumbers: List<Int>
)

private val AUTHENTIC_WOODEN_SHELF_ROWS = listOf(
    // Native 4-column rows from play_cdn_08.jpg (1242 x 368)
    AuthenticShelfRowSpec("nextai_pack_v1/shelf_cells/shelf_row_01.jpg", listOf(1, 9, 21, 3)),
    AuthenticShelfRowSpec("nextai_pack_v1/shelf_cells/shelf_row_02.jpg", listOf(27, 29, 13, 45)),
    AuthenticShelfRowSpec("nextai_pack_v1/shelf_cells/shelf_row_03.jpg", listOf(43, 12, 30, 31)),
    AuthenticShelfRowSpec("nextai_pack_v1/shelf_cells/shelf_row_04.jpg", listOf(14, 26, 15, 17)),
    AuthenticShelfRowSpec("nextai_pack_v1/shelf_cells/shelf_row_05.jpg", listOf(22, 40, 2, 16)),
    AuthenticShelfRowSpec("nextai_pack_v1/shelf_cells/shelf_row_06.jpg", listOf(41, 23, 31, 20)),
    // Native 4-column rows from play_cdn_01.jpg (1242 x 368)
    AuthenticShelfRowSpec("nextai_pack_v1/shelf_cells/shelf_row_07.jpg", listOf(23, 25, 13, 24)),
    AuthenticShelfRowSpec("nextai_pack_v1/shelf_cells/shelf_row_08.jpg", listOf(27, 28, 29, 30)),
    AuthenticShelfRowSpec("nextai_pack_v1/shelf_cells/shelf_row_09.jpg", listOf(31, 22, 5, 32)),
    AuthenticShelfRowSpec("nextai_pack_v1/shelf_cells/shelf_row_10.jpg", listOf(33, 34, 12, 2)),
    AuthenticShelfRowSpec("nextai_pack_v1/shelf_cells/shelf_row_11.jpg", listOf(35, 9, 36, 37)),
    AuthenticShelfRowSpec("nextai_pack_v1/shelf_cells/shelf_row_12.jpg", listOf(38, 39, 7, 40)),
    AuthenticShelfRowSpec("nextai_pack_v1/shelf_cells/shelf_row_13.jpg", listOf(41, 42, 43, 15)),
    // Native 3-column rows from utd_cdn_07.jpg & utd_cdn_15.jpg (1242 x 368)
    AuthenticShelfRowSpec("nextai_pack_v1/shelf_cells/shelf_row_14.jpg", listOf(4, 6, 11)),
    AuthenticShelfRowSpec("nextai_pack_v1/shelf_cells/shelf_row_15.jpg", listOf(15, 18, 44)),
    AuthenticShelfRowSpec("nextai_pack_v1/shelf_cells/shelf_row_16.jpg", listOf(36, 5, 19)),
    AuthenticShelfRowSpec("nextai_pack_v1/shelf_cells/shelf_row_17.jpg", listOf(34, 13, 8))
)

@Composable
fun NextAiCalmRelaxRootScreen(
    storage: NextAiLocalStorage,
    profiler: NextAiDeviceProfiler,
    adEngine: NextAiDynamicAdEngine,
    audioEngine: NextAiAsmrAudioEngine,
    billingManager: NextAiBillingManager
) {
    // Default screen on launch is the 100% Full-Screen Wooden Toy Shelf (matching play_cdn_08.jpg)
    var isInGameStage by remember { mutableStateOf(false) }
    var activeToy by remember { mutableStateOf(NextAiToyCatalog.toys.first()) }
    var soundEnabled by remember { mutableStateOf(storage.isSoundEnabled) }
    var hapticEnabled by remember { mutableStateOf(storage.isHapticEnabled) }
    var adsRemoved by remember { mutableStateOf(storage.isAdsRemoved) }
    var vipUnlocked by remember { mutableStateOf(storage.isVipUnlocked) }
    var calmPoints by remember { mutableIntStateOf(storage.totalCalmPoints) }
    var stageHits by remember { mutableIntStateOf(0) }
    var showSettingsModal by remember { mutableStateOf(false) }
    var showVipDialog by remember { mutableStateOf(false) }
    var lastAdBannerStatus by remember { mutableStateOf("AdMob Test Mode (${BuildConfig.ADMOB_TEST_INTERSTITIAL_ID})") }
    var cooldownSec by remember { mutableIntStateOf(adEngine.secondsUntilNextAdAllowed()) }

    val hwSnapshot = remember { profiler.getSnapshot() }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            cooldownSec = adEngine.secondsUntilNextAdAllowed()
        }
    }

    // Pressing hardware Back inside a game returns to the Full-Screen Wooden Shelf
    BackHandler(enabled = isInGameStage) {
        audioEngine.playAsmrPop(340f, soundEnabled, hapticEnabled)
        isInGameStage = false
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF4A2810))
    ) {
        if (!isInGameStage) {
            // =========================================================================
            // MODE 1: 100% FULL-SCREEN EDGE-TO-EDGE WOODEN BOOKCASE (play_cdn_08.jpg)
            // Zero headers, zero search bars, zero category pills, zero card borders, zero floating buttons!
            // =========================================================================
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
                            stageHits = 0
                            isInGameStage = true
                            audioEngine.playToyAssetSound(chosen.wavAsset, 280f, soundEnabled, hapticEnabled)
                            if (adEngine.canShowAd(NextAiAdFormat.INTERSTITIAL, adsRemoved = adsRemoved)) {
                                val unit = adEngine.recordAdImpression(NextAiAdFormat.INTERSTITIAL, "shelf_select_${chosen.toyCode}")
                                lastAdBannerStatus = "Ad [${unit.adUnitId}] ($${unit.targetEcpmUsd})"
                            }
                        }
                    )
                }
            }
        } else {
            // =========================================================================
            // MODE 2: 100% FULL-SCREEN IN-GAME STAGE (play_cdn_02..07, utd_cdn_01..14)
            // Full-screen wood/chalk/court background + stitched 3D stage assets +
            // Top-Left Wooden Gear + Top-Center Level/Score Pill & Orange Progress Bar +
            // Top-Right Wooden Home Button + Bottom Wooden Variant Selector Tray!
            // =========================================================================
            NextAiInteractiveToyStage(
                toy = activeToy,
                audioEngine = audioEngine,
                soundEnabled = soundEnabled,
                hapticEnabled = hapticEnabled,
                onInteractionPoints = { pts ->
                    storage.totalCalmPoints += pts
                    calmPoints = storage.totalCalmPoints
                    stageHits += 1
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

    // Settings, Sound/Haptic Toggles, Quick 45-Game Switcher & NextAI Profiler Modal
    if (showSettingsModal) {
        Dialog(onDismissRequest = { showSettingsModal = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF6B3E1C), Color(0xFF3E220D))
                        )
                    )
                    .border(3.dp, Color(0xFFD99B52), RoundedCornerShape(22.dp))
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "⚙️ Cài Đặt & Danh Mục 45 Game",
                        color = Color(0xFFFFF8E7),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "✖",
                        color = Color(0xFFFFD54F),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { showSettingsModal = false }
                            .padding(4.dp)
                    )
                }

                // Sound, Haptic, VIP toggles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            soundEnabled = !soundEnabled
                            storage.isSoundEnabled = soundEnabled
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (soundEnabled) Color(0xFF2E7D32) else Color(0xFF5D4037)
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (soundEnabled) "🔊 Âm ASMR: BẬT" else "🔇 Âm ASMR: TẮT", fontSize = 12.sp)
                    }
                    Button(
                        onClick = {
                            hapticEnabled = !hapticEnabled
                            storage.isHapticEnabled = hapticEnabled
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (hapticEnabled) Color(0xFF2E7D32) else Color(0xFF5D4037)
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (hapticEnabled) "📳 Rung: BẬT" else "📴 Rung: TẮT", fontSize = 12.sp)
                    }
                }

                Button(
                    onClick = {
                        showSettingsModal = false
                        showVipDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (vipUnlocked || adsRemoved) "👑 Đã Kích Hoạt Gói VIP Không Quảng Cáo" else "💎 Mở Khóa VIP & Gỡ Quảng Cáo ($2.99)",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                // Quick Jump to any of the 45 Mini-Games
                Text(
                    text = "Chọn nhanh 1 trong 45 Mini-Game:",
                    color = Color(0xFFFFE082),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 240.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF2A1507))
                        .padding(8.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    NextAiToyCatalog.toys.chunked(3).forEach { rowToys ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowToys.forEach { t ->
                                val idx = NextAiToyCatalog.toys.indexOf(t) + 1
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (t.toyId == activeToy.toyId && isInGameStage) Color(0xFFD97706) else Color(0xFF4E2A10))
                                        .clickable {
                                            activeToy = t
                                            isInGameStage = true
                                            showSettingsModal = false
                                            audioEngine.playToyAssetSound(t.wavAsset, 280f, soundEnabled, hapticEnabled)
                                        }
                                        .padding(vertical = 6.dp, horizontal = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "#$idx ${t.titleVi.take(10)}",
                                        color = Color(0xFFFFF8E7),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                // NextAI Telemetry & Device Profiler summary
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF2A1507))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "📊 NextAI Device Profiler & Ad Pacing",
                        color = Color(0xFFFFD54F),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "GPU: ${hwSnapshot.gpuRenderer} • RAM: ${hwSnapshot.totalRamGb} GB • Tier: ${hwSnapshot.qualityTier}",
                        color = Color(0xFFE6CCB2),
                        fontSize = 11.sp
                    )
                    Text(
                        text = "Ad Cooldown: ${cooldownSec}s • $lastAdBannerStatus",
                        color = Color(0xFFA7F3D0),
                        fontSize = 11.sp
                    )
                }
            }
        }
    }

    if (showVipDialog) {
        VipBillingModal(
            adsRemoved = adsRemoved,
            vipUnlocked = vipUnlocked,
            billingManager = billingManager,
            onDismiss = { showVipDialog = false },
            onStateUpdated = {
                adsRemoved = storage.isAdsRemoved
                vipUnlocked = storage.isVipUnlocked
                calmPoints = storage.totalCalmPoints
            }
        )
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
            .aspectRatio(1242f / 368f)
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
        // Invisible touch hitboxes mapped directly over the 3 or 4 3D toys on this wooden shelf row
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

@Composable
private fun VipBillingModal(
    adsRemoved: Boolean,
    vipUnlocked: Boolean,
    billingManager: NextAiBillingManager,
    onDismiss: () -> Unit,
    onStateUpdated: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF3E220D),
        titleContentColor = Color(0xFFFFF8E7),
        textContentColor = Color(0xFFFFE4C4),
        title = {
            Text(
                text = "👑 Gói NextAI Calm VIP & Gỡ Quảng Cáo",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                billingManager.products.forEach { product ->
                    val owned = (product.skuId == "nextai.calm.remove_ads" && adsRemoved) ||
                        (product.skuId == "nextai.calm.vip_all_toys" && vipUnlocked)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF2A1507))
                            .border(1.dp, Color(0xFFD99B52), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(product.titleVi, color = Color(0xFFFFF8E7), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(product.priceDisplay, color = Color(0xFFFFD54F), fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                        }
                        Text(product.descriptionVi, color = Color(0xFFD7CCC8), fontSize = 11.sp)
                        Button(
                            onClick = {
                                billingManager.purchaseProduct(product.skuId) {
                                    onStateUpdated()
                                }
                            },
                            enabled = !owned,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (owned) Color(0xFF2E7D32) else Color(0xFFD97706)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (owned) "✅ Đã Sở Hữu" else "Kích Hoạt (${product.priceDisplay})",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Đóng", color = Color(0xFFFFD54F), fontWeight = FontWeight.Bold)
            }
        }
    )
}
