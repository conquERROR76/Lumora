package com.bykyo.lumora.deviceprofiles

object DeviceProfileRegistry {

    val allProfiles: List<DeviceProfile> = listOf(
        DeviceProfile(
            brand = DeviceBrand.SAMSUNG,
            displayName = LocalizedText("Samsung", "Samsung"),
            skinName = "One UI",
            recommendedTier = CompatibilityTier.DEDICATED_AMOLED,
            balRestriction = BalRestrictionLevel.MODERATE,
            supportsAodCoexistence = true,
            batteryGuideSteps = listOf(
                LocalizedText(
                    "Ayarlar > Uygulamalar > Lumora > Pil > Kısıtlanmamış seçeneğini açın.",
                    "Open Settings > Apps > Lumora > Battery > select Unrestricted.",
                ),
                LocalizedText(
                    "Cihaz Bakımı > Pil > Arka plan kullanım sınırları > Asla uyutmayan uygulamalar listesine Lumora'yı ekleyin.",
                    "Device Care > Battery > Background usage limits > add Lumora to Never auto sleeping apps.",
                ),
                LocalizedText(
                    "Özel AMOLED Modu kullanıyorsanız Samsung AOD'yi 'Dokunulduğunda göster' veya 'Kapalı' yapmanız önerilir.",
                    "If using Dedicated AMOLED Mode, setting Samsung AOD to 'Tap to show' or 'Off' is recommended.",
                ),
            ),
            lockScreenNotes = LocalizedText(
                "One UI üzerinde Özel AMOLED Modu (#000000) kilit ekranı üzerinde kararlı çalışır; derin uykudan uyanma için pil kısıtlamasının kaldırılması şarttır.",
                "Dedicated AMOLED Mode (#000000) runs reliably over the lock screen on One UI; unrestricted battery access is required for deep-sleep wakeups.",
            ),
        ),
        DeviceProfile(
            brand = DeviceBrand.XIAOMI,
            displayName = LocalizedText("Xiaomi / Redmi / POCO", "Xiaomi / Redmi / POCO"),
            skinName = "HyperOS / MIUI",
            recommendedTier = CompatibilityTier.DEDICATED_AMOLED,
            balRestriction = BalRestrictionLevel.STRICT,
            supportsAodCoexistence = false,
            batteryGuideSteps = listOf(
                LocalizedText(
                    "Uygulama Bilgileri > Pil tasarrufu > Kısıtlama yok seçeneğini işaretleyin.",
                    "App Info > Battery saver > select No restrictions.",
                ),
                LocalizedText(
                    "Uygulama Bilgileri > Arka planda otomatik başlatma (Autostart) iznini açın.",
                    "App Info > enable Background Autostart.",
                ),
                LocalizedText(
                    "Diğer izinler > 'Kilit ekranında göster' ve 'Arka planda çalışırken açılır pencereleri görüntüle' izinlerini onaylayın.",
                    "Other permissions > allow 'Show on Lock screen' and 'Display pop-up windows while running in the background'.",
                ),
                LocalizedText(
                    "Kilit ekranı flaşını sıfırlamak için: Ayarlar > Her zaman açık ekran ve Kilit ekranı > Bildirim efekti > 'Yok' seçin (bildirimde ekranı uyandırma kapalı olsun).",
                    "To prevent lock-screen wake flash: Settings > Always-on display & Lock screen > Notification effect > select 'None'.",
                ),
            ),
            lockScreenNotes = LocalizedText(
                "HyperOS/MIUI arka plandan ekran açmayı varsayılan olarak engeller. Yukarıdaki iki ek izin verilmezse otomatik olarak Seviye 3 uyumluluk moduna geçilebilir.",
                "HyperOS/MIUI blocks background window launches by default. Without the two extra permissions above, fallback to Tier 3 compatibility may be required.",
            ),
            autoStartHint = LocalizedText(
                "HyperOS/MIUI Otomatik Başlatma ve Kilit Ekranında Göster izinleri kritik önemdedir.",
                "HyperOS/MIUI Autostart and Show on Lock screen permissions are critical.",
            ),
        ),
        DeviceProfile(
            brand = DeviceBrand.GOOGLE_PIXEL,
            displayName = LocalizedText("Google Pixel", "Google Pixel"),
            skinName = "Pixel Android",
            recommendedTier = CompatibilityTier.DEDICATED_AMOLED,
            balRestriction = BalRestrictionLevel.MODERATE,
            supportsAodCoexistence = true,
            batteryGuideSteps = listOf(
                LocalizedText(
                    "Ayarlar > Uygulamalar > Lumora > Uygulama pil kullanımı > Arka plan kullanımına izin ver > Kısıtlanmamış.",
                    "Settings > Apps > Lumora > App battery usage > Allow background usage > Unrestricted.",
                ),
                LocalizedText(
                    "Uyarlanabilir Pil (Adaptive Battery) Lumora'yı uyutursa pil muafiyetini tekrar kontrol edin.",
                    "If Adaptive Battery puts Lumora to sleep, re-verify the battery exemption.",
                ),
            ),
            lockScreenNotes = LocalizedText(
                "Pixel cihazlarda Android Doze kuralları standarttır. Bildirim Erişimi + Kısıtlanmamış pil ile Özel AMOLED Modu temiz çalışır.",
                "Pixel follows standard Android Doze rules. Dedicated AMOLED Mode works cleanly with Notification Access + Unrestricted battery.",
            ),
        ),
        DeviceProfile(
            brand = DeviceBrand.HONOR,
            displayName = LocalizedText("Honor", "Honor"),
            skinName = "MagicOS",
            recommendedTier = CompatibilityTier.DEDICATED_AMOLED,
            balRestriction = BalRestrictionLevel.STRICT,
            supportsAodCoexistence = false,
            batteryGuideSteps = listOf(
                LocalizedText(
                    "Ayarlar > Pil > Uygulama başlatma > Lumora için 'Otomatik yönet'i kapatın; Otomatik başlatma, İkincil başlatma ve Arka planda çalıştırma seçeneklerini açın.",
                    "Settings > Battery > App launch > turn off 'Manage automatically' for Lumora; enable Auto-launch, Secondary launch, and Run in background.",
                ),
                LocalizedText(
                    "Ayarlar > Uygulamalar > Özel erişim > Pil optimizasyonu > Lumora için 'İzin verme' seçin.",
                    "Settings > Apps > Special access > Battery optimization > choose 'Don't allow' for Lumora.",
                ),
            ),
            lockScreenNotes = LocalizedText(
                "MagicOS agresif arka plan yönetimi uygular; manuel uygulama başlatma izni olmadan uzun Doze sonrası uyanma gecikebilir.",
                "MagicOS applies aggressive background management; without manual app-launch permission, deep-Doze wakeups may be delayed.",
            ),
            autoStartHint = LocalizedText(
                "MagicOS Uygulama Başlatma menüsünden manuel yönetim gereklidir.",
                "Manual management in MagicOS App Launch menu is required.",
            ),
        ),
        DeviceProfile(
            brand = DeviceBrand.HUAWEI,
            displayName = LocalizedText("Huawei", "Huawei"),
            skinName = "EMUI",
            recommendedTier = CompatibilityTier.UNIVERSAL_COMPATIBILITY,
            balRestriction = BalRestrictionLevel.STRICT,
            supportsAodCoexistence = false,
            batteryGuideSteps = listOf(
                LocalizedText(
                    "Ayarlar > Pil > Uygulama başlatma > Lumora için manuel yönetime geçin ve 3 anahtarı da açın.",
                    "Settings > Battery > App launch > switch Lumora to manual management and enable all 3 toggles.",
                ),
                LocalizedText(
                    "Pil optimizasyonunu yoksay listesine Lumora'yı ekleyin.",
                    "Add Lumora to the Ignore battery optimizations list.",
                ),
            ),
            lockScreenNotes = LocalizedText(
                "EMUI sürümlerinde kilit ekranı kısıtlamaları nedeniyle önce Seviye 2 test edilmeli, engellenirse Seviye 3 kullanılmalıdır.",
                "Due to lock-screen restrictions on EMUI, test Tier 2 first and use Tier 3 if blocked.",
            ),
        ),
        DeviceProfile(
            brand = DeviceBrand.OPPO,
            displayName = LocalizedText("Oppo", "Oppo"),
            skinName = "ColorOS",
            recommendedTier = CompatibilityTier.DEDICATED_AMOLED,
            balRestriction = BalRestrictionLevel.STRICT,
            supportsAodCoexistence = false,
            batteryGuideSteps = listOf(
                LocalizedText(
                    "Uygulama Bilgileri > Pil kullanımı > Ön planda ve arka planda etkinliğe izin ver seçeneklerini açın.",
                    "App Info > Battery usage > allow Foreground activity and Background activity.",
                ),
                LocalizedText(
                    "Otomatik başlatma (Auto-launch) iznini aktif edin.",
                    "Enable Auto-launch permission.",
                ),
            ),
            lockScreenNotes = LocalizedText(
                "ColorOS pil tasarrufu arka plan bildirim dinleyicisini durdurabilir; son uygulamalar ekranında kilitlemek kararlılığı artırır.",
                "ColorOS power saver may pause background listeners; locking the app in Recents improves reliability.",
            ),
        ),
        DeviceProfile(
            brand = DeviceBrand.ONEPLUS,
            displayName = LocalizedText("OnePlus", "OnePlus"),
            skinName = "OxygenOS",
            recommendedTier = CompatibilityTier.DEDICATED_AMOLED,
            balRestriction = BalRestrictionLevel.MODERATE,
            supportsAodCoexistence = true,
            batteryGuideSteps = listOf(
                LocalizedText(
                    "Uygulama Bilgileri > Pil kullanımı > Arka plan etkinliğine ve Otomatik başlatmaya izin verin.",
                    "App Info > Battery usage > allow Background activity and Auto-launch.",
                ),
                LocalizedText(
                    "Pil > Gelişmiş ayarlar > Uyku bekleme optimizasyonu açıksa Lumora davranışını test edin.",
                    "Battery > Advanced settings > verify Lumora behavior if Sleep standby optimization is enabled.",
                ),
            ),
            lockScreenNotes = LocalizedText(
                "OxygenOS üzerinde Özel AMOLED Modu genellikle sorunsuz çalışır; uyku bekleme optimizasyonu gece bildirimlerini geciktirebilir.",
                "Dedicated AMOLED Mode generally runs smoothly on OxygenOS; sleep standby optimization may delay overnight alerts.",
            ),
        ),
        DeviceProfile(
            brand = DeviceBrand.REALME,
            displayName = LocalizedText("Realme", "Realme"),
            skinName = "Realme UI",
            recommendedTier = CompatibilityTier.DEDICATED_AMOLED,
            balRestriction = BalRestrictionLevel.STRICT,
            supportsAodCoexistence = false,
            batteryGuideSteps = listOf(
                LocalizedText(
                    "Uygulama Yönetimi > Lumora > Pil kullanımı > Arka plan etkinliğine ve Otomatik başlatmaya izin verin.",
                    "App Management > Lumora > Battery usage > allow Background activity and Auto-launch.",
                ),
            ),
            lockScreenNotes = LocalizedText(
                "Realme UI, ColorOS tabanlı pil politikaları uygular; otomatik başlatma izni olmadan derin uykuda durabilir.",
                "Realme UI uses ColorOS-based battery policies; without auto-launch it may pause during deep sleep.",
            ),
        ),
        DeviceProfile(
            brand = DeviceBrand.VIVO,
            displayName = LocalizedText("Vivo", "Vivo"),
            skinName = "Funtouch OS",
            recommendedTier = CompatibilityTier.DEDICATED_AMOLED,
            balRestriction = BalRestrictionLevel.STRICT,
            supportsAodCoexistence = false,
            batteryGuideSteps = listOf(
                LocalizedText(
                    "Ayarlar > Pil > Arka plan güç tüketimi yönetimi > Lumora için 'Yüksek arka plan güç tüketimi' iznini açın.",
                    "Settings > Battery > Background power consumption management > enable 'High background power usage' for Lumora.",
                ),
                LocalizedText(
                    "Uygulama izinleri > Otomatik başlatma ve Kilit ekranında göster izinlerini etkinleştirin.",
                    "App permissions > enable Autostart and Show on lock screen.",
                ),
            ),
            lockScreenNotes = LocalizedText(
                "Funtouch OS kilit ekranı pencere iznini ayrı kontrol eder; verilmezse Seviye 3 önerilir.",
                "Funtouch OS checks lock-screen window permission separately; Tier 3 is recommended if restricted.",
            ),
        ),
        DeviceProfile(
            brand = DeviceBrand.NOTHING,
            displayName = LocalizedText("Nothing", "Nothing"),
            skinName = "Nothing OS",
            recommendedTier = CompatibilityTier.DEDICATED_AMOLED,
            balRestriction = BalRestrictionLevel.LOW,
            supportsAodCoexistence = true,
            batteryGuideSteps = listOf(
                LocalizedText(
                    "Uygulama Bilgileri > Pil > Kısıtlanmamış seçeneğini seçin.",
                    "App Info > Battery > select Unrestricted.",
                ),
            ),
            lockScreenNotes = LocalizedText(
                "Nothing OS sade Android yapısına yakındır; Özel AMOLED Modu düşük sürtünmeyle çalışır.",
                "Nothing OS stays close to stock Android; Dedicated AMOLED Mode runs with minimal friction.",
            ),
        ),
        DeviceProfile(
            brand = DeviceBrand.MOTOROLA,
            displayName = LocalizedText("Motorola", "Motorola"),
            skinName = "Hello UI",
            recommendedTier = CompatibilityTier.DEDICATED_AMOLED,
            balRestriction = BalRestrictionLevel.LOW,
            supportsAodCoexistence = true,
            batteryGuideSteps = listOf(
                LocalizedText(
                    "Ayarlar > Uygulamalar > Lumora > Pil > Kısıtlanmamış seçin.",
                    "Settings > Apps > Lumora > Battery > select Unrestricted.",
                ),
            ),
            lockScreenNotes = LocalizedText(
                "Motorola Hello UI standart Android kilit ekranı API'leriyle uyumludur.",
                "Motorola Hello UI aligns closely with standard Android lock-screen APIs.",
            ),
        ),
        DeviceProfile(
            brand = DeviceBrand.OTHER,
            displayName = LocalizedText("Diğer (Genel Android)", "Other (Generic Android)"),
            skinName = "Android",
            recommendedTier = CompatibilityTier.DEDICATED_AMOLED,
            balRestriction = BalRestrictionLevel.MODERATE,
            supportsAodCoexistence = false,
            batteryGuideSteps = listOf(
                LocalizedText(
                    "Ayarlar > Uygulamalar > Lumora > Pil > Kısıtlanmamış (Pil optimizasyonundan muaf) olarak ayarlayın.",
                    "Settings > Apps > Lumora > Battery > set to Unrestricted (exempt from battery optimization).",
                ),
                LocalizedText(
                    "Cihazınızda 'Otomatik başlatma' veya 'Kilit ekranında göster' izni varsa Lumora için açın.",
                    "If your device has 'Autostart' or 'Show on lock screen' settings, enable them for Lumora.",
                ),
            ),
            lockScreenNotes = LocalizedText(
                "Genel Android profili önce Özel AMOLED Modu (Seviye 2) ile başlar; cihaz kısıtlarsa Cihaz Uyumluluk Testi'nden Seviye 3 seçilebilir.",
                "Generic Android starts with Dedicated AMOLED Mode (Tier 2); if restricted, switch to Tier 3 from Device Compatibility Test.",
            ),
        ),
    )

    fun byBrand(brand: DeviceBrand): DeviceProfile =
        allProfiles.firstOrNull { it.brand == brand } ?: allProfiles.last()

    fun byId(id: String?): DeviceProfile? =
        if (id.isNullOrBlank()) null else allProfiles.firstOrNull { it.brand.id == id }
}
