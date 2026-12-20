package com.edulazy.hiresplayer.ui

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

    Column(
        modifier = Modifier
            .fillMaxSize()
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

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(HiDims.CardRadius))
                .background(
                    Brush.linearGradient(listOf(HiColors.Surface, HiColors.Background))
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.MusicNote,
                contentDescription = null,
                tint = HiColors.Line,
                modifier = Modifier.size(96.dp)
            )
            if (track?.isHiRes() == true) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(HiDims.Grid)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(HiColors.Accent)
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
                activeTrackColor = HiColors.Accent,
                inactiveTrackColor = HiColors.Line,
                activeTickColor = HiColors.Accent,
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
            Box(
                modifier = Modifier
                    .size(HiDims.PlayButton)
                    .clip(CircleShape)
                    .background(HiColors.Primary)
                    .clickable(onClick = onTogglePlay),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "Jeda" else "Putar",
                    tint = HiColors.OnPrimary,
                    modifier = Modifier.size(32.dp)
                )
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
