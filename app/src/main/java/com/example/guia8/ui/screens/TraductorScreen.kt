package com.example.guia8.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.guia8.model.Sentido
import com.example.guia8.ui.utils.LectorPronunciacion
import com.example.guia8.ui.utils.recordarLectorPronunciacion
import com.example.guia8.viewmodel.TraductorViewModel
import com.example.guia8.viewmodel.Traduccion

@Composable
internal fun TraductorScreen(
    sentido: Sentido,
    cambiar: (Sentido) -> Unit,
    volver: () -> Unit,
    modelo: TraductorViewModel = viewModel(),
    lector: LectorPronunciacion = recordarLectorPronunciacion()
) {
    val estado by modelo.estado.collectAsStateWithLifecycle()
    val foco = LocalFocusManager.current
    val portapapeles = LocalClipboardManager.current
    var copiado by remember(estado.respuesta) { mutableStateOf(false) }

    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { lector.detener() }

    Column(
        Modifier
            .fillMaxSize()
            .background(Papel)
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Cabecera(sentido.elegir("Traductor", "Çevirmen"), sentido) {
            lector.detener()
            volver()
        }
        Text(
            sentido.elegir("¿Qué quieres decir?", "Ne söylemek istersin?"),
            color = Tinta,
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold
        )
        SelectorIdioma(sentido) {
            lector.detener()
            modelo.invertir()
            cambiar(it)
        }
        Column(
            Modifier
                .fillMaxWidth()
                .clip(Forma)
                .background(Menta)
                .padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = estado.entrada,
                onValueChange = {
                    lector.detener()
                    modelo.editar(it)
                },
                label = { Text(sentido.elegir("Escribe en español", "Türkçe yaz")) },
                placeholder = { Text(sentido.elegir("Ejemplo: Hola", "Örnek: Merhaba")) },
                minLines = 2,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth(),
                isError = estado.demasiadoLargo,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Tinta,
                    unfocusedTextColor = Tinta,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedLabelColor = Indigo,
                    unfocusedLabelColor = Tinta,
                    unfocusedPlaceholderColor = Tinta
                )
            )
            if (estado.demasiadoLargo) {
                Text(
                    sentido.elegir("Prueba una frase más corta.", "Daha kısa bir cümle dene."),
                    color = Tinta
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Hola" to "Merhaba", "Gato" to "Kedi", "Agua" to "Su").forEach { (es, tr) ->
                    val palabra = sentido.elegir(es, tr)
                    SuggestionChip(
                        onClick = {
                            lector.detener()
                            modelo.editar(palabra)
                        },
                        label = { Text(palabra, color = Tinta) }
                    )
                }
            }
            Text(
                sentido.elegir(
                    "Las frases fuera del vocabulario se envían a MyMemory al traducir.",
                    "Sözlükte olmayan cümleler, Çevir'e dokununca MyMemory'ye gönderilir."
                ),
                color = Tinta,
                style = MaterialTheme.typography.bodySmall
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    enabled = estado.puedeTraducir,
                    onClick = {
                        foco.clearFocus()
                        lector.detener()
                        modelo.consultar(sentido)
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Tinta,
                        contentColor = Color.White
                    )
                ) {
                    Text(sentido.elegir("Traducir", "Çevir"))
                }
                if (estado.entrada.isNotBlank()) {
                    OutlinedButton(
                        onClick = {
                            foco.clearFocus()
                            lector.detener()
                            modelo.editar("")
                        }
                    ) {
                        Text(sentido.elegir("Limpiar", "Temizle"), color = Tinta)
                    }
                }
            }
        }
        when (val r = estado.respuesta) {
            is Traduccion.Lista -> Column(
                Modifier
                    .fillMaxWidth()
                    .clip(Forma)
                    .background(Lila)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    sentido.elegir("En turco", "İspanyolcası"),
                    color = Tinta,
                    fontWeight = FontWeight.Bold
                )
                Text(r.texto, fontSize = 25.sp, color = Tinta, lineHeight = 32.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BotonEscuchar(r.texto, sentido, lector)
                    OutlinedButton(onClick = {
                        portapapeles.setText(AnnotatedString(r.texto))
                        copiado = true
                    }) {
                        Text(
                            if (copiado) sentido.elegir("Copiado", "Kopyalandı")
                            else sentido.elegir("Copiar", "Kopyala"),
                            color = Tinta
                        )
                    }
                }
            }
            Traduccion.Cargando -> Text(
                sentido.elegir("Traduciendo...", "Çevriliyor..."),
                color = Tinta
            )
            Traduccion.Error -> Text(
                sentido.elegir(
                    "Revisa tu conexión y vuelve a tocar Traducir.",
                    "Bağlantını kontrol edip tekrar Çevir'e dokun."
                ),
                color = Tinta
            )
            Traduccion.SinCuota -> Text(
                sentido.elegir(
                    "El traductor en línea alcanzó su límite. Prueba con las tarjetas.",
                    "Çevrimiçi sınır doldu. Kartları deneyebilirsin."
                ),
                color = Tinta
            )
            Traduccion.Pendiente -> Unit
        }
    }
}