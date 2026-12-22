package com.cuentasclaras.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cuentasclaras.app.R
import com.cuentasclaras.app.ui.theme.CuentasClarasTema

/*
 * Botones de la app: principal, secundario, de ícono y filas de acción.
 */

// ---------------------------------------------------------------- Botones

@Composable
fun BotonIcono(
    @DrawableRes icono: Int,
    descripcion: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colores = CuentasClarasTema.colores
    val forma = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(forma)
            .background(colores.superficie)
            .border(1.dp, colores.borde, forma)
            .clickable(onClickLabel = descripcion, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(icono), contentDescription = descripcion, modifier = Modifier.size(20.dp))
    }
}

/** Botón principal (relleno con el color de acento, o rojo si [peligro]). */
@Composable
fun BotonPrincipal(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true,
    peligro: Boolean = false,
    @DrawableRes icono: Int? = null,
) {
    val colores = CuentasClarasTema.colores
    val fondo = if (peligro) colores.peligro else colores.acento
    val colorTexto = if (peligro) colores.sobrePeligro else colores.sobreAcento
    val forma = RoundedCornerShape(14.dp)
    Row(
        modifier = modifier
            .heightIn(min = 50.dp)
            .clip(forma)
            .background(if (habilitado) fondo else fondo.copy(alpha = 0.35f))
            .clickable(enabled = habilitado, role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icono != null) {
            Icon(painterResource(icono), contentDescription = null, tint = colorTexto, modifier = Modifier.size(18.dp))
        }
        Text(texto, color = colorTexto, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
    }
}

/** Botón secundario (fondo de vidrio con borde). */
@Composable
fun BotonSecundario(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true,
    @DrawableRes icono: Int? = null,
) {
    val colores = CuentasClarasTema.colores
    val forma = RoundedCornerShape(14.dp)
    Row(
        modifier = modifier
            .heightIn(min = 50.dp)
            .clip(forma)
            .background(colores.campo)
            .border(1.dp, colores.bordeCampo, forma)
            .clickable(enabled = habilitado, role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icono != null) {
            Icon(painterResource(icono), contentDescription = null, modifier = Modifier.size(18.dp))
        }
        Text(
            texto,
            color = if (habilitado) colores.texto else colores.textoSuave,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
    }
}

/** Fila con ícono que hace una acción (en hojas de opciones y en Ajustes). */
@Composable
fun FilaAccion(
    @DrawableRes icono: Int,
    titulo: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    detalle: String? = null,
    color: Color = Color.Unspecified,
    mostrarFlecha: Boolean = false,
) {
    val colores = CuentasClarasTema.colores
    val colorTexto = if (color == Color.Unspecified) colores.texto else color
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(painterResource(icono), contentDescription = null, tint = colorTexto, modifier = Modifier.size(20.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(titulo, color = colorTexto, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            if (detalle != null) Text(detalle, color = colores.textoSuave, fontSize = 12.sp)
        }
        if (mostrarFlecha) {
            Icon(
                painterResource(R.drawable.ic_chevron_der),
                contentDescription = null,
                tint = colores.textoSuave,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}
