package com.edulazy.hiresplayer.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.edulazy.hiresplayer.data.Track
import com.edulazy.hiresplayer.ui.components.HiEmptyState
import com.edulazy.hiresplayer.ui.components.HiErrorState
import com.edulazy.hiresplayer.ui.components.HiIconButton
import com.edulazy.hiresplayer.ui.components.HiSearchField
import androidx.compose.ui.graphics.Color
import com.edulazy.hiresplayer.ui.theme.HiColors
import com.edulazy.hiresplayer.ui.theme.HiDims
import com.edulazy.hiresplayer.ui.theme.HiGradients
import com.edulazy.hiresplayer.ui.theme.HiType
import com.edulazy.hiresplayer.ui.theme.enterStagger
import com.edulazy.hiresplayer.ui.theme.rememberEnterProgress

@Composable
fun LibraryScreen(
    tracks: List<Track>,
    query: String,
    onQueryChange: (String) -> Unit,
    currentUri: String?,
    isPlaying: Boolean,
    isLoading: Boolean,
    error: String?,
    folderName: String?,
    onPick: (Int) -> Unit,
    onFolderPick: () -> Unit,
    onFolderClear: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(HiColors.Background),
        contentPadding = PaddingValues(
            start = HiDims.ScreenPadding,
            end = HiDims.ScreenPadding,
            top = HiDims.ScreenPadding,
            bottom = 28.dp
        )
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "PUSTAKA", style = HiType.Label, color = HiColors.TextSecondary)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "${tracks.size} berkas",
                    style = HiType.Small,
                    color = HiColors.TextSecondary
                )
                Spacer(Modifier.weight(1f))
                HiIconButton(
                    icon = Icons.Rounded.FolderOpen,
                    contentDescription = "Pilih folder",
                    onClick = onFolderPick
                )
            }
        }

        if (folderName != null) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = HiDims.Grid),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(HiDims.FieldRadius))
                            .background(HiColors.Surface)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FolderOpen,
                            contentDescription = null,
                            tint = HiColors.Accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = folderName,
                            style = HiType.Small,
                            color = HiColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(HiDims.Grid))
                    Text(
                        text = "Lepas",
                        style = HiType.Label,
                        color = HiColors.Accent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(HiDims.FieldRadius))
                            .clickable(onClick = onFolderClear)
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
            }
        }

        item {
            HiSearchField(
                query = query,
                onQueryChange = onQueryChange,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item { Spacer(Modifier.height(HiDims.CardGap)) }

        when {
            isLoading -> item {
                Text(
                    text = "Memindai pustaka\u2026",
                    style = HiType.Body,
                    color = HiColors.TextSecondary,
                    modifier = Modifier.padding(vertical = HiDims.CardGap)
                )
            }

            error != null -> item {
                HiErrorState(
                    message = error,
                    onRetry = onRetry,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            tracks.isEmpty() -> item {
                HiEmptyState(
                    title = "Belum ada musik",
                    message = "Pilih folder musik kamu (FLAC/WAV/DSF) atau pastikan ada audio di penyimpanan.",
                    actionText = "Pilih folder",
                    onAction = onFolderPick,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            else -> itemsIndexed(tracks) { index, track ->
                TrackRow(
                    track = track,
                    isCurrent = track.uri == currentUri,
                    isPlaying = isPlaying,
                    index = index,
                    onClick = { onPick(index) }
                )
            }
        }
    }
}

@Composable
private fun TrackRow(
    track: Track,
    isCurrent: Boolean,
    isPlaying: Boolean,
    index: Int,
    onClick: () -> Unit
) {
    val enter = rememberEnterProgress(index)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .enterStagger(enter, offsetY = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    if (isCurrent) HiColors.Accent.copy(alpha = 0.10f) else Color.Transparent
                )
                .clickable(onClick = onClick)
                .padding(vertical = 8.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isCurrent) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(36.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(HiGradients.Accent)
                )
                Spacer(Modifier.width(6.dp))
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(HiColors.Surface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isCurrent && isPlaying) {
                        Icons.Rounded.GraphicEq
                    } else {
                        Icons.Rounded.MusicNote
                    },
                    contentDescription = null,
                    tint = if (isCurrent) HiColors.Accent else HiColors.TextSecondary,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(Modifier.width(HiDims.CardGap))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    style = HiType.Body,
                    color = if (isCurrent) HiColors.Accent else HiColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${track.artist} \u2022 ${track.resolutionLabel()}",
                    style = HiType.Small,
                    color = HiColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width(HiDims.Grid))

            Column(horizontalAlignment = Alignment.End) {
                if (track.isHiRes()) {
                    Text(
                        text = "HI-RES",
                        style = HiType.Label,
                        color = HiColors.OnPrimary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(HiColors.Accent)
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                    Spacer(Modifier.height(4.dp))
                }
                Text(
                    text = track.durationLabel(),
                    style = HiType.Small,
                    color = HiColors.TextSecondary
                )
            }
        }

        HorizontalDivider(thickness = 1.dp, color = HiColors.Line)
    }
}

@Composable
fun QueueScreen(
    queue: List<Track>,
    currentUri: String?,
    isPlaying: Boolean,
    onPick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(HiColors.Background),
        contentPadding = PaddingValues(
            start = HiDims.ScreenPadding,
            end = HiDims.ScreenPadding,
            top = HiDims.ScreenPadding,
            bottom = 28.dp
        )
    ) {
        if (queue.isEmpty()) {
            item {
                HiEmptyState(
                    title = "Antrean kosong",
                    message = "Putar lagu dari pustaka untuk mengisi antrean.",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            itemsIndexed(queue) { index, track ->
                QueueRow(
                    position = index + 1,
                    track = track,
                    isCurrent = track.uri == currentUri,
                    isPlaying = isPlaying,
                    index = index,
                    onClick = { onPick(index) }
                )
            }
        }
    }
}

@Composable
private fun QueueRow(
    position: Int,
    track: Track,
    isCurrent: Boolean,
    isPlaying: Boolean,
    index: Int,
    onClick: () -> Unit
) {
    val enter = rememberEnterProgress(index)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .enterStagger(enter, offsetY = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    if (isCurrent) HiColors.Accent.copy(alpha = 0.10f) else Color.Transparent
                )
                .clickable(onClick = onClick)
                .padding(vertical = 8.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = position.toString(),
                style = HiType.Small,
                color = if (isCurrent) HiColors.Accent else HiColors.TextSecondary,
                modifier = Modifier.width(28.dp)
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    style = HiType.Body,
                    color = if (isCurrent) HiColors.Accent else HiColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = track.artist,
                    style = HiType.Small,
                    color = HiColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (isCurrent && isPlaying) {
                Icon(
                    imageVector = Icons.Rounded.GraphicEq,
                    contentDescription = "Sedang diputar",
                    tint = HiColors.Accent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(HiDims.Grid))
            }

            Text(
                text = track.durationLabel(),
                style = HiType.Small,
                color = HiColors.TextSecondary
            )
        }

        HorizontalDivider(thickness = 1.dp, color = HiColors.Line)
    }
}
