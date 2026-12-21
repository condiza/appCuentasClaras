package com.cuentasclaras.app

import com.cuentasclaras.app.util.Formato
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.YearMonth

class FormatoTest {

    @Test
    fun monedaConPuntosDeMiles() {
        assertEquals("$1.500.000", Formato.moneda(1_500_000))
        assertEquals("$650.300", Formato.moneda(650_300))
    }

    @Test
    fun monedaSinMiles() {
        assertEquals("$500", Formato.moneda(500))
    }

    @Test
    fun monedaSinValor() {
        assertEquals("$0", Formato.moneda(0))
    }

    @Test
    fun monedaNegativa() {
        assertEquals("-\$650.300", Formato.moneda(-650300))
    }

    @Test
    fun porcentaje() {
        assertEquals("58%", Formato.porcentaje(0.58f))
    }

    @Test
    fun porcentajeMayor() {
        assertEquals("59%", Formato.porcentaje(0.586f))
    }

    @Test
    fun tituloDelMes() {
        assertEquals("Octubre 2026", Formato.tituloMes(YearMonth.of(2026, 10)))
    }
}