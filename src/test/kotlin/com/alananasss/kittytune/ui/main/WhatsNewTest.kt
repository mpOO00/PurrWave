package com.alananasss.kittytune.ui.main

import com.alananasss.kittytune.ui.player.AudioFxPreset
import com.alananasss.kittytune.ui.player.BuiltInAudioFxPresets
import com.alananasss.kittytune.ui.player.EqualizerPresets
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WhatsNewTest {
    @Test
    fun `the card shows once for a new revision after a previous run`() {
        assertTrue(WhatsNew.shouldShow(seenCard = null, hasPriorRun = true, cardId = "card-2"))
        assertTrue(WhatsNew.shouldShow(seenCard = "card-1", hasPriorRun = true, cardId = "card-2"))
        assertFalse(WhatsNew.shouldShow(seenCard = "card-2", hasPriorRun = true, cardId = "card-2"))
    }

    @Test
    fun `a fresh install does not see the update card`() {
        assertFalse(WhatsNew.shouldShow(seenCard = null, hasPriorRun = false, cardId = "card-2"))
        assertFalse(WhatsNew.shouldShow(seenCard = null, hasPriorRun = true, cardId = "  "))
    }

    @Test
    fun `built-in effect presets are valid and uniquely named`() {
        val presets = BuiltInAudioFxPresets.all()
        assertTrue(presets.isNotEmpty())
        for ((name, preset) in presets) {
            assertTrue(name.isNotBlank() && name.length <= AudioFxPreset.MAX_NAME_LENGTH, "name length for $name")
            assertEquals(16, preset.equalizer.bandGainsDb.size, "16 bands for $name")
            assertTrue(preset.equalizer.bandGainsDb.all { it in -12f..12f }, "gains in range for $name")
            assertTrue(preset.activeEffectCount() > 0, "$name turns something on")
            assertEquals(preset.portable(), preset, "$name carries no auto profile")
        }
    }

    @Test
    fun `PurrWave equalizer presets are part of the picker`() {
        val names = EqualizerPresets.all.map { it.name }
        listOf("PurrWave", "PurrWave Night", "PurrWave Club").forEach { assertTrue(it in names, "missing $it") }
        assertTrue(EqualizerPresets.all.all { it.bandGainsDb.size == 16 })
    }
}
