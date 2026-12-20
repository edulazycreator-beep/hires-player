package com.edulazy.hiresplayer.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val HiShapes = Shapes(
    small = RoundedCornerShape(HiDims.FieldRadius),
    medium = RoundedCornerShape(HiDims.CardRadius),
    large = RoundedCornerShape(HiDims.CardRadius),
    extraLarge = RoundedCornerShape(28.dp)
)
