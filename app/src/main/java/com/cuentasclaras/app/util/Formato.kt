package com.cuentasclaras.app.util

import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt


object Formato {

    private val localeCo: Locale = Locale.forLanguageTag("es-CO")
    private val formatoMes: DateTimeFormatter =
        DateTimeFormatter.ofPattern("MMMM yyyy", localeCo)

    fun moneda(valor: Long): String {
        val signo = if (valor < 0) "-" else ""
        val conPuntos = abs(valor).toString()
            .reversed()
            .chunked(3)
            .joinToString(".")
            .reversed()
        return "$signo\$$conPuntos"
    }

    fun porcentaje(fraccion: Float): String = "${(fraccion * 100).roundToInt()}%"
    fun tituloMes(mes: YearMonth): String =
        formatoMes.format(mes).replaceFirstChar { it.titlecase(localeCo) }
}