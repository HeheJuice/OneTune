package com.HeheJuice.OneTune.ui

import android.content.ComponentName
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.PorterDuff
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.text.TextUtils
import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import com.HeheJuice.OneTune.R
import com.HeheJuice.OneTune.util.OptimizeEngine
import com.google.android.material.color.MaterialColors
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.lang.reflect.Method
import java.text.Collator
import java.util.Locale
import java.util.concurrent.Executors

class HomePageContent(private val activity: AppCompatActivity) {

    private var surfaceBrightColor: Int = 0
    private var onSurfaceColor: Int = 0
    private var onSurfaceVariantColor: Int = 0
    private var onPrimaryContainerColor: Int = 0
    private var navSelectedPillColor: Int = 0
    private var navSelectedIconColor: Int = 0
    private var errorColor: Int = 0
    private var errorContainerColor: Int = 0
    private var onErrorContainerColor: Int = 0

    private lateinit var warningBanner: LinearLayout
    private lateinit var listContainer: LinearLayout
    private val ioExecutor = Executors.newSingleThreadExecutor()

    private data class ModuleSpec(
        val packageName: String,
        val fallbackName: String,
        val apkMirrorUrl: String,
        val forcedActivityClass: String? = null
    )

    private val moduleSpecs = listOf(
        ModuleSpec(
            "com.samsung.android.appbooster",
            "App Booster",
            "https://www.apkmirror.com/apk/samsung-electronics-co-ltd/app-booster/"
        ),
        ModuleSpec(
            "com.samsung.android.statsd",
            "Battery Guardian",
            "https://www.apkmirror.com/apk/samsung-electronics-co-ltd/battery-guardian/"
        ),
        ModuleSpec(
            "com.android.samsung.batteryusage",
            "Battery Tracker",
            "https://www.apkmirror.com/apk/samsung-electronics-co-ltd/battery-tracker/"
        ),
        ModuleSpec(
            "com.samsung.android.app.cameraassistant",
            "Camera Assistant",
            "https://www.apkmirror.com/apk/good-lock-labs/camera-assistant/"
        ),
        ModuleSpec(
            "com.samsung.android.app.clockface",
            "ClockFace",
            "https://www.apkmirror.com/apk/samsung-electronics-co-ltd/samsung-clockface/",
            forcedActivityClass = "com.samsung.android.app.clockface.setting.ClockFaceSetting"
        ),
        ModuleSpec(
            "com.samsung.android.displayassistant",
            "Display Assistant",
            "https://www.apkmirror.com/apk/galaxy-labs/display-assistant-beta/"
        ),
        ModuleSpec(
            "com.samsung.dropship_client",
            "Dropship",
            "https://www.apkmirror.com/apk/samsung-electronics-co-ltd/samsung-dropship/"
        ),
        ModuleSpec(
            "com.samsung.android.edgelightingplus",
            "EdgeLighting+",
            "https://www.apkmirror.com/uploads/?appcategory=edge-lighting",
            forcedActivityClass = "com.samsung.android.edgelightingplus.MainActivity"
        ),
        ModuleSpec(
            "com.samsung.android.app.edgetouch",
            "EdgeTouch",
            "https://www.apkmirror.com/apk/samsung-electronics-co-ltd/edge-touch/"
        ),
        ModuleSpec(
            "com.samsung.android.gallery.assistant.app",
            "Gallery Assistant",
            "https://www.apkmirror.com/apk/samsung-electronics-co-ltd/gallery-assistant/"
        ),
        ModuleSpec(
            "com.samsung.android.game.honeyplayplus",
            "Game Booster +",
            "https://www.apkmirror.com/apk/samsung-electronics-co-ltd/game-booster-2/"
        ),
        ModuleSpec(
            "com.samsung.android.gts",
            "Galaxy to Share",
            "https://www.apkmirror.com/apk/samsung-electronics-co-ltd/galaxy-to-share/"
        ),
        ModuleSpec(
            "com.samsung.android.goodlock",
            "Good Lock",
            "https://www.apkmirror.com/apk/samsung-electronics-co-ltd/good-lock-2018/"
        ),
        ModuleSpec(
            "com.android.samsung.utilityapp",
            "Good Guardians",
            "https://www.apkmirror.com/apk/samsung-electronics-co-ltd/galaxy-labs/"
        ),
        ModuleSpec(
            "com.samsung.android.app.homestar",
            "Home Up",
            "https://www.apkmirror.com/apk/samsung-electronics-co-ltd/home-up/"
        ),
        ModuleSpec(
            "com.samsung.android.keyscafe",
            "Keys Cafe",
            "https://www.apkmirror.com/uploads/?appcategory=keys-cafe"
        ),
        ModuleSpec(
            "com.samsung.systemui.lockstar",
            "LockStar",
            "https://www.apkmirror.com/apk/samsung-electronics-co-ltd/lockstar/"
        ),
        ModuleSpec(
            "com.samsung.android.mediaguardian",
            "Media File Guardian",
            "https://www.apkmirror.com/apk/samsung-electronics-co-ltd/media-file-guardian/"
        ),
        ModuleSpec(
            "com.samsung.android.memoryguardian",
            "Memory Guardian",
            "https://www.apkmirror.com/apk/samsung-electronics-co-ltd/samsung-memory-guardian/"
        ),
        ModuleSpec(
            "com.samsung.android.multistar",
            "MultiStar",
            "https://www.apkmirror.com/uploads/?appcategory=samsung-multistar",
            forcedActivityClass = "com.samsung.android.multistar.view.MainActivity"
        ),
        ModuleSpec(
            "com.samsung.systemui.navillera",
            "NavStar",
            "https://www.apkmirror.com/apk/samsung-electronics-co-ltd/samsung-navstar/",
            forcedActivityClass = "com.samsung.systemui.navillera.presentation.view.MainSettingActivity"
        ),
        ModuleSpec(
            "com.samsung.android.app.goodcatch",
            "Nice Catch",
            "https://www.apkmirror.com/apk/samsung-electronics-co-ltd/nice-catch/"
        ),
        ModuleSpec(
            "com.samsung.android.app.captureplugin",
            "Nice Shot",
            "https://www.apkmirror.com/apk/samsung-electronics-co-ltd/nice-shot/"
        ),
        ModuleSpec(
            "com.samsung.systemui.notilus",
            "NotiStar",
            "https://www.apkmirror.com/apk/samsung-electronics-co-ltd/notistar/"
        ),
        ModuleSpec(
            "com.samsung.android.sidegesturepad",
            "One Hand Operation +",
            "https://www.apkmirror.com/apk/samsung-electronics-co-ltd/one-hand-operation/"
        ),
        ModuleSpec(
            "com.samsung.android.pentastic",
            "Pentastic",
            "https://www.apkmirror.com/apk/samsung-electronics-co-ltd/pentastic/"
        ),
        ModuleSpec(
            "com.samsung.android.qstuner",
            "QuickStar",
            "https://www.apkmirror.com/apk/samsung-electronics-co-ltd/quickstar/"
        ),
        ModuleSpec(
            "com.samsung.android.app.galaxyregistry",
            "RegiStar",
            "https://www.apkmirror.com/apk/good-lock-labs/registar/"
        ),
        ModuleSpec(
            "com.samsung.android.app.routineplus",
            "Routines +",
            "https://www.apkmirror.com/apk/good-lock-labs/samsung-routine/"
        ),
        ModuleSpec(
            "com.samsung.android.soundassistant",
            "Sound Assistant",
            "https://www.apkmirror.com/apk/samsung-electronics-co-ltd/soundassistant/"
        ),
        ModuleSpec(
            "com.samsung.android.thermalguardian",
            "Thermal Guardian",
            "https://www.apkmirror.com/apk/samsung-electronics-co-ltd/samsung-thermal-guardian/"
        ),
        ModuleSpec(
            "com.samsung.android.themedesigner",
            "Theme Park",
            "https://www.apkmirror.com/apk/samsung-electronics-co-ltd/samsung-theme-park/"
        ),
        ModuleSpec(
            "com.samsung.android.wonderland.wallpaper",
            "Wonderland",
            "https://www.apkmirror.com/apk/samsung-electronics-co-ltd/wonderland/"
        )
    )

