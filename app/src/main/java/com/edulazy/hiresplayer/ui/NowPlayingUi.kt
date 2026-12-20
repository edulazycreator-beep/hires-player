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

        // __PART2__
    }
}
