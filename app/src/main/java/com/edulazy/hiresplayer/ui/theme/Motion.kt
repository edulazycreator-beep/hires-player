package com.edulazy.hiresplayer.ui.theme

import android.provider.Settings
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext

/**
 * Token motion terpusat. Semua animasi aplikasi memakai durasi & easing di sini
 * agar terasa seragam. Bila pengguna memilih "kurangi animasi" (pengaturan
 * Animator duration scale = 0 di Android), durasi otomatis dipendekkan.
 */
object HiMotion {
    const val Fast = 160
    const val Normal = 260
    const val Slow = 420
    const val Stagger = 45
    const val MaxStaggerIndex = 8

    val EaseOut: Easing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)
    val EaseInOut: Easing = FastOutSlowInEasing
    val Linear: Easing = LinearEasing

    /** Rotasi artwork sekarang playing (derajat per detik). */
    const val ArtworkDegreesPerSecond = 12f
}

/** True saat pengguna mematikan animasi di sistem (Animator duration scale = 0). */
val LocalReduceMotion = staticCompositionLocalOf { false }

/** Faktor durasi (1 = normal, <1 = dipercepat/dimatikan). */
val LocalMotionScale = compositionLocalOf { 1f }

fun readReduceMotion(): Boolean {
    return try {
        Settings.Global.getFloat(
            android.content.ContextWrapper(null as android.content.Context?).baseContext?.contentResolver
                ?: return false,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        ) == 0f
    } catch (_: Throwable) {
        false
    }
}

/** Durasi efektif setelah memperhitungkan reduce motion. */
fun motionDuration(baseMs: Int, reduceMotion: Boolean, scale: Float = 1f): Int {
    if (reduceMotion) return 0
    return (baseMs * scale).toInt().coerceAtLeast(0)
}

@Composable
fun ProvideMotionPreferences(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val reduce = remember {
        try {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        } catch (_: Throwable) {
            false
        }
    }
    CompositionLocalProvider(
        LocalReduceMotion provides reduce,
        LocalMotionScale provides if (reduce) 0f else 1f,
        content = content
    )
}

/**
 * Nilai 0..1 yang berdenyut pelan (napas) untuk glow state aktif.
 * Mengembalikan 0.5 konstan saat reduce motion agar tetap statis.
 */
@Composable
fun rememberPulse(periodMs: Int = 2600): Float {
    val reduce = LocalReduceMotion.current
    if (reduce) return 0.5f
    val transition = rememberInfiniteTransition(label = "pulse")
    val value by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(periodMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseValue"
    )
    return value
}

/**
 * Rotasi kontinu 0..360 untuk artwork. Berhenti (nilai ditahan) saat tidak playing
 * atau saat reduce motion aktif.
 */
@Composable
fun rememberRotation(isPlaying: Boolean): Float {
    val reduce = LocalReduceMotion.current
    if (reduce) return 0f
    val transition = rememberInfiniteTransition(label = "artworkRotation")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = (360f / HiMotion.ArtworkDegreesPerSecond * 1000f).toInt(),
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "artworkAngle"
    )
    return angle
}
