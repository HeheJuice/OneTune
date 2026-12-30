package com.HeheJuice.OneTune.app

import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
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
import androidx.core.view.doOnLayout
import com.HeheJuice.OneTune.R
import com.HeheJuice.OneTune.util.MonetColorManager
import com.HeheJuice.OneTune.util.OptimizeEngine
import com.HeheJuice.OneTune.util.Sine
import com.google.android.material.color.MaterialColors
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.URL
import java.net.UnknownHostException
import java.util.concurrent.Executors
import javax.net.ssl.HttpsURLConnection

class UpdatePageActivity : AppCompatActivity() {

    companion object {
        private const val REPO_OWNER = "HeheJuice"
        private const val REPO_NAME = "OneTune"

        private const val REPO_HTML = "https://github.com/$REPO_OWNER/$REPO_NAME"
        private const val REPO_RELEASES = "$REPO_HTML/releases"
        private const val REPO_LICENSE = "$REPO_HTML/blob/main/LICENSE"
        private const val REPO_PRIVACY = "$REPO_HTML/blob/main/Privacy_Policy.txt"
        private const val REPO_LATEST_API =
            "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/releases/latest"

        private const val CREDIT_HEHE_USERNAME = "HeheJuice"
        private const val CREDIT_HEHE_CACHE = "hehejuice_avatar.png"
        private const val CREDIT_HEHE_TELEGRAM = "HeheJuice"
        private const val CREDIT_HEHE_INSTAGRAM = "hehejuice_"
        private const val CREDIT_MITOVER_USERNAME = "MiToverG422"
        private const val CREDIT_MITOVER_CACHE = "mitover_avatar.png"
    }

    private enum class UpdateStatus {
        CHECKING,
        NO_INTERNET,
        FAILED_TO_LOAD,
        UPDATE_AVAILABLE,
        UP_TO_DATE
    }

    private var appNameSine: Sine? = null
    private var lastAppNameAnimMs = 0L
    private var appNameAnimCooldownUntilMs = 0L

    private lateinit var updateRowContainer: LinearLayout
    private lateinit var updateStatusText: TextView
    private lateinit var updateArrowIcon: ImageView

    private var surfaceContainerColor: Int = 0
    private var primaryContainerColor: Int = 0
    private var tertiaryContainerColor: Int = 0
    private var onPrimaryContainerColor: Int = 0
    private var onTertiaryContainerColor: Int = 0
    private var surfaceBrightColor: Int = 0
    private var onSurfaceColor: Int = 0
    private var onSurfaceVariantColor: Int = 0

    private val feedbackTargets = mutableListOf<OptimizeEngine.FeedbackTarget>()
    private val ioExecutor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    private fun dpToPx(dp: Float): Int = OptimizeEngine.dpToPx(dp)
    private fun dpToPx(dp: Int): Int = OptimizeEngine.dpToPx(dp)

