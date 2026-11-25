package com.example.guia8

import com.example.guia8.data.MyMemory
import com.example.guia8.model.coincideConPalabra
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.URLDecoder

class VocabularioTest {
    @Test fun reconoceMayusculasPuntuacionYEspacios() {
        assertTrue(coincideConPalabra("Por favor", " ¡POR   FAVOR! "))
    }

    @Test fun aceptaUnicodeEquivalenteSinConfundirEnieYTildes() {
        assertTrue(coincideConPalabra("Sí", "Si\u0301"))
        assertFalse(coincideConPalabra("Sí", "si"))
        assertFalse(coincideConPalabra("Año", "ano"))
    }

    @Test fun rechazaSilencioYOtrasPalabras() {
        assertFalse(coincideConPalabra("Pan", "  "))
        assertFalse(coincideConPalabra("Pan", "panadería"))
    }

    @Test fun codificaLaFraseComoUnSoloParametroEnEspanolTurco() {
        val frase = "¿Pan & té?"
        val url = MyMemory.urlPara(frase)
        val parametros = url.query.split("&").associate {
            it.substringBefore("=") to URLDecoder.decode(it.substringAfter("="), "UTF-8")
        }
        assertEquals("https", url.protocol)
        assertEquals("api.mymemory.translated.net", url.host)
        assertEquals(mapOf("q" to frase, "langpair" to "es|tr"), parametros)
    }
}
