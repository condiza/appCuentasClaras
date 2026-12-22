package com.cuentasclaras.app.domain.model

import java.time.LocalDate
import java.time.YearMonth

/*
 * Modelos del dominio: describen el negocio (gastos, metas, meses) sin saber
 * nada de pantallas ni de cómo se guardan. El dinero va en pesos enteros (Long).
 */

enum class TipoGasto { FIJO, CUOTAS, OCASIONAL }

data class Gasto(
    val id: Long,
    val nombre: String,
    val valor: Long,
    val tipo: TipoGasto,
    /** Solo para CUOTAS: cuántas faltan contando la del mes actual. Null = sin límite. */
    val cuotasRestantes: Int? = null,
    /** Día del mes en que se paga (1 a 31), para los recordatorios. */
    val diaPago: Int? = null,
)

enum class TipoDestino { AHORRO, RECREACION, IMPREVISTOS, OTRO }

/** Un destino del dinero disponible, por ejemplo "Ahorro 60 %". */
data class Destino(
    val id: Long,
    val nombre: String,
    val porcentaje: Int,
    val tipo: TipoDestino,
)

/** 100 % expresado en centésimas de por ciento (ver [MetaAhorro.parteAhorro]). */
const val PARTE_TOTAL = 10_000

/** Ícono que se muestra en cada meta de ahorro. */
enum class IconoMeta { AHORRO, MOTO, VIAJE, CASA, TECNOLOGIA, ESTUDIO, REGALO }

data class MetaAhorro(
    val id: Long,
    val nombre: String,
    val montoObjetivo: Long,
    /**
     * Qué parte del ahorro del mes va a esta meta, en centésimas de por ciento
     * (10000 = 100 %, 3650 = 36,5 %). El aporte en pesos se calcula cada mes con
     * el ahorro real, así sube solo cuando terminan las cuotas o baja si entra un gasto.
     * Si es la única meta activa, recibe todo el ahorro sin importar este valor.
     */
    val parteAhorro: Int,
    /** Lo ahorrado en meses ya cerrados (más lo que ya tenías al crear la meta). */
    val acumulado: Long,
    val icono: IconoMeta = IconoMeta.AHORRO,
    /** Índice de la paleta de colores de metas (0 a 3). */
    val color: Int = 0,
)

/** Todo lo que se necesita para calcular y mostrar un mes. */
data class Presupuesto(
    val mes: YearMonth,
    val ingreso: Long,
    val gastos: List<Gasto>,
    val pagados: Set<Long>,
    val distribucion: List<Destino>,
    val metas: List<MetaAhorro>,
    /** Aportes a metas hechos en este mes: id de la meta -> monto. */
    val aportes: Map<Long, Long> = emptyMap(),
    /** true si el mes ya se cerró y solo se puede consultar. */
    val cerrado: Boolean = false,
)

/**
 * Lo que se guarda de cada mes.
 * - Mes abierto: solo pagados y aportes (lo demás sale de [DatosApp]).
 * - Mes cerrado: además una "foto" de ingreso, gastos, distribución y metas.
 */
data class RegistroMes(
    val mes: YearMonth,
    val pagados: Set<Long> = emptySet(),
    val aportes: Map<Long, Long> = emptyMap(),
    val cerrado: Boolean = false,
    val ingreso: Long = 0,
    val gastos: List<Gasto> = emptyList(),
    val distribucion: List<Destino> = emptyList(),
    val metas: List<MetaAhorro> = emptyList(),
)

/** Un pago que te hace la persona a la que le prestaste. */
data class Abono(
    val id: Long,
    val fecha: LocalDate,
    val monto: Long,
)

/**
 * Dinero que le prestaste a alguien. Es solo un registro: no cambia el
 * disponible ni el ahorro del mes.
 */
data class Prestamo(
    val id: Long,
    /** A quién o para qué (ej. "Juan - arreglo moto"). */
    val nombre: String,
    /** Lo que prestaste. */
    val monto: Long,
    /** Interés cobrado una sola vez sobre el monto, en centésimas de % (1000 = 10 %). */
    val interes: Int = 0,
    /** En cuántas cuotas lo van a devolver. Null = sin cuotas. */
    val cuotas: Int? = null,
    val fecha: LocalDate,
    val abonos: List<Abono> = emptyList(),
)

enum class ModoTema { SISTEMA, CLARO, OSCURO }

data class Ajustes(
    val tema: ModoTema = ModoTema.SISTEMA,
    val bloqueo: Boolean = false,
    val recordatorios: Boolean = false,
    /** true cuando ya se vieron las pantallas de bienvenida. */
    val bienvenidaVista: Boolean = false,
    /** Tips de cada pestaña que ya se cerraron con "Entendido". */
    val tipsVistos: Set<String> = emptySet(),
)

/** Todos los datos de la app. Es lo que se guarda cifrado en el teléfono. */
data class DatosApp(
    val ingreso: Long,
    /** Gastos activos del mes abierto: fijos, en cuotas y ocasionales de este mes. */
    val gastos: List<Gasto>,
    val distribucion: List<Destino>,
    val metas: List<MetaAhorro>,
    val mesAbierto: YearMonth,
    /** Historial: meses cerrados más el registro del mes abierto. */
    val meses: List<RegistroMes>,
    val ajustes: Ajustes = Ajustes(),
    /** Siguiente id libre para gastos, metas, préstamos y abonos nuevos. */
    val siguienteId: Long = 1000,
    /** Préstamos que hiciste a otras personas (no dependen del mes). */
    val prestamos: List<Prestamo> = emptyList(),
) {
    val registroAbierto: RegistroMes
        get() = meses.firstOrNull { it.mes == mesAbierto } ?: RegistroMes(mesAbierto)
}

/** En qué situación está un mes del calendario. */
enum class EstadoMes { CERRADO, ABIERTO, FUTURO, SIN_DATOS }