    private fun makeRowRipple(contentColor: Int, topRadius: Float, bottomRadius: Float): RippleDrawable {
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

    override fun onCreate(savedInstanceState: Bundle?) {
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()

        val isDark = (resources.configuration.uiMode and
                Configuration.UI_MODE_NIGHT_MASK) ==
                Configuration.UI_MODE_NIGHT_YES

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
        onPrimaryContainerColor = MaterialColors.getColor(
            this,
            com.google.android.material.R.attr.colorOnPrimaryContainer,
            if (isDark) Color.parseColor("#EADDFF") else Color.parseColor("#4F378B")
        )
        onTertiaryContainerColor = MaterialColors.getColor(
            this,
            com.google.android.material.R.attr.colorOnTertiaryContainer,
            if (isDark) Color.parseColor("#FFD8E4") else Color.parseColor("#31111D")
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
        primaryContainerColor = MaterialColors.getColor(
            this,
            com.google.android.material.R.attr.colorPrimaryContainer,
            Color.parseColor("#E8DEF8")
        )
        tertiaryContainerColor = MaterialColors.getColor(
            this,
            com.google.android.material.R.attr.colorTertiaryContainer,
            Color.parseColor("#FFD8E4")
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
            text = getString(R.string.setting_updates_and_about)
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

        val cardCornerRadiusPx = dpToPx(16f).toFloat()
        val gradientBg = OptimizeEngine.monetDiagonalGradient(
            primaryContainerColor, tertiaryContainerColor, cardCornerRadiusPx
        )

        val appInfoCard = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            clipChildren = false
            clipToPadding = false
            background = gradientBg
            setPadding(dpToPx(20f), dpToPx(20f), dpToPx(20f), dpToPx(20f))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dpToPx(8f)
                bottomMargin = dpToPx(16f)
            }
            isClickable = true
            isFocusable = true
            setOnClickListener {
                if (playAppNameAnimation(force = true)) OptimizeEngine.vibrateTick(this@UpdatePageActivity)
            }
        }

        val appIconDrawable = try {
            packageManager.getApplicationIcon(packageName)
        } catch (_: Exception) {
            null
        }
        if (appIconDrawable != null) {
            appInfoCard.addView(ImageView(this).apply {
                setImageDrawable(appIconDrawable)
                scaleType = ImageView.ScaleType.CENTER_CROP
                layoutParams = LinearLayout.LayoutParams(dpToPx(64f), dpToPx(64f)).apply {
                    marginEnd = dpToPx(16f)
                }
            })
        }

        val infoColumn = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            clipChildren = false
            clipToPadding = false
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        }

        val sineAppName = Sine(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            textSizeSp = 22f
            setText(getString(R.string.app_name), onPrimaryContainerColor)
        }
        appNameSine = sineAppName
        infoColumn.addView(sineAppName)
        sineAppName.doOnLayout { playAppNameAnimation() }

        val currentVersionName = getVersionName().let {
            if (it.startsWith("v", ignoreCase = true)) it else "v$it"
        }

        updateRowContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dpToPx(4f)
            }
            isClickable = false
            isFocusable = false
        }

        updateRowContainer.addView(TextView(this).apply {
            text = currentVersionName
            textSize = 14f
            setTextColor(onPrimaryContainerColor)
            alpha = 0.85f
            includeFontPadding = false
        })

        updateRowContainer.addView(TextView(this).apply {
            text = " · "
            textSize = 14f
            setTextColor(onPrimaryContainerColor)
            alpha = 0.65f
            includeFontPadding = false
        })

        updateStatusText = TextView(this).apply {
            text = getString(R.string.status_checking_for_updates)
            textSize = 14f
            setTextColor(onPrimaryContainerColor)
            setTypeface(typeface, Typeface.BOLD)
            includeFontPadding = false
        }
        updateRowContainer.addView(updateStatusText)

        updateArrowIcon = ImageView(this).apply {
            setImageDrawable(
                ContextCompat.getDrawable(this@UpdatePageActivity, R.drawable.keyboard_arrow_right_24px)
            )
            setColorFilter(onPrimaryContainerColor, PorterDuff.Mode.SRC_ATOP)
            scaleType = ImageView.ScaleType.CENTER_INSIDE
            visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(dpToPx(20f), dpToPx(20f)).apply {
                marginStart = dpToPx(4f)
            }
        }
        updateRowContainer.addView(updateArrowIcon)

        infoColumn.addView(updateRowContainer)
        appInfoCard.addView(infoColumn)
        root.addView(appInfoCard)

        val outerRadiusPx = dpToPx(16f).toFloat()
        val innerRadiusPx = dpToPx(4f).toFloat()
        val infoGroup = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dpToPx(16f) }
        }

        fun addRowIcon(row: LinearLayout, iconResId: Int) {
            val iconView = ImageView(this).apply {
                setImageDrawable(ContextCompat.getDrawable(this@UpdatePageActivity, iconResId))
                setColorFilter(onSurfaceVariantColor, PorterDuff.Mode.SRC_ATOP)
                layoutParams = LinearLayout.LayoutParams(dpToPx(24f), dpToPx(24f))
                    .apply { marginEnd = dpToPx(16f) }
            }
            row.addView(iconView, 0)
        }

        fun buildRow(
            topRes: Float, bottomRes: Float, iconRes: Int,
            labelText: String, subText: String, url: String?,
            onClickOverride: (() -> Unit)?, bottomMargin: Int
        ): LinearLayout {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = makeRowRipple(surfaceBrightColor, topRes, bottomRes)
                setPadding(dpToPx(20f), dpToPx(16f), dpToPx(20f), dpToPx(16f))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    if (bottomMargin > 0) this.bottomMargin = dpToPx(bottomMargin.toFloat())
                }
                setMinimumHeight(dpToPx(56f))
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    if (onClickOverride != null) onClickOverride()
                    else if (!url.isNullOrEmpty()) {
                        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    }
                }
            }
            addRowIcon(row, iconRes)
            val textCol = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                )
            }
            textCol.addView(TextView(this).apply {
                text = labelText
                textSize = 16f
                setTextColor(onSurfaceColor)
                setTypeface(typeface, Typeface.BOLD)
            })
            textCol.addView(TextView(this).apply {
                text = subText
                textSize = 14f
                setTextColor(onSurfaceVariantColor)
                alpha = 0.7f
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = dpToPx(2f) }
            })
            row.addView(textCol)
            row.addView(ImageView(this).apply {
                setImageDrawable(ContextCompat.getDrawable(this@UpdatePageActivity, R.drawable.arrow_forward_24px))
                setColorFilter(onSurfaceVariantColor, PorterDuff.Mode.SRC_ATOP)
                layoutParams = LinearLayout.LayoutParams(dpToPx(24f), dpToPx(24f))
                    .apply { marginStart = dpToPx(8f) }
            })
            return row
        }

        infoGroup.addView(
            buildRow(
                outerRadiusPx, innerRadiusPx, R.drawable.code_24px,
                getString(R.string.view_source_code),
                getString(R.string.desc_source),
                REPO_HTML, null, 2
            )
        )
        infoGroup.addView(
            buildRow(
                innerRadiusPx, innerRadiusPx, R.drawable.license_24px,
                getString(R.string.view_license),
                getString(R.string.desc_license),
                REPO_LICENSE, null, 2
            )
        )
        infoGroup.addView(
            buildRow(
                innerRadiusPx, innerRadiusPx, R.drawable.policy_24px,
                getString(R.string.view_privacy),
                getString(R.string.desc_privacy),
                REPO_PRIVACY, null, 2
            )
        )
        infoGroup.addView(
            buildRow(
                innerRadiusPx, outerRadiusPx, R.drawable.copyright_24px,
                getString(R.string.view_copyright),
                getString(R.string.desc_copyright),
                null,
                onClickOverride = {
                    OptimizeEngine.vibrateTick(this)
                    startActivity(Intent(this, Copyright::class.java))
                },
                bottomMargin = 0
            )
        )

        root.addView(infoGroup)

        root.addView(TextView(this).apply {
            text = getString(R.string.acknowledgments)
            textSize = 14f
            setTextColor(onPrimaryContainerColor)
            setTypeface(typeface, Typeface.BOLD)
            setPadding(dpToPx(8f), dpToPx(6f), dpToPx(8f), dpToPx(8f))
        })

        val creditsGroup = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dpToPx(16f) }
        }

        val creditRowHeightPx = dpToPx(72f)
        val creditAvatarSizePx = dpToPx(40f)
        val creditPaddingPx = dpToPx(16f)

        fun buildCreditRow(
            topRes: Float, bottomRes: Float, avatarRes: Int?, avatarLetter: Char = 'N',
            name: String, descText: String, hasBottomMargin: Boolean,
            onClick: () -> Unit
        ): Pair<LinearLayout, ImageView> {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = makeRowRipple(surfaceBrightColor, topRes, bottomRes)
                setPadding(creditPaddingPx, 0, creditPaddingPx, 0)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, creditRowHeightPx
                ).apply {
                    if (hasBottomMargin) bottomMargin = dpToPx(2f)
                }
                isClickable = true
                isFocusable = true
                setOnClickListener { onClick() }
            }
            val avatarContainer = FrameLayout(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    creditAvatarSizePx, creditAvatarSizePx
                ).apply { marginEnd = dpToPx(16f) }
            }
            val avatar = ImageView(this).apply {
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
                )
                if (avatarRes != null) setImageResource(avatarRes)
                else setImageBitmap(
                    createMonetLetterCircle(
                        letter = avatarLetter, sizePx = creditAvatarSizePx,
                        backgroundColor = primaryContainerColor, textColor = onPrimaryContainerColor
                    )
                )
                scaleType = ImageView.ScaleType.CENTER_CROP
                background = OptimizeEngine.circleBackground(Color.TRANSPARENT)
                clipToOutline = true
            }
            avatarContainer.addView(avatar)
            row.addView(avatarContainer)

            val textCol = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                )
            }
            textCol.addView(TextView(this).apply {
                text = name
                textSize = 16f
                setTextColor(onSurfaceColor)
                setTypeface(typeface, Typeface.BOLD)
                includeFontPadding = false
            })
            textCol.addView(TextView(this).apply {
                text = descText
                textSize = 14f
                setTextColor(onSurfaceVariantColor)
                alpha = 0.7f
                includeFontPadding = false
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = dpToPx(4f) }
            })
            row.addView(textCol)
            row.addView(ImageView(this).apply {
                setImageDrawable(ContextCompat.getDrawable(this@UpdatePageActivity, R.drawable.arrow_forward_24px))
                setColorFilter(onSurfaceVariantColor, PorterDuff.Mode.SRC_ATOP)
                layoutParams = LinearLayout.LayoutParams(dpToPx(24f), dpToPx(24f))
                    .apply { marginStart = dpToPx(8f) }
            })
            return row to avatar
        }

        val hehePair = buildCreditRow(
            outerRadiusPx, innerRadiusPx,
            R.drawable.hehejuice, 'H', "HeheJuice",
            getString(R.string.credit_hehejuice_desc),
            hasBottomMargin = true
        ) {
            startActivity(Intent(this, Cosine::class.java).apply {
                putExtra(Cosine.EXTRA_TITLE, "HeheJuice")
                putExtra(Cosine.EXTRA_DESC, getString(R.string.credit_hehejuice_desc))
                putExtra(Cosine.EXTRA_AVATAR_RES, R.drawable.hehejuice)
                putExtra(Cosine.EXTRA_AVATAR_LETTER, "H")
                putExtra(Cosine.EXTRA_GITHUB_USERNAME, CREDIT_HEHE_USERNAME)
                putExtra(Cosine.EXTRA_AVATAR_CACHE_NAME, CREDIT_HEHE_CACHE)
                putExtra(Cosine.EXTRA_GITHUB_URL, "https://github.com/HeheJuice")
                putExtra(Cosine.EXTRA_TELEGRAM_USERNAME, CREDIT_HEHE_TELEGRAM)
                putExtra(Cosine.EXTRA_INSTAGRAM_USERNAME, CREDIT_HEHE_INSTAGRAM)

                putExtra(Cosine.EXTRA_OTHER_COUNT, 4)
                putExtra(Cosine.EXTRA_OTHER_1_REPO, "HeheJuice/OneUI-Lockscreen-Font-EXT")
                putExtra(Cosine.EXTRA_OTHER_1_TITLE, "OneUI-Lockscreen-Font-EXT")
                putExtra(Cosine.EXTRA_OTHER_1_ICON_RES, R.drawable.brand_family_24px)
                putExtra(Cosine.EXTRA_OTHER_2_REPO, "HeheJuice/OneUI-Settings-Hook")
                putExtra(Cosine.EXTRA_OTHER_2_TITLE, "OneUI-Settings-Hook")
                putExtra(Cosine.EXTRA_OTHER_2_ICON_RES, R.drawable.healing_24px)
                putExtra(Cosine.EXTRA_OTHER_3_REPO, "HeheJuice/Crash-Logs-Browser")
                putExtra(Cosine.EXTRA_OTHER_3_TITLE, "Crash-Logs-Browser")
                putExtra(Cosine.EXTRA_OTHER_3_ICON_RES, R.drawable.bug_report_24px)
                putExtra(Cosine.EXTRA_OTHER_4_REPO, "HeheJuice/Tangent-Lyrics")
                putExtra(Cosine.EXTRA_OTHER_4_TITLE, "Tangent-Lyrics")
                putExtra(Cosine.EXTRA_OTHER_4_ICON_RES, R.drawable.music_note_2_24px)
            })
        }
        creditsGroup.addView(hehePair.first)
        val heheAvatar = hehePair.second

        val mitoverPair = buildCreditRow(
            innerRadiusPx, outerRadiusPx,
            R.drawable.mortismi, 'M', "MiToverG422",
            getString(R.string.credit_mortis_desc),
            hasBottomMargin = false
        ) {
            startActivity(Intent(this, Cosine::class.java).apply {
                putExtra(Cosine.EXTRA_TITLE, "MiToverG422")
                putExtra(Cosine.EXTRA_DESC, getString(R.string.credit_mortis_desc))
                putExtra(Cosine.EXTRA_AVATAR_RES, R.drawable.mortismi)
                putExtra(Cosine.EXTRA_AVATAR_LETTER, "M")
                putExtra(Cosine.EXTRA_GITHUB_USERNAME, CREDIT_MITOVER_USERNAME)
                putExtra(Cosine.EXTRA_AVATAR_CACHE_NAME, CREDIT_MITOVER_CACHE)
                putExtra(Cosine.EXTRA_GITHUB_URL, "https://github.com/MiToverG422")
                putExtra(Cosine.EXTRA_OTHER_COUNT, 1)
                putExtra(Cosine.EXTRA_OTHER_1_REPO, "MiToverG422/ONextBox")
                putExtra(Cosine.EXTRA_OTHER_1_TITLE, "ONextBox")
                putExtra(Cosine.EXTRA_OTHER_1_ICON_RES, R.drawable.handyman_24px)
            })
        }
        creditsGroup.addView(mitoverPair.first)
        val mitoverAvatar = mitoverPair.second

        root.addView(creditsGroup)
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
            setImageDrawable(ContextCompat.getDrawable(this@UpdatePageActivity, R.drawable.arrow_back_24px))
            setColorFilter(onSurfaceColor, PorterDuff.Mode.SRC_ATOP)
            background = OptimizeEngine.circleBackground(surfaceBrightColor)
            scaleType = ImageView.ScaleType.CENTER_INSIDE
            setPadding(backBtnPad, backBtnPad, backBtnPad, backBtnPad)
            layoutParams = LinearLayout.LayoutParams(backBtnSize, backBtnSize)
            isClickable = true
            isFocusable = true
            contentDescription = getString(R.string.back_content_desc)
            setOnClickListener {
                OptimizeEngine.vibrateTick(this@UpdatePageActivity)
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

        loadGithubAvatar(heheAvatar, CREDIT_HEHE_USERNAME, CREDIT_HEHE_CACHE)
        loadGithubAvatar(mitoverAvatar, CREDIT_MITOVER_USERNAME, CREDIT_MITOVER_CACHE)
        checkForUpdates()
    }

    override fun onResume() {
        super.onResume()
        playAppNameAnimation()
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        for (t in feedbackTargets) t.handleEvent(ev)
        return super.dispatchTouchEvent(ev)
    }

    override fun onDestroy() {
        ioExecutor.shutdownNow()
        mainHandler.removeCallbacksAndMessages(null)
        feedbackTargets.forEach { it.destroy() }
        feedbackTargets.clear()
        super.onDestroy()
    }

    private fun isNetworkConnected(): Boolean {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    private fun checkForUpdates() {
        applyUpdateStatus(UpdateStatus.CHECKING)
        if (ioExecutor.isShutdown) return

        if (!isNetworkConnected()) {
            applyUpdateStatus(UpdateStatus.NO_INTERNET)
            return
        }

        ioExecutor.execute {
            var connection: HttpsURLConnection? = null
            try {
                connection = (URL(REPO_LATEST_API).openConnection() as HttpsURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 5000
                    readTimeout = 5000
                    setRequestProperty("Accept", "application/vnd.github+json")
                }

                val code = connection.responseCode
                if (code == HttpsURLConnection.HTTP_OK) {
                    val response = connection.inputStream.bufferedReader().use { it.readText() }
                    val json = JSONObject(response)
                    val latestTag = json.optString("tag_name", "")
                    val latestVersion = latestTag.replace(Regex("^[^0-9]*"), "")
                    val currentVersion = getVersionName().replace(Regex("^[^0-9]*"), "")

                    val nextStatus = if (latestVersion.isEmpty()) {
                        UpdateStatus.FAILED_TO_LOAD
                    } else if (compareVersions(latestVersion, currentVersion) > 0) {
                        UpdateStatus.UPDATE_AVAILABLE
                    } else {
                        UpdateStatus.UP_TO_DATE
                    }

                    mainHandler.post {
                        if (!isFinishing && !isDestroyed) {
                            applyUpdateStatus(nextStatus)
                        }
                    }
                } else {
                    mainHandler.post {
                        if (!isFinishing && !isDestroyed) {
                            applyUpdateStatus(UpdateStatus.FAILED_TO_LOAD)
                        }
                    }
                }
            } catch (_: UnknownHostException) {
                mainHandler.post {
                    if (!isFinishing && !isDestroyed) {
                        applyUpdateStatus(
                            if (isNetworkConnected()) UpdateStatus.FAILED_TO_LOAD else UpdateStatus.NO_INTERNET
                        )
                    }
                }
            } catch (_: IOException) {
                mainHandler.post {
                    if (!isFinishing && !isDestroyed) {
                        applyUpdateStatus(
                            if (isNetworkConnected()) UpdateStatus.FAILED_TO_LOAD else UpdateStatus.NO_INTERNET
                        )
                    }
                }
            } catch (_: Exception) {
                mainHandler.post {
                    if (!isFinishing && !isDestroyed) {
                        applyUpdateStatus(UpdateStatus.FAILED_TO_LOAD)
                    }
                }
            } finally {
                connection?.disconnect()
            }
        }
    }

    private fun applyUpdateStatus(status: UpdateStatus) {
        updateArrowIcon.visibility = View.GONE

        when (status) {
            UpdateStatus.CHECKING -> {
                updateStatusText.text = getString(R.string.status_checking_for_updates)
                updateRowContainer.isClickable = false
                updateRowContainer.isFocusable = false
                updateRowContainer.setOnClickListener(null)
            }
            UpdateStatus.NO_INTERNET -> {
                updateStatusText.text = getString(R.string.status_no_internet_connection)
                updateRowContainer.isClickable = true
                updateRowContainer.isFocusable = true
                updateRowContainer.setOnClickListener {
                    OptimizeEngine.vibrateTick(this)
                    checkForUpdates()
                }
            }
            UpdateStatus.FAILED_TO_LOAD -> {
                updateStatusText.text = getString(R.string.status_fail_to_load_releases)
                updateRowContainer.isClickable = true
                updateRowContainer.isFocusable = true
                updateRowContainer.setOnClickListener {
                    OptimizeEngine.vibrateTick(this)
                    checkForUpdates()
                }
            }
            UpdateStatus.UPDATE_AVAILABLE -> {
                updateStatusText.text = getString(R.string.status_update_is_available)
                updateRowContainer.isClickable = true
                updateRowContainer.isFocusable = true
                updateRowContainer.setOnClickListener {
                    OptimizeEngine.vibrateTick(this)
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(REPO_RELEASES)))
                }
            }
            UpdateStatus.UP_TO_DATE -> {
                updateStatusText.text = getString(R.string.status_up_to_date)
                updateRowContainer.isClickable = false
                updateRowContainer.isFocusable = false
                updateRowContainer.setOnClickListener(null)
            }
        }
    }

    private fun compareVersions(v1: String, v2: String): Int {
        val p1 = v1.replace(Regex("[^0-9.]"), "").split(".").map { it.toIntOrNull() ?: 0 }
        val p2 = v2.replace(Regex("[^0-9.]"), "").split(".").map { it.toIntOrNull() ?: 0 }
        val maxLen = maxOf(p1.size, p2.size)
        for (i in 0 until maxLen) {
            val a = p1.getOrElse(i) { 0 }
            val b = p2.getOrElse(i) { 0 }
            if (a != b) return a - b
        }
        return 0
    }

    private fun playAppNameAnimation(force: Boolean = false): Boolean {
        val sine = appNameSine ?: return false
        if (!sine.isAttachedToWindow) return false
        val now = SystemClock.uptimeMillis()
        if (!force && now - lastAppNameAnimMs < 250L) return false
        if (now < appNameAnimCooldownUntilMs) return false
        val durationMs = 900L
        val staggerMs = 55L
        lastAppNameAnimMs = now
        sine.animateSineWave(
            durationMs = durationMs, staggerMs = staggerMs,
            amplitudeDp = 24f, phasePerChar = 0.75f, overshoot = true
        )
        appNameAnimCooldownUntilMs =
            now + sine.estimateTotalAnimationDuration(durationMs, staggerMs)
        return true
    }

    private fun createMonetLetterCircle(
        letter: Char, sizePx: Int, backgroundColor: Int, textColor: Int
    ): Bitmap {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = backgroundColor
            style = Paint.Style.FILL
        }
        canvas.drawCircle(sizePx / 2f, sizePx / 2f, sizePx / 2f, circlePaint)
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            textSize = sizePx * 0.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val fm = textPaint.fontMetrics
        val yOffset = -(fm.ascent + fm.descent) / 2f
        canvas.drawText(letter.toString(), sizePx / 2f, sizePx / 2f + yOffset, textPaint)
        return bmp
    }

    private fun loadGithubAvatar(avatarView: ImageView, username: String, cacheFileName: String) {
        val localAvatarFile = File(cacheDir, cacheFileName)
        if (localAvatarFile.exists()) {
            BitmapFactory.decodeFile(localAvatarFile.absolutePath)?.let {
                avatarView.setImageBitmap(it)
            }
        }
        ioExecutor.execute {
            try {
                val connection = URL("https://github.com/$username.png")
                    .openConnection() as HttpsURLConnection
                connection.instanceFollowRedirects = true
                connection.connectTimeout = 5000
                connection.readTimeout = 5000
                connection.connect()
                if (connection.responseCode == HttpsURLConnection.HTTP_OK) {
                    val downloadedBitmap = BitmapFactory.decodeStream(connection.inputStream)
                    connection.disconnect()
                    if (downloadedBitmap != null) {
                        val localBitmap = if (localAvatarFile.exists())
                            BitmapFactory.decodeFile(localAvatarFile.absolutePath) else null
                        val isIdentical = localBitmap != null && downloadedBitmap.sameAs(localBitmap)
                        if (!isIdentical) {
                            FileOutputStream(localAvatarFile).use { out ->
                                downloadedBitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                            }
                            mainHandler.post {
                                if (!isFinishing && !isDestroyed) {
                                    avatarView.setImageBitmap(downloadedBitmap)
                                }
                            }
                        }
                    }
                } else connection.disconnect()
            } catch (_: Exception) { }
        }
    }

    private fun getVersionName(): String = try {
        packageManager.getPackageInfo(packageName, 0).versionName ?: "1.0.0"
    } catch (_: Exception) {
        "1.0.0"
    }
}
