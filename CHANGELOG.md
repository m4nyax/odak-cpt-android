# Değişiklik Günlüğü (CHANGELOG)

## [2.3.0] — Stüdyo 3D Görsel Çeldiriciler & 60 FPS Sinema VFX Motoru
- **11 Gerçekçi 3D Stüdyo Render Sprite (Android + Windows):** Eski basit geometrik şekiller yerine şeffaf arka planlı, gerçekçi ışık-gölge ve malzeme yansımalı 3D render sprite'lar eklendi (Yolcu Jeti, 3 Süzülen Kuş, Mermer Desenli Bowling Topu + Parlak Lobutlar, Deri Dokulu Basketbol Topu, İşlemeli Altın Pirinç Gong, Dodge Charger Polis Arabası, Parlak Helyum Balon Demeti, Titanyum Akıllı Telefon, Çok Katmanlı Cam Lensli DSLR Kamera, 3D Atletik Koşucu).
- **60 FPS Sinema Fizik & Parçacık VFX Motoru:** Basketbol topunda yerçekimi + squash-and-stretch esneme, bowling lobutlarında çarpışma şok dalgası ve balistik fırlama, jet kontreyl buhar izi + motor parıltısı, polis arabasında konik LED far huzmesi ve tavan çakar anamorfik lens flare, gongda harmonik titreşim ve akustik halkalar, kamerada 8 kollu yıldız flaş patlaması, telefonda iki fazlı gerçekçi titreşim ritmi, koşucuda kinetik motion-blur izleri.
- **Atmosferik & UI Çeldiriciler Yenilendi:** Plazma kuyruklu kıvılcımlı meteor yağmuru, anamorfik kırmızı-mavi polis flaşörü, fosfor izli ve hedefli havacılık radarı, yerçekimli çift patlamalı havai fişekler, 3D dönen metalik konfetiler ve modern 2026 glassmorphic sahte push bildirim kartı.
- **Merkez Güvenli Bölge Maskesi:** Tüm yeni 3D çeldiriciler merkez hedef uyaran alanını asla kapatmadan periferik alanda çalışır.

## [2.2.0] — 8D Uzamsal Ses, Tam MOXO Kalibrasyonu, Yeni Simge & Modern 2026 Arayüz
### Tasarım, Simge & Animasyon
- **Yeni Uygulama Simgesi:** Siyah obsidian + beyaz optik diyafram halkası + Elektrolit Volt Limon (`#D4FF00`) nişangâh çekirdekli yeni Android Adaptive Icon, tüm mipmap PNG'leri, Play Store 512px ve çok çözünürlüklü Windows `.ico`.
- **Sinematik Yeni Açılış Animasyonu:** Orbital ışık izleri, dönen optik diyafram, Volt Limon şok dalgası ve kinetik `ODAK • SAYIN STUDIO` tipografisi (Android + Windows).
- **Modern 2026 UI:** Kapsül (pill) gradient ana butonlar, dokunsal yay basma animasyonu, üstten ışıklı cam kenarlı kartlar ve yüzen kapsül alt menü (Android) + modern kapsül yan menü (Windows).

### d-CPT & MOXO Psikometrik Eşitliği
- **8D / 8K Uzamsal Binaural Stereo Sesler:** 20 çeldirici WAV sesinin tamamı 2 kanallı 44.1 kHz 16-bit 8D stereo (dinamik L↔R panlama, Haas ITD derinliği, oda yansıması, -1.0 dBFS limiter) olarak yeniden işlendi.
- **9 Yaş Bandı × Cinsiyet Referans Kalibrasyonu:** 6–7, 8–9, 10–12, 13–15, 16–18, 19–30, 31–45, 46–60 ve 61+ yaş aralıklarına özel gelişimsel ön-kalibrasyon.
- **Yanlış Tuş Motor Hiperaktivite Takibi:** Test sırasında `Space/Enter` dışındaki tuş basımları hiperaktivite indeksine ve rapora yansıtılır.
- **Periferik Güvenli Bölge Maskesi:** Görsel çeldiriciler merkezdeki uyaran kartının üstünü asla kapatmayacak şekilde dış şeritlere maskelenir.
- **Odak Kaybı (Alt+Tab / Arka Plan) EVI Bayrağı:** Test sırasında pencere/uygulama odağı kaybolursa geçerlilik paneline otomatik işlenir.
- **Hedefi Sabitle (Karşılaştırma Modu):** Uzunlamasına test karşılaştırmalarında aynı hedef şekli koruma kilidi.

### Yeni Özellikler (1–6)
1. **Android ↔ PC Evrensel JSON Senkronizasyonu (`odak_universal_backup_v2`):** Telefondan PC'ye veya PC'den telefona tek dosya aktarım + Android içe aktarma.
2. **Yaşam & Performans Korelasyonu:** Bugün sekmesindeki uyku/kafein/stres kayıtları ile d-CPT skorlarının %100 çevrimdışı otomatik korelasyon analizi.
3. **Otomatik Pomodoro Döngüsü (25/5/15 dk) + Bitiş Gongu + Haftalık Toplam Odak Dakikası.**
4. **Windows Sistem Tepsisi (System Tray):** Pencere kapatıldığında ortam seslerinin arka planda çalmaya devam etmesi + tepsiden hızlı not erişimi.
5. **Tek Tıkla 5 Satırlık Rapor Özeti Kopyalama** (Android + Windows).

## [2.1.0] — SAYIN STUDIO & Tam PC Portu Eşitliği
- SAYIN STUDIO markalaması, Elektrolit Volt Limon paleti, PC sol yan menü, 8 aşamalı d-CPT motoru, 6 odak oyunu + rehber, PIN kilidi ve CSV/PDF dışa aktarımı.
