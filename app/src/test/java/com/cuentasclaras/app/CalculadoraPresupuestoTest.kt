package com.cuentasclaras.app

import com.cuentasclaras.app.data.DatosEjemplo
import org.junit.Assert.assertNull
import com.cuentasclaras.app.domain.CalculadoraPresupuesto
import com.cuentasclaras.app.domain.model.MetaAhorro
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.YearMonth

class CalculadoraPresupuestoTest {

    private val presupuesto = DatosEjemplo
        .presupuesto(YearMonth.of(2026, 10))
        .copy(pagados = setOf(1L, 2L, 3L))

    @Test
    fun totalGastos() {
        assertEquals(2_000_000L, CalculadoraPresupuesto.totalGastos(presupuesto))
    }

    @Test
    fun disponible() {
        assertEquals(1_000_000L, CalculadoraPresupuesto.disponible(presupuesto))
    }

    @Test
    fun ahorroEsEl60PorCiento() {
        val ahorro = presupuesto.distribucion.first()
        assertEquals(600_000L, CalculadoraPresupuesto.montoDestino(presupuesto, ahorro))
    }

    @Test
    fun pagadoYPendiente() {
        assertEquals(1_300_000L, CalculadoraPresupuesto.totalPagado(presupuesto))
        assertEquals(700_000L, CalculadoraPresupuesto.totalPendiente(presupuesto))
    }

    @Test
    fun metaViajeFaltanTresMeses() {
        val viaje = presupuesto.metas.first()
        assertEquals(1_800_000L, CalculadoraPresupuesto.faltaMeta(viaje))
        assertEquals(3, CalculadoraPresupuesto.mesesRestantes(presupuesto, viaje))
    }

    @Test
    fun sinAporteMensualNoHayMesesRestantes() {
        val casa = MetaAhorro(2, "Casa", 1_000_000, 0, 0)
        assertNull(CalculadoraPresupuesto.mesesRestantes(presupuesto, casa))
    }
}