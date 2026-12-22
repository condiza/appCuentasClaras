package com.cuentasclaras.app.ui.navegacion

import androidx.annotation.DrawableRes
import com.cuentasclaras.app.R

/** Las 4 pestañas de la barra inferior (Ajustes se abre con el engranaje de arriba). */
enum class Seccion(val etiqueta: String, @param:DrawableRes val icono: Int) {
    INICIO("Inicio", R.drawable.ic_inicio),
    GASTOS("Gastos", R.drawable.ic_gastos),
    METAS("Metas", R.drawable.ic_metas),
    PRESTAMOS("Préstamos", R.drawable.ic_prestamos),
}

/** Pantallas completas. La app guarda una pila de rutas para poder volver atrás. */
sealed interface Ruta {
    data class Pestana(val seccion: Seccion) : Ruta

    /** gastoId = null para crear uno nuevo. */
    data class FormularioGasto(val gastoId: Long?) : Ruta

    /** metaId = null para crear una nueva. */
    data class FormularioMeta(val metaId: Long?) : Ruta

    /** Ajustes: se abre con el engranaje del encabezado. */
    data object Ajustes : Ruta

    /** "Cómo funciona la app": las pantallas de bienvenida, abiertas desde Ajustes. */
    data object Bienvenida : Ruta

    /** Repartir el ahorro del mes entre varias metas. */
    data object RepartirAhorro : Ruta

    /** prestamoId = null para crear uno nuevo. */
    data class FormularioPrestamo(val prestamoId: Long?) : Ruta

    /** Detalle de un préstamo con sus abonos. */
    data class DetallePrestamo(val prestamoId: Long) : Ruta
}

/** Ventanas que aparecen encima de la pantalla actual. */
sealed interface Hoja {
    data class OpcionesGasto(val gastoId: Long) : Hoja
    data class EliminarGasto(val gastoId: Long) : Hoja
    data class EliminarMeta(val metaId: Long) : Hoja
    data object ElegirMes : Hoja
    data object CerrarMes : Hoja
    data object PermisoNotificaciones : Hoja
    data object CrearCopia : Hoja
    data object RestaurarCopia : Hoja
    data class RegistrarAbono(val prestamoId: Long) : Hoja
    data class EliminarPrestamo(val prestamoId: Long) : Hoja
    data class EliminarAbono(val prestamoId: Long, val abonoId: Long) : Hoja
}
