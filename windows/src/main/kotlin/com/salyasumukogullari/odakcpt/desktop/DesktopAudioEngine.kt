package com.salyasumukogullari.odakcpt.desktop

import java.io.BufferedInputStream
import java.util.concurrent.ConcurrentHashMap
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip
import javax.sound.sampled.FloatControl
import kotlin.math.log10

/**
 * Odak-CPT v1.0.0 Windows — Gömülü JAR WAV Ses Motoru (20 Stüdyo Sesi).
 * Tüm WAV dosyaları src/main/resources/audio/ içinden belleğe alınır;
 * harici klasör bağımlılığı veya disk gecikmesi yoktur.
 */
class DesktopAudioEngine {
    @Volatile
    var volume: Float = 0.85f

    private val rawBytes = ConcurrentHashMap<DesktopAudio, ByteArray>()

    init {
        Thread {
            DesktopAudio.entries.forEach { audio ->
                runCatching {
                    val stream = javaClass.getResourceAsStream("/audio/${audio.fileName}")
                    if (stream != null) {
                        rawBytes[audio] = stream.use { it.readBytes() }
                    }
                }
            }
        }.apply { isDaemon = true; start() }
    }

    fun play(audio: DesktopAudio) {
        val v = volume.coerceIn(0f, 1f)
        if (v <= 0.01f) return
        Thread {
            runCatching {
                val bytes = rawBytes[audio]
                    ?: javaClass.getResourceAsStream("/audio/${audio.fileName}")?.use { it.readBytes() }
                    ?: return@runCatching
                val ais = AudioSystem.getAudioInputStream(BufferedInputStream(bytes.inputStream()))
                val clip: Clip = AudioSystem.getClip()
                clip.open(ais)
                if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                    val gainCtrl = clip.getControl(FloatControl.Type.MASTER_GAIN) as FloatControl
                    val dB = (20.0 * log10(v.coerceAtLeast(0.001f).toDouble())).toFloat()
                        .coerceIn(gainCtrl.minimum, gainCtrl.maximum)
                    gainCtrl.value = dB
                }
                clip.addLineListener { ev ->
                    if (ev.type == javax.sound.sampled.LineEvent.Type.STOP) {
                        clip.close()
                    }
                }
                clip.start()
            }
        }.apply { isDaemon = true; start() }
    }

    fun playRandom() {
        play(DesktopAudio.entries.random())
    }
}
