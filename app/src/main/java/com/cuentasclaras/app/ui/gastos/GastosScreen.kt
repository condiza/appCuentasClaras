package com.cuentasclaras.app.ui.gastos

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cuentasclaras.app.R
import com.cuentasclaras.app.domain.GestorMeses
import com.cuentasclaras.app.domain.model.DatosApp
import com.cuentasclaras.app.domain.model.Gasto
import com.cuentasclaras.app.domain.model.TipoGasto
import com.cuentasclaras.app.ui.components.BotonIcono
import com.cuentasclaras.app.ui.components.Chip
import com.cuentasclaras.app.ui.components.DatoResumen
import com.cuentasclaras.app.ui.components.Encabezado
import com.cuentasclaras.app.ui.components.EstadoVacio
import com.cuentasclaras.app.ui.components.SelectorSegmentado
import com.cuentasclaras.app.ui.components.TarjetaGlass
import com.cuentasclaras.app.ui.components.TarjetaTip
import com.cuentasclaras.app.ui.components.Tips
import com.cuentasclaras.app.ui.detalle
import com.cuentasclaras.app.ui.texto
import com.cuentasclaras.app.ui.theme.ColoresGlass
import com.cuentasclaras.app.ui.theme.CuentasClarasTema
import com.cuentasclaras.app.util.Formato

private val Filtros = listOf<Pair<String, TipoGasto?>>(
    "Todos" to null,
    "Fijos" to TipoGasto.FIJO,
    "Cuotas" to TipoGasto.CUOTAS,
    "Este mes" to TipoGasto.OCASIONAL,
)

/** Lista de los gastos del mes abierto, con filtros y totales por tipo. */
@Composable
fun GastosScreen(
    datos: DatosApp,
    onAjustes: () -> Unit,
    onTipVisto: (String) -> Unit,
    onOpciones: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colores = CuentasClarasTema.colores
    var filtro by rememberSaveable { mutableStateOf(0) }
    val pagados = GestorMeses.presupuestoAbierto(datos).pagados
    val tipo = Filtros[filtro].second
    val visibles = datos.gastos.filter { tipo == null || it.tipo == tipo }

    Column(modifier = modifier.fillMaxSize()) {
        Encabezado(
            titulo = "Gastos",
            subtitulo = "${Formato.tituloMes(datos.mesAbierto)} · ${datos.gastos.size} activos",
            accion = { BotonIcono(R.drawable.ic_ajustes, "Ajustes", onAjustes) },
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (Tips.GASTOS !in datos.ajustes.tipsVistos) {
                TarjetaTip(
                    titulo = "Tres tipos de gasto",
                    puntos = listOf(
                        "Fijo: se repite todos los meses (arriendo, internet, transporte).",
                        "Cuotas: cada vez que cierras el mes se descuenta una cuota, y al pagar la última desaparece solo.",
                        "Solo este mes: un gasto puntual que se borra al cerrar el mes.",
                        "Toca cualquier gasto para marcarlo como pagado, editarlo o eliminarlo. Para agregar uno, usa el botón + de abajo.",
                    ),
                    onEntendido = { onTipVisto(Tips.GASTOS) },
                )
            }
            TarjetaGlass {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DatoResumen("Total del mes", Formato.moneda(datos.gastos.sumOf { it.valor }), Modifier.weight(1f))
                    DatoResumen(
                        "Fijos",
                        Formato.moneda(datos.gastos.filter { it.tipo == TipoGasto.FIJO }.sumOf { it.valor }),
                        Modifier.weight(1f),
                    )
                    DatoResumen(
                        "Cuotas y otros",
                        Formato.moneda(datos.gastos.filter { it.tipo != TipoGasto.FIJO }.sumOf { it.valor }),
                        Modifier.weight(1f),
                    )
                }
            }
            SelectorSegmentado(
                opciones = Filtros.map { it.first },
                seleccionado = filtro,
                onSeleccion = { filtro = it },
            )
            TarjetaGlass(contentPadding = PaddingValues(6.dp), espacio = 0.dp) {
                if (visibles.isEmpty()) {
                    EstadoVacio(
                        icono = R.drawable.ic_gastos,
                        titulo = if (tipo == TipoGasto.OCASIONAL) "Sin gastos extra este mes" else "No hay gastos aquí",
                        mensaje = "Toca el botón + de abajo para agregar uno.",
                    )
                }
                visibles.forEachIndexed { indice, gasto ->
                    FilaGasto(
                        gasto = gasto,
                        pagado = gasto.id in pagados,
                        mostrarDivisor = indice < visibles.lastIndex,
                        onClick = { onOpciones(gasto.id) },
                    )
                }
            }
            Text(
                "Toca un gasto para marcarlo como pagado, editarlo o eliminarlo.",
                color = colores.textoSuave,
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
        }
    }
}

@Composable
private fun FilaGasto(gasto: Gasto, pagado: Boolean, mostrarDivisor: Boolean, onClick: () -> Unit) {
    val colores = CuentasClarasTema.colores
    val (colorTipo, fondoTipo) = coloresTipo(gasto.tipo, colores)
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClickLabel = "Opciones de ${gasto.nombre}", role = Role.Button, onClick = onClick)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(fondoTipo),
                contentAlignment = Alignment.Center,
            ) {
                Text(gasto.nombre.take(1).uppercase(), color = colorTipo, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(gasto.nombre, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Chip(gasto.tipo.texto(), colorTipo, fondoTipo)
                    val extra = gasto.detalle().substringAfter(" · ", "")
                    if (extra.isNotEmpty()) {
                        Text(extra, color = colores.textoSuave, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(Formato.moneda(gasto.valor), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                if (pagado) {
                    Text("Pagado", color = colores.textoAcento, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
            Icon(
                painterResource(R.drawable.ic_mas),
                contentDescription = null,
                tint = colores.textoSuave,
                modifier = Modifier.size(18.dp),
            )
        }
        if (mostrarDivisor) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp)
                    .heightIn(min = 1.dp, max = 1.dp)
                    .background(colores.divisor),
            )
        }
    }
}

fun coloresTipo(tipo: TipoGasto, colores: ColoresGlass): Pair<Color, Color> = when (tipo) {
    TipoGasto.FIJO -> colores.textoAcento to colores.acentoSuave
    TipoGasto.CUOTAS -> colores.violeta to colores.violetaSuave
    TipoGasto.OCASIONAL -> colores.alerta to colores.alertaSuave
}
