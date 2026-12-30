package com.HeheJuice.OneTune.app

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.res.Configuration
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat
import com.HeheJuice.OneTune.util.MonetColorManager
import com.HeheJuice.OneTune.util.OptimizeEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class EngineStart : Application() {

    @Volatile
    private var lastKnownSeed: Int = 0

    private val paletteHandler = Handler(Looper.getMainLooper())

    private val _monetVersion = MutableStateFlow(0L)

    val monetVersion: StateFlow<Long> = _monetVersion.asStateFlow()

    private fun checkPaletteChanged(forceRefresh: Boolean = false) {
        val newSeed = try {
            MonetColorManager.getCurrentSeedColor(this)
        } catch (_: Exception) {
            0
        }

        val changed = newSeed != 0 && newSeed != lastKnownSeed

        if (changed || forceRefresh) {
            if (changed) lastKnownSeed = newSeed

            runCatching { MonetColorManager.clearCache() }
            runCatching { OptimizeEngine.clearCaches() }

            _monetVersion.value = _monetVersion.value + 1L
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        paletteHandler.post { checkPaletteChanged() }
    }

    private val wallpaperReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            @Suppress("DEPRECATION")
            if (intent.action != Intent.ACTION_WALLPAPER_CHANGED) return

            runCatching { MonetColorManager.clearCache() }
            checkPaletteChanged(forceRefresh = true)

            paletteHandler.postDelayed({ checkPaletteChanged() }, 500L)
            paletteHandler.postDelayed({ checkPaletteChanged() }, 2000L)
        }
    }

    override fun onCreate() {
        super.onCreate()
        SignatureGuard.verifyOnAppLaunch(this)

        lastKnownSeed = try {
            MonetColorManager.getCurrentSeedColor(this)
        } catch (_: Exception) {
            0
        }

        try {
            @Suppress("DEPRECATION")
            val wallpaperFilter = IntentFilter(Intent.ACTION_WALLPAPER_CHANGED)
            ContextCompat.registerReceiver(
                this,
                wallpaperReceiver,
                wallpaperFilter,
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
        } catch (_: Exception) { }
    }
}
