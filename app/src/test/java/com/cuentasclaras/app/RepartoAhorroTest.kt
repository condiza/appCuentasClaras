package com.cuentasclaras.app

import com.cuentasclaras.app.data.DatosEjemplo
import com.cuentasclaras.app.domain.CalculadoraPresupuesto
import com.cuentasclaras.app.domain.GestorMeses
import com.cuentasclaras.app.domain.RepartoAhorro
import com.cuentasclaras.app.domain.model.Gasto
import com.cuentasclaras.app.domain.model.MetaAhorro
import com.cuentasclaras.app.domain.model.PARTE_TOTAL
import com.cuentasclaras.app.domain.model.TipoGasto
import com.cuentasclaras.app.util.Formato
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.YearMonth

/** Reparto del ahorro del mes entre metas (datos de ejemplo: 60 % del disponible = 600.000). */
class RepartoAhorroTest {

    private val inicial = DatosEjemplo.datosIniciales(YearMonth.of(2026, 10))
    private val casa = MetaAhorro(0, "Casa", 2_000_000, parteAhorro = 2_500, acumulado = 0)

    @Test
    fun unaSolaMetaRecibeTodoElAhorro() {
        // Aunque tenga guardado un porcentaje menor, al ser la única recibe el 100 %.
        val datos = GestorMeses.repartirAhorro(inicial, mapOf(1L to 3_000))
        val p = GestorMeses.presupuestoAbierto(datos)
        val viaje = p.metas.first()
        assertEquals(PARTE_TOTAL, CalculadoraPresupuesto.parteDeMeta(p, viaje))
        assertEquals(600_000L, CalculadoraPresupuesto.aporteDelMes(p, viaje))
        assertEquals(0L, CalculadoraPresupuesto.ahorroLibre(p))
    }

    @Test
    fun variasMetasRepartenPorPorcentaje() {
        val datos = GestorMeses.guardarMeta(inicial, casa, repartoOtras = mapOf(1L to 7_500))
        val p = GestorMeses.presupuestoAbierto(datos)
        val viaje = p.metas.first { it.nombre == "Viaje" }
        val nuevaCasa = p.metas.first { it.nombre == "Casa" }
        assertEquals(450_000L, CalculadoraPresupuesto.aporteDelMes(p, viaje)) // 75 %
        assertEquals(150_000L, CalculadoraPresupuesto.aporteDelMes(p, nuevaCasa)) // 25 %
    }

    @Test
    fun sinAsignarQuedaComoAhorroLibre() {
        val datos = GestorMeses.guardarMeta(inicial, casa, repartoOtras = mapOf(1L to 5_000))
        val p = GestorMeses.presupuestoAbierto(datos)
        assertEquals(2_500, CalculadoraPresupuesto.parteSinAsignar(p))
        assertEquals(150_000L, CalculadoraPresupuesto.ahorroLibre(p))
    }

    @Test
    fun elAporteSubeCuandoTerminaUnaCuota() {
        var datos = GestorMeses.alternarAporte(inicial, 1)
        val antes = GestorMeses.presupuestoAbierto(datos).aportes.getValue(1L)
        // "Celular nuevo" (id 2) termina: el gasto sale y el ahorro sube.
        datos = GestorMeses.eliminarGasto(datos, 2)
        val despues = GestorMeses.presupuestoAbierto(datos).aportes.getValue(1L)
        assertTrue(despues > antes)
    }

    @Test
    fun elAporteBajaSiEntraUnGasto() {
        var datos = GestorMeses.alternarAporte(inicial, 1)
        datos = GestorMeses.guardarGasto(datos, Gasto(0, "Arreglo", 200_000, TipoGasto.OCASIONAL))
        // Disponible 800.000 -> ahorro 480.000, todo para la única meta.
        assertEquals(480_000L, GestorMeses.presupuestoAbierto(datos).aportes.getValue(1L))
    }

    @Test
    fun noAportaMasDeLoQueFalta() {
        val casiLista = GestorMeses.repartirAhorro(inicial, emptyMap()).let { d ->
            d.copy(metas = d.metas.map { it.copy(acumulado = 2_900_000) })
        }
        val p = GestorMeses.presupuestoAbierto(casiLista)
        assertEquals(100_000L, CalculadoraPresupuesto.aporteDelMes(p, p.metas.first()))
    }

    @Test
    fun ajustarBajaLasDemasEnProporcion() {
        val reparto = mapOf(1L to 6_000, 2L to 4_000)
        val nuevo = RepartoAhorro.ajustar(reparto + (3L to 0), 3L, 5_000)
        assertEquals(5_000, nuevo[3L])
        assertEquals(3_000, nuevo[1L])
        assertEquals(2_000, nuevo[2L])
        assertTrue(RepartoAhorro.total(nuevo) <= PARTE_TOTAL)
    }

    @Test
    fun ajustarNoTocaLasDemasSiHayEspacio() {
        val nuevo = RepartoAhorro.ajustar(mapOf(1L to 3_000, 2L to 2_000), 2L, 4_000)
        assertEquals(3_000, nuevo[1L])
        assertEquals(4_000, nuevo[2L])
    }

    @Test
    fun nuevaMetaSugiereMitadYMitad() {
        val sugerido = RepartoAhorro.conNuevaMeta(mapOf(1L to PARTE_TOTAL), -1L)
        assertEquals(5_000, sugerido[1L])
        assertEquals(5_000, sugerido[-1L])
    }

    @Test
    fun valorEscritoSeConvierteEnPorcentaje() {
        val p = GestorMeses.presupuestoAbierto(inicial)
        // 300.000 es la mitad de 600.000.
        assertEquals(5_000, CalculadoraPresupuesto.parteDeMonto(p, 300_000))
        assertEquals("50%", Formato.parte(5_000))
        assertEquals("36,5%", Formato.parte(3_650))
        assertEquals("35,98%", Formato.parte(3_598))
    }
}
