package com.HeheJuice.OneTune.util

import android.content.Context
import android.content.res.ColorStateList
import android.content.res.Resources
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.LruCache
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.animation.DecelerateInterpolator
import android.view.animation.Interpolator
import android.view.animation.OvershootInterpolator
import android.view.animation.PathInterpolator
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import com.HeheJuice.OneTune.R
import kotlin.math.abs

object OptimizeEngine {

    // ─────────────────────────────────────────────────────────────────
    // Density
    // ─────────────────────────────────────────────────────────────────
    @Volatile private var density: Float = 0f

    fun dpToPx(dp: Float): Int {
        val d = density.takeIf { it != 0f }
            ?: Resources.getSystem().displayMetrics.density.also { density = it }
        return (dp * d + 0.5f).toInt()
    }

    fun dpToPx(dp: Int): Int = dpToPx(dp.toFloat())

    fun View.dpToPx(dp: Float): Int = OptimizeEngine.dpToPx(dp)
    fun View.dpToPx(dp: Int): Int = OptimizeEngine.dpToPx(dp)

    // ─────────────────────────────────────────────────────────────────
    // Interpolators
    // ─────────────────────────────────────────────────────────────────

    /**
     * ★ 普通按钮的按压回弹：使用 OvershootInterpolator(4.0f)。
     *   张力为 4.0，按下缩小后松手，会像果冻一样猛烈地弹起再回落。
     */
    val springBackInterpolator: Interpolator by lazy(LazyThreadSafetyMode.NONE) {
        OvershootInterpolator(4.0f)
    }

    val decelerateInterpolator: DecelerateInterpolator by lazy(LazyThreadSafetyMode.NONE) {
        DecelerateInterpolator(1.5f)
    }

    // ─────────────────────────────────────────────────────────────────
    // 柔順動畫用 Interpolator
    // ─────────────────────────────────────────────────────────────────

    private val pressInterpolator: Interpolator by lazy(LazyThreadSafetyMode.NONE) {
        PathInterpolator(0.4f, 0f, 0.2f, 1f)
    }

    private val longPressInterpolator: Interpolator by lazy(LazyThreadSafetyMode.NONE) {
        PathInterpolator(0.34f, 1.4f, 0.64f, 1f)
    }

    /**
     * ★ 拖拽 / 长按释放时的回弹：
     *   使用 OvershootInterpolator(4.0f)，这是极强张力的弹簧。
     *   从拉伸状态回弹时，会先反向挤压，再猛烈弹高，最后稳定。
     */
    private val releaseInterpolator: Interpolator by lazy(LazyThreadSafetyMode.NONE) {
        OvershootInterpolator(4.0f)
    }

