package com.edulazy.hiresplayer.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import com.edulazy.hiresplayer.ui.theme.HiGradients
import com.edulazy.hiresplayer.ui.theme.HiMotion
import com.edulazy.hiresplayer.ui.theme.PressableBox
import com.edulazy.hiresplayer.ui.theme.motionMs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.edulazy.hiresplayer.ui.theme.HiColors
import com.edulazy.hiresplayer.ui.theme.HiDims
import com.edulazy.hiresplayer.ui.theme.HiType

private val PillShape = RoundedCornerShape(50)

@Composable
fun HiCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(HiDims.CardRadius)
    val base = modifier
        .clip(shape)
        .background(HiGradients.SurfaceFade, shape)
        .border(1.dp, HiColors.Line, shape)
    val clickable = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    Column(
        modifier = base.then(clickable).padding(16.dp),
        content = content
    )
}

@Composable
fun HiButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    if (enabled) {
        PressableBox(
            onClick = onClick,
            modifier = modifier.heightIn(min = HiDims.Touch),
            shape = PillShape,
            brush = HiGradients.AccentHorizontal,
            glowColor = HiColors.Accent,
            pressedScale = 0.95f,
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = HiType.Label,
                color = HiColors.OnPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
        }
    } else {
        Box(
            modifier = modifier
                .heightIn(min = HiDims.Touch)
                .clip(PillShape)
                .background(HiColors.Primary.copy(alpha = 0.35f), PillShape)
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = HiType.Label,
                color = HiColors.OnPrimary.copy(alpha = 0.6f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun HiOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .heightIn(min = HiDims.Touch)
            .clip(PillShape)
            .background(Color.Transparent, PillShape)
            .border(1.dp, HiColors.Line, PillShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = HiType.Label,
            color = HiColors.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun HiIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = HiColors.TextPrimary,
    size: Dp = HiDims.Touch,
    iconSize: Dp = 24.dp
) {
    PressableBox(
        onClick = onClick,
        modifier = modifier.size(size),
        shape = CircleShape,
        brush = null,
        solidColor = null,
        glowColor = null,
        pressedScale = 0.90f,
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun BadgeHiRes(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(PillShape)
            .background(HiColors.Accent, PillShape)
            .padding(horizontal = 8.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = "HI-RES", style = HiType.Label, color = HiColors.OnPrimary)
    }
}

@Composable
fun HiBadge(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(PillShape)
            .background(HiColors.Background, PillShape)
            .border(1.dp, HiColors.Line, PillShape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, style = HiType.Label, color = HiColors.TextSecondary)
    }
}

@Composable
fun HiSectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(text = text, style = HiType.Title, color = HiColors.TextPrimary, modifier = modifier)
}

@Composable
fun HiEmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(HiDims.ScreenPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(HiDims.Grid)
    ) {
        Icon(
            imageVector = Icons.Outlined.MusicNote,
            contentDescription = null,
            tint = HiColors.TextSecondary,
            modifier = Modifier.size(48.dp)
        )
        Text(
            text = title,
            style = HiType.Title,
            color = HiColors.TextPrimary,
            textAlign = TextAlign.Center
        )
        Text(
            text = message,
            style = HiType.Small,
            color = HiColors.TextSecondary,
            textAlign = TextAlign.Center
        )
        if (actionText != null && onAction != null) {
            Box(modifier = Modifier.padding(top = HiDims.Grid)) {
                HiButton(text = actionText, onClick = onAction)
            }
        }
    }
}

@Composable
fun HiErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(HiDims.ScreenPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(HiDims.Grid)
    ) {
        Icon(
            imageVector = Icons.Outlined.ErrorOutline,
            contentDescription = null,
            tint = HiColors.Error,
            modifier = Modifier.size(48.dp)
        )
        Text(
            text = "Terjadi kesalahan",
            style = HiType.Title,
            color = HiColors.TextPrimary,
            textAlign = TextAlign.Center
        )
        Text(
            text = message,
            style = HiType.Small,
            color = HiColors.TextSecondary,
            textAlign = TextAlign.Center
        )
        Box(modifier = Modifier.padding(top = HiDims.Grid)) {
            HiButton(text = "Coba lagi", onClick = onRetry)
        }
    }
}

@Composable
fun HiSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Cari lagu atau artis"
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = HiDims.Touch),
        singleLine = true,
        textStyle = HiType.Body,
        shape = RoundedCornerShape(HiDims.FieldRadius),
        placeholder = {
            Text(
                text = placeholder,
                style = HiType.Body,
                color = HiColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                tint = HiColors.TextSecondary
            )
        },
        trailingIcon = if (query.isNotEmpty()) {
            {
                HiIconButton(
                    icon = Icons.Outlined.Close,
                    contentDescription = "Hapus pencarian",
                    onClick = { onQueryChange("") },
                    tint = HiColors.TextSecondary,
                    size = HiDims.Touch,
                    iconSize = 20.dp
                )
            }
        } else {
            null
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = HiColors.Surface,
            unfocusedContainerColor = HiColors.Surface,
            disabledContainerColor = HiColors.Surface,
            focusedBorderColor = HiColors.Line,
            unfocusedBorderColor = HiColors.Line,
            disabledBorderColor = HiColors.Line,
            focusedTextColor = HiColors.TextPrimary,
            unfocusedTextColor = HiColors.TextPrimary,
            cursorColor = HiColors.Accent,
            focusedPlaceholderColor = HiColors.TextSecondary,
            unfocusedPlaceholderColor = HiColors.TextSecondary,
            focusedLeadingIconColor = HiColors.TextSecondary,
            unfocusedLeadingIconColor = HiColors.TextSecondary,
            focusedTrailingIconColor = HiColors.TextSecondary,
            unfocusedTrailingIconColor = HiColors.TextSecondary
        )
    )
}

@Composable
fun MiniPlayer(
    title: String,
    artist: String,
    isPlaying: Boolean,
    progress: Float,
    onToggle: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(
            durationMillis = motionMs(HiMotion.Normal),
            easing = HiMotion.EaseOut
        ),
        label = "miniProgress"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(HiGradients.SurfaceFade)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(HiGradients.AccentHorizontal)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = HiDims.ScreenPadding, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = HiType.Body,
                    color = HiColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = artist,
                    style = HiType.Small,
                    color = HiColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(modifier = Modifier.width(HiDims.Grid)) {}
            HiIconButton(
                icon = if (isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                contentDescription = if (isPlaying) "Jeda" else "Putar",
                onClick = onToggle
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(HiColors.Line)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction = animatedProgress)
                    .height(2.dp)
                    .background(HiGradients.AccentHorizontal)
            )
        }
    }
}

@Composable
fun HiChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    PressableBox(
        onClick = onClick,
        modifier = modifier.heightIn(min = HiDims.Touch),
        shape = PillShape,
        brush = if (selected) HiGradients.AccentHorizontal else null,
        solidColor = if (selected) null else HiColors.Background,
        glowColor = if (selected) HiColors.Accent else HiColors.Line,
        pressedScale = 0.95f,
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = HiType.Label,
            color = if (selected) HiColors.OnPrimary else HiColors.TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}
