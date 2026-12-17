package com.gma.lembrae.ui.settings

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gma.lembrae.audio.AppAudio
import com.gma.lembrae.audio.SoundEffect

private val Orange = Color(0xFFFF9F2E)

@Composable
fun SettingsScreen() {
    val audio = AppAudio.get(LocalContext.current)
    val shape = RoundedCornerShape(28.dp)
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.onPrimary, shape)
                .border(2.dp, colors.primary, shape)
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            VolumeControl(
                icon = Icons.Default.MusicNote,
                iconBackground = colors.primary,
                title = "Música de fundo",
                subtitle = "A musiquinha enquanto joga",
                value = audio.musicVolume,
                onValueChange = audio::updateMusicVolume,
                onValueChangeFinished = audio::savePreferences
            )

            DashedDivider(modifier = Modifier.padding(vertical = 20.dp))

            VolumeControl(
                icon = Icons.Default.Notifications,
                iconBackground = Orange,
                title = "Efeitos sonoros",
                subtitle = "Virar, acertar e comemorar",
                value = audio.effectsVolume,
                onValueChange = audio::updateEffectsVolume,
                onValueChangeFinished = {
                    audio.savePreferences()
                    audio.play(SoundEffect.FLIP)
                }
            )
        }
    }
}

@Composable
private fun VolumeControl(
    icon: ImageVector,
    iconBackground: Color,
    title: String,
    subtitle: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(iconBackground, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.primary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.secondary
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "${(value * 100).toInt()}%",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = colors.primary,
                modifier = Modifier
                    .background(Color.White, RoundedCornerShape(50))
                    .border(2.dp, colors.secondary, RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        VolumeTrack(
            value = value,
            label = title,
            onValueChange = onValueChange,
            onValueChangeFinished = onValueChangeFinished,
            primary = MaterialTheme.colorScheme.primary
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            EdgeLabel(icon = Icons.Default.VolumeOff, text = "sem som", iconFirst = true)
            EdgeLabel(icon = Icons.Default.VolumeUp, text = "alto", iconFirst = false)
        }
    }
}

@Composable
private fun EdgeLabel(icon: ImageVector, text: String, iconFirst: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (iconFirst) EdgeIcon(icon)
        Text(
            text = text,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        if (!iconFirst) EdgeIcon(icon)
    }
}

@Composable
private fun EdgeIcon(icon: ImageVector) {
    Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.secondary,
        modifier = Modifier.size(16.dp)
    )
}

@Composable
private fun DashedDivider(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(2.dp)
    ) {
        drawLine(
            color = colors.secondary,
            start = Offset(0f, size.height / 2),
            end = Offset(size.width, size.height / 2),
            strokeWidth = 2.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(14.dp.toPx(), 10.dp.toPx()))
        )
    }
}
