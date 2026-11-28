package com.example.guia8.model

import java.text.Normalizer
import java.util.Locale

enum class Idioma(val codigo: String, val etiqueta: String) {
    Espanol("es", "es-ES"), Turco("tr", "tr-TR")
}

enum class Sentido(val origen: Idioma, val destino: Idioma) {
    AlTurco(Idioma.Espanol, Idioma.Turco), AlEspanol(Idioma.Turco, Idioma.Espanol);

    fun elegir(espanol: String, turco: String) = if (this == AlTurco) espanol else turco
    val inverso get() = if (this == AlTurco) AlEspanol else AlTurco
}

data class Palabra(
    val espanol: String, val turco: String, val ejemplo: String, val ejemploTurco: String, val dibujo: String
) {
    fun texto(idioma: Idioma) = if (idioma == Idioma.Turco) turco else espanol
    fun frase(idioma: Idioma) = if (idioma == Idioma.Turco) ejemploTurco else ejemplo
}

val vocabulario = listOf(
    Palabra("Hola", "Merhaba", "Hola, ¿cómo estás?", "Merhaba, nasılsın?", "👋"),
    Palabra("Gracias", "Teşekkürler", "Gracias por tu ayuda.", "Yardımın için teşekkürler.", "💝"),
    Palabra("Por favor", "Lütfen", "Un vaso de agua, por favor.", "Bir bardak su, lütfen.", "🙏"),
    Palabra("Agua", "Su", "Quiero beber agua.", "Su içmek istiyorum.", "💧"),
    Palabra("Pan", "Ekmek", "El pan está caliente.", "Ekmek sıcak.", "🥖"),
    Palabra("Gato", "Kedi", "El gato está durmiendo.", "Kedi uyuyor.", "🐈"),
    Palabra("Luna", "Ay", "Veo la luna.", "Ayı görüyorum.", "🌙"),
    Palabra("Libro", "Kitap", "Estoy leyendo un libro.", "Bir kitap okuyorum.", "📚"),
    Palabra("Manzana", "Elma", "La manzana es roja.", "Elma kırmızı.", "🍎"),
    Palabra("Bicicleta", "Bisiklet", "Mi bicicleta es azul.", "Bisikletim mavi.", "🚲"),
    Palabra("Perro", "Köpek", "El perro juega en el parque.", "Köpek parkta oynuyor.", "🐶"),
    Palabra("Sol", "Güneş", "El sol brilla hoy.", "Bugün güneş parlıyor.", "☀️"),
    Palabra("Casa", "Ev", "Mi casa es grande.", "Evim büyük.", "🏠"),
    Palabra("Café", "Kahve", "Quiero un café.", "Bir kahve istiyorum.", "☕"),
    Palabra("Amigo", "Arkadaş", "Tengo un buen amigo.", "İyi bir arkadaşım var.", "🤝"),
    Palabra("Música", "Müzik", "Escucho música todos los días.", "Her gün müzik dinliyorum.", "🎵")
)

private val separadores = Regex("[\\p{P}\\s]+")

private fun normalizar(texto: String, idioma: Idioma) =
    Normalizer.normalize(texto, Normalizer.Form.NFC)
        .lowercase(Locale.forLanguageTag(idioma.etiqueta)).replace(separadores, " ").trim()

fun coincideConPalabra(palabra: String, transcripcion: String, idioma: Idioma = Idioma.Espanol) =
    transcripcion.isNotBlank() && normalizar(palabra, idioma) == normalizar(transcripcion, idioma)

fun traduccionLocal(texto: String, sentido: Sentido): String? {
    for (palabra in vocabulario) {
        if (coincideConPalabra(palabra.texto(sentido.origen), texto, sentido.origen)) return palabra.texto(sentido.destino)
        if (coincideConPalabra(palabra.frase(sentido.origen), texto, sentido.origen)) return palabra.frase(sentido.destino)
    }
    return null
}