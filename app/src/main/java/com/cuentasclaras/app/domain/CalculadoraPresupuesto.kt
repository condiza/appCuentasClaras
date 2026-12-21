package com.cuentasclaras.app.domain

import com.cuentasclaras.app.domain.model.Destino
import com.cuentasclaras.app.domain.model.MetaAhorro
import com.cuentasclaras.app.domain.model.PARTE_TOTAL
import com.cuentasclaras.app.domain.model.Presupuesto
import com.cuentasclaras.app.domain.model.TipoDestino

/**
 * Reglas de cálculo puras del presupuesto.
 * No dependen de Android: se prueban con JUnit.
 */
object CalculadoraPresupuesto {

    fun totalGastos(p: Presupuesto): Long = p.gastos.sumOf { it.valor }

    fun disponible(p: Presupuesto): Long = p.ingreso - totalGastos(p)

    fun totalPagado(p: Presupuesto): Long =
        p.gastos.filter { it.id in p.pagados }.sumOf { it.valor }

    fun totalPendiente(p: Presupuesto): Long = totalGastos(p) - totalPagado(p)

    fun fraccionPagada(p: Presupuesto): Float {
        val total = totalGastos(p)
        return if (total <= 0L) 0f else totalPagado(p).toFloat() / total
    }

    fun montoDestino(p: Presupuesto, destino: Destino): Long =
        maxOf(0L, disponible(p)) * destino.porcentaje / 100

    /** Pesos que le tocan al destino de ahorro este mes. */
    fun montoAhorro(p: Presupuesto): Long =
        p.distribucion.filter { it.tipo == TipoDestino.AHORRO }.sumOf { montoDestino(p, it) }

    fun faltaMeta(meta: MetaAhorro): Long =
        maxOf(0L, meta.montoObjetivo - meta.acumulado)

    fun fraccionMeta(meta: MetaAhorro): Float =
        if (meta.montoObjetivo <= 0L) 0f
        else (meta.acumulado.toFloat() / meta.montoObjetivo).coerceIn(0f, 1f)

    fun metaCumplida(meta: MetaAhorro): Boolean =
        meta.montoObjetivo > 0L && meta.acumulado >= meta.montoObjetivo

    // ---------- Reparto del ahorro entre metas ----------

    /** Lo que la meta llevaba antes de este mes (sin el aporte marcado en el mes). */
    private fun acumuladoPrevio(p: Presupuesto, meta: MetaAhorro): Long =
        meta.acumulado - (p.aportes[meta.id] ?: 0L)

    /** Metas que aún reciben ahorro: las que no estaban cumplidas al empezar el mes. */
    fun metasActivas(p: Presupuesto): List<MetaAhorro> =
        p.metas.filter { it.montoObjetivo <= 0L || acumuladoPrevio(p, it) < it.montoObjetivo }

    /**
     * Parte del ahorro que le toca a la meta este mes (centésimas de %).
     * - Única meta activa: todo el ahorro (100 %).
     * - Varias: la parte que eligió el usuario.
     * - Cumplida: nada.
     */
    fun parteDeMeta(p: Presupuesto, meta: MetaAhorro): Int {
        val activas = metasActivas(p)
        if (activas.none { it.id == meta.id }) return 0
        return if (activas.size == 1) PARTE_TOTAL else meta.parteAhorro.coerceIn(0, PARTE_TOTAL)
    }

    /** Pesos que equivalen a una parte del ahorro del mes. */
    fun montoDeParte(p: Presupuesto, parte: Int): Long = montoAhorro(p) * parte / PARTE_TOTAL

    /** Parte del ahorro (centésimas de %) que equivale a un valor en pesos. */
    fun parteDeMonto(p: Presupuesto, monto: Long): Int {
        val ahorro = montoAhorro(p)
        if (ahorro <= 0L) return 0
        return ((monto * PARTE_TOTAL + ahorro / 2) / ahorro).toInt().coerceIn(0, PARTE_TOTAL)
    }

    /**
     * Aporte del mes a la meta. Si ya se marcó, es lo marcado; si no, su parte
     * del ahorro, sin pasarse de lo que le falta.
     */
    fun aporteDelMes(p: Presupuesto, meta: MetaAhorro): Long {
        p.aportes[meta.id]?.let { return it }
        val falta = maxOf(0L, meta.montoObjetivo - acumuladoPrevio(p, meta))
        return minOf(montoDeParte(p, parteDeMeta(p, meta)), falta)
    }

    /** Meses que faltan para cumplir la meta con su parte actual del ahorro. Null = sin aporte. */
    fun mesesRestantes(p: Presupuesto, meta: MetaAhorro): Int? {
        if (metaCumplida(meta)) return 0
        val mensual = montoDeParte(p, parteDeMeta(p, meta))
        return mesesParaMeta(faltaMeta(meta), mensual)
    }

    /** Meses para juntar [falta] aportando [mensual] cada mes (redondeado hacia arriba). */
    fun mesesParaMeta(falta: Long, mensual: Long): Int? {
        if (falta <= 0L) return 0
        if (mensual <= 0L) return null
        return ((falta + mensual - 1) / mensual).toInt()
    }

    /** Suma de los aportes del mes a todas las metas. */
    fun aportesPlaneados(p: Presupuesto): Long = p.metas.sumOf { aporteDelMes(p, it) }

    /** Parte del ahorro (centésimas de %) que no está asignada a ninguna meta. */
    fun parteSinAsignar(p: Presupuesto): Int =
        PARTE_TOTAL - metasActivas(p).sumOf { parteDeMeta(p, it) }

    /** Ahorro del mes que no va a ninguna meta. */
    fun ahorroLibre(p: Presupuesto): Long = montoAhorro(p) - aportesPlaneados(p)
}
