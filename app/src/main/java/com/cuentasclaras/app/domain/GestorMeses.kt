package com.cuentasclaras.app.domain

import com.cuentasclaras.app.domain.model.Ajustes
import com.cuentasclaras.app.domain.model.DatosApp
import com.cuentasclaras.app.domain.model.EstadoMes
import com.cuentasclaras.app.domain.model.Gasto
import com.cuentasclaras.app.domain.model.MetaAhorro
import com.cuentasclaras.app.domain.model.PARTE_TOTAL
import com.cuentasclaras.app.domain.model.Presupuesto
import com.cuentasclaras.app.domain.model.RegistroMes
import com.cuentasclaras.app.domain.model.TipoGasto
import java.time.LocalDate
import java.time.YearMonth

/**
 * Todas las operaciones que cambian los datos. Cada función recibe los datos
 * actuales y devuelve unos NUEVOS (nunca modifica los originales).
 * Son funciones puras: se prueban con JUnit sin celular.
 */
object GestorMeses {

    // ---------- Consultas ----------

    /** Presupuesto de un mes: el abierto (en vivo) o uno cerrado (su foto). Null si no hay datos. */
    fun presupuestoDe(datos: DatosApp, mes: YearMonth): Presupuesto? {
        if (mes == datos.mesAbierto) {
            val registro = datos.registroAbierto
            val idsActivos = datos.gastos.map { it.id }.toSet()
            val base = Presupuesto(
                mes = mes,
                ingreso = datos.ingreso,
                gastos = datos.gastos,
                pagados = registro.pagados.intersect(idsActivos),
                distribucion = datos.distribucion,
                metas = datos.metas,
                aportes = emptyMap(),
                cerrado = false,
            )
            // Los aportes marcados se recalculan en vivo: si cambia un gasto o el
            // ingreso, el aporte del mes cambia con el ahorro real.
            val aportes = datos.metas
                .filter { it.id in registro.aportes }
                .associate { meta -> meta.id to CalculadoraPresupuesto.aporteDelMes(base, meta) }
            return base.copy(
                metas = datos.metas.map { meta -> meta.copy(acumulado = meta.acumulado + (aportes[meta.id] ?: 0L)) },
                aportes = aportes,
            )
        }
        val registro = datos.meses.firstOrNull { it.mes == mes && it.cerrado } ?: return null
        return Presupuesto(
            mes = registro.mes,
            ingreso = registro.ingreso,
            gastos = registro.gastos,
            pagados = registro.pagados,
            distribucion = registro.distribucion,
            metas = registro.metas,
            aportes = registro.aportes,
            cerrado = true,
        )
    }

    fun presupuestoAbierto(datos: DatosApp): Presupuesto =
        presupuestoDe(datos, datos.mesAbierto)!!

    fun estadoDe(datos: DatosApp, mes: YearMonth): EstadoMes = when {
        mes == datos.mesAbierto -> EstadoMes.ABIERTO
        datos.meses.any { it.mes == mes && it.cerrado } -> EstadoMes.CERRADO
        mes.isAfter(datos.mesAbierto) -> EstadoMes.FUTURO
        else -> EstadoMes.SIN_DATOS
    }

    /** Gastos del mes abierto sin pagar cuyo día de pago es hoy. */
    fun pagosQueVencen(datos: DatosApp, hoy: LocalDate): List<Gasto> {
        if (YearMonth.from(hoy) != datos.mesAbierto) return emptyList()
        val ultimoDia = hoy.lengthOfMonth()
        val pagados = datos.registroAbierto.pagados
        return datos.gastos.filter { gasto ->
            val dia = gasto.diaPago ?: return@filter false
            gasto.id !in pagados && minOf(dia, ultimoDia) == hoy.dayOfMonth
        }
    }

    // ---------- Pagos y aportes del mes abierto ----------

    fun alternarPago(datos: DatosApp, gastoId: Long): DatosApp =
        conRegistroAbierto(datos) { r ->
            r.copy(pagados = if (gastoId in r.pagados) r.pagados - gastoId else r.pagados + gastoId)
        }

    /** Marca o desmarca el aporte del mes. El monto se calcula en vivo (ver [presupuestoDe]). */
    fun alternarAporte(datos: DatosApp, metaId: Long): DatosApp {
        val meta = datos.metas.firstOrNull { it.id == metaId } ?: return datos
        val monto = CalculadoraPresupuesto.aporteDelMes(presupuestoAbierto(datos), meta)
        return conRegistroAbierto(datos) { r ->
            r.copy(aportes = if (metaId in r.aportes) r.aportes - metaId else r.aportes + (metaId to monto))
        }
    }

    // ---------- Gastos ----------

    /** Crea el gasto si su id es 0, o reemplaza el existente con ese id. */
    fun guardarGasto(datos: DatosApp, gasto: Gasto): DatosApp =
        if (gasto.id <= 0L) {
            val nuevo = gasto.copy(id = datos.siguienteId)
            datos.copy(gastos = datos.gastos + nuevo, siguienteId = datos.siguienteId + 1)
        } else {
            datos.copy(gastos = datos.gastos.map { if (it.id == gasto.id) gasto else it })
        }

