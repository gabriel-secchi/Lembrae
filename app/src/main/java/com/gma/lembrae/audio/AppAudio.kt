package com.gma.lembrae.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import com.gma.lembrae.R

enum class SoundEffect { FLIP, MATCH, MISMATCH, CONGRATULATIONS }

/**
 * Único ponto de áudio do app (singleton de processo), para que girar a tela
 * ou navegar nunca crie uma segunda música.
 */
class AppAudio private constructor(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var musicVolume by mutableFloatStateOf(prefs.getFloat(KEY_MUSIC, DEFAULT_MUSIC))
        private set
    var effectsVolume by mutableFloatStateOf(prefs.getFloat(KEY_EFFECTS, DEFAULT_EFFECTS))
        private set

    private var musicPlayer: MediaPlayer? = null
    private var nextMusicPlayer: MediaPlayer? = null
    private var soundPool: SoundPool? = null
    private val soundIds = mutableMapOf<SoundEffect, Int>()
    private val loadedSounds = mutableSetOf<Int>()

    fun updateMusicVolume(volume: Float) {
        musicVolume = volume.coerceIn(0f, 1f)
        musicPlayer?.setVolume(musicVolume, musicVolume)
        nextMusicPlayer?.setVolume(musicVolume, musicVolume)
    }

    fun updateEffectsVolume(volume: Float) {
        effectsVolume = volume.coerceIn(0f, 1f)
    }

    fun savePreferences() {
        prefs.edit()
            .putFloat(KEY_MUSIC, musicVolume)
            .putFloat(KEY_EFFECTS, effectsVolume)
            .apply()
    }

    fun startMusic() {
        val player = musicPlayer ?: createMusicPlayer().also {
            musicPlayer = it
            nextMusicPlayer = createMusicPlayer().also { next -> it.setNextMediaPlayer(next) }
        }
        player.setVolume(musicVolume, musicVolume)
        if (!player.isPlaying) player.start()
        if (soundPool == null) soundPool = createSoundPool()
    }

    fun pauseMusic() {
        musicPlayer?.takeIf { it.isPlaying }?.pause()
    }

    fun release() {
        musicPlayer?.release()
        musicPlayer = null
        nextMusicPlayer?.release()
        nextMusicPlayer = null
        soundPool?.release()
        soundPool = null
        soundIds.clear()
        loadedSounds.clear()
    }

    fun play(effect: SoundEffect) {
        val volume = effectsVolume
        if (volume <= 0f) return
        val pool = soundPool ?: createSoundPool().also { soundPool = it }
        val id = soundIds[effect] ?: return
        if (id in loadedSounds) pool.play(id, volume, volume, 1, 0, 1f)
    }

    private fun createMusicPlayer(): MediaPlayer =
        MediaPlayer.create(appContext, R.raw.musica_fundo).apply {
            setVolume(musicVolume, musicVolume)
            setOnCompletionListener { finished -> advanceMusic(finished) }
        }

    // Dois players encadeados: o próximo já está preparado e entra sem intervalo
    private fun advanceMusic(finished: MediaPlayer) {
        if (finished !== musicPlayer) return
        val playing = nextMusicPlayer ?: return
        finished.release()
        musicPlayer = playing
        nextMusicPlayer = createMusicPlayer().also { playing.setNextMediaPlayer(it) }
    }

    private fun createSoundPool(): SoundPool {
        val pool = SoundPool.Builder()
            .setMaxStreams(4)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .build()
        pool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) loadedSounds.add(sampleId)
        }
        soundIds[SoundEffect.FLIP] = pool.load(appContext, R.raw.efeito_virar, 1)
        soundIds[SoundEffect.MATCH] = pool.load(appContext, R.raw.efeito_acerto, 1)
        soundIds[SoundEffect.MISMATCH] = pool.load(appContext, R.raw.efeito_erro, 1)
        soundIds[SoundEffect.CONGRATULATIONS] = pool.load(appContext, R.raw.efeito_parabens, 1)
        return pool
    }

    companion object {
        private const val PREFS_NAME = "lembrae_audio"
        private const val KEY_MUSIC = "music_volume"
        private const val KEY_EFFECTS = "effects_volume"
        private const val DEFAULT_MUSIC = 0.5f
        private const val DEFAULT_EFFECTS = 0.8f

        @Volatile
        private var instance: AppAudio? = null

        fun get(context: Context): AppAudio =
            instance ?: synchronized(this) {
                instance ?: AppAudio(context).also { instance = it }
            }
    }
}
