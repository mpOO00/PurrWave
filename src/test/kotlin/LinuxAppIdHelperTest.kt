import com.alananasss.kittytune.core.LinuxAppIdHelper
import com.alananasss.kittytune.core.AppIconInstaller
import com.alananasss.kittytune.core.AppIconVariants
import org.junit.Test
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class LinuxAppIdHelperTest {

    @Test
    fun testLinuxAppIdHelperAppliesWithoutError() {
        // Calling apply() must be safe and idempotent across platforms
        LinuxAppIdHelper.apply()
        assertEquals("purrwave", LinuxAppIdHelper.APP_ID)
    }

    @Test
    fun testAppIconVariantsResourcePath() {
        val defaultPath = AppIconVariants.resourcePath("default")
        assertEquals("icons/kittytune.png", defaultPath)

        val bluePath = AppIconVariants.resourcePath("blue")
        assertEquals("icons/variants/blue.png", bluePath)
    }

    @Test
    fun testAppIconInstallerApply() {
        org.junit.Assume.assumeTrue(System.getProperty("os.name").lowercase().contains("linux"))
        AppIconInstaller.apply("sunset")
        Thread.sleep(1500) // apply runs in daemon thread

        val hicolor = File(System.getProperty("user.home"), ".local/share/icons/hicolor")
        assertTrue(File(hicolor, "256x256/apps/purrwave-sunset.png").exists(), "purrwave-sunset.png should exist")
        assertTrue(File(hicolor, "256x256/apps/purrwave.png").exists(), "purrwave.png should exist")

        val userApps = File(System.getProperty("user.home"), ".local/share/applications")
        val purrwaveDesktop = File(userApps, "purrwave.desktop")
        assertTrue(purrwaveDesktop.exists(), "purrwave.desktop should exist")
        val content = purrwaveDesktop.readText()
        assertTrue(content.contains("Icon=purrwave-sunset"), "Desktop file should point to variant icon")
        assertTrue(content.contains("StartupWMClass=purrwave"), "Desktop file should have StartupWMClass=purrwave")
    }

    @Test
    fun testWindowClassName() {
        org.junit.Assume.assumeTrue(System.getProperty("os.name").lowercase().contains("linux"))
        // It is Hyprland that is asked what it calls the window; no other desktop can answer.
        org.junit.Assume.assumeTrue("Hyprland is not running", System.getenv("HYPRLAND_INSTANCE_SIGNATURE") != null)
        LinuxAppIdHelper.apply()
        val frame = javax.swing.JFrame("KittyTune Hyprland Test")
        frame.size = java.awt.Dimension(300, 200)
        frame.isVisible = true
        Thread.sleep(1000)

        try {
            val proc = ProcessBuilder("hyprctl", "clients", "-j").start()
            val output = proc.inputStream.bufferedReader().readText()
            assertEquals(0, proc.waitFor())
            val windows = com.google.gson.JsonParser.parseString(output).asJsonArray
            val own = windows.firstOrNull {
                it.asJsonObject.get("pid").asLong == ProcessHandle.current().pid() &&
                    it.asJsonObject.get("title").asString == "KittyTune Hyprland Test"
            }
            assertNotNull(own, "Test window must be reported by Hyprland")
            assertEquals("purrwave", own.asJsonObject.get("class").asString)
        } finally { frame.dispose() }
    }
}
