package com.cuentasclaras.app.data.repository

import android.util.Log
import com.cuentasclaras.app.data.local.AlmacenLocal
import com.cuentasclaras.app.domain.model.DatosApp
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Implementación real: mantiene los datos en memoria (StateFlow) para que la
 * pantalla reaccione al instante, y los guarda cifrados en el teléfono en
 * segundo plano después de cada cambio.
 */
class CuentasRepositoryLocal(
    private val almacen: AlmacenLocal,
    private val datosIniciales: () -> DatosApp,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) : CuentasRepository {

    private val estado = MutableStateFlow<DatosApp?>(null)
    override val datos: StateFlow<DatosApp?> = estado.asStateFlow()

    /** Evita que dos cambios al mismo tiempo se pisen entre sí. */
    private val candado = Mutex()

    override suspend fun cargar() {
        candado.withLock {
            if (estado.value != null) return
            val leidos = withContext(io) {
                try {
                    almacen.leer()
                } catch (e: Exception) {
                    // Solo el tipo de error: el mensaje podría incluir parte de los datos.
                    Log.e(TAG, "No se pudieron leer los datos (${e.javaClass.simpleName}); se apartan y se empieza de nuevo")
                    almacen.apartarDanado()
                    null
                }
            }
            val datos = leidos ?: datosIniciales()
            estado.value = datos
            if (leidos == null) guardar(datos)
        }
    }

    override suspend fun actualizar(cambio: (DatosApp) -> DatosApp) {
        candado.withLock {
            val actual = estado.value ?: return
            val nuevo = cambio(actual)
            if (nuevo == actual) return
            estado.value = nuevo
            guardar(nuevo)
        }
    }

    override suspend fun reemplazar(nuevos: DatosApp) {
        candado.withLock {
            estado.value = nuevos
            guardar(nuevos)
        }
    }

    private suspend fun guardar(datos: DatosApp) {
        withContext(io) {
            try {
                almacen.guardar(datos)
            } catch (e: Exception) {
                Log.e(TAG, "No se pudieron guardar los datos (${e.javaClass.simpleName})")
            }
        }
    }

    private companion object {
        const val TAG = "CuentasRepository"
    }
}
