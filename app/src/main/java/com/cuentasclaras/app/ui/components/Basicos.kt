package com.cuentasclaras.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cuentasclaras.app.R
import com.cuentasclaras.app.ui.theme.CuentasClarasTema

/*
 * Piezas pequeñas: chips, puntos de check, logo, estados vacíos, avisos y datos de resumen.
 */

// ---------------------------------------------------------------- Pequeños

/** Etiqueta redondeada de color ("Fijo", "Pagado"...). */
@Composable
fun Chip(texto: String, color: Color, fondo: Color, modifier: Modifier = Modifier) {
    Text(
        text = texto,
        color = color,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        modifier = modifier
            .clip(CircleShape)
            .background(fondo)
            .padding(horizontal = 8.dp, vertical = 2.dp),
    )
}

/** Círculo vacío (pendiente) o relleno con ✓ (hecho). */
@Composable
fun PuntoCheck(marcado: Boolean, modifier: Modifier = Modifier, tamano: Dp = 26.dp) {
    val colores = CuentasClarasTema.colores
    Box(
        modifier = modifier
            .size(tamano)
            .clip(CircleShape)
            .then(
                if (marcado) Modifier.background(colores.acento)
                else Modifier.border(2.dp, colores.puntoApagado, CircleShape),
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (marcado) {
            Icon(
                painterResource(R.drawable.ic_check),
                contentDescription = null,
                tint = colores.sobreAcento,
                modifier = Modifier.size(tamano * 0.55f),
            )
        }
    }
}

/** Logo de Cuentas Claras. */
@Composable
fun LogoApp(modifier: Modifier = Modifier, tamano: Dp = 64.dp) {
    Image(
        painter = painterResource(R.drawable.ic_cc_logo_app),
        contentDescription = "Cuentas Claras",
        modifier = modifier.size(tamano),
    )
}

/** Mensaje cuando una lista está vacía. */
@Composable
fun EstadoVacio(@DrawableRes icono: Int, titulo: String, mensaje: String, modifier: Modifier = Modifier) {
    val colores = CuentasClarasTema.colores
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 28.dp, horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(painterResource(icono), contentDescription = null, tint = colores.textoSuave, modifier = Modifier.size(40.dp))
        Text(titulo, fontSize = 15.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text(mensaje, color = colores.textoSuave, fontSize = 13.sp, textAlign = TextAlign.Center)
    }
}

/** Aviso destacado con ícono (por ejemplo, "tus aportes superan el ahorro"). */
@Composable
fun Aviso(texto: String, modifier: Modifier = Modifier, @DrawableRes icono: Int = R.drawable.ic_alerta) {
    val colores = CuentasClarasTema.colores
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colores.alertaSuave)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(painterResource(icono), contentDescription = null, tint = colores.alerta, modifier = Modifier.size(20.dp))
        Text(texto, fontSize = 13.sp, lineHeight = 18.sp, modifier = Modifier.weight(1f))
    }
}

/** Dato corto de una tarjeta de resumen: etiqueta pequeña arriba y valor en negrita. */
@Composable
fun DatoResumen(etiqueta: String, valor: String, modifier: Modifier = Modifier) {
    val colores = CuentasClarasTema.colores
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(etiqueta, color = colores.textoSuave, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(valor, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Fila "etiqueta ........ valor" (condiciones de un préstamo, resúmenes). */
@Composable
fun FilaValor(etiqueta: String, valor: String, colorValor: Color = Color.Unspecified) {
    val colores = CuentasClarasTema.colores
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(etiqueta, color = colores.textoSuave, fontSize = 13.sp)
        Text(valor, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = colorValor)
    }
}
