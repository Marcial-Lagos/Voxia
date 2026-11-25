package com.example.guia8.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.guia8.data.CuotaAgotada
import com.example.guia8.data.MyMemory
import com.example.guia8.model.Sentido
import com.example.guia8.model.vocabulario
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface Traduccion {
    data object Pendiente : Traduccion
    data object Cargando : Traduccion
    data class Lista(val texto: String) : Traduccion
    data object Error : Traduccion
    data object SinCuota : Traduccion
}

data class PracticaUiState(val indice: Int = 0, val sentido: Sentido = Sentido.AlTurco, val traduccion: Traduccion = Traduccion.Pendiente) {
    val palabra get() = vocabulario[indice]
}

class PracticaViewModel(
    private val traducir: suspend (String, Sentido) -> String = MyMemory::traducir
) : ViewModel() {
    private val _estado = MutableStateFlow(PracticaUiState())
    val estado = _estado.asStateFlow()
    private var consulta: Job? = null

    fun cambiarSentido(sentido: Sentido) {
        consulta?.cancel()
        _estado.value = _estado.value.copy(sentido = sentido, traduccion = Traduccion.Pendiente)
    }

    fun siguiente() {
        consulta?.cancel()
        _estado.value = _estado.value.copy(indice = (_estado.value.indice + 1) % vocabulario.size, traduccion = Traduccion.Pendiente)
    }

    fun consultar() {
        val actual = _estado.value
        if (actual.traduccion == Traduccion.Cargando || actual.traduccion is Traduccion.Lista) return
        _estado.value = actual.copy(traduccion = Traduccion.Cargando)
        consulta = viewModelScope.launch {
            val resultado = try {
                Traduccion.Lista(traducir(actual.palabra.frase(actual.sentido.origen), actual.sentido))
            } catch (_: CuotaAgotada) {
                Traduccion.SinCuota
            } catch (_: IOException) {
                Traduccion.Error
            }
            // Ignora una respuesta tardía si ya se pasó a otra palabra.
            ensureActive()
            _estado.value = actual.copy(traduccion = resultado)
        }
    }
}
