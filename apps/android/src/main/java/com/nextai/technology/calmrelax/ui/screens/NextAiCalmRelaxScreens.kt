package com.nextai.technology.calmrelax.ui.screens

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nextai.technology.calmrelax.BuildConfig
import com.nextai.technology.calmrelax.data.local.NextAiLocalStorage
import com.nextai.technology.calmrelax.data.model.NextAiToyCatalog
import com.nextai.technology.calmrelax.data.model.RelaxingToy
import com.nextai.technology.calmrelax.media.NextAiAsmrAudioEngine
import com.nextai.technology.calmrelax.minigames.NextAiInteractiveToyStage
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
    var showProfilerSheet by remember { mutableStateOf(false) }
    var showVipDialog by remember { mutableStateOf(false) }
    var lastAdBannerStatus by remember { mutableStateOf("AdMob Test Mode Sẵn Sàng (${BuildConfig.ADMOB_TEST_INTERSTITIAL_ID})") }
    var cooldownSec by remember { mutableIntStateOf(adEngine.secondsUntilNextAdAllowed()) }

    val hwSnapshot = remember { profiler.getSnapshot() }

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

    Scaffold(
        containerColor = NextAiBgDeepZen
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                // 1. Header Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(NextAiBgSurfaceCard)
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "NextAI Calm & Relax",
                            color = NextAiTextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Gói: nextai_pack_v1 (Synced 100%) • Điểm Thiền: $calmPoints ✨",
                            color = NextAiSecondaryTeal,
                            fontSize = 12.sp
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SmallToggleBadge(
                            label = if (soundEnabled) "🔊 ASMR" else "🔇 Tắt",
                            active = soundEnabled
                        ) {
                            soundEnabled = !soundEnabled
                            storage.isSoundEnabled = soundEnabled
                        }
                        SmallToggleBadge(
                            label = if (hapticEnabled) "📳 Rung" else "📴 Tắt",
                            active = hapticEnabled
                        ) {
                            hapticEnabled = !hapticEnabled
                            storage.isHapticEnabled = hapticEnabled
                        }
                        SmallToggleBadge(
                            label = if (vipUnlocked) "👑 VIP" else "💎 No-Ads",
                            active = vipUnlocked || adsRemoved
                        ) {
                            showVipDialog = true
                        }
                    }
                }
            }

            // 2. Non-Intrusive 3D Billboard Frame + Calm Pacing Bar
            if (!adsRemoved) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(NextAiBgSurfaceElevated)
                            .border(1.dp, NextAiPrimaryIndigo.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "🖼️ Khung Quảng Cáo Nội Cảnh NextAI (Test ID: ${BuildConfig.ADMOB_TEST_NATIVE_ID.takeLast(10)})",
                                color = NextAiAccentAmber,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (cooldownSec > 0) "⏳ Cooldown: ${cooldownSec}s" else "✅ Sẵn sàng",
                                color = NextAiSecondaryTeal,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = lastAdBannerStatus,
                            color = NextAiTextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            // 3. Interactive Playable Stage for Selected Toy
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

            // 4. Category Filter & Profiler Button
            item {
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
                                .background(if (selected) NextAiPrimaryIndigo else NextAiBgSurfaceCard)
                                .clickable { selectedCategory = cat.categoryCode }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "${cat.iconEmoji} ${cat.displayNameVi}",
                                color = if (selected) Color.White else NextAiTextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(NextAiSecondaryTeal)
                            .clickable { showProfilerSheet = !showProfilerSheet }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "📊 Profiler & Dynamic Floor",
                            color = NextAiBgDeepZen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 5. Optional Live Profiler & Dynamic Waterfall Panel
            if (showProfilerSheet) {
                item {
                    ProfilerAndWaterfallCard(
                        hw = hwSnapshot,
                        adEngine = adEngine,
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

            // 6. Search Field
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Tìm trong 20 đồ chơi & mini-games ASMR...", color = NextAiTextSecondary) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }

            // 7. 20 Toys Catalog List
            items(filteredToys, key = { it.toyId }) { toy ->
                val isUnlocked = storage.isToyUnlocked(toy.toyCode, toy.unlockType) || vipUnlocked
                val isCurrent = activeToy.toyCode == toy.toyCode
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isCurrent) NextAiBgSurfaceElevated else NextAiBgSurfaceCard)
                        .border(
                            width = if (isCurrent) 2.dp else 1.dp,
                            color = if (isCurrent) NextAiSecondaryTeal else Color.White.copy(alpha = 0.06f),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable {
                            if (!isUnlocked) {
                                // Unlock instantly with Test Rewarded Ad
                                val unit = adEngine.recordAdImpression(NextAiAdFormat.REWARDED, "unlock_${toy.toyCode}")
                                storage.unlockToy(toy.toyCode)
                                lastAdBannerStatus = "🎁 Đã mở khóa [${toy.titleVi}] qua Test Rewarded Ad (${unit.testAdMobUnitId.takeLast(10)})"
                            } else if (adEngine.canShowAd(NextAiAdFormat.INTERSTITIAL, adsRemoved = adsRemoved)) {
                                val unit = adEngine.recordAdImpression(NextAiAdFormat.INTERSTITIAL, "switch_${toy.toyCode}")
                                lastAdBannerStatus = "Calm Break Ad [${unit.adUnitId}] ($${unit.targetEcpmUsd} eCPM)"
                            }
                            activeToy = toy
                            audioEngine.playAsmrPop(260f, soundEnabled, hapticEnabled)
                        }
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "#${toy.toyId} • ${toy.titleVi}",
                            color = NextAiTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "${toy.titleEn} • ${toy.physicsMode}",
                            color = NextAiTextSecondary,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "Âm thanh: ${toy.asmrSoundBank} • TB: ${toy.avgSessionSec.toInt()}s",
                            color = NextAiAccentAmber,
                            fontSize = 11.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isUnlocked) NextAiSuccessEmerald.copy(alpha = 0.2f)
                                else NextAiAccentAmber.copy(alpha = 0.2f)
                            )
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = when {
                                isCurrent -> "ĐANG CHƠI"
                                isUnlocked -> "CHƠI NGAY"
                                else -> "🎬 MỞ KHÓA"
                            },
                            color = if (isUnlocked) NextAiSuccessEmerald else NextAiAccentAmber,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        if (showVipDialog) {
            AlertDialog(
                onDismissRequest = { showVipDialog = false },
                containerColor = NextAiBgSurfaceCard,
                title = {
                    Text(
                        "NextAI VIP & Gỡ Quảng Cáo (Play Billing v8.3.0)",
                        color = NextAiAccentAmber,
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
                                    .background(NextAiBgSurfaceElevated)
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
                                    color = NextAiSecondaryTeal,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(prod.descriptionVi, color = NextAiTextSecondary, fontSize = 12.sp)
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showVipDialog = false }) {
                        Text("Đóng", color = NextAiTextPrimary)
                    }
                }
            )
        }
    }
}

