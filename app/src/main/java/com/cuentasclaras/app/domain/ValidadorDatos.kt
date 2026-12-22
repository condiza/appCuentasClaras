package com.cuentasclaras.app.domain

import com.cuentasclaras.app.domain.model.DatosApp
import com.cuentasclaras.app.domain.model.PARTE_TOTAL

/**
 * Revisa que unos datos tengan sentido antes de aceptarlos (por ejemplo al
 * restaurar una copia). Un archivo hecho a mano o dañado podría traer valores
 * que rompan la app: montos negativos, porcentajes imposibles, textos enormes
 * o miles de registros. Si algo no cuadra, se rechaza todo.
 */
object ValidadorDatos {

    /** Un billón de pesos: más que suficiente para cualquier valor real. */
    const val MONTO_MAXIMO = 1_000_000_000_000L
    const val LARGO_MAXIMO_TEXTO = 100
    const val REGISTROS_MAXIMOS = 2_000
    private const val CUOTAS_MAXIMAS = 600
    private const val INTERES_MAXIMO = 100_000 // 1000 %

    fun esValido(d: DatosApp): Boolean {
        val gastosDeTodo = d.gastos + d.meses.flatMap { it.gastos }
        val metasDeTodo = d.metas + d.meses.flatMap { it.metas }
        val textos = gastosDeTodo.map { it.nombre } + metasDeTodo.map { it.nombre } +
            d.prestamos.map { it.nombre } + d.distribucion.map { it.nombre }

        return monto(d.ingreso) &&
            d.gastos.size <= REGISTROS_MAXIMOS &&
            d.metas.size <= REGISTROS_MAXIMOS &&
            d.prestamos.size <= REGISTROS_MAXIMOS &&
            d.meses.size <= REGISTROS_MAXIMOS &&
            d.prestamos.sumOf { it.abonos.size } <= REGISTROS_MAXIMOS * 10 &&
            textos.all { it.isNotBlank() && it.length <= LARGO_MAXIMO_TEXTO } &&
            gastosDeTodo.all { g ->
                monto(g.valor) &&
                    (g.cuotasRestantes == null || g.cuotasRestantes in 1..CUOTAS_MAXIMAS) &&
                    (g.diaPago == null || g.diaPago in 1..31)
            } &&
            distribucionValida(d) &&
            metasDeTodo.all { m -> monto(m.montoObjetivo) && monto(m.acumulado) && m.parteAhorro in 0..PARTE_TOTAL } &&
            d.prestamos.all { p ->
                p.monto in 1..MONTO_MAXIMO &&
                    p.interes in 0..INTERES_MAXIMO &&
                    (p.cuotas == null || p.cuotas in 1..CUOTAS_MAXIMAS) &&
                    p.abonos.all { it.monto in 1..MONTO_MAXIMO }
            } &&
            d.meses.all { r -> r.aportes.values.all { monto(it) } && monto(r.ingreso) } &&
            idsUnicos(d) &&
            d.siguienteId > maxId(d)
    }

    private fun monto(valor: Long) = valor in 0..MONTO_MAXIMO

    private fun distribucionValida(d: DatosApp): Boolean =
        d.distribucion.isNotEmpty() &&
            d.distribucion.all { it.porcentaje in 0..100 } &&
            d.distribucion.sumOf { it.porcentaje } == 100

    /**
     * Dentro de cada lista los ids no se pueden repetir (dos gastos con el mismo id
     * se confundirían). Entre listas distintas sí pueden coincidir: los datos
     * iniciales de la versión 1.0.0 tienen el gasto 1 y la meta 1.
     */
    private fun idsUnicos(d: DatosApp): Boolean =
        sinRepetidos(d.gastos.map { it.id }) &&
            sinRepetidos(d.metas.map { it.id }) &&
            sinRepetidos(d.prestamos.map { it.id }) &&
            sinRepetidos(d.prestamos.flatMap { p -> p.abonos.map { it.id } }) &&
            sinRepetidos(d.meses.map { it.mes.toString() })

    private fun <T> sinRepetidos(lista: List<T>) = lista.size == lista.toSet().size

    private fun maxId(d: DatosApp): Long =
        (
            d.gastos.map { it.id } + d.metas.map { it.id } +
                d.prestamos.map { it.id } + d.prestamos.flatMap { p -> p.abonos.map { it.id } } + 0L
            ).max()
}
