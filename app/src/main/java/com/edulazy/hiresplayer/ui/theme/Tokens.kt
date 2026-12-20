package com.edulazy.hiresplayer.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object HiColors {
    val Background = Color(0xFF000000)
    val Surface = Color(0xFF0E0E0E)
    val Line = Color(0xFF1F1F1F)
    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFF9A9A9A)
    val Primary = Color(0xFFFFFFFF)
    val OnPrimary = Color(0xFF000000)
    val Accent = Color(0xFFFFD60A)
    val Error = Color(0xFFD93838)
    val Success = Color(0xFF1E9E5A)
}

object HiDims {
    val ScreenPadding: Dp = 20.dp
    val CardGap: Dp = 12.dp
    val SectionGap: Dp = 24.dp
    val Grid: Dp = 8.dp
    val Touch: Dp = 48.dp
    val CardRadius: Dp = 16.dp
    val FieldRadius: Dp = 12.dp
}

object HiType {
    val Display = TextStyle(fontSize = 32.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold)
    val Headline = TextStyle(fontSize = 24.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold)
    val Title = TextStyle(fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold)
    val Body = TextStyle(fontSize = 15.sp, lineHeight = 21.sp, fontWeight = FontWeight.Normal)
    val Small = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Normal)
    val Label = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.4.sp)
}
