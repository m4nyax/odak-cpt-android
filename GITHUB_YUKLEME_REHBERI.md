# GitHub Yükleme ve Otomatik Release Rehberi

Bu klasörü bilgisayarında açıp aşağıdaki komutları sırayla çalıştırman yeterli:

```bash
git init
git branch -M main
git add .
git commit -m "feat: Odak-CPT v1.0.0 (Android + Windows + OTA)"
git remote add origin https://github.com/m4nyax/odak-cpt-android.git
git push -u origin main
```

İlk **GitHub Release**'i (hem **Android `.apk`** hem **Windows `.exe` / Portable `.zip`**) otomatik oluşturmak için:

```bash
git tag v1.0.0
git push origin v1.0.0
```

Ardından **Actions** sekmesinde derleme tamamlandığında:
- `Releases` sayfasında tüm kurulum dosyaları otomatik yayınlanır.
- Uygulama içi **OTA güncelleyici** (Android & Windows) bu sürümü otomatik tanır.
