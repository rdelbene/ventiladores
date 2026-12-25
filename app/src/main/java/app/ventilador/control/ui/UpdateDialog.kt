package app.ventilador.control.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.ventilador.control.update.UpdateState

@Composable
fun UpdateDialog(
    state: UpdateState,
    onDownload: () -> Unit,
    onInstall: () -> Unit,
    onDismiss: () -> Unit,
) {
    when (state) {
        UpdateState.Idle -> Unit

        UpdateState.Checking -> Dialog("Buscando actualizaciones…", onDismiss, dismiss = "Cancelar") {
            LinearProgressIndicator(Modifier.fillMaxWidth())
        }

        is UpdateState.Available -> Dialog(
            title = "Hay una versión nueva",
            onDismiss = onDismiss,
            dismiss = "Más tarde",
            confirm = "Descargar",
            onConfirm = onDownload,
        ) {
            Text("Versión ${state.release.name}")
            if (state.release.notes.isNotEmpty()) {
                Text(
                    state.release.notes,
                    Modifier.heightIn(max = 200.dp).verticalScroll(rememberScrollState()),
                )
            }
        }

        is UpdateState.Downloading -> Dialog(
            title = "Descargando la versión ${state.release.name}",
            onDismiss = onDismiss,
            dismiss = "Cancelar",
        ) {
            LinearProgressIndicator({ state.progress }, Modifier.fillMaxWidth())
            Text("${(state.progress * 100).toInt()} %")
        }

        is UpdateState.Ready -> Dialog(
            title = "Lista para instalar",
            onDismiss = onDismiss,
            dismiss = "Más tarde",
            confirm = "Instalar",
            onConfirm = onInstall,
        ) {
            Text(
                "Se instala encima de la actual, sin desinstalar nada. La primera vez Android te pide " +
                    "permitir que esta app instale actualizaciones.",
            )
        }

        is UpdateState.Notice -> Dialog(state.title, onDismiss, dismiss = "Entendido") {
            Text(state.text)
        }
    }
}

@Composable
private fun Dialog(
    title: String,
    onDismiss: () -> Unit,
    dismiss: String,
    confirm: String? = null,
    onConfirm: () -> Unit = {},
    content: @Composable () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Column(verticalArrangement = Arrangement.spacedBy(12.dp)) { content() } },
        confirmButton = {
            if (confirm != null) TextButton(onConfirm) { Text(confirm) } else TextButton(onDismiss) { Text(dismiss) }
        },
        dismissButton = if (confirm != null) ({ TextButton(onDismiss) { Text(dismiss) } }) else null,
    )
}
