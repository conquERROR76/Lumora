package com.bykyo.lumora.deviceprofiles

import android.os.Build

object DeviceDetector {

    fun detectCurrentDevice(): DetectedDeviceInfo {
        return detect(
            manufacturer = Build.MANUFACTURER.orEmpty(),
            brandRaw = Build.BRAND.orEmpty(),
            model = Build.MODEL.orEmpty(),
            sdkInt = Build.VERSION.SDK_INT,
            androidRelease = Build.VERSION.RELEASE.orEmpty(),
        )
    }

    fun detect(
        manufacturer: String,
        brandRaw: String,
        model: String,
        sdkInt: Int,
        androidRelease: String,
    ): DetectedDeviceInfo {
        val combined = "$manufacturer $brandRaw $model".lowercase()
        val matchedBrand = when {
            combined.contains("samsung") -> DeviceBrand.SAMSUNG
            combined.contains("xiaomi") || combined.contains("redmi") || combined.contains("poco") -> DeviceBrand.XIAOMI
            combined.contains("google") || combined.contains("pixel") -> DeviceBrand.GOOGLE_PIXEL
            combined.contains("honor") -> DeviceBrand.HONOR
            combined.contains("huawei") -> DeviceBrand.HUAWEI
            combined.contains("oneplus") -> DeviceBrand.ONEPLUS
            combined.contains("realme") -> DeviceBrand.REALME
            combined.contains("oppo") -> DeviceBrand.OPPO
            combined.contains("vivo") || combined.contains("iqoo") -> DeviceBrand.VIVO
            combined.contains("nothing") || combined.contains("cmf") -> DeviceBrand.NOTHING
            combined.contains("motorola") || combined.contains("moto ") -> DeviceBrand.MOTOROLA
            else -> DeviceBrand.OTHER
        }

        return DetectedDeviceInfo(
            manufacturer = manufacturer.ifBlank { "Android" },
            brandRaw = brandRaw.ifBlank { manufacturer.ifBlank { "Android" } },
            model = model.ifBlank { "Device" },
            sdkInt = sdkInt,
            androidRelease = androidRelease.ifBlank { sdkInt.toString() },
            detectedBrand = matchedBrand,
        )
    }
}
