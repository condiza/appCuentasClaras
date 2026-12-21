package com.cuentasclaras.app

import com.cuentasclaras.app.data.DatosEjemplo
import com.cuentasclaras.app.domain.GestorMeses
import com.cuentasclaras.app.domain.model.EstadoMes
import com.cuentasclaras.app.domain.model.Gasto
import com.cuentasclaras.app.domain.model.TipoGasto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

/** Pruebas de la lógica de meses: pagos, aportes, gastos y cierre de mes. */
class GestorMesesTest {

    private val octubre = YearMonth.of(2026, 10)
    private val inicial = DatosEjemplo.datosIniciales(octubre)

    @Test
    fun alternarPagoMarcaYDesmarca() {
        val marcado = GestorMeses.alternarPago(inicial, 1)
        assertTrue(1L in GestorMeses.presupuestoAbierto(marcado).pagados)
        val desmarcado = GestorMeses.alternarPago(marcado, 1)
        assertFalse(1L in GestorMeses.presupuestoAbierto(desmarcado).pagados)
    }

    @Test
    fun aporteSumaALaMetaDelMes() {
        val conAporte = GestorMeses.alternarAporte(inicial, 1)
        val viaje = GestorMeses.presupuestoAbierto(conAporte).metas.first()
        assertEquals(1_200_000L + 600_000L, viaje.acumulado)
    }

    @Test
    fun guardarGastoNuevoLeAsignaId() {
        val datos = GestorMeses.guardarGasto(inicial, Gasto(0, "Gimnasio", 90_000, TipoGasto.FIJO))
        val nuevo = datos.gastos.last()
        assertEquals("Gimnasio", nuevo.nombre)
        assertEquals(inicial.siguienteId, nuevo.id)
        assertEquals(inicial.siguienteId + 1, datos.siguienteId)
    }

    @Test
    fun eliminarGastoQuitaTambienSuPago() {
        val pagado = GestorMeses.alternarPago(inicial, 5)
        val sinGasto = GestorMeses.eliminarGasto(pagado, 5)
        assertNull(sinGasto.gastos.firstOrNull { it.id == 5L })
        assertFalse(5L in sinGasto.registroAbierto.pagados)
    }

    @Test
    fun cerrarMesAbreElSiguienteYGuardaLaFoto() {
        var datos = GestorMeses.alternarPago(inicial, 1)
        datos = GestorMeses.alternarAporte(datos, 1)
        val cerrado = GestorMeses.cerrarMes(datos)

        assertEquals(octubre.plusMonths(1), cerrado.mesAbierto)
        assertEquals(EstadoMes.CERRADO, GestorMeses.estadoDe(cerrado, octubre))

        val foto = GestorMeses.presupuestoDe(cerrado, octubre)
        assertNotNull(foto)
        assertTrue(foto!!.cerrado)
        assertTrue(1L in foto.pagados)

        // El mes nuevo empieza sin pagos y la meta ya tiene sumado el aporte.
        val noviembre = GestorMeses.presupuestoAbierto(cerrado)
        assertTrue(noviembre.pagados.isEmpty())
        assertEquals(1_200_000L + 600_000L, noviembre.metas.first().acumulado)
    }

    @Test
    fun cerrarMesDescuentaCuotasYRetiraOcasionales() {
        var datos = GestorMeses.guardarGasto(inicial, Gasto(0, "Regalo", 50_000, TipoGasto.OCASIONAL))
        datos = GestorMeses.guardarGasto(datos, Gasto(0, "Portátil", 80_000, TipoGasto.CUOTAS, cuotasRestantes = 2))
        datos = GestorMeses.marcarUltimaCuota(datos, 2) // "Celular nuevo" termina este mes

        val cerrado = GestorMeses.cerrarMes(datos)
        val nombres = cerrado.gastos.map { it.nombre }

        assertFalse("Regalo" in nombres)
        assertFalse("Celular nuevo" in nombres)
        assertEquals(1, cerrado.gastos.first { it.nombre == "Portátil" }.cuotasRestantes)
        assertTrue("Arriendo" in nombres)
    }

    @Test
    fun recordatorioSoloParaPagosDeHoySinPagar() {
        var datos = GestorMeses.guardarGasto(inicial, inicial.gastos[0].copy(diaPago = 15))
        datos = GestorMeses.guardarGasto(datos, inicial.gastos[1].copy(diaPago = 15))
        datos = GestorMeses.alternarPago(datos, 2)

        val hoy = GestorMeses.pagosQueVencen(datos, LocalDate.of(2026, 10, 15))
        assertEquals(listOf(1L), hoy.map { it.id })
        assertTrue(GestorMeses.pagosQueVencen(datos, LocalDate.of(2026, 10, 14)).isEmpty())
    }

    @Test
    fun diaDePago31AvisaElUltimoDiaDeMesesCortos() {
        val noviembre = YearMonth.of(2026, 11)
        val datos = DatosEjemplo.datosIniciales(noviembre).let {
            GestorMeses.guardarGasto(it, it.gastos[0].copy(diaPago = 31))
        }
        val avisos = GestorMeses.pagosQueVencen(datos, LocalDate.of(2026, 11, 30))
        assertEquals(1, avisos.size)
    }
}
