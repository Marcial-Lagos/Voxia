package com.example.guia8

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.lifecycle.ViewModelProvider
import com.example.guia8.viewmodel.JuegoViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class JuegoViewModelTest {
    @get:Rule val ui = createAndroidComposeRule<ComponentActivity>()

    @Test fun unDobleToqueSumaUnaSolaVez() {
        ui.activityRule.scenario.onActivity {
            val juego = ViewModelProvider(it)[JuegoViewModel::class.java]
            juego.responder(true)
            juego.responder(true)
            assertEquals(1, juego.estado.value.puntaje)
            assertEquals(3, juego.estado.value.vidas)
            juego.avanzarTarjeta()
            assertEquals(1, juego.estado.value.indiceActual)
            assertFalse(juego.estado.value.mostrarFeedback)
        }
    }

    @Test fun tresErroresTerminanLaPartidaYSePuedeReiniciar() {
        ui.activityRule.scenario.onActivity {
            val juego = ViewModelProvider(it)[JuegoViewModel::class.java]
            repeat(3) {
                juego.responder(!juego.estado.value.tarjetaActual!!.esCorrecta)
                juego.avanzarTarjeta()
            }
            assertTrue(juego.estado.value.juegoTerminado)
            assertEquals(0, juego.estado.value.vidas)
            juego.reiniciarJuego()
            assertFalse(juego.estado.value.juegoTerminado)
            assertEquals(0, juego.estado.value.indiceActual)
            assertEquals(3, juego.estado.value.vidas)
        }
    }
}
