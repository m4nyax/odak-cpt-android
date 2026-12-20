package com.salyasumukogullari.odakcpt.engine

import android.content.Context
import android.media.MediaPlayer
import com.salyasumukogullari.odakcpt.R
import com.salyasumukogullari.odakcpt.util.AppLog

enum class AmbientChannel(val label: String, val resId: Int) {
    BROWN_NOISE("Kahverengi Gürültü", R.raw.ambient_brown_noise),
    PINK_NOISE("Pembe Gürültü", R.raw.ambient_pink_noise),
    WHITE_NOISE("Beyaz Gürültü", R.raw.ambient_white_noise),
    SOFT_RAIN("Hafif Yağmur", R.raw.ambient_soft_rain)
}

/**
 * Odak v2.0.0 — Çevrimdışı 4 Kanallı Odak Ses Mikseri.
 * Gömülü 44.1 kHz kesintisiz (loopable) WAV kanallarını bağımsız ses seviyeleriyle oynatır.
 */
class AmbientSoundMixer(private val context: Context) {
    private val players = mutableMapOf<AmbientChannel, MediaPlayer>()
    private val volumes = mutableMapOf<AmbientChannel, Float>().apply {
        AmbientChannel.entries.forEach { put(it, 0f) }
    }

    fun getVolume(channel: AmbientChannel): Float = volumes[channel] ?: 0f

    fun setVolume(channel: AmbientChannel, vol: Float) {
        val v = vol.coerceIn(0f, 1f)
        volumes[channel] = v
        val existing = players[channel]
        if (v <= 0.01f) {
            runCatching {
                existing?.pause()
                existing?.setVolume(0f, 0f)
            }
            return
        }
        val mp = existing ?: createPlayer(channel) ?: return
        runCatching {
            mp.setVolume(v, v)
            if (!mp.isPlaying) mp.start()
        }.onFailure { err ->
            AppLog.w("AmbientSoundMixer", "${channel.name} oynatılamadı: ${err.message}")
        }
    }

    private fun createPlayer(channel: AmbientChannel): MediaPlayer? {
        return runCatching {
            MediaPlayer.create(context, channel.resId)?.apply {
                isLooping = true
                setVolume(0f, 0f)
                players[channel] = this
            }
        }.getOrNull()
    }

    fun stopAll() {
        AmbientChannel.entries.forEach { setVolume(it, 0f) }
    }

    fun release() {
        players.values.forEach { mp ->
            runCatching {
                if (mp.isPlaying) mp.stop()
                mp.release()
            }
        }
        players.clear()
    }
}
