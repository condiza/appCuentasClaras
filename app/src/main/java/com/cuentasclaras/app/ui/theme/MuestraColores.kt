package com.cuentasclaras.app.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MuestraColores(modifier: Modifier = Modifier) {
    val colores = CuentasClarasTema.colores
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colores.fondo)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Cuentas Claras", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
        Text("Paleta de colores", color = colores.textoSuave)
        Muestra("Acento", colores.acento)
        Muestra("Texto acento", colores.textoAcento)
        Muestra("Violeta", colores.violeta)
        Muestra("Alerta", colores.alerta)
        Muestra("Hero", colores.hero)
        Muestra("Pista", colores.pista)
        Muestra("Punto apagado", colores.puntoApagado)
    }
}

@Composable
private fun Muestra(nombre: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(color),
        )
        Text(nombre, fontSize = 16.sp)
    }
}

@Preview(name = "Claro", showBackground = true)
@Composable
private fun MuestraClaroPreview() {
    CuentasClarasTheme(oscuro = false) { MuestraColores() }
}

@Preview(name = "Oscuro", showBackground = true)
@Composable
private fun MuestraOscuroPreview() {
    CuentasClarasTheme(oscuro = true) { MuestraColores() }
}