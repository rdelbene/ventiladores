package app.ventilador.control

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import app.ventilador.control.ui.RemoteScreen
import app.ventilador.control.ui.RemoteTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h740dp-xhdpi")
class RemoteScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val sent = mutableListOf<Command>()

    @Before
    fun show() = compose.setContent {
        RemoteTheme { RemoteScreen(Link.CONNECTED, null, { sent += it }, {}) }
    }

    @Test
    fun `cada tecla manda su propia orden`() {
        val keys = Command.entries - Command.PAIR
        for (command in keys) {
            val key = compose.onNodeWithContentDescription(command.label)
            if (command != Command.ALL_OFF) key.performScrollTo()
            key.performClick()
        }
        assertEquals(keys, sent)
    }

    @Test
    fun `emparejar pide confirmacion`() {
        compose.onNodeWithContentDescription("Más opciones").performClick()
        compose.onNodeWithText("Emparejar con el ventilador").performClick()
        assertTrue(sent.isEmpty())
        compose.onNodeWithText("Emparejar").performClick()
        assertEquals(listOf(Command.PAIR), sent)
    }

    @Test
    fun `mantener apretado repite el brillo`() {
        val key = compose.onNodeWithContentDescription(Command.BRIGHTNESS_UP.label).performScrollTo()
        // Con la tecla apretada la pantalla nunca queda en reposo: el reloj se maneja a mano.
        compose.mainClock.autoAdvance = false
        key.performTouchInput { down(center) }
        compose.mainClock.advanceTimeBy(1_000)
        key.performTouchInput { up() }
        compose.mainClock.advanceTimeBy(1_000)
        assertTrue("enviadas: ${sent.size}", sent.size in 2..4)
    }
}
