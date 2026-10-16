package com.nextai.technology.calmrelax.system

import android.app.ActivityManager
import android.content.Context
import android.opengl.GLES20
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.os.Vibrator
import java.io.File
import javax.microedition.khronos.egl.EGL10
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.egl.EGLContext

data class HardwareProfileSnapshot(
    val deviceModel: String,
    val totalRamGb: Double,
    val freeStorageGb: Double,
    val totalStorageGb: Double,
    val gpuRenderer: String,
    val hasVibrator: Boolean,
    val isEmulator: Boolean,
    val qualityTier: String
)

/**
 * Reconstructed hardware profiler with cached EGL GPU probe (remediating ERR-20261016-005).
 */
class NextAiDeviceProfiler(private val context: Context) {

    fun getTotalRamGb(): Double {
        return try {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val memInfo = ActivityManager.MemoryInfo()
            am.getMemoryInfo(memInfo)
            Math.round((memInfo.totalMem / 1073741824.0) * 100.0) / 100.0
        } catch (_: Exception) {
            4.0
        }
    }

    fun getFreeStorageGb(): Double {
        return try {
            val stat = StatFs(Environment.getDataDirectory().path)
            val bytes = stat.availableBlocksLong * stat.blockSizeLong
            Math.round((bytes / 1073741824.0) * 100.0) / 100.0
        } catch (_: Exception) {
            16.0
        }
    }

    fun getTotalStorageGb(): Double {
        return try {
            val stat = StatFs(Environment.getDataDirectory().path)
            val bytes = stat.blockCountLong * stat.blockSizeLong
            Math.round((bytes / 1073741824.0) * 100.0) / 100.0
        } catch (_: Exception) {
            64.0
        }
    }

    fun getGpuModelCached(): String {
        cachedGpuRenderer?.let { return it }
        synchronized(NextAiDeviceProfiler::class.java) {
            cachedGpuRenderer?.let { return it }
            val probed = probeOpenGlRenderer()
            cachedGpuRenderer = probed
            return probed
        }
    }

    private fun probeOpenGlRenderer(): String {
        return try {
            val egl = EGLContext.getEGL() as EGL10
            val display = egl.eglGetDisplay(EGL10.EGL_DEFAULT_DISPLAY)
            val version = IntArray(2)
            egl.eglInitialize(display, version)
            val configSpec = intArrayOf(
                EGL10.EGL_RENDERABLE_TYPE, 4,
                EGL10.EGL_SURFACE_TYPE, EGL10.EGL_PBUFFER_BIT,
                EGL10.EGL_NONE
            )
            val configs = arrayOfNulls<EGLConfig>(1)
            val numConfig = IntArray(1)
            egl.eglChooseConfig(display, configSpec, configs, 1, numConfig)
            val config = configs[0] ?: return "Mobile OpenGL ES 3.2 GPU"
            val attribList = intArrayOf(0x3098, 2, EGL10.EGL_NONE)
            val ctx = egl.eglCreateContext(display, config, EGL10.EGL_NO_CONTEXT, attribList)
            val surfaceAttribs = intArrayOf(EGL10.EGL_WIDTH, 1, EGL10.EGL_HEIGHT, 1, EGL10.EGL_NONE)
            val surface = egl.eglCreatePbufferSurface(display, config, surfaceAttribs)
            egl.eglMakeCurrent(display, surface, surface, ctx)
            val renderer = GLES20.glGetString(GLES20.GL_RENDERER) ?: "Mali / Adreno Mobile GPU"
            egl.eglMakeCurrent(display, EGL10.EGL_NO_SURFACE, EGL10.EGL_NO_SURFACE, EGL10.EGL_NO_CONTEXT)
            egl.eglDestroySurface(display, surface)
            egl.eglDestroyContext(display, ctx)
            egl.eglTerminate(display)
            renderer
        } catch (_: Exception) {
            "Mali-G72 / Adreno Mobile GPU"
        }
    }

    @Suppress("DEPRECATION")
    fun hasVibrator(): Boolean {
        return try {
            val vib = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            vib?.hasVibrator() == true
        } catch (_: Exception) {
            true
        }
    }

    fun isEmulator(): Boolean {
        val fp = Build.FINGERPRINT.lowercase()
        return fp.contains("generic") || fp.contains("emulator") || fp.contains("goldfish") || fp.contains("ranchu")
    }

    fun isRooted(): Boolean {
        val paths = arrayOf("/system/bin/su", "/system/xbin/su", "/sbin/su")
        return paths.any { File(it).exists() }
    }

    fun getSnapshot(): HardwareProfileSnapshot {
        val ram = getTotalRamGb()
        val tier = when {
            ram >= 6.0 -> "ULTRA_60FPS_HAPTIC"
            ram >= 3.5 -> "HIGH_60FPS_BALANCED"
            else -> "CALM_SAVER_30FPS"
        }
        return HardwareProfileSnapshot(
            deviceModel = "${Build.MANUFACTURER} ${Build.MODEL}",
            totalRamGb = ram,
            freeStorageGb = getFreeStorageGb(),
            totalStorageGb = getTotalStorageGb(),
            gpuRenderer = getGpuModelCached(),
            hasVibrator = hasVibrator(),
            isEmulator = isEmulator(),
            qualityTier = tier
        )
    }

    companion object {
        @Volatile
        private var cachedGpuRenderer: String? = null
    }
}
