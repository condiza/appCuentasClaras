package com.cuentasclaras.app.data

import com.cuentasclaras.app.domain.model.Destino
import com.cuentasclaras.app.domain.model.Gasto
import com.cuentasclaras.app.domain.model.MetaAhorro
import com.cuentasclaras.app.domain.model.Presupuesto
import com.cuentasclaras.app.domain.model.TipoDestino
import com.cuentasclaras.app.domain.model.TipoGasto
import java.time.YearMonth

/** Datos tomados de CUENTASMENSUALES.xlsx, mientras no tenemos base de datos. */
object DatosEjemplo {

    fun presupuesto(mes: YearMonth): Presupuesto = Presupuesto(
        mes = mes,
        ingreso = 2_500_000,
        gastos = listOf(
            Gasto(1, "Comida y servicios", 250_000, TipoGasto.FIJO),
            Gasto(2, "Pago tablet", 134_000, TipoGasto.CUOTAS),
            Gasto(3, "Pago banco", 366_000, TipoGasto.CUOTAS),
            Gasto(4, "Pasaje universidad", 300_000, TipoGasto.FIJO),
            Gasto(5, "Crunchyroll", 16_900, TipoGasto.FIJO),
            Gasto(6, "Claude", 100_000, TipoGasto.FIJO),
            Gasto(7, "Pago TV", 35_000, TipoGasto.FIJO),
            Gasto(8, "YT Music", 10_100, TipoGasto.FIJO),
        ),
        pagados = emptySet(),
        distribucion = listOf(
            Destino(1, "Ahorro", 60, TipoDestino.AHORRO),
            Destino(2, "Recreación", 25, TipoDestino.RECREACION),
            Destino(3, "Imprevistos", 15, TipoDestino.IMPREVISTOS),
        ),
        metas = listOf(
            MetaAhorro(
                id = 1,
                nombre = "Moto",
                montoObjetivo = 4_000_000,
                aporteMensual = 772_800,
                acumulado = 2_318_400,
            ),
        ),
    )
}