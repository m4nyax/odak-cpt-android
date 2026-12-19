package com.salyasumukogullari.odakcpt.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.SystemClock
import com.salyasumukogullari.odakcpt.model.MountMode
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sqrt

/**
 * Sprint 3 — 50 Hz (SENSOR_DELAY_GAME) İvmeölçer & Jiroskop Motor Huzursuzluk Motoru.
 * - Android 12+ HIGH_SAMPLING_RATE_SENSORS izni gerektirmez.
 * - Her ekran dokunuşunun ±150 ms çevresini maskeler (dokunma darbesini huzursuzluk sanmaz).
 * - Dalga formu çarpıklığı (skewness) ve yön değişimi frekansı hesaplar.
 */
class SensorTelemetryEngine(context: Context) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_LINEAR_ACCELERATION)
        ?: sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private var active = false
    private var startUptimeMs = 0L
    private var lastTapUptimeMs = -1000L
    private var mountMode = MountMode.DESK_STAND

    private val xSamples = mutableListOf<Double>()
    private val magSamples = mutableListOf<Double>()
    private var lastSign = 0
    private var directionReversals = 0

    fun start(mode: MountMode) {
        stop()
        mountMode = mode
        xSamples.clear()
        magSamples.clear()
        directionReversals = 0
        lastSign = 0
        startUptimeMs = SystemClock.uptimeMillis()
        active = true
        accelSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    fun markTapImpulse(tapUptimeMs: Long) {
        lastTapUptimeMs = tapUptimeMs
    }

    fun stop() {
        if (active) {
            sensorManager.unregisterListener(this)
            active = false
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (!active || event == null) return
        val now = SystemClock.uptimeMillis()
        // Dokunma anının ±150 ms çevresini maskele
        if (abs(now - lastTapUptimeMs) <= 150L) return

        val ax = event.values[0].toDouble()
        val ay = event.values[1].toDouble()
        val az = event.values[2].toDouble()
        val mag = sqrt(ax * ax + ay * ay + az * az)

        synchronized(xSamples) {
            if (xSamples.size < 40_000) {
                xSamples.add(ax)
                magSamples.add(mag)
                val sign = if (ax > 0.12) 1 else if (ax < -0.12) -1 else 0
                if (sign != 0 && lastSign != 0 && sign != lastSign) {
                    directionReversals++
                }
                if (sign != 0) lastSign = sign
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    fun buildMetrics(): Triple<Double, Double, Double> {
        val elapsedMin = ((SystemClock.uptimeMillis() - startUptimeMs) / 60_000.0).coerceAtLeast(0.05)
        synchronized(xSamples) {
            if (xSamples.size < 10) return Triple(0.0, 0.0, 0.0)
            val meanX = xSamples.average()
            val sdX = sqrt(xSamples.map { (it - meanX).pow(2) }.average()).coerceAtLeast(0.001)
            val skewX = xSamples.map { ((it - meanX) / sdX).pow(3) }.average()
            val meanMag = magSamples.average()
            val scale = if (mountMode == MountMode.HANDHELD) 12.0 else 35.0
            val restlessness = (meanMag * scale).coerceIn(0.0, 100.0)
            val revPerMin = directionReversals / elapsedMin
            return Triple(restlessness, abs(skewX), revPerMin)
        }
    }
}
