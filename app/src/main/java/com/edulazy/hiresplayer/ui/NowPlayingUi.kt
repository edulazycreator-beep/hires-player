package com.edulazy.hiresplayer.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.border
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import com.edulazy.hiresplayer.ui.theme.GlowHalo
import com.edulazy.hiresplayer.ui.theme.HiGradients
import com.edulazy.hiresplayer.ui.theme.HiMotion
import com.edulazy.hiresplayer.ui.theme.LocalReduceMotion
import com.edulazy.hiresplayer.ui.theme.PressableBox
import com.edulazy.hiresplayer.ui.theme.motionMs
import com.edulazy.hiresplayer.ui.theme.rememberSpinState

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.edulazy.hiresplayer.data.Track
import com.edulazy.hiresplayer.ui.theme.HiColors
import com.edulazy.hiresplayer.ui.theme.HiDims
import com.edulazy.hiresplayer.ui.theme.HiType

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NowPlayingScreen(
    track: Track?,
    isPlaying: Boolean,
    positionMs: Long,
    durationMs: Long,
    shuffle: Boolean,
    repeat: Boolean,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Long) -> Unit,
    onShuffleToggle: () -> Unit,
    onRepeatToggle: () -> Unit,
    onClose: () -> Unit,
    sleepRemainingSec: Int?,
    onSleepSelect: (Int?) -> Unit
) {
    var showTimerMenu by remember { mutableStateOf(false) }
    val reduceMotion = LocalReduceMotion.current
    val enterDurationMs = motionMs(HiMotion.Normal)
    val enterProgress = remember { Animatable(if (reduceMotion) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (!reduceMotion) {
            enterProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(enterDurationMs, easing = HiMotion.EaseOut)
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                alpha = enterProgress.value
                translationY = (1f - enterProgress.value) * 48f
            }
            .background(HiColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(HiDims.ScreenPadding)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onClose,
                modifier = Modifier.size(HiDims.Touch)
            ) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Tutup",
                    tint = HiColors.TextPrimary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = "SEDANG DIPUTAR",
                style = HiType.Label,
                color = HiColors.TextSecondary,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = { showTimerMenu = !showTimerMenu },
                modifier = Modifier.size(HiDims.Touch)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Timer,
                    contentDescription = "Timer tidur",
                    tint = if (showTimerMenu) HiColors.Accent else HiColors.TextSecondary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        if (showTimerMenu) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val pilihan = listOf("15 menit" to 15, "30 menit" to 30, "45 menit" to 45, "60 menit" to 60)
                pilihan.forEach { (label, menit) ->
                    MenuChip(text = label) {
                        onSleepSelect(menit)
                        showTimerMenu = false
                    }
                }
                MenuChip(text = "Matikan") {
                    onSleepSelect(null)
                    showTimerMenu = false
                }
            }
        }

        if (sleepRemainingSec != null) {
            Text(
                text = "Timer " + sleepLabel(sleepRemainingSec),
                style = HiType.Small,
                color = HiColors.Accent,
                modifier = Modifier.padding(top = HiDims.Grid)
            )
        }

        Spacer(Modifier.height(HiDims.SectionGap))

        val spinState = rememberSpinState(isPlaying = isPlaying)
        val artworkVisible = remember {
            MutableTransitionState(false).apply { targetState = true }
        }

        AnimatedVisibility(
            visibleState = artworkVisible,
            enter = fadeIn(tween(motionMs(HiMotion.Normal), easing = HiMotion.EaseOut)) +
                slideInVertically(
                    animationSpec = tween(motionMs(HiMotion.Normal), easing = HiMotion.EaseOut),
                    initialOffsetY = { it / 8 }
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(HiDims.CardRadius))
                    .background(
                        Brush.linearGradient(listOf(HiColors.Surface, HiColors.Background))
                    )
                    .clipToBounds(),
                contentAlignment = Alignment.Center
            ) {
                // Backdrop: orb gradien 200dp di-blur lalu diperbesar (jauh lebih murah dari blur layar penuh)
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .blur(40.dp)
                        .graphicsLayer {
                            scaleX = 2.4f
                            scaleY = 2.4f
                            alpha = if (isPlaying) 0.50f else 0.28f
                        }
                        .background(
                            Brush.radialGradient(
                                listOf(HiColors.AccentMid, HiColors.AccentEnd, HiColors.Background)
                            )
                        )
                )

                // Artwork utama: piringan berputar, berhenti saat jeda
                GlowHalo(
                    color = HiColors.Accent,
                    modifier = Modifier.size(272.dp),
                    alpha = if (isPlaying) 0.30f else 0.14f,
                    pulse = isPlaying
                ) {
                    Box(
                        modifier = Modifier
                            .size(224.dp)
                            .graphicsLayer { rotationZ = spinState.value }
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(HiColors.SurfaceHigh, HiColors.Surface)
                                )
                            )
                            .border(1.dp, HiColors.Line, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = HiColors.TextSecondary,
                            modifier = Modifier.size(96.dp)
                        )
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(HiColors.Background)
                                .border(1.dp, HiColors.Line, CircleShape)
                        )
                    }
                }

                if (track?.isHiRes() == true) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(HiDims.Grid)
                            .clip(RoundedCornerShape(percent = 50))
                            .background(HiGradients.Accent)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "HI-RES",
                            style = HiType.Label,
                            color = HiColors.OnPrimary
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(HiDims.SectionGap))

        Text(
            text = track?.title ?: "Tidak ada lagu",
            style = HiType.Headline,
            color = HiColors.TextPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "${track?.artist ?: "-"} \u2022 ${track?.album ?: "-"}",
            style = HiType.Small,
            color = HiColors.TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 4.dp)
        )

        Spacer(Modifier.height(HiDims.CardGap))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val chips = buildList {
                track?.resolutionLabel()?.takeIf { it.isNotEmpty() }?.let { add(it) }
                track?.bitDepth?.let { add("$it-bit") }
                track?.sampleRate?.let { add("${it / 1000} kHz") }
                track?.format?.takeIf { it.isNotEmpty() }?.let { add(it) }
                track?.bitrateKbps()?.takeIf { it.isNotEmpty() }?.let { add(it) }
                track?.channels?.let { add("$it ch") }
            }
            chips.forEach { label -> InfoChip(label) }
        }

        Spacer(Modifier.weight(1f))

        fun fmt(ms: Long): String {
            if (ms <= 0L) return "0:00"
            val totalSec = ms / 1000L
            val jam = totalSec / 3600L
            val menit = (totalSec % 3600L) / 60L
            val detik = totalSec % 60L
            val ss = if (detik < 10L) "0$detik" else "$detik"
            return if (jam > 0L) {
                val mm = if (menit < 10L) "0$menit" else "$menit"
                "$jam:$mm:$ss"
            } else {
                "$menit:$ss"
            }
        }

        val safeDuration = maxOf(durationMs, 1L)
        val safeDurationFloat = safeDuration.toFloat()

        Slider(
            value = positionMs.toFloat().coerceIn(0f, safeDurationFloat),
            onValueChange = { onSeek(it.toLong()) },
            onValueChangeFinished = {},
            valueRange = 0f..safeDurationFloat,
            colors = SliderDefaults.colors(
                thumbColor = HiColors.TextPrimary,
                activeTrackColor = HiColors.AccentMid,
                inactiveTrackColor = HiColors.Line,
                activeTickColor = HiColors.AccentEnd,
                inactiveTickColor = HiColors.Line
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = fmt(positionMs),
                style = HiType.Small,
                color = HiColors.TextSecondary
            )
            Text(
                text = fmt(durationMs),
                style = HiType.Small,
                color = HiColors.TextSecondary
            )
        }

        Spacer(Modifier.height(HiDims.SectionGap))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onShuffleToggle,
                modifier = Modifier.size(HiDims.Touch)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shuffle,
                    contentDescription = "Acak",
                    tint = if (shuffle) HiColors.Accent else HiColors.TextSecondary,
                    modifier = Modifier.size(24.dp)
                )
            }
            IconButton(
                onClick = onPrevious,
                modifier = Modifier.size(HiDims.Touch)
            ) {
                Icon(
                    imageVector = Icons.Rounded.SkipPrevious,
                    contentDescription = "Sebelumnya",
                    tint = HiColors.TextPrimary,
                    modifier = Modifier.size(32.dp)
                )
            }
            GlowHalo(
                color = HiColors.Accent,
                modifier = Modifier.size(HiDims.PlayButton + 28.dp),
                alpha = if (isPlaying) 0.45f else 0.25f,
                pulse = isPlaying
            ) {
                PressableBox(
                    onClick = onTogglePlay,
                    modifier = Modifier.size(HiDims.PlayButton),
                    shape = CircleShape,
                    brush = HiGradients.Accent,
                    glowColor = HiColors.Accent,
                    pressedScale = 0.92f
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isPlaying) "Jeda" else "Putar",
                        tint = HiColors.OnPrimary,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
            IconButton(
                onClick = onNext,
                modifier = Modifier.size(HiDims.Touch)
            ) {
                Icon(
                    imageVector = Icons.Rounded.SkipNext,
                    contentDescription = "Berikutnya",
                    tint = HiColors.TextPrimary,
                    modifier = Modifier.size(32.dp)
                )
            }
            IconButton(
                onClick = onRepeatToggle,
                modifier = Modifier.size(HiDims.Touch)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Repeat,
                    contentDescription = "Ulangi",
                    tint = if (repeat) HiColors.Accent else HiColors.TextSecondary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun InfoChip(text: String) {
    val shape = RoundedCornerShape(HiDims.FieldRadius)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(HiColors.Surface)
            .border(1.dp, HiColors.Line, shape)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            style = HiType.Label,
            color = HiColors.TextSecondary
        )
    }
}

@Composable
private fun MenuChip(text: String, onClick: () -> Unit) {
    val shape = RoundedCornerShape(percent = 50)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(HiColors.Surface)
            .border(1.dp, HiColors.Line, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(
            text = text,
            style = HiType.Label,
            color = HiColors.TextPrimary
        )
    }
}

private fun sleepLabel(sec: Int): String {
    val menit = sec / 60
    val detik = sec % 60
    val ss = if (detik < 10) "0$detik" else "$detik"
    return "$menit:$ss"
}
