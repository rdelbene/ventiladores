package app.ventilador.control

/**
 * Cada función del control remoto Lumenac.
 *
 * [code] es el texto que recibe el ESP32: si cambia acá, tiene que cambiar también en el firmware.
 */
enum class Command(val code: String, val label: String) {
    LIGHT_TOGGLE("LIGHT_TOGGLE", "Luz"),
    ALL_OFF("ALL_OFF", "Apagar todo"),

    FAN_FORWARD("FAN_FORWARD", "Giro normal"),
    FAN_REVERSE("FAN_REVERSE", "Giro inverso"),
    SPEED_1("SPEED_1", "Velocidad 1"),
    SPEED_2("SPEED_2", "Velocidad 2"),
    SPEED_3("SPEED_3", "Velocidad 3"),
    SPEED_4("SPEED_4", "Velocidad 4"),
    SPEED_5("SPEED_5", "Velocidad 5"),
    SPEED_6("SPEED_6", "Velocidad 6"),
    FAN_OFF("FAN_OFF", "Apagar ventilador"),
    /** En el control es FAN OFF apretado 3 segundos: el ESP32 tiene que repetir esa señal ese tiempo. */
    PAIR("PAIR", "Emparejar"),
    BREEZE("BREEZE", "Brisa"),
    TIMER_2H("TIMER_2H", "Apagar en 2 horas"),
    TIMER_4H("TIMER_4H", "Apagar en 4 horas"),

    BRIGHTNESS_UP("BRIGHTNESS_UP", "Más brillo"),
    BRIGHTNESS_DOWN("BRIGHTNESS_DOWN", "Menos brillo"),
    TONE_UP("TONE_UP", "Tono de luz +"),
    TONE_DOWN("TONE_DOWN", "Tono de luz −"),
    TONE_SWITCH("TONE_SWITCH", "Cambiar tono de luz"),
    NIGHT_LIGHT("NIGHT_LIGHT", "Luz de noche"),
    ;

    companion object {
        val speeds = listOf(SPEED_1, SPEED_2, SPEED_3, SPEED_4, SPEED_5, SPEED_6)
    }
}
