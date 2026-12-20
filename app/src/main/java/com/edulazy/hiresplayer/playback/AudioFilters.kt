package com.edulazy.hiresplayer.playback

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlinx.coroutines.flow.MutableStateFlow

/** State EQ global yang dibaca oleh [HiResEqProcessor]. */
object EqState {
    val enabled = MutableStateFlow(true)
    val preampDb = MutableStateFlow(0f)
    val bandsDb = MutableStateFlow(List(10) { 0f })
}

/**
 * 10-band peaking EQ (biquad RBJ) + preamp, berjalan di pipeline PCM Media3.
 * Media3 1.4.1 memakai AudioProcessor.queueInput(ByteBuffer) (bukan queueInputBuffer).
 * Mendukung PCM float (24/32-bit hi-res di-decode sebagai float) dan PCM 16-bit.
 * Kanal > 2 atau encoding lain dilewatkan apa adanya (bypass).
 */
@OptIn(UnstableApi::class)
class HiResEqProcessor : BaseAudioProcessor() {

    private var sampleRate = 0
    private var channels = 0

    /** Koefisien ternormalisasi per band (b0, b1, b2, a1, a2). */
    private val cB0 = FloatArray(BANDS)
    private val cB1 = FloatArray(BANDS)
    private val cB2 = FloatArray(BANDS)
    private val cA1 = FloatArray(BANDS)
    private val cA2 = FloatArray(BANDS)
    private val bandActive = BooleanArray(BANDS)

    private var preampLin = 1f
    private var bypass = true

    // Snapshot EqState terakhir yang dipakai; koefisien dihitung ulang bila berubah
    // sehingga tidak ada nilai EQ yang "ter-cache" di processor.
    private var lastBands: List<Float> = emptyList()
    private var lastPreamp = Float.NaN
    private var lastEnabled = true

    /** state[kanal][band] = floatArrayOf(x1, x2, y1, y2). */
    private var state: Array<Array<FloatArray>> = emptyArray()

