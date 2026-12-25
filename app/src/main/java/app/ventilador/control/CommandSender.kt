package app.ventilador.control

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

enum class Link { DEMO, DISCONNECTED, CONNECTING, CONNECTED }

/**
 * El camino hasta el ESP32. La interfaz solo conoce esto, así que sumar Bluetooth o Firebase
 * es escribir otra implementación y elegirla en [MainViewModel].
 */
interface CommandSender {
    val link: StateFlow<Link>

    /** Devuelve true si el ESP32 recibió la orden. */
    suspend fun send(command: Command): Boolean
}

/** Permite recorrer la interfaz sin ESP32: no envía nada. */
class DemoSender : CommandSender {
    override val link = MutableStateFlow(Link.DEMO)
    override suspend fun send(command: Command) = true
}
