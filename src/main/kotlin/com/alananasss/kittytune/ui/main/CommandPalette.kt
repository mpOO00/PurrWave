package com.alananasss.kittytune.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.DynamicFeed
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeDown
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.alananasss.kittytune.core.BackHandler
import com.alananasss.kittytune.core.ShortcutAction
import com.alananasss.kittytune.core.ShortcutBinding
import com.alananasss.kittytune.core.ShortcutBindings
import com.alananasss.kittytune.core.str
import com.alananasss.kittytune.ui.common.AppSearchField
import com.alananasss.kittytune.ui.common.EmptyStateView
import com.alananasss.kittytune.ui.profile.artistGroupShape

/** One row of the command palette: a page to open or a playback action to run. */
data class PaletteCommand(
    val id: String,
    val title: String,
    val section: String,
    val icon: ImageVector,
    val hint: String? = null,
    val keywords: List<String> = emptyList(),
    val onRun: () -> Unit,
)

private val paletteSpaces = Regex("\\s+")

/** Lowercase, ё→е, single spaces: queries ignore case and Cyrillic ё/е differences. */
internal fun normalizePaletteText(text: String): String =
    text.lowercase().replace('ё', 'е').replace(paletteSpaces, " ").trim()

/** Rank of [command] for [normalizedQuery], or null when it does not match. Lower is better. */
internal fun paletteRank(command: PaletteCommand, normalizedQuery: String): Int? {
    if (normalizedQuery.isEmpty()) return 0
    val title = normalizePaletteText(command.title)
    val tokens = normalizedQuery.split(' ').filter { it.isNotEmpty() }
    val haystack = buildString {
        append(title)
        command.keywords.forEach { append(' ').append(normalizePaletteText(it)) }
    }
    return when {
        title == normalizedQuery -> 0
        title.startsWith(normalizedQuery) -> 1
        normalizedQuery in title -> 2
        tokens.all { token -> title.split(' ').any { it.startsWith(token) } } -> 3
        tokens.all { token -> haystack.contains(token) } -> 4
        else -> null
    }
}

internal fun filterPaletteCommands(commands: List<PaletteCommand>, query: String): List<PaletteCommand> {
    val normalized = normalizePaletteText(query)
    if (normalized.isEmpty()) return commands
    return commands.withIndex()
        .mapNotNull { (index, command) ->
            paletteRank(command, normalized)?.let { rank -> Triple(rank, index, command) }
        }
        .sortedWith(compareBy({ it.first }, { it.second }))
        .map { it.third }
}

/** The keycaps a command's shortcut is drawn with, in the app's language. */
internal fun paletteShortcutHint(bindings: Map<ShortcutAction, ShortcutBinding>, action: ShortcutAction): String {
    val binding = bindings[action] ?: ShortcutBindings.defaults()[action] ?: return ""
    return ShortcutBindings.displayKeys(action, binding)
        .split(' ')
        .joinToString(" ") { token ->
            when {
                token == "shift" -> str("shortcut_key_shift")
                token == "then" -> str("shortcut_key_then")
                token.startsWith("shortcut_key_") -> str(token)
                else -> token
            }
        }
}

/**
 * Everything Ctrl+K can reach: the app's pages first, then the player actions. Rebuilt from the current
 * shortcut bindings, so changing a hotkey in the shortcut editor updates the hints here too.
 */
