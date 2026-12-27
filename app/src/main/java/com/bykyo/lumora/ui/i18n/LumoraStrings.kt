package com.bykyo.lumora.ui.i18n

import com.bykyo.lumora.core.model.AppLanguage
import com.bykyo.lumora.core.model.LightStyle
import com.bykyo.lumora.core.model.NotificationPriorityFilter
import com.bykyo.lumora.deviceprofiles.CompatibilityTier

data class LumoraStrings(
    val isEnglish: Boolean,
    val slogan: String,
    val active: String,
    val paused: String,
    val livePreview: String,
    val setupWizard: String,
    val continueText: String,
    val skipForNow: String,
    val changeBrand: String,
    val autoDetected: String,
    val manualSelected: String,
    val resetAutoDetect: String,

    // Navigation / Sections
    val navHome: String,
    val navLight: String,
    val navApps: String,
    val navHealth: String,
    val navSettings: String,

    // Setup Wizard
    val setupWelcomeTitle: String,
    val setupWelcomeSubtitle: String,
    val detectedDeviceTitle: String,
    val permissionsChecklist: String,
    val notifAccessTitle: String,
    val notifAccessDesc: String,
    val batteryExemptionTitle: String,
    val batteryExemptionDesc: String,
    val granted: String,
    val grantNow: String,
    val compatibilityTierTitle: String,
    val completeSetup: String,

    // Dashboard
    val serviceConnected: String,
    val serviceDisconnected: String,
    val estimatedBattery24h: String,
    val activeNotificationsCount: String,
    val shownTodayCount: String,
    val quickActions: String,
    val cardLightTitle: String,
    val cardLightDesc: String,
    val cardAppsTitle: String,
    val cardAppsDesc: String,
    val cardHealthTitle: String,
    val cardHealthDesc: String,
    val cardCompatTitle: String,
    val cardCompatDesc: String,

    // Light Editor
    val lightStyleSection: String,
    val positionHint: String,
    val defaultColorTitle: String,
    val positionX: String,
    val positionY: String,
    val lightSize: String,
    val brightness: String,
    val blinkInterval: String,
    val animationSpeed: String,
    val multiNotifCycleTitle: String,
    val multiNotifCycleDesc: String,
    val chargingLightTitle: String,
    val chargingLightDesc: String,
    val lowBatteryIndicatorTitle: String,
    val lowBatteryIndicatorDesc: String,
    val fullscreenPreview: String,

    // Apps & Colors
    val searchAppsHint: String,
    val priorityFilterTitle: String,
    val ignoreOngoingTitle: String,
    val ignoreOngoingDesc: String,
    val contactRulesTitle: String,
    val addContactRule: String,
    val contactNameHint: String,
    val add: String,
    val installedAppsTitle: String,
    val noContactsYet: String,

    // Health & Battery
    val pocketDetectTitle: String,
    val pocketDetectDesc: String,
    val faceDownDetectTitle: String,
    val faceDownDetectDesc: String,
    val burnInTitle: String,
    val burnInDesc: String,
    val burnInIntervalLabel: String,
    val sleepScheduleTitle: String,
    val sleepScheduleDesc: String,
    val sleepStartLabel: String,
    val sleepEndLabel: String,
    val autoOffLabel: String,
    val lowBatteryCutoffTitle: String,
    val lowBatteryCutoffDesc: String,
    val batteryStatsTitle: String,
    val batteryStatsDisclaimer: String,

    // Device Profile & Compatibility Test
    val brandGuideTitle: String,
    val openAppSettings: String,
    val verificationTitle: String,
    val verificationDisclaimer: String,
    val test1LockScreen: String,
    val test2InstantDismiss: String,
    val test3DeepDoze: String,
    val test4EightHourBattery: String,
    val testAmoledNow: String,
    val simulateNotification: String,
    val clearSimulated: String,

    // Settings & About
    val languageTitle: String,
    val languageSubtitle: String,
    val reopenSetupWizard: String,
    val supportSection: String,
    val buyMeACoffee: String,
    val buyMeACoffeeDesc: String,
    val githubIssues: String,
    val githubIssuesDesc: String,
    val privacyTitle: String,
    val privacyBody: String,
    val versionLabel: String,
) {
    fun lightStyleName(style: LightStyle): String = when (style) {
        LightStyle.CLASSIC_DOT -> if (isEnglish) "Classic LED Dot" else "Klasik LED Noktası"
        LightStyle.CAMERA_RING -> if (isEnglish) "Camera Ring" else "Kamera Halkası"
        LightStyle.ROTATING_CAMERA_RING -> if (isEnglish) "Rotating Ring" else "Dönen Halka"
        LightStyle.EDGE_GLOW -> if (isEnglish) "Edge Glow" else "Ekran Kenarı"
        LightStyle.BREATHING_DOT -> if (isEnglish) "Breathing Light" else "Nefes Alan Işık"
        LightStyle.DOUBLE_PULSE -> if (isEnglish) "Double Pulse" else "Çift Vuruş"
    }

    fun tierName(tier: CompatibilityTier): String = when (tier) {
        CompatibilityTier.AOD_INTEGRATION -> if (isEnglish) "Tier 1 · AOD Integration" else "Seviye 1 · AOD Entegrasyonu"
        CompatibilityTier.DEDICATED_AMOLED -> if (isEnglish) "Tier 2 · Dedicated AMOLED" else "Seviye 2 · Özel AMOLED Modu"
        CompatibilityTier.UNIVERSAL_COMPATIBILITY -> if (isEnglish) "Tier 3 · Universal Mode" else "Seviye 3 · Genel Uyumluluk"
    }

    fun tierDescription(tier: CompatibilityTier): String = when (tier) {
        CompatibilityTier.AOD_INTEGRATION -> if (isEnglish) {
            "Coexists with system low-power AOD on supported devices."
        } else {
            "Destekleyen cihazlarda sistemin düşük güç AOD yapısıyla uyumlu çalışır."
        }
        CompatibilityTier.DEDICATED_AMOLED -> if (isEnglish) {
            "Lights only the selected pixel group on a pure black (#000000) AMOLED canvas."
        } else {
            "Saf siyah (#000000) zemin üzerinde yalnızca seçilen piksel grubunu yakar."
        }
        CompatibilityTier.UNIVERSAL_COMPATIBILITY -> if (isEnglish) {
            "Short 10-second burst mode for devices with strict background launch limits."
        } else {
            "Arka plan kısıtlaması katı cihazlarda 10 saniyelik kısa süreli bildirim efekti."
        }
    }

    fun priorityName(filter: NotificationPriorityFilter): String = when (filter) {
        NotificationPriorityFilter.ALL -> if (isEnglish) "All Notifications" else "Tüm Bildirimler"
        NotificationPriorityFilter.DEFAULT_AND_HIGH -> if (isEnglish) "Default & High" else "Normal ve Yüksek"
        NotificationPriorityFilter.HIGH_ONLY -> if (isEnglish) "High Priority Only" else "Sadece Yüksek Öncelik"
    }

    companion object {
        fun forLanguage(language: AppLanguage): LumoraStrings =
            if (language == AppLanguage.EN) EN else TR

        val TR = LumoraStrings(
            isEnglish = false,
            slogan = "Bildirimlerine ışık kat.",
            active = "Aktif",
            paused = "Duraklatıldı",
            livePreview = "Canlı Önizleme",
            setupWizard = "Kurulum Sihirbazı",
            continueText = "Devam Et",
            skipForNow = "Şimdilik Geç",
            changeBrand = "Markayı Değiştir",
            autoDetected = "Otomatik Algılandı",
            manualSelected = "Manuel Seçildi",
            resetAutoDetect = "Otomatik Algılamaya Dön",

            navHome = "Panel",
            navLight = "Işık",
            navApps = "Uygulamalar",
            navHealth = "Sağlık",
            navSettings = "Ayarlar",

            setupWelcomeTitle = "Cihazına Özel Kurulum",
            setupWelcomeSubtitle = "Rootsuz, çevrimdışı ve reklamsız AMOLED bildirim ışığı. Marka seçimi üretici kısıtlamalarını kaldırmaz; cihazın için en doğru izin ve stratejiyi belirler.",
            detectedDeviceTitle = "Algılanan Cihaz",
            permissionsChecklist = "Gerekli İzinler",
            notifAccessTitle = "Bildirim Erişimi",
            notifAccessDesc = "Gelen ve okunan bildirimleri anında yakalamak için gereklidir.",
            batteryExemptionTitle = "Pil Optimizasyonu Muafiyeti",
            batteryExemptionDesc = "Derin uyku (Doze) sonrası servisin uyanabilmesi için önerilir.",
            granted = "Verildi",
            grantNow = "İzin Ver",
            compatibilityTierTitle = "Uyumluluk Seviyesi",
            completeSetup = "Kurulumu Tamamla",

            serviceConnected = "Bildirim Dinleyici Bağlı",
            serviceDisconnected = "Bildirim Erişimi Gerekli",
            estimatedBattery24h = "Tahmini Pil Etkisi",
            activeNotificationsCount = "Bekleyen Bildirim",
            shownTodayCount = "Bugün Gösterilen",
            quickActions = "Hızlı Erişim",
            cardLightTitle = "Işık Tasarımı & Konum",
            cardLightDesc = "Nokta, kamera halkası, kenar ışığı ve piksel hassasiyetinde konum.",
            cardAppsTitle = "Uygulamalar & Renkler",
            cardAppsDesc = "Uygulama ve kişi bazlı bildirim renkleri, öncelik filtresi.",
            cardHealthTitle = "Pil & Ekran Sağlığı",
            cardHealthDesc = "Cep, yüzüstü algılama, yanık koruma ve uyku saatleri.",
            cardCompatTitle = "Cihaz Profili & Uyumluluk Testi",
            cardCompatDesc = "12 marka rehberi ve 4 kritik gerçek cihaz doğrulama testi.",

            lightStyleSection = "Işık Tasarımı",
            positionHint = "Konumu ayarlamak için siyah alana dokun veya sürükle",
            defaultColorTitle = "Varsayılan Işık Rengi",
            positionX = "Yatay Konum (X)",
            positionY = "Dikey Konum (Y)",
            lightSize = "Işık Boyutu",
            brightness = "Parlaklık",
            blinkInterval = "Yanıp Sönme Aralığı",
            animationSpeed = "Animasyon Hızı",
            multiNotifCycleTitle = "Çoklu Bildirim Renk Döngüsü",
            multiNotifCycleDesc = "Birden fazla bildirim varsa renkler sırayla döner.",
            chargingLightTitle = "Şarj Durumu Işığı",
            chargingLightDesc = "Cihaz şarj olurken seçili renkte durum ışığı gösterir.",
            lowBatteryIndicatorTitle = "Düşük Pil Göstergesi",
            lowBatteryIndicatorDesc = "Pil kritik seviyeye düştüğünde uyarı rengi yakar.",
            fullscreenPreview = "Tam Ekran AMOLED Önizle",

            searchAppsHint = "Uygulama ara...",
            priorityFilterTitle = "Bildirim Önceliği Filtresi",
            ignoreOngoingTitle = "Kalıcı Bildirimleri Yoksay",
            ignoreOngoingDesc = "Müzik çalar, zamanlayıcı gibi sürekli bildirimleri atlar.",
            contactRulesTitle = "Kişi Bazlı Renkler",
            addContactRule = "Kişi Ekle",
            contactNameHint = "Kişi adı veya başlık metni (ör. Annem)",
            add = "Ekle",
            installedAppsTitle = "Yüklü Uygulamalar",
            noContactsYet = "Henüz kişi kuralı eklenmedi.",

            pocketDetectTitle = "Cepte Algılama",
            pocketDetectDesc = "Yakınlık sensörü kapalıyken ışığı otomatik söndürür.",
            faceDownDetectTitle = "Yüzüstü Algılama",
            faceDownDetectDesc = "Telefon masaya yüzüstü konduğunda ışığı kapatır.",
            burnInTitle = "AMOLED Yanık (Burn-in) Koruması",
            burnInDesc = "Belirli aralıklarla birkaç piksellik mikro konum kaydırması yapar.",
            burnInIntervalLabel = "Kaydırma Aralığı",
            sleepScheduleTitle = "Uyku Saatleri / Rahatsız Etme",
            sleepScheduleDesc = "Belirlenen saatler arasında bildirim ışığını devre dışı bırakır.",
            sleepStartLabel = "Başlangıç Saati",
            sleepEndLabel = "Bitiş Saati",
            autoOffLabel = "Otomatik Söndürme Süresi",
            lowBatteryCutoffTitle = "Düşük Pil Kesicisi",
            lowBatteryCutoffDesc = "Seçilen pil yüzdesinin altında ışığı otomatik kapatır.",
            batteryStatsTitle = "Yerel Pil Takibi (Tahmini)",
            batteryStatsDisclaimer = "Bu değer aktif süreye göre yerel bir tahmindir; kesin sonuç için fiziksel cihazda 8 saatlik ölçüm yapılmalıdır.",

            brandGuideTitle = "Markaya Özel Pil & İzin Rehberi",
            openAppSettings = "Uygulama Ayarlarını Aç",
            verificationTitle = "4 Kritik Gerçek Cihaz Doğrulama Testi",
            verificationDisclaimer = "Emülatör testi yeterli değildir. Gerçek AMOLED panelde test edip sonuçları işaretleyin.",
            test1LockScreen = "1. Kilit ekranını göstermeden saf siyah katmanda ışık yandı",
            test2InstantDismiss = "2. Bildirim okununca / kaldırılınca ışık anında söndü",
            test3DeepDoze = "3. Uzun Doze beklemesinden sonra servis uyanıp çalıştı",
            test4EightHourBattery = "4. 8 saatlik bekleme pil ölçümü (%)",
            testAmoledNow = "AMOLED Katmanını Test Et",
            simulateNotification = "Test Bildirimi Ekle",
            clearSimulated = "Testleri Temizle",

            languageTitle = "Uygulama Dili",
            languageSubtitle = "Türkçe ve İngilizce arasında anında geçiş yapın.",
            reopenSetupWizard = "Kurulum Sihirbazını Aç",
            supportSection = "Destek & Geri Bildirim",
            buyMeACoffee = "Buy Me a Coffee",
            buyMeACoffeeDesc = "Lumora'nın gelişimini destekleyin (buymeacoffee.com/bykyo)",
            githubIssues = "GitHub Öneri / Geri Bildirim",
            githubIssuesDesc = "Hata bildirin, cihaz profili veya özellik önerin (Issues)",
            privacyTitle = "Çevrimdışı & Reklamsız Gizlilik",
            privacyBody = "Lumora tamamen çevrimdışı çalışır; reklam, izleyici veya analitik içermez. Bildirim verileri cihazınızdan asla dışarı çıkmaz.",
            versionLabel = "Sürüm",
        )

        val EN = LumoraStrings(
            isEnglish = true,
            slogan = "Light up your notifications.",
            active = "Active",
            paused = "Paused",
            livePreview = "Live Preview",
            setupWizard = "Setup Wizard",
            continueText = "Continue",
            skipForNow = "Skip for Now",
            changeBrand = "Change Brand",
            autoDetected = "Auto-Detected",
            manualSelected = "Manually Selected",
            resetAutoDetect = "Reset to Auto-Detect",

            navHome = "Home",
            navLight = "Light",
            navApps = "Apps",
            navHealth = "Health",
            navSettings = "Settings",

            setupWelcomeTitle = "Device-Tailored Setup",
            setupWelcomeSubtitle = "Rootless, offline, and ad-free AMOLED notification light. Selecting a brand does not bypass OEM limits; it picks the best strategy and permission guide for your phone.",
            detectedDeviceTitle = "Detected Device",
            permissionsChecklist = "Required Permissions",
            notifAccessTitle = "Notification Access",
            notifAccessDesc = "Required to detect incoming and dismissed notifications instantly.",
            batteryExemptionTitle = "Battery Optimization Exemption",
            batteryExemptionDesc = "Recommended so the listener wakes reliably after deep Doze.",
            granted = "Granted",
            grantNow = "Grant",
            compatibilityTierTitle = "Compatibility Tier",
            completeSetup = "Finish Setup",

            serviceConnected = "Notification Listener Connected",
            serviceDisconnected = "Notification Access Required",
            estimatedBattery24h = "Est. Battery Impact",
            activeNotificationsCount = "Pending Alerts",
            shownTodayCount = "Shown Today",
            quickActions = "Quick Access",
            cardLightTitle = "Light Design & Position",
            cardLightDesc = "Dot, camera ring, edge glow, and pixel-level positioning.",
            cardAppsTitle = "Apps & Colors",
            cardAppsDesc = "Per-app and per-contact notification colors, priority filter.",
            cardHealthTitle = "Battery & Screen Health",
            cardHealthDesc = "Pocket, face-down detection, burn-in shift, and sleep hours.",
            cardCompatTitle = "Device Profile & Compatibility",
            cardCompatDesc = "12 brand guides and 4 physical-device verification tests.",

            lightStyleSection = "Light Style",
            positionHint = "Tap or drag on the pure black canvas to position the light",
            defaultColorTitle = "Default Light Color",
            positionX = "Horizontal Position (X)",
            positionY = "Vertical Position (Y)",
            lightSize = "Light Size",
            brightness = "Brightness",
            blinkInterval = "Blink Interval",
            animationSpeed = "Animation Speed",
            multiNotifCycleTitle = "Multi-Notification Color Cycle",
            multiNotifCycleDesc = "Cycles through each pending notification's color in order.",
            chargingLightTitle = "Charging Status Light",
            chargingLightDesc = "Displays a subtle indicator while the device is charging.",
            lowBatteryIndicatorTitle = "Low Battery Indicator",
            lowBatteryIndicatorDesc = "Shows a warning color when battery reaches a critical level.",
            fullscreenPreview = "Fullscreen AMOLED Preview",

            searchAppsHint = "Search installed apps...",
            priorityFilterTitle = "Notification Priority Filter",
            ignoreOngoingTitle = "Ignore Ongoing Notifications",
            ignoreOngoingDesc = "Skips persistent notifications like media players or timers.",
            contactRulesTitle = "Contact-Based Colors",
            addContactRule = "Add Contact",
            contactNameHint = "Contact name or title match (e.g. Mom)",
            add = "Add",
            installedAppsTitle = "Installed Apps",
            noContactsYet = "No contact rules added yet.",

            pocketDetectTitle = "Pocket Detection",
            pocketDetectDesc = "Turns off the light automatically when proximity is covered.",
            faceDownDetectTitle = "Face-Down Detection",
            faceDownDetectDesc = "Disables the light when the phone rests face-down on a surface.",
            burnInTitle = "AMOLED Burn-In Protection",
            burnInDesc = "Applies periodic micro pixel shifts to distribute panel wear.",
            burnInIntervalLabel = "Shift Interval",
            sleepScheduleTitle = "Sleep Schedule / Do Not Disturb",
            sleepScheduleDesc = "Disables the notification light during scheduled quiet hours.",
            sleepStartLabel = "Start Hour",
            sleepEndLabel = "End Hour",
            autoOffLabel = "Auto Turn-Off Timeout",
            lowBatteryCutoffTitle = "Low Battery Cutoff",
            lowBatteryCutoffDesc = "Automatically disables the light below the chosen battery level.",
            batteryStatsTitle = "Local Battery Tracking (Estimate)",
            batteryStatsDisclaimer = "This figure is a local estimate from active time; perform an 8-hour physical-device test for exact numbers.",

            brandGuideTitle = "Brand-Specific Battery & Permission Guide",
            openAppSettings = "Open App Settings",
            verificationTitle = "4 Critical Physical-Device Checks",
            verificationDisclaimer = "Emulator tests are not enough. Verify on a real AMOLED device and check off each result.",
            test1LockScreen = "1. Light displays on pure black layer without showing lock screen UI",
            test2InstantDismiss = "2. Light turns off immediately when notification is dismissed",
            test3DeepDoze = "3. Listener wakes up reliably after extended Doze sleep",
            test4EightHourBattery = "4. 8-hour standby battery measurement (%)",
            testAmoledNow = "Test AMOLED Layer Now",
            simulateNotification = "Add Test Notification",
            clearSimulated = "Clear Test Alerts",

            languageTitle = "App Language",
            languageSubtitle = "Switch instantly between Turkish and English.",
            reopenSetupWizard = "Reopen Setup Wizard",
            supportSection = "Support & Feedback",
            buyMeACoffee = "Buy Me a Coffee",
            buyMeACoffeeDesc = "Support Lumora development (buymeacoffee.com/bykyo)",
            githubIssues = "GitHub Suggestions / Feedback",
            githubIssuesDesc = "Report bugs, request device profiles or features (Issues)",
            privacyTitle = "Offline & Ad-Free Privacy",
            privacyBody = "Lumora works completely offline with zero ads, trackers, or analytics. Notification data never leaves your device.",
            versionLabel = "Version",
        )
    }
}
