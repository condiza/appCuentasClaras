package com.cuentasclaras.app.domain

import com.cuentasclaras.app.domain.model.Prestamo

/**
 * Cálculos de los préstamos. El interés se cobra una sola vez sobre lo prestado:
 * 100.000 al 10 % -> deben devolver 110.000, en una o en varias cuotas.
 */
object CalculadoraPrestamos {

    /** Interés en pesos (redondeado al peso). */
    fun interesEnPesos(p: Prestamo): Long = (p.monto * p.interes + 5_000) / 10_000

    /** Lo que deben devolver: prestado + interés. */
    fun totalADevolver(p: Prestamo): Long = p.monto + interesEnPesos(p)

    /** Lo que ya te han pagado. */
    fun abonado(p: Prestamo): Long = p.abonos.sumOf { it.monto }

    /** Lo que falta por pagarte. */
    fun saldo(p: Prestamo): Long = maxOf(0L, totalADevolver(p) - abonado(p))

    fun estaPagado(p: Prestamo): Boolean = saldo(p) == 0L

    fun fraccionPagada(p: Prestamo): Float {
        val total = totalADevolver(p)
        return if (total <= 0L) 1f else (abonado(p).toFloat() / total).coerceIn(0f, 1f)
    }

    /** Valor de cada cuota (redondeado hacia arriba). Null si no es a cuotas. */
    fun valorCuota(p: Prestamo): Long? {
        val cuotas = p.cuotas?.takeIf { it > 0 } ?: return null
        val total = totalADevolver(p)
        return (total + cuotas - 1) / cuotas
    }

    /** Cuántas cuotas completas cubren los abonos hechos. Null si no es a cuotas. */
    fun cuotasCubiertas(p: Prestamo): Int? {
        val cuotas = p.cuotas?.takeIf { it > 0 } ?: return null
        if (estaPagado(p)) return cuotas
        val valor = valorCuota(p) ?: return null
        return (abonado(p) / valor).toInt().coerceAtMost(cuotas)
    }

    // ---------- Totales de todos los préstamos ----------

    /** Lo prestado en los préstamos que aún no te pagan del todo. */
    fun prestadoActivo(prestamos: List<Prestamo>): Long =
        prestamos.filterNot { estaPagado(it) }.sumOf { it.monto }

    /** Todo lo que aún te deben (con intereses). */
    fun porCobrar(prestamos: List<Prestamo>): Long = prestamos.sumOf { saldo(it) }

    /** Todo lo que ya te han devuelto. */
    fun cobrado(prestamos: List<Prestamo>): Long = prestamos.sumOf { abonado(it) }
}
