package com.edulazy.hiresplayer.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object HiColors {
    // Dasar tetap AMOLED hitam murni.
    val Background = Color(0xFF000000)
    val Surface = Color(0xFF0E0E0E)
    val SurfaceHigh = Color(0xFF161616)
    val Line = Color(0xFF1F1F1F)
    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFF9A9A9A)
    val Primary = Color(0xFFFFFFFF)
    val OnPrimary = Color(0xFF000000)
    val Error = Color(0xFFD93838)
    val Success = Color(0xFF1E9E5A)

    // Sistem aksen gradien: ungu -> biru -> cyan.
    val AccentStart = Color(0xFF8B5CF6)
    val AccentMid = Color(0xFF6366F1)
    val AccentEnd = Color(0xFF22D3EE)

    /** Aksen solid (teks/ikon) yang selaras dengan gradien. */
    val Accent = Color(0xFFA78BFA)
}

/** Brush gradien terpusat, dipakai semua komponen agar aksen konsisten. */
object HiGradients {
    val AccentStops = listOf(HiColors.AccentStart, HiColors.AccentMid, HiColors.AccentEnd)
    val Accent: Brush = Brush.linearGradient(AccentStops)
    val AccentHorizontal: Brush = Brush.horizontalGradient(AccentStops)
    val AccentDiagonal: Brush = Brush.linearGradient(
        colors = AccentStops,
        start = androidx.compose.ui.geometry.Offset(0f, 0f),
        end = androidx.compose.ui.geometry.Offset(600f, 900f)
    )
    val SurfaceFade: Brush = Brush.verticalGradient(
        listOf(HiColors.SurfaceHigh, HiColors.Surface)
    )
}
