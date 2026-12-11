package app.tischuhr.android

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.text.font.FontFamily
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.tischuhr.TischuhrApp
import app.tischuhr.importFont
import app.tischuhr.importScheme
import app.tischuhr.platform.AndroidPlatformServices
import app.tischuhr.platform.BatteryState
import app.tischuhr.platform.PickedFile
import app.tischuhr.platform.PlatformServices
import app.tischuhr.settings.ClockFont
import app.tischuhr.settings.SettingsRepository
import app.tischuhr.theme.ColorSchemeProvider
import app.tischuhr.theme.ImportedSchemeProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Import von Farbschemata und Schriften: Prüfung, Speichern, Laden, Entfernen, und über die echte Oberfläche. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-port")
class ImportTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    private val android = AndroidPlatformServices(ApplicationProvider.getApplicationContext(), window = null)
    private val fontBytes = File("../shared/src/commonMain/composeResources/font/hand_500.ttf").readBytes()
    private val schemeBytes = """
        { "formatVersion": 1, "id": "wald", "name": "Wald",
          "light": { "background": "#EEF3EC", "time": "#1E3A24", "secondary": "#55705A", "accent": "#2F6B3A" },
          "dark":  { "background": "#000000", "time": "#B9D8BE", "secondary": "#6E8C73", "accent": "#7FBF8A" } }
    """.trimIndent().encodeToByteArray()

    @Test
    fun schemeImportStoresAndDeletes() {
        var selected: String? = null
        val msg = importScheme(android, schemeBytes) { selected = it }
        assertEquals("Farbschema „Wald“ importiert.", msg)
        assertEquals("import:wald", selected)
        val imported = android.extraSchemeProviders.filterIsInstance<ImportedSchemeProvider>().single { it.id == "import:wald" }
        assertEquals("Wald", imported.displayName)
        android.deleteImportedFile("schemes", imported.fileName)
        assertTrue(android.extraSchemeProviders.none { it.id == "import:wald" })
    }

    @Test
    fun invalidSchemeIsRejected() {
        var called = false
        val msg = importScheme(android, "{ \"hallo\": 1 }".encodeToByteArray()) { called = true }
        assertTrue(msg, msg.startsWith("Kein gültiges Farbschema"))
        assertFalse(called)
    }

    @Test
    fun fontImportStoresLoadsAndDeletes() {
        var stored: String? = null
        val msg = importFont(android, "Meine Schrift.ttf", fontBytes) { stored = it }
        assertEquals("Schrift „Meine Schrift“ importiert.", msg)
        assertEquals("Meine Schrift.ttf", stored)
        assertTrue(android.importedFonts().contains("Meine Schrift.ttf"))
        assertNotNull(android.loadImportedFont("Meine Schrift.ttf"))
        android.deleteImportedFile("fonts", "Meine Schrift.ttf")
        assertFalse(android.importedFonts().contains("Meine Schrift.ttf"))
    }

    @Test
    fun nonFontIsRejected() {
        val msg = importFont(android, "bild.ttf", "kein font".encodeToByteArray()) {}
        assertEquals("„bild.ttf“ ist keine TTF- oder OTF-Schrift.", msg)
        assertFalse(android.importedFonts().contains("bild.ttf"))
    }

    /** Pro-Dienste mit echter Ablage, aber vorgegebener "Dateiauswahl". */
    private inner class FakePro(var next: PickedFile) : PlatformServices {
        override val battery: Flow<BatteryState?> = flowOf(BatteryState(50, false))
        override val extraSchemeProviders: List<ColorSchemeProvider> get() = android.extraSchemeProviders.filterIsInstance<ImportedSchemeProvider>()
        override fun setKeepScreenOn(keepOn: Boolean) {}
        override val supportsImport = true
        override val isPro = true
        override fun pickFile(mimeTypes: List<String>, onPicked: (PickedFile) -> Unit) = onPicked(next)
        override fun storeImportedFile(folder: String, name: String, bytes: ByteArray) = android.storeImportedFile(folder, name, bytes)
        override fun loadImportedFont(fileName: String): FontFamily? = android.loadImportedFont(fileName)
        override fun importedFonts() = android.importedFonts()
        override fun deleteImportedFile(folder: String, name: String) = android.deleteImportedFile(folder, name)
    }

    private fun shot(name: String, dialog: Boolean = true) {
        compose.waitForIdle()
        val node = if (dialog) compose.onNode(isDialog()) else compose.onRoot()
        val bmp = node.captureToImage().asAndroidBitmap()
        File("build/screenshots").apply { mkdirs() }.resolve("$name.png").outputStream().use {
            bmp.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    @Test
    fun importButtonsWorkInTheApp() {
        val repo = SettingsRepository.create(File(tmp.root, "i.preferences_pb").absolutePath)
        val services = FakePro(PickedFile("wald.json", schemeBytes))
        compose.mainClock.autoAdvance = true
        compose.setContent { TischuhrApp(services, repo) }
        compose.waitUntil(5_000) { compose.onAllNodes(hasText("%", substring = true)).fetchSemanticsNodes().isNotEmpty() }

        compose.onRoot().performClick()
        compose.onNode(androidx.compose.ui.test.hasContentDescription("Einstellungen")).performClick()
        compose.onNodeWithText("Aussehen").performClick()

        compose.onNodeWithText("Datei importieren").performClick()
        compose.waitUntil(5_000) { runBlocking { repo.settings.first().schemeId } == "import:wald" }
        compose.onNodeWithText("Wald").assertExists()

        services.next = PickedFile("Meine Schrift.ttf", fontBytes)
        compose.onNodeWithText("Schriftdatei importieren").performScrollTo().performClick()
        compose.waitUntil(5_000) { runBlocking { repo.settings.first().font } == ClockFont.CUSTOM }
        assertEquals("Meine Schrift.ttf", runBlocking { repo.settings.first().customFontFile })
        compose.onNodeWithText("Schrift „Meine Schrift“ importiert.").assertExists()
        shot("import_im_menue")

        compose.onNodeWithText("Fertig").performClick()
        compose.waitUntil(5_000) { compose.onAllNodes(hasText("Fertig")).fetchSemanticsNodes().isEmpty() }
        Thread.sleep(300)
        shot("import_ergebnis_uhr", dialog = false)

        // Beim nächsten Öffnen: wieder der zuletzt genutzte Reiter "Aussehen".
        compose.onRoot().performClick()
        compose.onNode(androidx.compose.ui.test.hasContentDescription("Einstellungen")).performClick()
        compose.onNodeWithText("Datei importieren").assertExists()
        assertEquals(1, runBlocking { repo.settings.first().settingsTab })
    }

    // --- Mitgelieferte Testdateien (Ordner testdateien/) ---

    private fun testFile(name: String) = File("../testdateien/$name").readBytes()

    @Test
    fun testFilesAreValid() {
        listOf("rot-weiss.json", "schwarz-gelb.json").forEach { name ->
            val msg = importScheme(android, testFile(name)) {}
            assertTrue(msg, msg.endsWith("importiert."))
        }
        val msg = importFont(android, "PressStart2P.ttf", testFile("PressStart2P.ttf")) {}
        assertEquals("Schrift „PressStart2P“ importiert.", msg)
    }

    private fun clockShot(name: String, settings: app.tischuhr.settings.ClockSettings, colors: app.tischuhr.theme.ClockColors, font: FontFamily? = null) {
        org.robolectric.RuntimeEnvironment.setQualifiers("w891dp-h411dp-land")
        compose.setContent {
            androidx.compose.runtime.CompositionLocalProvider(app.tischuhr.clock.LocalCustomFont provides font) {
                app.tischuhr.clock.ClockScreen(
                    kotlinx.datetime.LocalDateTime(2026, 12, 11, 20, 45, 0),
                    settings.copy(burnInProtection = false),
                    app.tischuhr.clock.InfoData(BatteryState(76, true)),
                    colors,
                )
            }
        }
        shot(name, dialog = false)
    }

    private fun scheme(name: String) = app.tischuhr.theme.ColorSchemeJson.parse(testFile(name).decodeToString())

    @Test fun rotWeissDark() = clockShot("test_rot_weiss_dunkel", app.tischuhr.settings.ClockSettings(), scheme("rot-weiss.json").colors(true))
    @Test fun rotWeissLight() = clockShot("test_rot_weiss_hell", app.tischuhr.settings.ClockSettings(analog = true), scheme("rot-weiss.json").colors(false))
    @Test fun schwarzGelbDark() = clockShot("test_schwarz_gelb_dunkel", app.tischuhr.settings.ClockSettings(analog = true), scheme("schwarz-gelb.json").colors(true))
    @Test fun schwarzGelbLight() = clockShot("test_schwarz_gelb_hell", app.tischuhr.settings.ClockSettings(), scheme("schwarz-gelb.json").colors(false))
    @Test fun pixelFont() {
        importFont(android, "PressStart2P.ttf", testFile("PressStart2P.ttf")) {}
        clockShot(
            "test_pixel_schrift",
            app.tischuhr.settings.ClockSettings(font = ClockFont.CUSTOM, customFontFile = "PressStart2P.ttf"),
            app.tischuhr.theme.BuiltInSchemes.grayscale.colors(true),
            android.loadImportedFont("PressStart2P.ttf"),
        )
    }
}
