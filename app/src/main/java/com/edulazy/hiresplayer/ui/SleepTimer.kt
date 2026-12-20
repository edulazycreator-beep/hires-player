package com.edulazy.hiresplayer.ui

import com.edulazy.hiresplayer.playback.PlayerController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Timer tidur sederhana: hitung mundur per detik lalu hentikan pemutaran.
 */
object SleepTimer {

    private val scope = CoroutineScope(Dispatchers.Main.immediate)

    private val _remainingSec = MutableStateFlow<Int?>(null)
    val remainingSec: StateFlow<Int?> = _remainingSec

    private var job: Job? = null

    fun start(minutes: Int) {
        job?.cancel()
        var remaining = minutes * 60
        _remainingSec.value = if (remaining > 0) remaining else null
        job = scope.launch {
            while (remaining > 0) {
                delay(1000)
                remaining -= 1
                _remainingSec.value = if (remaining > 0) remaining else null
            }
            if (PlayerController.isPlaying.value) PlayerController.togglePlay()
            _remainingSec.value = null
            job = null
        }
    }

    fun cancel() {
        job?.cancel()
        job = null
        _remainingSec.value = null
    }
}
