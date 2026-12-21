package com.cuentasclaras.app.ui.hojas

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cuentasclaras.app.R
import com.cuentasclaras.app.data.exportar.CopiaSeguridad
import com.cuentasclaras.app.domain.CalculadoraPresupuesto
import com.cuentasclaras.app.domain.GestorMeses
import com.cuentasclaras.app.domain.model.DatosApp
import com.cuentasclaras.app.domain.model.EstadoMes
import com.cuentasclaras.app.domain.model.Gasto
import com.cuentasclaras.app.domain.model.TipoGasto
import com.cuentasclaras.app.ui.components.Aviso
import com.cuentasclaras.app.ui.components.BotonIcono
import com.cuentasclaras.app.ui.components.BotonPrincipal
import com.cuentasclaras.app.ui.components.BotonSecundario
import com.cuentasclaras.app.ui.components.CampoTexto
import com.cuentasclaras.app.ui.components.Chip
import com.cuentasclaras.app.ui.components.DialogoConfirmacion
import com.cuentasclaras.app.ui.components.FilaAccion
import com.cuentasclaras.app.ui.components.HojaInferior
import com.cuentasclaras.app.ui.detalle
import com.cuentasclaras.app.ui.theme.CuentasClarasTema
import com.cuentasclaras.app.util.Formato
import java.time.YearMonth

// ---------------------------------------------------------------- Opciones de un gasto

