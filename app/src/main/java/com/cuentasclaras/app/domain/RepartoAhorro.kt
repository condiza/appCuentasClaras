package com.cuentasclaras.app.domain

import com.cuentasclaras.app.domain.model.PARTE_TOTAL

/**
 * Reglas para repartir el ahorro del mes entre varias metas.
 * Un reparto es "id de meta -> parte" en centésimas de por ciento (10000 = 100 %).
 * La suma nunca pasa de 100 %; lo que sobra queda como ahorro libre.
 */
object RepartoAhorro {

    fun total(reparto: Map<Long, Int>): Int = reparto.values.sum()

    /**
     * Le pone [parte] a la meta [id]. Si con eso el total se pasa de 100 %,
     * baja las demás metas en proporción a lo que tenía cada una.
     */
    fun ajustar(reparto: Map<Long, Int>, id: Long, parte: Int): Map<Long, Int> {
        val nueva = parte.coerceIn(0, PARTE_TOTAL)
        val otras = reparto.filterKeys { it != id }
        val espacio = PARTE_TOTAL - nueva
        val sumaOtras = otras.values.sum()
        val otrasAjustadas = if (sumaOtras <= espacio) {
            otras
        } else {
            otras.mapValues { (_, valor) -> (valor.toLong() * espacio / sumaOtras).toInt() }
        }
        // Mantiene el orden original de las metas.
        return reparto.keys.associateWith { clave -> if (clave == id) nueva else otrasAjustadas.getValue(clave) } +
            (id to nueva)
    }

    /**
     * Reparto sugerido al crear una meta nueva: le da una parte igual a la de
     * cada meta (redondeada a 1 %) y baja las demás en proporción si hace falta.
     */
    fun conNuevaMeta(actual: Map<Long, Int>, idNueva: Long): Map<Long, Int> {
        val cantidad = actual.size + 1
        val sugerida = PARTE_TOTAL / cantidad / 100 * 100
        return ajustar(actual + (idNueva to 0), idNueva, sugerida)
    }
}
