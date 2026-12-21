package com.cuentasclaras.app.data

import com.cuentasclaras.app.domain.model.DatosApp
import com.cuentasclaras.app.domain.model.Destino
import com.cuentasclaras.app.domain.model.Gasto
import com.cuentasclaras.app.domain.model.IconoMeta
import com.cuentasclaras.app.domain.model.MetaAhorro
import com.cuentasclaras.app.domain.model.PARTE_TOTAL
import com.cuentasclaras.app.domain.model.Presupuesto
import com.cuentasclaras.app.domain.model.RegistroMes
import com.cuentasclaras.app.domain.model.TipoDestino
import com.cuentasclaras.app.domain.model.TipoGasto
import java.time.YearMonth

/** Reparto por defecto del disponible: 60 % ahorro, 25 % recreación, 15 % imprevistos. */
val DistribucionPorDefecto = listOf(
    Destino(1, "Ahorro", 60, TipoDestino.AHORRO),
    Destino(2, "Recreación", 25, TipoDestino.RECREACION),
    Destino(3, "Imprevistos", 15, TipoDestino.IMPREVISTOS),
)

/**
 * Datos con los que arranca la app la primera vez: vacía, solo con el
 * reparto 60/25/15. La persona pone su ingreso en Ajustes y agrega sus gastos.
 */
object DatosIniciales {
    fun nuevos(mes: YearMonth): DatosApp = DatosApp(
        ingreso = 0,
        gastos = emptyList(),
        distribucion = DistribucionPorDefecto,
        metas = emptyList(),
        mesAbierto = mes,
        meses = listOf(RegistroMes(mes)),
    )
}

/**
 * Datos de EJEMPLO con números inventados. Solo se usan en las pruebas y en
 * la vista previa de Android Studio, nunca en la app instalada.
 *
 * Ingreso 3.000.000 - gastos 2.000.000 = disponible 1.000.000
 * Ahorro (60 %) = 600.000 al mes, todo para la única meta (Viaje).
 */
object DatosEjemplo {

    private val gastos = listOf(
        Gasto(1, "Arriendo", 900_000, TipoGasto.FIJO),
        Gasto(2, "Celular nuevo", 150_000, TipoGasto.CUOTAS),
        Gasto(3, "Crédito estudio", 250_000, TipoGasto.CUOTAS),
        Gasto(4, "Mercado", 400_000, TipoGasto.FIJO),
        Gasto(5, "Transporte", 120_000, TipoGasto.FIJO),
        Gasto(6, "Internet", 70_000, TipoGasto.FIJO),
        Gasto(7, "Gimnasio", 80_000, TipoGasto.FIJO),
        Gasto(8, "Streaming", 30_000, TipoGasto.FIJO),
    )

    private val metas = listOf(
        MetaAhorro(
            id = 1,
            nombre = "Viaje",
            montoObjetivo = 3_000_000,
            parteAhorro = PARTE_TOTAL, // única meta: recibe todo el ahorro (600.000)
            acumulado = 1_200_000,
            icono = IconoMeta.VIAJE,
            color = 0,
        ),
    )

    /** Presupuesto de un mes con los datos de ejemplo. */
    fun presupuesto(mes: YearMonth): Presupuesto = Presupuesto(
        mes = mes,
        ingreso = 3_000_000,
        gastos = gastos,
        pagados = emptySet(),
        distribucion = DistribucionPorDefecto,
        metas = metas,
    )

    /** Todos los datos de ejemplo (para pruebas y vista previa). */
    fun datosIniciales(mes: YearMonth): DatosApp = DatosApp(
        ingreso = 3_000_000,
        gastos = gastos,
        distribucion = DistribucionPorDefecto,
        metas = metas,
        mesAbierto = mes,
        meses = listOf(RegistroMes(mes)),
    )
}
