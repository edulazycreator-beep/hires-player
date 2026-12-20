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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderColors
import androidx.compose.material3.SliderDefaults
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.edit
import com.edulazy.hiresplayer.data.PrefKeys
import com.edulazy.hiresplayer.data.dataStore
import com.edulazy.hiresplayer.playback.EqState
import com.edulazy.hiresplayer.ui.theme.HiColors
import com.edulazy.hiresplayer.ui.theme.HiDims
import com.edulazy.hiresplayer.ui.theme.HiType
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Locale

private val FREQ_LABELS = listOf(
    "31 Hz", "62 Hz", "125 Hz", "250 Hz", "500 Hz",
    "1 kHz", "2 kHz", "4 kHz", "8 kHz", "16 kHz"
)

private val PRESETS: List<Pair<String, List<Float>>> = listOf(
    "Flat" to listOf(0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f),
    "Bass" to listOf(6f, 5f, 4f, 2f, 0f, 0f, 0f, 0f, 0f, 0f),
    "Vocal" to listOf(-2f, 0f, 1f, 3f, 4f, 3f, 1f, 0f, -1f, -2f),
    "Rock" to listOf(4f, 3f, 1f, -1f, 0f, 1f, 3f, 4f, 3f, 2f),
    "Jazz" to listOf(3f, 2f, 0f, 1f, 2f, 2f, 1f, 2f, 3f, 3f),
    "Live" to listOf(2f, 1f, 0f, 1f, 2f, 2f, 2f, 1f, 1f, 1f)
)

@OptIn(ExperimentalLayoutApi::class, FlowPreview::class)
@Composable
fun EqScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val enabled by EqState.enabled.collectAsState()
    val preamp by EqState.preampDb.collectAsState()
    val bands by EqState.bandsDb.collectAsState()

    fun saveEnabled(value: Boolean) {
        scope.launch {
            context.dataStore.edit { prefs -> prefs[PrefKeys.EQ_ENABLED] = value }
        }
    }

    // Muat nilai tersimpan sekali saat layar dibuka.
    LaunchedEffect(Unit) {
        val prefs = context.dataStore.data.first()
        prefs[PrefKeys.EQ_ENABLED]?.let { EqState.enabled.value = it }
        prefs[PrefKeys.EQ_PREAMP]?.let { EqState.preampDb.value = it }
        val parsed = prefs[PrefKeys.EQ_BANDS]
            ?.split(",")
            ?.mapNotNull { it.trim().toFloatOrNull() }
            .orEmpty()
        if (parsed.size == 10) EqState.bandsDb.value = parsed
    }

    // Simpan perubahan (debounce 500 ms).
    LaunchedEffect(Unit) {
        snapshotFlow {
            Triple(EqState.enabled.value, EqState.preampDb.value, EqState.bandsDb.value)
        }
            .debounce(500)
            .collect { (en, pre, bd) ->
                context.dataStore.edit { prefs ->
                    prefs[PrefKeys.EQ_ENABLED] = en
                    prefs[PrefKeys.EQ_PREAMP] = pre
                    prefs[PrefKeys.EQ_BANDS] = bd.joinToString(",")
                }
            }
    }

    val sliderColors = SliderDefaults.colors(
        thumbColor = Color.White,
        activeTrackColor = HiColors.Accent,
        inactiveTrackColor = HiColors.Line,
        activeTickColor = HiColors.OnPrimary,
        inactiveTickColor = HiColors.Line
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HiColors.Background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(HiDims.ScreenPadding)
    ) {
        // Header
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                Icon(
                    imageVector = Icons.Rounded.ArrowBack,
                    contentDescription = "Kembali",
                    tint = HiColors.TextPrimary
                )
            }
            Spacer(Modifier.width(HiDims.Grid))
            Text(text = "Equalizer", style = HiType.Headline, color = HiColors.TextPrimary)
        }

        Spacer(Modifier.height(HiDims.SectionGap))

        // Switch aktif
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "Aktifkan EQ", style = HiType.Body, color = HiColors.TextPrimary)
            Switch(
                checked = enabled,
                onCheckedChange = {
                    EqState.enabled.value = it
                    saveEnabled(it)
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = HiColors.Accent,
                    checkedTrackColor = HiColors.Primary,
                    checkedBorderColor = HiColors.Primary,
                    uncheckedThumbColor = HiColors.TextSecondary,
                    uncheckedTrackColor = HiColors.Surface,
                    uncheckedBorderColor = HiColors.Line
                )
            )
        }

        Spacer(Modifier.height(HiDims.CardGap))

        // Preamp
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "Preamp", style = HiType.Body, color = HiColors.TextPrimary)
            Text(
                text = String.format(Locale.US, "%+.1f dB", preamp),
                style = HiType.Small,
                color = HiColors.TextSecondary
            )
        }
        BandSlider(
            value = preamp,
            valueRange = -12f..12f,
            colors = sliderColors,
            onValueChange = { EqState.preampDb.value = it },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(HiDims.CardGap))

        // 10 band
        bands.forEachIndexed { index, value ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = FREQ_LABELS.getOrElse(index) { "" },
                    style = HiType.Label,
                    color = HiColors.TextSecondary,
                    modifier = Modifier.width(56.dp)
                )
                BandSlider(
                    value = value,
                    valueRange = -12f..12f,
                    colors = sliderColors,
                    onValueChange = { v ->
                        EqState.bandsDb.value = bands.toMutableList().also { it[index] = v }
                    },
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = String.format(Locale.US, "%+.1f dB", value),
                    style = HiType.Small,
                    color = HiColors.TextPrimary,
                    textAlign = TextAlign.End,
                    modifier = Modifier.width(56.dp)
                )
            }
        }

        Spacer(Modifier.height(HiDims.SectionGap))

        // Preset
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(HiDims.Grid)
        ) {
            PRESETS.forEach { (name, values) ->
                Chip(label = name) { EqState.bandsDb.value = values.toList() }
            }
        }

        Spacer(Modifier.height(HiDims.CardGap))

        Chip(label = "Reset") {
            EqState.bandsDb.value = List(10) { 0f }
            EqState.preampDb.value = 0f
        }

        Spacer(Modifier.height(HiDims.SectionGap))
    }
}

/**
 * Slider dengan state lokal yang selalu disinkronkan dari sumber sebenarnya
 * (EqState), sehingga tidak basi (stale) saat EQ di-reset atau preset dimuat.
 */
@Composable
private fun BandSlider(
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    colors: SliderColors,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var sliderValue by remember(valueRange) { mutableStateOf(value.coerceIn(valueRange)) }
    LaunchedEffect(value) { sliderValue = value.coerceIn(valueRange) }
    Box(
        modifier = modifier.background(
            color = HiColors.Accent.copy(alpha = 0.08f),
            shape = RoundedCornerShape(50)
        ),
        contentAlignment = Alignment.Center
    ) {
        Slider(
            value = sliderValue,
            onValueChange = { v ->
                sliderValue = v
                onValueChange(v)
            },
            valueRange = valueRange,
            steps = 0,
            colors = colors,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun Chip(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .heightIn(min = HiDims.Touch)
            .clip(RoundedCornerShape(50))
            .background(HiColors.Surface)
            .border(1.dp, HiColors.Line, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = label, style = HiType.Label, color = HiColors.TextPrimary)
    }
}
