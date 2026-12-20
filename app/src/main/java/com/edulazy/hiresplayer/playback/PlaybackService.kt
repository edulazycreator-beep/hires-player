package com.edulazy.hiresplayer.playback

import android.content.ComponentName
import android.content.Context
import androidx.annotation.OptIn
import androidx.core.content.ContextCompat
import androidx.datastore.preferences.core.edit
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.Timeline
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaController
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import androidx.media3.session.SessionToken
import com.edulazy.hiresplayer.data.PrefKeys
import com.edulazy.hiresplayer.data.Track
import com.edulazy.hiresplayer.data.dataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/** Service Media3 yang memutar audio dengan pipeline EQ hi-res. */
@OptIn(UnstableApi::class)
class PlaybackService : MediaSessionService() {

    private var session: MediaSession? = null

    override fun onCreate() {
        super.onCreate()
        val attrs = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()
        val exo = ExoPlayer.Builder(this)
            .setAudioAttributes(attrs, true)
            .setHandleAudioBecomingNoisy(true)
            .setRenderersFactory(HiResRenderersFactory(this))
            .setSeekBackIncrementMs(5000)
            .setSeekForwardIncrementMs(15000)
            .build()
        exo.addListener(object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                PlayerEvents.report(error.errorCodeName + ": " + (error.message ?: ""))
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) PlayerEvents.clear()
            }
        })
        session = MediaSession.Builder(this, exo).build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = session

    override fun onDestroy() {
        session?.run {
            player.release()
            release()
        }
        session = null
        super.onDestroy()
    }
}

/** Jembatan tunggal antara UI dan [PlaybackService] lewat MediaController. */
object PlayerController {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var appContext: Context? = null
    private var controller: MediaController? = null
    private var connecting = false
    private var loopsStarted = false
    private var pending: List<Track>? = null
    private var pendingIndex = 0
    private val tracks = LinkedHashMap<String, Track>()

    /** Batas ukuran cache id->Track (mencegah map tumbuh tanpa batas). */
    private const val MAX_TRACK_CACHE = 500

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying
    private val _currentTrack = MutableStateFlow<Track?>(null)
    val currentTrack: StateFlow<Track?> = _currentTrack
    private val _positionMs = MutableStateFlow(0L)
    val positionMs: StateFlow<Long> = _positionMs
    private val _durationMs = MutableStateFlow(0L)
    val durationMs: StateFlow<Long> = _durationMs
    private val _queue = MutableStateFlow<List<Track>>(emptyList())
    val queue: StateFlow<List<Track>> = _queue
    private val _shuffle = MutableStateFlow(false)
    val shuffle: StateFlow<Boolean> = _shuffle
    private val _repeat = MutableStateFlow(false)
    val repeat: StateFlow<Boolean> = _repeat

