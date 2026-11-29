# Odak To-Do (Focus Todo App)

Özel olarak tasarlanmış, **önceden uyaran** ve **kaydırılarak silinemeyen (kalıcı)** bildirim sistemine sahip Android yapılacaklar listesi uygulaması.

---

## 🌟 Öne Çıkan Özellikler

1. **Erken / Önceden Uyarı Sistemi (Varsayılan: 1 Saat Önce)**
   - Saat 10:00'daki toplantı için 10:00'da gelen bildirimin bir faydası yoktur.
   - Uygulama, görev saatinizden **belirlediğiniz süre önce (varsayılan: 1 saat önce)** uyarır.
   - Seçenekler: *15 dk önce*, *30 dk önce*, *1 saat önce (varsayılan)*, *2 saat önce*, *1 gün önce* veya *tam vaktinde*.

2. **Kaydırılamayan Kalıcı Bildirim (`Ongoing Notification`)**
   - Bildirim ekrana düştüğünde sistem bildirimleri gibi kilitlenir; sağa veya sola kaydırılarak **yanlışlıkla silinemez**.
   - Bildirim sadece ve sadece siz görevi bitirdiğinizde ekrandan kalkar.

3. **Bildirim Üzerinden Tek Dokunuşla "Tamamla"**
   - Bildirimin üzerinde `✓ Görevi Tamamla` butonu bulunur.
   - Uygulamayı açmaya gerek kalmadan, bildirim panelinden tek tuşla görevi bitirebilirsiniz; basıldığı an bildirim temizlenir ve görev tamamlandı olarak işaretlenir.

4. **Kategori ve Öncelik Ayrımı**
   - **💼 İş:**
     - 🔴 **Yüksek Öncelik:** Kırmızı rozetli ve bildirimde `[İŞ - YÜKSEK ÖNCELİK]` ibaresiyle.
     - 🟡 **Orta Öncelik:** Sarı rozetli.
   - **🎉 Eğlence:** Mor rozetli, kişisel ve sosyal aktiviteler için.
   - Ana ekranda bu kategorilere göre tek dokunuşla filtreleme.

5. **Telefon Kapanıp Açılsa Bile Alarmlar Kaybolmaz (`BootReceiver`)**
   - Telefon yeniden başlatıldığında bekleyen tüm görev alarmları otomatik olarak sisteme tekrar kaydedilir.

---

## 📱 APK Nasıl Alınır?

### Yöntem 1: GitHub ile Sıfır Kurulum Otomatik APK Alma (Önerilen)
Bilgisayarınızda Android Studio veya Java kurulu olmasına gerek yoktur:
1. Bu proje klasörünü GitHub'da yeni bir depoya (repository) yükleyin.
2. `.github/workflows/build-apk.yml` dosyası otomatik olarak devreye girecektir.
3. GitHub'da **Actions** sekmesine gidin.
4. Derleme bittiğinde (yaklaşık 2-3 dakika) **Artifacts** bölümünden `FocusTodo-App-Debug` zip dosyasını indirin. İçerisindeki `.apk` dosyasını telefonunuza yükleyebilirsiniz!

### Yöntem 2: Android Studio ile Doğrudan Derleme
1. Android Studio'yu açın ve `Open` diyerek bu klasörü seçin.
2. Üst menüden **Build** > **Build Bundle(s) / APK(s)** > **Build APK(s)** seçeneğine tıklayın.
3. Derleme tamamlandığında çıkan bildirimden `locate` diyerek `app-debug.apk` dosyasını alın ve telefonunuza atın.

---

## 🛠️ Teknik Altyapı
- **Dil:** Kotlin 2.0
- **Arayüz:** Jetpack Compose (Material 3)
- **Veritabanı:** Room Database (Tamamen çevrimdışı ve güvenli)
- **Arka Plan & Alarm:** Android `AlarmManager` (`setExactAndAllowWhileIdle`) + `BroadcastReceiver`
- **Bildirimler:** `NotificationCompat.Builder` ile `setOngoing(true)`