    override fun onConfigure(inputAudioFormat: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat {
        sampleRate = inputAudioFormat.sampleRate
        channels = inputAudioFormat.channelCount
        computeCoefficients()
        resetState()
        return inputAudioFormat
    }

    override fun onFlush() {
        if (sampleRate > 0 && channels > 0) {
            computeCoefficients()
            resetState()
        }
    }

    override fun onReset() {
        sampleRate = 0
        channels = 0
        state = emptyArray()
    }

    private fun resetState() {
        val ch = if (channels > 0) channels else 1
        state = Array(ch) { Array(BANDS) { FloatArray(4) } }
    }

    private fun computeCoefficients() {
        val fs = sampleRate.toFloat()
        val gains = EqState.bandsDb.value
        val preamp = EqState.preampDb.value
        // Headroom tetap -6 dB (0.5x) sebelum EQ supaya boost tidak clipping.
        preampLin = 10f.pow(preamp / 20f) * HEADROOM
        var flat = preamp == 0f

        for (i in 0 until BANDS) {
            val g = if (i < gains.size) gains[i] else 0f
            val f0 = BAND_FREQS[i]
            if (g == 0f || fs <= 0f || f0 >= fs * 0.49f) {
                cB0[i] = 1f
                cB1[i] = 0f
                cB2[i] = 0f
                cA1[i] = 0f
                cA2[i] = 0f
                bandActive[i] = false
                continue
            }
            if (g != 0f) flat = false
            val a = 10f.pow(g / 40f)
            val w0 = 2f * PI.toFloat() * f0 / fs
            val cosW0 = cos(w0)
            val alpha = sin(w0) / (2f * EQ_Q)
            val a0 = 1f + alpha / a
            cB0[i] = (1f + alpha * a) / a0
            cB1[i] = (-2f * cosW0) / a0
            cB2[i] = (1f - alpha * a) / a0
            cA1[i] = (-2f * cosW0) / a0
            cA2[i] = (1f - alpha / a) / a0
            bandActive[i] = true
        }
        bypass = !EqState.enabled.value || flat
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        val remaining = inputBuffer.remaining()
        // Ambil snapshot state EQ tiap buffer; EqState.* adalah MutableStateFlow
        // (value-nya volatile), jadi perubahan slider selalu terbaca di sini.
        val bandsNow = EqState.bandsDb.value
        val preampNow = EqState.preampDb.value
        val enabledNow = EqState.enabled.value
        if (bandsNow != lastBands || preampNow != lastPreamp || enabledNow != lastEnabled) {
            lastBands = bandsNow.toList()
            lastPreamp = preampNow
            lastEnabled = enabledNow
            if (sampleRate > 0) computeCoefficients()
        }
        if (bypass || channels <= 0 || channels > 2 || sampleRate <= 0) {
            val out = replaceOutputBuffer(remaining)
            out.put(inputBuffer)
            out.flip()
            return
        }

        inputBuffer.order(ByteOrder.nativeOrder())
        when (inputAudioFormat.encoding) {
            C.ENCODING_PCM_FLOAT -> processFloat(inputBuffer, remaining)
            C.ENCODING_PCM_16BIT -> processShort(inputBuffer, remaining)
            else -> {
                val out = replaceOutputBuffer(remaining)
                out.put(inputBuffer)
                out.flip()
            }
        }
    }

    private fun processFloat(inputBuffer: ByteBuffer, remaining: Int) {
        val out = replaceOutputBuffer(remaining)
        out.order(ByteOrder.nativeOrder())
        val ch = channels
        val st = state
        val frames = remaining / (4 * ch)
        for (f in 0 until frames) {
            for (c in 0 until ch) {
                var x = inputBuffer.getFloat() * preampLin
                val chState = st[c]
                for (b in 0 until BANDS) {
                    if (!bandActive[b]) continue
                    val s = chState[b]
                    val y = cB0[b] * x + cB1[b] * s[0] + cB2[b] * s[1] - cA1[b] * s[2] - cA2[b] * s[3]
                    s[1] = s[0]
                    s[0] = x
                    s[3] = s[2]
                    s[2] = y
                    x = y
                }
                out.putFloat(clamp(x))
            }
        }
        while (inputBuffer.hasRemaining()) out.put(inputBuffer.get())
        out.flip()
    }

    private fun processShort(inputBuffer: ByteBuffer, remaining: Int) {
        val out = replaceOutputBuffer(remaining)
        out.order(ByteOrder.nativeOrder())
        val ch = channels
        val st = state
        val frames = remaining / (2 * ch)
        for (f in 0 until frames) {
            for (c in 0 until ch) {
                var x = inputBuffer.getShort() / 32768f * preampLin
                val chState = st[c]
                for (b in 0 until BANDS) {
                    if (!bandActive[b]) continue
                    val s = chState[b]
                    val y = cB0[b] * x + cB1[b] * s[0] + cB2[b] * s[1] - cA1[b] * s[2] - cA2[b] * s[3]
                    s[1] = s[0]
                    s[0] = x
                    s[3] = s[2]
                    s[2] = y
                    x = y
                }
                val clamped = clamp(x)
                val v = (clamped * 32767f).toInt().coerceIn(-32768, 32767)
                out.putShort(v.toShort())
            }
        }
        while (inputBuffer.hasRemaining()) out.put(inputBuffer.get())
        out.flip()
    }

    private fun clamp(x: Float): Float = if (x > 1f) 1f else if (x < -1f) -1f else x

    companion object {
        const val BANDS = 10
        /** Headroom tetap -6 dB sebelum EQ agar boost tidak clipping. */
        private const val HEADROOM = 0.5f
        private const val EQ_Q = 1.2f
        private val BAND_FREQS = floatArrayOf(
            31f, 62f, 125f, 250f, 500f, 1000f, 2000f, 4000f, 8000f, 16000f
        )
    }
}

/** RenderersFactory dengan output float (24/32-bit hi-res) + rantai [HiResEqProcessor]. */
@OptIn(UnstableApi::class)
class HiResRenderersFactory(context: Context) : DefaultRenderersFactory(context) {

    init {
        setEnableAudioFloatOutput(true)
    }

    override fun buildAudioSink(
        context: Context,
        enableFloatOutput: Boolean,
        enableAudioTrackPlaybackParams: Boolean
    ): AudioSink {
        return DefaultAudioSink.Builder(context)
            .setEnableFloatOutput(enableFloatOutput)
            .setEnableAudioTrackPlaybackParams(enableAudioTrackPlaybackParams)
            .setAudioProcessors(arrayOf(HiResEqProcessor()))
            .build()
    }
}
