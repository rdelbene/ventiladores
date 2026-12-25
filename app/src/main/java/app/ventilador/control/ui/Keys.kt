package app.ventilador.control.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.ventilador.control.Command
import app.ventilador.control.R
import kotlinx.coroutines.delay

private const val REPEAT_AFTER_MS = 450L
private const val REPEAT_EVERY_MS = 220L

/** Una tecla del control. Con [repeats] sigue enviando mientras se mantiene apretada. */
@Composable
fun Key(
    command: Command,
    onCommand: (Command) -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    repeats: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = LocalRemoteColors.current
    val haptics = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val send by rememberUpdatedState {
        haptics.performHapticFeedback(HapticFeedbackType.VirtualKey)
        onCommand(command)
    }
    var repeated by remember { mutableStateOf(false) }

    if (repeats) {
        LaunchedEffect(pressed) {
            if (!pressed) return@LaunchedEffect
            repeated = false
            delay(REPEAT_AFTER_MS)
            while (true) {
                repeated = true
                send()
                delay(REPEAT_EVERY_MS)
            }
        }
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(if (pressed) colors.keyPressed else colors.key)
            .clickable(interaction, indication = null, role = Role.Button) {
                // Al soltar después de repetir, no manda una orden de más.
                if (repeated) repeated = false else send()
            }
            .semantics { contentDescription = command.label },
        contentAlignment = Alignment.Center,
        content = content,
    )
}

@Composable
fun legendColor(active: Boolean, accent: Color = LocalRemoteColors.current.air): Color =
    if (active) accent else LocalRemoteColors.current.legend

@Composable
fun KeyIcon(@DrawableRes icon: Int, tint: Color, size: Int = 24) {
    Icon(painterResource(icon), contentDescription = null, tint = tint, modifier = Modifier.size(size.dp))
}

/** Tecla con dibujo y nombre debajo. */
@Composable
fun LabeledKey(
    command: Command,
    @DrawableRes icon: Int,
    text: String,
    active: Boolean,
    accent: Color,
    onCommand: (Command) -> Unit,
    modifier: Modifier = Modifier,
) {
    Key(command, onCommand, modifier.height(64.dp)) {
        val tint = legendColor(active, accent)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            KeyIcon(icon, tint)
            Text(text, color = tint, fontSize = 13.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium)
        }
    }
}

/** Tecla doble − / + con el nombre en el medio, como las verticales del control. */
@Composable
fun RockerKey(
    text: String,
    @DrawableRes icon: Int,
    down: Command,
    up: Command,
    last: Command?,
    accent: Color,
    onCommand: (Command) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalRemoteColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(colors.key),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RockerEnd(down, R.drawable.ic_minus, last == down, accent, onCommand)
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KeyIcon(icon, colors.legend, size = 22)
            Text(text, color = colors.legend, fontSize = 15.sp, fontWeight = FontWeight.Medium)
        }
        RockerEnd(up, R.drawable.ic_plus, last == up, accent, onCommand)
    }
}

@Composable
private fun RockerEnd(
    command: Command,
    @DrawableRes icon: Int,
    active: Boolean,
    accent: Color,
    onCommand: (Command) -> Unit,
) {
    Key(command, onCommand, Modifier.width(96.dp).fillMaxHeight(), RoundedCornerShape(28.dp), repeats = true) {
        KeyIcon(icon, legendColor(active, accent), size = 26)
    }
}