    fun eliminarGasto(datos: DatosApp, gastoId: Long): DatosApp =
        conRegistroAbierto(datos.copy(gastos = datos.gastos.filterNot { it.id == gastoId })) { r ->
            r.copy(pagados = r.pagados - gastoId)
        }

    /** "Pagué la última cuota": el gasto se retira al cerrar este mes. */
    fun marcarUltimaCuota(datos: DatosApp, gastoId: Long): DatosApp =
        datos.copy(
            gastos = datos.gastos.map {
                if (it.id == gastoId) it.copy(tipo = TipoGasto.CUOTAS, cuotasRestantes = 1) else it
            },
        )

    // ---------- Metas ----------

    /**
     * Crea la meta si su id es 0, o reemplaza la existente.
     * [repartoOtras] cambia a la vez la parte del ahorro de las demás metas
     * (id -> centésimas de %), para que el total no pase de 100 %.
     */
    fun guardarMeta(datos: DatosApp, meta: MetaAhorro, repartoOtras: Map<Long, Int> = emptyMap()): DatosApp {
        val conReparto = repartirAhorro(datos, repartoOtras)
        return if (meta.id <= 0L) {
            val nueva = meta.copy(id = conReparto.siguienteId)
            conReparto.copy(metas = conReparto.metas + nueva, siguienteId = conReparto.siguienteId + 1)
        } else {
            conReparto.copy(metas = conReparto.metas.map { if (it.id == meta.id) meta else it })
        }
    }

    /** Cambia la parte del ahorro de cada meta del mapa (id -> centésimas de %). */
    fun repartirAhorro(datos: DatosApp, reparto: Map<Long, Int>): DatosApp {
        if (reparto.isEmpty()) return datos
        return datos.copy(
            metas = datos.metas.map { meta ->
                reparto[meta.id]?.let { meta.copy(parteAhorro = it.coerceIn(0, PARTE_TOTAL)) } ?: meta
            },
        )
    }

    fun eliminarMeta(datos: DatosApp, metaId: Long): DatosApp =
        conRegistroAbierto(datos.copy(metas = datos.metas.filterNot { it.id == metaId })) { r ->
            r.copy(aportes = r.aportes - metaId)
        }

    // ---------- Configuración ----------

    fun cambiarIngreso(datos: DatosApp, ingreso: Long): DatosApp = datos.copy(ingreso = maxOf(0L, ingreso))

    /** Cambia los porcentajes en el orden de la distribución. Deben sumar 100. */
    fun cambiarPorcentajes(datos: DatosApp, porcentajes: List<Int>): DatosApp {
        require(porcentajes.size == datos.distribucion.size) { "Cantidad de porcentajes distinta" }
        require(porcentajes.sum() == 100) { "Los porcentajes deben sumar 100" }
        return datos.copy(
            distribucion = datos.distribucion.mapIndexed { i, d -> d.copy(porcentaje = porcentajes[i]) },
        )
    }

    fun cambiarAjustes(datos: DatosApp, cambio: (Ajustes) -> Ajustes): DatosApp =
        datos.copy(ajustes = cambio(datos.ajustes))

    // ---------- Cierre de mes ----------

    /**
     * Cierra el mes abierto:
     * 1. Guarda una foto del mes (gastos, pagos, aportes, ingreso, metas).
     * 2. Suma los aportes del mes al acumulado de cada meta.
     * 3. Descuenta una cuota a los gastos en cuotas y retira los que terminan.
     * 4. Retira los gastos "solo este mes".
     * 5. Abre el mes siguiente vacío.
     */
    fun cerrarMes(datos: DatosApp): DatosApp {
        val p = presupuestoAbierto(datos)
        val foto = RegistroMes(
            mes = p.mes,
            pagados = p.pagados,
            aportes = p.aportes,
            cerrado = true,
            ingreso = p.ingreso,
            gastos = p.gastos,
            distribucion = p.distribucion,
            metas = p.metas,
        )
        val gastosSiguientes = datos.gastos.mapNotNull { gasto ->
            when (gasto.tipo) {
                TipoGasto.OCASIONAL -> null
                TipoGasto.FIJO -> gasto
                TipoGasto.CUOTAS -> {
                    val restantes = gasto.cuotasRestantes
                    when {
                        restantes == null -> gasto
                        restantes <= 1 -> null
                        else -> gasto.copy(cuotasRestantes = restantes - 1)
                    }
                }
            }
        }
        val siguiente = datos.mesAbierto.plusMonths(1)
        val meses = datos.meses.filterNot { it.mes == datos.mesAbierto || it.mes == siguiente } +
            foto + RegistroMes(siguiente)
        return datos.copy(
            gastos = gastosSiguientes,
            metas = p.metas, // ya traen sumados los aportes del mes
            mesAbierto = siguiente,
            meses = meses.sortedBy { it.mes },
        )
    }

    // ---------- Ayudas internas ----------

    private fun conRegistroAbierto(datos: DatosApp, cambio: (RegistroMes) -> RegistroMes): DatosApp {
        val nuevo = cambio(datos.registroAbierto)
        val otros = datos.meses.filterNot { it.mes == datos.mesAbierto }
        return datos.copy(meses = (otros + nuevo).sortedBy { it.mes })
    }
}
