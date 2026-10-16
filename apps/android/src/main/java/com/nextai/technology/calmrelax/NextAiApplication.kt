package com.nextai.technology.calmrelax

import android.app.Application
import com.nextai.technology.calmrelax.data.local.NextAiLocalStorage
import com.nextai.technology.calmrelax.sdk.ads.NextAiDynamicAdEngine
import com.nextai.technology.calmrelax.system.NextAiDeviceProfiler

class NextAiApplication : Application() {
    lateinit var localStorage: NextAiLocalStorage
        private set
    lateinit var deviceProfiler: NextAiDeviceProfiler
        private set
    lateinit var adEngine: NextAiDynamicAdEngine
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        localStorage = NextAiLocalStorage(this)
        deviceProfiler = NextAiDeviceProfiler(this)
        adEngine = NextAiDynamicAdEngine(
            backendBaseUrl = BuildConfig.NEXTAI_BACKEND_URL,
            appId = BuildConfig.APPLICATION_ID,
            userId = localStorage.getUserId()
        )
        adEngine.syncRemoteConfigAsync()
    }

    companion object {
        @Volatile
        var instance: NextAiApplication? = null
            private set
    }
}
