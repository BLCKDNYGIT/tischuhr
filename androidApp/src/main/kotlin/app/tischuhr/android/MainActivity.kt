package app.tischuhr.android

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import app.tischuhr.TischuhrApp
import app.tischuhr.platform.ActivityHost
import app.tischuhr.platform.AndroidPlatformServices

class MainActivity : ComponentActivity(), ActivityHost {

    private lateinit var services: AndroidPlatformServices
    private var onFilePicked: ((Uri) -> Unit)? = null

    private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) {
        services.onPermissionsMaybeChanged()
    }

    private val fileLauncher = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val callback = onFilePicked
        onFilePicked = null
        if (uri != null) callback?.invoke(uri)
    }

    private var onFileCreated: ((Uri) -> Unit)? = null

    private val createLauncher = registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        val callback = onFileCreated
        onFileCreated = null
        if (uri != null) callback?.invoke(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        hideSystemBars()

        services = AndroidPlatformServices(this, window, host = this, pro = BuildConfig.PRO)
        val repository = AndroidPlatformServices.settingsRepository(this)
        setContent {
            TischuhrApp(services = services, repository = repository)
        }
    }

    override fun onResume() {
        super.onResume()
        // Nach Rückkehr aus den Systemeinstellungen (z. B. Benachrichtigungszugriff) neu prüfen.
        services.onPermissionsMaybeChanged()
    }

    override fun requestPermission(permission: String) = permissionLauncher.launch(permission)

    override fun pickFile(mimeTypes: Array<String>, onPicked: (Uri) -> Unit) {
        onFilePicked = onPicked
        fileLauncher.launch(mimeTypes)
    }

    override fun createFile(suggestedName: String, onCreated: (Uri) -> Unit) {
        onFileCreated = onCreated
        createLauncher.launch(suggestedName)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    /** Echtes Vollbild; kurzes Wischen vom Rand holt die Leisten vorübergehend zurück. */
    private fun hideSystemBars() {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }
}
