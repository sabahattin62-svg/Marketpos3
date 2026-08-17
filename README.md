# MARKETPOS V1.3 Tablet Edition

- Room/SQLite veritabanı, v1 -> v2 migration ile mevcut V1.2 kayıtlarını korur.
- 20 ürün / 10 müşteri / 10 tedarikçi sınırı.
- Nakit, kart, veresiye satış. Veresiye satış müşteri carisine borç yazar.
- Nakit, kart, vadeli alış. Alış stok artırır ve son maliyeti günceller; vadeli alış tedarikçi carisine borç yazar.
- Tahsilat ve tedarikçi ödeme kayıtları cari hareket tablosuna yazılır.
- 7 günlük demo. Demo bitince veritabanı silinmez; RSA imzalı cihaz lisansı ile kaldığı yerden devam eder. Uygulamanın içinde yalnızca public key bulunur.
- DEVELOPER_TOOLS içindeki private key sadece geliştiricide tutulmalıdır; dağıtılacak APK/son kullanıcı paketine konmamalıdır.

## Derleme
AndroidIDE ile proje kökünü açın. Terminalde `./gradlew assembleDebug` kullanılabilir. İlk derlemede Gradle 8.9 ve bağımlılıklar için internet gerekir.

## Lisans üretme
`python DEVELOPER_TOOLS/license_generator.py XXXX-XXXX-XXXX`

## Güvenlik notu
Bu sürüm çevrimdışı lisans kullanır. Uygulama tamamen kaldırılıp cihazdaki uygulama verileri temizlenirse yerel deneme kaydı da silinebilir. Ticari dağıtımda sunucu tabanlı aktivasyon veya Google Play lisans/abonelik altyapısı daha güçlüdür.
