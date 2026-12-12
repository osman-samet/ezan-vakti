# EZAN VAKTİ — Android Uygulaması (Kotlin + Jetpack Compose)

Türkiye'nin 81 ili ve tüm ilçeleri için Diyanet (AlAdhan `method=13`) namaz vakitlerini gösteren, ekran kapalıyken veya uygulama kapalıyken bile kesin alarm ile yerel MP3 ezan okuyabilen sade ve yaşlı dostu Android uygulaması.

## Özellikler
- **Otomatik 5 Vakit Ezan Sistemi**: `AlarmManager.setAlarmClock` + `ForegroundService` (`MediaPlayer`, `USAGE_ALARM`, `WakeLock`) ile uygulama ve ekran kapalıyken bile vakit kaçırmaz.
- **Yeniden Başlatma ve Saat Değişikliği Desteği**: `BootCompletedReceiver` telefon açıldığında tüm alarmları otomatik yeniden kurar.
- **Çift Çalma Koruması**: Aynı gün aynı vakit ezanı ikinci kez çalmaz.
- **81 İl ve Tüm İlçeler**: `res/raw/turkey_cities.json` ile internet olmadan seçilebilir; seçilen konum `DataStore` ile kalıcı olarak saklanır.
- **Çevrimdışı Çalışma**: Son indirilen vakitler yerel olarak saklanır; internet yokken de uygulama açılır ve alarmlar çalışır.
- **Kıble Pusulası, Dijital Tespih, Günlük Dualar, Hicri Takvim**.
- **İnternetsiz Ezan Sesleri**: `res/raw/` içinde 3 yerleşik MP3 + telefondan özel MP3 seçme desteği.

## GitHub Actions ile APK Oluşturma (Android Studio Gerekmez)
1. Bu klasörün tüm içeriğini (`.github` klasörü dahil) yeni bir GitHub deposuna yükleyin.
2. GitHub deponuzda **Actions** sekmesine tıklayın.
3. **Build EZAN VAKTI Android APK** iş akışı otomatik çalışacaktır (veya **Run workflow** butonuna basın).
4. İşlem yeşil tik ile bittiğinde sayfanın altındaki **Artifacts** bölümünden **EZAN-VAKTI-APK** dosyasını indirin, ZIP'i açın ve `.apk` dosyasını telefonunuza kurun.
