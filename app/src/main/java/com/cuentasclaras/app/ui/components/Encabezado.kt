package com.cuentasclaras.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cuentasclaras.app.R
import com.cuentasclaras.app.ui.theme.CuentasClarasTema

/*
 * Encabezado de cada pantalla: título, subtítulo y botones a los lados.
 */

// ---------------------------------------------------------------- Encabezado

/**
 * Título de pantalla. En las pestañas el subtítulo va arriba ("Hola de nuevo");
 * en formularios (con botón de volver) va debajo del título.
 */
@Composable
fun Encabezado(
    titulo: String,
    modifier: Modifier = Modifier,
    subtitulo: String? = null,
    onAtras: (() -> Unit)? = null,
    accion: (@Composable () -> Unit)? = null,
    /** Botón a la izquierda del título (solo si no hay "volver"), ej. el engranaje en Inicio. */
    accionIzquierda: (@Composable () -> Unit)? = null,
) {
    val colores = CuentasClarasTema.colores
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (onAtras != null) BotonIcono(R.drawable.ic_atras, "Volver", onAtras) else accionIzquierda?.invoke()
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            if (subtitulo != null && onAtras == null) {
                Text(subtitulo, color = colores.textoSuave, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
            Text(
                text = titulo,
                fontSize = if (onAtras == null) 24.sp else 22.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.semantics { heading() },
            )
            if (subtitulo != null && onAtras != null) {
                Text(subtitulo, color = colores.textoSuave, fontSize = 13.sp)
            }
        }
        accion?.invoke()
    }
}
