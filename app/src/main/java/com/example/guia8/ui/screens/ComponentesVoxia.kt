package com.example.guia8.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.guia8.model.Sentido
import com.example.guia8.ui.utils.EstadoLector
import com.example.guia8.ui.utils.LectorPronunciacion

internal val Tinta = Color(0xFF222746)
internal val Papel = Color(0xFFFFF9EC)
internal val Indigo = Color(0xFF494393)
internal val Menta = Color(0xFFC9EEDF)
internal val Lila = Color(0xFFE3DCFF)
internal val Miel = Color(0xFFFFD87E)
internal val Forma = RoundedCornerShape(22.dp)

@Composable
internal fun Cabecera(texto: String, sentido: Sentido, volver: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = volver) { Text(sentido.elegir("‹  Inicio", "‹  Ana sayfa"), color = Indigo) }
        Spacer(Modifier.weight(1f))
        Text(texto, color = Tinta, fontWeight = FontWeight.Bold)
    }
}

@Composable
internal fun SelectorIdioma(sentido: Sentido, cambiar: (Sentido) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(sentido.elegir("Quiero aprender", "Öğrenmek istediğim dil"), color = Tinta, fontWeight = FontWeight.Bold)
        Row(Modifier.fillMaxWidth().clip(Forma).background(Color.White).border(1.dp, Color(0xFFD3D0E0), Forma)
            .selectableGroup().padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            for (opcion in Sentido.entries) {
                val activo = opcion == sentido
                val forma = RoundedCornerShape(18.dp)
                Box(Modifier.weight(1f).clip(forma).background(if (activo) Tinta else Color.White)
                    .selectable(selected = activo, role = Role.RadioButton, onClick = { if (!activo) cambiar(opcion) })
                    .heightIn(min = 48.dp).padding(6.dp), contentAlignment = Alignment.Center) {
                    Text(if (opcion == Sentido.AlTurco) "Türkçe · Turco" else "Español · İspanyolca",
                        color = if (activo) Color.White else Tinta, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
internal fun BotonEscuchar(texto: String, sentido: Sentido, lector: LectorPronunciacion, habilitado: Boolean = true) {
    val estado = lector.estado
    Button(onClick = { lector.leer(texto, sentido.destino) },
        enabled = habilitado && estado != EstadoLector.Preparando && estado != EstadoLector.SinMotor,
        colors = ButtonDefaults.buttonColors(containerColor = Indigo), modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
        Text(sentido.elegir("Escuchar en turco", "İspanyolca dinle"), fontWeight = FontWeight.Bold)
    }
    val aviso = when (estado) {
        EstadoLector.SinMotor -> sentido.elegir("Activa un motor de voz en Android para escuchar.", "Dinlemek için Android ses motorunu aç.")
        EstadoLector.SinIdioma -> sentido.elegir("Instala la voz turca en los ajustes de voz de Android.", "Android ses ayarlarından İspanyolca sesi yükle.")
        EstadoLector.FalloDeLectura -> sentido.elegir("No se pudo reproducir. Toca el botón para reintentar.", "Ses çalınamadı. Yeniden dene.")
        else -> null
    }
    if (aviso != null) Text(aviso, color = Tinta)
}
