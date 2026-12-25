package app.ventilador.control

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.ventilador.control.update.Updater
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Último botón tocado. El control no recibe respuesta del ventilador: no sabemos su estado real. */
data class LastCommand(val command: Command, val delivered: Boolean)

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val sender: CommandSender = DemoSender()
    val link = sender.link

    private val _last = MutableStateFlow<LastCommand?>(null)
    val last = _last.asStateFlow()

    val updater = Updater(app, viewModelScope)

    init {
        updater.check(manual = false)
    }

    fun send(command: Command) {
        viewModelScope.launch {
            _last.value = LastCommand(command, sender.send(command))
        }
    }
}
