package com.cuentasclaras.app.ui.inicio

import com.cuentasclaras.app.domain.CalculadoraPresupuesto
import com.cuentasclaras.app.domain.model.IconoMeta
import com.cuentasclaras.app.domain.model.Presupuesto
import com.cuentasclaras.app.domain.model.TipoDestino
import com.cuentasclaras.app.ui.detalle
import com.cuentasclaras.app.util.Formato
import java.time.YearMonth

/**
 * Todo lo que la pantalla de Inicio necesita, ya calculado.
 * La pantalla no hace cuentas: solo dibuja este estado.
 */
data class InicioUiState(
    val mes: YearMonth,
    val mesTitulo: String,
    val cerrado: Boolean,
    val ingreso: Long,
    val disponible: Long,
    val pagado: Long,
    val pendiente: Long,
    val fraccionPagada: Float,
    val meta: MetaUi?,
    val destinos: List<DestinoUi>,
    val pagos: List<PagoUi>,
) {
    val pagosHechos: Int get() = pagos.count { it.pagado }
}

data class MetaUi(
    val nombre: String,
    val icono: IconoMeta,
    val color: Int,
    val acumulado: Long,
    val objetivo: Long,
    val falta: Long,
    val aporteMensual: Long,
    val fraccion: Float,
    val mesesRestantes: Int?,
)

data class DestinoUi(
    val nombre: String,
    val porcentaje: Int,
    val monto: Long,
    val tipo: TipoDestino,
)

data class PagoUi(
    val id: Long,
    val nombre: String,
    val detalle: String,
    val valor: Long,
    val pagado: Boolean,
)

/** Convierte el presupuesto de un mes en el estado de la pantalla de Inicio. */
fun Presupuesto.aInicioUiState(): InicioUiState {
    val calc = CalculadoraPresupuesto
    val meta = metas.firstOrNull { !calc.metaCumplida(it) } ?: metas.firstOrNull()
    return InicioUiState(
        mes = mes,
        mesTitulo = Formato.tituloMes(mes),
        cerrado = cerrado,
        ingreso = ingreso,
        disponible = calc.disponible(this),
        pagado = calc.totalPagado(this),
        pendiente = calc.totalPendiente(this),
        fraccionPagada = calc.fraccionPagada(this),
        meta = meta?.let {
            MetaUi(
                nombre = it.nombre,
                icono = it.icono,
                color = it.color,
                acumulado = it.acumulado,
                objetivo = it.montoObjetivo,
                falta = calc.faltaMeta(it),
                aporteMensual = calc.aporteDelMes(this, it),
                fraccion = calc.fraccionMeta(it),
                mesesRestantes = calc.mesesRestantes(this, it),
            )
        },
        destinos = distribucion.map {
            DestinoUi(nombre = it.nombre, porcentaje = it.porcentaje, monto = calc.montoDestino(this, it), tipo = it.tipo)
        },
        pagos = gastos.map { gasto ->
            PagoUi(
                id = gasto.id,
                nombre = gasto.nombre,
                detalle = gasto.detalle(),
                valor = gasto.valor,
                pagado = gasto.id in pagados,
            )
        },
    )
}
