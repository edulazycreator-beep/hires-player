package com.edulazy.hiresplayer.ui.theme

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay

/**
 * Token motion terpusat: durasi & easing seragam untuk seluruh aplikasi.
 * Saat "kurangi animasi" aktif (Animator duration scale = 0 di Android),
 * semua animasi dipendekkan/dimatikan.
 */
object HiMotion {
    const val Fast = 160
    const val Normal = 260
    const val Slow = 420
    const val Stagger = 45
    const val MaxStaggerIndex = 8

    /** Derajat per detik untuk rotasi artwork Now Playing. */
    const val ArtworkDegreesPerSecond = 10f

    val EaseOut: Easing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)
    val EaseInOut: Easing = FastOutSlowInEasing
    val Linear: Easing = LinearEasing
}

/** True saat pengguna mematikan animasi di pengaturan sistem. */
val LocalReduceMotion = staticCompositionLocalOf { false }

/** Faktor durasi (1 = normal, 0 = animasi mati). */
val LocalMotionScale = compositionLocalOf { 1f }

private fun readAnimatorScale(context: Context): Float {
    return try {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        )
    } catch (_: Throwable) {
        1f
    }
}

@Composable
fun ProvideMotionPreferences(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val scale = remember(context) { readAnimatorScale(context) }
    val reduce = scale == 0f
    CompositionLocalProvider(
        LocalReduceMotion provides reduce,
        LocalMotionScale provides if (reduce) 0f else 1f,
        content = content
    )
}

/** Durasi efektif (ms) yang menghormati reduce motion. */
@Composable
fun motionMs(baseMs: Int): Int {
    if (LocalReduceMotion.current) return 0
    return baseMs
}

/**
 * Denyut pelan 0..1 untuk glow state aktif. Mengembalikan State agar bisa
 * dibaca di lambda draw/graphicsLayer tanpa memicu recomposition.
 */
@Composable
fun rememberPulseState(enabled: Boolean = true, periodMs: Int = 2800): State<Float> {
    val reduce = LocalReduceMotion.current
    if (!enabled || reduce) return remember { mutableFloatStateOf(0.5f) }
    val transition = rememberInfiniteTransition(label = "pulse")
    return transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(periodMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseValue"
    )
}

/**
 * Sudut rotasi artwork (0..360). Berputar hanya saat playing dan tidak reduce
 * motion; saat pause nilai terakhir ditahan. Dibaca di graphicsLayer agar
 * tidak ada recomposition per frame.
 */
@Composable
fun rememberSpinState(
    isPlaying: Boolean,
    degreesPerSecond: Float = HiMotion.ArtworkDegreesPerSecond
): State<Float> {
    val reduce = LocalReduceMotion.current
    val angle = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(isPlaying, reduce) {
        if (!isPlaying || reduce) return@LaunchedEffect
        var last = withFrameNanos { it }
        while (true) {
            withFrameNanos { now ->
                val dt = (now - last) / 1_000_000_000f
                last = now
                angle.floatValue = (angle.floatValue + degreesPerSecond * dt) % 360f
            }
        }
    }
    return angle
}

/**
 * Skala tekan (0.94 saat ditekan). Dipakai bersama Modifier.pressScale.
 */
@Composable
fun rememberPressScale(
    pressed: Boolean,
    pressedScale: Float = 0.94f
): State<Float> {
    val reduce = LocalReduceMotion.current
    return androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (pressed && !reduce) pressedScale else 1f,
        animationSpec = tween(durationMillis = HiMotion.Fast, easing = HiMotion.EaseOut),
        label = "pressScale"
    )
}

/**
 * Progres masuk bertahap (fade + slide) untuk item daftar. Index dibatasi
 * agar item ke-100 tidak menunggu lama.
 */
@Composable
fun rememberEnterProgress(index: Int): State<Float> {
    val reduce = LocalReduceMotion.current
    val anim = remember { Animatable(if (reduce) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (reduce) {
            anim.snapTo(1f)
            return@LaunchedEffect
        }
        val wait = index.coerceIn(0, HiMotion.MaxStaggerIndex) * HiMotion.Stagger
        if (wait > 0) delay(wait.toLong())
        anim.animateTo(1f, tween(durationMillis = HiMotion.Normal, easing = HiMotion.EaseOut))
    }
    return anim.asState()
}
