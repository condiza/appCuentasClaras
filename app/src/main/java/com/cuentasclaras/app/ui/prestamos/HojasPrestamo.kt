package com.cuentasclaras.app.ui.prestamos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cuentasclaras.app.R
import com.cuentasclaras.app.domain.CalculadoraPrestamos
import com.cuentasclaras.app.domain.model.Abono
import com.cuentasclaras.app.domain.model.Prestamo
import com.cuentasclaras.app.ui.components.BotonPrincipal
import com.cuentasclaras.app.ui.components.BotonSecundario
import com.cuentasclaras.app.ui.components.CampoDinero
import com.cuentasclaras.app.ui.components.DialogoConfirmacion
import com.cuentasclaras.app.ui.components.HojaInferior
import com.cuentasclaras.app.ui.theme.CuentasClarasTema
import com.cuentasclaras.app.util.Formato

/**
 * Registrar lo que te pagaron. Propone el valor de una cuota (o todo el saldo)
 * y no deja abonar más de lo que falta.
 */
@Composable
fun HojaRegistrarAbono(
    prestamo: Prestamo,
    onGuardar: (Long) -> Unit,
    onCerrar: () -> Unit,
) {
    val colores = CuentasClarasTema.colores
    val calc = CalculadoraPrestamos
    val saldo = calc.saldo(prestamo)
    val cuota = calc.valorCuota(prestamo)?.coerceAtMost(saldo)
    var monto by rememberSaveable(prestamo.id) { mutableStateOf((cuota ?: saldo).toString()) }
    val numero = Formato.aNumero(monto) ?: 0L
    val error = when {
        numero <= 0L -> "Escribe cuánto te pagaron"
        numero > saldo -> "Solo te deben ${Formato.moneda(saldo)}"
        else -> null
    }

    HojaInferior(onCerrar = onCerrar, titulo = "Registrar abono") {
        Text(
            "${prestamo.nombre} · te debe ${Formato.moneda(saldo)}",
            color = colores.textoSuave,
            fontSize = 13.sp,
        )
        CampoDinero(digitos = monto, onCambio = { monto = it }, etiqueta = "¿Cuánto te pagó?", error = error)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (cuota != null && cuota < saldo) {
                BotonSecundario("Una cuota", { monto = cuota.toString() }, modifier = Modifier.weight(1f))
            }
            BotonSecundario("Todo el saldo", { monto = saldo.toString() }, modifier = Modifier.weight(1f))
        }
        BotonPrincipal(
            "Guardar abono",
            { if (error == null) onGuardar(numero) },
            modifier = Modifier.fillMaxWidth(),
            habilitado = error == null,
            icono = R.drawable.ic_check,
        )
    }
}

@Composable
fun DialogoEliminarPrestamo(prestamo: Prestamo, onConfirmar: () -> Unit, onCancelar: () -> Unit) {
    DialogoConfirmacion(
        titulo = "¿Eliminar el préstamo de ${prestamo.nombre}?",
        mensaje = "Se borra el préstamo y sus ${prestamo.abonos.size} abonos. No se puede deshacer.",
        textoConfirmar = "Eliminar",
        onConfirmar = onConfirmar,
        onCancelar = onCancelar,
        peligro = true,
        icono = R.drawable.ic_eliminar,
    )
}

@Composable
fun DialogoEliminarAbono(abono: Abono, onConfirmar: () -> Unit, onCancelar: () -> Unit) {
    DialogoConfirmacion(
        titulo = "¿Eliminar este abono?",
        mensaje = "Se quita el abono de ${Formato.moneda(abono.monto)} del ${Formato.fecha(abono.fecha)} y el saldo vuelve a subir.",
        textoConfirmar = "Eliminar",
        onConfirmar = onConfirmar,
        onCancelar = onCancelar,
        peligro = true,
        icono = R.drawable.ic_eliminar,
    )
}
