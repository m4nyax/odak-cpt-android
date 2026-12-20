# GitHub Güncelleme & Otomatik Release Rehberi (v2.0.0 → v2.1.0)

GitHub'da `v2.0.0` zaten yüklü olduğu için bu sürüm **`v2.1.0`** olarak hazırlandı. Etiketi (`v2.1.0`) gönderdiğinde hem GitHub Actions otomatik derleme yapar hem de kurulu `v2.0.0` Android ve Windows uygulamaları uygulama içi **OTA güncellemesini** otomatik görür.

## Seçenek A — Mevcut GitHub Reponun Üzerine Güncelleme (Önerilen)

Bilgisayarında mevcut repo klasörün varsa, bu klasördeki dosyaları (`.github/`, `android/`, `windows/`, `README.md`, `CHANGELOG.md`, vb.) onun içine kopyalayıp değiştir, sonra çalıştır:

```bash
git add .
git commit -m "feat: Odak v2.1.0 — SAYIN STUDIO, Volt Limon tema ve tam PC portu esitligi"
git push origin main
git tag v2.1.0
git push origin v2.1.0
```

## Seçenek B — Doğrudan Bu Klasörden Gönderme

Eğer mevcut yerel klonun yoksa doğrudan bu klasörde çalıştırabilirsin:

```bash
git init
git branch -M main
git remote add origin https://github.com/m4nyax/odak-cpt-android.git
git fetch origin
git reset --soft origin/main
git add .
git commit -m "feat: Odak v2.1.0 — SAYIN STUDIO, Volt Limon tema ve tam PC portu esitligi"
git push origin main
git tag v2.1.0
git push origin v2.1.0
```

## Otomatik Çıktılar (GitHub Actions)
`v2.1.0` etiketi gönderildiğinde **Actions** sekmesi otomatik olarak şunları üretip **Releases** sayfasında yayınlar:
- `Odak-v2.1.0-Android-APK` (`.apk`)
- `Odak-v2.1.0-Windows-Setup-EXE` (`.exe`)
- `Odak-v2.1.0-Windows-Portable.zip` (`.zip`)
