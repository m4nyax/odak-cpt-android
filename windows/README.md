# Odak-CPT v1.0.0 — Windows Masaüstü (.exe)

**Odak-CPT v1.0.0 (Windows Edition)**, **Salyasümükoğulları Studio**'nun siyah-beyaz monokrom, %100 cihaz içi (sunucusuz / 0 TL) çalışan **Kotlin + Compose Multiplatform Desktop** dikkat ve sürekli performans testi (d-CPT) uygulamasıdır.

> **Tıbbi Sorumluluk Reddi:** Bu uygulama bir **tıbbi tanı aracı değildir**. Yalnızca kişisel dikkat ve odak performansı takip/değerlendirme aracıdır.

## Öne Çıkan Özellikler

- **Otomatik Tam Ekran Test + `F11` Geçişi:** `Space`, `Enter` veya fare tıklamasıyla **`System.nanoTime()`** monotonik saat hassasiyetinde tepki ölçümü.
- **20 Gömülü Stüdyo WAV Sesli Çeldirici + 3D Görsel Katman:** `src/main/resources/audio/` içinde JAR'a gömülü; harici dosya veya ek Java kurulumu gerekmez.
- **Türkçe Karakter Garantili OpenPDF Dışa Aktarım:** Windows TTF font gömme (`segoeui.ttf` / `arial.ttf` / `calibri.ttf` — `ğ, ş, ı, İ, ö, ü, ç`) + yerel **"Farklı Kaydet"** diyaloğu (tekil ve 2 oturumlu karşılaştırmalı PDF).
- **Sunucusuz GitHub Releases OTA Güncelleme:** SemVer karşılaştırma, `.exe` indirme ve SHA-256 doğrulama.
- **%100 Yerel Depolama:** Tüm oturumlar ve ayarlar `%APPDATA%\OdakCPT\` altında tutulur.

## GitHub Actions ile Windows `.exe` ve Portable `.zip` Derleme

`.github/workflows/build-windows.yml`, `windows-latest` runner üzerinde JDK 17 ve Gradle 8.7 ile hem:
- **`Odak-CPT-v1.0.0-Windows-Setup-EXE`** (`jpackage` kurulumlu `.exe`)
- **`Odak-CPT-v1.0.0-Windows-Portable.zip`** (kurulum gerektirmeyen taşınabilir paket)
çıktılarını otomatik üretir.

**Geliştirici:** Muhammed Enes SAYIN — Salyasümükoğulları Studio (`sayinenes66123@gmail.com`)
