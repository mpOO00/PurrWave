package com.alananasss.kittytune.core

import java.io.File

/**
 * One-time import of a KittyTune profile on the first PurrWave launch.
 *
 * PurrWave has its own data directory. When it is still empty and a KittyTune profile sits next to it
 * (%APPDATA%\KittyTune on Windows, ~/.config/KittyTune elsewhere), everything from that folder is copied
 * once — settings, the library database, themes and tokens. The old profile is left untouched, and a
 * marker keeps a later launch from importing a second time.
 *
 * Set PURRWAVE_NO_IMPORT=1 to skip the import.
 */
object LegacyProfileImport {
    const val MARKER = ".imported_from_kittytune"
    private const val LEGACY_DIR_NAME = "KittyTune"
    private val SKIPPED = setOf(MARKER, "instance.lock", "instance.port", "single_instance.lock")

    fun legacyDirFor(dataDir: File): File = File(dataDir.parentFile, LEGACY_DIR_NAME)

    /**
     * Copies [legacyDir] into [dataDir] when [dataDir] holds no profile yet.
     * Returns true only when files were actually imported.
     */
    fun importIfNeeded(
        dataDir: File,
        legacyDir: File = legacyDirFor(dataDir),
        enabled: Boolean = System.getenv("PURRWAVE_NO_IMPORT") != "1",
    ): Boolean {
        if (!enabled || !legacyDir.isDirectory) return false
        val marker = File(dataDir, MARKER)
        if (marker.exists()) return false
        // Never merge into a profile that already has data: the user (or an earlier run) owns it.
        if (dataDir.listFiles().orEmpty().any { it.name != MARKER }) return false

        var copied = 0
        legacyDir.walkTopDown().forEach { source ->
            val relative = source.relativeTo(legacyDir)
            if (relative.path.split(File.separatorChar).any { it in SKIPPED }) return@forEach
            val target = File(dataDir, relative.path)
            if (source.isDirectory) {
                target.mkdirs()
            } else {
                target.parentFile?.mkdirs()
                runCatching { source.copyTo(target, overwrite = false) }.onSuccess { copied++ }
            }
        }
        if (copied == 0) return false
        runCatching { marker.writeText("Imported $copied files from ${legacyDir.absolutePath}\n") }
        return true
    }
}
