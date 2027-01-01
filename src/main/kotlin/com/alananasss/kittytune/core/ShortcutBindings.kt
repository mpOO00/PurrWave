package com.alananasss.kittytune.core

import androidx.compose.ui.input.key.Key
import com.alananasss.kittytune.data.local.PlayerPreferences

/** A group of shortcuts in the keyboard shortcuts dialog. */
enum class ShortcutSection(val titleKey: String) {
    PLAYBACK("shortcut_section_playback"),
    VOLUME("shortcut_section_volume"),
    TRACK("shortcut_section_track"),
    NAVIGATION("shortcut_section_navigation"),
}

/**
 * One rebindable app-wide shortcut.
 *
 * [isSequence] marks the "G then …" shortcuts: their binding is the second key, pressed alone while the
 * G prefix is still armed. They never carry Shift and live in their own namespace, so plain L can be both
 * "like" and the second key of "G then L".
 */
enum class ShortcutAction(
    val id: String,
    val actionKey: String,
    val section: ShortcutSection,
    val isSequence: Boolean = false,
) {
    PLAY_PAUSE("play_pause", "shortcut_play_pause", ShortcutSection.PLAYBACK),
    NEXT_TRACK("next_track", "shortcut_next_track", ShortcutSection.PLAYBACK),
    PREV_TRACK("prev_track", "shortcut_prev_track", ShortcutSection.PLAYBACK),
    SEEK_FORWARD("seek_forward", "shortcut_seek_forward", ShortcutSection.PLAYBACK),
    SEEK_BACKWARD("seek_backward", "shortcut_seek_backward", ShortcutSection.PLAYBACK),
    SHUFFLE("shuffle", "shortcut_shuffle", ShortcutSection.PLAYBACK),
    REPEAT("repeat", "shortcut_repeat", ShortcutSection.PLAYBACK),
    VOL_UP("vol_up", "shortcut_vol_up", ShortcutSection.VOLUME),
    VOL_DOWN("vol_down", "shortcut_vol_down", ShortcutSection.VOLUME),
    MUTE("mute", "shortcut_mute", ShortcutSection.VOLUME),
    LIKE("like", "shortcut_like", ShortcutSection.TRACK),
    REPOST("repost", "shortcut_repost", ShortcutSection.TRACK),
    NOW_PLAYING("now_playing", "shortcut_nav_now_playing", ShortcutSection.TRACK),
    QUEUE("queue", "shortcut_show_queue", ShortcutSection.TRACK),
    SEARCH("search", "shortcut_search", ShortcutSection.NAVIGATION),
    NAV_LIKES("nav_likes", "shortcut_nav_likes", ShortcutSection.NAVIGATION, isSequence = true),
    NAV_LIBRARY("nav_library", "shortcut_nav_library", ShortcutSection.NAVIGATION, isSequence = true),
    NAV_HISTORY("nav_history", "shortcut_nav_history", ShortcutSection.NAVIGATION, isSequence = true),
    NAV_FEED("nav_feed", "shortcut_nav_feed", ShortcutSection.NAVIGATION, isSequence = true),
    NAV_PROFILE("nav_profile", "shortcut_nav_profile", ShortcutSection.NAVIGATION, isSequence = true),
    SHOW_SHORTCUTS("show_shortcuts", "shortcut_show_shortcuts", ShortcutSection.NAVIGATION),
}

/** A key and whether Shift is held with it. */
data class ShortcutBinding(val key: Key, val shift: Boolean = false)

/**
 * User-rebindable keyboard shortcuts.
 *
 * The defaults are the shortcuts PurrWave always had. The user's changes live in [Prefs] as one string,
 * `actionId=shift+KEY;…`, so a broken or outdated value can never leave an action without a key: [decode]
 * falls back to the default and resolves clashes. Rebinding to a key another action of the same kind already
 * uses swaps the two keys.
 */
object ShortcutBindings {
    const val KEY = "shortcut_bindings"

    /** Keys that can be assigned. Digits stay with seeking, Escape with closing things. */
    private val SUPPORTED_KEYS: Map<String, Key> = linkedMapOf(
        "A" to Key.A, "B" to Key.B, "C" to Key.C, "D" to Key.D, "E" to Key.E, "F" to Key.F,
        "G" to Key.G, "H" to Key.H, "I" to Key.I, "J" to Key.J, "K" to Key.K, "L" to Key.L,
        "M" to Key.M, "N" to Key.N, "O" to Key.O, "P" to Key.P, "Q" to Key.Q, "R" to Key.R,
        "S" to Key.S, "T" to Key.T, "U" to Key.U, "V" to Key.V, "W" to Key.W, "X" to Key.X,
        "Y" to Key.Y, "Z" to Key.Z,
        "SPACE" to Key.Spacebar,
        "LEFT" to Key.DirectionLeft,
        "RIGHT" to Key.DirectionRight,
        "UP" to Key.DirectionUp,
        "DOWN" to Key.DirectionDown,
    )

