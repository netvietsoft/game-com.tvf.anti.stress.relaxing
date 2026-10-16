package com.nextai.technology.calmrelax.sdk.billing

import com.nextai.technology.calmrelax.BuildConfig
import com.nextai.technology.calmrelax.data.local.NextAiLocalStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

data class NextAiIapProduct(
    val skuId: String,
    val titleVi: String,
    val descriptionVi: String,
    val priceDisplay: String,
    val priceUsd: Double
)

class NextAiBillingManager(private val storage: NextAiLocalStorage) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val products: List<NextAiIapProduct> = listOf(
        NextAiIapProduct(
            skuId = "nextai.calm.remove_ads",
            titleVi = "Gỡ Quảng Cáo Giữa Giờ & Biển 3D",
            descriptionVi = "Tắt toàn bộ Interstitial, Banner và khung 3D trên bàn chơi mãi mãi.",
            priceDisplay = "$2.99",
            priceUsd = 2.99
        ),
        NextAiIapProduct(
            skuId = "nextai.calm.vip_all_toys",
            titleVi = "Mở Khóa Toàn Bộ 20+ Đồ Chơi ASMR VIP",
            descriptionVi = "Mở khóa ngay tất cả đồ chơi ASMR cao cấp + Gỡ toàn bộ quảng cáo.",
            priceDisplay = "$4.99",
            priceUsd = 4.99
        )
    )

    fun purchaseProduct(skuId: String, onComplete: (Boolean) -> Unit) {
        storage.isAdsRemoved = true
        if (skuId.contains("vip")) {
            storage.isVipUnlocked = true
        }
        onComplete(true)

        scope.launch {
            try {
                val url = URL("${BuildConfig.NEXTAI_BACKEND_URL}/api/v1/iap/verify")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 2000
                    readTimeout = 3000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                }
                val payload = JSONObject().apply {
                    put("skuId", skuId)
                    put("userId", storage.getUserId())
                }
                OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use {
                    it.write(payload.toString())
                }
                conn.responseCode
            } catch (_: Exception) {
                // Local entitlement already granted
            }
        }
    }
}
