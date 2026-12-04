# Touch Pro 2.1 — Dokunma Noktaları

Android 8+ (minSdk 26), hedef SDK 34. Android 16 / HyperOS cihaz testi gerekir. Paket adı önceki sürümle aynı: `com.minorassistant`. Shizuku, ağ izni, root veya ADB çalışma sırasında gerekmez. Yalnızca Android erişilebilirlik servisi kullanılır; ekran içeriği okunmaz. Ayarlar cihazda saklanır.

## Kurulum (mevcut GitHub dalı)

1. ZIP dosyasını Downloads klasörüne indir.
2. Termux'ta mevcut `~/MinorAssistant-Shizuku` git deposunda ZIP'i aç.
3. Eski kullanılmayan kaynakları kaldır (bu yollar v2.0'daki boş/eskimiş sınıflardır):

```sh
cd ~/MinorAssistant-Shizuku
unzip -o ~/storage/downloads/Touch-Pro-v2.1.zip
 git rm --ignore-unmatch app/src/main/java/com/minorassistant/FloatingPanel.java app/src/main/java/com/minorassistant/ShellTapService.java app/src/main/java/com/minorassistant/SeekBarSyncListener.java app/src/main/java/com/minorassistant/PrefsManager.java app/src/main/aidl/com/minorassistant/ITapService.aidl
 git add .
 git commit -m "Touch Pro v2.1"
 git push
```

4. GitHub Actions'ta yeni commit'e ait `Build Android APK` çalışmasını aç. `TouchPro-debug-apk` artifact'ini indir, ZIP içindeki `app-debug.apk` dosyasını kur. İmza uyuşmazsa eski APK'yı kaldırmak gerekebilir; eski ayarlar silinir. `main` dalını değiştirmek gerekmez. Eski v2.0 ayarları yeni profil formatına aktarılmaz.

## Kullanım

1. Touch Pro'yu aç, erişilebilirlik servisini etkinleştir. Android kısıtlı ayar uyarısı verirse uygulama bilgileri menüsündeki resmi izin seçeneğini kullan (varsa).
2. Yüzen menüyü aç ve hedef uygulamaya geç. Dişli düğmesi sürüklenebilir; dokunma noktaları sürüklenmez.
3. Dişliye bas, tekli veya ikili grup oluştur. Noktanın ismini, basış sayısını, basış aralığını, rengini, boyutunu ve görünürlüğünü ayarla.
4. A konumunu seç, hedef ekrana tek dokun. İkili grupta B için tekrarla. Koordinatlar seçilen ekran yönüyle birlikte kaydedilir. Menüye dönüp kaydet ve menüyü kapat. Konumu yeniden seçmedikçe noktalar sabit kalır.
5. A'ya (tekli grubun numarasına) bir kez bas. B bir hedef işaretidir, tetikleyici değildir. Aynı anda bir grup yürütülür. Grup sırasında işaretler kaldırılır; böylece kendi dokunuşlarını engellemez. Durdurmak için kırmızı kareye bas.
6. Sürekli modda önce **Joystick durdurma alanı** menüsünden oyundaki joystick merkezini seç. Otomasyon çalışırken bölgede kırmızı DUR alanı görünür. İlk dokunuş otomasyonu durdurur; bu dokunuş oyuna geçmez. Parmağını kaldırıp tekrar dokunarak oyundaki joystick'i kullan. Otomasyon kendiliğinden devam etmez. Ayrıca Android bir otomatik hareketi iptal ederse grup durur; bu her fiziksel dokunmanın algılanacağı anlamına gelmez.
7. Z için tek düğme ve ayrı dokunma hedefi seç. Z gerçek klavye tuşu değildir; tek ekran dokunuşu gönderir. Her profilde bir Z bulunabilir.
8. Profiller menüsünde yeni profil ekle, seç, yeniden adlandır veya sil. Ekran yönü farklıysa yeni profil oluştur veya konumları sıfırla.

## Motor / sınırlar

- Sayılı: 1–100 basış. 50–10000 ms istenen aralık; sistem çağrısı ve geri dönüş gecikmeleri nedeniyle gerçek hız farklı olabilir.
- Sürekli: ayarlanan döngü tekrarlanır. Kırmızı durdurma düğmesi veya joystick bölgesiyle kapanır. Aktif noktanın üstünde yeniden basış yerine ayrı durdurma kontrolü kullanılır.
- Basılı tutma: deneysel. Android'in `dispatchGesture` API'si fiziksel hareketi iptal edebilir. `ACTION_CANCEL` veya `ACTION_UP` geldiğinde grup durur; aynı konumda güvenilir uzun süreli tutuş garanti edilemez. Bu mod yerine sayılı/sürekli önerilir.
- İkili: eş zamanlı modda aynı zamana planlanan A ve B tek GestureDescription içinde gönderilir; farklı zamanlar seri işlenir. Sıralı: tüm A, ardından tüm B. Dönüşümlü: A/B sırayla, sayısı tükenen taraf atlanır.
- Ekran kapanınca, ekran yönü değişince, erişilebilirlik kesilince veya algılanan aktif uygulama değişince otomasyon durdurulur. Uygulama değişimi olayı her uygulamada güvenilir değildir. Durdurma isteği gönderilmiş bir dokunuşu anında geri alamaz; kısa aktif dokunuş tamamlanabilir.
- Telefonun güvenlik korumaları değiştirilmez. Oyunların üçüncü taraf otomasyon kurallarını kontrol edin.

## Doğrulama

`bash tests/run.sh`: Java 17 ile saf dokunma zamanlama testleri. GitHub Actions derlemeden önce çalıştırır. Bu testler Android pencere/izin/gerçek dokunma davranışını doğrulamaz. APK derlemesi ve cihaz testi ayrıca gerekir.

### İlk cihaz testi (oyun dışında güvenli bir ekran)

- [ ] Erişilebilirlik servisi bağlanır, yüzen dişli açılır.
- [ ] Tekli nokta 3 basış yapar; işlem bitince noktalar görünür.
- [ ] İkili nokta A=3 / B=2: üç mod ayrı ayrı denenir.
- [ ] Sürekli mod, joystick DUR alanıyla ve kırmızı kareyle kapanır; yeniden kendiliğinden başlamaz.
- [ ] Z bir kez hedefe basar, ikinci Z oluşturulmaz.
- [ ] Konum, boyut, renk, şeffaflık ve profil yeniden açıldığında korunur.
- [ ] Ekran yönü ve ekran kapanması otomasyonu durdurur.
- [ ] Deneysel basılı tutma davranışı gözlenir; başarısız olursa sayılı/sürekli kullanılır.

Hata kaydı için GitHub derleme çıktısını veya cihazdaki `TouchPro` log etiketinin ilgili bölümünü paylaşın. Kimlik bilgisi veya GitHub erişim tokeni göndermeyin.