    private val KEY_LABELS: Map<Key, String> = mapOf(
        Key.Spacebar to "shortcut_key_space",
        Key.DirectionLeft to "←",
        Key.DirectionRight to "→",
        Key.DirectionUp to "↑",
        Key.DirectionDown to "↓",
    )

    fun supportedKeys(): List<Key> = SUPPORTED_KEYS.values.toList()

    fun defaults(): Map<ShortcutAction, ShortcutBinding> = linkedMapOf(
        ShortcutAction.PLAY_PAUSE to ShortcutBinding(Key.Spacebar),
        ShortcutAction.NEXT_TRACK to ShortcutBinding(Key.DirectionRight, shift = true),
        ShortcutAction.PREV_TRACK to ShortcutBinding(Key.DirectionLeft, shift = true),
        ShortcutAction.SEEK_FORWARD to ShortcutBinding(Key.DirectionRight),
        ShortcutAction.SEEK_BACKWARD to ShortcutBinding(Key.DirectionLeft),
        ShortcutAction.SHUFFLE to ShortcutBinding(Key.S, shift = true),
        ShortcutAction.REPEAT to ShortcutBinding(Key.L, shift = true),
        ShortcutAction.VOL_UP to ShortcutBinding(Key.DirectionUp, shift = true),
        ShortcutAction.VOL_DOWN to ShortcutBinding(Key.DirectionDown, shift = true),
        ShortcutAction.MUTE to ShortcutBinding(Key.M),
        ShortcutAction.LIKE to ShortcutBinding(Key.L),
        ShortcutAction.REPOST to ShortcutBinding(Key.R),
        ShortcutAction.NOW_PLAYING to ShortcutBinding(Key.P),
        ShortcutAction.QUEUE to ShortcutBinding(Key.Q),
        ShortcutAction.SEARCH to ShortcutBinding(Key.S),
        ShortcutAction.NAV_LIKES to ShortcutBinding(Key.L),
        ShortcutAction.NAV_LIBRARY to ShortcutBinding(Key.C),
        ShortcutAction.NAV_HISTORY to ShortcutBinding(Key.H),
        ShortcutAction.NAV_FEED to ShortcutBinding(Key.S),
        ShortcutAction.NAV_PROFILE to ShortcutBinding(Key.P),
        ShortcutAction.SHOW_SHORTCUTS to ShortcutBinding(Key.H),
    )

    /**
     * Whether [binding] may be assigned to [action]: the key must be one we can name and store, a single
     * action may not take plain G (it arms the "G then …" sequences), and a sequence key never takes Shift
     * because the sequence only runs without modifiers.
     */
    fun isBindable(action: ShortcutAction, binding: ShortcutBinding): Boolean {
        if (binding.key !in SUPPORTED_KEYS.values) return false
        if (action.isSequence) return !binding.shift
        return !(binding.key == Key.G && !binding.shift)
    }

    /** The key token the shortcuts dialog draws as a keycap. */
    fun keyLabel(key: Key): String =
        KEY_LABELS[key] ?: SUPPORTED_KEYS.entries.firstOrNull { it.value == key }?.key ?: "?"

    /** "shift + →" or "G then L": the same format the shortcuts dialog has always parsed. */
    fun displayKeys(action: ShortcutAction, binding: ShortcutBinding): String {
        val key = keyLabel(binding.key)
        return when {
            action.isSequence -> "G then $key"
            binding.shift -> "shift + $key"
            else -> key
        }
    }

    private fun storageName(key: Key): String? = SUPPORTED_KEYS.entries.firstOrNull { it.value == key }?.key

    private fun encodeBinding(binding: ShortcutBinding): String {
        val name = storageName(binding.key) ?: "SPACE"
        return if (binding.shift) "shift+$name" else name
    }

    private fun parseBinding(raw: String): ShortcutBinding? {
        var text = raw.trim()
        if (text.isEmpty()) return null
        var shift = false
        if (text.startsWith("shift+", ignoreCase = true)) {
            shift = true
            text = text.substring("shift+".length)
        }
        val key = SUPPORTED_KEYS[text.trim().uppercase()] ?: return null
        return ShortcutBinding(key, shift)
    }

