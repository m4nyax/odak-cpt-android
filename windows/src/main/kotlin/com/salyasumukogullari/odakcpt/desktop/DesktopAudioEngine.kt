package com.salyasumukogullari.odakcpt.desktop

import java.io.BufferedInputStream
import java.util.concurrent.ConcurrentHashMap
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip
import javax.sound.sampled.FloatControl
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.log10
import kotlin.math.sin
import kotlin.random.Random

/**
 * Odak v2.2.0 Windows — 8D / 8K Uzamsal Stereo WAV Ses Motoru (20 Stereo Klip + Dinamik Pan + Bitiş Gongu).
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

    fun play(audio: DesktopAudio, spatialPan: Float = Random.nextFloat() * 1.4f - 0.7f) {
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
                val clampedPan = spatialPan.coerceIn(-0.85f, 0.85f)
                when {
                    clip.isControlSupported(FloatControl.Type.PAN) -> {
                        val panCtrl = clip.getControl(FloatControl.Type.PAN) as FloatControl
                        panCtrl.value = clampedPan.coerceIn(panCtrl.minimum, panCtrl.maximum)
                    }
                    clip.isControlSupported(FloatControl.Type.BALANCE) -> {
                        val balCtrl = clip.getControl(FloatControl.Type.BALANCE) as FloatControl
                        balCtrl.value = clampedPan.coerceIn(balCtrl.minimum, balCtrl.maximum)
                    }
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

    fun playRandom() = play(DesktopAudio.entries.random())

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

    /**
     * Odaklan / Pomodoro bitişi için yumuşak 2 notalı harmonik çan sesi (C5 → G5).
     */
    fun playCompletionChime() {
        val v = volume.coerceIn(0.35f, 1f)
        Thread {
            runCatching {
                val sr = 44100f
                val durS = 1.25
                val frames = (sr * durS).toInt()
                val buf = ByteArray(frames * 2)
                for (i in 0 until frames) {
                    val t = i / sr.toDouble()
                    val note1 = if (t < 0.75) {
                        val env = exp(-4.2 * t)
                        (sin(2.0 * PI * 523.25 * t) * 0.6 + sin(2.0 * PI * 1046.5 * t) * 0.25) * env
                    } else 0.0
                    val note2 = if (t >= 0.24) {
                        val t2 = t - 0.24
                        val env2 = exp(-3.4 * t2)
                        (sin(2.0 * PI * 783.99 * t2) * 0.6 + sin(2.0 * PI * 1567.98 * t2) * 0.22) * env2
                    } else 0.0
                    val s = ((note1 + note2) * 0.48 * v * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
                    buf[i * 2] = (s.toInt() and 0xFF).toByte()
                    buf[i * 2 + 1] = ((s.toInt() shr 8) and 0xFF).toByte()
                }
                val format = AudioFormat(sr, 16, 1, true, false)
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
