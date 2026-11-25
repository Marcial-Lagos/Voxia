package com.example.guia8

import com.example.guia8.data.CuotaAgotada
import com.example.guia8.data.MyMemory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.IOException

class MyMemoryTest {
    @Test fun leeUnicodeYEstadoEnTexto() {
        val json = """{"responseStatus":"200","responseData":{"translatedText":" Sıcak ekmek "}}"""
        assertEquals("Sıcak ekmek", MyMemory.leerTraduccion(json))
    }

    @Test fun distingueLasDosRespuestasDeCuota() {
        assertThrows(CuotaAgotada::class.java) { MyMemory.leerTraduccion("""{"responseStatus":429}""") }
        assertThrows(CuotaAgotada::class.java) { MyMemory.leerTraduccion("""{"responseStatus":200,"quotaFinished":true}""") }
    }

    @Test fun rechazaErroresYTraduccionesAusentes() {
        for (respuesta in listOf(
            "no es JSON", """{"responseStatus":403}""",
            """{"responseStatus":200,"responseData":{"translatedText":null}}""",
            """{"responseStatus":200,"responseData":{"translatedText":" "}}"""
        )) {
            assertThrows(IOException::class.java) { MyMemory.leerTraduccion(respuesta) }
        }
    }
}
