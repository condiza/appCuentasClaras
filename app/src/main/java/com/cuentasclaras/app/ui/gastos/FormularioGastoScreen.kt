package com.cuentasclaras.app.ui.gastos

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cuentasclaras.app.R
import com.cuentasclaras.app.domain.CalculadoraPresupuesto
import com.cuentasclaras.app.domain.GestorMeses
import com.cuentasclaras.app.domain.model.DatosApp
import com.cuentasclaras.app.domain.model.Gasto
import com.cuentasclaras.app.domain.model.TipoDestino
import com.cuentasclaras.app.domain.model.TipoGasto
import com.cuentasclaras.app.ui.components.BotonPrincipal
import com.cuentasclaras.app.ui.components.BotonSecundario
import com.cuentasclaras.app.ui.components.CampoDinero
import com.cuentasclaras.app.ui.components.CampoTexto
import com.cuentasclaras.app.ui.components.Encabezado
import com.cuentasclaras.app.ui.components.FilaAccion
import com.cuentasclaras.app.ui.components.SelectorSegmentado
import com.cuentasclaras.app.ui.components.TarjetaGlass
import com.cuentasclaras.app.ui.theme.CuentasClarasTema
import com.cuentasclaras.app.util.Formato

private val Tipos = listOf(TipoGasto.FIJO, TipoGasto.CUOTAS, TipoGasto.OCASIONAL)

/**
 * Crear o editar un gasto. Si [gastoId] es null se crea uno nuevo.
 * Mientras escribes, la tarjeta "Así queda tu mes" muestra el efecto en tu disponible.
 */
