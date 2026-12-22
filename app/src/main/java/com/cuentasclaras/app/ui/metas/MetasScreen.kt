package com.cuentasclaras.app.ui.metas

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cuentasclaras.app.R
import com.cuentasclaras.app.domain.CalculadoraPresupuesto
import com.cuentasclaras.app.domain.GestorMeses
import com.cuentasclaras.app.domain.model.DatosApp
import com.cuentasclaras.app.domain.model.MetaAhorro
import com.cuentasclaras.app.domain.model.TipoDestino
import com.cuentasclaras.app.ui.components.Aviso
import com.cuentasclaras.app.ui.components.BotonIcono
import com.cuentasclaras.app.ui.components.BotonSecundario
import com.cuentasclaras.app.ui.components.DatoResumen
import com.cuentasclaras.app.ui.components.Encabezado
import com.cuentasclaras.app.ui.components.EstadoVacio
import com.cuentasclaras.app.ui.components.PuntoCheck
import com.cuentasclaras.app.ui.components.TarjetaGlass
import com.cuentasclaras.app.ui.components.TarjetaTip
import com.cuentasclaras.app.ui.components.Tips
import com.cuentasclaras.app.ui.recurso
import com.cuentasclaras.app.ui.textoMesesRestantes
import com.cuentasclaras.app.ui.theme.CuentasClarasTema
import com.cuentasclaras.app.util.Formato

/**
 * Metas de ahorro: progreso de cada una y el aporte de este mes.
 * El aporte es la parte del ahorro que le toca a cada meta (con una sola meta,
 * todo el ahorro). Marcar el aporte suma el dinero a la meta (y se puede desmarcar).
 */
@Composable
fun MetasScreen(
    datos: DatosApp,
    onAlternarAporte: (Long) -> Unit,
    onAjustes: () -> Unit,
    onTipVisto: (String) -> Unit,
    onEditar: (Long) -> Unit,
    onRepartir: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colores = CuentasClarasTema.colores
    val presupuesto = GestorMeses.presupuestoAbierto(datos)
    val ahorro = CalculadoraPresupuesto.montoAhorro(presupuesto)
    val planeado = CalculadoraPresupuesto.aportesPlaneados(presupuesto)
    val activas = CalculadoraPresupuesto.metasActivas(presupuesto).size
    val sinAsignar = CalculadoraPresupuesto.parteSinAsignar(presupuesto)
    val mesesCerrados = datos.meses.filter { it.cerrado }

    Column(modifier = modifier.fillMaxSize()) {
        Encabezado(
            titulo = "Metas de ahorro",
            subtitulo = if (activas == 1) "1 meta activa" else "$activas metas activas",
            accion = { BotonIcono(R.drawable.ic_ajustes, "Ajustes", onAjustes) },
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (Tips.METAS !in datos.ajustes.tipsVistos) {
                val porcentajeAhorro = datos.distribucion.filter { it.tipo == TipoDestino.AHORRO }.sumOf { it.porcentaje }
                TarjetaTip(
                    titulo = "Cómo funciona tu ahorro",
                    puntos = listOf(
                        "Cada mes, el $porcentajeAhorro % de lo que te queda disponible es tu ahorro (puedes cambiarlo en Ajustes).",
                        "Con una sola meta, todo ese ahorro va a ella. Con varias, usa \"Repartir ahorro entre metas\" para decidir cuánto va a cada una.",
                        "Cuando guardes la plata de verdad, toca \"Marcar aporte\" en la meta y se suma a lo ahorrado.",
                        "Para crear una meta, usa el botón + de abajo.",
                    ),
                    onEntendido = { onTipVisto(Tips.METAS) },
                )
            }
            TarjetaGlass {
                Text("Ahorro de ${Formato.nombreMes(datos.mesAbierto)}", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DatoResumen("Para ahorrar", Formato.moneda(ahorro), Modifier.weight(1f))
                    DatoResumen("En metas", Formato.moneda(planeado), Modifier.weight(1f))
                    DatoResumen("Libre", Formato.moneda(ahorro - planeado), Modifier.weight(1f))
                }
                if (activas >= 2) {
                    if (sinAsignar > 0) {
                        Aviso("${Formato.parte(sinAsignar)} del ahorro no está asignado a ninguna meta y queda libre.")
                    }
                    BotonSecundario("Repartir ahorro entre metas", onRepartir, modifier = Modifier.fillMaxWidth())
                } else if (activas == 1) {
                    Text(
                        "Tienes una sola meta activa, así que recibe todo el ahorro del mes.",
                        color = colores.textoSuave,
                        fontSize = 12.sp,
                    )
                }
            }

            if (presupuesto.metas.isEmpty()) {
                TarjetaGlass {
                    EstadoVacio(
                        icono = R.drawable.ic_metas,
                        titulo = "Aún no tienes metas",
                        mensaje = "Toca el botón + de abajo para crear una; el ahorro del mes irá a ella.",
                    )
                }
            }

            presupuesto.metas.forEach { meta ->
                val aportesHechos = mesesCerrados.count { meta.id in it.aportes } + if (meta.id in presupuesto.aportes) 1 else 0
                TarjetaMeta(
                    meta = meta,
                    aporteMes = CalculadoraPresupuesto.aporteDelMes(presupuesto, meta),
                    parte = CalculadoraPresupuesto.parteDeMeta(presupuesto, meta),
                    mesesRestantes = CalculadoraPresupuesto.mesesRestantes(presupuesto, meta),
                    aporteMarcado = meta.id in presupuesto.aportes,
                    aportesHechos = aportesHechos,
                    nombreMes = Formato.nombreMes(datos.mesAbierto),
                    onAlternarAporte = { onAlternarAporte(meta.id) },
                    onEditar = { onEditar(meta.id) },
                )
            }
        }
    }
}

