import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.Density
import com.alananasss.kittytune.ui.common.PageHeader
import java.io.File
import kotlin.test.assertTrue
import org.jetbrains.skia.EncodedImageFormat
import org.junit.Test

class PageHeaderRenderTest {
    @Test
    fun longTitleKeepsTrailingActionInsideNarrowHeaderAt150Percent() {
        val width = 450
        var actionRight = 0f
        var actionWidth = 0
        val scene = ImageComposeScene(width = width, height = 152, density = Density(1.5f)) {
            MaterialTheme {
                Surface {
                    PageHeader(
                        title = "История воспроизведения на всех устройствах",
                        icon = Icons.Rounded.History,
                        subtitle = "Последние прослушанные треки",
                        actions = {
                            IconButton(
                                onClick = {},
                                modifier = Modifier.onGloballyPositioned {
                                    actionWidth = it.size.width
                                    actionRight = it.positionInRoot().x + actionWidth
                                },
                            ) {
                                Icon(Icons.Rounded.Refresh, "Обновить")
                            }
                        },
                    )
                }
            }
        }
        try {
            scene.render(0).close()
            scene.render(1_000_000_000L).use { image ->
                val preview = File("build/previews/page-header-150.png")
                preview.parentFile.mkdirs()
                image.encodeToData(EncodedImageFormat.PNG)!!.use { preview.writeBytes(it.bytes) }
            }
            assertTrue(actionWidth >= 72, "Action must keep its 48 dp touch target")
            assertTrue(actionRight <= width, "Action must fit within the header")
        } finally {
            scene.close()
        }
    }
}
