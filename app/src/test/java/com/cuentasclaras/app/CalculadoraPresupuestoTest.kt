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
        assertEquals(1_212_000L, CalculadoraPresupuesto.totalGastos(presupuesto))
    }

    @Test
    fun disponible() {
        assertEquals(1_288_000L, CalculadoraPresupuesto.disponible(presupuesto))
    }

    @Test
    fun ahorroEsEl60PorCiento() {
        val ahorro = presupuesto.distribucion.first()
        assertEquals(772_800L, CalculadoraPresupuesto.montoDestino(presupuesto, ahorro))
    }

    @Test
    fun pagadoYPendiente() {
        assertEquals(750_000L, CalculadoraPresupuesto.totalPagado(presupuesto))
        assertEquals(462_000L, CalculadoraPresupuesto.totalPendiente(presupuesto))
    }

    @Test
    fun metaMotoFaltanTresMeses() {
        val moto = presupuesto.metas.first()
        assertEquals(1_681_600L, CalculadoraPresupuesto.faltaMeta(moto))
        assertEquals(3, CalculadoraPresupuesto.mesesRestantes(moto))
    }

    @Test
    fun sinAporteMensualNoHayMesesRestantes() {
        val viaje = MetaAhorro(2, "Viaje", 1_000_000, 0, 0)
        assertNull(CalculadoraPresupuesto.mesesRestantes(viaje))
    }
}