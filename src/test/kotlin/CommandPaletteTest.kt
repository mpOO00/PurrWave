package com.alananasss.kittytune

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.ui.input.key.Key
import com.alananasss.kittytune.core.ShortcutAction
import com.alananasss.kittytune.core.ShortcutBinding
import com.alananasss.kittytune.core.ShortcutBindings
import com.alananasss.kittytune.core.Strings
import com.alananasss.kittytune.ui.main.PaletteCommand
import com.alananasss.kittytune.ui.main.buildPaletteCommands
import com.alananasss.kittytune.ui.main.filterPaletteCommands
import com.alananasss.kittytune.ui.main.normalizePaletteText
import com.alananasss.kittytune.ui.main.paletteShortcutHint
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CommandPaletteTest {

    private fun command(id: String, title: String, keywords: List<String> = emptyList()) =
        PaletteCommand(id = id, title = title, section = "section", icon = Icons.Rounded.Home, keywords = keywords, onRun = {})

    @Test
    fun empty_query_keeps_every_command_in_order() {
        val commands = listOf(command("a", "Home"), command("b", "Settings"))
        assertEquals(commands, filterPaletteCommands(commands, "   "))
    }

    @Test
    fun title_matches_rank_above_keyword_matches() {
        val commands = listOf(
            command("kw", "Volume up", keywords = listOf("settings")),
            command("contains", "Reset settings"),
            command("prefix", "Settings and more"),
            command("exact", "Settings"),
        )
        val ids = filterPaletteCommands(commands, "settings").map { it.id }
        assertEquals(listOf("exact", "prefix", "contains", "kw"), ids)
    }

    @Test
    fun cyrillic_case_and_yo_are_ignored() {
        val commands = listOf(command("yolka", "Ёлка настроек"), command("other", "Плейлист"))
        assertEquals(listOf("yolka"), filterPaletteCommands(commands, "елка").map { it.id })
        assertEquals("елка настроек", normalizePaletteText("  Ёлка   настроек "))
    }

    @Test
    fun keyword_search_finds_commands_and_unknown_query_is_empty() {
        val commands = listOf(
            command("mute", "Выключить звук", keywords = listOf("mute", "тишина")),
            command("charts", "Чарты", keywords = listOf("charts", "топ")),
        )
        assertEquals(listOf("mute"), filterPaletteCommands(commands, "mute").map { it.id })
        assertEquals(listOf("charts"), filterPaletteCommands(commands, "топ").map { it.id })
        assertTrue(filterPaletteCommands(commands, "zzz").isEmpty())
    }

    @Test
    fun built_palette_has_unique_pages_and_actions_with_shortcut_hints() {
        val previous = Strings.appLanguage
        Strings.appLanguage = "en"
        try {
            val bindings = ShortcutBindings.defaults()
            val commands = buildPaletteCommands(
                bindings = bindings,
                onNavigate = {}, onSearch = {}, onPlayPause = {}, onNext = {}, onPrevious = {},
                onShuffle = {}, onRepeat = {}, onLike = {}, onMute = {}, onVolumeUp = {}, onVolumeDown = {},
                onShowShortcuts = {},
            )
            val ids = commands.map { it.id }
            assertEquals(commands.size, ids.toSet().size, "command ids stay unique")
            assertTrue("page_home" in ids && "page_settings" in ids && "action_play_pause" in ids)
            val playPause = commands.first { it.id == "action_play_pause" }
            assertEquals(paletteShortcutHint(bindings, ShortcutAction.PLAY_PAUSE), playPause.hint)
            assertEquals("page_equalizer", filterPaletteCommands(commands, "equalizer").first().id)
            assertEquals("page_alarms", filterPaletteCommands(commands, "будильники").first().id)
        } finally {
            Strings.appLanguage = previous
        }
    }

    @Test
    fun shortcut_hint_follows_rebound_keys() {
        val rebind = ShortcutBindings.rebind(
            ShortcutBindings.defaults(),
            ShortcutAction.PLAY_PAUSE,
            ShortcutBinding(Key.K),
        )
        assertEquals("K", paletteShortcutHint(rebind, ShortcutAction.PLAY_PAUSE))
    }
}
