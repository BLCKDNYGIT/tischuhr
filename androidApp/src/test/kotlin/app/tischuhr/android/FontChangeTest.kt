package app.tischuhr.android

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.tischuhr.TischuhrApp
import app.tischuhr.platform.BatteryState
import app.tischuhr.platform.PlatformServices
import app.tischuhr.settings.SettingsRepository
import app.tischuhr.theme.ColorSchemeProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Ändert die Schriftart über das echte Einstellungsfenster und prüft, dass sich die Uhr sichtbar ändert. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w891dp-h411dp-land")
class FontChangeTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    private val services = object : PlatformServices {
        override val battery: Flow<BatteryState?> = flowOf(BatteryState(50, false))
        override val extraSchemeProviders: List<ColorSchemeProvider> = emptyList()
        override fun setKeepScreenOn(keepOn: Boolean) {}
    }

    private fun capture(name: String): Bitmap {
        compose.waitForIdle()
        val bmp = compose.onRoot().captureToImage().asAndroidBitmap()
        File("build/screenshots").apply { mkdirs() }.resolve("$name.png").outputStream().use {
            bmp.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        return bmp
    }

    @Test
    fun tapShowsGearWhichOpensSettings() {
        val repo = SettingsRepository.create(File(tmp.root, "g.preferences_pb").absolutePath)
        compose.setContent { TischuhrApp(services, repo) }
        compose.waitUntil(5_000) { compose.onAllNodes(androidx.compose.ui.test.hasText("%", substring = true)).fetchSemanticsNodes().isNotEmpty() }
        compose.onRoot().performClick()
        compose.waitForIdle()
        // Nach einem Tipp: nur das Zahnrad, noch kein Einstellungsfenster
        assert(compose.onAllNodes(androidx.compose.ui.test.hasText("Fertig")).fetchSemanticsNodes().isEmpty())
        capture("gear_visible")
        compose.onNode(androidx.compose.ui.test.hasContentDescription("Einstellungen")).performClick()
        compose.waitUntil(5_000) { compose.onAllNodes(androidx.compose.ui.test.hasText("Fertig")).fetchSemanticsNodes().isNotEmpty() }
    }

    @Test
    fun changingFontChangesClock() {
        val repo = SettingsRepository.create(File(tmp.root, "s.preferences_pb").absolutePath)
        compose.mainClock.autoAdvance = true
        compose.setContent { TischuhrApp(services, repo) }
        compose.waitUntil(5_000) { compose.onAllNodes(androidx.compose.ui.test.hasText("%", substring = true)).fetchSemanticsNodes().isNotEmpty() }
        val before = capture("fontchange_before")

        compose.onRoot().performClick()
        compose.onNode(androidx.compose.ui.test.hasContentDescription("Einstellungen")).performClick()
        compose.onNodeWithText("Aussehen").performClick()
        compose.onNodeWithText("Monospace", substring = true).performScrollTo().performClick()
        compose.onNodeWithText("Fertig").performClick()
        compose.waitUntil(5_000) { compose.onAllNodes(androidx.compose.ui.test.hasText("Fertig")).fetchSemanticsNodes().isEmpty() }
        Thread.sleep(500)
        val after = capture("fontchange_after")

        assertFalse("Uhr sieht nach Schriftwechsel gleich aus", before.sameAs(after))
    }
}
