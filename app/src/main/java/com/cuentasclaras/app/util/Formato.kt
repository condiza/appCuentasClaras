package com.cuentasclaras.app.util

import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

/** Formatos de texto para mostrar en pantalla. */
object Formato {

    private val localeCo: Locale = Locale.forLanguageTag("es-CO")
    private val formatoMes: DateTimeFormatter =
        DateTimeFormatter.ofPattern("MMMM yyyy", localeCo)
    private val formatoMesSolo: DateTimeFormatter =
        DateTimeFormatter.ofPattern("MMMM", localeCo)

    /** 1500000 -> "$1.500.000" */
    fun moneda(valor: Long): String {
        val signo = if (valor < 0) "-" else ""
        return "$signo\$${miles(abs(valor).toString())}"
    }

    /** "1500000" -> "1.500.000" (solo dígitos). */
    fun miles(digitos: String): String =
        digitos.reversed().chunked(3).joinToString(".").reversed()

    /** 0.58f -> "58%" */
    fun porcentaje(fraccion: Float): String = "${(fraccion * 100).roundToInt()}%"

    /**
     * Parte del ahorro en centésimas de por ciento -> texto.
     * 3600 -> "36%", 3650 -> "36,5%", 3598 -> "35,98%"
     */
    fun parte(centesimas: Int): String {
        val entero = centesimas / 100
        val resto = centesimas % 100
        return when {
            resto == 0 -> "$entero%"
            resto % 10 == 0 -> "$entero,${resto / 10}%"
            else -> "$entero,${resto.toString().padStart(2, '0')}%"
        }
    }

    /**
     * Texto que escribe el usuario para un porcentaje -> centésimas de %.
     * "10" -> 1000, "2,5" -> 250, "2.75" -> 275. Vacío -> 0. Inválido -> null.
     */
    fun aCentesimas(texto: String): Int? {
        val limpio = texto.trim().replace('.', ',')
        if (limpio.isEmpty()) return 0
        val partes = limpio.split(',')
        if (partes.size > 2) return null
        val entero = partes[0].ifEmpty { "0" }.toIntOrNull() ?: return null
        val decimales = partes.getOrElse(1) { "" }
        if (decimales.length > 2 || decimales.any { !it.isDigit() }) return null
        val fraccion = decimales.padEnd(2, '0').toInt()
        return entero * 100 + fraccion
    }

    /** Deja escribir un porcentaje: dígitos y una sola coma con hasta 2 decimales. */
    fun soloPorcentaje(texto: String): String {
        val conComa = texto.replace('.', ',').filter { it.isDigit() || it == ',' }
        val indice = conComa.indexOf(',')
        if (indice < 0) return conComa.take(3)
        val entero = conComa.substring(0, indice).take(3)
        val decimales = conComa.substring(indice + 1).filter { it.isDigit() }.take(2)
        return "$entero,$decimales"
    }

    /** Centésimas de % -> texto editable sin el símbolo: 1000 -> "10", 250 -> "2,5". */
    fun textoCentesimas(centesimas: Int): String = parte(centesimas).removeSuffix("%")

    /** LocalDate(2026, 12, 21) -> "21 dic 2026" */
    fun fecha(fecha: LocalDate): String =
        "${fecha.dayOfMonth} ${mesCorto(YearMonth.from(fecha)).lowercase(localeCo)} ${fecha.year}"

    /** YearMonth(2026, 10) -> "Octubre 2026" */
    fun tituloMes(mes: YearMonth): String =
        formatoMes.format(mes).replaceFirstChar { it.titlecase(localeCo) }

    /** YearMonth(2026, 10) -> "octubre" */
    fun nombreMes(mes: YearMonth): String = formatoMesSolo.format(mes)

    /** YearMonth(2026, 10) -> "Oct" */
    fun mesCorto(mes: YearMonth): String =
        nombreMes(mes).take(3).replaceFirstChar { it.titlecase(localeCo) }

    /** Deja solo dígitos, sin ceros a la izquierda y con máximo 12 cifras. */
    fun soloDigitos(texto: String, maximo: Int = 12): String =
        texto.filter { it.isDigit() }.trimStart('0').take(maximo)

    /** "1288000" -> 1288000L; vacío o inválido -> null. */
    fun aNumero(digitos: String): Long? = digitos.filter { it.isDigit() }.toLongOrNull()
}
