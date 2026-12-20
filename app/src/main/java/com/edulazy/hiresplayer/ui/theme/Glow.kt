package com.edulazy.hiresplayer.ui.theme

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Halo glow murah (radial gradient, tanpa blur) di belakang konten.
 * Ukuran Box = ukuran konten + 2 * glow. Denyut halus lewat State yang dibaca
 * di fase draw sehingga tidak memicu recomposition.
 */
@Composable
fun GlowHalo(
    color: Color = HiColors.AccentMid,
    modifier: Modifier = Modifier,
    alpha: Float = 0.45f,
    pulse: Boolean = true,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit
) {
    val pulseState = rememberPulseState(enabled = pulse)
    Box(
        modifier = modifier.drawBehind {
            val p = pulseState.value
            val a = (alpha * (0.6f + 0.4f * p)).coerceIn(0f, 1f)
            val radius = size.minDimension / 2f
            if (radius > 0f) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            color.copy(alpha = a),
                            color.copy(alpha = a * 0.35f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = radius
                    )
                )
            }
        },
        contentAlignment = contentAlignment,
        content = content
    )
}

/** Skala tekan: dibaca di graphicsLayer (tanpa recomposition per frame). */
fun Modifier.pressScale(scale: State<Float>): Modifier = graphicsLayer {
    val s = scale.value
    scaleX = s
    scaleY = s
}

/** Fade + slide masuk untuk item daftar. */
fun Modifier.enterStagger(progress: State<Float>, offsetY: Dp = 18.dp): Modifier = graphicsLayer {
    val p = progress.value.coerceIn(0f, 1f)
    alpha = p
    translationY = (1f - p) * offsetY.toPx()
}

/**
 * Permukaan klik dengan efek tekan + riak + glow opsional. Dipakai untuk
 * tombol-tombol utama agar reaksinya seragam.
 */
@Composable
fun PressableBox(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    brush: Brush? = HiGradients.Accent,
    solidColor: Color? = null,
    glowColor: Color? = HiColors.AccentMid,
    pressedScale: Float = 0.92f,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale = rememberPressScale(pressed = pressed, pressedScale = pressedScale)

    Box(
        modifier = modifier
            .pressScale(scale)
            .clip(shape)
            .then(
                when {
                    brush != null -> Modifier.background(brush, shape)
                    solidColor != null -> Modifier.background(solidColor, shape)
                    else -> Modifier
                }
            )
            .then(
                if (glowColor != null) {
                    Modifier.border(1.dp, glowColor.copy(alpha = 0.55f), shape)
                } else {
                    Modifier
                }
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = contentAlignment,
        content = content
    )
}
