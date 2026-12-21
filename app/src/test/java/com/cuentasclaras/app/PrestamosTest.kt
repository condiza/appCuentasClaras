package com.cuentasclaras.app

import com.cuentasclaras.app.data.DatosEjemplo
import com.cuentasclaras.app.domain.CalculadoraPrestamos
import com.cuentasclaras.app.domain.GestorMeses
import com.cuentasclaras.app.domain.GestorPrestamos
import com.cuentasclaras.app.domain.model.Prestamo
import com.cuentasclaras.app.util.Formato
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

/** Préstamos: interés único, cuotas, abonos y que no toquen el presupuesto. */
class PrestamosTest {

    private val hoy = LocalDate.of(2026, 12, 21)
    private val inicial = DatosEjemplo.datosIniciales(YearMonth.of(2026, 12))
    private val juan = Prestamo(0, "Juan", monto = 100_000, interes = 1_000, cuotas = 3, fecha = hoy)

    private fun conJuan() = GestorPrestamos.guardarPrestamo(inicial, juan)

    @Test
    fun interesDel10PorCientoDevuelve110Mil() {
        assertEquals(10_000L, CalculadoraPrestamos.interesEnPesos(juan))
        assertEquals(110_000L, CalculadoraPrestamos.totalADevolver(juan))
    }

    @Test
    fun interesConDecimales() {
        val p = juan.copy(interes = 250) // 2,5 %
        assertEquals(102_500L, CalculadoraPrestamos.totalADevolver(p))
    }

    @Test
    fun cuotasSeRedondeanHaciaArriba() {
        assertEquals(36_667L, CalculadoraPrestamos.valorCuota(juan))
        assertNull(CalculadoraPrestamos.valorCuota(juan.copy(cuotas = null)))
    }

    @Test
    fun abonosBajanElSaldoYCuentanCuotas() {
        val id = conJuan().prestamos.first().id
        val datos = GestorPrestamos.registrarAbono(conJuan(), id, 40_000, hoy)
        val p = datos.prestamos.first()
        assertEquals(70_000L, CalculadoraPrestamos.saldo(p))
        assertEquals(1, CalculadoraPrestamos.cuotasCubiertas(p))
        assertFalse(CalculadoraPrestamos.estaPagado(p))
    }

    @Test
    fun noSePuedeAbonarMasDelSaldo() {
        val id = conJuan().prestamos.first().id
        val datos = GestorPrestamos.registrarAbono(conJuan(), id, 500_000, hoy)
        val p = datos.prestamos.first()
        assertEquals(110_000L, CalculadoraPrestamos.abonado(p))
        assertTrue(CalculadoraPrestamos.estaPagado(p))
        assertEquals(3, CalculadoraPrestamos.cuotasCubiertas(p))
    }

    @Test
    fun eliminarAbonoDevuelveElSaldo() {
        val id = conJuan().prestamos.first().id
        val conAbono = GestorPrestamos.registrarAbono(conJuan(), id, 40_000, hoy)
        val abonoId = conAbono.prestamos.first().abonos.first().id
        val sinAbono = GestorPrestamos.eliminarAbono(conAbono, id, abonoId)
        assertEquals(110_000L, CalculadoraPrestamos.saldo(sinAbono.prestamos.first()))
    }

    @Test
    fun editarConservaLosAbonos() {
        val id = conJuan().prestamos.first().id
        val conAbono = GestorPrestamos.registrarAbono(conJuan(), id, 40_000, hoy)
        val editado = GestorPrestamos.guardarPrestamo(conAbono, juan.copy(id = id, nombre = "Juan P."))
        assertEquals("Juan P.", editado.prestamos.first().nombre)
        assertEquals(1, editado.prestamos.first().abonos.size)
    }

    @Test
    fun prestamosNoTocanElPresupuesto() {
        val antes = GestorMeses.presupuestoAbierto(inicial)
        val despues = GestorMeses.presupuestoAbierto(conJuan())
        assertEquals(antes, despues)
    }

    @Test
    fun totalesDeTodosLosPrestamos() {
        var datos = conJuan()
        datos = GestorPrestamos.guardarPrestamo(datos, Prestamo(0, "Ana", 50_000, fecha = hoy))
        val anaId = datos.prestamos.last().id
        datos = GestorPrestamos.registrarAbono(datos, anaId, 50_000, hoy)
        assertEquals(100_000L, CalculadoraPrestamos.prestadoActivo(datos.prestamos)) // Ana ya pagó
        assertEquals(110_000L, CalculadoraPrestamos.porCobrar(datos.prestamos))
        assertEquals(50_000L, CalculadoraPrestamos.cobrado(datos.prestamos))
    }

    @Test
    fun porcentajeEscritoSeConvierte() {
        assertEquals(1_000, Formato.aCentesimas("10"))
        assertEquals(250, Formato.aCentesimas("2,5"))
        assertEquals(275, Formato.aCentesimas("2.75"))
        assertEquals(0, Formato.aCentesimas(""))
        assertNull(Formato.aCentesimas("2,555"))
        assertEquals("2,5", Formato.textoCentesimas(250))
        assertEquals("21 dic 2026", Formato.fecha(hoy))
    }
}
