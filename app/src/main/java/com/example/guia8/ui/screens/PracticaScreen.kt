package com.example.guia8.ui.screens

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.guia8.model.coincideConPalabra
import com.example.guia8.model.vocabulario
import com.example.guia8.ui.utils.LectorPronunciacion
import com.example.guia8.ui.utils.recordarLectorPronunciacion
import com.example.guia8.viewmodel.PracticaViewModel
import com.example.guia8.viewmodel.Traduccion

@Composable
internal fun PracticaScreen(
    onVolver: () -> Unit, viewModel: PracticaViewModel = viewModel(),
    lector: LectorPronunciacion = recordarLectorPronunciacion()
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val palabra = estado.palabra
    val sentido = estado.sentido
    val meta = palabra.texto(sentido.destino)
    val fuente = palabra.texto(sentido.origen)
    var revelada by rememberSaveable(meta) { mutableStateOf(false) }
    var mensaje by rememberSaveable(meta) { mutableStateOf("") }
    var solicitud by rememberSaveable { mutableStateOf<String?>(null) }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { lector.detener() }
    val microfono = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { resultado ->
        if (solicitud == meta) {
            val texto = resultado.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull { it.isNotBlank() }
            mensaje = when {
                resultado.resultCode == Activity.RESULT_CANCELED -> sentido.elegir("Práctica de voz cancelada.", "Ses çalışması iptal edildi.")
                resultado.resultCode != Activity.RESULT_OK || texto == null -> sentido.elegir("No se entendió. ¿Otra vez?", "Anlaşılamadı. Tekrar dener misin?")
                coincideConPalabra(meta, texto, sentido.destino) -> sentido.elegir("¡Coincide! Se escuchó «$texto».", "Harika! «$texto» duyuldu.")
                else -> sentido.elegir("Se escuchó «$texto». Prueba con «$meta».", "«$texto» duyuldu. «$meta» demeyi dene.")
            }
        }
        solicitud = null
    }
    val anunciar = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
    Column(Modifier.fillMaxSize().background(Papel).safeDrawingPadding().verticalScroll(rememberScrollState())
        .padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Cabecera(sentido.elegir("Mis tarjetas", "Kartlarım"), sentido) { lector.detener(); onVolver() }
        SelectorIdioma(sentido) { lector.detener(); viewModel.cambiarSentido(it) }
        Text(sentido.elegir("Tarjeta", "Kart") + " ${estado.indice + 1} / ${vocabulario.size}",
            color = Tinta, fontWeight = FontWeight.Bold)
        LinearProgressIndicator(progress = { (estado.indice + 1f) / vocabulario.size }, modifier = Modifier.fillMaxWidth(), color = Indigo)
        val color = listOf(Miel, Lila, Menta)[estado.indice % 3]
        Column(Modifier.fillMaxWidth().clip(Forma).background(color).clickable(role = Role.Button) { revelada = !revelada }
            .padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(palabra.dibujo, fontSize = 45.sp)
            Crossfade(targetState = revelada, label = "Palabra") { descubierta ->
                Text(if (descubierta) meta else fuente, color = Tinta, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
            }
            Text(if (revelada) fuente else sentido.elegir("Toca para descubrir la palabra", "Kelimeyi görmek için dokun"),
                color = Tinta, style = MaterialTheme.typography.bodyMedium)
        }
        BotonEscuchar(meta, sentido, lector, solicitud == null)
        OutlinedButton(enabled = solicitud == null, modifier = Modifier.fillMaxWidth(), onClick = {
            lector.detener()
            revelada = true
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, sentido.destino.etiqueta)
                putExtra(RecognizerIntent.EXTRA_PROMPT, sentido.elegir("Di «$meta» en turco", "İspanyolca «$meta» de"))
            }
            solicitud = meta
            try {
                microfono.launch(intent)
            } catch (_: ActivityNotFoundException) {
                solicitud = null
                mensaje = sentido.elegir("Este equipo no tiene reconocimiento de voz disponible.", "Bu cihazda ses tanıma kullanılamıyor.")
            } catch (_: SecurityException) {
                solicitud = null
                mensaje = sentido.elegir("El sistema no permitió usar el micrófono.", "Mikrofon kullanılamıyor.")
            }
        }) { Text(sentido.elegir("Pronunciar en turco", "İspanyolca söyle"), color = Indigo) }
        if (mensaje.isNotEmpty()) Text(mensaje, modifier = anunciar, color = Tinta)
        Column(Modifier.fillMaxWidth().clip(Forma).background(Menta).padding(16.dp)) {
            Text(sentido.elegir("En una frase", "Bir cümlede"), fontWeight = FontWeight.Bold, color = Tinta)
            Text(palabra.frase(sentido.origen), color = Tinta)
            when (val traduccion = estado.traduccion) {
                Traduccion.Cargando -> Text(sentido.elegir("Traduciendo…", "Çevriliyor…"), color = Tinta)
                is Traduccion.Lista -> Text("MyMemory: ${traduccion.texto}", modifier = anunciar, color = Tinta)
                else -> {
                    if (traduccion == Traduccion.Error || traduccion == Traduccion.SinCuota)
                        Text(sentido.elegir("No se pudo consultar ahora.", "Şu anda çeviri yapılamıyor."), color = Tinta)
                    TextButton(onClick = viewModel::consultar) {
                        Text(sentido.elegir("Traducir frase al turco", "Cümleyi İspanyolcaya çevir"), color = Indigo)
                    }
                }
            }
        }
        Button(onClick = { lector.detener(); viewModel.siguiente() }, modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Tinta)) {
            Text(sentido.elegir("Siguiente palabra", "Sonraki kelime"))
        }
    }
}
