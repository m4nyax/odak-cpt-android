# Gizlilik Politikası ve KVKK / GDPR Aydınlatma Metni

**Son Güncelleme:** 19 Aralık 2026
**Uygulama:** Odak-CPT (`com.salyasumukogullari.odakcpt`)
**Geliştirici / Veri Sorumlusu:** Salyasümükoğulları Studio (`https://github.com/m4nyax`)

## 1. Sıfır Sunucu & %100 Cihaz İçi Depolama İlkesi
Odak-CPT **tamamen çevrimdışı (offline-first)** çalışır. Uygulama içinde girdiğiniz
ad/takma ad, doğum tarihi, yaş, cinsiyet, test sonuçları, oyun skorları, ebeveyn
PIN hash'i ve PDF/CSV raporları **hiçbir uzak sunucuya gönderilmez, üçüncü
taraflarla paylaşılmaz, reklam veya analiz ağlarına aktarılmaz.**

## 2. İsteğe Bağlı İzinler ve İşlenen Veriler
- **Kamera İzni (İsteğe Bağlı):** Yalnızca kullanıcı ön kamera baş-dönüşü takibini
  açtığında kullanılır. Görüntüler **cihaz üzerinde anlık işlenir**, fotoğraf veya
  video olarak **kaydedilmez ve dışarı gönderilmez.**
- **İvmeölçer / Hareket Sensörü (İsteğe Bağlı):** Yalnızca test sırasında cihaz
  hareketliliğini özetlemek için yerel olarak okunur.
- **Titreşim (`VIBRATE`):** İşitsel çeldiricilerle eşzamanlı dokunsal uyarı verir.
- **Depolama / İndirilenler (`MediaStore`):** Yalnızca kullanıcı "PDF İndir" veya
  "Paylaş" dediğinde rapor dosyasını cihazın `Downloads` klasörüne kaydeder.

## 3. Çocukların Gizliliği
Odak-CPT çocuklar dahil tüm yaş grupları için ebeveyn/veli gözetiminde kullanılmak
üzere tasarlanmıştır. Hiçbir veri çevrimiçi toplanmadığından çocuklara ait kişisel
veriler geliştirici sunucularına ulaşmaz.

## 4. KVKK Madde 11 & GDPR Kapsamındaki Haklarınız
Tüm veriler cihazınızda olduğu için kontrol tamamen sizdedir:
- **Erişim & Dışa Aktarma:** Test Geçmişi / PDF / CSV dışa aktarma araçlarıyla
  verilerinize dilediğiniz an ulaşabilirsiniz.
- **Kalıcı Silme ("Unutulma Hakkı"):** Uygulama içindeki **Gizlilik & Yasal → Tüm
  Verileri Kalıcı Sil** düğmesiyle tüm kayıtları, profilleri ve oyun istatistiklerini
  geri döndürülemez biçimde silebilirsiniz.
- **PIN Koruması:** Ebeveyn PIN kodu düz metin olarak değil, tuzlu SHA-256 özeti
  olarak yerel depoda tutulur.

## 5. İletişim
Gizlilik ile ilgili sorularınız için: `https://github.com/m4nyax`
