package com.cuentasclaras.app.domain

import com.cuentasclaras.app.domain.model.Abono
import com.cuentasclaras.app.domain.model.DatosApp
import com.cuentasclaras.app.domain.model.Prestamo
import java.time.LocalDate

/**
 * Operaciones sobre los préstamos. Igual que [GestorMeses]: funciones puras
 * que reciben los datos y devuelven unos nuevos.
 */
object GestorPrestamos {

    /** Crea el préstamo si su id es 0, o reemplaza el existente (conserva sus abonos). */
    fun guardarPrestamo(datos: DatosApp, prestamo: Prestamo): DatosApp =
        if (prestamo.id <= 0L) {
            val nuevo = prestamo.copy(id = datos.siguienteId)
            datos.copy(prestamos = datos.prestamos + nuevo, siguienteId = datos.siguienteId + 1)
        } else {
            datos.copy(
                prestamos = datos.prestamos.map { actual ->
                    if (actual.id == prestamo.id) prestamo.copy(abonos = actual.abonos) else actual
                },
            )
        }

    fun eliminarPrestamo(datos: DatosApp, prestamoId: Long): DatosApp =
        datos.copy(prestamos = datos.prestamos.filterNot { it.id == prestamoId })

    /**
     * Registra un abono. Nunca deja abonar más de lo que falta: si el monto
     * es mayor que el saldo, se guarda solo el saldo.
     */
    fun registrarAbono(datos: DatosApp, prestamoId: Long, monto: Long, fecha: LocalDate): DatosApp {
        val prestamo = datos.prestamos.firstOrNull { it.id == prestamoId } ?: return datos
        val valor = minOf(monto, CalculadoraPrestamos.saldo(prestamo))
        if (valor <= 0L) return datos
        val abono = Abono(id = datos.siguienteId, fecha = fecha, monto = valor)
        return datos.copy(
            prestamos = datos.prestamos.map { if (it.id == prestamoId) it.copy(abonos = it.abonos + abono) else it },
            siguienteId = datos.siguienteId + 1,
        )
    }

    fun eliminarAbono(datos: DatosApp, prestamoId: Long, abonoId: Long): DatosApp =
        datos.copy(
            prestamos = datos.prestamos.map { p ->
                if (p.id == prestamoId) p.copy(abonos = p.abonos.filterNot { it.id == abonoId }) else p
            },
        )
}
