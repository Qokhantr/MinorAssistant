# MinorAssistant

Retromyko için kayan panel üzerinden MINOR ve POT dokunma noktalarını ayrı ayrı yönetir.

## Özellikler
- MINOR ve POT için ayrı konum seçimi
- MINOR hız ayarı: 3–15 dokunuş/saniye (yaklaşık 333–67 ms)
- POT aralığı: 100–2000 ms
- MINOR ve POT'u bağımsız başlatma/durdurma
- Aynı ana denk gelen MINOR ve POT dokunuşlarını tek erişilebilirlik hareketi içinde iki ayrı dokunuş olarak gönderme
- Kayan panel konumunu hatırlama

## Dokunma motoru hakkında
Android AccessibilityService `dispatchGesture` çağrıları birbirinden bağımsız, eş zamanlı birden fazla gesture olarak gönderilmez. Uygulama bu nedenle tek bir zamanlayıcı kullanır. MINOR ve POT aynı anda vadesi geldiğinde iki ayrı stroke aynı `GestureDescription` içine eklenir; farklı zamanlarda geldiklerinde sırayla gönderilir. Android veya oyun dokunuşu geciktirirse gerçek hız hedeflenen aralığın altına düşebilir. Bir hareket gönderildikten sonra ilgili düğme kapatılsa bile o an gönderilmiş kısa hareket tamamlanabilir.

## Gereksinimler
- Android 8.0 veya üzeri
- Kayan panel için diğer uygulamaların üzerinde gösterme izni
- Dokunma gönderebilmek için MinorAssistant Erişilebilirlik Servisi'nin etkinleştirilmesi

## Derleme
Proje kök dizininde:

```bash
./termux_build.sh
```

APK çıktısı:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Not: Bu sürümde Shizuku entegrasyonu eklenmiş değildir. Dokunma motoru Android Erişilebilirlik Servisi'ni kullanır.
