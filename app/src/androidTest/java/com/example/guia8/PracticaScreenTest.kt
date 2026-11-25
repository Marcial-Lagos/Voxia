package com.example.guia8

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.core.app.ActivityOptionsCompat
import com.example.guia8.ui.screens.PracticaScreen
import com.example.guia8.model.Idioma
import com.example.guia8.ui.utils.EstadoLector
import com.example.guia8.ui.utils.LectorPronunciacion
import com.example.guia8.viewmodel.PracticaViewModel
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class PracticaScreenTest {
    @get:Rule val ui = createAndroidComposeRule<ComponentActivity>()

    private class LectorDePrueba(inicial: EstadoLector = EstadoLector.Listo) : LectorPronunciacion {
        override var estado by mutableStateOf(inicial)
        val eventos = mutableListOf<String>()

        override fun leer(palabra: String, idioma: Idioma) {
            eventos.add("leer ${idioma.etiqueta} $palabra")
            estado = EstadoLector.Leyendo
        }

        override fun detener() {
            eventos.add("detener")
            if (estado == EstadoLector.Leyendo) estado = EstadoLector.Listo
        }
    }

    private fun abrirPractica(lector: LectorDePrueba = LectorDePrueba(), responder: (Intent) -> Intent) {
        val registro = object : ActivityResultRegistry() {
            override fun <I, O> onLaunch(
                requestCode: Int,
                contract: ActivityResultContract<I, O>,
                input: I,
                options: ActivityOptionsCompat?
            ) {
                val resultado = responder(contract.createIntent(ui.activity, input))
                dispatchResult(requestCode, Activity.RESULT_OK, resultado)
            }
        }
        val propietario = object : ActivityResultRegistryOwner {
            override val activityResultRegistry = registro
        }
        val modelo = PracticaViewModel { _, _ -> "Çeviri de prueba" }
        ui.setContent {
            CompositionLocalProvider(LocalActivityResultRegistryOwner provides propietario) {
                PracticaScreen(onVolver = {}, viewModel = modelo, lector = lector)
            }
        }
    }

    @Test fun solicitaVozEnTurcoYMuestraLaTranscripcion() {
        abrirPractica { intent ->
            assertEquals(RecognizerIntent.ACTION_RECOGNIZE_SPEECH, intent.action)
            assertEquals("tr-TR", intent.getStringExtra(RecognizerIntent.EXTRA_LANGUAGE))
            Intent().putStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS, arrayListOf("Merhaba!"))
        }
        ui.onNodeWithText("Pronunciar en turco").performScrollTo().performClick()
        ui.onNodeWithText("¡Coincide! Se escuchó «Merhaba!».").assertIsDisplayed()
        ui.onNodeWithText("Siguiente palabra").performScrollTo().performClick()
        ui.onNodeWithText("Gracias", ignoreCase = false).assertExists()
        ui.onNodeWithText("¡Coincide!", substring = true).assertDoesNotExist()
    }

    @Test fun sinReconocedorPermiteTraducirYContinuar() {
        abrirPractica { throw ActivityNotFoundException() }
        ui.onNodeWithText("Pronunciar en turco").performScrollTo().performClick()
        ui.onNodeWithText("Este equipo no tiene reconocimiento de voz disponible.").assertExists()
        ui.onNodeWithText("Traducir frase al turco").performScrollTo().performClick()
        ui.onNodeWithText("MyMemory: Çeviri de prueba").performScrollTo().assertIsDisplayed()
        ui.onNodeWithText("Siguiente palabra").performScrollTo().performClick()
        ui.onNodeWithText("MyMemory:", substring = true).assertDoesNotExist()
    }

    @Test fun muestraLoQueSeEscuchoCuandoDifiereDeLaPalabra() {
        abrirPractica {
            Intent().putStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS, arrayListOf("ola"))
        }
        ui.onNodeWithText("Pronunciar en turco").performScrollTo().performClick()
        ui.onNodeWithText("Se escuchó «ola». Prueba con «Merhaba».").assertExists()
    }

    @Test fun reproduceLaPalabraVisibleYDetieneElAudioAntesDelMicrofono() {
        val lector = LectorDePrueba()
        abrirPractica(lector) {
            lector.eventos.add("micrófono")
            Intent().putStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS, arrayListOf("teşekkürler"))
        }
        val escuchar = ui.onNodeWithText("Escuchar en turco")
        escuchar.performScrollTo().performClick()
        ui.onNodeWithText("Siguiente palabra").performScrollTo().performClick()
        escuchar.performScrollTo().performClick()
        ui.onNodeWithText("Pronunciar en turco").performScrollTo().performClick()
        ui.runOnIdle {
            assertEquals(listOf("leer tr-TR Merhaba", "detener", "leer tr-TR Teşekkürler", "detener", "micrófono"), lector.eventos)
        }
        ui.onNodeWithText("¡Coincide!", substring = true).assertExists()
    }

    @Test fun sePuedeSeguirPracticandoSinVozEnTurco() {
        abrirPractica(LectorDePrueba(EstadoLector.SinIdioma)) { Intent() }
        ui.onNodeWithText("Escuchar en turco").assertExists()
        ui.onNodeWithText("Instala la voz turca", substring = true).assertExists()
        ui.onNodeWithText("Siguiente palabra").performScrollTo().performClick()
        ui.onNodeWithText("Gracias").assertExists()
    }

    @Test fun permiteReintentarLaLecturaTrasUnErrorDeAudio() {
        val lector = LectorDePrueba()
        abrirPractica(lector) { Intent() }
        val escuchar = ui.onNodeWithText("Escuchar en turco")
        escuchar.performScrollTo().performClick()
        ui.runOnIdle { lector.estado = EstadoLector.FalloDeLectura }
        ui.onNodeWithText("No se pudo reproducir.", substring = true).assertExists()
        escuchar.performScrollTo().performClick()
        ui.runOnIdle { assertEquals(listOf("leer tr-TR Merhaba", "leer tr-TR Merhaba"), lector.eventos) }
    }

    @Test fun enSentidoInversoLeeYEscuchaEspanol() {
        val lector = LectorDePrueba()
        abrirPractica(lector) { intent ->
            assertEquals("es-ES", intent.getStringExtra(RecognizerIntent.EXTRA_LANGUAGE))
            Intent().putStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS, arrayListOf("hola"))
        }
        ui.onNodeWithText("Español · İspanyolca").performScrollTo().performClick()
        ui.onNodeWithText("İspanyolca dinle").performScrollTo().performClick()
        ui.onNodeWithText("İspanyolca söyle").performScrollTo().performClick()
        ui.runOnIdle { org.junit.Assert.assertTrue("leer es-ES Hola" in lector.eventos) }
        ui.onNodeWithText("Harika!", substring = true).assertExists()
    }
}