@Composable
private fun TarjetaMeta(
    meta: MetaAhorro,
    aporteMes: Long,
    parte: Int,
    mesesRestantes: Int?,
    aporteMarcado: Boolean,
    aportesHechos: Int,
    nombreMes: String,
    onAlternarAporte: () -> Unit,
    onEditar: () -> Unit,
) {
    val colores = CuentasClarasTema.colores
    val color = colores.metas[meta.color.coerceIn(0, colores.metas.lastIndex)]
    val fraccion = CalculadoraPresupuesto.fraccionMeta(meta)
    val cumplida = CalculadoraPresupuesto.metaCumplida(meta)

    TarjetaGlass(espacio = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Anillo(fraccion = fraccion, color = color, pista = colores.pista, tamano = 104.dp)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(painterResource(meta.icono.recurso()), contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
                    Text(
                        meta.nombre,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                }
                Text(Formato.moneda(meta.acumulado), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                Text("de ${Formato.moneda(meta.montoObjetivo)}", color = colores.textoSuave, fontSize = 12.sp)
            }
            BotonIcono(R.drawable.ic_editar, "Editar meta ${meta.nombre}", onEditar)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DatoResumen("Falta", Formato.moneda(CalculadoraPresupuesto.faltaMeta(meta)), Modifier.weight(1f))
            DatoResumen("Aporte (${Formato.parte(parte)})", Formato.moneda(aporteMes), Modifier.weight(1f))
            DatoResumen("Plazo", textoMesesRestantes(mesesRestantes), Modifier.weight(1f))
        }
        if (!cumplida || aporteMarcado) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (aporteMarcado) colores.acentoSuave else colores.campo)
                    .toggleable(
                        value = aporteMarcado,
                        enabled = aporteMarcado || aporteMes > 0L,
                        role = Role.Checkbox,
                        onValueChange = { onAlternarAporte() },
                    )
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PuntoCheck(marcado = aporteMarcado)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        if (aporteMarcado) "Aporte de $nombreMes hecho" else "Marcar aporte de $nombreMes",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        if (aporteMes > 0L || aporteMarcado) "${Formato.moneda(aporteMes)} · llevas $aportesHechos aportes en la app"
                        else "Sin aporte este mes (no tiene parte del ahorro)",
                        color = colores.textoSuave,
                        fontSize = 12.sp,
                    )
                }
            }
        } else {
            Text("¡Meta cumplida!", color = colores.textoAcento, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}

/** Anillo de progreso con el porcentaje en el centro. */
@Composable
fun Anillo(fraccion: Float, color: Color, pista: Color, tamano: Dp, grosor: Dp = 11.dp) {
    val porcentaje = Formato.porcentaje(fraccion)
    Box(
        modifier = Modifier
            .size(tamano)
            .semantics { contentDescription = "Progreso $porcentaje" },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(tamano)) {
            val trazo = grosor.toPx()
            val mitad = trazo / 2
            val area = Size(size.width - trazo, size.height - trazo)
            drawArc(pista, 0f, 360f, false, topLeft = Offset(mitad, mitad), size = area, style = Stroke(trazo))
            drawArc(
                color,
                -90f,
                360f * fraccion.coerceIn(0f, 1f),
                false,
                topLeft = Offset(mitad, mitad),
                size = area,
                style = Stroke(trazo, cap = StrokeCap.Round),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(porcentaje, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}
