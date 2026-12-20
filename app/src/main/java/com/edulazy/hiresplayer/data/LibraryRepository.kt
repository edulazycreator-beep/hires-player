package com.edulazy.hiresplayer.data

import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.datastore.preferences.core.edit
import androidx.documentfile.provider.DocumentFile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LibraryRepository private constructor(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _tracks = MutableStateFlow<List<Track>>(emptyList())
    val tracks: StateFlow<List<Track>> = _tracks.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _folderUri = MutableStateFlow<String?>(null)
    val folderUri: StateFlow<String?> = _folderUri.asStateFlow()

    init {
        scope.launch {
            val saved = try {
                context.dataStore.data
                    .map { it[PrefKeys.FOLDER_URI] }
                    .catch { emit(null) }
                    .first()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                null
            }
            _folderUri.value = saved
            refresh()
        }
    }

    suspend fun refresh() {
        _isLoading.value = true
        _error.value = null
        try {
            withContext(Dispatchers.IO) {
                val media = scanMediaStore()
                val tree = _folderUri.value
                val saf = if (!tree.isNullOrBlank()) scanSaf(tree) else emptyList()
                val merged = (media + saf)
                    .distinctBy { it.uri }
                    .sortedBy { it.title.lowercase() }
                _tracks.value = merged
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _error.value = "Gagal memindai pustaka: ${e.message}"
        } finally {
            _isLoading.value = false
        }
    }

    suspend fun setFolder(uri: Uri) {
        val str = uri.toString()
        try {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: Exception) {
            // Izin mungkin sudah dipegang atau penyedia tidak mendukung persistensi.
        }
        try {
            context.dataStore.edit { it[PrefKeys.FOLDER_URI] = str }
        } catch (_: Exception) {
            // Tetap lanjut: folder tetap dipakai di sesi ini.
        }
        _folderUri.value = str
        refresh()
    }

    suspend fun clearFolder() {
        try {
            context.dataStore.edit { it.remove(PrefKeys.FOLDER_URI) }
        } catch (_: Exception) {
            // Abaikan kegagalan penyimpanan preferensi.
        }
        _folderUri.value = null
        refresh()
    }

    private fun scanMediaStore(): List<Track> {
        val out = mutableListOf<Track>()
        val resolver = context.contentResolver
        val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI

        val projection = buildList {
            add(MediaStore.Audio.Media._ID)
            add(MediaStore.Audio.Media.TITLE)
            add(MediaStore.Audio.Media.ARTIST)
            add(MediaStore.Audio.Media.ALBUM)
            add(MediaStore.Audio.Media.DURATION)
            add(MediaStore.Audio.Media.SIZE)
            add(MediaStore.Audio.Media.MIME_TYPE)
            add(MediaStore.Audio.Media.DISPLAY_NAME)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                add(MediaStore.Audio.Media.RELATIVE_PATH)
            } else {
                @Suppress("DEPRECATION")
                add(MediaStore.Audio.Media.DATA)
            }
        }.toTypedArray()

        val cursor = try {
            resolver.query(collection, projection, null, null, null)
        } catch (_: Exception) {
            null
        } ?: return out

        cursor.use { c ->
            val idIdx = c.getColumnIndex(MediaStore.Audio.Media._ID)
            val titleIdx = c.getColumnIndex(MediaStore.Audio.Media.TITLE)
            val artistIdx = c.getColumnIndex(MediaStore.Audio.Media.ARTIST)
            val albumIdx = c.getColumnIndex(MediaStore.Audio.Media.ALBUM)
            val durIdx = c.getColumnIndex(MediaStore.Audio.Media.DURATION)
            val nameIdx = c.getColumnIndex(MediaStore.Audio.Media.DISPLAY_NAME)
            val relIdx = c.getColumnIndex(MediaStore.Audio.Media.RELATIVE_PATH)
            @Suppress("DEPRECATION")
            val dataIdx = c.getColumnIndex(MediaStore.Audio.Media.DATA)

            while (c.moveToNext()) {
                try {
                    val id = if (idIdx >= 0 && !c.isNull(idIdx)) c.getLong(idIdx) else -1L
                    if (id < 0) continue

                    val displayName = if (nameIdx >= 0 && !c.isNull(nameIdx)) {
                        c.getString(nameIdx).orEmpty()
                    } else {
                        ""
                    }
                    val dataPath = if (dataIdx >= 0 && !c.isNull(dataIdx)) {
                        @Suppress("DEPRECATION")
                        c.getString(dataIdx).orEmpty()
                    } else {
                        ""
                    }

                    val fileName = displayName.ifBlank {
                        dataPath.substringAfterLast('/', "")
                    }
                    val ext = fileName.substringAfterLast('.', "").lowercase()
                    if (ext !in AUDIO_EXTS) continue

                    val title = if (titleIdx >= 0 && !c.isNull(titleIdx)) {
                        c.getString(titleIdx).orEmpty()
                    } else {
                        ""
                    }.ifBlank { fileName.substringBeforeLast('.', fileName) }

                    val artist = if (artistIdx >= 0 && !c.isNull(artistIdx)) {
                        c.getString(artistIdx).orEmpty()
                    } else {
                        ""
                    }.ifBlank { "Artis tidak diketahui" }

                    val album = if (albumIdx >= 0 && !c.isNull(albumIdx)) {
                        c.getString(albumIdx).orEmpty()
                    } else {
                        ""
                    }

                    val durationMs = if (durIdx >= 0 && !c.isNull(durIdx)) c.getLong(durIdx) else 0L

                    val folder = when {
                        relIdx >= 0 && !c.isNull(relIdx) ->
                            c.getString(relIdx).orEmpty().trim('/').ifBlank { "Internal" }
                        dataPath.isNotBlank() ->
                            dataPath.substringBeforeLast('/', "").ifBlank { "Internal" }
                        else -> "Internal"
                    }

                    val contentUri = ContentUris.withAppendedId(collection, id)
                    val (sampleRate, bitDepth) = readTech(contentUri, ext)

                    out += Track(
                        id = id,
                        uri = contentUri.toString(),
                        title = title,
                        artist = artist,
                        album = album,
                        durationMs = durationMs,
                        sampleRate = sampleRate,
                        bitDepth = bitDepth,
                        bitrate = null,
                        format = ext.uppercase(),
                        channels = null,
                        folder = folder
                    )
                } catch (_: Exception) {
                    // Lewati baris yang rusak, lanjut ke berkas berikutnya.
                }
            }
        }
        return out
    }

    private fun readTech(uri: Uri, ext: String): Pair<Int?, Int?> {
        if (ext == "dsf" || ext == "dff") return null to null
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)
            val sr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_SAMPLERATE)
                ?.toIntOrNull()
            val bd = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITS_PER_SAMPLE)
                ?.toIntOrNull()
            sr to bd
        } catch (_: Exception) {
            null to null
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {
            }
        }
    }

    private fun readDuration(uri: Uri, ext: String): Long {
        if (ext == "dsf" || ext == "dff") return 0L
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull() ?: 0L
        } catch (_: Exception) {
            0L
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {
            }
        }
    }

    private fun scanSaf(treeUri: String): List<Track> {
        val out = mutableListOf<Track>()
        val tree = try {
            DocumentFile.fromTreeUri(context, Uri.parse(treeUri))
        } catch (_: Exception) {
            null
        } ?: return out
        walk(tree, out, 0)
        return out
    }

    private fun walk(dir: DocumentFile, out: MutableList<Track>, depth: Int) {
        if (depth > MAX_SAF_DEPTH) return
        val children = try {
            dir.listFiles()
        } catch (_: Exception) {
            return
        }
        for (f in children) {
            try {
                if (f.isDirectory) {
                    walk(f, out, depth + 1)
                    continue
                }
                val name = f.name.orEmpty()
                val ext = name.substringAfterLast('.', "").lowercase()
                if (ext !in AUDIO_EXTS) continue

                val uriStr = f.uri.toString()
                val parentName = f.parentFile?.name.orEmpty()
                out += Track(
                    id = uriStr.hashCode().toLong(),
                    uri = uriStr,
                    title = name.substringBeforeLast('.', name).ifBlank { name },
                    artist = "Folder",
                    album = dir.name.orEmpty(),
                    durationMs = readDuration(f.uri, ext),
                    sampleRate = null,
                    bitDepth = null,
                    bitrate = null,
                    format = ext.uppercase(),
                    channels = null,
                    folder = parentName.ifBlank { "Folder" }
                )
            } catch (_: Exception) {
                // Lewati entri SAF yang tidak terbaca.
            }
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: LibraryRepository? = null

        private const val MAX_SAF_DEPTH = 12

        private val AUDIO_EXTS = setOf(
            "flac", "wav", "m4a", "aiff", "aif", "mp3", "aac", "ogg", "opus", "dsf", "dff"
        )

        fun get(context: Context): LibraryRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: LibraryRepository(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
