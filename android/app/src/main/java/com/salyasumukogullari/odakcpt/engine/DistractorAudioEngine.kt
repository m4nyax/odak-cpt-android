package com.salyasumukogullari.odakcpt.engine

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.salyasumukogullari.odakcpt.R
import com.salyasumukogullari.odakcpt.model.AudioDistractorType
import com.salyasumukogullari.odakcpt.util.AppLog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.ConcurrentHashMap

/**
 * Odak-CPT v1.0.0 — Düşük Gecikmeli Stüdyo WAV Ses Motoru (20 Ses).
 * - Tüm sesler 44.1 kHz, 16-bit PCM, RMS dengeli (-15 dBFS civarı) ve peak-limited (-1.0 dBFS)
 *   olarak app/src/main/res/raw/distractor_*.wav içine gömülüdür.
 * - Çalışma zamanında CPU'da sentez yapılmaz; açılışta doğrudan SoundPool'a ön yüklenir.
 * - SoundPool henüz hazır değilse veya streamId == 0 dönerse otomatik AudioTrack yedeği devreye girer.
 */
class DistractorAudioEngine(
    private val context: Context,
    private val scope: CoroutineScope
) {
    private val sampleRate = 44100

    @Volatile
    var distractorVolume: Float = 0.92f

    @Volatile
    var vibrationEnabled: Boolean = true

    private val soundIds = ConcurrentHashMap<AudioDistractorType, Int>()
    private val loadedIds = ConcurrentHashMap.newKeySet<Int>()
    private val rawPcmFallback = ConcurrentHashMap<AudioDistractorType, ShortArray>()

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(6)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    @Volatile
    private var isReleased = false

    private fun rawResId(type: AudioDistractorType): Int = when (type) {
        AudioDistractorType.GONG_STRIKE -> R.raw.distractor_gong_strike
        AudioDistractorType.BOWLING_CRASH -> R.raw.distractor_bowling_crash
        AudioDistractorType.BIRD_FLOCK -> R.raw.distractor_bird_flock
        AudioDistractorType.AIRPLANE_FLYBY -> R.raw.distractor_airplane_flyby
        AudioDistractorType.CARTOON_BOING -> R.raw.distractor_cartoon_boing
        AudioDistractorType.SCHOOL_BELL -> R.raw.distractor_school_bell
        AudioDistractorType.METEOR_WHOOSH -> R.raw.distractor_meteor_whoosh
        AudioDistractorType.BALLOON_POP -> R.raw.distractor_balloon_pop
        AudioDistractorType.FIREWORK_BOOM -> R.raw.distractor_firework_boom
        AudioDistractorType.DOG_BARK -> R.raw.distractor_dog_bark
        AudioDistractorType.BABY_CRY -> R.raw.distractor_baby_cry
        AudioDistractorType.CAR_BRAKE_HORN -> R.raw.distractor_car_brake_horn
        AudioDistractorType.POLICE_SIREN -> R.raw.distractor_police_siren
        AudioDistractorType.DOOR_KNOCK -> R.raw.distractor_door_knock
        AudioDistractorType.PHONE_NOTIFY -> R.raw.distractor_phone_notify
        AudioDistractorType.PHONE_RING -> R.raw.distractor_phone_ring
        AudioDistractorType.RADAR_PING -> R.raw.distractor_radar_ping
        AudioDistractorType.FOOTSTEPS_RUN -> R.raw.distractor_footsteps_run
        AudioDistractorType.CAMERA_SHUTTER -> R.raw.distractor_camera_shutter
        AudioDistractorType.CONFETTI_POP -> R.raw.distractor_confetti_pop
    }

    init {
        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) {
                loadedIds.add(sampleId)
            } else {
                AppLog.w("DistractorAudioEngine", "SoundPool yükleme hatası (sampleId=$sampleId, status=$status)")
            }
        }
        preloadAll()
    }

    private fun preloadAll() {
        scope.launch(Dispatchers.IO) {
            AudioDistractorType.entries.forEach { type ->
                if (isReleased) return@launch
                val resId = rawResId(type)
                runCatching {
                    val sid = soundPool.load(context, resId, 1)
                    if (sid > 0) soundIds[type] = sid
                }.onFailure { err ->
                    AppLog.w("DistractorAudioEngine", "${type.name} SoundPool yüklenemedi: ${err.message}")
                }
            }
        }
    }

    fun play(type: AudioDistractorType) {
        if (isReleased) return
        val vol = distractorVolume.coerceIn(0f, 1f)
        if (type == AudioDistractorType.PHONE_NOTIFY && vibrationEnabled) {
            triggerShortVibration()
        }
        if (vol <= 0.01f) return

        val sid = soundIds[type]
        if (sid != null && loadedIds.contains(sid)) {
            val streamId = runCatching {
                soundPool.play(sid, vol, vol, 1, 0, 1.0f)
            }.getOrDefault(0)
            if (streamId != 0) return
        }
        // Zero-drop fallback via AudioTrack reading raw WAV PCM bytes
        playViaAudioTrack(type, vol)
    }

    private fun playViaAudioTrack(type: AudioDistractorType, vol: Float) {
        scope.launch(Dispatchers.IO) {
            if (isReleased) return@launch
            val pcm = rawPcmFallback.getOrPut(type) { readWavPcm(rawResId(type)) }
            if (pcm.isEmpty()) return@launch
            runCatching {
                val byteLen = pcm.size * 2
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setSampleRate(sampleRate)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(byteLen.coerceAtLeast(4096))
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.setVolume(vol)
                track.play()
                val durMs = (pcm.size * 1000L) / sampleRate + 150L
                delay(durMs)
                track.stop()
                track.release()
            }.onFailure { err ->
                AppLog.w("DistractorAudioEngine", "AudioTrack yedeği başarısız (${type.name}): ${err.message}")
            }
        }
    }

    private fun readWavPcm(resId: Int): ShortArray {
        return runCatching {
            val bytes = context.resources.openRawResource(resId).use { it.readBytes() }
            if (bytes.size <= 44) return ShortArray(0)
            // Standard 44-byte PCM WAV header
            val pcmCount = (bytes.size - 44) / 2
            val out = ShortArray(pcmCount)
            ByteBuffer.wrap(bytes, 44, pcmCount * 2).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(out)
            out
        }.getOrDefault(ShortArray(0))
    }

    private fun triggerShortVibration() {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator?.vibrate(VibrationEffect.createOneShot(180L, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                val v = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                v?.vibrate(VibrationEffect.createOneShot(180L, VibrationEffect.DEFAULT_AMPLITUDE))
            }
        }
    }

    fun release() {
        if (isReleased) return
        isReleased = true
        runCatching {
            soundPool.release()
        }
        soundIds.clear()
        loadedIds.clear()
        rawPcmFallback.clear()
    }

    fun playSpecific(type: AudioDistractorType) {
        play(type)
    }

    fun playAgeMatchedRandom(childFocused: Boolean) {
        val pool = AudioDistractorType.entries.filter { it.childFocused == childFocused }
        val chosen = if (pool.isNotEmpty()) pool.random() else AudioDistractorType.entries.random()
        play(chosen)
    }

    fun playFromCustomPool(pool: Collection<AudioDistractorType>) {
        if (pool.isEmpty()) return
        play(pool.random())
    }

    fun playFeedbackTone(success: Boolean) {
        if (isReleased) return
        val vol = (distractorVolume * 0.55f).coerceIn(0f, 1f)
        if (vol <= 0.01f) return
        scope.launch(Dispatchers.IO) {
            runCatching {
                val freq = if (success) 880.0 else 280.0
                val durS = if (success) 0.09 else 0.14
                val count = (sampleRate * durS).toInt()
                val pcm = ShortArray(count) { i ->
                    val t = i.toDouble() / sampleRate
                    val env = kotlin.math.exp(-16.0 * t)
                    (kotlin.math.sin(2.0 * Math.PI * freq * t) * env * 18000.0).toInt().toShort()
                }
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setSampleRate(sampleRate)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes((pcm.size * 2).coerceAtLeast(2048))
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.setVolume(vol)
                track.play()
                delay((durS * 1000).toLong() + 40L)
                track.stop()
                track.release()
            }
        }
    }
}
