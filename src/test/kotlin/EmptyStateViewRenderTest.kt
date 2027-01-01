package com.alananasss.kittytune

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import com.alananasss.kittytune.core.Strings
import com.alananasss.kittytune.data.local.AppThemeMode
import com.alananasss.kittytune.ui.common.EmptyStateView
import com.alananasss.kittytune.ui.theme.SoundTuneTheme
import org.jetbrains.skia.EncodedImageFormat
import org.junit.Test
import java.io.File
import javax.imageio.ImageIO
import kotlin.test.assertTrue

/**
 * Pins the shared empty state's look: the gradient badge paints a visible shape, the title and hint sit
 * under it and the optional action button is drawn, in both themes. A regression that drops the badge fill
 * or collapses the layout shows up as a mostly-background picture.
 */
class EmptyStateViewRenderTest {

    @Test
    fun renders_badge_title_subtitle_and_action_in_dark_and_light() {
        val previous = Strings.appLanguage
        Strings.appLanguage = "en"
        try {
            for (dark in listOf(true, false)) {
                val scene = ImageComposeScene(width = 640, height = 520) {
                    SoundTuneTheme(
                        themeMode = if (dark) AppThemeMode.DARK else AppThemeMode.LIGHT,
                        dynamicColor = false,
                        pureBlack = false,
                        keyColor = 0xFF7C4DDB.toInt(),
                        colorStyle = "Expressive",
                    ) {
                        Box(
                            Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
                            contentAlignment = Alignment.Center,
                        ) {
                            EmptyStateView(
                                icon = Icons.Rounded.SearchOff,
                                title = "Nothing here yet",
                                subtitle = "Try another search or explore the charts.",
                                action = { Button(onClick = {}) { Text("Explore") } },
                            )
                        }
                    }
                }
                val out = File("build/previews/empty-state-${if (dark) "dark" else "light"}.png")
                    .apply { parentFile.mkdirs() }
                try {
                    scene.render(0)
                    scene.render(2_000_000_000L).use { img ->
                        img.encodeToData(EncodedImageFormat.PNG)!!.use { out.writeBytes(it.bytes) }
                    }
                } finally {
                    scene.close()
                }
                val image = ImageIO.read(out)
                val background = image.getRGB(4, 4)
                var badgePixels = 0
                for (y in 80 until 260) {
                    for (x in 220 until 420) {
                        if (image.getRGB(x, y) != background) badgePixels++
                    }
                }
                assertTrue(badgePixels > 4_000, "badge should paint a visible shape ($dark), differing=$badgePixels")
                var lowerPixels = 0
                for (y in 260 until 480) {
                    for (x in 180 until 460) {
                        if (image.getRGB(x, y) != background) lowerPixels++
                    }
                }
                assertTrue(lowerPixels > 400, "title, hint and action should paint below the badge ($dark), differing=$lowerPixels")
            }
        } finally {
            Strings.appLanguage = previous
        }
    }
}
