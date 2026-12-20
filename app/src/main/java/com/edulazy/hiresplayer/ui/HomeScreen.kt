package com.edulazy.hiresplayer.ui

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.edulazy.hiresplayer.data.LibraryRepository
import com.edulazy.hiresplayer.playback.PlayerController
import com.edulazy.hiresplayer.playback.PlayerEvents
import com.edulazy.hiresplayer.ui.components.MiniPlayer
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.clip
import com.edulazy.hiresplayer.ui.theme.GlowHalo
import com.edulazy.hiresplayer.ui.theme.HiColors
import com.edulazy.hiresplayer.ui.theme.HiDims
import com.edulazy.hiresplayer.ui.theme.HiGradients
import com.edulazy.hiresplayer.ui.theme.HiMotion
import com.edulazy.hiresplayer.ui.theme.HiType
import com.edulazy.hiresplayer.ui.theme.motionMs
import kotlinx.coroutines.launch

@Composable
fun HomeScreen() {
    val context = LocalContext.current
    val repo = remember { LibraryRepository.get(context) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) { PlayerController.init(context) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    var tab by remember { mutableIntStateOf(0) }
    var showNowPlaying by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }

    BackHandler(enabled = showNowPlaying) { showNowPlaying = false }

    val folderLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            scope.launch { repo.setFolder(uri) }
        }
    }

    val tracks by repo.tracks.collectAsState()
    val isLoading by repo.isLoading.collectAsState()
    val error by repo.error.collectAsState()
    val folderUri by repo.folderUri.collectAsState()

    val currentTrack by PlayerController.currentTrack.collectAsState()
    val isPlaying by PlayerController.isPlaying.collectAsState()
    val positionMs by PlayerController.positionMs.collectAsState()
    val durationMs by PlayerController.durationMs.collectAsState()
    val queue by PlayerController.queue.collectAsState()
    val shuffle by PlayerController.shuffle.collectAsState()
    val repeat by PlayerController.repeat.collectAsState()

    val playerError by PlayerEvents.error.collectAsState()
    val sleepRemaining by SleepTimer.remainingSec.collectAsState()

    val folderName: String? = remember(folderUri) {
        folderUri?.let { raw ->
            runCatching {
                Uri.decode(raw.toString())
                    .substringAfterLast("/document/")
                    .substringAfterLast('/')
                    .ifBlank { "Folder" }
            }.getOrNull()
        }
    }

    val filtered = if (query.isBlank()) {
        tracks
    } else {
        tracks.filter {
            it.title.contains(query, true) ||
                it.artist.contains(query, true) ||
                it.album.contains(query, true)
        }
    }

    val progress = if (durationMs > 0L) {
        (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Box(modifier = Modifier.fillMaxSize().background(HiColors.Background)) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                Crossfade(
                    targetState = tab,
                    animationSpec = tween(
                        durationMillis = motionMs(HiMotion.Normal),
                        easing = HiMotion.EaseOut
                    ),
                    label = "tabContent"
                ) { currentTab ->
                when (currentTab) {
                    0 -> LibraryScreen(
                        tracks = filtered,
                        query = query,
                        onQueryChange = { query = it },
                        currentUri = currentTrack?.uri,
                        isPlaying = isPlaying,
                        isLoading = isLoading,
                        error = error,
                        folderName = folderName,
                        onPick = { index -> PlayerController.play(filtered, index) },
                        onFolderPick = { folderLauncher.launch(null) },
                        onFolderClear = { scope.launch { repo.clearFolder() } },
                        onRetry = { scope.launch { repo.refresh() } },
                        modifier = Modifier.fillMaxSize()
                    )

                    1 -> QueueScreen(
                        queue = queue,
                        currentUri = currentTrack?.uri,
                        isPlaying = isPlaying,
                        onPick = { index -> PlayerController.play(queue, index) },
                        modifier = Modifier.fillMaxSize()
                    )

                    else -> EqScreen(onBack = { tab = 0 })
                }
                }
            }

            Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
                currentTrack?.let { t ->
                    MiniPlayer(
                        title = t.title,
                        artist = "${t.artist} • ${t.resolutionLabel()}",
                        isPlaying = isPlaying,
                        progress = progress,
                        onToggle = { PlayerController.togglePlay() },
                        onClick = { showNowPlaying = true }
                    )
                }
                TabBar(selected = tab, onSelect = { tab = it })
            }
        }

        playerError?.let { message ->
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(HiDims.ScreenPadding)
                    .fillMaxWidth()
                    .background(HiColors.Error, RoundedCornerShape(HiDims.FieldRadius))
                    .clickable { PlayerEvents.clear() }
                    .padding(HiDims.CardGap)
            ) {
                Text(
                    text = message,
                    style = HiType.Body,
                    color = HiColors.OnPrimary
                )
            }
        }

        if (showNowPlaying) {
            Box(modifier = Modifier.fillMaxSize().background(HiColors.Background)) {
                NowPlayingScreen(
                    track = currentTrack,
                    isPlaying = isPlaying,
                    positionMs = positionMs,
                    durationMs = durationMs,
                    shuffle = shuffle,
                    repeat = repeat,
                    onTogglePlay = { PlayerController.togglePlay() },
                    onNext = { PlayerController.next() },
                    onPrevious = { PlayerController.previous() },
                    onSeek = { PlayerController.seekTo(it) },
                    onShuffleToggle = { PlayerController.setShuffle(!shuffle) },
                    onRepeatToggle = { PlayerController.setRepeat(!repeat) },
                    onClose = { showNowPlaying = false },
                    sleepRemainingSec = sleepRemaining,
                    onSleepSelect = { minutes ->
                        if (minutes == null) SleepTimer.cancel() else SleepTimer.start(minutes)
                    }
                )
            }
        }
    }
}

@Composable
private fun TabBar(selected: Int, onSelect: (Int) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().background(HiColors.Surface)) {
        HorizontalDivider(thickness = 1.dp, color = HiColors.Accent.copy(alpha = 0.30f))
        Row(modifier = Modifier.fillMaxWidth()) {
            TabItem(
                label = "Pustaka",
                icon = Icons.Rounded.LibraryMusic,
                selected = selected == 0,
                onClick = { onSelect(0) }
            )
            TabItem(
                label = "Antrean",
                icon = Icons.Rounded.QueueMusic,
                selected = selected == 1,
                onClick = { onSelect(1) }
            )
            TabItem(
                label = "EQ",
                icon = Icons.Rounded.Tune,
                selected = selected == 2,
                onClick = { onSelect(2) }
            )
        }
    }
}

@Composable
private fun RowScope.TabItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val tint = if (selected) HiColors.Accent else HiColors.TextSecondary
    Column(
        modifier = Modifier
            .weight(1f)
            .heightIn(min = 64.dp)
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (selected) {
            GlowHalo(
                color = HiColors.AccentMid,
                modifier = Modifier.size(44.dp),
                alpha = 0.55f,
                pulse = true
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(HiGradients.Accent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = HiColors.OnPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        } else {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(24.dp)
            )
        }
        Text(
            text = label,
            style = HiType.Small,
            color = tint
        )
    }
}
