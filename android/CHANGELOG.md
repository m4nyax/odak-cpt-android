# Değişiklik Günlüğü (CHANGELOG)

## [1.0.0] - 2026-12-20
### Eklenenler
- **"Gürültüden Tek Odağa"** 60 FPS Compose Canvas açılış animasyonu (`SplashScreen.kt`).
- Tek çizgi kalınlıklı özel monokrom 4'lü alt gezinme simgeleri ve stüdyo uygulama rozet simgeleri (`StudioIcons.kt`).
- 20 adet 44.1 kHz, 16-bit PCM, RMS dengeli stüdyo WAV çeldirici sesi (`app/src/main/res/raw/distractor_*.wav`).
- Sunucusuz **GitHub Releases OTA** güncelleme kontrolcüsü (`GitHubUpdateChecker.kt`) — SemVer karşılaştırma, SHA-256 doğrulama ve `FileProvider` APK kurulum desteği.
- Arşivdeki her geçmiş oturum için tek tıkla renkli, Türkçe uyumlu **PDF İndir** ve **Paylaş** butonları (`PdfReportGenerator.saveSummaryPdfToDownloads`).
- Görsel çeldiricilerde `graphicsLayer` tabanlı hafif 3D perspektif derinlik katmanı.

### İyileştirmeler & Düzeltmeler
- Test ekranı (`LiveTestScreen`) gereksiz üst metinlerden arındırılarak 2 dp ilerleme çizgisi ve minimal çıkış simgesiyle sadeleştirildi.
- `DistractorAudioEngine`, çalışma zamanı sentez yükünü sıfırlayıp ön yüklemeli `SoundPool` + `AudioTrack` yedeğine geçirildi.
- Stüdyo sayfası (`OtherAppsScreen`) KYKTagram tarzı siyah-beyaz kart düzeni, güncel kısa açıklamalar, `sayinenes66123@gmail.com` iletişim kısayolu ve **Muhammed Enes SAYIN** imzasıyla yenilendi.
- Eski sürüm etiketleri (`v4.5`, `v5.3.0`) `v1.0.0` olarak eşitlendi.