@Composable
private fun SmallToggleBadge(label: String, active: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (active) NextAiPrimaryIndigo else NextAiBgSurfaceElevated)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun ProfilerAndWaterfallCard(
    hw: com.nextai.technology.calmrelax.system.HardwareProfileSnapshot,
    adEngine: NextAiDynamicAdEngine,
    onTriggerTestAd: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(NextAiBgSurfaceCard)
            .border(1.dp, NextAiSecondaryTeal.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            "⚙️ NextAI Device Profiler & Dynamic eCPM Bid Floor",
            color = NextAiSecondaryTeal,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
        Text(
            "• Thiết bị: ${hw.deviceModel} | GPU (Cached): ${hw.gpuRenderer}",
            color = NextAiTextPrimary,
            fontSize = 12.sp
        )
        Text(
            "• RAM: ${hw.totalRamGb} GB | Bộ nhớ trống: ${hw.freeStorageGb}/${hw.totalStorageGb} GB | Tier: ${hw.qualityTier}",
            color = NextAiTextSecondary,
            fontSize = 12.sp
        )
        Text(
            "• Luật Sliding-Window: Delay đầu ${adEngine.firstShowDelaySec}s | 1 ad/45s | 20 ads/1h | Cubic Backoff: Active",
            color = NextAiAccentAmber,
            fontSize = 12.sp
        )
        Button(
            onClick = onTriggerTestAd,
            colors = ButtonDefaults.buttonColors(containerColor = NextAiPrimaryIndigo)
        ) {
            Text("Kiểm Thử AdRulesImpl.canShowAd(INTERSTITIAL)")
        }
    }
}
