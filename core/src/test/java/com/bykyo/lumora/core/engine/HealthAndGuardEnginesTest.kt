package com.bykyo.lumora.core.engine

import com.bykyo.lumora.core.model.AppColorRule
import com.bykyo.lumora.core.model.ContactColorRule
import com.bykyo.lumora.core.model.LightStyle
import com.bykyo.lumora.core.model.LumoraSettings
import com.bykyo.lumora.core.model.NotificationPriorityFilter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HealthAndGuardEnginesTest {

    @Test
    fun sleepScheduleHandlesOvernightSpan() {
        assertTrue(
            SleepScheduleEvaluator.isWithinSleepSchedule(
                enabled = true,
                startHour = 23,
                startMinute = 0,
                endHour = 7,
                endMinute = 0,
                currentHour = 2,
                currentMinute = 30,
            ),
        )
        assertFalse(
            SleepScheduleEvaluator.isWithinSleepSchedule(
                enabled = true,
                startHour = 23,
                startMinute = 0,
                endHour = 7,
                endMinute = 0,
                currentHour = 14,
                currentMinute = 0,
            ),
        )
    }

    @Test
    fun burnInProtectionProducesNonZeroMicroShiftAfterInterval() {
        val initial = BurnInProtectionEngine.computeOffset(enabled = true, elapsedSeconds = 0, intervalSeconds = 60)
        val shifted = BurnInProtectionEngine.computeOffset(enabled = true, elapsedSeconds = 65, intervalSeconds = 60)
        assertEquals(PixelOffset(0f, 0f), initial)
        assertNotEquals(initial, shifted)
    }

    @Test
    fun batteryGuardSuppressesBelowThresholdUnlessCharging() {
        assertTrue(BatteryGuard.shouldSuppressForLowBattery(true, 15, 12, isCharging = false))
        assertFalse(BatteryGuard.shouldSuppressForLowBattery(true, 15, 12, isCharging = true))
        assertFalse(BatteryGuard.shouldSuppressForLowBattery(true, 15, 50, isCharging = false))
    }

    @Test
    fun notificationColorResolverPrioritizesContactOverAppAndRespectsDisabledApps() {
        val settings = LumoraSettings(
            defaultColorArgb = 0xFFFFDD00L,
            appRules = listOf(
                AppColorRule("com.whatsapp", "WhatsApp", 0xFF22C55EL, enabled = true),
                AppColorRule("com.spam.app", "Spam", 0xFFEF4444L, enabled = false),
            ),
            contactRules = listOf(
                ContactColorRule("1", "Annem", 0xFFEC4899L, enabled = true),
            ),
        )

        assertEquals(0xFFEC4899L, NotificationColorResolver.resolveColorOrNull(settings, "com.whatsapp", "Annem (2 mesaj)"))
        assertEquals(0xFF22C55EL, NotificationColorResolver.resolveColorOrNull(settings, "com.whatsapp", "Ahmet"))
        assertEquals(0xFFFFDD00L, NotificationColorResolver.resolveColorOrNull(settings, "com.telegram", "Demo"))
        assertNull(NotificationColorResolver.resolveColorOrNull(settings, "com.spam.app", "Annem"))
    }

    @Test
    fun priorityFilterChecksImportanceLevels() {
        assertTrue(NotificationColorResolver.passesPriorityFilter(NotificationPriorityFilter.ALL, 2))
        assertFalse(NotificationColorResolver.passesPriorityFilter(NotificationPriorityFilter.DEFAULT_AND_HIGH, 2))
        assertTrue(NotificationColorResolver.passesPriorityFilter(NotificationPriorityFilter.DEFAULT_AND_HIGH, 3))
        assertFalse(NotificationColorResolver.passesPriorityFilter(NotificationPriorityFilter.HIGH_ONLY, 3))
        assertTrue(NotificationColorResolver.passesPriorityFilter(NotificationPriorityFilter.HIGH_ONLY, 4))
    }

    @Test
    fun perAppShapeAndOnlySelectedAppsModeWorkCorrectly() {
        val settings = LumoraSettings(
            lightStyle = LightStyle.CLASSIC_DOT,
            onlySelectedAppsMode = true,
            appRules = listOf(
                AppColorRule(
                    packageName = "com.whatsapp",
                    appLabel = "WhatsApp",
                    colorArgb = 0xFF22C55EL,
                    enabled = true,
                    lightStyleOverride = LightStyle.CAMERA_RING,
                ),
            ),
            contactRules = listOf(
                ContactColorRule(
                    id = "c1",
                    contactQuery = "VIP",
                    colorArgb = 0xFFFFDD00L,
                    enabled = true,
                    lightStyleOverride = LightStyle.STAR_SPARKLE,
                ),
            ),
        )

        val wa = NotificationColorResolver.resolveAppearanceOrNull(settings, "com.whatsapp", "Ali")
        assertEquals(0xFF22C55EL, wa?.colorArgb)
        assertEquals(LightStyle.CAMERA_RING, wa?.lightStyle)

        val vip = NotificationColorResolver.resolveAppearanceOrNull(settings, "com.whatsapp", "VIP Mesaj")
        assertEquals(0xFFFFDD00L, vip?.colorArgb)
        assertEquals(LightStyle.STAR_SPARKLE, vip?.lightStyle)

        // Unselected app must be blocked in onlySelectedAppsMode
        assertNull(NotificationColorResolver.resolveAppearanceOrNull(settings, "com.instagram", "Test"))
    }
}
