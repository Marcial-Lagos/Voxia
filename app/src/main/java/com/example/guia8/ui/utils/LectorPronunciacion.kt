package com.example.guia8.ui.utils

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.guia8.model.Idioma
import java.util.Locale

internal enum class EstadoLector {
    Preparando, Listo, Leyendo, SinMotor, SinIdioma, FalloDeLectura
}

internal interface LectorPronunciacion {
    val estado: EstadoLector
    fun leer(palabra: String, idioma: Idioma)
    fun detener()
}

@Composable
internal fun recordarLectorPronunciacion(): LectorPronunciacion {
    val contexto = LocalContext.current.applicationContext
    val lector = remember(contexto) { LectorAndroid() }
    DisposableEffect(lector) {
        lector.iniciar(contexto)
        onDispose { lector.cerrar() }
    }
    return lector
}

private class LectorAndroid : LectorPronunciacion {
    override var estado by mutableStateOf(EstadoLector.Preparando)
        private set

    private val principal = Handler(Looper.getMainLooper())
    private var motor: TextToSpeech? = null
    private var secuencia = 0L
    private var lecturaActual: String? = null
    private val progreso = object : UtteranceProgressListener() {
        override fun onStart(utteranceId: String) = Unit
        override fun onDone(utteranceId: String) = terminar(utteranceId, EstadoLector.Listo)
        override fun onStop(utteranceId: String, interrupted: Boolean) = terminar(utteranceId, EstadoLector.Listo)

        @Deprecated("Requerido por UtteranceProgressListener")
        override fun onError(utteranceId: String) = terminar(utteranceId, EstadoLector.FalloDeLectura)

        override fun onError(utteranceId: String, errorCode: Int) {
            val estadoError = if (errorCode == TextToSpeech.ERROR_NOT_INSTALLED_YET) {
                EstadoLector.SinIdioma
            } else {
                EstadoLector.FalloDeLectura
            }
            terminar(utteranceId, estadoError)
        }
    }

    fun iniciar(contexto: Context) {
        motor = TextToSpeech(contexto) { resultado ->
            // El motor puede notificar incluso antes de que termine el constructor.
            principal.post {
                val voz = motor ?: return@post
                estado = when {
                    resultado != TextToSpeech.SUCCESS -> EstadoLector.SinMotor
                    else -> {
                        voz.setOnUtteranceProgressListener(progreso)
                        EstadoLector.Listo
                    }
                }
            }
        }
    }

    private fun terminar(id: String, nuevoEstado: EstadoLector) {
        principal.post {
            if (lecturaActual == id) {
                lecturaActual = null
                estado = nuevoEstado
            }
        }
    }

    override fun leer(palabra: String, idioma: Idioma) {
        val voz = motor ?: return
        detener()
        if (voz.setLanguage(Locale.forLanguageTag(idioma.etiqueta)) < TextToSpeech.LANG_AVAILABLE) {
            estado = EstadoLector.SinIdioma
            return
        }
        val id = (++secuencia).toString()
        lecturaActual = id
        estado = EstadoLector.Leyendo
        if (voz.speak(palabra, TextToSpeech.QUEUE_FLUSH, null, id) == TextToSpeech.ERROR) {
            lecturaActual = null
            estado = EstadoLector.FalloDeLectura
        }
    }

    override fun detener() {
        if (lecturaActual != null) {
            lecturaActual = null
            motor?.stop()
            estado = EstadoLector.Listo
        } else if (estado == EstadoLector.FalloDeLectura || estado == EstadoLector.SinIdioma) {
            estado = EstadoLector.Listo
        }
    }

    fun cerrar() {
        detener()
        motor?.shutdown()
        motor = null
    }
}
