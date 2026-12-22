package com.cuentasclaras.app.ui.prestamos

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cuentasclaras.app.R
import com.cuentasclaras.app.domain.CalculadoraPrestamos
import com.cuentasclaras.app.domain.model.DatosApp
import com.cuentasclaras.app.domain.model.Prestamo
import com.cuentasclaras.app.ui.components.BarraProgreso
import com.cuentasclaras.app.ui.components.BotonIcono
import com.cuentasclaras.app.ui.components.BotonSecundario
import com.cuentasclaras.app.ui.components.Chip
import com.cuentasclaras.app.ui.components.DatoResumen
import com.cuentasclaras.app.ui.components.Encabezado
import com.cuentasclaras.app.ui.components.EstadoVacio
import com.cuentasclaras.app.ui.components.SelectorSegmentado
import com.cuentasclaras.app.ui.components.TarjetaGlass
import com.cuentasclaras.app.ui.components.TarjetaTip
import com.cuentasclaras.app.ui.components.Tips
import com.cuentasclaras.app.ui.theme.CuentasClarasTema
import com.cuentasclaras.app.util.Formato

/**
 * Lista de préstamos que hiciste: cuánto te deben, lo que ya te pagaron y
 * un botón rápido para registrar un abono. Es solo un registro: no cambia
 * las cuentas del mes.
 */
@Composable
fun PrestamosScreen(
    datos: DatosApp,
    onAjustes: () -> Unit,
    onTipVisto: (String) -> Unit,
    onAbrir: (Long) -> Unit,
    onAbonar: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colores = CuentasClarasTema.colores
    val calc = CalculadoraPrestamos
    var filtro by rememberSaveable { mutableStateOf(0) }
    val activos = datos.prestamos.filterNot { calc.estaPagado(it) }
    val pagados = datos.prestamos.filter { calc.estaPagado(it) }
    val visibles = (if (filtro == 0) activos else pagados).sortedByDescending { it.fecha }

    Column(modifier = modifier.fillMaxSize()) {
        Encabezado(
            titulo = "Préstamos",
            subtitulo = if (activos.size == 1) "1 préstamo por cobrar" else "${activos.size} préstamos por cobrar",
            accion = { BotonIcono(R.drawable.ic_ajustes, "Ajustes", onAjustes) },
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (Tips.PRESTAMOS !in datos.ajustes.tipsVistos) {
                TarjetaTip(
                    titulo = "Lleva la cuenta de lo que te deben",
                    puntos = listOf(
                        "Registra cada préstamo con el botón + de abajo: a quién, cuánto, y si quieres, interés y cuotas.",
                        "El interés se cobra una sola vez: si prestas 100.000 al 10 %, te deben devolver 110.000.",
                        "Cada vez que te paguen, toca \"Abonar\": el saldo baja y ves cuántas cuotas van.",
                        "Cuando te pagan todo, el préstamo pasa a \"Pagados\". Nada de esto cambia tus cuentas del mes.",
                    ),
                    onEntendido = { onTipVisto(Tips.PRESTAMOS) },
                )
            }
            TarjetaGlass {
                Text("Te deben", color = colores.textoSuave, fontSize = 13.sp)
                Text(Formato.moneda(calc.porCobrar(datos.prestamos)), fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DatoResumen("Prestado (activos)", Formato.moneda(calc.prestadoActivo(datos.prestamos)), Modifier.weight(1f))
                    DatoResumen("Ya te pagaron", Formato.moneda(calc.cobrado(datos.prestamos)), Modifier.weight(1f))
                }
                Text(
                    "Solo es un registro: no cambia tu disponible ni tu ahorro del mes.",
                    color = colores.textoSuave,
                    fontSize = 12.sp,
                )
            }

            SelectorSegmentado(
                opciones = listOf("Por cobrar (${activos.size})", "Pagados (${pagados.size})"),
                seleccionado = filtro,
                onSeleccion = { filtro = it },
            )

            if (visibles.isEmpty()) {
                TarjetaGlass {
                    EstadoVacio(
                        icono = R.drawable.ic_prestamos,
                        titulo = if (filtro == 0) "Nadie te debe" else "Aún no hay préstamos pagados",
                        mensaje = if (filtro == 0) "Toca el botón + de abajo para registrar un préstamo." else "Aquí aparecen cuando te terminan de pagar.",
                    )
                }
            }

            visibles.forEach { prestamo ->
                TarjetaPrestamo(
                    prestamo = prestamo,
                    onAbrir = { onAbrir(prestamo.id) },
                    onAbonar = { onAbonar(prestamo.id) },
                )
            }
        }
    }
}

@Composable
private fun TarjetaPrestamo(prestamo: Prestamo, onAbrir: () -> Unit, onAbonar: () -> Unit) {
    val colores = CuentasClarasTema.colores
    val calc = CalculadoraPrestamos
    val pagado = calc.estaPagado(prestamo)
    val color = if (pagado) colores.textoAcento else colores.violeta

    TarjetaGlass(espacio = 10.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClickLabel = "Ver préstamo de ${prestamo.nombre}", role = Role.Button, onClick = onAbrir),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (pagado) colores.acentoSuave else colores.violetaSuave),
                contentAlignment = Alignment.Center,
            ) {
                Text(prestamo.nombre.take(1).uppercase(), color = color, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(prestamo.nombre, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(textoCondiciones(prestamo), color = colores.textoSuave, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                if (pagado) {
                    Chip("Pagado", colores.textoAcento, colores.acentoSuave)
                } else {
                    Text(Formato.moneda(calc.saldo(prestamo)), fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                    Text("por cobrar", color = colores.textoSuave, fontSize = 11.sp)
                }
            }
        }
        BarraProgreso(fraccion = calc.fraccionPagada(prestamo), color = color, pista = colores.pista)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "${Formato.moneda(calc.abonado(prestamo))} de ${Formato.moneda(calc.totalADevolver(prestamo))}" +
                    (calc.cuotasCubiertas(prestamo)?.let { " · $it de ${prestamo.cuotas} cuotas" } ?: ""),
                color = colores.textoSuave,
                fontSize = 12.sp,
                modifier = Modifier.weight(1f),
            )
            if (!pagado) {
                BotonSecundario("Abonar", onAbonar, icono = R.drawable.ic_agregar)
            }
        }
    }
}

/** "Prestado $100.000 · 10 % · 3 cuotas de $36.667" */
fun textoCondiciones(p: Prestamo): String = buildList {
    add("Prestado ${Formato.moneda(p.monto)}")
    if (p.interes > 0) add("${Formato.parte(p.interes)} de interés")
    CalculadoraPrestamos.valorCuota(p)?.let { add("${p.cuotas} cuotas de ${Formato.moneda(it)}") }
}.joinToString(" · ")
