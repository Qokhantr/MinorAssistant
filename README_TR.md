# MinorAssistant v1.3 — erişilebilirlik test sürümü

Shizuku UserService başlatma hatası nedeniyle önceki Android AccessibilityService dokunma motoru geri getirildi. Shizuku bağlantısı ve Wi-Fi zorunlu değildir. Ekran üstü gösterim ve erişilebilirlik izinleri gereklidir. Eski Shizuku kaynakları derleme uyumluluğu için tutulmuştur, aktif motor bunları çağırmaz.

Önce güvenli bir test ekranında MINOR ve POT ayrı ayrı denenmeli. Ortak gesture zamanlayıcısı gerçek bağımsız eşzamanlı dokunmayı garanti etmez. APK cihazda test edilmemiştir.

## v1.4 deneysel ortak motor
Joystick merkezi panel ayarlarından seçilir. Panel hedef noktalarla çakışmamalıdır.
Ok tuşu bırakıldığında 3 saniyelik yön denemesi başlar, kare tümünü durdurur.
Bu canlı sürükleme perdesi değildir. Android fiziksel dokunmaları iptal edebilir.
Joystick devam stroke'u ve MINOR/POT tek GestureDescription içinde planlanır.
Önce oyun dışı test ekranında deneyin. İptal olursa tüm kanallar durur (joystick aktifken).
APK derlemesi ve cihaz testi yapılmadı. Shizuku çalışma zamanında kullanılmaz.

## v1.5
Yuvarlak 360 derece kontrol için oyun joystick merkezi ve kontrolün ekran konumu ayrı seçilir. Hedeflerin üstüne kontrol konulamaz. Varsayılan yön seçip bırakma 3 saniye sürer; canlı sürükleme deneysel, Android fiziksel dokunmayı iptal edebilir. Joystick iptali MINOR/POT durumlarını kapatmaz; gerçek eş zamanlı çalışma cihazda doğrulanmadı. Tümünü Durdur güvenlik kontrolü korunur.
