package com.alananasss.kittytune

import androidx.compose.ui.input.key.Key
import com.alananasss.kittytune.core.Prefs
import com.alananasss.kittytune.core.ShortcutAction
import com.alananasss.kittytune.core.ShortcutBinding
import com.alananasss.kittytune.core.ShortcutBindings
import com.alananasss.kittytune.data.local.PlayerPreferences
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ShortcutBindingsTest {

    @Test
    fun defaults_match_the_documented_shortcuts() {
        val d = ShortcutBindings.defaults()
        assertEquals(ShortcutAction.PLAY_PAUSE, ShortcutBindings.matchSingle(d, Key.Spacebar, shift = false))
        assertEquals(ShortcutAction.NEXT_TRACK, ShortcutBindings.matchSingle(d, Key.DirectionRight, shift = true))
        assertEquals(ShortcutAction.SEEK_FORWARD, ShortcutBindings.matchSingle(d, Key.DirectionRight, shift = false))
        assertEquals(ShortcutAction.MUTE, ShortcutBindings.matchSingle(d, Key.M, shift = false))
        assertEquals(ShortcutAction.LIKE, ShortcutBindings.matchSingle(d, Key.L, shift = false))
        assertEquals(ShortcutAction.SHOW_SHORTCUTS, ShortcutBindings.matchSingle(d, Key.H, shift = false))
        // G-sequences live in their own namespace and do not clash with plain single keys.
        assertEquals(ShortcutAction.NAV_LIKES, ShortcutBindings.matchSequence(d, Key.L))
        assertEquals(ShortcutAction.NAV_LIBRARY, ShortcutBindings.matchSequence(d, Key.C))
        assertEquals(ShortcutAction.NAV_HISTORY, ShortcutBindings.matchSequence(d, Key.H))
        assertEquals(ShortcutAction.NAV_FEED, ShortcutBindings.matchSequence(d, Key.S))
        assertEquals(ShortcutAction.NAV_PROFILE, ShortcutBindings.matchSequence(d, Key.P))
        assertNull(ShortcutBindings.matchSingle(d, Key.G, shift = false))
    }

    @Test
    fun rebind_swaps_keys_when_the_new_key_is_taken() {
        val d = ShortcutBindings.defaults()
        // Pluto: binding Like to P takes P from "now playing", which receives L in return.
        val next = ShortcutBindings.rebind(d, ShortcutAction.LIKE, ShortcutBinding(Key.P))
        assertEquals(ShortcutBinding(Key.P), next.getValue(ShortcutAction.LIKE))
        assertEquals(ShortcutBinding(Key.L), next.getValue(ShortcutAction.NOW_PLAYING))
        assertEquals(ShortcutAction.LIKE, ShortcutBindings.matchSingle(next, Key.P, shift = false))
        assertEquals(ShortcutAction.NOW_PLAYING, ShortcutBindings.matchSingle(next, Key.L, shift = false))
        // Every single action still has a distinct binding.
        val single = ShortcutAction.entries.filter { !it.isSequence }.map { next.getValue(it) }
        assertEquals(single.size, single.toSet().size)
    }

    @Test
    fun rebind_sequence_swaps_only_with_other_sequences() {
        val d = ShortcutBindings.defaults()
        val next = ShortcutBindings.rebind(d, ShortcutAction.NAV_LIKES, ShortcutBinding(Key.C))
        assertEquals(ShortcutBinding(Key.C), next.getValue(ShortcutAction.NAV_LIKES))
        assertEquals(ShortcutBinding(Key.L), next.getValue(ShortcutAction.NAV_LIBRARY))
        // The single "like" on plain L is untouched.
        assertEquals(ShortcutBinding(Key.L), next.getValue(ShortcutAction.LIKE))
        // A sequence key never carries Shift.
        val shifted = ShortcutBindings.rebind(d, ShortcutAction.NAV_FEED, ShortcutBinding(Key.X, shift = true))
        assertEquals(ShortcutBinding(Key.X), shifted.getValue(ShortcutAction.NAV_FEED))
    }

    @Test
    fun unsupported_bindings_are_rejected() {
        val d = ShortcutBindings.defaults()
        // Plain G arms the sequences and cannot be a single shortcut.
        assertFalse(ShortcutBindings.isBindable(ShortcutAction.LIKE, ShortcutBinding(Key.G, shift = false)))
        // Shift + G is fine.
        assertTrue(ShortcutBindings.isBindable(ShortcutAction.LIKE, ShortcutBinding(Key.G, shift = true)))
        // Digits stay with seeking; Escape stays with closing.
        assertFalse(ShortcutBindings.isBindable(ShortcutAction.LIKE, ShortcutBinding(Key.One)))
        assertFalse(ShortcutBindings.isBindable(ShortcutAction.LIKE, ShortcutBinding(Key.Escape)))
        // A sequence key never takes Shift.
        assertFalse(ShortcutBindings.isBindable(ShortcutAction.NAV_LIKES, ShortcutBinding(Key.X, shift = true)))
        assertTrue(ShortcutBindings.isBindable(ShortcutAction.LIKE, ShortcutBinding(Key.Spacebar)))
        assertEquals(d.size, ShortcutBindings.defaults().size)
    }

    @Test
    fun encode_decode_round_trip() {
        val changed = ShortcutBindings.rebind(
            ShortcutBindings.defaults(),
            ShortcutAction.PLAY_PAUSE,
            ShortcutBinding(Key.B, shift = true),
        )
        val withSeq = ShortcutBindings.rebind(changed, ShortcutAction.NAV_HISTORY, ShortcutBinding(Key.V))
        val decoded = ShortcutBindings.decode(ShortcutBindings.encode(withSeq))
        assertEquals(withSeq, decoded)
    }

    @Test
    fun decode_recovers_from_garbage_and_duplicates() {
        val decoded = ShortcutBindings.decode("like=NOPE;nav_likes=shift+X;mute=shift+Q;nonsense;=A")
        // Garbage falls back to the default.
        assertEquals(ShortcutBinding(Key.L), decoded.getValue(ShortcutAction.LIKE))
        // A sequence with Shift falls back to its default too.
        assertEquals(ShortcutBinding(Key.L), decoded.getValue(ShortcutAction.NAV_LIKES))
        // A valid override survives.
        assertEquals(ShortcutBinding(Key.Q, shift = true), decoded.getValue(ShortcutAction.MUTE))
        // Duplicated keys are resolved: the earlier action keeps the key, the next falls back to its default.
        val dup = ShortcutBindings.decode("like=M;mute=M")
        assertEquals(ShortcutBinding(Key.M), dup.getValue(ShortcutAction.MUTE))
        assertEquals(ShortcutBinding(Key.L), dup.getValue(ShortcutAction.LIKE))
        val singles = ShortcutAction.entries.filter { !it.isSequence }.map { dup.getValue(it) }
        assertEquals(singles.size, singles.toSet().size)
        // Every action is present.
        assertEquals(ShortcutAction.entries.toSet(), decoded.keys)
    }

    @Test
    fun load_save_reset_through_prefs() {
        val snapshot = Prefs.snapshot()
        try {
            val prefs = PlayerPreferences()
            ShortcutBindings.reset(prefs)
            assertEquals(ShortcutBindings.defaults(), ShortcutBindings.load(prefs))

            val changed = ShortcutBindings.rebind(
                ShortcutBindings.defaults(),
                ShortcutAction.SHOW_SHORTCUTS,
                ShortcutBinding(Key.K),
            )
            ShortcutBindings.save(prefs, changed)
            assertEquals(changed, ShortcutBindings.load(prefs))

            ShortcutBindings.reset(prefs)
            assertEquals(ShortcutBindings.defaults(), ShortcutBindings.load(prefs))
        } finally {
            Prefs.restore(snapshot)
        }
    }

    @Test
    fun display_keys_format_is_understood_by_the_dialog() {
        val d = ShortcutBindings.defaults()
        assertEquals("shift + →", ShortcutBindings.displayKeys(ShortcutAction.NEXT_TRACK, d.getValue(ShortcutAction.NEXT_TRACK)))
        assertEquals("G then L", ShortcutBindings.displayKeys(ShortcutAction.NAV_LIKES, d.getValue(ShortcutAction.NAV_LIKES)))
        assertEquals("shortcut_key_space", ShortcutBindings.displayKeys(ShortcutAction.PLAY_PAUSE, d.getValue(ShortcutAction.PLAY_PAUSE)))
        assertNotNull(ShortcutBindings.keyLabel(Key.Spacebar))
    }
}
