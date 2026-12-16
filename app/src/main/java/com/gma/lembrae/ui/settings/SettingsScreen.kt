package com.gma.lembrae.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.gma.lembrae.audio.AppAudio
import com.gma.lembrae.audio.SoundEffect
import com.gma.lembrae.ui.theme.LocalDimensions

@Composable
fun SettingsScreen() {
    val dimensions = LocalDimensions.current
    val audio = AppAudio.get(LocalContext.current)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(dimensions.spacingStandard),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Configurações",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onPrimary
        )

        VolumeSlider(
            label = "Volume da música",
            value = audio.musicVolume,
            onValueChange = audio::updateMusicVolume,
            onValueChangeFinished = audio::savePreferences
        )
        VolumeSlider(
            label = "Volume dos efeitos",
            value = audio.effectsVolume,
            onValueChange = audio::updateEffectsVolume,
            onValueChangeFinished = {
                audio.savePreferences()
                audio.play(SoundEffect.FLIP)
            }
        )
    }
}

@Composable
private fun VolumeSlider(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().padding(top = 24.dp)) {
        Text(
            text = "$label: ${(value * 100).toInt()}%",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onPrimary
        )
        Slider(
            value = value,
            onValueChange = onValueChange,
            onValueChangeFinished = onValueChangeFinished,
            valueRange = 0f..1f,
            modifier = Modifier.semantics { contentDescription = label }
        )
    }
}
