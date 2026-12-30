package com.HeheJuice.OneTune.app

import android.content.Intent
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.PorterDuff
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.Window
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.HeheJuice.OneTune.R
import com.HeheJuice.OneTune.util.MonetColorManager
import com.HeheJuice.OneTune.util.OptimizeEngine
import com.google.android.material.color.MaterialColors
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class Copyright : AppCompatActivity() {

    private data class LicenseEntry(
        val nameRes: Int,
        val authorRes: Int,
        val versionRes: Int,
        val licenseBadgeRes: Int,
        val summaryRes: Int,
        val urlRes: Int
    )

    private var surfaceContainerColor: Int = 0
    private var surfaceBrightColor: Int = 0
    private var primaryContainerColor: Int = 0
    private var onPrimaryContainerColor: Int = 0
    private var onSurfaceColor: Int = 0
    private var onSurfaceVariantColor: Int = 0

    private val feedbackTargets = mutableListOf<OptimizeEngine.FeedbackTarget>()

    private fun dpToPx(dp: Float): Int = OptimizeEngine.dpToPx(dp)

    private fun makeCardRipple(contentColor: Int, radiusPx: Float): RippleDrawable {
        val content = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radiusPx
            setColor(contentColor)
        }
        val mask = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radiusPx
            setColor(Color.WHITE)
        }
        val rippleColor = ColorStateList.valueOf(
            ColorUtils.setAlphaComponent(onSurfaceVariantColor, 40)
        )
        return RippleDrawable(rippleColor, content, mask)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()

        val isDark = (resources.configuration.uiMode and
            Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.isAppearanceLightStatusBars = !isDark
        controller.isAppearanceLightNavigationBars = !isDark

        MonetColorManager.applyToActivity(this)

        surfaceContainerColor = MaterialColors.getColor(
            this,
            com.google.android.material.R.attr.colorSurfaceContainer,
            if (isDark) Color.parseColor("#1C1B1F") else Color.parseColor("#FEF7FF")
        )
        surfaceBrightColor = MaterialColors.getColor(
            this,
            com.google.android.material.R.attr.colorSurfaceBright,
            if (isDark) Color.parseColor("#3B3B3E") else Color.parseColor("#FFFFFF")
        )
        primaryContainerColor = MaterialColors.getColor(
            this,
            com.google.android.material.R.attr.colorPrimaryContainer,
            Color.parseColor("#E8DEF8")
        )
        onPrimaryContainerColor = MaterialColors.getColor(
            this,
            com.google.android.material.R.attr.colorOnPrimaryContainer,
            if (isDark) Color.parseColor("#EADDFF") else Color.parseColor("#4F378B")
        )
        onSurfaceColor = MaterialColors.getColor(
            this,
            com.google.android.material.R.attr.colorOnSurface,
            if (isDark) Color.parseColor("#E6E1E5") else Color.parseColor("#1C1B1F")
        )
        onSurfaceVariantColor = MaterialColors.getColor(
            this,
            com.google.android.material.R.attr.colorOnSurfaceVariant,
            if (isDark) Color.parseColor("#CAC4D0") else Color.parseColor("#49454F")
        )

        val mainContainer = FrameLayout(this).apply {
            setBackgroundColor(surfaceContainerColor)
            clipChildren = false
            clipToPadding = false
        }

        val scrollView = ScrollView(this).apply {
            isVerticalScrollBarEnabled = false
            clipToPadding = false
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            clipChildren = false
            clipToPadding = false
        }

        root.addView(TextView(this).apply {
            text = getString(R.string.copyright_title)
            textSize = 32f
            setTextColor(onPrimaryContainerColor)
            setTypeface(typeface, Typeface.BOLD)
            includeFontPadding = false
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dpToPx(4f)
                bottomMargin = dpToPx(16f)
                marginStart = dpToPx(8f)
                marginEnd = dpToPx(8f)
            }
        })

        val licenses = listOf(
            LicenseEntry(
                R.string.license_material_symbols_name,
                R.string.license_material_symbols_author,
                R.string.license_material_symbols_version,
                R.string.copyright_license_apache_2_0,
                R.string.license_material_symbols_summary,
                R.string.license_material_symbols_url
            ),
            LicenseEntry(
                R.string.license_material_components_name,
                R.string.license_material_components_author,
                R.string.license_material_components_version,
                R.string.copyright_license_apache_2_0,
                R.string.license_material_components_summary,
                R.string.license_material_components_url
            ),
            LicenseEntry(
                R.string.license_material_kolor_name,
                R.string.license_material_kolor_author,
                R.string.license_material_kolor_version,
                R.string.copyright_license_apache_2_0,
                R.string.license_material_kolor_summary,
                R.string.license_material_kolor_url
            ),
            LicenseEntry(
                R.string.license_androidx_core_name,
                R.string.license_androidx_core_author,
                R.string.license_androidx_core_version,
                R.string.copyright_license_apache_2_0,
                R.string.license_androidx_core_summary,
                R.string.license_androidx_core_url
            ),
            LicenseEntry(
                R.string.license_androidx_appcompat_name,
                R.string.license_androidx_appcompat_author,
                R.string.license_androidx_appcompat_version,
                R.string.copyright_license_apache_2_0,
                R.string.license_androidx_appcompat_summary,
                R.string.license_androidx_appcompat_url
            ),
            LicenseEntry(
                R.string.license_recyclerview_name,
                R.string.license_recyclerview_author,
                R.string.license_recyclerview_version,
                R.string.copyright_license_apache_2_0,
                R.string.license_recyclerview_summary,
                R.string.license_recyclerview_url
            ),
            LicenseEntry(
                R.string.license_constraintlayout_name,
                R.string.license_constraintlayout_author,
                R.string.license_constraintlayout_version,
                R.string.copyright_license_apache_2_0,
                R.string.license_constraintlayout_summary,
                R.string.license_constraintlayout_url
            ),
            LicenseEntry(
                R.string.license_kotlin_stdlib_name,
                R.string.license_kotlin_stdlib_author,
                R.string.license_kotlin_stdlib_version,
                R.string.copyright_license_apache_2_0,
                R.string.license_kotlin_stdlib_summary,
                R.string.license_kotlin_stdlib_url
            )
        )

        val cardRadius = dpToPx(20f).toFloat()
        for (entry in licenses) {
            root.addView(buildLicenseCard(entry, cardRadius))
        }

        scrollView.addView(root)

        val topScrim = View(this).apply {
    layoutParams = FrameLayout.LayoutParams(
        FrameLayout.LayoutParams.MATCH_PARENT, dpToPx(32f)
    )
    background = GradientDrawable(
        GradientDrawable.Orientation.TOP_BOTTOM,
        intArrayOf(
            ColorUtils.setAlphaComponent(surfaceContainerColor, 250),
            ColorUtils.setAlphaComponent(surfaceContainerColor, 100),
            ColorUtils.setAlphaComponent(surfaceContainerColor, 0)
        )
    )
}