@Composable
fun FormularioGastoScreen(
    datos: DatosApp,
    gastoId: Long?,
    onGuardar: (Gasto) -> Unit,
    onEliminar: (Long) -> Unit,
    onUltimaCuota: (Long) -> Unit,
    onCancelar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colores = CuentasClarasTema.colores
    val original = datos.gastos.firstOrNull { it.id == gastoId }
    val editando = original != null

    var nombre by rememberSaveable(gastoId) { mutableStateOf(original?.nombre ?: "") }
    var valor by rememberSaveable(gastoId) { mutableStateOf(original?.valor?.toString() ?: "") }
    var tipo by rememberSaveable(gastoId) { mutableStateOf(Tipos.indexOf(original?.tipo ?: TipoGasto.FIJO)) }
    var cuotas by rememberSaveable(gastoId) { mutableStateOf(original?.cuotasRestantes?.toString() ?: "") }
    var dia by rememberSaveable(gastoId) { mutableStateOf(original?.diaPago?.toString() ?: "") }
    var intentoGuardar by rememberSaveable(gastoId) { mutableStateOf(false) }

    // ---- Validación ----
    val valorNumero = Formato.aNumero(valor) ?: 0L
    val cuotasNumero = cuotas.toIntOrNull()
    val diaNumero = dia.toIntOrNull()
    val errorNombre = if (nombre.isBlank()) "Escribe un nombre" else null
    val errorValor = if (valorNumero <= 0L) "Escribe un valor mayor a cero" else null
    val errorCuotas = if (Tipos[tipo] == TipoGasto.CUOTAS && cuotas.isNotEmpty() && (cuotasNumero == null || cuotasNumero !in 1..600)) {
        "Entre 1 y 600"
    } else {
        null
    }
    val errorDia = if (dia.isNotEmpty() && (diaNumero == null || diaNumero !in 1..31)) "Entre 1 y 31" else null
    val valido = errorNombre == null && errorValor == null && errorCuotas == null && errorDia == null

    // ---- Efecto en el mes ----
    val presupuesto = GestorMeses.presupuestoAbierto(datos)
    val disponibleAntes = CalculadoraPresupuesto.disponible(presupuesto)
    val disponibleDespues = disponibleAntes + (original?.valor ?: 0L) - valorNumero
    val porcentajeAhorro = datos.distribucion.firstOrNull { it.tipo == TipoDestino.AHORRO }?.porcentaje ?: 0
    val ahorroDespues = maxOf(0L, disponibleDespues) * porcentajeAhorro / 100
    // Cómo quedan los aportes a metas con este gasto (se reparten por porcentaje).
    val gastoVista = Gasto(
        id = original?.id ?: 0L,
        nombre = nombre.trim(),
        valor = valorNumero,
        tipo = Tipos[tipo],
        cuotasRestantes = if (Tipos[tipo] == TipoGasto.CUOTAS) cuotasNumero else null,
        diaPago = diaNumero,
    )
    val presupuestoDespues = GestorMeses.presupuestoAbierto(GestorMeses.guardarGasto(datos, gastoVista))
    val metasActivas = CalculadoraPresupuesto.metasActivas(presupuesto)

    fun guardar() {
        intentoGuardar = true
        if (!valido) return
        val tipoElegido = Tipos[tipo]
        onGuardar(
            Gasto(
                id = original?.id ?: 0L,
                nombre = nombre.trim(),
                valor = valorNumero,
                tipo = tipoElegido,
                cuotasRestantes = if (tipoElegido == TipoGasto.CUOTAS) cuotasNumero else null,
                diaPago = diaNumero,
            ),
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        Encabezado(
            titulo = if (editando) "Editar gasto" else "Nuevo gasto",
            subtitulo = if (editando) "Los cambios aplican desde ${Formato.nombreMes(datos.mesAbierto)}"
            else "Se suma a ${Formato.tituloMes(datos.mesAbierto)}",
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
                    etiqueta = "Nombre",
                    placeholder = "Ej. Gimnasio",
                    error = if (intentoGuardar) errorNombre else null,
                )
                CampoDinero(
                    digitos = valor,
                    onCambio = { valor = it },
                    etiqueta = "Valor mensual",
                    error = if (intentoGuardar) errorValor else null,
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Tipo de gasto", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    SelectorSegmentado(
                        opciones = listOf("Fijo", "Con cuotas", "Solo este mes"),
                        seleccionado = tipo,
                        onSeleccion = { tipo = it },
                    )
                    Text(
                        when (Tipos[tipo]) {
                            TipoGasto.FIJO -> "Se repite todos los meses hasta que lo quites."
                            TipoGasto.CUOTAS -> "Se retira solo cuando pagues la última cuota."
                            TipoGasto.OCASIONAL -> "Solo cuenta en ${Formato.tituloMes(datos.mesAbierto)}."
                        },
                        color = colores.textoSuave,
                        fontSize = 12.sp,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                    if (Tipos[tipo] == TipoGasto.CUOTAS) {
                        CampoTexto(
                            valor = cuotas,
                            onCambio = { cuotas = it.filter(Char::isDigit).take(3) },
                            etiqueta = "Cuotas que faltan",
                            placeholder = "Opcional",
                            numerico = true,
                            error = errorCuotas,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    CampoTexto(
                        valor = dia,
                        onCambio = { dia = it.filter(Char::isDigit).take(2) },
                        etiqueta = "Día de pago",
                        placeholder = "Ej. 15",
                        numerico = true,
                        error = errorDia,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            TarjetaGlass {
                Text("Así queda tu mes", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                FilaComparacion("Disponible", Formato.moneda(disponibleAntes), Formato.moneda(disponibleDespues))
                FilaComparacion(
                    "Ahorro ($porcentajeAhorro%)",
                    Formato.moneda(maxOf(0L, disponibleAntes) * porcentajeAhorro / 100),
                    Formato.moneda(ahorroDespues),
                )
                metasActivas.forEach { meta ->
                    val despues = presupuestoDespues.metas.firstOrNull { it.id == meta.id } ?: meta
                    FilaComparacion(
                        "Aporte a ${meta.nombre}",
                        Formato.moneda(CalculadoraPresupuesto.aporteDelMes(presupuesto, meta)),
                        Formato.moneda(CalculadoraPresupuesto.aporteDelMes(presupuestoDespues, despues)),
                    )
                }
            }

            if (original != null) {
                TarjetaGlass(contentPadding = PaddingValues(6.dp), espacio = 0.dp) {
                    if (original.tipo == TipoGasto.CUOTAS && original.cuotasRestantes != 1) {
                        FilaAccion(
                            icono = R.drawable.ic_bandera,
                            titulo = "Pagué la última cuota",
                            detalle = "Deja de contarse desde el próximo mes",
                            onClick = { onUltimaCuota(original.id) },
                        )
                    }
                    FilaAccion(
                        icono = R.drawable.ic_eliminar,
                        titulo = "Eliminar gasto",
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
            BotonPrincipal(
                if (editando) "Guardar cambios" else "Guardar gasto",
                ::guardar,
                modifier = Modifier.weight(2f),
            )
        }
    }
}

@Composable
fun FilaComparacion(etiqueta: String, antes: String, despues: String) {
    val colores = CuentasClarasTema.colores
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(etiqueta, color = colores.textoSuave, fontSize = 13.sp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (antes != despues) Text("$antes → ", color = colores.textoSuave, fontSize = 13.sp)
            Text(despues, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}
