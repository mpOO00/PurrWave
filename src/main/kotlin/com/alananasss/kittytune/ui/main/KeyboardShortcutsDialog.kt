@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package com.alananasss.kittytune.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Window
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.alananasss.kittytune.core.BackHandler
import com.alananasss.kittytune.core.BackgroundPlaybackShortcuts
import com.alananasss.kittytune.core.PlaybackShortcut
import com.alananasss.kittytune.core.Prefs
import com.alananasss.kittytune.core.ShortcutAction
import com.alananasss.kittytune.core.ShortcutBinding
import com.alananasss.kittytune.core.ShortcutBindings
import com.alananasss.kittytune.core.ShortcutSection
import com.alananasss.kittytune.core.str
import com.alananasss.kittytune.data.local.PlayerPreferences
import com.alananasss.kittytune.ui.profile.artistGroupShape

/** The icon that opens each group of shortcuts. */
private fun sectionIcon(section: ShortcutSection): ImageVector = when (section) {
    ShortcutSection.PLAYBACK -> Icons.Rounded.PlayArrow
    ShortcutSection.VOLUME -> Icons.Rounded.VolumeUp
    ShortcutSection.TRACK -> Icons.Rounded.MusicNote
    ShortcutSection.NAVIGATION -> Icons.Rounded.Explore
}

/** One row of the dialog: a shortcut's keys and what it does. [action] is null for the fixed rows. */
private data class ShortcutRowModel(val keys: String, val actionKey: String, val action: ShortcutAction?)

/**
 * The keyboard shortcuts, in the app's language: a header with the keyboard in a cookie, the shortcuts that work
 * with the window in the background first (a settings row to switch them on, then their keys), and the others in
 * four groups, playback, volume, the track and getting around, each opened by its shelf badge and laid out as one
 * block of rows with wide outer corners. Keys are drawn as keycaps.
 *
 * Every rebindable row can be clicked: the dialog then asks for the new key, saves it, and swaps keys when the
 * new one is already taken by a shortcut of the same kind. A Reset all button brings the defaults back.
 */
@Composable
fun KeyboardShortcutsDialog(onDismiss: () -> Unit) {
    BackHandler(onBack = onDismiss)
    val prefs = remember { PlayerPreferences() }
    val prefsSnapshot by Prefs.flow.collectAsState()
    val bindings = remember(prefsSnapshot) { ShortcutBindings.load(prefs) }
    var capturing by remember { mutableStateOf<ShortcutAction?>(null) }
    var captureErrorKey by remember { mutableStateOf<String?>(null) }
    val defaults = remember { ShortcutBindings.defaults() }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.widthIn(max = 920.dp).padding(24.dp),
        ) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(28.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(56.dp).clip(MaterialShapes.Cookie9Sided.toShape()).background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) { Icon(Icons.Rounded.Keyboard, null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(28.dp)) }
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text(str("keyboard_shortcuts_title"), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            KeyCombo(ShortcutBindings.displayKeys(ShortcutAction.SHOW_SHORTCUTS, bindings.getValue(ShortcutAction.SHOW_SHORTCUTS)))
                            Spacer(Modifier.width(8.dp))
                            Text(str("shortcut_show_shortcuts"), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    if (bindings != defaults) {
                        TextButton(shapes = ButtonDefaults.shapes(), onClick = { ShortcutBindings.reset(prefs) }) {
                            Text(str("shortcut_reset"))
                        }
                        Spacer(Modifier.width(8.dp))
                    }
                    FilledTonalIconButton(onClick = onDismiss, shapes = IconButtonDefaults.shapes()) {
                        Icon(Icons.Rounded.Close, contentDescription = str("btn_close"))
                    }
                }
                Text(
                    text = str("shortcut_edit_hint"),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp, top = 10.dp),
                )
                if (BackgroundPlaybackShortcuts.isSupported) {
                    Spacer(Modifier.height(8.dp))
                    BackgroundShortcutSettings()
                }
                Spacer(Modifier.height(12.dp))
                // Two columns of groups, balanced by length: playback and the track on the left, the rest on the right.
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                        SectionBlock(ShortcutSection.PLAYBACK, 0, bindings) { action ->
                            capturing = action
                            captureErrorKey = null
                        }
                        SectionBlock(ShortcutSection.TRACK, 2, bindings) { action ->
                            capturing = action
                            captureErrorKey = null
                        }
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                        SectionBlock(ShortcutSection.VOLUME, 1, bindings) { action ->
                            capturing = action
                            captureErrorKey = null
                        }
                        SectionBlock(ShortcutSection.NAVIGATION, 3, bindings) { action ->
                            capturing = action
                            captureErrorKey = null
                        }
                    }
                }
            }
        }
    }

    val captureTarget = capturing
    if (captureTarget != null) {
        KeyCaptureDialog(
            actionTitle = str(captureTarget.actionKey),
            errorText = captureErrorKey?.let { str(it) },
            onKeyDown = { key, shift, ctrl, alt, meta ->
                val candidate = ShortcutBinding(key, if (captureTarget.isSequence) false else shift)
                when {
                    ctrl || alt || meta -> captureErrorKey = "shortcut_key_unsupported"
                    !ShortcutBindings.isBindable(captureTarget, candidate) -> captureErrorKey = "shortcut_key_unsupported"
                    else -> {
                        ShortcutBindings.save(prefs, ShortcutBindings.rebind(bindings, captureTarget, candidate))
                        capturing = null
                        captureErrorKey = null
                    }
                }
            },
            onCancel = {
                capturing = null
                captureErrorKey = null
            },
        )
    }
}

