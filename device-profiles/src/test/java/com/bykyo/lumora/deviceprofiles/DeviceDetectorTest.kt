package com.bykyo.lumora.deviceprofiles

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DeviceDetectorTest {

    @Test
    fun detectsSamsungGalaxyCorrectly() {
        val info = DeviceDetector.detect(
            manufacturer = "samsung",
            brandRaw = "samsung",
            model = "SM-S928B",
            sdkInt = 35,
            androidRelease = "15",
        )
        assertEquals(DeviceBrand.SAMSUNG, info.detectedBrand)
        assertEquals("One UI", DeviceProfileRegistry.byBrand(info.detectedBrand).skinName)
    }

    @Test
    fun detectsXiaomiSubBrandsAsXiaomi() {
        val redmi = DeviceDetector.detect("Xiaomi", "Redmi", "2311DRK48G", 34, "14")
        val poco = DeviceDetector.detect("Xiaomi", "POCO", "POCO F6", 34, "14")
        assertEquals(DeviceBrand.XIAOMI, redmi.detectedBrand)
        assertEquals(DeviceBrand.XIAOMI, poco.detectedBrand)
        assertEquals("Redmi", redmi.brandBadgeLabel)
        assertEquals("POCO", poco.brandBadgeLabel)
    }

    @Test
    fun detectsPixelHonorAndFallback() {
        val pixel = DeviceDetector.detect("Google", "google", "Pixel 9 Pro", 35, "15")
        val honor = DeviceDetector.detect("HONOR", "HONOR", "Magic6 Pro", 34, "14")
        val unknown = DeviceDetector.detect("AcmeCorp", "Acme", "X1", 33, "13")
        assertEquals(DeviceBrand.GOOGLE_PIXEL, pixel.detectedBrand)
        assertEquals(DeviceBrand.HONOR, honor.detectedBrand)
        assertEquals(DeviceBrand.OTHER, unknown.detectedBrand)
    }

    @Test
    fun registryContainsAllTwelveProfilesWithGuides() {
        assertEquals(12, DeviceProfileRegistry.allProfiles.size)
        DeviceProfileRegistry.allProfiles.forEach { profile ->
            assertTrue(profile.batteryGuideSteps.isNotEmpty())
            assertTrue(profile.displayName.tr.isNotBlank())
            assertTrue(profile.displayName.en.isNotBlank())
        }
    }
}