    fun mediaItem(t: Track): MediaItem = MediaItem.Builder()
        .setMediaId(t.uri)
        .setUri(t.uri)
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle(t.title)
                .setArtist(t.artist)
                .setAlbumTitle(t.album)
                .build()
        )
        .build()

    fun init(context: Context) {
        val ctx = context.applicationContext
        appContext = ctx
        if (controller != null || connecting) return
        connecting = true
        val token = SessionToken(ctx, ComponentName(ctx, PlaybackService::class.java))
        val future = MediaController.Builder(ctx, token).buildAsync()
        future.addListener({
            connecting = false
            try {
                val c = future.get()
                controller = c
                c.addListener(object : Player.Listener {
                    override fun onIsPlayingChanged(isPlaying: Boolean) {
                        _isPlaying.value = isPlaying
                    }

                    override fun onPlaybackStateChanged(playbackState: Int) {
                        controller?.let { syncState(it) }
                    }

                    override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                        controller?.let { syncState(it) }
                    }

                    override fun onTimelineChanged(timeline: Timeline, reason: Int) {
                        controller?.let { syncState(it) }
                    }

                    override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
                        _shuffle.value = shuffleModeEnabled
                    }

                    override fun onRepeatModeChanged(repeatMode: Int) {
                        _repeat.value = repeatMode == Player.REPEAT_MODE_ALL
                    }
                })
                syncState(c)
                startLoops()
                val p = pending
                if (p != null) {
                    pending = null
                    play(p, pendingIndex)
                }
            } catch (e: Exception) {
                PlayerEvents.report("Session gagal: " + (e.message ?: ""))
            }
        }, ContextCompat.getMainExecutor(ctx))
    }

    /** Fallback agar indeks queue tetap 1:1 walau track belum terdaftar di map. */
    private fun placeholderTrack(item: MediaItem): Track {
        val md = item.mediaMetadata
        val id = item.mediaId
        return Track(
            id = id.hashCode().toLong(),
            uri = id,
            title = md.title?.toString() ?: "Tanpa judul",
            artist = md.artist?.toString() ?: "",
            album = md.albumTitle?.toString() ?: "",
            durationMs = 0L
        )
    }

    private fun syncState(c: MediaController) {
        // Petakan 1:1 dengan timeline player: indeks queue UI == indeks MediaItem.
        val count = c.mediaItemCount
        val list = ArrayList<Track>(count)
        for (i in 0 until count) {
            val item = c.getMediaItemAt(i)
            list.add(tracks[item.mediaId] ?: placeholderTrack(item))
        }
        _queue.value = list
        _currentTrack.value = c.currentMediaItem?.let { tracks[it.mediaId] ?: placeholderTrack(it) }
        _durationMs.value = c.duration.coerceAtLeast(0L)
        _isPlaying.value = c.isPlaying
        _shuffle.value = c.shuffleModeEnabled
        _repeat.value = c.repeatMode == Player.REPEAT_MODE_ALL
    }

    fun play(list: List<Track>, index: Int = 0) {
        if (list.isEmpty()) return
        val idx = index.coerceIn(0, list.size - 1)
        val c = controller
        if (c == null) {
            pending = list
            pendingIndex = idx
            _queue.value = list
            _currentTrack.value = list[idx]
            return
        }
        // Map id->Track diganti penuh tiap queue baru (bukan menumpuk) dan dibatasi
        // MAX_TRACK_CACHE entri supaya entri track lama tidak bocor.
        tracks.clear()
        val from = (list.size - MAX_TRACK_CACHE).coerceAtLeast(0)
        for (i in from until list.size) tracks[list[i].uri] = list[i]
        _queue.value = list
        _currentTrack.value = list[idx]
        // Satu MediaItem untuk SETIAP track (urutan & jumlah sama dengan list UI).
        c.setMediaItems(list.map { mediaItem(it) }, idx, 0L)
        c.prepare()
        c.play()
        saveLast(list[idx].uri, 0L)
    }

    fun togglePlay() {
        val c = controller ?: return
        if (c.isPlaying) {
            c.pause()
            return
        }
        // STATE_ENDED (repeat OFF, track terakhir habis): play() saja tidak berefek,
        // jadi mulai ulang dari item pertama lalu prepare() + play().
        if (c.playbackState == Player.STATE_ENDED && c.mediaItemCount > 0) {
            c.seekTo(0, 0L)
            c.prepare()
        } else if (c.playbackState == Player.STATE_IDLE) {
            c.prepare()
        }
        c.play()
    }

    fun next() {
        controller?.seekToNextMediaItem()
    }

    fun previous() {
        controller?.seekToPreviousMediaItem()
    }

    fun seekTo(ms: Long) {
        controller?.seekTo(ms.coerceAtLeast(0L))
    }

    fun setShuffle(on: Boolean) {
        _shuffle.value = on
        controller?.shuffleModeEnabled = on
    }

    fun setRepeat(on: Boolean) {
        _repeat.value = on
        controller?.repeatMode = if (on) Player.REPEAT_MODE_ALL else Player.REPEAT_MODE_OFF
    }

    fun addToQueue(t: Track) {
        val c = controller ?: return
        tracks[t.uri] = t
        c.addMediaItem(mediaItem(t))
        syncState(c)
    }

    fun playNext(t: Track) {
        val c = controller ?: return
        tracks[t.uri] = t
        val at = (c.currentMediaItemIndex + 1).coerceIn(0, c.mediaItemCount)
        c.addMediaItem(at, mediaItem(t))
        syncState(c)
    }

    fun playOrResume(context: Context) {
        val c = controller
        if (c == null) {
            init(context)
            return // pending (bila ada) otomatis diputar setelah controller tersambung
        }
        if (c.mediaItemCount == 0) {
            val p = pending
            if (p != null) {
                pending = null
                play(p, pendingIndex)
            }
            return
        }
        togglePlay()
    }

    private fun saveLast(uri: String?, pos: Long) {
        val ctx = appContext ?: return
        scope.launch(Dispatchers.IO) {
            try {
                ctx.dataStore.edit { prefs ->
                    if (uri != null) prefs[PrefKeys.LAST_URI] = uri
                    prefs[PrefKeys.LAST_POS] = pos
                }
            } catch (_: Exception) {
            }
        }
    }

    private fun startLoops() {
        if (loopsStarted) return
        loopsStarted = true
        scope.launch {
            while (isActive) {
                controller?.let { _positionMs.value = it.currentPosition.coerceAtLeast(0L) }
                delay(500)
            }
        }
        scope.launch {
            var first = true
            combine(
                EqState.enabled,
                EqState.preampDb,
                EqState.bandsDb
            ) { enabled, preamp, bands -> Triple(enabled, preamp, bands) }
                .debounce(250)
                .collect {
                    if (first) {
                        first = false
                        return@collect
                    }
                    // Seek di posisi yang sama memaksa audio sink flush sehingga
                    // koefisien EQ baru langsung terdengar tanpa memindah posisi.
                    val c = controller ?: return@collect
                    val pos = c.currentPosition.coerceAtLeast(0L)
                    c.seekTo(pos)
                }
        }
    }
}
