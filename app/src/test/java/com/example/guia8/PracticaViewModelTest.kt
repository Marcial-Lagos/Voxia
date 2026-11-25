package com.example.guia8

import com.example.guia8.data.CuotaAgotada
import com.example.guia8.model.vocabulario
import com.example.guia8.viewmodel.PracticaViewModel
import com.example.guia8.viewmodel.Traduccion
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class PracticaViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    @Before fun preparar() { Dispatchers.setMain(dispatcher) }
    @After fun terminar() { Dispatchers.resetMain() }

    @Test fun consultaElEjemploUnaSolaVezAunqueSePulseDosVeces() = runTest(dispatcher) {
        val llamadas = mutableListOf<String>()
        val modelo = PracticaViewModel { frase, _ ->
            llamadas.add(frase)
            "Merhaba, nasılsın?"
        }
        modelo.consultar()
        modelo.consultar()
        assertEquals(Traduccion.Cargando, modelo.estado.value.traduccion)
        testScheduler.advanceUntilIdle()
        modelo.consultar()
        testScheduler.advanceUntilIdle()
        assertEquals(listOf(vocabulario.first().ejemplo), llamadas)
        assertEquals(Traduccion.Lista("Merhaba, nasılsın?"), modelo.estado.value.traduccion)
    }

    @Test fun permiteReintentarTrasUnFalloDeRed() = runTest(dispatcher) {
        var disponible = false
        val modelo = PracticaViewModel { _, _ ->
            if (!disponible) throw IOException()
            "Merhaba"
        }
        modelo.consultar()
        testScheduler.advanceUntilIdle()
        assertEquals(Traduccion.Error, modelo.estado.value.traduccion)
        disponible = true
        modelo.consultar()
        testScheduler.advanceUntilIdle()
        assertEquals(Traduccion.Lista("Merhaba"), modelo.estado.value.traduccion)
    }

    @Test fun distingueLaCuotaAgotada() = runTest(dispatcher) {
        val modelo = PracticaViewModel { _, _ -> throw CuotaAgotada() }
        modelo.consultar()
        testScheduler.advanceUntilIdle()
        assertEquals(Traduccion.SinCuota, modelo.estado.value.traduccion)
    }

    @Test fun cambiarPalabraDescartaUnaTraduccionPendiente() = runTest(dispatcher) {
        val respuesta = CompletableDeferred<String>()
        val modelo = PracticaViewModel { _, _ -> respuesta.await() }
        modelo.consultar()
        testScheduler.runCurrent()
        modelo.siguiente()
        respuesta.complete("traducción anterior")
        testScheduler.advanceUntilIdle()
        assertEquals(vocabulario[1], modelo.estado.value.palabra)
        assertEquals(Traduccion.Pendiente, modelo.estado.value.traduccion)
    }

    @Test fun alRecorrerElVocabularioRegresaAlInicio() {
        val modelo = PracticaViewModel { _, _ -> error("Cambiar de palabra debe funcionar sin red") }
        repeat(vocabulario.size) { modelo.siguiente() }
        assertEquals(vocabulario.first(), modelo.estado.value.palabra)
    }
}
