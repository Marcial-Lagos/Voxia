package com.example.guia8.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.guia8.R
import com.example.guia8.model.Sentido

@Composable
fun HomeScreen(
    sentido: Sentido, cambiarSentido: (Sentido) -> Unit, onTraducirClick: () -> Unit,
    onPracticaClick: () -> Unit, onJugarClick: () -> Unit, onRegistroClick: () -> Unit,
    onPerfilClick: () -> Unit, mejorPuntaje: Int, cargandoRecord: Boolean, perfilActivoNombre: String?
) {
    Column(Modifier.fillMaxSize().background(Papel).safeDrawingPadding().verticalScroll(rememberScrollState())
        .padding(horizontal = 18.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text("Voxia", color = Tinta, fontSize = 31.sp, fontWeight = FontWeight.Black, letterSpacing = (-1).sp)
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onPerfilClick) { Text(perfilActivoNombre ?: sentido.elegir("Mi perfil", "Profilim"), color = Indigo) }
        }
        Column(Modifier.fillMaxWidth().clip(Forma).background(Tinta)) {
            Image(painterResource(R.drawable.viaje_voxia), contentDescription = null, contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().aspectRatio(2.65f))
            Text(sentido.elegir("¡Hola, explorador!", "Merhaba, kâşif!"), color = Color.White,
                fontSize = 23.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp))
        }
        SelectorIdioma(sentido, cambiarSentido)
        RutaAprendizaje("💬", sentido.elegir("Traducir una frase", "Bir cümle çevir"),
            sentido.elegir("Escribe y escucha cómo se dice.", "Yaz, çevir ve sesli dinle."), Menta, onTraducirClick)
        RutaAprendizaje("🃏", sentido.elegir("Practicar vocabulario", "Kelimelerle çalış"),
            sentido.elegir("Voltea la tarjeta y prueba tu voz.", "Kartı çevir ve kelimeyi söyle."), Lila, onPracticaClick)
        RutaAprendizaje("🏆", "Doğru mu?", sentido.elegir("¿Verdadero o falso? Récord: ", "Doğru mu, yanlış mı? Rekor: ") +
            (if (cargandoRecord) "…" else mejorPuntaje.toString()), Miel,
            onJugarClick)
        if (perfilActivoNombre == null) {
            Text(sentido.elegir("Elige un perfil para guardar el puntaje del juego.", "Oyun puanını kaydetmek için bir profil seç."),
                color = Tinta, style = MaterialTheme.typography.bodySmall)
        }
        OutlinedButton(onClick = onRegistroClick, modifier = Modifier.fillMaxWidth()) {
            Text(sentido.elegir("Registrarse", "Kaydol"), color = Indigo)
        }
    }
}

@Composable
private fun RutaAprendizaje(simbolo: String, titulo: String, detalle: String, color: Color, abrir: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(Forma).background(color).clickable(role = Role.Button, onClick = abrir)
        .padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(44.dp).background(Color.White.copy(alpha = .72f), RoundedCornerShape(15.dp)), contentAlignment = Alignment.Center) {
            Text(simbolo, fontSize = 23.sp)
        }
        Column(Modifier.weight(1f)) {
            Text(titulo, color = Tinta, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            Text(detalle, color = Tinta, style = MaterialTheme.typography.bodySmall)
        }
        Text("›", color = Tinta, fontSize = 25.sp)
    }
}
