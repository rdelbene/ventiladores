package app.ventilador.control.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.ventilador.control.BuildConfig
import app.ventilador.control.Command
import app.ventilador.control.LastCommand
import app.ventilador.control.Link
import app.ventilador.control.R

@Composable
fun RemoteScreen(
    link: Link,
    last: LastCommand?,
    onCommand: (Command) -> Unit,
    onCheckUpdates: () -> Unit,
) {
    val colors = LocalRemoteColors.current
    Box(Modifier.fillMaxSize().background(colors.body).safeDrawingPadding(), Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 440.dp).padding(horizontal = 16.dp)) {
            Header(link, last, onCommand, onCheckUpdates)
            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
            ) {
                FanKeys(last?.command, onCommand)
                LightKeys(last?.command, onCommand, Modifier.padding(top = 10.dp))
            }
            Key(
                Command.ALL_OFF,
                onCommand,
                Modifier.padding(vertical = 12.dp).fillMaxWidth().height(58.dp),
                RoundedCornerShape(29.dp),
            ) {
                val tint = legendColor(last?.command == Command.ALL_OFF)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    KeyIcon(R.drawable.ic_power, tint)
                    Text("Apagar todo", color = tint, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun Header(link: Link, last: LastCommand?, onCommand: (Command) -> Unit, onCheckUpdates: () -> Unit) {
    val colors = LocalRemoteColors.current
    Row(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(start = 4.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(9.dp).background(link.color(), CircleShape))
                Text(link.text(), color = colors.ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            }
            Text(
                text = when {
                    last == null -> "Tocá un botón"
                    link == Link.DEMO -> "${last.command.label} (no se envía)"
                    last.delivered -> "Última orden: ${last.command.label}"
                    else -> "No llegó: ${last.command.label}"
                },
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                color = colors.inkSoft,
                fontSize = 14.sp,
            )
        }
        Menu(onCommand, onCheckUpdates)
    }
}

private fun Link.text() = when (this) {
    Link.DEMO -> "Modo de prueba"
    Link.DISCONNECTED -> "Sin conexión"
    Link.CONNECTING -> "Conectando…"
    Link.CONNECTED -> "Conectado"
}

private fun Link.color() = when (this) {
    Link.DEMO, Link.CONNECTING -> Color(0xFFE09A1A)
    Link.DISCONNECTED -> Color(0xFFD1493F)
    Link.CONNECTED -> Color(0xFF2E9E6B)
}

@Composable
private fun Menu(onCommand: (Command) -> Unit, onCheckUpdates: () -> Unit) {
    var open by rememberSaveable { mutableStateOf(false) }
    var pairing by rememberSaveable { mutableStateOf(false) }
    Box {
        IconButton(onClick = { open = true }) {
            Icon(painterResource(R.drawable.ic_more), "Más opciones", tint = LocalRemoteColors.current.ink)
        }
        DropdownMenu(open, onDismissRequest = { open = false }) {
            DropdownMenuItem(
                text = { Text("Emparejar con el ventilador") },
                onClick = { open = false; pairing = true },
            )
            DropdownMenuItem(
                text = { Text("Buscar actualizaciones") },
                onClick = { open = false; onCheckUpdates() },
            )
            DropdownMenuItem(
                text = { Text("Versión ${BuildConfig.VERSION_NAME}") },
                onClick = {},
                enabled = false,
            )
        }
    }
    if (pairing) {
        AlertDialog(
            onDismissRequest = { pairing = false },
            title = { Text("Emparejar con el ventilador") },
            text = {
                Text(
                    "1. Cortá la corriente del ventilador y volvé a darla.\n" +
                        "2. Antes de que pasen 3 segundos, tocá Emparejar.\n" +
                        "3. Si la luz parpadea 2 veces, quedó emparejado.",
                )
            },
            confirmButton = {
                TextButton(onClick = { pairing = false; onCommand(Command.PAIR) }) { Text("Emparejar") }
            },
            dismissButton = { TextButton(onClick = { pairing = false }) { Text("Cancelar") } },
        )
    }
}

/** La rueda, con el sentido de giro y el temporizador en las esquinas que deja libres. */
@Composable
private fun FanKeys(last: Command?, onCommand: (Command) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth().height(292.dp)) {
        // En pantallas angostas la rueda se achica para no pisar las esquinas.
        val diameter = minOf(264.dp, maxWidth - 60.dp)
        SpeedDial(last, onCommand, diameter, modifier = Modifier.align(Alignment.Center))
        CornerKey(Command.FAN_FORWARD, "Normal", last, onCommand, Modifier.align(Alignment.TopStart), R.drawable.ic_forward)
        CornerKey(Command.FAN_REVERSE, "Inverso", last, onCommand, Modifier.align(Alignment.TopEnd), R.drawable.ic_reverse)
        CornerKey(Command.TIMER_2H, "2 h", last, onCommand, Modifier.align(Alignment.BottomStart))
        CornerKey(Command.TIMER_4H, "4 h", last, onCommand, Modifier.align(Alignment.BottomEnd))
    }
}

@Composable
private fun CornerKey(
    command: Command,
    text: String,
    last: Command?,
    onCommand: (Command) -> Unit,
    modifier: Modifier,
    icon: Int? = null,
) {
    val tint = legendColor(last == command)
    Key(command, onCommand, modifier.size(58.dp), RoundedCornerShape(18.dp)) {
        if (icon == null) {
            Text(text, color = tint, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                KeyIcon(icon, tint)
                Text(text, color = tint, fontSize = 12.sp, lineHeight = 15.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun LightKeys(last: Command?, onCommand: (Command) -> Unit, modifier: Modifier = Modifier) {
    val lamp = LocalRemoteColors.current.lamp
    val air = LocalRemoteColors.current.air
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            val key = Modifier.weight(1f)
            LabeledKey(Command.BREEZE, R.drawable.ic_breeze, "Brisa", last == Command.BREEZE, air, onCommand, key)
            LabeledKey(Command.LIGHT_TOGGLE, R.drawable.ic_light, "Luz", last == Command.LIGHT_TOGGLE, lamp, onCommand, key)
            LabeledKey(Command.TONE_SWITCH, R.drawable.ic_tone, "Tono", last == Command.TONE_SWITCH, lamp, onCommand, key)
            LabeledKey(Command.NIGHT_LIGHT, R.drawable.ic_night, "Noche", last == Command.NIGHT_LIGHT, lamp, onCommand, key)
        }
        RockerKey("Brillo", R.drawable.ic_light, Command.BRIGHTNESS_DOWN, Command.BRIGHTNESS_UP, last, lamp, onCommand)
        RockerKey("Tono", R.drawable.ic_tone, Command.TONE_DOWN, Command.TONE_UP, last, lamp, onCommand)
    }
}
