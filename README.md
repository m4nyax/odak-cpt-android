# Odak-CPT — Salyasümükoğulları Studio (v1.0.0)

**Odak-CPT**, dikkat, zamanlama, dürtüsellik ve çeldirici dayanıklılığını cihaz içinde ölçüp takip etmeye odaklanan, siyah-beyaz monokrom arayüzlü, **%100 yerel (sunucusuz / 0 TL)** çalışan **Android (.apk)** ve **Windows PC (.exe)** uygulamasıdır.

> **Tıbbi Sorumluluk Reddi:** Bu uygulama bir **tıbbi tanı aracı değildir**. Yalnızca kişisel dikkat ve odak performansı takip/değerlendirme aracıdır; profesyonel klinik değerlendirmenin yerine geçmez.

## Depo Yapısı

- `android/` — Kotlin + Jetpack Compose Android uygulaması (`versionCode = 15`, `versionName = "1.0.0"`).
- `windows/` — Kotlin + Compose for Desktop Windows uygulaması (`jpackage` `.exe` + portable `.zip`).
- `.github/workflows/build-and-release.yml` — Otomatik Android + Windows derleme ve `v*` etiketinde GitHub Release yayınlama hattı.

## Öne Çıkan Özellikler (v1.0.0)

- **"Gürültüden Tek Odağa"** 60 FPS açılış animasyonu (Android & Windows).
- **Tek çizgi monokrom 4'lü alt menü:** Test / Oyunlar / Arşiv / Stüdyo.
- **Sadeleştirilmiş sıfır gürültülü CPT test ekranı:** Android'de dokunmatik; Windows'ta `F11` tam ekran + `Space / Enter` veya fare (`System.nanoTime()`).
- **20 Stüdyo WAV Sesli Çeldirici:** 44.1 kHz, 16-bit PCM, RMS dengeli ve kırpılmasız gömülü ses paketi + 3D perspektifli görsel çeldiriciler.
- **Arşiv PDF İndirme & Karşılaştırmalı Rapor:** Android'de `MediaStore.Downloads` + `FileProvider`; Windows'ta Türkçe TTF font gömülü OpenPDF + yerel *"Farklı Kaydet"* diyaloğu.
- **Sunucusuz GitHub Releases OTA:** SemVer karşılaştırmalı canlı güncelleme kontrolü (hem APK hem EXE).
- **Stüdyo Sayfası:** Tüm Salyasümükoğulları Studio ürünleri, `sayinenes66123@gmail.com` iletişim kısayolu ve **Muhammed Enes SAYIN** imzası.

## Hızlı Derleme ve Yayın

`main` dalına her gönderimde GitHub Actions otomatik olarak **Android APK** ve **Windows EXE + Portable ZIP** artifact'larını üretir. `v1.0.0` gibi bir sürüm etiketi (`git tag v1.0.0 && git push origin v1.0.0`) gönderildiğinde tüm dosyalar otomatik olarak **GitHub Releases** altında yayınlanır.

## Lisans & İletişim

Tüm hakları saklıdır (`LICENSE`).  
**Geliştirici:** Muhammed Enes SAYIN — Salyasümükoğulları Studio  
**E-posta:** `sayinenes66123@gmail.com`  
**GitHub:** https://github.com/m4nyax
