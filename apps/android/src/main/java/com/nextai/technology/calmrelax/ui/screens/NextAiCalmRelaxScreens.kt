package com.nextai.technology.calmrelax.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.nextai.technology.calmrelax.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun NextAiCalmRelaxRootScreen(
    storage: NextAiLocalStorage,
    profiler: NextAiDeviceProfiler,
    adEngine: NextAiDynamicAdEngine,
    audioEngine: NextAiAsmrAudioEngine,
    billingManager: NextAiBillingManager
) {
    var selectedCategory by remember { mutableStateOf("ALL") }
    var searchQuery by remember { mutableStateOf("") }
    var activeToy by remember { mutableStateOf(NextAiToyCatalog.toys.first()) }
    var soundEnabled by remember { mutableStateOf(storage.isSoundEnabled) }
    var hapticEnabled by remember { mutableStateOf(storage.isHapticEnabled) }
    var adsRemoved by remember { mutableStateOf(storage.isAdsRemoved) }
    var vipUnlocked by remember { mutableStateOf(storage.isVipUnlocked) }
    var calmPoints by remember { mutableIntStateOf(storage.totalCalmPoints) }
    var showSettingsAndProfiler by remember { mutableStateOf(false) }
    var showVipDialog by remember { mutableStateOf(false) }
    var showActiveStageExpanded by remember { mutableStateOf(true) }
    var lastAdBannerStatus by remember { mutableStateOf("AdMob Test Mode (${BuildConfig.ADMOB_TEST_INTERSTITIAL_ID})") }
    var cooldownSec by remember { mutableIntStateOf(adEngine.secondsUntilNextAdAllowed()) }

    val hwSnapshot = remember { profiler.getSnapshot() }
    val settingsBtnBitmap = rememberAssetImageBitmap("nextai_pack_v1/thumbs/ui_btn_settings.png")
    val homeBtnBitmap = rememberAssetImageBitmap("nextai_pack_v1/thumbs/ui_btn_home.png")
    val woodBgBitmap = rememberAssetImageBitmap("nextai_pack_v1/thumbs/bg_wood_plank.jpg")

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            cooldownSec = adEngine.secondsUntilNextAdAllowed()
        }
    }

    val filteredToys = remember(selectedCategory, searchQuery) {
        NextAiToyCatalog.toys.filter { toy ->
            val matchCat = selectedCategory == "ALL" || toy.categoryCode == selectedCategory
            val matchSearch = searchQuery.isBlank() ||
                toy.titleVi.contains(searchQuery, ignoreCase = true) ||
                toy.titleEn.contains(searchQuery, ignoreCase = true) ||
                toy.toyCode.contains(searchQuery, ignoreCase = true)
            matchCat && matchSearch
        }
    }

    val shelfRows = remember(filteredToys) {
        filteredToys.chunked(3)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF4A2810))
    ) {
        if (woodBgBitmap != null) {
            Image(
                bitmap = woodBgBitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = 0.25f,
                modifier = Modifier.fillMaxSize()
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                // 1. Authentic Wooden Header Bar (Settings Button Left • Wooden Plaque Center • Home Button Right)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF8C5327), Color(0xFF5D3415))
                            )
                        )
                        .border(2.5.dp, Color(0xFFD99B52), RoundedCornerShape(16.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Authentic Cropped Wooden Settings Button
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                showSettingsAndProfiler = !showSettingsAndProfiler
                                audioEngine.playAsmrPop(320f, soundEnabled, hapticEnabled)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (settingsBtnBitmap != null) {
                            Image(
                                bitmap = settingsBtnBitmap,
                                contentDescription = "Settings",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text("⚙️", fontSize = 22.sp)
                        }
                    }

                    // Center Wooden Plaque Title
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "NextAI Calm & Relax (45 Games)",
                            color = Color(0xFFFFF8E7),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Kệ Đồ Chơi Gỗ 3D • Điểm Thiền: $calmPoints ✨",
                            color = Color(0xFFFFE082),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    // Authentic Cropped Wooden Home / Toggle Stage Button
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                showActiveStageExpanded = !showActiveStageExpanded
                                selectedCategory = "ALL"
                                searchQuery = ""
                                audioEngine.playAsmrPop(360f, soundEnabled, hapticEnabled)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (homeBtnBitmap != null) {
                            Image(
                                bitmap = homeBtnBitmap,
                                contentDescription = "Home Shelf",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text("🏠", fontSize = 22.sp)
                        }
                    }
                }
            }

            // 2. Quick Control Strip (Sound, Haptics, VIP, Ad Cooldown)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF3A1F0B).copy(alpha = 0.9f))
                        .border(1.dp, Color(0xFFB87B3E), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SmallToggleBadge(
                            label = if (soundEnabled) "🔊 ASMR: BẬT" else "🔇 ASMR: TẮT",
                            active = soundEnabled
                        ) {
                            soundEnabled = !soundEnabled
                            storage.isSoundEnabled = soundEnabled
                        }
                        SmallToggleBadge(
                            label = if (hapticEnabled) "📳 RUNG" else "📴 TẮT",
                            active = hapticEnabled
                        ) {
                            hapticEnabled = !hapticEnabled
                            storage.isHapticEnabled = hapticEnabled
                        }
                        SmallToggleBadge(
                            label = if (vipUnlocked) "👑 VIP" else "💎 Gỡ Ads",
                            active = vipUnlocked || adsRemoved
                        ) {
                            showVipDialog = true
                        }
                    }
                    Text(
                        text = if (adsRemoved) "👑 No-Ads" else if (cooldownSec > 0) "⏳ Ad: ${cooldownSec}s" else "✅ Ad Sẵn Sàng",
                        color = Color(0xFFFFD54F),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // 3. Settings & Hardware Profiler Sheet (Toggled by top-left Wooden Gear Button)
            if (showSettingsAndProfiler) {
                item {
                    ProfilerAndWaterfallCard(
                        hw = hwSnapshot,
                        adEngine = adEngine,
                        lastStatus = lastAdBannerStatus,
                        onTriggerTestAd = {
                            if (adEngine.canShowAd(NextAiAdFormat.INTERSTITIAL, adsRemoved = adsRemoved)) {
                                val unit = adEngine.recordAdImpression(NextAiAdFormat.INTERSTITIAL, "manual_test")
                                lastAdBannerStatus = "Đã phát Test Ad [${unit.adUnitId}] — Giá sàn: $${unit.targetEcpmUsd}"
                            } else {
                                lastAdBannerStatus = "Chặn bởi Sliding-Window AdRules (Còn ${adEngine.secondsUntilNextAdAllowed()}s cooldown)"
                            }
                        }
                    )
                }
            }

            // 4. Interactive Playable Wooden Stage for Selected Toy
            if (showActiveStageExpanded) {
                item {
                    NextAiInteractiveToyStage(
                        toy = activeToy,
                        audioEngine = audioEngine,
                        soundEnabled = soundEnabled,
                        hapticEnabled = hapticEnabled,
                        onInteractionPoints = { pts ->
                            calmPoints += pts
                            storage.totalCalmPoints = calmPoints
                        }
                    )
                }
            }

            // 5. Sensory Category Filter Pills + Search Input
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NextAiToyCatalog.categories.forEach { cat ->
                            val selected = selectedCategory == cat.categoryCode
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        if (selected) Color(0xFFD97706) else Color(0xFF5D3415)
                                    )
                                    .border(
                                        1.5.dp,
                                        if (selected) Color(0xFFFFE082) else Color(0xFFA96E34),
                                        RoundedCornerShape(50)
                                    )
                                    .clickable { selectedCategory = cat.categoryCode }
                                    .padding(horizontal = 14.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = "${cat.iconEmoji} ${cat.displayNameVi}",
                                    color = Color(0xFFFFF8E7),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                "🔍 Tìm kiếm trong 45 đồ chơi & mini-games trên kệ gỗ...",
                                color = Color(0xFFE6C29F),
                                fontSize = 12.sp
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }

            // 6. Authentic 3D Wooden Toy Shelf (15 Shelf Ledges × 3 Toys per Row = 45 Games!)
            items(shelfRows.size) { rowIndex ->
                val rowToys = shelfRows[rowIndex]
                WoodenShelfRow(
                    rowNumber = rowIndex + 1,
                    toys = rowToys,
                    activeToyCode = activeToy.toyCode,
                    storage = storage,
                    vipUnlocked = vipUnlocked,
                    onSelectToy = { chosenToy ->
                        val isUnlocked = storage.isToyUnlocked(chosenToy.toyCode, chosenToy.unlockType) || vipUnlocked
                        if (!isUnlocked) {
                            val unit = adEngine.recordAdImpression(NextAiAdFormat.REWARDED, "unlock_${chosenToy.toyCode}")
                            storage.unlockToy(chosenToy.toyCode)
                            lastAdBannerStatus = "🎁 Mở khóa [${chosenToy.titleVi}] qua Test Rewarded Ad (${unit.testAdMobUnitId.takeLast(10)})"
                        } else if (adEngine.canShowAd(NextAiAdFormat.INTERSTITIAL, adsRemoved = adsRemoved)) {
                            val unit = adEngine.recordAdImpression(NextAiAdFormat.INTERSTITIAL, "switch_${chosenToy.toyCode}")
                            lastAdBannerStatus = "Calm Break Ad [${unit.adUnitId}] ($${unit.targetEcpmUsd} eCPM)"
                        }
                        activeToy = chosenToy
                        showActiveStageExpanded = true
                        audioEngine.playToyAssetSound(chosenToy.wavAsset, 280f, soundEnabled, hapticEnabled)
                    }
                )
            }

            item {
                Spacer(modifier = Modifier.height(28.dp))
            }
        }

        if (showVipDialog) {
            AlertDialog(
                onDismissRequest = { showVipDialog = false },
                containerColor = Color(0xFF4E2A10),
                title = {
                    Text(
                        "NextAI VIP & Gỡ Quảng Cáo (45 Games)",
                        color = Color(0xFFFFD54F),
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        billingManager.products.forEach { prod ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF3A1F0B))
                                    .border(1.dp, Color(0xFFD99B52), RoundedCornerShape(12.dp))
                                    .clickable {
                                        billingManager.purchaseProduct(prod.skuId) {
                                            adsRemoved = storage.isAdsRemoved
                                            vipUnlocked = storage.isVipUnlocked
                                            lastAdBannerStatus = "👑 Đã kích hoạt gói ${prod.skuId}"
                                            showVipDialog = false
                                        }
                                    }
                                    .padding(12.dp)
                            ) {
                                Text(
                                    "${prod.titleVi} — ${prod.priceDisplay}",
                                    color = Color(0xFFFFE082),
                                    fontWeight = FontWeight.Bold
                                )
                                Text(prod.descriptionVi, color = Color(0xFFE6C29F), fontSize = 12.sp)
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showVipDialog = false }) {
                        Text("Đóng", color = Color(0xFFFFF8E7))
                    }
                }
            )
        }
    }
}

