package com.example.guia8.data

import com.example.guia8.model.Sentido
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.URL
import java.net.URLEncoder
import javax.net.ssl.HttpsURLConnection

class CuotaAgotada : IOException("Cuota de traducción agotada")

object MyMemory {
    internal fun urlPara(frase: String, sentido: Sentido = Sentido.AlTurco): URL {
        val texto = URLEncoder.encode(frase, "UTF-8")
        return URL("https://api.mymemory.translated.net/get?q=$texto&langpair=${sentido.origen.codigo}%7C${sentido.destino.codigo}")
    }

    suspend fun traducir(frase: String, sentido: Sentido): String = withContext(Dispatchers.IO) {
        val conexion = urlPara(frase, sentido).openConnection() as HttpsURLConnection
        try {
            conexion.connectTimeout = 6000
            conexion.readTimeout = 8000
            conexion.setRequestProperty("Accept", "application/json")
            val codigo = conexion.responseCode
            if (codigo == 429) throw CuotaAgotada()
            if (codigo !in 200..299) throw IOException("HTTP $codigo")
            val contenido = conexion.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            leerTraduccion(contenido)
        } finally {
            conexion.disconnect()
        }
    }

    internal fun leerTraduccion(contenido: String): String {
        try {
            val json = JSONObject(contenido)
            val estado = json.optInt("responseStatus")
            if (estado == 429 || json.optBoolean("quotaFinished")) throw CuotaAgotada()
            if (estado != 200) throw IOException("Respuesta del servicio: $estado")
            val texto = json.optJSONObject("responseData")?.opt("translatedText") as? String
            return texto?.trim()?.takeIf { it.isNotEmpty() }
                ?: throw IOException("Respuesta sin traducción")
        } catch (e: JSONException) {
            throw IOException("Respuesta JSON inválida", e)
        }
    }
}
