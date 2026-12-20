# Değişiklik Günlüğü (CHANGELOG)

## [2.0.0] — 2026-12-20
### Eklendi
- Uygulama adı **Odak** olarak güncellendi (Salyasümükoğulları Studio).
- **Android + Windows Tam DEHB Süiti:**
  - `Bugün` sekmesi: 10 saniyelik check-in (uyku, kafein, stres, enerji), esnek haftalık ritim, Akıl Boşaltma (Brain Dump) ve Mikro Adım Görev Parçalayıcı.
  - `Odaklan` sekmesi: Görsel zamanlayıcı (`5/10/15/25/45 dk`), 4 kanallı çevrimdışı ortam sesi mikseri (`ambient_brown_noise.wav`, `ambient_pink_noise.wav`, `ambient_white_noise.wav`, `ambient_soft_rain.wav`) ve 60 sn 4-4-4-4 kutu nefesi.
- **Windows v2.0.0 Parite Yükseltmesi:**
  - 5 sekmeli monokrom alt navigasyon (`Bugün`, `Odaklan`, `Test`, `Arşiv`, `Stüdyo`).
  - Basit daire çeldiriciler yerine katmanlı vektör + 3D perspektifli 6 görsel çeldirici (`DesktopDistractors.kt`).
  - 10 hedef şeklin tamamı (`5 + 5` düzen).
  - **6 Odak Oyunu** merkezi (`Eriksen Flanker 3×5`, `Go/No-Go`, `Sayı Dizisi`, `Stroop`, `Görsel Arama`, `Ritim Sabrı`).
  - **Çeldirici Laboratuvarı** ve **`7g / 30g / Tümü` Trend Grafiği**.
  - Her ekrandan anında Hızlı Akıl Boşaltma için **`Ctrl+B`** kısayolu.
- GitHub Actions workflow (`build-and-release.yml`) **Odak v2.0.0** artifact ve portable ZIP yolu (`app/Odak/*`) ile güncellendi.

## [1.0.0] — 2026-12-19
- İlk kararlı Odak-CPT Android + Windows sürümü (yeşil CI commit `f3bfd94`).