fun buildPaletteCommands(
    bindings: Map<ShortcutAction, ShortcutBinding>,
    onNavigate: (String) -> Unit,
    onSearch: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onShuffle: () -> Unit,
    onRepeat: () -> Unit,
    onLike: () -> Unit,
    onMute: () -> Unit,
    onVolumeUp: () -> Unit,
    onVolumeDown: () -> Unit,
    onShowShortcuts: () -> Unit,
): List<PaletteCommand> {
    val pages = str("command_palette_section_navigation")
    val actions = str("command_palette_section_actions")
    fun page(
        id: String,
        route: String,
        titleKey: String,
        icon: ImageVector,
        keywords: List<String> = emptyList(),
    ): PaletteCommand = PaletteCommand(
        id = "page_$id",
        title = str(titleKey),
        section = pages,
        icon = icon,
        keywords = keywords,
        onRun = { onNavigate(route) },
    )
    fun action(
        id: String,
        shortcut: ShortcutAction,
        titleKey: String,
        icon: ImageVector,
        keywords: List<String> = emptyList(),
        run: () -> Unit,
    ): PaletteCommand = PaletteCommand(
        id = "action_$id",
        title = str(titleKey),
        section = actions,
        icon = icon,
        hint = paletteShortcutHint(bindings, shortcut),
        keywords = keywords,
        onRun = run,
    )
    return buildList {
        add(page("home", "home", "nav_home", Icons.Rounded.Home, listOf("home", "главная", "start")))
        add(
            PaletteCommand(
                id = "page_search",
                title = str("shortcut_search"),
                section = pages,
                icon = Icons.Rounded.Search,
                hint = paletteShortcutHint(bindings, ShortcutAction.SEARCH),
                keywords = listOf("search", "поиск", "find"),
                onRun = onSearch,
            )
        )
        add(page("charts", "charts", "home_charts", Icons.AutoMirrored.Rounded.TrendingUp, listOf("charts", "чарты", "top")))
        add(page("new_releases", "new_releases", "explorer_new_releases", Icons.Rounded.NewReleases, listOf("new releases", "новинки", "new")))
        add(page("explore", "genres", "explorer_title", Icons.Rounded.Explore, listOf("explore", "обзор", "genres", "жанры")))
        add(page("history", "history", "history_title", Icons.Rounded.History, listOf("history", "история")))
        add(page("feed", "feed", "nav_feed", Icons.Rounded.DynamicFeed, listOf("feed", "лента")))
        add(page("messages", "messages", "messages_title", Icons.Rounded.Forum, listOf("messages", "сообщения", "inbox")))
        add(page("profile", "profile", "nav_profile", Icons.Rounded.AccountCircle, listOf("profile", "профиль")))
        add(page("settings", "settings", "settings_title", Icons.Rounded.Settings, listOf("settings", "настройки")))
        add(page("equalizer", "equalizer", "equalizer_title", Icons.Rounded.Tune, listOf("equalizer", "эквалайзер", "eq")))
        add(page("alarms", "alarms", "alarms_title", Icons.Rounded.Alarm, listOf("alarms", "будильники", "alarm")))

        add(action("play_pause", ShortcutAction.PLAY_PAUSE, "shortcut_play_pause", Icons.Rounded.PlayArrow, listOf("play", "pause", "пауза", "играть"), onPlayPause))
        add(action("next", ShortcutAction.NEXT_TRACK, "shortcut_next_track", Icons.Rounded.SkipNext, listOf("next", "следующий"), onNext))
        add(action("previous", ShortcutAction.PREV_TRACK, "shortcut_prev_track", Icons.Rounded.SkipPrevious, listOf("previous", "prev", "предыдущий"), onPrevious))
        add(action("shuffle", ShortcutAction.SHUFFLE, "shortcut_shuffle", Icons.Rounded.Shuffle, listOf("shuffle", "перемешать"), onShuffle))
        add(action("repeat", ShortcutAction.REPEAT, "shortcut_repeat", Icons.Rounded.Repeat, listOf("repeat", "повтор"), onRepeat))
        add(action("like", ShortcutAction.LIKE, "shortcut_like", Icons.Rounded.FavoriteBorder, listOf("like", "лайк", "нравится"), onLike))
        add(action("mute", ShortcutAction.MUTE, "shortcut_mute", Icons.Rounded.MusicOff, listOf("mute", "звук", "тишина"), onMute))
        add(action("volume_up", ShortcutAction.VOL_UP, "shortcut_vol_up", Icons.Rounded.VolumeUp, listOf("volume up", "громче"), onVolumeUp))
        add(action("volume_down", ShortcutAction.VOL_DOWN, "shortcut_vol_down", Icons.Rounded.VolumeDown, listOf("volume down", "тише"), onVolumeDown))
        add(action("shortcuts", ShortcutAction.SHOW_SHORTCUTS, "shortcut_show_shortcuts", Icons.Rounded.Keyboard, listOf("shortcuts", "клавиши", "горячие"), onShowShortcuts))
    }
}

