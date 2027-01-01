package com.alananasss.kittytune.core

import org.junit.Test
import java.io.File
import java.nio.file.Files
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LegacyProfileImportTest {
    private fun tempRoot(): File = Files.createTempDirectory("purrwave-import-").toFile()

    @Test
    fun `first run copies the old KittyTune profile once`() {
        val root = tempRoot()
        try {
            val legacy = File(root, "KittyTune").apply { mkdirs() }
            File(legacy, "app_config.json").writeText("{\"theme\":\"dark\"}")
            File(legacy, "themes").mkdirs()
            File(legacy, "themes/sunset.json").writeText("{}")
            File(legacy, "instance.lock").writeText("old")
            val data = File(root, "PurrWave").apply { mkdirs() }

            assertTrue(LegacyProfileImport.importIfNeeded(data, legacy))

            assertEquals("{\"theme\":\"dark\"}", File(data, "app_config.json").readText())
            assertEquals("{}", File(data, "themes/sunset.json").readText())
            assertFalse(File(data, "instance.lock").exists(), "lock files from the old process must not be copied")
            assertTrue(File(data, LegacyProfileImport.MARKER).isFile)
            // The old profile stays untouched.
            assertTrue(File(legacy, "app_config.json").isFile)
            // A second launch does not import again.
            File(legacy, "late.json").writeText("{}")
            assertFalse(LegacyProfileImport.importIfNeeded(data, legacy))
            assertFalse(File(data, "late.json").exists())
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun `a fresh install without KittyTune stays empty`() {
        val root = tempRoot()
        try {
            val data = File(root, "PurrWave").apply { mkdirs() }
            assertFalse(LegacyProfileImport.importIfNeeded(data, File(root, "KittyTune")))
            assertEquals(0, data.listFiles()?.size)
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun `an existing PurrWave profile is never overwritten`() {
        val root = tempRoot()
        try {
            val legacy = File(root, "KittyTune").apply { mkdirs() }
            File(legacy, "app_config.json").writeText("old")
            val data = File(root, "PurrWave").apply { mkdirs() }
            File(data, "app_config.json").writeText("new")

            assertFalse(LegacyProfileImport.importIfNeeded(data, legacy))
            assertEquals("new", File(data, "app_config.json").readText())
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun `the import can be switched off`() {
        val root = tempRoot()
        try {
            val legacy = File(root, "KittyTune").apply { mkdirs() }
            File(legacy, "app_config.json").writeText("old")
            val data = File(root, "PurrWave").apply { mkdirs() }

            assertFalse(LegacyProfileImport.importIfNeeded(data, legacy, enabled = false))
            assertEquals(0, data.listFiles()?.size)
        } finally {
            root.deleteRecursively()
        }
    }
}
