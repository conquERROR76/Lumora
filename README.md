![Lumora Banner](./docs/images/banner.png)

# Lumora.

**Bildirimlerine ışık kat. — Rootsuz, marka profilli AMOLED bildirim ışığı uygulaması.**  
*Light up your notifications. — Rootless, device-profile-aware AMOLED notification light for Android.*

[![Release](https://img.shields.io/badge/Release-v1.0.0-FFDD00?style=for-the-badge&labelColor=0D0D0F)](https://github.com/conquERROR76/Lumora/releases/tag/v1.0.0)
[![Theme](https://img.shields.io/badge/bykyo-Brand%20Theme-FFDD00?style=for-the-badge&labelColor=18181D)](./UI_DESIGN_GUIDE.md)
[![Language](https://img.shields.io/badge/Language-TR%20%7C%20EN-F5F5F7?style=for-the-badge&labelColor=0D0D0F)](./PROJECT_SPEC.md)
[![License](https://img.shields.io/badge/License-MIT-F5F5F7?style=for-the-badge&labelColor=18181D)](./LICENSE)

[![Android](https://img.shields.io/badge/Android-8.0%2B%20(API%2026--36)-FFDD00?style=for-the-badge&labelColor=0D0D0F)](./app)
[![Stack](https://img.shields.io/badge/Kotlin%20%2B%20Jetpack%20Compose-Offline%20%7C%20Ad--Free-F5F5F7?style=for-the-badge&labelColor=18181D)](./core)

[![Buy Me a Coffee](https://img.shields.io/badge/Buy%20Me%20a%20Coffee-bykyo-FFDD00?style=for-the-badge&logo=buymeacoffee&logoColor=0D0D0F&labelColor=0D0D0F)](https://buymeacoffee.com/bykyo)
[![GitHub Issues](https://img.shields.io/badge/GitHub-%C3%96neri%20%2F%20Feedback-F5F5F7?style=for-the-badge&logo=github&logoColor=FFDD00&labelColor=18181D)](https://github.com/conquERROR76/Lumora/issues)

[Ekran Görüntüleri](#ekran-görüntüleri) · [Özellikler](#özellikler) · [Mimari](#mimari) · [Kurulum & Test](#kurulum--test) · [Yol Haritası](./ROADMAP.md)

---

## Ekran Görüntüleri

> Tüm görseller doğrudan çalışan **Lumora v1.0.0** uygulamasından alınmıştır.

| Ana Kontrol Paneli | 8 Işık Stili & Konum | Gölge / Hale & Kalınlık | Uygulama Bazlı Renk & Şekil |
| :---: | :---: | :---: | :---: |
| <img src="./docs/images/dashboard.png" width="210" alt="Lumora Ana Kontrol Paneli" /> | <img src="./docs/images/light-editor.png" width="210" alt="Lumora Işık Editörü" /> | <img src="./docs/images/light-glow.png" width="210" alt="Lumora Gölge ve Hale Ayarları" /> | <img src="./docs/images/apps-rules.png" width="210" alt="Lumora Uygulama Kuralları" /> |

<details>
<summary>Tablet Yatay Görünümü (1920×1200)</summary>

<p align="center">
  <img src="./docs/images/tablet-dashboard.png" width="760" alt="Lumora Tablet Panel" />
</p>

</details>

---

## Özellikler

- **Rootsuz, Çevrimdışı & Reklamsız:** Root, Magisk, özel ROM veya zorunlu ADB gerektirmez; bildirim verileri cihaz dışına çıkmaz.
- **Otomatik Cihaz Algılama + 12 Marka Profili:** Samsung (One UI), Xiaomi/Redmi/POCO (HyperOS/MIUI), Google Pixel, Honor (MagicOS), Huawei (EMUI), Oppo (ColorOS), OnePlus (OxygenOS), Realme, Vivo, Nothing, Motorola ve Genel Android için özelleştirilmiş izin/pil rehberi ve 3 kademeli uyumluluk motoru.
- **8 Işık Stili & Tam Kişiselleştirme:** Klasik LED noktası, kamera halkası, dönen kamera halkası, ekran kenarı aydınlatması (edge glow), nefes alan ışık, çift vuruş, yıldız parıltısı ve çift kenar çubuğu; sürükle-bırak + `-`/`+` ince ayarlı konum/boyut (`6–140 dp`), gölge/hale yoğunluğu ve yayılımı, çizgi/halka kalınlığı, köşe yuvarlaklığı, özel RGB renk seçici, "Sadece seçtiğim uygulamalarda yak" modu ve **uygulama/kişi bazlı ayrı renk + ayrı şekil** kuralları.
- **Pil ve AMOLED Ekran Sağlığı:** Yakınlık sensörüyle cepte algılama, ivmeölçerle yüzüstü algılama, AMOLED yanık (burn-in) önleyici mikro piksel kaydırma, uyku saatleri / Rahatsız Etme ve düşük pil kesicisi.
- **Çift Dil (TR | EN):** Varsayılan Türkçe ve uygulama içi anlık İngilizce geçişi.

---

## Mimari

```mermaid
flowchart LR
    APP["app/ (Jetpack Compose UI + Kurulum + Canlı Önizleme)"] --> CORE["core/ (NotificationListener + Işık Motoru + Sensörler)"]
    PROF["device-profiles/ (12 Marka Profili + 3 Kademeli Strateji)"] --> CORE
    CORE --> DISP["AMOLED Gösterim Katmanı (#000000 · Seviye 1 / 2 / 3)"]
    TEST["tests/ (Birim + Fiziksel Cihaz Pil/Doze Doğrulaması)"] -.-> CORE
```

- **`app/`**: bykyo temalı (`#0D0D0F` / `#18181D` / `#F5F5F7` / `#FFDD00`) Jetpack Compose arayüzü, kurulum sihirbazı, ışık editörü, canlı önizleme ve TR/EN dil yönetimi.
- **`core/`**: `NotificationListenerService`, saf siyah `#000000` AMOLED ışık render motoru (`AmoledLightCanvas` & `AmoledLightActivity`), yakınlık/ivmeölçer sensörleri, yanık koruması ve düşük pil kesicisi.
- **`device-profiles/`**: `Build` API otomatik cihaz tanıma ve 12 üreticiye özel izin/uyumluluk profilleri.
- **`docs/`**: Gerçek çalışan uygulama ekran görüntüleri, bykyo 16:9 vitrin banner'ı ve test dokümantasyonu.

---

## Kurulum & Test

1. [Releases](https://github.com/conquERROR76/Lumora/releases/tag/v1.0.0) sayfasından imzalı **`Lumora-v1.0.0.apk`** dosyasını indirip doğrudan kurun veya projeyi Android Studio ile açıp derleyin:
   ```powershell
   .\gradlew.bat :device-profiles:testDebugUnitTest :core:testDebugUnitTest :app:assembleRelease
   ```
2. İlk açılışta **Kurulum Sihirbazı** üzerinden **Bildirim Erişimi** ve (markanıza özel adımlarla) **Pil Optimizasyonu Muafiyeti** izinlerini verin.
3. **Cihaz Profili & Uyumluluk Testi** ekranından fiziksel AMOLED cihazınızda 4 kritik doğrulama testini (kilit ekranı, anında sönme, derin Doze uyanması ve 8 saatlik pil ölçümü) kontrol edin.

> **Teknik Dürüstlük Notu:** Android'in `STATE_OFF` durumunda standart uygulamaların panel kapalıyken bağımsız piksel yakması için genel bir API yoktur. Marka profilleri üretici kısıtlamalarını kaldırmaz; cihazınız için en uygun izin rehberini ve 3 kademeli stratejiyi seçer.

---

## Marka ve Logo Hakları

Bu projenin kaynak kodu `MIT` lisansı kapsamındadır; ancak **`Lumora`** ve **`bykyo.`** marka adları, logoları, resmi uygulama ikonları ve banner görselleri bu açık kaynak lisansının **dışındadır** (tüm hakları saklıdır — bykyo.). Ayrıntılar için [BRAND_NOTICE.md](BRAND_NOTICE.md) ve [TRADEMARKS.md](TRADEMARKS.md) dosyalarına bakın.


---

## Sorumluluk Reddi / Disclaimer

> [!WARNING]
> **TR — Sorumluluk Reddi:** Bu yazılım [MIT Lisansı](LICENSE) kapsamında **"OLDUĞU GİBİ" (AS IS)**, açık veya zımni herhangi bir garanti verilmeksizin sunulur. Kurulum, yapılandırma ve kullanım tamamen kullanıcının kendi sorumluluğundadır; geliştirici olası donanım/yazılım sorunları, sistem değişiklikleri, veri kaybı veya diğer zararlardan sorumlu tutulamaz.
>
> **EN — Disclaimer:** This software is provided **"AS IS"**, without warranty of any kind, express or implied, under the [MIT License](LICENSE). Use at your own risk; the author assumes no liability for any hardware/software issues, system changes, data loss, or damages arising from its use.
