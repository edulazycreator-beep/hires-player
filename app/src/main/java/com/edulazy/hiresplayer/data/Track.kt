package com.edulazy.hiresplayer.data

import java.util.Locale

data class Track(
    val id: Long,
    val uri: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val sampleRate: Int? = null,
    val bitDepth: Int? = null,
    val bitrate: Int? = null,
    val format: String = "",
    val channels: Int? = null,
    val folder: String = ""
) {

    fun isHiRes(): Boolean = (sampleRate ?: 0) > 48000 || (bitDepth ?: 0) > 16

    fun resolutionLabel(): String {
        val fmt = format.uppercase(Locale.US)
        val sr = sampleRate ?: 0
        if (sr <= 0) return fmt.ifBlank { "Audio" }

        val khz = sr / 1000.0
        val khzStr = if (khz == khz.toLong().toDouble()) {
            khz.toLong().toString()
        } else {
            String.format(Locale.US, "%.1f", khz)
        }

        val bd = bitDepth ?: 0
        val tech = if (bd > 0) "$bd/$khzStr" else "${khzStr}k"
        return if (fmt.isBlank()) tech else "$fmt $tech"
    }

    fun durationLabel(): String {
        val totalSec = if (durationMs > 0) durationMs / 1000 else 0
        val minutes = totalSec / 60
        val seconds = totalSec % 60
        return String.format(Locale.US, "%d:%02d", minutes, seconds)
    }

    fun bitrateKbps(): String {
        val b = bitrate ?: return "-"
        return if (b <= 0) "-" else (b / 1000).toString()
    }
}
