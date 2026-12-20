package com.edulazy.hiresplayer.ui

import android.os.SystemClock
import com.edulazy.hiresplayer.playback.PlayerController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Timer tidur berbasis deadline [SystemClock.elapsedRealtime]. Sisa waktu dihitung
 * ulang dari deadline setiap tick sehingga tidak drift oleh jitter delay().
 */
object SleepTimer {

    private val scope = CoroutineScope(Dispatchers.Main.immediate)

    private val _remainingSec = MutableStateFlow<Int?>(null)
    val remainingSec: StateFlow<Int?> = _remainingSec

    private var job: Job? = null

    fun start(minutes: Int) {
        job?.cancel()
        val totalMs = minutes * 60_000L
        if (totalMs <= 0L) {
            cancel()
            return
        }
        val deadline = SystemClock.elapsedRealtime() + totalMs
        _remainingSec.value = ((totalMs + 999L) / 1000L).toInt()
        job = scope.launch {
            while (isActive) {
                val leftMs = deadline - SystemClock.elapsedRealtime()
                if (leftMs <= 0L) break
                _remainingSec.value = ((leftMs + 999L) / 1000L).toInt()
                delay(leftMs.coerceAtMost(1000L))
            }
            // Deadline lewat: hentikan pemutaran tepat pada saat itu.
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