    fun encode(bindings: Map<ShortcutAction, ShortcutBinding>): String =
        ShortcutAction.entries.joinToString(";") { action ->
            val binding = bindings[action] ?: defaults().getValue(action)
            "${action.id}=${encodeBinding(binding)}"
        }

    /** Parses a saved value, filling anything missing, unknown or clashing with defaults. */
    fun decode(raw: String?): Map<ShortcutAction, ShortcutBinding> {
        val defaultMap = defaults()
        if (raw.isNullOrBlank()) return defaultMap
        val byId = ShortcutAction.entries.associateBy { it.id }
        val explicit = mutableMapOf<ShortcutAction, ShortcutBinding>()
        for (part in raw.split(';')) {
            val separator = part.indexOf('=')
            if (separator <= 0) continue
            val action = byId[part.substring(0, separator).trim()] ?: continue
            val binding = parseBinding(part.substring(separator + 1)) ?: continue
            if (!isBindable(action, binding)) continue
            explicit[action] = binding
        }
        val result = linkedMapOf<ShortcutAction, ShortcutBinding>()
        val taken = mutableSetOf<String>()
        fun mark(action: ShortcutAction, binding: ShortcutBinding) = taken.add(modeKey(action, binding))
        for (action in ShortcutAction.entries) {
            val preferred = explicit[action]
            val fallback = defaultMap.getValue(action)
            val chosen = when {
                preferred != null && modeKey(action, preferred) !in taken -> preferred
                modeKey(action, fallback) !in taken -> fallback
                else -> firstFreeBinding(action, taken)
            }
            result[action] = chosen
            mark(action, chosen)
        }
        return result
    }

    private fun modeKey(action: ShortcutAction, binding: ShortcutBinding): String =
        (if (action.isSequence) "seq:" else "key:") + (if (binding.shift) "shift+" else "") + storageName(binding.key)

    private fun firstFreeBinding(action: ShortcutAction, taken: Set<String>): ShortcutBinding {
        val candidates = if (action.isSequence) {
            SUPPORTED_KEYS.values.filter { it != Key.G }.map { ShortcutBinding(it) }
        } else {
            SUPPORTED_KEYS.values.filter { it != Key.G }.flatMap { listOf(ShortcutBinding(it), ShortcutBinding(it, shift = true)) }
        }
        return candidates.firstOrNull { modeKey(action, it) !in taken }
            ?: ShortcutBinding(Key.Spacebar)
    }

    fun load(prefs: PlayerPreferences = PlayerPreferences()): Map<ShortcutAction, ShortcutBinding> =
        decode(Prefs.getString(KEY, ""))

    fun save(prefs: PlayerPreferences, bindings: Map<ShortcutAction, ShortcutBinding>) =
        Prefs.putString(KEY, encode(bindings))

    fun reset(prefs: PlayerPreferences = PlayerPreferences()) = Prefs.remove(KEY)

    /**
     * Assigns [binding] to [action]. If another action of the same kind already holds it, the two swap keys,
     * so a rebind never leaves an action without a key and never creates a duplicate.
     */
    fun rebind(
        bindings: Map<ShortcutAction, ShortcutBinding>,
        action: ShortcutAction,
        binding: ShortcutBinding,
    ): Map<ShortcutAction, ShortcutBinding> {
        val current = defaults() + bindings
        val candidate = if (action.isSequence) binding.copy(shift = false) else binding
        val old = current.getValue(action)
        val holder = current.entries.firstOrNull {
            it.key != action && it.key.isSequence == action.isSequence && it.value == candidate
        }?.key
        val next = LinkedHashMap(current)
        next[action] = candidate
        if (holder != null) {
            next[holder] = if (holder.isSequence) old.copy(shift = false) else old
        }
        return next
    }

    /** The single-key action matching [key] and Shift state, or null. */
    fun matchSingle(
        bindings: Map<ShortcutAction, ShortcutBinding>,
        key: Key,
        shift: Boolean,
    ): ShortcutAction? = bindings.entries.firstOrNull {
        !it.key.isSequence && it.value.key == key && it.value.shift == shift
    }?.key

    /** The "G then …" action whose second key is [key], or null. */
    fun matchSequence(bindings: Map<ShortcutAction, ShortcutBinding>, key: Key): ShortcutAction? =
        bindings.entries.firstOrNull { it.key.isSequence && it.value.key == key && !it.value.shift }?.key
}