/**
 * Renders one horizontal compartment of the authentic 3D Wooden Toy Shelf (3 toys sitting on a thick wood plank).
 */
@Composable
private fun WoodenShelfRow(
    rowNumber: Int,
    toys: List<RelaxingToy>,
    activeToyCode: String,
    storage: NextAiLocalStorage,
    vipUnlocked: Boolean,
    onSelectToy: (RelaxingToy) -> Unit
) {
    val recessWallBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF3B1E08), // Deep top shadow inside wooden cubby
            Color(0xFF6B3D1A), // Warm middle wood back panel
            Color(0xFF7B4720)  // Lit lower shelf back panel
        )
    )
    val shelfLedgeBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFD7995B), // Top bright bevel of wooden shelf plank
            Color(0xFFA86B32), // Front face of wooden plank
            Color(0xFF5D3412)  // Bottom shadow under plank
        )
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .border(3.dp, Color(0xFF9C5E28), RoundedCornerShape(16.dp))
    ) {
        // Recessed wooden cubby holding 3 3D Toy Thumbnails
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(recessWallBrush)
                .padding(top = 12.dp, start = 8.dp, end = 8.dp, bottom = 2.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            toys.forEach { toy ->
                val isSelected = toy.toyCode == activeToyCode
                val isUnlocked = storage.isToyUnlocked(toy.toyCode, toy.unlockType) || vipUnlocked
                val thumbBitmap = rememberAssetImageBitmap(toy.thumbAsset)

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isSelected) Color(0xFFFFD54F).copy(alpha = 0.22f)
                            else Color.Transparent
                        )
                        .border(
                            width = if (isSelected) 2.dp else 0.dp,
                            color = if (isSelected) Color(0xFFFFD54F) else Color.Transparent,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { onSelectToy(toy) }
                        .padding(4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) Color(0xFFFFE082) else Color(0xFFC88A4B).copy(alpha = 0.6f),
                                shape = RoundedCornerShape(14.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (thumbBitmap != null) {
                            Image(
                                bitmap = thumbBitmap,
                                contentDescription = toy.titleVi,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(toy.accentHex)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("#${toy.toyId}", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Top-left Game ID badge
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(3.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.Black.copy(alpha = 0.65f))
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = "#${toy.toyId}",
                                color = Color(0xFFFFE082),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        // Lock / Active badge
                        if (!isUnlocked) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(3.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFD97706))
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text("🎬 AD", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            }
                        } else if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(3.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFF10B981))
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text("ĐANG CHƠI", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = toy.titleVi,
                        color = Color(0xFFFFF8E7),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
            // Fill empty slots if row has < 3 toys
            repeat((3 - toys.size).coerceAtLeast(0)) {
                Spacer(modifier = Modifier.weight(1f))
            }
        }

        // 3D Wooden Shelf Plank Ledge underneath the 3 toys
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(18.dp)
                .background(shelfLedgeBrush),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "TẦNG GỖ #$rowNumber",
                color = Color(0xFF3E2009),
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
private fun SmallToggleBadge(label: String, active: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (active) Color(0xFFD97706) else Color(0xFF5D3415))
            .border(1.dp, Color(0xFFFFE082).copy(alpha = 0.5f), RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 5.dp)
    ) {
        Text(label, color = Color(0xFFFFF8E7), fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ProfilerAndWaterfallCard(
    hw: com.nextai.technology.calmrelax.system.HardwareProfileSnapshot,
    adEngine: NextAiDynamicAdEngine,
    lastStatus: String,
    onTriggerTestAd: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF3A1F0B))
            .border(1.5.dp, Color(0xFFFFD54F), RoundedCornerShape(14.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(
            "⚙️ NextAI Device Profiler & Dynamic eCPM Bid Floor (45 Games)",
            color = Color(0xFFFFD54F),
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
        Text(
            "• Thiết bị: ${hw.deviceModel} | GPU (Cached): ${hw.gpuRenderer}",
            color = Color(0xFFFFF8E7),
            fontSize = 11.sp
        )
        Text(
            "• RAM: ${hw.totalRamGb} GB | Bộ nhớ trống: ${hw.freeStorageGb}/${hw.totalStorageGb} GB | Tier: ${hw.qualityTier}",
            color = Color(0xFFE6C29F),
            fontSize = 11.sp
        )
        Text(
            "• AdMob Test Status: $lastStatus",
            color = NextAiSecondaryTeal,
            fontSize = 11.sp
        )
        Button(
            onClick = onTriggerTestAd,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706))
        ) {
            Text("Kiểm Thử AdRulesImpl.canShowAd(INTERSTITIAL)", fontSize = 12.sp)
        }
    }
}
