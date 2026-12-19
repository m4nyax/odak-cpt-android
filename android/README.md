# Odak-CPT — Salyasümükoğulları Studio

**Odak-CPT v1.0.0**, dikkat, zamanlama, dürtüsellik ve çeldirici dayanıklılığını cihaz içinde ölçmeye ve takip etmeye odaklanan, siyah-beyaz monokrom arayüzlü bir Android (**Kotlin + Jetpack Compose**) uygulamasıdır.

> **Tıbbi Sorumluluk Reddi:** Bu uygulama bir **tıbbi tanı aracı değildir**. Yalnızca kişisel dikkat ve odak performansı takip/değerlendirme aracıdır; profesyonel klinik değerlendirmenin yerine geçmez.

## Öne Çıkan Özellikler (v1.0.0)

- **"Gürültüden Tek Odağa" Açılış Animasyonu:** 60 FPS Compose Canvas + 12 köşeli Salyasümükoğulları Studio kristal logosu (dokunarak geçilebilir).
- **Tek Çizgi Vektör 4'lü Alt Menü:** Test, Oyunlar, Arşiv ve Stüdyo sekmeleri için keskin monokrom simgeler.
- **Sadeleştirilmiş CPT Test Ekranı:** Üstte 2 dp ilerleme çizgisi ve minimal çıkış simgesiyle dikkati dağıtmayan, sıfır gürültülü odak düzeni.
- **20 Stüdyo WAV Sesli Çeldirici + 3D Perspektifli Görsel Çeldiriciler:** `res/raw/` içine gömülü 44.1 kHz, 16-bit PCM, RMS dengeli (`-15 dBFS` civarı) ve peak-limited (`-1.0 dBFS`) 20 özgün ses; `SoundPool` ön yükleme + `AudioTrack` yedeği ve `graphicsLayer` 3D derinlik katmanı.
- **Arşiv PDF İndirme & Paylaşım:** Her geçmiş oturum kartında tek tıkla **PDF İndir** ve **Paylaş** (`MediaStore.Downloads` + `FileProvider` güvenli yedek). Ayrıca en az 2 oturumda karşılaştırmalı PDF raporu.
- **Sunucusuz GitHub Releases OTA Güncelleme:** SemVer (`MAJOR.MINOR.PATCH`) kontrolü, sürüm notları penceresi, SHA-256 doğrulama ve tek dokunuşla APK kurulumu.
- **%100 Cihaz İçi (KVKK Uyumlu / 0 TL):** Tüm test sonuçları, profiller, tuzlanmış SHA-256 PIN ve yedekler yalnızca cihazda tutulur.
- **Stüdyo Sayfası:** Salyasümükoğulları Studio ürün vitrini (`Odak-CPT`, `KYKTagram`, `SalyaKasa`, `SalyaDpi`, `Vara`, `SpotLog`, `SalyaBelge`), `sayinenes66123@gmail.com` iletişim kısayolu ve **Muhammed Enes SAYIN** imzası.

## Derleme (GitHub Actions)

Depo `.github/workflows/build-apk.yml` ile JDK 17 ve Gradle 8.7 kullanarak birim testleri (`testDebugUnitTest`), lint kontrolünü (`lintDebug`) ve Debug/Release APK derlemesini otomatik yürütür.

## Lisans

Tüm hakları saklıdır. Ayrıntılar için `LICENSE` dosyasına bakın.
**Geliştirici:** Muhammed Enes SAYIN — Salyasümükoğulları Studio (`sayinenes66123@gmail.com`)
