package com.gma.lembrae

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.gma.lembrae.audio.AppAudio
import com.gma.lembrae.navigation.AppNavigation
import com.gma.lembrae.ui.theme.AppTheme

class AppActivity : ComponentActivity() {
    private val audio by lazy { AppAudio.get(this) }

    override fun onStart() {
        super.onStart()
        audio.startMusic()
    }

    override fun onStop() {
        audio.pauseMusic()
        audio.savePreferences()
        super.onStop()
    }

    override fun onDestroy() {
        if (isFinishing) audio.release()
        super.onDestroy()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        WindowCompat.getInsetsController(
            window,
            window.decorView
        ).apply {
            hide(WindowInsetsCompat.Type.systemBars())

            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }

        setContent {
            AppTheme {
                Surface (
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    AppNavigation()
                }
            }
        }
    }
}