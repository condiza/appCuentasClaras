package com.cuentasclaras.app.ui.inicio

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cuentasclaras.app.R
import com.cuentasclaras.app.data.DatosEjemplo
import com.cuentasclaras.app.domain.GestorMeses
import com.cuentasclaras.app.domain.model.DatosApp
import com.cuentasclaras.app.domain.model.TipoDestino
import com.cuentasclaras.app.ui.components.Aviso
import com.cuentasclaras.app.ui.components.BarraProgreso
import com.cuentasclaras.app.ui.components.BotonIcono
import com.cuentasclaras.app.ui.components.BotonPrincipal
import com.cuentasclaras.app.ui.components.BotonSecundario
import com.cuentasclaras.app.ui.components.Encabezado
import com.cuentasclaras.app.ui.components.FondoGlass
import com.cuentasclaras.app.ui.components.PuntoCheck
import com.cuentasclaras.app.ui.components.TarjetaGlass
import com.cuentasclaras.app.ui.components.TarjetaTip
import com.cuentasclaras.app.ui.components.Tips
import com.cuentasclaras.app.ui.recurso
import com.cuentasclaras.app.ui.textoMesesRestantes
import com.cuentasclaras.app.ui.theme.ColoresGlass
import com.cuentasclaras.app.ui.theme.CuentasClarasTema
import com.cuentasclaras.app.ui.theme.CuentasClarasTheme
import com.cuentasclaras.app.util.Formato
import java.time.YearMonth

/**
 * Pantalla de Inicio: resumen del mes, meta principal, distribución y pagos.
 * Si [mesVisto] es un mes cerrado, se muestra en modo solo lectura.
 */