/** Asks for the new key of one shortcut: the next acceptable key press is saved, Esc cancels. */
@Composable
private fun KeyCaptureDialog(
    actionTitle: String,
    errorText: String?,
    onKeyDown: (Key, Boolean, Boolean, Boolean, Boolean) -> Unit,
    onCancel: () -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    Dialog(onDismissRequest = onCancel, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 6.dp,
            modifier = Modifier.widthIn(max = 440.dp).padding(24.dp),
        ) {
            Column(
                modifier = Modifier
                    .focusRequester(focusRequester)
                    .focusable()
                    .onPreviewKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown) {
                            if (event.key == Key.Escape) {
                                onCancel()
                            } else {
                                onKeyDown(event.key, event.isShiftPressed, event.isCtrlPressed, event.isAltPressed, event.isMetaPressed)
                            }
                        }
                        true
                    }
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    Modifier.size(48.dp).clip(MaterialShapes.Cookie9Sided.toShape()).background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Keyboard, null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(24.dp))
                }
                Text(
                    text = str("shortcut_capture_title", actionTitle),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                if (errorText != null) {
                    Text(
                        text = errorText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                    )
                }
                Text(
                    text = str("shortcut_capture_cancel"),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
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
private fun SectionBlock(
    section: ShortcutSection,
    accentIndex: Int,
    bindings: Map<ShortcutAction, ShortcutBinding>,
    onEdit: (ShortcutAction) -> Unit,
) {
    val accent = shelfAccent(accentIndex)
    val rows = buildList {
        ShortcutAction.entries.filter { it.section == section }.forEach { action ->
            add(ShortcutRowModel(ShortcutBindings.displayKeys(action, bindings.getValue(action)), action.actionKey, action))
            if (action == ShortcutAction.SEEK_BACKWARD) {
                add(ShortcutRowModel("0…9", "shortcut_seek_position", null))
            }
        }
    }
    Column {
        Row(Modifier.padding(start = 4.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(34.dp).clip(accent.shape).background(accent.container), contentAlignment = Alignment.Center) {
                Icon(sectionIcon(section), null, tint = accent.onContainer, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(10.dp))
            Text(str(section.titleKey), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
        }
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            rows.forEachIndexed { i, row ->
                ShortcutRow(
                    keys = row.keys,
                    description = str(row.actionKey),
                    shape = artistGroupShape(i, rows.size, outer = 20.dp),
                    onClick = row.action?.let { action -> { onEdit(action) } },
                )
            }
        }
    }
}

/** A key, drawn as a keycap: a raised tonal tile with a darker lip at its foot. */
@Composable
private fun Keycap(label: String) {
    val scheme = MaterialTheme.colorScheme
    Box(
        Modifier
            .heightIn(min = 28.dp)
            .widthIn(min = 28.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(scheme.outlineVariant)
            .padding(bottom = 2.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(scheme.surfaceContainerHighest)
            .border(1.dp, scheme.outlineVariant.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = scheme.onSurface, maxLines = 1)
    }
}

/** The keys of a shortcut as keycaps, "+" between keys pressed together and "then" between keys in turn. */
@Composable
private fun KeyCombo(keys: String) {
    val then = " then " in keys
    val parts = keys.split(" + ", " then ").map { if (it.startsWith("shortcut_key_")) str(it) else if (it == "shift") str("shortcut_key_shift") else it }
    Row(verticalAlignment = Alignment.CenterVertically) {
        parts.forEachIndexed { i, p ->
            Keycap(p)
            if (i < parts.lastIndex) {
                Text(
                    if (then) str("shortcut_key_then") else "+",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun ShortcutRow(keys: String, description: String, shape: Shape, onClick: (() -> Unit)? = null) {
    val base = Modifier.fillMaxWidth().clip(shape).background(MaterialTheme.colorScheme.surfaceContainer)
    val rowModifier = if (onClick != null) base.clickable(onClick = onClick) else base
    Row(
        rowModifier.padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(description, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(12.dp))
        KeyCombo(keys)
    }
}

/** The shortcuts that work while the window is in the background (Windows), behind a settings row. */
@Composable
private fun BackgroundShortcutSettings() {
    val prefs = remember { PlayerPreferences() }
    val enabled by prefs.backgroundPlaybackShortcutsFlow().collectAsState(initial = prefs.getBackgroundPlaybackShortcuts())
    val unavailable by BackgroundPlaybackShortcuts.unavailable.collectAsState()
    com.alananasss.kittytune.ui.common.SettingsGroup(
        horizontalPadding = 0.dp,
        items = listOf { shape ->
            com.alananasss.kittytune.ui.common.SettingsItem(
                shape = shape,
                title = str("shortcut_background_title"),
                subtitle = str("shortcut_background_sub"),
                icon = Icons.Rounded.Window,
                hasSwitch = true,
                switchState = enabled,
                onSwitchChange = prefs::setBackgroundPlaybackShortcuts,
            )
        },
    )
    if (enabled) {
        val modifiers = "Ctrl + Alt + ${str("shortcut_key_shift")}"
        Column(Modifier.padding(top = 4.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            PlaybackShortcut.entries.forEachIndexed { i, shortcut ->
                ShortcutRow("$modifiers + ${str(shortcut.keyLabel)}", str(shortcut.actionLabel), artistGroupShape(i, PlaybackShortcut.entries.size, outer = 20.dp))
            }
        }
        if (unavailable.isNotEmpty()) {
            Text(
                text = str("shortcut_background_unavailable", unavailable.joinToString(", ") { str(it.keyLabel) }),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 8.dp, start = 4.dp),
            )
        }
    }
}
