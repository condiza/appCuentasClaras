package com.cuentasclaras.app.domain

import com.cuentasclaras.app.domain.model.Destino
import com.cuentasclaras.app.domain.model.MetaAhorro
import com.cuentasclaras.app.domain.model.Presupuesto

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

    fun faltaMeta(meta: MetaAhorro): Long =
        maxOf(0L, meta.montoObjetivo - meta.acumulado)

    fun mesesRestantes(meta: MetaAhorro): Int? {
        if (meta.aporteMensual <= 0L) return null
        val falta = faltaMeta(meta)
        return ((falta + meta.aporteMensual - 1) / meta.aporteMensual).toInt()
    }
}