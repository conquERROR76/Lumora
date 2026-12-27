package com.bykyo.lumora.deviceprofiles

enum class CompatibilityTier(val level: Int) {
    /** Seviye 1: Destekleyen cihazlarda sistem AOD / düşük güç mekanizması entegrasyonu. */
    AOD_INTEGRATION(1),

    /** Seviye 2: Saf siyah (#000000) zemin üzerinde yalnızca seçilen piksel grubunun yakılması. */
    DEDICATED_AMOLED(2),

    /** Seviye 3: Katı BAL/arka plan kısıtlaması olan cihazlarda kısa süreli bildirim efekti. */
    UNIVERSAL_COMPATIBILITY(3),
}

enum class BalRestrictionLevel {
    LOW,
    MODERATE,
    STRICT,
}

enum class DeviceBrand(val id: String) {
    SAMSUNG("samsung"),
    XIAOMI("xiaomi"),
    GOOGLE_PIXEL("pixel"),
    HONOR("honor"),
    HUAWEI("huawei"),
    OPPO("oppo"),
    ONEPLUS("oneplus"),
    REALME("realme"),
    VIVO("vivo"),
    NOTHING("nothing"),
    MOTOROLA("motorola"),
    OTHER("other"),
}

data class LocalizedText(
    val tr: String,
    val en: String,
) {
    fun get(isEnglish: Boolean): String = if (isEnglish) en else tr
}

data class DeviceProfile(
    val brand: DeviceBrand,
    val displayName: LocalizedText,
    val skinName: String,
    val recommendedTier: CompatibilityTier,
    val balRestriction: BalRestrictionLevel,
    val supportsAodCoexistence: Boolean,
    val batteryGuideSteps: List<LocalizedText>,
    val lockScreenNotes: LocalizedText,
    val autoStartHint: LocalizedText? = null,
)

data class DetectedDeviceInfo(
    val manufacturer: String,
    val brandRaw: String,
    val model: String,
    val sdkInt: Int,
    val androidRelease: String,
    val detectedBrand: DeviceBrand,
) {
    val formattedDeviceName: String
        get() {
            val cleanModel = model.trim()
            val cleanMfg = manufacturer.trim()
            return if (cleanModel.startsWith(cleanMfg, ignoreCase = true)) {
                cleanModel
            } else {
                "$cleanMfg $cleanModel".trim()
            }
        }
}
