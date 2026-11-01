package com.cuentasclaras.app.domain.model

import java.time.YearMonth;

enum class TipoGasto { FIJO, CUOTAS, OCASIONAL }

data class Gasto(
    val id: Long,
    val nombre: String,
    val valor: Long,
    val tipo: TipoGasto,
    val cuotasRestantes: Int? = null,
    val diaPago: Int? = null,
)

enum class TipoDestino { AHORRO, RECREACION, IMPREVISTOS, OTRO }

data class Destino(
    val id: Long,
    val nombre: String,
    val porcentaje: Int,
    val tipo: TipoDestino
)

data class MetaAhorro(
    val id: Long,
    val nombre: String,
    val montoObjetivo: Long,
    val aporteMensual: Long,
    val acumulado: Long,
)

data class Presupuesto(
    val mes: YearMonth,
    val ingreso: Long,
    val gastos: List<Gasto>,
    val pagados: Set<Long>,
    val distribucion: List<Destino>,
    val metas: List<MetaAhorro>,
)
