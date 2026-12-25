package app.ventilador.control.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Los colores del control real: cuerpo blanco y teclas de goma negras. */
@Immutable
data class RemoteColors(
    val body: Color,
    val ink: Color,
    val inkSoft: Color,
    val key: Color,
    val keyPressed: Color,
    val legend: Color,
    /** Marca la última tecla enviada. */
    val air: Color,
    val lamp: Color,
)

private val Light = RemoteColors(
    body = Color(0xFFEDEFF0),
    ink = Color(0xFF1B1E21),
    inkSoft = Color(0xFF565E64),
    key = Color(0xFF1F2326),
    keyPressed = Color(0xFF3C444A),
    legend = Color(0xFFF4F6F7),
    air = Color(0xFF7FD6EE),
    lamp = Color(0xFFFFC247),
)

private val Dark = RemoteColors(
    body = Color(0xFF14171A),
    ink = Color(0xFFEDEFF0),
    inkSoft = Color(0xFFA2ABB1),
    key = Color(0xFF2A3035),
    keyPressed = Color(0xFF48525A),
    legend = Color(0xFFF4F6F7),
    air = Color(0xFF7FD6EE),
    lamp = Color(0xFFFFC247),
)

val LocalRemoteColors = staticCompositionLocalOf { Light }

@Composable
fun RemoteTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val colors = if (dark) Dark else Light
    val scheme = if (dark) {
        darkColorScheme(
            primary = colors.air, onPrimary = Color(0xFF0C2A33),
            surface = colors.body, onSurface = colors.ink, onSurfaceVariant = colors.inkSoft,
            surfaceContainer = Color(0xFF22272B), surfaceContainerHigh = Color(0xFF22272B),
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF1E4E5F), onPrimary = Color.White,
            surface = colors.body, onSurface = colors.ink, onSurfaceVariant = colors.inkSoft,
            surfaceContainer = Color.White, surfaceContainerHigh = Color.White,
        )
    }
    CompositionLocalProvider(LocalRemoteColors provides colors) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