    private val goodLockSpec: ModuleSpec =
        moduleSpecs.first { it.packageName == "com.samsung.android.goodlock" }

    private data class ModuleEntry(
        val spec: ModuleSpec,
        val isInstalled: Boolean,
        val displayName: String,
        val versionName: String?,
        val targetSdkVersion: Int?,
        val icon: Drawable?,
        val launchIntent: Intent?
    )

    private companion object {
        private const val ICON_TRAY_MODE_DEFAULT = 1

        @Volatile
        private var semActivityIconMethod: Method? = null

        @Volatile
        private var semApplicationIconMethod: Method? = null

        @Volatile
        private var semReflectionInitialized = false
    }

    private fun dpToPx(dp: Float): Int = OptimizeEngine.dpToPx(dp)

    private val MP = LinearLayout.LayoutParams.MATCH_PARENT
    private val WC = LinearLayout.LayoutParams.WRAP_CONTENT

    fun destroy() {
        ioExecutor.shutdownNow()
    }

    fun refreshStatusIcons() {
        if (!::listContainer.isInitialized || !::warningBanner.isInitialized) return
        loadModules()
    }

    private fun makeRowRipple(
        contentColor: Int,
        topRadius: Float,
        bottomRadius: Float
    ): RippleDrawable {
        val content = OptimizeEngine.groupItemBackground(contentColor, topRadius, bottomRadius)
        val mask = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadii = floatArrayOf(
                topRadius, topRadius, topRadius, topRadius,
                bottomRadius, bottomRadius, bottomRadius, bottomRadius
            )
            setColor(Color.WHITE)
        }
        val rippleColor = ColorStateList.valueOf(
            ColorUtils.setAlphaComponent(onSurfaceVariantColor, 40)
        )
        return RippleDrawable(rippleColor, content, mask)
    }

    private fun makeCircleActionRipple(
        fillColor: Int,
        rippleBaseColor: Int
    ): RippleDrawable {
        val content = OptimizeEngine.circleBackground(fillColor)
        val mask = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(Color.WHITE)
        }
        val rippleColor = ColorStateList.valueOf(
            ColorUtils.setAlphaComponent(rippleBaseColor, 56)
        )
        return RippleDrawable(rippleColor, content, mask)
    }

    private fun showSdkMismatchDialog(entry: ModuleEntry) {
        val targetSdk = entry.targetSdkVersion ?: return
        val messageRes = if (targetSdk > Build.VERSION.SDK_INT) {
            R.string.module_sdk_mismatch_newer
        } else {
            R.string.module_sdk_mismatch_older
        }

        MaterialAlertDialogBuilder(activity)
            .setTitle(entry.displayName)
            .setMessage(activity.getString(messageRes))
            .setPositiveButton(activity.getString(R.string.dialog_confirm), null)
            .show()
    }

    fun build(): LinearLayout {
        val isDark = (activity.resources.configuration.uiMode and
                Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

        surfaceBrightColor = MaterialColors.getColor(
            activity,
            com.google.android.material.R.attr.colorSurfaceBright,
            if (isDark) Color.parseColor("#3B3B3E") else Color.parseColor("#FFFFFF")
        )
        onSurfaceColor = MaterialColors.getColor(
            activity,
            com.google.android.material.R.attr.colorOnSurface,
            if (isDark) Color.parseColor("#E6E1E5") else Color.parseColor("#1C1B1F")
        )
        onSurfaceVariantColor = MaterialColors.getColor(
            activity,
            com.google.android.material.R.attr.colorOnSurfaceVariant,
            if (isDark) Color.parseColor("#CAC4D0") else Color.parseColor("#49454F")
        )
        onPrimaryContainerColor = MaterialColors.getColor(
            activity,
            com.google.android.material.R.attr.colorOnPrimaryContainer,
            if (isDark) Color.parseColor("#EADDFF") else Color.parseColor("#4F378B")
        )
        navSelectedPillColor = MaterialColors.getColor(
            activity,
            com.google.android.material.R.attr.colorPrimaryContainer,
            if (isDark) Color.parseColor("#4F378B") else Color.parseColor("#EADDFF")
        )
        navSelectedIconColor = onPrimaryContainerColor

        errorColor = MaterialColors.getColor(
            activity,
            androidx.appcompat.R.attr.colorError,
            if (isDark) Color.parseColor("#F2B8B5") else Color.parseColor("#B3261E")
        )
        errorContainerColor = MaterialColors.getColor(
            activity,
            com.google.android.material.R.attr.colorErrorContainer,
            if (isDark) Color.parseColor("#8C1D18") else Color.parseColor("#F9DEDC")
        )
        onErrorContainerColor = MaterialColors.getColor(
            activity,
            com.google.android.material.R.attr.colorOnErrorContainer,
            if (isDark) Color.parseColor("#F9DEDC") else Color.parseColor("#410E0B")
        )

        val root = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(MP, WC)
        }

        root.addView(TextView(activity).apply {
            text = activity.getString(R.string.app_name)
            textSize = 32f
            setTextColor(onPrimaryContainerColor)
            setTypeface(typeface, Typeface.BOLD)
            includeFontPadding = false
            layoutParams = LinearLayout.LayoutParams(MP, WC).apply {
                topMargin = dpToPx(8f)
                marginStart = dpToPx(8f)
                marginEnd = dpToPx(8f)
            }
        })

        warningBanner = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            visibility = LinearLayout.GONE
            isClickable = true
            isFocusable = true
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dpToPx(16f).toFloat()
                setColor(navSelectedPillColor)
            }
            setPadding(dpToPx(16f), dpToPx(14f), dpToPx(16f), dpToPx(14f))
            layoutParams = LinearLayout.LayoutParams(MP, WC).apply {
                topMargin = dpToPx(16f)
                marginStart = dpToPx(4f)
                marginEnd = dpToPx(4f)
            }
            setOnClickListener {
                OptimizeEngine.vibrateTick(activity)
                openApkMirror(goodLockSpec)
            }

            addView(TextView(activity).apply {
                text = activity.getString(R.string.good_lock_required_warning)
                textSize = 14f
                setTextColor(navSelectedIconColor)
                includeFontPadding = false
                layoutParams = LinearLayout.LayoutParams(MP, WC)
            })
        }
        root.addView(warningBanner)

        listContainer = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(MP, WC).apply {
                topMargin = dpToPx(20f)
            }
        }
        root.addView(listContainer)

        loadModules()

        return root
    }

    private fun getFallbackModuleIcon(): Drawable? {
        return try {
            ContextCompat.getDrawable(activity, R.drawable.ic_hehe_unknown)
        } catch (_: Exception) {
            null
        }
    }

            @DrawableRes
    private fun drawableResForPackage(packageName: String): Int? = when (packageName) {
        "com.samsung.android.appbooster" -> R.drawable.app_booster
        "com.samsung.android.statsd" -> R.drawable.battery_guardian
        "com.android.samsung.batteryusage" -> R.drawable.battery_tracker
        "com.samsung.android.app.cameraassistant" -> R.drawable.camera_assistant
        "com.samsung.android.app.clockface" -> R.drawable.samsung_clockface
        "com.samsung.android.displayassistant" -> R.drawable.display_assistant_beta
        "com.samsung.dropship_client" -> R.drawable.samsung_dropship
        "com.samsung.android.edgelightingplus" -> R.drawable.edge_lighting
        "com.samsung.android.app.edgetouch" -> R.drawable.edge_touch
        "com.samsung.android.gallery.assistant.app" -> R.drawable.gallery_assistant
        "com.samsung.android.game.honeyplayplus" -> R.drawable.game_booster_2
        "com.samsung.android.gts" -> R.drawable.galaxy_to_share
        "com.samsung.android.goodlock" -> R.drawable.good_lock_2018
        "com.android.samsung.utilityapp" -> R.drawable.galaxy_labs
        "com.samsung.android.app.homestar" -> R.drawable.home_up
        "com.samsung.android.keyscafe" -> R.drawable.keys_cafe
        "com.samsung.systemui.lockstar" -> R.drawable.lockstar
        "com.samsung.android.mediaguardian" -> R.drawable.media_file_guardian
        "com.samsung.android.memoryguardian" -> R.drawable.samsung_memory_guardian
        "com.samsung.android.multistar" -> R.drawable.samsung_multistar
        "com.samsung.systemui.navillera" -> R.drawable.samsung_navstar
        "com.samsung.android.app.goodcatch" -> R.drawable.nice_catch
        "com.samsung.android.app.captureplugin" -> R.drawable.nice_shot
        "com.samsung.systemui.notilus" -> R.drawable.notistar
        "com.samsung.android.sidegesturepad" -> R.drawable.one_hand_operation
        "com.samsung.android.pentastic" -> R.drawable.pentastic
        "com.samsung.android.qstuner" -> R.drawable.quickstar
        "com.samsung.android.app.galaxyregistry" -> R.drawable.registar
        "com.samsung.android.app.routineplus" -> R.drawable.samsung_routine
        "com.samsung.android.soundassistant" -> R.drawable.soundassistant
        "com.samsung.android.thermalguardian" -> R.drawable.samsung_thermal_guardian
        "com.samsung.android.themedesigner" -> R.drawable.samsung_theme_park
        "com.samsung.android.wonderland.wallpaper" -> R.drawable.wonderland
        else -> null
    }


    private fun getBundledIcon(packageName: String, fallbackIcon: Drawable?): Drawable? {
        val resId = drawableResForPackage(packageName) ?: return fallbackIcon
        return runCatching { ContextCompat.getDrawable(activity, resId) }.getOrNull() ?: fallbackIcon
    }

    private fun ensureSemIconMethods(pm: PackageManager) {
        if (semReflectionInitialized) return
        synchronized(this) {
            if (semReflectionInitialized) return
            val pmClass = pm.javaClass
            semActivityIconMethod = runCatching {
                pmClass.getMethod(
                    "semGetActivityIconForIconTray",
                    ComponentName::class.java,
                    Int::class.javaPrimitiveType
                )
            }.getOrNull()

            semApplicationIconMethod = runCatching {
                pmClass.getMethod(
                    "semGetApplicationIconForIconTray",
                    ApplicationInfo::class.java,
                    Int::class.javaPrimitiveType
                )
            }.getOrNull()

            semReflectionInitialized = true
        }
    }

    private fun loadActivityOwnIcon(pm: PackageManager, component: ComponentName): Drawable? {
        val actInfo = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getActivityInfo(component, PackageManager.ComponentInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.getActivityInfo(component, 0)
            }
        }.getOrNull() ?: return null

        if (actInfo.iconResource != 0 || actInfo.logo != 0) {
            return runCatching { actInfo.loadIcon(pm) }.getOrNull()
        }
        return null
    }

    private fun extractModuleIcon(
        pm: PackageManager,
        pkgInfo: PackageInfo,
        launchIntent: Intent?,
        fallbackIcon: Drawable?
    ): Drawable? {
        ensureSemIconMethods(pm)

        val component = launchIntent?.component
        if (component != null) {
            semActivityIconMethod?.let { method ->
                val trayIcon = runCatching {
                    method.invoke(pm, component, ICON_TRAY_MODE_DEFAULT) as? Drawable
                }.getOrNull()
                if (trayIcon != null) return trayIcon
            }
            loadActivityOwnIcon(pm, component)?.let { return it }
            runCatching { pm.getActivityIcon(component) }.getOrNull()?.let { return it }
        }

        val appInfo = pkgInfo.applicationInfo
        if (appInfo != null) {
            semApplicationIconMethod?.let { method ->
                val trayIcon = runCatching {
                    method.invoke(pm, appInfo, ICON_TRAY_MODE_DEFAULT) as? Drawable
                }.getOrNull()
                if (trayIcon != null) return trayIcon
            }
            runCatching { pm.getApplicationIcon(appInfo) }.getOrNull()?.let { return it }
        }

        return fallbackIcon
    }

    private fun descriptionResForPackage(packageName: String): Int? = when (packageName) {
        "com.samsung.android.appbooster" -> R.string.desc_app_booster
        "com.samsung.android.statsd" -> R.string.desc_battery_guardian
        "com.android.samsung.batteryusage" -> R.string.desc_battery_tracker
        "com.samsung.android.app.cameraassistant" -> R.string.desc_camera_assistant
        "com.samsung.android.app.clockface" -> R.string.desc_clockface
        "com.samsung.android.displayassistant" -> R.string.desc_display_assistant
        "com.samsung.dropship_client" -> R.string.desc_dropship
        "com.samsung.android.edgelightingplus" -> R.string.desc_edgelighting_plus
        "com.samsung.android.app.edgetouch" -> R.string.desc_edgetouch
        "com.samsung.android.gallery.assistant.app" -> R.string.desc_gallery_assistant
        "com.samsung.android.game.honeyplayplus" -> R.string.desc_game_booster_plus
        "com.samsung.android.gts" -> R.string.desc_galaxy_to_share
        "com.samsung.android.goodlock" -> R.string.desc_good_lock
        "com.android.samsung.utilityapp" -> R.string.desc_good_guardians
        "com.samsung.android.app.homestar" -> R.string.desc_home_up
        "com.samsung.android.keyscafe" -> R.string.desc_keys_cafe
        "com.samsung.systemui.lockstar" -> R.string.desc_lockstar
        "com.samsung.android.mediaguardian" -> R.string.desc_media_file_guardian
        "com.samsung.android.memoryguardian" -> R.string.desc_memory_guardian
        "com.samsung.android.multistar" -> R.string.desc_multistar
        "com.samsung.systemui.navillera" -> R.string.desc_navstar
        "com.samsung.android.app.goodcatch" -> R.string.desc_nice_catch
        "com.samsung.android.app.captureplugin" -> R.string.desc_nice_shot
        "com.samsung.systemui.notilus" -> R.string.desc_notistar
        "com.samsung.android.sidegesturepad" -> R.string.desc_one_hand_operation
        "com.samsung.android.pentastic" -> R.string.desc_pentastic
        "com.samsung.android.qstuner" -> R.string.desc_quickstar
        "com.samsung.android.app.galaxyregistry" -> R.string.desc_registar
        "com.samsung.android.app.routineplus" -> R.string.desc_routines_plus
        "com.samsung.android.soundassistant" -> R.string.desc_sound_assistant
        "com.samsung.android.thermalguardian" -> R.string.desc_thermal_guardian
        "com.samsung.android.themedesigner" -> R.string.desc_theme_park
        "com.samsung.android.wonderland.wallpaper" -> R.string.desc_wonderland
        else -> null
    }

    private fun resolveModuleIntent(pm: PackageManager, spec: ModuleSpec): Intent? {
        val pkg = spec.packageName

        spec.forcedActivityClass?.let { clsName ->
            return Intent(Intent.ACTION_MAIN).apply {
                component = ComponentName(pkg, clsName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }

        pm.getLaunchIntentForPackage(pkg)?.let { intent ->
            return intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        val mainIntent = Intent(Intent.ACTION_MAIN).setPackage(pkg)
        val activities = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(
                mainIntent,
                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(mainIntent, PackageManager.MATCH_ALL)
        }

        val targetActivity = activities.firstOrNull { it.activityInfo?.exported == true }?.activityInfo
            ?: activities.firstOrNull()?.activityInfo

        if (targetActivity != null) {
            return Intent(Intent.ACTION_MAIN).apply {
                setClassName(pkg, targetActivity.name)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }

        return Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", pkg, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    private fun openAppDetails(packageName: String, appName: String) {
        try {
            val detailsIntent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            activity.startActivity(detailsIntent)
        } catch (_: Exception) {
            Toast.makeText(
                activity,
                activity.getString(R.string.home_launch_module_failed, appName),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun openApkMirror(spec: ModuleSpec) {
        try {
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(spec.apkMirrorUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            activity.startActivity(browserIntent)
        } catch (_: Exception) {
            Toast.makeText(
                activity,
                activity.getString(R.string.home_launch_module_failed, spec.fallbackName),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun createModuleCollator(): Collator {
        val locales = activity.resources.configuration.locales
        val primaryLocale = if (!locales.isEmpty) locales[0] else Locale.getDefault()
        return Collator.getInstance(
            when (primaryLocale.language) {
                "zh" -> Locale.SIMPLIFIED_CHINESE
                else -> primaryLocale
            }
        ).apply {
            strength = Collator.PRIMARY
        }
    }

    private fun sortKey(name: String): String {
        val normalized = name
            .replace(Regex("[^\\p{L}\\p{N}]+"), " ")
            .trim()
        return if (normalized.isNotEmpty()) normalized else name.trim()
    }

    private fun sortEntries(entries: List<ModuleEntry>, collator: Collator): List<ModuleEntry> {
        return entries.sortedWith { a, b ->
            val keyA = sortKey(a.displayName)
            val keyB = sortKey(b.displayName)

            val isNonAsciiA = keyA.any { it.code >= 0x80 }
            val isNonAsciiB = keyB.any { it.code >= 0x80 }

            val cmp = when {
                !isNonAsciiA && isNonAsciiB -> -1
                isNonAsciiA && !isNonAsciiB -> 1
                else -> collator.compare(keyA, keyB)
            }
            if (cmp != 0) cmp else a.spec.packageName.compareTo(b.spec.packageName, ignoreCase = true)
        }
    }

    private fun loadModules() {
        if (ioExecutor.isShutdown || ioExecutor.isTerminated) return
        val checkSdkEnabled = SettingsPageContent.isSdkCheckEnabled(activity)
        val pendingInstalled = mutableListOf<ModuleEntry>()
        val pendingNotInstalled = mutableListOf<ModuleEntry>()

        runCatching {
            ioExecutor.execute {
                val pm = activity.packageManager
                val fallbackIcon = getFallbackModuleIcon()

                for (spec in moduleSpecs) {
                    val bundledIcon = getBundledIcon(spec.packageName, fallbackIcon)
                    try {
                        val pkgInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            pm.getPackageInfo(spec.packageName, PackageManager.PackageInfoFlags.of(0L))
                        } else {
                            @Suppress("DEPRECATION")
                            pm.getPackageInfo(spec.packageName, 0)
                        }
                        val appInfo = pkgInfo.applicationInfo
                        val appName = appInfo?.let { pm.getApplicationLabel(it).toString() }
                            ?.takeIf { it.isNotBlank() } ?: spec.fallbackName
                        val intent = resolveModuleIntent(pm, spec)
                        val icon = extractModuleIcon(
                            pm = pm,
                            pkgInfo = pkgInfo,
                            launchIntent = intent,
                            fallbackIcon = bundledIcon
                        )

                        pendingInstalled.add(
                            ModuleEntry(
                                spec = spec,
                                isInstalled = true,
                                displayName = appName,
                                versionName = pkgInfo.versionName,
                                targetSdkVersion = if (checkSdkEnabled) appInfo?.targetSdkVersion else null,
                                icon = icon,
                                launchIntent = intent
                            )
                        )
                    } catch (_: Exception) {
                        pendingNotInstalled.add(
                            ModuleEntry(
                                spec = spec,
                                isInstalled = false,
                                displayName = spec.fallbackName,
                                versionName = null,
                                targetSdkVersion = null,
                                icon = bundledIcon,
                                launchIntent = null
                            )
                        )
                    }
                }

                val isGoodLockInstalled = pendingInstalled.any {
                    it.spec.packageName == goodLockSpec.packageName
                }
                val collator = createModuleCollator()
                val sortedInstalled = sortEntries(pendingInstalled, collator)
                val sortedNotInstalled = sortEntries(pendingNotInstalled, collator)

                if (!activity.isFinishing && !activity.isDestroyed) {
                    activity.runOnUiThread {
                        if (!activity.isFinishing && !activity.isDestroyed) {
                            renderGroupedModules(
                                installed = sortedInstalled,
                                notInstalled = sortedNotInstalled,
                                isGoodLockInstalled = isGoodLockInstalled
                            )
                        }
                    }
                }
            }
        }
    }

    private fun addSectionHeader(title: String, topMarginDp: Float) {
        listContainer.addView(TextView(activity).apply {
            text = title
            textSize = 14f
            setTextColor(onPrimaryContainerColor)
            setTypeface(typeface, Typeface.BOLD)
            includeFontPadding = false
            layoutParams = LinearLayout.LayoutParams(MP, WC).apply {
                topMargin = dpToPx(topMarginDp)
                bottomMargin = dpToPx(8f)
                marginStart = dpToPx(8f)
                marginEnd = dpToPx(8f)
            }
        })
    }

    private fun addGroupCard(entries: List<ModuleEntry>, isInstalledGroup: Boolean) {
        val total = entries.size
        if (total == 0) {
            if (isInstalledGroup) {
                listContainer.addView(TextView(activity).apply {
                    text = activity.getString(R.string.home_no_modules_installed)
                    textSize = 15f
                    setTextColor(onSurfaceVariantColor)
                    gravity = Gravity.CENTER
                    setPadding(0, dpToPx(20f), 0, dpToPx(20f))
                })
            }
            return
        }

        val groupContainer = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(MP, WC)
        }

        val outerR = dpToPx(16f).toFloat()
        val innerR = dpToPx(4f).toFloat()
        val iconParams = LinearLayout.LayoutParams(dpToPx(36f), dpToPx(36f)).apply {
            marginEnd = dpToPx(16f)
        }
        val textColParams = LinearLayout.LayoutParams(0, WC, 1f)
        val actionBtnSize = dpToPx(36f)
        val warnBtnParams = LinearLayout.LayoutParams(actionBtnSize, actionBtnSize).apply {
            marginStart = dpToPx(10f)
        }
        val updateBtnParams = LinearLayout.LayoutParams(actionBtnSize, actionBtnSize).apply {
            marginStart = dpToPx(10f)
        }
        val infoBtnParams = LinearLayout.LayoutParams(actionBtnSize, actionBtnSize).apply {
            marginStart = dpToPx(8f)
        }
        val downloadBtnParams = LinearLayout.LayoutParams(actionBtnSize, actionBtnSize).apply {
            marginStart = dpToPx(12f)
        }

        val checkSdkEnabled = SettingsPageContent.isSdkCheckEnabled(activity)

        entries.forEachIndexed { index, entry ->
            val (topR, botR) = when {
                total == 1 -> outerR to outerR
                index == 0 -> outerR to innerR
                index == total - 1 -> innerR to outerR
                else -> innerR to innerR
            }

            val row = LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = makeRowRipple(surfaceBrightColor, topR, botR)
                setPadding(dpToPx(20f), dpToPx(14f), dpToPx(16f), dpToPx(14f))
                setMinimumHeight(dpToPx(68f))
                isClickable = true
                isFocusable = true
                layoutParams = LinearLayout.LayoutParams(MP, WC).apply {
                    if (index < total - 1) bottomMargin = dpToPx(2f)
                }
                setOnClickListener {
                    OptimizeEngine.vibrateTick(activity)
                    if (isInstalledGroup) {
                        val targetIntent = entry.launchIntent
                        if (targetIntent == null) {
                            Toast.makeText(
                                activity,
                                activity.getString(R.string.home_launch_module_failed, entry.displayName),
                                Toast.LENGTH_SHORT
                            ).show()
                            return@setOnClickListener
                        }
                        try {
                            activity.startActivity(targetIntent)
                        } catch (_: Exception) {
                            openAppDetails(entry.spec.packageName, entry.displayName)
                        }
                    } else {
                        openApkMirror(entry.spec)
                    }
                }
            }

            row.addView(ImageView(activity).apply {
                entry.icon?.let { setImageDrawable(it) }
                scaleType = ImageView.ScaleType.FIT_CENTER
                layoutParams = iconParams
            })

            val textCol = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_VERTICAL
                layoutParams = textColParams
            }

            textCol.addView(TextView(activity).apply {
                text = entry.displayName
                textSize = 16f
                setTextColor(onSurfaceColor)
                setTypeface(typeface, Typeface.BOLD)
                includeFontPadding = false
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
            })

            val subtitleText = if (isInstalledGroup) {
                entry.versionName?.takeIf { it.isNotBlank() }
            } else {
                descriptionResForPackage(entry.spec.packageName)?.let(activity::getString)
            }

            if (subtitleText != null) {
                textCol.addView(TextView(activity).apply {
                    text = subtitleText
                    textSize = 13f
                    setTextColor(onSurfaceVariantColor)
                    alpha = 0.8f
                    includeFontPadding = false
                    maxLines = if (isInstalledGroup) 1 else 2
                    ellipsize = TextUtils.TruncateAt.END
                    layoutParams = LinearLayout.LayoutParams(MP, WC).apply {
                        topMargin = dpToPx(2f)
                    }
                })
            }

            row.addView(textCol)

            if (isInstalledGroup) {
                val targetSdk = entry.targetSdkVersion
                if (checkSdkEnabled && targetSdk != null && targetSdk != Build.VERSION.SDK_INT) {
                    val warnBtn = ImageView(activity).apply {
                        setImageDrawable(ContextCompat.getDrawable(activity, R.drawable.priority_high_24px))
                        setColorFilter(onErrorContainerColor, PorterDuff.Mode.SRC_ATOP)
                        background = makeCircleActionRipple(errorContainerColor, errorColor)
                        scaleType = ImageView.ScaleType.CENTER_INSIDE
                        val inset = dpToPx(8f)
                        setPadding(inset, inset, inset, inset)
                        contentDescription = activity.getString(
                            R.string.module_sdk_warning_content_desc,
                            entry.displayName
                        )
                        isClickable = true
                        isFocusable = true
                        layoutParams = warnBtnParams
                        setOnClickListener {
                            OptimizeEngine.vibrateTick(activity)
                            showSdkMismatchDialog(entry)
                        }
                    }
                    row.addView(warnBtn)
                }

                val updateBtn = ImageView(activity).apply {
                    setImageDrawable(ContextCompat.getDrawable(activity, R.drawable.mobile_arrow_down_24px))
                    setColorFilter(navSelectedIconColor, PorterDuff.Mode.SRC_ATOP)
                    background = makeCircleActionRipple(navSelectedPillColor, navSelectedIconColor)
                    scaleType = ImageView.ScaleType.CENTER_INSIDE
                    val inset = dpToPx(8f)
                    setPadding(inset, inset, inset, inset)
                    contentDescription = entry.displayName
                    isClickable = true
                    isFocusable = true
                    layoutParams = updateBtnParams
                    setOnClickListener {
                        OptimizeEngine.vibrateTick(activity)
                        openApkMirror(entry.spec)
                    }
                }
                row.addView(updateBtn)

                val infoBtn = ImageView(activity).apply {
                    setImageDrawable(ContextCompat.getDrawable(activity, R.drawable.info_24px))
                    setColorFilter(navSelectedIconColor, PorterDuff.Mode.SRC_ATOP)
                    background = makeCircleActionRipple(navSelectedPillColor, navSelectedIconColor)
                    scaleType = ImageView.ScaleType.CENTER_INSIDE
                    val inset = dpToPx(8f)
                    setPadding(inset, inset, inset, inset)
                    contentDescription = activity.getString(
                        R.string.module_info_content_desc,
                        entry.displayName
                    )
                    isClickable = true
                    isFocusable = true
                    layoutParams = infoBtnParams
                    setOnClickListener {
                        OptimizeEngine.vibrateTick(activity)
                        openAppDetails(entry.spec.packageName, entry.displayName)
                    }
                }
                row.addView(infoBtn)
            } else {
                val downloadBtn = ImageView(activity).apply {
                    setImageDrawable(ContextCompat.getDrawable(activity, R.drawable.download_24px))
                    setColorFilter(navSelectedIconColor, PorterDuff.Mode.SRC_ATOP)
                    background = makeCircleActionRipple(navSelectedPillColor, navSelectedIconColor)
                    scaleType = ImageView.ScaleType.CENTER_INSIDE
                    val inset = dpToPx(8f)
                    setPadding(inset, inset, inset, inset)
                    contentDescription = activity.getString(
                        R.string.module_download_content_desc,
                        entry.displayName
                    )
                    isClickable = true
                    isFocusable = true
                    layoutParams = downloadBtnParams
                    setOnClickListener {
                        OptimizeEngine.vibrateTick(activity)
                        openApkMirror(entry.spec)
                    }
                }
                row.addView(downloadBtn)
            }

            groupContainer.addView(row)
        }

        listContainer.addView(groupContainer)
    }

    private fun renderGroupedModules(
        installed: List<ModuleEntry>,
        notInstalled: List<ModuleEntry>,
        isGoodLockInstalled: Boolean
    ) {
        if (!::listContainer.isInitialized || !::warningBanner.isInitialized) return

        warningBanner.visibility = if (isGoodLockInstalled) {
            LinearLayout.GONE
        } else {
            LinearLayout.VISIBLE
        }

        listContainer.removeAllViews()

        addSectionHeader(activity.getString(R.string.module_section_installed), topMarginDp = 0f)
        addGroupCard(installed, isInstalledGroup = true)

        if (notInstalled.isNotEmpty()) {
            addSectionHeader(activity.getString(R.string.module_section_not_installed), topMarginDp = 18f)
            addGroupCard(notInstalled, isInstalledGroup = false)
        }
    }
}
