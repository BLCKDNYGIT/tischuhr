package app.tischuhr

import androidx.compose.ui.window.ComposeUIViewController
import app.tischuhr.platform.IosPlatformServices
import app.tischuhr.settings.SettingsRepository
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.Foundation.NSUserDomainMask
import platform.UIKit.UIViewController

private val repository: SettingsRepository by lazy {
    SettingsRepository.create(documentsPath() + "/" + SettingsRepository.FILE_NAME)
}

/** Wird aus Swift (iosApp/ContentView.swift) aufgerufen. */
fun MainViewController(): UIViewController = ComposeUIViewController {
    TischuhrApp(services = IosPlatformServices(), repository = repository)
}

@OptIn(ExperimentalForeignApi::class)
private fun documentsPath(): String {
    val url: NSURL? = NSFileManager.defaultManager.URLForDirectory(
        directory = NSDocumentDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = true,
        error = null,
    )
    return requireNotNull(url?.path) { "Dokumente-Ordner nicht gefunden" }
}
