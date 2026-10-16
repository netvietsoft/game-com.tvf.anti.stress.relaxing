package com.nextai.technology.calmrelax.data.local

import android.content.Context
import android.content.SharedPreferences
import java.util.UUID

class NextAiLocalStorage(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("com.nextai.technology.calmrelax.prefs", Context.MODE_PRIVATE)

    init {
        if (!prefs.contains("IABTCF_TCString")) {
            prefs.edit()
                .putInt("IABTCF_CmpSdkID", 300)
                .putInt("IABTCF_PolicyVersion", 4)
                .putInt("IABTCF_gdprApplies", 0)
                .putString("IABTCF_PublisherCC", "VN")
                .putString("IABTCF_TCString", "CP_NextAI_Verified_Consent_v2_2")
                .apply()
        }
    }

    fun getUserId(): String {
        var uid = prefs.getString("nextai_user_id", null)
        if (uid.isNullOrBlank()) {
            uid = "usr-nextai-" + UUID.randomUUID().toString().take(8)
            prefs.edit().putString("nextai_user_id", uid).apply()
        }
        return uid
    }

    var isSoundEnabled: Boolean
        get() = prefs.getBoolean("sound_enabled", true)
        set(value) = prefs.edit().putBoolean("sound_enabled", value).apply()

    var isHapticEnabled: Boolean
        get() = prefs.getBoolean("vibration_enabled", true)
        set(value) = prefs.edit().putBoolean("vibration_enabled", value).apply()

    var isVipUnlocked: Boolean
        get() = prefs.getBoolean("vip_unlocked", false)
        set(value) = prefs.edit().putBoolean("vip_unlocked", value).apply()

    var isAdsRemoved: Boolean
        get() = prefs.getBoolean("ads_removed", false)
        set(value) = prefs.edit().putBoolean("ads_removed", value).apply()

    var totalCalmPoints: Int
        get() = prefs.getInt("calm_points", 120)
        set(value) = prefs.edit().putInt("calm_points", value).apply()

    fun isToyUnlocked(toyCode: String, unlockType: String): Boolean {
        if (unlockType == "FREE" || isVipUnlocked) return true
        return prefs.getBoolean("unlocked_$toyCode", false)
    }

    fun unlockToy(toyCode: String) {
        prefs.edit().putBoolean("unlocked_$toyCode", true).apply()
    }
}
