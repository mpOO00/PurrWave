package com.alananasss.kittytune

import com.alananasss.kittytune.core.Prefs
import com.alananasss.kittytune.data.local.PlayerPreferences
import com.alananasss.kittytune.data.local.UiDensity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class UiDensityTest {

    @Test
    fun density_defaults_to_comfortable_and_persists_every_mode() {
        val snapshot = Prefs.snapshot()
        try {
            val prefs = PlayerPreferences()
            Prefs.remove("ui_density_preference")
            assertEquals(UiDensity.COMFORTABLE, prefs.getUiDensity())
            for (density in UiDensity.entries) {
                prefs.setUiDensity(density)
                assertEquals(density, prefs.getUiDensity())
                assertEquals(density, runBlocking { prefs.uiDensityFlow().first() })
            }
            // An unknown stored value falls back instead of crashing.
            Prefs.putString("ui_density_preference", "ULTRA")
            assertEquals(UiDensity.COMFORTABLE, prefs.getUiDensity())
        } finally {
            Prefs.restore(snapshot)
        }
    }

    @Test
    fun scales_grow_from_compact_to_spacious() {
        assertTrue(UiDensity.COMPACT.spacingScale < UiDensity.COMFORTABLE.spacingScale)
        assertTrue(UiDensity.COMFORTABLE.spacingScale < UiDensity.SPACIOUS.spacingScale)
        assertTrue(UiDensity.COMPACT.rowHeightScale < UiDensity.COMFORTABLE.rowHeightScale)
        assertTrue(UiDensity.COMFORTABLE.rowHeightScale < UiDensity.SPACIOUS.rowHeightScale)
        assertTrue(UiDensity.COMPACT.iconScale < UiDensity.COMFORTABLE.iconScale)
        assertTrue(UiDensity.COMFORTABLE.iconScale < UiDensity.SPACIOUS.iconScale)
        assertEquals(1f, UiDensity.COMFORTABLE.spacingScale)
        assertEquals(1f, UiDensity.COMFORTABLE.rowHeightScale)
        assertEquals(1f, UiDensity.COMFORTABLE.iconScale)
    }
}