/**
 * The Ctrl+K command palette: a search field and a list of pages and player actions that filter as you type.
 * ↑/↓ move the highlight, Enter runs the highlighted command, Esc closes the dialog. Hovering a row selects it.
 */
@Composable
fun CommandPaletteDialog(
    commands: List<PaletteCommand>,
    onDismiss: () -> Unit,
) {
    BackHandler(onBack = onDismiss)
    var query by remember { mutableStateOf("") }
    val filtered = remember(commands, query) { filterPaletteCommands(commands, query) }
    var selectedIndex by remember { mutableStateOf(0) }
    val focusRequester = remember { FocusRequester() }
    val listState = rememberLazyListState()

    LaunchedEffect(query) { selectedIndex = 0 }
    LaunchedEffect(selectedIndex, filtered) {
        if (filtered.isNotEmpty()) listState.animateScrollToItem(selectedIndex.coerceIn(0, filtered.lastIndex))
    }

    fun run(command: PaletteCommand) {
        onDismiss()
        command.onRun()
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 6.dp,
            modifier = Modifier.widthIn(max = 640.dp).padding(24.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .onPreviewKeyEvent { event ->
                        if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                        when (event.key) {
                            Key.DirectionDown -> {
                                if (filtered.isNotEmpty()) selectedIndex = (selectedIndex + 1) % filtered.size
                                true
                            }
                            Key.DirectionUp -> {
                                if (filtered.isNotEmpty()) selectedIndex = (selectedIndex - 1 + filtered.size) % filtered.size
                                true
                            }
                            Key.Enter, Key.NumPadEnter -> {
                                filtered.getOrNull(selectedIndex)?.let(::run)
                                true
                            }
                            Key.Escape -> {
                                onDismiss()
                                true
                            }
                            else -> false
                        }
                    }
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AppSearchField(
                    query = query,
                    onQueryChange = { query = it },
                    placeholder = str("command_palette_hint"),
                    focusRequester = focusRequester,
                    onEscape = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (filtered.isEmpty()) {
                    EmptyStateView(
                        icon = Icons.Rounded.SearchOff,
                        title = str("command_palette_empty"),
                        compact = true,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 220.dp),
                    )
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxWidth().heightIn(max = 430.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        itemsIndexed(filtered, key = { _, command -> command.id }) { index, command ->
                            PaletteRow(
                                command = command,
                                selected = index == selectedIndex,
                                shape = artistGroupShape(index, filtered.size, outer = 16.dp),
                                onClick = { run(command) },
                                onHover = { selectedIndex = index },
                            )
                        }
                    }
                }
                Text(
                    text = str("command_palette_footer"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
        }
        LaunchedEffect(Unit) {
            withFrameNanos { }
            focusRequester.requestFocus()
        }
    }
}

@Composable
private fun PaletteRow(
    command: PaletteCommand,
    selected: Boolean,
    shape: Shape,
    onClick: () -> Unit,
    onHover: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    LaunchedEffect(hovered) { if (hovered) onHover() }
    val background = when {
        selected -> scheme.primaryContainer
        hovered -> scheme.surfaceContainerHighest
        else -> Color.Transparent
    }
    val content = if (selected) scheme.onPrimaryContainer else scheme.onSurface
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(background)
            .hoverable(interaction)
            .clickable(interactionSource = interaction, indication = ripple(), onClick = onClick)
            .pointerHoverIcon(PointerIcon.Hand)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (selected) scheme.onPrimaryContainer.copy(alpha = 0.12f) else scheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center,
        ) {
            Icon(command.icon, contentDescription = null, tint = content, modifier = Modifier.size(18.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(
                text = command.title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = content,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = command.section,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) scheme.onPrimaryContainer.copy(alpha = 0.75f) else scheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (!command.hint.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(7.dp))
                    .background(scheme.surfaceContainerHighest)
                    .border(1.dp, scheme.outlineVariant.copy(alpha = 0.6f), RoundedCornerShape(7.dp))
                    .padding(horizontal = 7.dp, vertical = 3.dp),
            ) {
                Text(
                    text = command.hint,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}
