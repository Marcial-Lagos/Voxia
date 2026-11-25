package com.example.guia8

import com.example.guia8.data.MyMemory
import com.example.guia8.model.*
import com.example.guia8.viewmodel.*
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.Assert.*
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TraductorTest {
    private val dispatcher = StandardTestDispatcher()
    @Before fun iniciar() { Dispatchers.setMain(dispatcher) }
    @After fun cerrar() { Dispatchers.resetMain() }

    @Test fun lasDiezTarjetasYFrasesFuncionanSinRedEnAmbosSentidos() {
        val vm = TraductorViewModel { _, _ -> error("Una tarjeta no debe usar internet") }
        for (p in vocabulario) for (s in Sentido.entries) {
            for ((fuente, meta) in listOf(p.texto(s.origen) to p.texto(s.destino), p.frase(s.origen) to p.frase(s.destino))) {
                vm.editar(fuente)
                vm.consultar(s)
                assertEquals(Traduccion.Lista(meta), vm.estado.value.respuesta)
            }
        }
    }

    @Test fun fraseLibreSolicitaElParCorrectoEInvierteElResultado() = runTest(dispatcher) {
        val vm = TraductorViewModel { frase, sentido ->
            assertEquals("Bugün hava güzel.", frase)
            assertEquals(Sentido.AlEspanol, sentido)
            "Hoy hace buen tiempo."
        }
        vm.editar("Bugün hava güzel.")
        vm.consultar(Sentido.AlEspanol)
        testScheduler.advanceUntilIdle()
        vm.invertir()
        assertEquals("Hoy hace buen tiempo.", vm.estado.value.entrada)
        assertEquals(Traduccion.Pendiente, vm.estado.value.respuesta)
        assertTrue(MyMemory.urlPara("ş", Sentido.AlEspanol).query.contains("langpair=tr%7Ces"))
    }

    @Test fun editarDescartaLaRespuestaAnteriorYRespetaElLimiteDeBytes() = runTest(dispatcher) {
        val pendiente = CompletableDeferred<String>()
        val vm = TraductorViewModel { _, _ -> pendiente.await() }
        vm.editar("Una frase nueva"); vm.consultar(Sentido.AlTurco)
        testScheduler.runCurrent()
        vm.editar("ş".repeat(251))
        pendiente.complete("texto anterior"); testScheduler.advanceUntilIdle()
        assertFalse(vm.estado.value.puedeTraducir)
        assertEquals(Traduccion.Pendiente, vm.estado.value.respuesta)
    }

    @Test fun reconoceLaIConYSinPuntoEnTurco() {
        assertTrue(coincideConPalabra("nasılsın", "NASILSIN", Idioma.Turco))
        assertTrue(coincideConPalabra("kedi", "KEDİ", Idioma.Turco))
        assertFalse(coincideConPalabra("kedi", "kedı", Idioma.Turco))
    }
}