@Composable
fun HojaOpcionesGasto(
    gasto: Gasto,
    pagado: Boolean,
    onAlternarPago: () -> Unit,
    onEditar: () -> Unit,
    onUltimaCuota: () -> Unit,
    onEliminar: () -> Unit,
    onCerrar: () -> Unit,
) {
    val colores = CuentasClarasTema.colores
    HojaInferior(onCerrar = onCerrar) {
        Column(modifier = Modifier.padding(horizontal = 4.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(gasto.nombre, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            Text("${Formato.moneda(gasto.valor)} · ${gasto.detalle()}", color = colores.textoSuave, fontSize = 13.sp)
        }
        Column {
            FilaAccion(
                icono = R.drawable.ic_check,
                titulo = if (pagado) "Marcar como pendiente" else "Marcar como pagado",
                onClick = onAlternarPago,
            )
            FilaAccion(icono = R.drawable.ic_editar, titulo = "Editar gasto", onClick = onEditar)
            if (gasto.tipo == TipoGasto.CUOTAS && gasto.cuotasRestantes != 1) {
                FilaAccion(
                    icono = R.drawable.ic_bandera,
                    titulo = "Pagué la última cuota",
                    detalle = "Deja de contarse desde el próximo mes",
                    onClick = onUltimaCuota,
                )
            }
            FilaAccion(icono = R.drawable.ic_eliminar, titulo = "Eliminar gasto", color = colores.peligro, onClick = onEliminar)
        }
        BotonSecundario("Cancelar", onCerrar, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
fun DialogoEliminarGasto(gasto: Gasto, onConfirmar: () -> Unit, onCancelar: () -> Unit) {
    DialogoConfirmacion(
        titulo = "¿Eliminar ${gasto.nombre}?",
        mensaje = "Se quita de este mes y de los siguientes. Los meses cerrados lo conservan en su historial.",
        textoConfirmar = "Eliminar",
        onConfirmar = onConfirmar,
        onCancelar = onCancelar,
        peligro = true,
        icono = R.drawable.ic_eliminar,
        contenidoExtra = if (gasto.tipo == TipoGasto.CUOTAS) {
            { Aviso("¿Ya lo terminaste de pagar? Usa \"Pagué la última cuota\" y queda registrado como terminado.") }
        } else {
            null
        },
    )
}

@Composable
fun DialogoEliminarMeta(nombre: String, onConfirmar: () -> Unit, onCancelar: () -> Unit) {
    DialogoConfirmacion(
        titulo = "¿Eliminar la meta $nombre?",
        mensaje = "Se borra la meta y su aporte de este mes. Los meses cerrados conservan su historial.",
        textoConfirmar = "Eliminar",
        onConfirmar = onConfirmar,
        onCancelar = onCancelar,
        peligro = true,
        icono = R.drawable.ic_eliminar,
    )
}

// ---------------------------------------------------------------- Cerrar mes

@Composable
fun DialogoCerrarMes(datos: DatosApp, onConfirmar: () -> Unit, onCancelar: () -> Unit) {
    val colores = CuentasClarasTema.colores
    val p = GestorMeses.presupuestoAbierto(datos)
    val sinPagar = p.gastos.count { it.id !in p.pagados }
    DialogoConfirmacion(
        titulo = "¿Cerrar ${Formato.tituloMes(datos.mesAbierto)}?",
        mensaje = "Se guarda el mes tal como está, los gastos en cuotas descuentan una cuota y empieza " +
            "${Formato.nombreMes(datos.mesAbierto.plusMonths(1))} con tus gastos activos.",
        textoConfirmar = "Cerrar mes",
        onConfirmar = onConfirmar,
        onCancelar = onCancelar,
        icono = R.drawable.ic_calendario,
        contenidoExtra = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colores.campo)
                    .border(1.dp, colores.bordeCampo, RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
            ) {
                FilaResumen("Pagos", "${p.pagados.size} de ${p.gastos.size} pagados")
                FilaResumen("Sin pagar", Formato.moneda(CalculadoraPresupuesto.totalPendiente(p)), colores.alerta)
                FilaResumen("Aportes a metas", Formato.moneda(p.aportes.values.sum()), colores.textoAcento)
            }
            if (sinPagar > 0) {
                Text(
                    "Los $sinPagar pagos sin marcar quedan como pendientes en el historial.",
                    color = colores.textoSuave,
                    fontSize = 12.sp,
                )
            }
        },
    )
}

@Composable
private fun FilaResumen(etiqueta: String, valor: String, color: Color = Color.Unspecified) {
    val colores = CuentasClarasTema.colores
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 36.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(etiqueta, color = colores.textoSuave, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Text(valor, color = if (color == Color.Unspecified) colores.texto else color, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

// ---------------------------------------------------------------- Elegir mes

@Composable
fun HojaElegirMes(
    datos: DatosApp,
    mesVisto: YearMonth?,
    onVer: (YearMonth) -> Unit,
    onCerrarMes: () -> Unit,
    onCerrar: () -> Unit,
) {
    val colores = CuentasClarasTema.colores
    var anio by rememberSaveable { mutableStateOf((mesVisto ?: datos.mesAbierto).year) }
    var elegido by rememberSaveable { mutableStateOf((mesVisto ?: datos.mesAbierto).toString()) }
    val mesElegido = remember(elegido) { YearMonth.parse(elegido) }
    val estadoElegido = GestorMeses.estadoDe(datos, mesElegido)

    HojaInferior(onCerrar = onCerrar, titulo = "Elegir mes") {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(colores.campo)
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BotonIcono(R.drawable.ic_chevron_izq, "Año anterior", { anio-- })
            Text(
                "$anio",
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
            )
            BotonIcono(R.drawable.ic_chevron_der, "Año siguiente", { anio++ })
        }

        (1..12).chunked(4).forEach { fila ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                fila.forEach { numero ->
                    val mes = YearMonth.of(anio, numero)
                    val estado = GestorMeses.estadoDe(datos, mes)
                    val activo = mes == mesElegido
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (activo) colores.acentoSuave else colores.campo)
                            .border(if (activo) 2.dp else 1.dp, if (activo) colores.acento else colores.bordeCampo, RoundedCornerShape(14.dp))
                            .selectable(selected = activo, role = Role.RadioButton, onClick = { elegido = mes.toString() })
                            .semantics { contentDescription = "${Formato.tituloMes(mes)}, ${textoEstado(estado)}" },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
                    ) {
                        Text(
                            Formato.mesCorto(mes),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (estado == EstadoMes.SIN_DATOS) colores.textoSuave else colores.texto,
                        )
                        PuntoEstado(estado)
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Leyenda(EstadoMes.CERRADO)
            Leyenda(EstadoMes.ABIERTO)
            Leyenda(EstadoMes.FUTURO)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(colores.campo)
                .border(1.dp, colores.bordeCampo, RoundedCornerShape(18.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(Formato.tituloMes(mesElegido), fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                val (color, fondo) = when (estadoElegido) {
                    EstadoMes.CERRADO -> colores.textoAcento to colores.acentoSuave
                    EstadoMes.ABIERTO -> colores.alerta to colores.alertaSuave
                    else -> colores.textoSuave to colores.campo
                }
                Chip(textoEstado(estadoElegido).replaceFirstChar { it.uppercase() }, color, fondo)
            }
            Text(descripcionMes(datos, mesElegido, estadoElegido), color = colores.textoSuave, fontSize = 13.sp)
        }

        when (estadoElegido) {
            EstadoMes.ABIERTO -> Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BotonSecundario("Cerrar ${Formato.nombreMes(mesElegido)}", onCerrarMes, modifier = Modifier.weight(1f))
                BotonPrincipal("Ver ${Formato.nombreMes(mesElegido)}", { onVer(mesElegido) }, modifier = Modifier.weight(1f))
            }
            EstadoMes.CERRADO -> BotonPrincipal("Ver resumen", { onVer(mesElegido) }, modifier = Modifier.fillMaxWidth())
            else -> BotonSecundario("Volver", onCerrar, modifier = Modifier.fillMaxWidth())
        }
    }
}

private fun textoEstado(estado: EstadoMes): String = when (estado) {
    EstadoMes.CERRADO -> "cerrado"
    EstadoMes.ABIERTO -> "en curso"
    EstadoMes.FUTURO -> "por venir"
    EstadoMes.SIN_DATOS -> "sin datos"
}

private fun descripcionMes(datos: DatosApp, mes: YearMonth, estado: EstadoMes): String = when (estado) {
    EstadoMes.CERRADO -> {
        val p = GestorMeses.presupuestoDe(datos, mes)
        if (p == null) "Mes cerrado."
        else "Ingreso ${Formato.moneda(p.ingreso)} · gastos ${Formato.moneda(CalculadoraPresupuesto.totalGastos(p))} · " +
            "${p.pagados.size} de ${p.gastos.size} pagados. Puedes consultarlo; ya no cambia."
    }
    EstadoMes.ABIERTO -> "Es el mes en curso. Al cerrarlo se guarda tal como está y empieza " +
        "${Formato.nombreMes(mes.plusMonths(1))} con tus gastos activos."
    EstadoMes.FUTURO -> "Se abrirá cuando cierres ${Formato.nombreMes(datos.mesAbierto)}."
    EstadoMes.SIN_DATOS -> "Todavía no usabas la app en este mes."
}

@Composable
private fun PuntoEstado(estado: EstadoMes) {
    val colores = CuentasClarasTema.colores
    val modificador = Modifier
        .size(7.dp)
        .clip(CircleShape)
    when (estado) {
        EstadoMes.CERRADO -> Box(modificador.background(colores.acento))
        EstadoMes.ABIERTO -> Box(modificador.background(colores.alerta))
        EstadoMes.FUTURO -> Box(modificador.border(1.5.dp, colores.textoSuave, CircleShape))
        EstadoMes.SIN_DATOS -> Box(Modifier.size(7.dp))
    }
}

@Composable
private fun Leyenda(estado: EstadoMes) {
    val colores = CuentasClarasTema.colores
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        PuntoEstado(estado)
        Text(textoEstado(estado).replaceFirstChar { it.uppercase() }, color = colores.textoSuave, fontSize = 11.sp)
    }
}

// ---------------------------------------------------------------- Permiso de notificaciones

@Composable
fun HojaPermisoNotificaciones(onContinuar: () -> Unit, onCerrar: () -> Unit) {
    val colores = CuentasClarasTema.colores
    HojaInferior(onCerrar = onCerrar, titulo = "Activa los recordatorios") {
        listOf(
            R.drawable.ic_calendario to "Te avisamos el día de pago de cada gasto.",
            R.drawable.ic_campana to "La notificación sale cerca de las 9 de la mañana.",
            R.drawable.ic_candado to "Se crean en tu teléfono. Nada sale a internet.",
        ).forEach { (icono, texto) ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(icono), contentDescription = null, tint = colores.textoAcento, modifier = Modifier.size(20.dp))
                Text(texto, fontSize = 14.sp)
            }
        }
        Text(
            "Android te pedirá el permiso a continuación. Puedes cambiarlo cuando quieras en Ajustes.",
            color = colores.textoSuave,
            fontSize = 13.sp,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BotonSecundario("Ahora no", onCerrar, modifier = Modifier.weight(1f))
            BotonPrincipal("Continuar", onContinuar, modifier = Modifier.weight(1f))
        }
    }
}

// ---------------------------------------------------------------- Copias de seguridad

@Composable
fun HojaCrearCopia(onCrear: (CharArray) -> Unit, onCerrar: () -> Unit) {
    val colores = CuentasClarasTema.colores
    var clave by remember { mutableStateOf("") }
    var repetir by remember { mutableStateOf("") }
    val corta = clave.length < CopiaSeguridad.MINIMO_CONTRASENA
    val distintas = repetir.isNotEmpty() && repetir != clave
    val fuerza = when {
        clave.isEmpty() -> 0
        clave.length < CopiaSeguridad.MINIMO_CONTRASENA -> 1
        clave.length < 12 || clave.all { it.isLetter() } -> 2
        else -> 3
    }

    HojaInferior(onCerrar = onCerrar, titulo = "Copia de seguridad cifrada") {
        Text(
            "Guarda todos tus datos en un archivo protegido con contraseña, para pasarlos a otro teléfono o recuperarlos.",
            color = colores.textoSuave,
            fontSize = 14.sp,
        )
        CampoTexto(
            valor = clave,
            onCambio = { clave = it },
            etiqueta = "Contraseña de la copia",
            placeholder = "Mínimo ${CopiaSeguridad.MINIMO_CONTRASENA} caracteres",
            contrasena = true,
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            val colorFuerza = listOf(colores.pista, colores.peligro, colores.alerta, colores.acento)[fuerza]
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(colores.pista),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fuerza / 3f)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(colorFuerza),
                )
            }
            Text(
                listOf("Escribe una", "Muy corta", "Media", "Fuerte")[fuerza],
                color = if (fuerza == 0) colores.textoSuave else colorFuerza,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        CampoTexto(
            valor = repetir,
            onCambio = { repetir = it },
            etiqueta = "Repite la contraseña",
            contrasena = true,
            error = if (distintas) "Las contraseñas no coinciden" else null,
        )
        Aviso(
            "Solo tú conoces esta contraseña. Si la olvidas, la copia no se puede abrir.",
            icono = R.drawable.ic_candado,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BotonSecundario("Cancelar", onCerrar, modifier = Modifier.weight(1f))
            BotonPrincipal(
                "Elegir dónde guardar",
                { onCrear(clave.toCharArray()) },
                modifier = Modifier.weight(1f),
                habilitado = !corta && repetir == clave,
            )
        }
    }
}

@Composable
fun HojaRestaurarCopia(onRestaurar: (CharArray) -> Unit, onCerrar: () -> Unit) {
    var clave by remember { mutableStateOf("") }
    HojaInferior(onCerrar = onCerrar, titulo = "Restaurar copia") {
        Aviso("Se reemplazarán TODOS los datos actuales de la app por los de la copia. Esto no se puede deshacer.")
        CampoTexto(valor = clave, onCambio = { clave = it }, etiqueta = "Contraseña de la copia", contrasena = true)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BotonSecundario("Cancelar", onCerrar, modifier = Modifier.weight(1f))
            BotonPrincipal(
                "Restaurar",
                { onRestaurar(clave.toCharArray()) },
                modifier = Modifier.weight(1f),
                habilitado = clave.isNotEmpty(),
                peligro = true,
            )
        }
    }
}