val bottomScrim = View(this).apply {
    layoutParams = FrameLayout.LayoutParams(
        FrameLayout.LayoutParams.MATCH_PARENT, dpToPx(32f)
    ).apply {
        gravity = Gravity.BOTTOM
    }
    background = GradientDrawable(
        GradientDrawable.Orientation.BOTTOM_TOP,
        intArrayOf(
            ColorUtils.setAlphaComponent(surfaceContainerColor, 250),
            ColorUtils.setAlphaComponent(surfaceContainerColor, 100),
            ColorUtils.setAlphaComponent(surfaceContainerColor, 0)
        )
    )
}


        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.TRANSPARENT)
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            )
            clipChildren = false
            clipToPadding = false
        }

        val backBtnSize = dpToPx(50f)
        val backBtnPad = dpToPx(12f)
        val backBtn = ImageView(this).apply {
            setImageDrawable(ContextCompat.getDrawable(this@Copyright, R.drawable.arrow_back_24px))
            setColorFilter(onSurfaceColor, PorterDuff.Mode.SRC_ATOP)
            background = OptimizeEngine.circleBackground(surfaceBrightColor)
            scaleType = ImageView.ScaleType.CENTER_INSIDE
            setPadding(backBtnPad, backBtnPad, backBtnPad, backBtnPad)
            layoutParams = LinearLayout.LayoutParams(backBtnSize, backBtnSize)
            isClickable = true
            isFocusable = true
            contentDescription = getString(R.string.back_content_desc)
            setOnClickListener {
                OptimizeEngine.vibrateTick(this@Copyright)
                finish()
            }
        }
        topBar.addView(backBtn)
        feedbackTargets += OptimizeEngine.FeedbackTarget(backBtn)

        mainContainer.addView(scrollView)
        mainContainer.addView(topScrim)
        mainContainer.addView(bottomScrim)
        mainContainer.addView(topBar)
        setContentView(mainContainer)

        ViewCompat.setOnApplyWindowInsetsListener(mainContainer) { _, insets ->
            val statusBarTop = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            val navBarBottom = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom

            topBar.setPadding(
                dpToPx(16f),
                statusBarTop + dpToPx(8f),
                dpToPx(16f),
                dpToPx(8f)
            )

            val scrimHeight = statusBarTop + dpToPx(8f + 50f + 8f + 12f)
            val scrimParams = topScrim.layoutParams as FrameLayout.LayoutParams
            scrimParams.height = scrimHeight
            topScrim.layoutParams = scrimParams

            val bottomScrimHeight = navBarBottom + dpToPx(20f)
val bottomParams = bottomScrim.layoutParams as FrameLayout.LayoutParams
bottomParams.height = bottomScrimHeight
bottomScrim.layoutParams = bottomParams


            val totalTopBarHeight = statusBarTop + dpToPx(8f + 50f + 8f)
            root.setPadding(
                dpToPx(16f),
                totalTopBarHeight,
                dpToPx(16f),
                navBarBottom + dpToPx(56f)
            )
            insets
        }
    }

    private fun buildLicenseCard(entry: LicenseEntry, radiusPx: Float): LinearLayout {
        val name = getString(entry.nameRes)
        val author = getString(entry.authorRes)
        val version = getString(entry.versionRes)
        val badgeText = getString(entry.licenseBadgeRes)

        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = makeCardRipple(surfaceBrightColor, radiusPx)
            setPadding(dpToPx(20f), dpToPx(18f), dpToPx(20f), dpToPx(18f))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dpToPx(12f)
            }
            isClickable = true
            isFocusable = true
            setOnClickListener {
                OptimizeEngine.vibrateTick(this@Copyright)
                showLicenseDialog(entry)
            }

            addView(LinearLayout(this@Copyright).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.TOP
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )

                addView(TextView(this@Copyright).apply {
                    text = name
                    textSize = 17f
                    setTextColor(onSurfaceColor)
                    setTypeface(typeface, Typeface.BOLD)
                    includeFontPadding = false
                    layoutParams = LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                    ).apply {
                        marginEnd = dpToPx(12f)
                    }
                })

                addView(TextView(this@Copyright).apply {
                    text = version
                    textSize = 14f
                    setTextColor(onSurfaceVariantColor)
                    setTypeface(typeface, Typeface.BOLD)
                    includeFontPadding = false
                })
            })

            addView(TextView(this@Copyright).apply {
                text = author
                textSize = 14f
                setTextColor(onSurfaceVariantColor)
                alpha = 0.8f
                includeFontPadding = false
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = dpToPx(4f)
                    bottomMargin = dpToPx(12f)
                }
            })

            addView(TextView(this@Copyright).apply {
                text = badgeText
                textSize = 13f
                setTextColor(onPrimaryContainerColor)
                setTypeface(typeface, Typeface.BOLD)
                includeFontPadding = false
                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = dpToPx(999f).toFloat()
                    setColor(ColorUtils.setAlphaComponent(primaryContainerColor, 140))
                }
                setPadding(dpToPx(12f), dpToPx(6f), dpToPx(12f), dpToPx(6f))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            })
        }
    }

    private fun showLicenseDialog(entry: LicenseEntry) {
        val message = buildString {
            append(getString(entry.authorRes))
            append(" · ")
            append(getString(R.string.copyright_dialog_version_fmt, getString(entry.versionRes)))
            append("\n\n")
            append(getString(entry.summaryRes))
        }

        MaterialAlertDialogBuilder(this)
            .setTitle(getString(entry.nameRes))
            .setMessage(message)
            .setPositiveButton(getString(R.string.copyright_dialog_open_url)) { _, _ ->
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(getString(entry.urlRes))))
            }
            .setNegativeButton(getString(R.string.copyright_dialog_close), null)
            .show()
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        for (t in feedbackTargets) t.handleEvent(ev)
        return super.dispatchTouchEvent(ev)
    }

    override fun onDestroy() {
        feedbackTargets.forEach { it.destroy() }
        feedbackTargets.clear()
        super.onDestroy()
    }
}
