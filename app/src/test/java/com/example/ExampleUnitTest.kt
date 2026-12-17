package com.example

import com.example.model.NotificationCategory
import com.example.model.WatchFaceConfig
import com.example.service.NotificationFeedBus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun notificationCategorization_mapsMajorAppsCorrectly() {
        assertEquals(
            NotificationCategory.WHATSAPP,
            NotificationFeedBus.categorizePackage("com.whatsapp")
        )
        assertEquals(
            NotificationCategory.INSTAGRAM,
            NotificationFeedBus.categorizePackage("com.instagram.android")
        )
        assertEquals(
            NotificationCategory.PLAY_STORE,
            NotificationFeedBus.categorizePackage("com.android.vending")
        )
        assertEquals(
            NotificationCategory.OTHER,
            NotificationFeedBus.categorizePackage("com.example.other")
        )
    }

    @Test
    fun watchFaceConfig_hasExpectedDefaults() {
        val config = WatchFaceConfig()
        assertTrue(config.useLiveSystemTime)
        assertTrue(config.showBattery)
        assertTrue(config.showDayAndDate)
        assertTrue(config.showStepsComplication)
    }
}
