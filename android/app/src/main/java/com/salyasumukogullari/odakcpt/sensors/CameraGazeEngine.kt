package com.salyasumukogullari.odakcpt.sensors

import android.content.Context
import android.os.SystemClock
import android.util.Size
import androidx.annotation.OptIn
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.salyasumukogullari.odakcpt.util.AppLog
import java.util.concurrent.Executors
import kotlin.math.abs

/**
 * İsteğe Bağlı, %100 Cihaz İçi Ön Kamera Baş-Dönüşü / Ekrandan Kopma İzleyici.
 * - Tek monotonik saat tabanı: SystemClock.uptimeMillis() (NTP saat kaymasından etkilenmez).
 * - Sıfır görüntü/video kaydı, sıfır bulut yüklemesi.
 */
class CameraGazeEngine(private val context: Context) {

    private val executor = Executors.newSingleThreadExecutor()
    private val detector = FaceDetection.getClient(
        FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
            .build()
    )

    private var cameraProvider: ProcessCameraProvider? = null
    private var startUptimeMs = 0L
    private val calYaw = mutableListOf<Float>()
    private val calPitch = mutableListOf<Float>()
    private var baselineYaw = 0f
    private var baselinePitch = 0f
    private var calibrated = false

    private var totalFrames = 0
    private var offScreenFrames = 0
    private var headTurnEvents = 0
    private var currentlyOffScreen = false

    @OptIn(ExperimentalGetImage::class)
    fun start(lifecycleOwner: LifecycleOwner) {
        stop()
        startUptimeMs = SystemClock.uptimeMillis()
        calYaw.clear()
        calPitch.clear()
        calibrated = false
        totalFrames = 0
        offScreenFrames = 0
        headTurnEvents = 0
        currentlyOffScreen = false

        val future = ProcessCameraProvider.getInstance(context)
        future.addListener({
            try {
                val provider = future.get()
                cameraProvider = provider

                val analysis = ImageAnalysis.Builder()
                    .setTargetResolution(Size(480, 360))
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()

                analysis.setAnalyzer(executor) { imageProxy ->
                    val mediaImage = imageProxy.image
                    if (mediaImage != null) {
                        val input = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
                        detector.process(input)
                            .addOnSuccessListener { faces ->
                                processFaceResult(faces.firstOrNull()?.headEulerAngleY, faces.firstOrNull()?.headEulerAngleX)
                            }
                            .addOnCompleteListener {
                                imageProxy.close()
                            }
                    } else {
                        imageProxy.close()
                    }
                }

                provider.unbindAll()
                provider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_FRONT_CAMERA, analysis)
            } catch (e: Exception) {
                AppLog.w("CameraGaze", "Ön kamera başlatılamadı", e)
            }
        }, ContextCompat.getMainExecutor(context))
    }

    private fun processFaceResult(yaw: Float?, pitch: Float?) {
        val elapsed = SystemClock.uptimeMillis() - startUptimeMs
        if (!calibrated && elapsed < 3000L) {
            if (yaw != null && pitch != null) {
                calYaw.add(yaw)
                calPitch.add(pitch)
            }
            return
        }
        if (!calibrated) {
            baselineYaw = if (calYaw.isNotEmpty()) calYaw.average().toFloat() else 0f
            baselinePitch = if (calPitch.isNotEmpty()) calPitch.average().toFloat() else 0f
            calibrated = true
        }

        totalFrames++
        val isOff = if (yaw == null || pitch == null) {
            true
        } else {
            abs(yaw - baselineYaw) > 18f || abs(pitch - baselinePitch) > 16f
        }

        if (isOff) {
            offScreenFrames++
            if (!currentlyOffScreen) {
                headTurnEvents++
                currentlyOffScreen = true
            }
        } else {
            currentlyOffScreen = false
        }
    }

    fun stop() {
        try {
            cameraProvider?.unbindAll()
        } catch (e: Exception) {
            AppLog.w("CameraGaze", "Kamera kapatma hatası", e)
        }
    }

    fun getSummary(): Triple<Int, Int, Int> = Triple(totalFrames, offScreenFrames, headTurnEvents)
}
