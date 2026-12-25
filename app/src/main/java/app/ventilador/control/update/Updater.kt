package app.ventilador.control.update

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.core.content.edit
import app.ventilador.control.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data class Available(val release: Release) : UpdateState
    data class Downloading(val release: Release, val progress: Float) : UpdateState
    data class Ready(val release: Release, val apk: File) : UpdateState

    /** Avisos que se cierran con "Entendido". */
    data class Notice(val title: String, val text: String) : UpdateState
}

class Updater(private val context: Context, private val scope: CoroutineScope) {
    private val _state = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val state = _state.asStateFlow()

    private val prefs = context.getSharedPreferences("updates", Context.MODE_PRIVATE)
    private val folder = File(context.cacheDir, "updates")
    private var job: Job? = null
    private var waitingForPermission = false

    init {
        announceIfJustUpdated()
    }

    /** Los errores solo se muestran si la búsqueda la pidió la persona. */
    fun check(manual: Boolean) {
        if (job?.isActive == true) return
        if (BuildConfig.GITHUB_REPO.isEmpty()) {
            if (manual) {
                _state.value = UpdateState.Notice(
                    "Actualizaciones sin configurar",
                    "Esta versión se compiló sin indicar el repositorio de GitHub donde buscar.",
                )
            }
            return
        }
        job = scope.launch {
            if (manual) _state.value = UpdateState.Checking
            val result = runCatching { withContext(Dispatchers.IO) { fetchLatest() } }
            ensureActive()
            val release = result.getOrNull()
            when {
                release != null && release.build > BuildConfig.VERSION_CODE ->
                    _state.value = UpdateState.Available(release)

                !manual -> Unit

                result.isFailure -> _state.value = UpdateState.Notice(
                    "No se pudo buscar",
                    "Revisá la conexión a internet y probá de nuevo.",
                )

                else -> _state.value = UpdateState.Notice(
                    "Está al día",
                    "Tenés la última versión: ${BuildConfig.VERSION_NAME}.",
                )
            }
        }
    }

    fun download() {
        val release = (_state.value as? UpdateState.Available)?.release ?: return
        job = scope.launch {
            _state.value = UpdateState.Downloading(release, 0f)
            val next = try {
                UpdateState.Ready(release, withContext(Dispatchers.IO) { fetchApk(release) })
            } catch (_: IOException) {
                UpdateState.Notice(
                    "No se pudo descargar",
                    "La descarga se cortó o llegó dañada. Buscá la actualización de nuevo desde el menú.",
                )
            }
            ensureActive()
            _state.value = next
        }
    }

    fun install(activity: Activity) {
        val ready = _state.value as? UpdateState.Ready ?: return
        if (!context.packageManager.canRequestPackageInstalls()) {
            waitingForPermission = true
            activity.startActivity(
                Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.fromParts("package", context.packageName, null),
                ),
            )
            return
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.files", ready.apk)
        activity.startActivity(
            Intent(Intent.ACTION_VIEW)
                .setDataAndType(uri, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION),
        )
    }

    /** Al volver de Ajustes con el permiso dado, sigue con la instalación. */
    fun onResume(activity: Activity) {
        if (!waitingForPermission) return
        waitingForPermission = false
        if (context.packageManager.canRequestPackageInstalls()) install(activity)
    }

    fun dismiss() {
        job?.cancel()
        _state.value = UpdateState.Idle
    }

    private fun announceIfJustUpdated() {
        val previous = prefs.getInt(LAST_BUILD, 0)
        if (previous in 1 until BuildConfig.VERSION_CODE) {
            _state.value = UpdateState.Notice(
                "Aplicación actualizada",
                "Ya estás usando la versión ${BuildConfig.VERSION_NAME}.",
            )
            folder.deleteRecursively()
        }
        prefs.edit { putInt(LAST_BUILD, BuildConfig.VERSION_CODE) }
    }

    /** Devuelve null si el repositorio todavía no publicó ninguna versión. */
    private fun fetchLatest(): Release? {
        val connection = open("https://api.github.com/repos/${BuildConfig.GITHUB_REPO}/releases/latest")
        try {
            return when (val status = connection.responseCode) {
                HttpURLConnection.HTTP_OK ->
                    parseRelease(connection.inputStream.bufferedReader().use { it.readText() })

                HttpURLConnection.HTTP_NOT_FOUND -> null
                else -> throw IOException("GitHub respondió $status")
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun fetchApk(release: Release): File {
        folder.deleteRecursively()
        folder.mkdirs()
        val file = File(folder, "ventilador-${release.build}.apk")
        val digest = MessageDigest.getInstance("SHA-256")
        val connection = open(release.apkUrl)
        try {
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                throw IOException("GitHub respondió ${connection.responseCode}")
            }
            val total = connection.contentLengthLong
            var received = 0L
            connection.inputStream.use { input ->
                file.outputStream().use { output ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        output.write(buffer, 0, count)
                        digest.update(buffer, 0, count)
                        received += count
                        // compareAndSet: si la persona canceló, no vuelve a abrir el cuadro.
                        val current = _state.value
                        if (current !is UpdateState.Downloading) throw IOException("Descarga cancelada")
                        if (total > 0) {
                            _state.compareAndSet(current, current.copy(progress = received.toFloat() / total))
                        }
                    }
                }
            }
            if (total > 0 && received != total) throw IOException("Descarga incompleta")
        } finally {
            connection.disconnect()
        }
        val hash = digest.digest().joinToString("") { "%02x".format(it) }
        if (release.sha256 != null && release.sha256 != hash) throw IOException("Descarga dañada")
        return file
    }

    private fun open(url: String) = (URL(url).openConnection() as HttpURLConnection).apply {
        connectTimeout = 15_000
        readTimeout = 30_000
        setRequestProperty("User-Agent", "control-ventilador")
    }

    private companion object {
        const val LAST_BUILD = "last_build"
    }
}
