package com.nextai.technology.calmrelax

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.nextai.technology.calmrelax.data.local.NextAiLocalStorage
import com.nextai.technology.calmrelax.media.NextAiAsmrAudioEngine
import com.nextai.technology.calmrelax.sdk.ads.NextAiDynamicAdEngine
import com.nextai.technology.calmrelax.sdk.billing.NextAiBillingManager
import com.nextai.technology.calmrelax.system.NextAiDeviceProfiler
import com.nextai.technology.calmrelax.ui.screens.NextAiCalmRelaxRootScreen
import com.nextai.technology.calmrelax.ui.theme.NextAiCalmRelaxTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Authentic full-screen game presentation matching the original mobile game
        window.statusBarColor = AndroidColor.parseColor("#3A1F0B")
        window.navigationBarColor = AndroidColor.parseColor("#2A1507")
        WindowCompat.getInsetsController(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.statusBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }

        val app = application as? NextAiApplication
        val storage = app?.localStorage ?: NextAiLocalStorage(this)
        val profiler = app?.deviceProfiler ?: NextAiDeviceProfiler(this)
        val adEngine = app?.adEngine ?: NextAiDynamicAdEngine(
            backendBaseUrl = BuildConfig.NEXTAI_BACKEND_URL,
            appId = BuildConfig.APPLICATION_ID,
            userId = storage.getUserId()
        )
        val audioEngine = NextAiAsmrAudioEngine(this)
        val billingManager = NextAiBillingManager(storage)

        setContent {
            NextAiCalmRelaxTheme {
                NextAiCalmRelaxRootScreen(
                    storage = storage,
                    profiler = profiler,
                    adEngine = adEngine,
                    audioEngine = audioEngine,
                    billingManager = billingManager
                )
            }
        }
    }
}