@Composable
fun InicioScreen(
    datos: DatosApp,
    mesVisto: YearMonth?,
    onAlternarPago: (Long) -> Unit,
    onElegirMes: () -> Unit,
    onCerrarMes: () -> Unit,
    onVolverAlMesAbierto: () -> Unit,
    onVerGastos: () -> Unit,
    onAjustes: () -> Unit,
    onTipVisto: (String) -> Unit,
    modifier: Modifier = Modifier,
    hoy: YearMonth = YearMonth.now(),
) {
    val presupuesto = mesVisto?.let { GestorMeses.presupuestoDe(datos, it) }
        ?: GestorMeses.presupuestoAbierto(datos)
    val estado = presupuesto.aInicioUiState()
    val colores = CuentasClarasTema.colores

    Column(modifier = modifier.fillMaxSize()) {
        Encabezado(
            titulo = estado.mesTitulo,
            subtitulo = if (estado.cerrado) "Mes cerrado" else "Hola de nuevo",
            accionIzquierda = { BotonIcono(R.drawable.ic_ajustes, "Ajustes", onAjustes) },
            accion = { BotonIcono(R.drawable.ic_calendario, "Cambiar de mes", onElegirMes) },
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (estado.cerrado) {
                TarjetaGlass {
                    Text(
                        "Estás viendo un mes cerrado. Sus datos no se pueden cambiar.",
                        color = colores.textoSuave,
                        fontSize = 13.sp,
                    )
                    BotonSecundario(
                        "Volver a ${Formato.tituloMes(datos.mesAbierto)}",
                        onVolverAlMesAbierto,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            } else if (datos.mesAbierto.isBefore(hoy)) {
                Aviso("Ya empezó ${Formato.nombreMes(hoy)}. Cierra ${Formato.nombreMes(datos.mesAbierto)} para empezar el mes nuevo con tus gastos al día.")
                BotonPrincipal(
                    "Cerrar ${Formato.nombreMes(datos.mesAbierto)}",
                    onCerrarMes,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            // Primera vez (app vacía): explica por dónde empezar.
            if (!estado.cerrado && datos.ingreso == 0L) {
                TarjetaGlass {
                    Text("¡Bienvenido a Cuentas Claras!", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                    Text(
                        "1. Pon tu ingreso mensual en Ajustes.\n" +
                            "2. Agrega tus gastos con el botón + de abajo.\n" +
                            "3. Crea una meta de ahorro en la pestaña Metas.",
                        color = colores.textoSuave,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                    )
                    BotonPrincipal("Poner mi ingreso", onAjustes, modifier = Modifier.fillMaxWidth())
                }
            }
            // El tip sale cuando ya hay ingreso, para no amontonarse con la bienvenida.
            if (!estado.cerrado && datos.ingreso > 0L && Tips.INICIO !in datos.ajustes.tipsVistos) {
                TarjetaTip(
                    titulo = "Cómo leer tu mes",
                    puntos = listOf(
                        "La tarjeta grande muestra lo que te queda disponible: tu ingreso menos tus gastos.",
                        "Cuando pagues algo, tócalo en \"Pagos del mes\" para marcarlo y ver cuánto te falta.",
                        "El calendario de arriba te deja ver meses anteriores y cerrar el mes cuando termine.",
                    ),
                    onEntendido = { onTipVisto(Tips.INICIO) },
                )
            }
            TarjetaResumen(estado)
            estado.meta?.let { TarjetaMeta(it) }
            TarjetaDistribucion(estado.destinos)
            TarjetaPagos(estado, onAlternarPago, onVerGastos)
        }
    }
}

@Composable
private fun TarjetaResumen(estado: InicioUiState) {
    val colores = CuentasClarasTema.colores
    val forma = RoundedCornerShape(22.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(forma)
            .background(colores.hero)
            .border(1.dp, colores.heroBorde, forma)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "DISPONIBLE DEL MES",
                    color = colores.heroTexto.copy(alpha = 0.85f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.5.sp,
                )
                Text(
                    Formato.moneda(estado.disponible),
                    color = colores.heroTexto,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                )
            }
            Text(
                "${Formato.porcentaje(estado.fraccionPagada)} pagado",
                color = colores.heroTexto,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(colores.heroChip)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DatoHero("Ingreso", estado.ingreso, Modifier.weight(1f))
            DatoHero("Pagado", estado.pagado, Modifier.weight(1f))
            DatoHero("Pendiente", estado.pendiente, Modifier.weight(1f))
        }
        BarraProgreso(fraccion = estado.fraccionPagada, color = colores.heroTexto, pista = colores.heroPista, alto = 6.dp)
    }
}

@Composable
private fun DatoHero(etiqueta: String, valor: Long, modifier: Modifier = Modifier) {
    val colores = CuentasClarasTema.colores
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(etiqueta, color = colores.heroTexto.copy(alpha = 0.85f), fontSize = 11.sp)
        Text(
            Formato.moneda(valor),
            color = colores.heroTexto,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun TarjetaMeta(meta: MetaUi) {
    val colores = CuentasClarasTema.colores
    val colorMeta = colores.metas[meta.color.coerceIn(0, colores.metas.lastIndex)]
    TarjetaGlass {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colorMeta.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(meta.icono.recurso()), contentDescription = null, tint = colorMeta, modifier = Modifier.size(18.dp))
            }
            Text("Meta: ${meta.nombre}", fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text(
                textoMesesRestantes(meta.mesesRestantes),
                color = colores.textoSuave,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(Formato.moneda(meta.acumulado), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Text("de ${Formato.moneda(meta.objetivo)}", color = colores.textoSuave, fontSize = 12.sp)
        }
        BarraProgreso(fraccion = meta.fraccion, color = colorMeta, pista = colores.pista)
        Text(
            "Faltan ${Formato.moneda(meta.falta)} · aporte de ${Formato.moneda(meta.aporteMensual)} al mes",
            color = colores.textoSuave,
            fontSize = 12.sp,
        )
    }
}

@Composable
private fun TarjetaDistribucion(destinos: List<DestinoUi>) {
    val colores = CuentasClarasTema.colores
    TarjetaGlass {
        Text("Distribución del disponible", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            destinos.filter { it.porcentaje > 0 }.forEach { destino ->
                Box(
                    modifier = Modifier
                        .weight(destino.porcentaje.toFloat())
                        .fillMaxHeight()
                        .background(colorDestino(destino.tipo, colores)),
                )
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            destinos.forEach { destino ->
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(colorDestino(destino.tipo, colores)),
                        )
                        Spacer(Modifier.size(5.dp))
                        Text(
                            "${destino.nombre} ${destino.porcentaje}%",
                            color = colores.textoSuave,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(Formato.moneda(destino.monto), fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
        }
    }
}

fun colorDestino(tipo: TipoDestino, colores: ColoresGlass): Color = when (tipo) {
    TipoDestino.AHORRO -> colores.acento
    TipoDestino.RECREACION -> colores.violeta
    TipoDestino.IMPREVISTOS -> colores.alerta
    TipoDestino.OTRO -> colores.textoSuave
}

@Composable
private fun TarjetaPagos(estado: InicioUiState, onAlternarPago: (Long) -> Unit, onVerGastos: () -> Unit) {
    val colores = CuentasClarasTema.colores
    TarjetaGlass(
        contentPadding = PaddingValues(start = 8.dp, end = 8.dp, top = 12.dp, bottom = 6.dp),
        espacio = 2.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 8.dp, bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Pagos del mes", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(
                "${estado.pagosHechos} de ${estado.pagos.size}",
                color = colores.textoAcento,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
        if (estado.pagos.isEmpty()) {
            Text(
                "No hay gastos en este mes. Agrégalos con el botón + de abajo.",
                color = colores.textoSuave,
                fontSize = 13.sp,
                modifier = Modifier.padding(8.dp),
            )
        }
        estado.pagos.forEach { pago ->
            FilaPago(pago = pago, editable = !estado.cerrado, onAlternar = { onAlternarPago(pago.id) })
        }
        if (!estado.cerrado) {
            BotonSecundario(
                "Administrar gastos",
                onVerGastos,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
            )
        }
    }
}

@Composable
private fun FilaPago(pago: PagoUi, editable: Boolean, onAlternar: () -> Unit) {
    val colores = CuentasClarasTema.colores
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(12.dp))
            .toggleable(value = pago.pagado, enabled = editable, role = Role.Checkbox, onValueChange = { onAlternar() })
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PuntoCheck(marcado = pago.pagado)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(pago.nombre, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(pago.detalle, color = colores.textoSuave, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(Formato.moneda(pago.valor), fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(
                if (pago.pagado) "Pagado" else "Pendiente",
                color = if (pago.pagado) colores.textoAcento else colores.alerta,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

// ---------- Vista previa (se ve en Android Studio sin instalar) ----------

@Preview(name = "Claro", heightDp = 1200)
@Preview(name = "Oscuro", heightDp = 1200, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun InicioPreview() {
    val mes = YearMonth.of(2026, 10)
    val datos = GestorMeses.alternarPago(DatosEjemplo.datosIniciales(mes), 1)
    CuentasClarasTheme {
        FondoGlass {
            InicioScreen(
                datos = datos,
                mesVisto = null,
                onAlternarPago = {},
                onElegirMes = {},
                onCerrarMes = {},
                onVolverAlMesAbierto = {},
                onVerGastos = {},
                onAjustes = {},
                onTipVisto = {},
                hoy = mes,
            )
        }
    }
}
