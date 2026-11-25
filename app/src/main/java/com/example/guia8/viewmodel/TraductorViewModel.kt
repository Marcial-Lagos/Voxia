package com.example.guia8.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.guia8.data.CuotaAgotada
import com.example.guia8.data.MyMemory
import com.example.guia8.model.Sentido
import com.example.guia8.model.traduccionLocal
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

data class TextoTraductor(val entrada: String = "", val respuesta: Traduccion = Traduccion.Pendiente) {
    val demasiadoLargo get() = entrada.trim().toByteArray(Charsets.UTF_8).size > 500
    val puedeTraducir get() = entrada.isNotBlank() && !demasiadoLargo && respuesta != Traduccion.Cargando
}

class TraductorViewModel(private val traducir: suspend (String, Sentido) -> String = MyMemory::traducir) : ViewModel() {
    private val _estado = MutableStateFlow(TextoTraductor())
    val estado = _estado.asStateFlow()
    private var consulta: Job? = null

    fun editar(entrada: String) {
        consulta?.cancel()
        _estado.value = TextoTraductor(entrada)
    }

    fun invertir() {
        editar((_estado.value.respuesta as? Traduccion.Lista)?.texto.orEmpty())
    }

    fun consultar(sentido: Sentido) {
        val actual = _estado.value
        if (!actual.puedeTraducir) return
        val frase = actual.entrada.trim()
        val local = traduccionLocal(frase, sentido)
        if (local != null) {
            _estado.value = actual.copy(respuesta = Traduccion.Lista(local))
            return
        }
        _estado.value = actual.copy(respuesta = Traduccion.Cargando)
        consulta = viewModelScope.launch {
            val respuesta = try {
                Traduccion.Lista(traducir(frase, sentido))
            } catch (_: CuotaAgotada) {
                Traduccion.SinCuota
            } catch (_: IOException) {
                Traduccion.Error
            }
            ensureActive()
            _estado.value = actual.copy(respuesta = respuesta)
        }
    }
}
