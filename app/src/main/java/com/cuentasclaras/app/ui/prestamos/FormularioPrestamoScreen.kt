package com.cuentasclaras.app.ui.prestamos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cuentasclaras.app.R
import com.cuentasclaras.app.domain.CalculadoraPrestamos
import com.cuentasclaras.app.domain.model.DatosApp
import com.cuentasclaras.app.domain.model.Prestamo
import com.cuentasclaras.app.ui.components.Aviso
import com.cuentasclaras.app.ui.components.BotonPrincipal
import com.cuentasclaras.app.ui.components.BotonSecundario
import com.cuentasclaras.app.ui.components.CampoDinero
import com.cuentasclaras.app.ui.components.CampoTexto
import com.cuentasclaras.app.ui.components.Encabezado
import com.cuentasclaras.app.ui.components.FilaAccion
import com.cuentasclaras.app.ui.components.TarjetaGlass
import com.cuentasclaras.app.ui.theme.CuentasClarasTema
import com.cuentasclaras.app.util.Formato
import java.time.LocalDate

/**
 * Crear o editar un préstamo. Si [prestamoId] es null se crea uno nuevo.
 * El interés se escribe en % y se cobra una sola vez sobre lo prestado:
 * 100.000 al 10 % -> deben devolver 110.000.
 */
@Composable
fun FormularioPrestamoScreen(
    datos: DatosApp,
    prestamoId: Long?,
    onGuardar: (Prestamo) -> Unit,
    onEliminar: (Long) -> Unit,
    onCancelar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colores = CuentasClarasTema.colores
    val original = datos.prestamos.firstOrNull { it.id == prestamoId }
    val editando = original != null

    var nombre by rememberSaveable(prestamoId) { mutableStateOf(original?.nombre ?: "") }
    var monto by rememberSaveable(prestamoId) { mutableStateOf(original?.monto?.toString() ?: "") }
    var interes by rememberSaveable(prestamoId) {
        mutableStateOf(original?.interes?.takeIf { it > 0 }?.let { Formato.textoCentesimas(it) } ?: "")
    }
    var cuotas by rememberSaveable(prestamoId) { mutableStateOf(original?.cuotas?.toString() ?: "") }
    var intentoGuardar by rememberSaveable(prestamoId) { mutableStateOf(false) }

    val montoNumero = Formato.aNumero(monto) ?: 0L
    val interesCentesimas = Formato.aCentesimas(interes)
    val cuotasNumero = cuotas.toIntOrNull()
    val errorNombre = if (nombre.isBlank()) "Escribe a quién le prestas" else null
    val errorMonto = if (montoNumero <= 0L) "Escribe cuánto prestas" else null
    val errorInteres = when {
        interesCentesimas == null -> "Escribe un número, ej. 10 o 2,5"
        interesCentesimas > 100_000 -> "Máximo 1000 %"
        else -> null
    }
    val errorCuotas = if (cuotas.isNotEmpty() && (cuotasNumero == null || cuotasNumero !in 1..360)) "Entre 1 y 360" else null
    val valido = errorNombre == null && errorMonto == null && errorInteres == null && errorCuotas == null

    val vista = Prestamo(
        id = original?.id ?: 0L,
        nombre = nombre.trim(),
        monto = montoNumero,
        interes = interesCentesimas ?: 0,
        cuotas = cuotasNumero?.takeIf { cuotas.isNotEmpty() },
        fecha = original?.fecha ?: LocalDate.now(),
        abonos = original?.abonos ?: emptyList(),
    )
    val calc = CalculadoraPrestamos

    fun guardar() {
        intentoGuardar = true
        if (!valido) return
        onGuardar(vista)
    }

    Column(modifier = modifier.fillMaxSize()) {
        Encabezado(
            titulo = if (editando) "Editar préstamo" else "Nuevo préstamo",
            subtitulo = if (original != null) "Prestado el ${Formato.fecha(original.fecha)}" else "Dinero que le prestas a alguien",
            onAtras = onCancelar,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TarjetaGlass(espacio = 14.dp) {
                CampoTexto(
                    valor = nombre,
                    onCambio = { nombre = it.take(40) },
                    etiqueta = "¿A quién le prestas?",
                    placeholder = "Ej. Juan - arreglo de la moto",
                    error = if (intentoGuardar) errorNombre else null,
                )
                CampoDinero(
                    digitos = monto,
                    onCambio = { monto = it },
                    etiqueta = "Monto prestado",
                    error = if (intentoGuardar) errorMonto else null,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CampoTexto(
                        valor = interes,
                        onCambio = { interes = Formato.soloPorcentaje(it) },
                        etiqueta = "Interés (%)",
                        placeholder = "Opcional, ej. 10",
                        decimal = true,
                        error = errorInteres,
                        modifier = Modifier.weight(1f),
                    )
                    CampoTexto(
                        valor = cuotas,
                        onCambio = { cuotas = it.filter(Char::isDigit).take(3) },
                        etiqueta = "Cuotas",
                        placeholder = "Opcional",
                        numerico = true,
                        error = errorCuotas,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            TarjetaGlass {
                Text("Lo que te deben devolver", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(Formato.moneda(calc.totalADevolver(vista)), fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = colores.textoAcento)
                FilaValor("Prestado", Formato.moneda(vista.monto))
                FilaValor("Interés (${Formato.parte(vista.interes)})", Formato.moneda(calc.interesEnPesos(vista)))
                calc.valorCuota(vista)?.let { valor ->
                    FilaValor("${vista.cuotas} cuotas de", Formato.moneda(valor))
                }
                Text(
                    "El interés se cobra una sola vez sobre lo prestado, sin importar las cuotas.",
                    color = colores.textoSuave,
                    fontSize = 12.sp,
                )
            }

            if (original != null && original.abonos.isNotEmpty()) {
                val abonado = calc.abonado(original)
                if (abonado > calc.totalADevolver(vista)) {
                    Aviso("Ya te abonaron ${Formato.moneda(abonado)}, más de lo que quedaría por devolver.")
                }
            }

            if (original != null) {
                TarjetaGlass(contentPadding = PaddingValues(6.dp), espacio = 0.dp) {
                    FilaAccion(
                        icono = R.drawable.ic_eliminar,
                        titulo = "Eliminar préstamo",
                        detalle = "Se borra junto con sus abonos",
                        color = colores.peligro,
                        onClick = { onEliminar(original.id) },
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colores.superficieBarra)
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            BotonSecundario("Cancelar", onCancelar, modifier = Modifier.weight(1f))
            BotonPrincipal(if (editando) "Guardar cambios" else "Guardar préstamo", ::guardar, modifier = Modifier.weight(2f))
        }
    }
}

/** Fila "etiqueta ........ valor". */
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