    // ─────────────────────────────────────────────────────────────────
    // Press-scale touch listener（輕量版，僅供簡單按鈕使用）
    // ─────────────────────────────────────────────────────────────────
    val pressScaleTouchListener: View.OnTouchListener by lazy(LazyThreadSafetyMode.NONE) {
        View.OnTouchListener { v, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    v.animate().cancel()
                    v.animate()
                        .scaleX(0.92f).scaleY(0.92f).alpha(0.85f)
                        .setDuration(100)
                        .setInterpolator(decelerateInterpolator)
                        .withLayer()
                        .start()
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    v.animate().cancel()
                    v.animate()
                        .scaleX(1.0f).scaleY(1.0f).alpha(1.0f)
                        .setDuration(450)
                        .setInterpolator(springBackInterpolator)
                        .withLayer()
                        .start()
                }
            }
            false
        }
    }

    // ─────────────────────────────────────────────────────────────────
    // FeedbackTarget — 通用拖動 / 長按 / 釋放反饋
    // ─────────────────────────────────────────────────────────────────

    class FeedbackTarget(private val target: View) {

        private var dragging = false
        private var pointerId = -1
        private var startX = 0f
        private var startY = 0f
        private var longPressed = false
        private var dragVibrated = false

        private val longPressHandler = Handler(Looper.getMainLooper())
        private var longPressRunnable: Runnable? = null

        fun handleEvent(ev: MotionEvent) {
            when (ev.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    val loc = IntArray(2)
                    target.getLocationOnScreen(loc)
                    val left = loc[0].toFloat()
                    val top = loc[1].toFloat()
                    val right = left + target.width
                    val bottom = top + target.height

                    if (ev.rawX in left..right && ev.rawY in top..bottom) {
                        dragging = true
                        pointerId = ev.getPointerId(0)
                        startX = ev.rawX
                        startY = ev.rawY

                        // 重置 pivot 至中心（防禦性設定）
                        target.pivotX = target.width / 2f
                        target.pivotY = target.height / 2f

                        target.animate().cancel()
                        animatePress()
                        scheduleLongPress()
                    }
                }

                MotionEvent.ACTION_MOVE -> {
                    if (!dragging) return
                    val idx = ev.findPointerIndex(pointerId)
                    if (idx < 0) return

                    val dx = ev.getRawX(idx) - startX
                    val dy = ev.getRawY(idx) - startY

                    if (!longPressed && longPressRunnable != null) {
                        val slop = ViewConfiguration.get(target.context).scaledTouchSlop
                        val dist = kotlin.math.sqrt(dx * dx + dy * dy)
                        if (dist > slop) {
                            cancelLongPressPending()
                        }
                    }

                    applyTranslation(dx, dy)
                }

                MotionEvent.ACTION_POINTER_UP -> {
                    if (!dragging) return
                    val pid = ev.getPointerId(ev.actionIndex)
                    if (pid == pointerId) release()
                }

                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    if (dragging) release()
                }
            }
        }

        private fun animatePress() {
            target.animate().cancel()
            target.animate()
                .scaleX(FEEDBACK_PRESS_SCALE)
                .scaleY(FEEDBACK_PRESS_SCALE)
                .setDuration(FEEDBACK_PRESS_MS)
                .setInterpolator(pressInterpolator)
                .withLayer()
                .start()
        }

        private fun scheduleLongPress() {
            cancelLongPressPending()

            val r = Runnable {
                longPressRunnable = null
                if (!dragging) return@Runnable
                longPressed = true
                animateLongPress()
            }
            longPressRunnable = r
            longPressHandler.postDelayed(r, FEEDBACK_LONG_PRESS_MS)
        }

        private fun cancelLongPressPending() {
            longPressRunnable?.let { longPressHandler.removeCallbacks(it) }
            longPressRunnable = null
        }

        private fun animateLongPress() {
            // 長按觸發 → 重震一下
            OptimizeEngine.vibrateThud(target.context)

            target.animate().cancel()
            target.animate()
                .scaleX(FEEDBACK_LONG_PRESS_SCALE)
                .scaleY(FEEDBACK_LONG_PRESS_SCALE)
                .setDuration(FEEDBACK_LONG_PRESS_ANIM_MS)
                .setInterpolator(longPressInterpolator)
                .withLayer()
                .start()
        }

        private fun applyTranslation(dx: Float, dy: Float) {
            val w = target.width
            val h = target.height
            if (w <= 0 || h <= 0) return

            val dragDistance = kotlin.math.sqrt(dx * dx + dy * dy)
            val slop = ViewConfiguration.get(target.context).scaledTouchSlop.toFloat()

            val effectiveDrag = (dragDistance - slop).coerceAtLeast(0f)
            val significantDrag = effectiveDrag > 0f

            if (significantDrag) {
                target.animate().cancel()
                if (!dragVibrated) {
                    dragVibrated = true
                    OptimizeEngine.vibrateTick(target.context)
                }
            }

            // ── 位移（仍用原始 dx/dy，讓位置跟手）──
            val maxOffsetX = w * FEEDBACK_DRAG_MAX_PCT
            val normX = (dx / (w * 0.5f)).coerceIn(-1f, 1f)
            val easedX = normX * (2f - abs(normX))
            target.translationX = maxOffsetX * easedX

            val maxOffsetY = h * FEEDBACK_DRAG_MAX_PCT
            val normY = (dy / (h * 0.5f)).coerceIn(-1f, 1f)
            val easedY = normY * (2f - abs(normY))
            target.translationY = maxOffsetY * easedY

            if (!significantDrag) return

            val refLength = minOf(w, h) * 0.5f
            val dragMagnitude = (effectiveDrag / refLength).coerceIn(0f, 1f)

            val absCosX: Float
            val absCosY: Float
            if (dragDistance > 0.001f) {
                absCosX = abs(dx) / dragDistance
                absCosY = abs(dy) / dragDistance
            } else {
                absCosX = 0f
                absCosY = 0f
            }

            val stretchAmount = dragMagnitude * FEEDBACK_DEFORM_STRETCH
            val squashAmount = dragMagnitude * FEEDBACK_DEFORM_SQUASH

            val scaleXDelta = stretchAmount * absCosX - squashAmount * absCosY
            val scaleYDelta = stretchAmount * absCosY - squashAmount * absCosX

            val baseScale = if (longPressed) FEEDBACK_LONG_PRESS_SCALE else 1f

            target.pivotX = w * (0.5f - easedX * 0.5f)
            target.pivotY = h * (0.5f - easedY * 0.5f)

            target.scaleX = baseScale * (1f + scaleXDelta)
            target.scaleY = baseScale * (1f + scaleYDelta)
        }

        private fun release() {
            cancelLongPressPending()

            dragging = false
            pointerId = -1
            dragVibrated = false

            val wasLongPressed = longPressed
            longPressed = false

            val w = target.width
            val h = target.height
            if (w > 0 && h > 0) {
                val newPivotX = w / 2f
                val newPivotY = h / 2f

                val newTransX = target.translationX +
                        (target.pivotX - newPivotX) * (1f - target.scaleX)
                val newTransY = target.translationY +
                        (target.pivotY - newPivotY) * (1f - target.scaleY)

                target.pivotX = newPivotX
                target.pivotY = newPivotY
                target.translationX = newTransX
                target.translationY = newTransY
            }

            target.animate().cancel()
            target.animate()
                .translationX(0f)
                .translationY(0f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(
                    if (wasLongPressed) FEEDBACK_RELEASE_LONG_PRESS_ANIM_MS
                    else FEEDBACK_RELEASE_ANIM_MS
                )
                .setInterpolator(releaseInterpolator)
                .withLayer()
                .start()
        }

        fun destroy() {
            longPressHandler.removeCallbacksAndMessages(null)
        }
    }

    // ── FeedbackTarget 內部常數 ──

    private const val FEEDBACK_PRESS_SCALE = 0.92f
    private const val FEEDBACK_PRESS_MS = 150L
    private const val FEEDBACK_LONG_PRESS_MS = 500L
    private const val FEEDBACK_LONG_PRESS_SCALE = 1.06f
    private const val FEEDBACK_LONG_PRESS_ANIM_MS = 400L
    private const val FEEDBACK_DRAG_MAX_PCT = 0.025f
    private const val FEEDBACK_DEFORM_STRETCH = 0.07f
    private const val FEEDBACK_DEFORM_SQUASH = 0.035f

    // ★ 稍微拉长释放动画的时间，让弹跳过程肉眼清晰可见
    private const val FEEDBACK_RELEASE_ANIM_MS = 550L
    private const val FEEDBACK_RELEASE_LONG_PRESS_ANIM_MS = 600L

    // ─────────────────────────────────────────────────────────────────
    // Vibration
    // ─────────────────────────────────────────────────────────────────
    private const val FALLBACK_TICK_MS = 20L
    private const val FALLBACK_THUD_MS = 40L
    private const val FALLBACK_TICK_AMP = 120
    private const val FALLBACK_THUD_AMP = 255

    private fun getVibrator(context: Context): Vibrator? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE)
                        as? VibratorManager
                manager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        } catch (_: Exception) {
            null
        }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun supportsPrimitive(vibrator: Vibrator, primitiveId: Int): Boolean {
        return try {
            vibrator.areAllPrimitivesSupported(primitiveId)
        } catch (_: Exception) {
            false
        }
    }

    fun vibrateTick(context: Context) {
        val vibrator = getVibrator(context) ?: return
        if (!vibrator.hasVibrator()) return

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                supportsPrimitive(vibrator, VibrationEffect.Composition.PRIMITIVE_TICK)
            ) {
                val effect = VibrationEffect.startComposition()
                    .addPrimitive(
                        VibrationEffect.Composition.PRIMITIVE_TICK,
                        1.0f
                    )
                    .compose()
                vibrator.vibrate(effect)
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val effect = VibrationEffect.createOneShot(
                    FALLBACK_TICK_MS, FALLBACK_TICK_AMP
                )
                vibrator.vibrate(effect)
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(FALLBACK_TICK_MS)
            }
        } catch (_: Exception) { }
    }

    fun vibrateThud(context: Context) {
        val vibrator = getVibrator(context) ?: return
        if (!vibrator.hasVibrator()) return

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                supportsPrimitive(vibrator, VibrationEffect.Composition.PRIMITIVE_THUD)
            ) {
                val effect = VibrationEffect.startComposition()
                    .addPrimitive(
                        VibrationEffect.Composition.PRIMITIVE_THUD,
                        1.0f
                    )
                    .compose()
                vibrator.vibrate(effect)
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val effect = VibrationEffect.createOneShot(
                    FALLBACK_THUD_MS, FALLBACK_THUD_AMP
                )
                vibrator.vibrate(effect)
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(FALLBACK_THUD_MS)
            }
        } catch (_: Exception) { }
    }

    // ─────────────────────────────────────────────────────────────────
    // Gradient drawable cache
    // ─────────────────────────────────────────────────────────────────
    private val drawableStateCache = LruCache<String, Drawable.ConstantState>(128)

    fun groupItemBackground(color: Int, topRadius: Float, bottomRadius: Float): GradientDrawable {
        val key = "grp|$color|$topRadius|$bottomRadius"
        drawableStateCache.get(key)?.let { return it.newDrawable() as GradientDrawable }

        val d = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(color)
            cornerRadii = floatArrayOf(
                topRadius, topRadius,
                topRadius, topRadius,
                bottomRadius, bottomRadius,
                bottomRadius, bottomRadius
            )
        }
        d.constantState?.let { drawableStateCache.put(key, it) }
        return d
    }

    fun monetHorizontalGradient(startColor: Int, endColor: Int, radius: Float): GradientDrawable {
        val key = "h|$startColor|$endColor|$radius"
        drawableStateCache.get(key)?.let { return it.newDrawable() as GradientDrawable }

        val d = GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(startColor, endColor)
        ).apply { cornerRadius = radius }
        d.constantState?.let { drawableStateCache.put(key, it) }
        return d
    }

    fun monetDiagonalGradient(startColor: Int, endColor: Int, radius: Float): GradientDrawable {
        val key = "d|$startColor|$endColor|$radius"
        drawableStateCache.get(key)?.let { return it.newDrawable() as GradientDrawable }

        val d = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(startColor, endColor)
        ).apply { cornerRadius = radius }
        d.constantState?.let { drawableStateCache.put(key, it) }
        return d
    }

    fun pillBackground(color: Int, radius: Float = 10_000f): GradientDrawable {
        val key = "p|$color|$radius"
        drawableStateCache.get(key)?.let { return it.newDrawable() as GradientDrawable }

        val d = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radius
            setColor(color)
        }
        d.constantState?.let { drawableStateCache.put(key, it) }
        return d
    }

    fun roundedBackground(color: Int, radius: Float): GradientDrawable {
        val key = "r|$color|$radius"
        drawableStateCache.get(key)?.let { return it.newDrawable() as GradientDrawable }

        val d = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radius
            setColor(color)
        }
        d.constantState?.let { drawableStateCache.put(key, it) }
        return d
    }

    fun circleBackground(color: Int): GradientDrawable {
        val key = "c|$color"
        drawableStateCache.get(key)?.let { return it.newDrawable() as GradientDrawable }

        val d = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(color)
        }
        d.constantState?.let { drawableStateCache.put(key, it) }
        return d
    }

    // ─────────────────────────────────────────────────────────────────
    // ColorStateList cache
    // ─────────────────────────────────────────────────────────────────
    private val colorStateListCache = LruCache<String, ColorStateList>(32)

    fun trackTintList(onColor: Int, offColor: Int): ColorStateList =
        colorStateListCache.get("t|$onColor|$offColor") ?: ColorStateList(
            arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
            intArrayOf(onColor, offColor)
        ).also { colorStateListCache.put("t|$onColor|$offColor", it) }

    fun thumbTintList(onColor: Int, offColor: Int): ColorStateList =
        colorStateListCache.get("th|$onColor|$offColor") ?: ColorStateList(
            arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
            intArrayOf(onColor, offColor)
        ).also { colorStateListCache.put("th|$onColor|$offColor", it) }

    fun thumbIconTintList(onColor: Int, offColor: Int): ColorStateList =
        colorStateListCache.get("ti|$onColor|$offColor") ?: ColorStateList(
            arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
            intArrayOf(onColor, offColor)
        ).also { colorStateListCache.put("ti|$onColor|$offColor", it) }

    // ─────────────────────────────────────────────────────────────────
    // Back button
    // ─────────────────────────────────────────────────────────────────
    fun createBackButton(
        context: Context,
        backgroundColor: Int,
        contentDescription: String? = null,
        sizeDp: Float = 50f,
        paddingDp: Float = 12f,
        layoutParams: LinearLayout.LayoutParams? = null,
        onClick: () -> Unit
    ): ImageView {
        val size = dpToPx(sizeDp)
        val pad = dpToPx(paddingDp)
        return ImageView(context).apply {
            setImageDrawable(ContextCompat.getDrawable(context, R.drawable.arrow_back_24px))
            background = circleBackground(backgroundColor)
            scaleType = ImageView.ScaleType.CENTER_INSIDE
            setPadding(pad, pad, pad, pad)
            this.layoutParams = layoutParams ?: LinearLayout.LayoutParams(size, size)
            isClickable = true
            isFocusable = true
            this.contentDescription = contentDescription
            setOnClickListener { onClick() }
        }
    }

    // ─────────────────────────────────────────────────────────────────
    // Cache management
    // ─────────────────────────────────────────────────────────────────
    fun clearCaches() {
        drawableStateCache.evictAll()
        colorStateListCache.evictAll()
    }
}