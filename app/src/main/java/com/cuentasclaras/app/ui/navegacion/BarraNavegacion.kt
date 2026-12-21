package com.cuentasclaras.app.ui.navegacion

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cuentasclaras.app.R
import com.cuentasclaras.app.ui.theme.CuentasClarasTema

/**
 * Barra inferior: Inicio, Gastos, [+], Metas, Préstamos.
 * El "+" cambia según la pestaña (gasto, meta o préstamo nuevo); [etiquetaAgregar]
 * es lo que anuncia el lector de pantalla.
 * Los 26 dp de arriba dejan que el botón sobresalga sin quedar
 * fuera del área que recibe toques.
 */
@Composable
fun BarraNavegacion(
    actual: Seccion,
    onSeleccionar: (Seccion) -> Unit,
    etiquetaAgregar: String,
    onAgregar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colores = CuentasClarasTema.colores
    val formaBoton = RoundedCornerShape(18.dp)

    Box(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .padding(top = 26.dp)
                .fillMaxWidth()
                .background(colores.superficieBarra)
                .drawBehind {
                    drawLine(
                        color = colores.borde,
                        start = Offset(0f, 0f),
                        end = Offset(size.width, 0f),
                        strokeWidth = 1.dp.toPx(),
                    )
                }
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp)
                .selectableGroup(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ItemNavegacion(Seccion.INICIO, actual, onSeleccionar)
            ItemNavegacion(Seccion.GASTOS, actual, onSeleccionar)
            Spacer(Modifier.weight(1f))
            ItemNavegacion(Seccion.METAS, actual, onSeleccionar)
            ItemNavegacion(Seccion.PRESTAMOS, actual, onSeleccionar)
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 4.dp)
                .size(54.dp)
                .shadow(
                    elevation = 10.dp,
                    shape = formaBoton,
                    ambientColor = colores.sombraAcento,
                    spotColor = colores.sombraAcento,
                )
                .clip(formaBoton)
                .background(colores.acento)
                .clickable(onClickLabel = etiquetaAgregar, role = Role.Button, onClick = onAgregar),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_agregar),
                contentDescription = etiquetaAgregar,
                tint = colores.sobreAcento,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@Composable
private fun RowScope.ItemNavegacion(
    seccion: Seccion,
    actual: Seccion,
    onSeleccionar: (Seccion) -> Unit,
) {
    val colores = CuentasClarasTema.colores
    val seleccionado = seccion == actual
    val color = if (seleccionado) colores.textoAcento else colores.textoSuave

    Column(
        modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .selectable(selected = seleccionado, role = Role.Tab, onClick = { onSeleccionar(seccion) })
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically),
    ) {
        Icon(painterResource(seccion.icono), contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
        Text(
            text = seccion.etiqueta,
            color = color,
            fontSize = 11.sp,
            fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
        )
    }
}
