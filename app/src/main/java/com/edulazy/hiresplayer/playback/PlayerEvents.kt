package com.edulazy.hiresplayer.playback

import kotlinx.coroutines.flow.MutableStateFlow

/** Kanal error playback global yang bisa ditampilkan UI. */
object PlayerEvents {
    val error = MutableStateFlow<String?>(null)

    fun report(m: String) {
        error.value = m
    }

    fun clear() {
        error.value = null
    }
}
