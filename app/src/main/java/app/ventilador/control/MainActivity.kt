package app.ventilador.control

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.ventilador.control.ui.RemoteScreen
import app.ventilador.control.ui.RemoteTheme
import app.ventilador.control.ui.UpdateDialog

class MainActivity : ComponentActivity() {
    private val model: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            RemoteTheme {
                val link by model.link.collectAsStateWithLifecycle()
                val last by model.last.collectAsStateWithLifecycle()
                val update by model.updater.state.collectAsStateWithLifecycle()
                RemoteScreen(
                    link = link,
                    last = last,
                    onCommand = model::send,
                    onCheckUpdates = { model.updater.check(manual = true) },
                )
                UpdateDialog(
                    state = update,
                    onDownload = model.updater::download,
                    onInstall = { model.updater.install(this) },
                    onDismiss = model.updater::dismiss,
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        model.updater.onResume(this)
    }
}
