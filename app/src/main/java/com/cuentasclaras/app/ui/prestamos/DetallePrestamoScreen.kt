package com.cuentasclaras.app.ui.prestamos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cuentasclaras.app.R
import com.cuentasclaras.app.domain.CalculadoraPrestamos
import com.cuentasclaras.app.domain.model.DatosApp
import com.cuentasclaras.app.ui.components.BarraProgreso
import com.cuentasclaras.app.ui.components.BotonIcono
import com.cuentasclaras.app.ui.components.BotonPrincipal
import com.cuentasclaras.app.ui.components.Chip
import com.cuentasclaras.app.ui.components.Encabezado
import com.cuentasclaras.app.ui.components.EstadoVacio
import com.cuentasclaras.app.ui.components.FilaValor
import com.cuentasclaras.app.ui.components.TarjetaGlass
import com.cuentasclaras.app.ui.theme.CuentasClarasTema
import com.cuentasclaras.app.util.Formato

/** Detalle de un préstamo: condiciones, lo que falta y el historial de abonos. */
@Composable
fun DetallePrestamoScreen(
    datos: DatosApp,
    prestamoId: Long,
    onEditar: () -> Unit,
    onAbonar: () -> Unit,
    onEliminarAbono: (Long) -> Unit,
    onAtras: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val prestamo = datos.prestamos.firstOrNull { it.id == prestamoId }
    if (prestamo == null) {
        // Se eliminó mientras estaba abierto: vuelve a la lista.
        LaunchedEffect(prestamoId) { onAtras() }
        return
    }
    val colores = CuentasClarasTema.colores
    val calc = CalculadoraPrestamos
    val pagado = calc.estaPagado(prestamo)
    val color = if (pagado) colores.textoAcento else colores.violeta

    Column(modifier = modifier.fillMaxSize()) {
        Encabezado(
            titulo = prestamo.nombre,
            subtitulo = "Prestado el ${Formato.fecha(prestamo.fecha)}",
            onAtras = onAtras,
            accion = { BotonIcono(R.drawable.ic_editar, "Editar préstamo", onEditar) },
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TarjetaGlass {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (pagado) "Te pagó todo" else "Te falta cobrar", color = colores.textoSuave, fontSize = 13.sp, modifier = Modifier.weight(1f))
                    if (pagado) Chip("Pagado", colores.textoAcento, colores.acentoSuave)
                }
                Text(Formato.moneda(calc.saldo(prestamo)), fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = color)
                BarraProgreso(fraccion = calc.fraccionPagada(prestamo), color = color, pista = colores.pista)
                Text(
                    "${Formato.moneda(calc.abonado(prestamo))} abonados de ${Formato.moneda(calc.totalADevolver(prestamo))}",
                    color = colores.textoSuave,
                    fontSize = 12.sp,
                )
            }

            TarjetaGlass(espacio = 8.dp) {
                Text("Condiciones", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                FilaValor("Prestado", Formato.moneda(prestamo.monto))
                FilaValor("Interés (${Formato.parte(prestamo.interes)})", Formato.moneda(calc.interesEnPesos(prestamo)))
                FilaValor("Debe devolver", Formato.moneda(calc.totalADevolver(prestamo)))
                calc.valorCuota(prestamo)?.let { valor ->
                    FilaValor("Cuota", "${Formato.moneda(valor)} × ${prestamo.cuotas}")
                    FilaValor("Cuotas cubiertas", "${calc.cuotasCubiertas(prestamo)} de ${prestamo.cuotas}")
                }
            }

            TarjetaGlass(contentPadding = PaddingValues(start = 16.dp, end = 6.dp, top = 14.dp, bottom = 6.dp), espacio = 4.dp) {
                Text("Abonos", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                if (prestamo.abonos.isEmpty()) {
                    EstadoVacio(
                        icono = R.drawable.ic_prestamos,
                        titulo = "Aún no te han abonado",
                        mensaje = "Cuando te paguen, toca \"Registrar abono\".",
                    )
                }
                prestamo.abonos.sortedByDescending { it.fecha }.forEach { abono ->
                    Row(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(Formato.moneda(abono.monto), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text(Formato.fecha(abono.fecha), color = colores.textoSuave, fontSize = 12.sp)
                        }
                        BotonIcono(R.drawable.ic_eliminar, "Eliminar abono de ${Formato.moneda(abono.monto)}", { onEliminarAbono(abono.id) })
                    }
                }
            }
        }

        if (!pagado) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colores.superficieBarra)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                BotonPrincipal("Registrar abono", onAbonar, modifier = Modifier.fillMaxWidth(), icono = R.drawable.ic_agregar)
            }
        }
    }
}
