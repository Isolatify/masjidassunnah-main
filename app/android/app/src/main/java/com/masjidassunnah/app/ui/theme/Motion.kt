package com.masjidassunnah.app.ui.theme

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/**
 * Every animation in the app funnels through here so that the system "Remove
 * animations" setting **and** the app's own Reduce-motion preference are
 * honoured everywhere without repeating the check.
 */
object Motion {
    private var systemReduce = false
    private var appContext: Context? = null

    /** True when animations must collapse: system setting OR app preference. */
    var reduce: Boolean = false
        private set

    /** In-app override, above and beyond the system setting. */
    var userReduce: Boolean = false
        private set

    /** Haptic ticks (tab bar, chips…), toggleable in Settings. */
    var haptics: Boolean by mutableStateOf(true)
        private set

    private const val PREFS = "masjid-prefs"

    fun init(context: Context) {
        appContext = context.applicationContext
        systemReduce = try {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            ) == 0f
        } catch (_: Exception) {
            false
        }
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        userReduce = prefs.getBoolean("reduceMotion", false)
        haptics = prefs.getBoolean("haptics", true)
        reduce = systemReduce || userReduce
    }

    /** Settings toggle: on cancels every non-essential motion in the app. */
    fun setUserReduceMotion(enabled: Boolean) {
        userReduce = enabled
        reduce = systemReduce || enabled
        persist("reduceMotion", enabled)
    }

    /** Settings toggle: haptic ticks on tabs and chips. */
    fun setHapticsEnabled(enabled: Boolean) {
        haptics = enabled
        persist("haptics", enabled)
    }

    private fun persist(key: String, value: Boolean) {
        appContext
            ?.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            ?.edit()
            ?.putBoolean(key, value)
            ?.apply()
    }

    /** Collapses to an instant change under reduce-motion. */
    fun <T> spring(
        dampingRatio: Float = 0.86f,
        stiffness: Float = 380f,
    ): FiniteAnimationSpec<T> =
        if (reduce) snap()
        else androidx.compose.animation.core.spring(
            dampingRatio = dampingRatio,
            stiffness = stiffness,
        )

    /**
     * The design system's `ease-out` — `cubic-bezier(.4, 0, 1, 1)` — with
     * durations snapped to the §3 motion scale: fast 200ms, medium 220ms,
     * default 300ms, slow 600ms. Anything longer than 450ms becomes slow.
     */
    fun <T> easeOut(durationMs: Int = 300): FiniteAnimationSpec<T> =
        if (reduce) snap()
        else tween(durationMillis = snapDuration(durationMs), easing = Ease)

    fun <T> easeInOut(durationMs: Int = 300): FiniteAnimationSpec<T> =
        if (reduce) snap()
        else tween(durationMillis = snapDuration(durationMs), easing = Ease)

    private fun snapDuration(ms: Int): Int = when {
        ms <= 200 -> 200
        ms in 201..220 -> 220
        ms <= 450 -> 300
        else -> 600
    }

    private val Ease = CubicBezierEasing(0.4f, 0f, 1f, 1f)
}

/** The elevation scale: `sm` / `md` / `lg`, tinted with primary-strong. */
object Elevation {
    val shadowTint = Color(0xFF06140F)
    const val SM = 8f
    const val MD = 12f
    const val LG = 16f
}

/**
 * The card lift: `{elevation.sm}` — a low, wide, primary-strong-tinted shadow.
 * Declared once, so a surface never carries border *and* shadow.
 */
fun Modifier.softShadow(shape: Shape, level: Float = Elevation.SM): Modifier = shadow(
    elevation = level.dp,
    shape = shape,
    clip = false,
    ambientColor = Elevation.shadowTint.copy(alpha = 0.14f),
    spotColor = Elevation.shadowTint.copy(alpha = 0.16f),
)

/** Local reduce-motion flag, so composables can skip decorative motion entirely. */
val LocalReduceMotion = compositionLocalOf { false }
