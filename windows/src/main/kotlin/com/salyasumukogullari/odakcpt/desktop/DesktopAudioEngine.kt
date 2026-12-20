package com.salyasumukogullari.odakcpt.desktop

import java.io.BufferedInputStream
import java.util.concurrent.ConcurrentHashMap
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip
import javax.sound.sampled.FloatControl
import kotlin.math.PI
import kotlin.math.log10
import kotlin.math.sin

/**
 * Odak v2.1.0 Windows — Gömülü JAR WAV Ses Motoru (20 Stüdyo Sesi + Yaş Eşleşmeli & Özel Havuz + Oyun Geri Bildirim Tonları).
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

    fun playAgeMatchedRandom(isChildPack: Boolean) {
        val pool = DesktopAudio.entries.filter { it.childFocused == isChildPack }.ifEmpty { DesktopAudio.entries }
        play(pool.random())
    }

    fun playFromCustomPool(pool: List<DesktopAudio>) {
        if (pool.isEmpty()) playRandom() else play(pool.random())
    }

    fun playFeedbackTone(positive: Boolean) {
        val v = volume.coerceIn(0.15f, 1f)
        Thread {
            runCatching {
                val sampleRate = 22050f
                val durationMs = if (positive) 95 else 150
                val count = (sampleRate * durationMs / 1000f).toInt()
                val buf = ByteArray(count * 2)
                val freqStart = if (positive) 740.0 else 260.0
                val freqEnd = if (positive) 980.0 else 190.0
                for (i in 0 until count) {
                    val t = i.toDouble() / count
                    val freq = freqStart + (freqEnd - freqStart) * t
                    val env = sin(PI * t) * 0.35 * v
                    val sample = (sin(2.0 * PI * freq * i / sampleRate) * env * Short.MAX_VALUE).toInt().toShort()
                    buf[i * 2] = (sample.toInt() and 0xFF).toByte()
                    buf[i * 2 + 1] = ((sample.toInt() shr 8) and 0xFF).toByte()
                }
                val format = AudioFormat(sampleRate, 16, 1, true, false)
                val line = AudioSystem.getSourceDataLine(format)
                line.open(format)
                line.start()
                line.write(buf, 0, buf.size)
                line.drain()
                line.close()
            }
        }.apply { isDaemon = true; start() }
    }
}
