package com.cuentasclaras.app.data.repository

import com.cuentasclaras.app.domain.model.DatosApp
import kotlinx.coroutines.flow.StateFlow

/**
 * Contrato para leer y cambiar los datos (como un @Repository de Spring).
 * Las pantallas solo conocen esta interfaz, no cómo se guardan los datos.
 */
interface CuentasRepository {

    /** Datos actuales; null mientras se cargan la primera vez. */
    val datos: StateFlow<DatosApp?>

    /** Lee los datos guardados (o crea los iniciales). Seguro de llamar varias veces. */
    suspend fun cargar()

    /** Aplica un cambio a los datos y lo guarda. */
    suspend fun actualizar(cambio: (DatosApp) -> DatosApp)

    /** Reemplaza todos los datos (al restaurar una copia de seguridad). */
    suspend fun reemplazar(nuevos: DatosApp)
}
