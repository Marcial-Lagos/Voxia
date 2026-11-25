package com.example.guia8.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.safeDrawingPadding
import com.example.guia8.model.Sentido
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.guia8.ui.utils.vibrarAcierto
import com.example.guia8.viewmodel.JuegoViewModel
import kotlinx.coroutines.delay

@Composable
fun JuegoScreen(
    sentido: Sentido,
    viewModel: JuegoViewModel,
    onVolverInicio: () -> Unit
) {
    val estado by viewModel.estado.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(
        estado.mostrarFeedback,
        estado.respuestaCorrecta,
        estado.indiceActual
    ) {
        if (estado.mostrarFeedback) {
            if (estado.respuestaCorrecta == true) {
                vibrarAcierto(context)
            }

            delay(900)
            viewModel.avanzarTarjeta()
        }
    }

    if (estado.juegoTerminado) {
        JuegoTerminado(
            sentido = sentido,
            puntaje = estado.puntaje,
            totalTarjetas = viewModel.totalTarjetas,
            mejorPuntaje = estado.mejorPuntaje,
            onReiniciar = viewModel::reiniciarJuego,
            onVolverInicio = onVolverInicio
        )
        return
    }

    val tarjeta = estado.tarjetaActual ?: return

    Column(
        modifier = Modifier
            .fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Doğru mu?",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = sentido.elegir("¿Es verdad?", "Doğru mu, yanlış mı?"),
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (estado.cargandoPreferencias) {
            CircularProgressIndicator()
        } else {
            Text(
                text = sentido.elegir("🏆 Mejor puntaje: ${estado.mejorPuntaje}", "🏆 Rekor: ${estado.mejorPuntaje}"),
                style = MaterialTheme.typography.bodyLarge
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = sentido.elegir("Pregunta ${estado.indiceActual + 1} de ${viewModel.totalTarjetas}", "Soru ${estado.indiceActual + 1} / ${viewModel.totalTarjetas}"),
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            shape = Forma,
            colors = CardDefaults.cardColors(containerColor = Lila, contentColor = Tinta),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = sentido.elegir(tarjeta.traduccionMostrada, tarjeta.palabraTurca),
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "=",
                    fontSize = 28.sp
                )

                Text(
                    text = sentido.elegir(tarjeta.palabraTurca, tarjeta.traduccionMostrada),
                    fontSize = 32.sp,
                    color = Indigo,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        AnimatedVisibility(
            visible = estado.mostrarFeedback,
            enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
            exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Top)
        ) {
            Text(
                text = if (estado.respuestaCorrecta == true) {
                    sentido.elegir("¡Correcto! +1 punto", "Doğru! +1 puan")
                } else {
                    sentido.elegir("Incorrecto. Pierdes una vida", "Bu kez olmadı. Bir can gitti.")
                },
                style = MaterialTheme.typography.titleMedium,
                color = if (estado.respuestaCorrecta == true) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                },
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }

        AnimatedVisibility(
            visible = !estado.mostrarFeedback,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Text(
                text = sentido.elegir("¿La traducción es correcta?", "Çeviri doğru mu?"),
                style = MaterialTheme.typography.titleMedium
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = { viewModel.responder(false) },
                modifier = Modifier.weight(1f),
                enabled = !estado.mostrarFeedback
            ) {
                Text(sentido.elegir("Falso", "Yanlış"))
            }

            Button(
                onClick = { viewModel.responder(true) },
                modifier = Modifier.weight(1f),
                enabled = !estado.mostrarFeedback
            ) {
                Text(sentido.elegir("Verdadero", "Doğru"))
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = sentido.elegir("Vidas: ${"❤️".repeat(estado.vidas)}", "Can: ${"❤️".repeat(estado.vidas)}")
            )

            Text(
                text = sentido.elegir("Puntaje: ${estado.puntaje}", "Puan: ${estado.puntaje}")
            )
        }
    }
}

@Composable
private fun JuegoTerminado(
    sentido: Sentido,
    puntaje: Int,
    totalTarjetas: Int,
    mejorPuntaje: Int,
    onReiniciar: () -> Unit,
    onVolverInicio: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = sentido.elegir("Juego terminado", "Oyun bitti"),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = sentido.elegir("Puntaje: $puntaje / $totalTarjetas", "Puan: $puntaje / $totalTarjetas"),
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = sentido.elegir("🏆 Mejor puntaje: $mejorPuntaje", "🏆 Rekor: $mejorPuntaje"),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onReiniciar,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(sentido.elegir("Jugar nuevamente", "Yeniden oyna"))
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onVolverInicio,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(sentido.elegir("Volver al inicio", "Ana sayfaya dön"))
        }
    }
}
