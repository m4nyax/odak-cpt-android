package com.salyasumukogullari.odakcpt.util

import android.util.Log
import com.salyasumukogullari.odakcpt.BuildConfig

/**
 * Güvenli Debug Log Yardımcısı (KVKK uyumlu):
 * Yalnızca Debug derlemelerinde yazar; kullanıcı verisi veya PIN içermez.
 */
object AppLog {
    fun w(tag: String, message: String, throwable: Throwable? = null) {
        if (BuildConfig.DEBUG) {
            if (throwable != null) Log.w("OdakCPT/$tag", message, throwable)
            else Log.w("OdakCPT/$tag", message)
        }
    }

    fun d(tag: String, message: String) {
        if (BuildConfig.DEBUG) {
            Log.d("OdakCPT/$tag", message)
        }
    }
}
