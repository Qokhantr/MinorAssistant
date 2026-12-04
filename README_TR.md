# Dokunma Noktaları v2.0
Eski joystick/MINOR/POT motoru yerine kullanıcı tarafından tetiklenen sonlu gruplar. Shizuku, root, internet gerektirmez. APK aynı uygulama kimliğini kullanır, yeni ayarlar ayrı saklanır.
1. Erişilebilirlik servisini etkinleştir.
2. Ana ekrandan tekli veya ikili grup oluştur, sayı ve aralıkları ayarla. Z yalnız bir adet olabilir; fiziksel klavye Z değil, ayarlanabilir koordinat dokunmasıdır.
3. Paneli göster/düzenle: noktaları sürükle. Paneli hedeflerden uzağa taşı. Çalıştır'a bas. Tekli, A veya Z noktasına dokun. B sadece hedef. Sonlu işlem sırasında işaretler kaldırılır, işlem bitince geri gelir. Durdur yeni dokunuşları durdurur (başlamış 40 ms dokunuş tamamlanabilir).
4. Ayar ile ana ekrana dön, grup düzenle/sil. İkili birlikte (aynı zamanlı iki stroke), sıralı veya dönüşümlü. Aralıklar hedef başlangıç zamanlarıdır; Android gecikmeleri olabilir. Fiziksel dokunma grubu iptal edebilir. Önce oyun dışında test et.
Derleme: GitHub Actions (mevcut shizuku-v1.1 veya main dalı), gradle :app:assembleDebug. Kaynak paket, cihaz testi yapılmadı.
