package com.salyasumukogullari.odakcpt.desktop

import java.io.BufferedInputStream
import java.util.concurrent.ConcurrentHashMap
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip
import javax.sound.sampled.FloatControl
import kotlin.math.log10

enum class DesktopAmbientChannel(val label: String, val fileName: String) {
    BROWN_NOISE("Kahverengi Gürültü", "ambient_brown_noise.wav"),
    PINK_NOISE("Pembe Gürültü", "ambient_pink_noise.wav"),
    WHITE_NOISE("Beyaz Gürültü", "ambient_white_noise.wav"),
    SOFT_RAIN("Hafif Yağmur", "ambient_soft_rain.wav")
}

/**
 * Odak v2.0.0 Windows — 4 Kanallı Çevrimdışı Ses Mikseri (JAR'a gömülü kesintisiz loop WAV).
 */
class DesktopAmbientMixer {
    private val clips = ConcurrentHashMap<DesktopAmbientChannel, Clip>()
    private val vols = ConcurrentHashMap<DesktopAmbientChannel, Float>()

    fun getVolume(ch: DesktopAmbientChannel): Float = vols[ch] ?: 0f

    fun setVolume(ch: DesktopAmbientChannel, volume: Float) {
        val v = volume.coerceIn(0f, 1f)
        vols[ch] = v
        val existing = clips[ch]
        if (v <= 0.01f) {
            runCatching { existing?.stop() }
            return
        }
        Thread {
            runCatching {
                val clip = existing ?: openClip(ch) ?: return@runCatching
                if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                    val ctrl = clip.getControl(FloatControl.Type.MASTER_GAIN) as FloatControl
                    val dB = (20.0 * log10(v.coerceAtLeast(0.001f).toDouble())).toFloat()
                        .coerceIn(ctrl.minimum, ctrl.maximum)
                    ctrl.value = dB
                }
                if (!clip.isRunning) {
                    clip.loop(Clip.LOOP_CONTINUOUSLY)
                }
            }
        }.apply { isDaemon = true; start() }
    }

    private fun openClip(ch: DesktopAmbientChannel): Clip? {
        return runCatching {
            val stream = javaClass.getResourceAsStream("/audio/${ch.fileName}") ?: return null
            val bytes = stream.use { it.readBytes() }
            val ais = AudioSystem.getAudioInputStream(BufferedInputStream(bytes.inputStream()))
            val clip = AudioSystem.getClip()
            clip.open(ais)
            clips[ch] = clip
            clip
        }.getOrNull()
    }

    fun stopAll() {
        DesktopAmbientChannel.entries.forEach { setVolume(it, 0f) }
    }

    fun release() {
        clips.values.forEach { runCatching { it.stop(); it.close() } }
        clips.clear()
    }
}
