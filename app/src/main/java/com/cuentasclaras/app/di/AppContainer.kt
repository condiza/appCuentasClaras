package com.cuentasclaras.app.di

import android.content.Context
import com.cuentasclaras.app.data.DatosIniciales
import com.cuentasclaras.app.data.local.AlmacenLocal
import com.cuentasclaras.app.data.repository.CuentasRepository
import com.cuentasclaras.app.data.repository.CuentasRepositoryLocal
import java.time.YearMonth

/**
 * Inyección de dependencias manual: aquí se crean los objetos compartidos,
 * como hace el contenedor de Spring con los @Bean.
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    val repositorio: CuentasRepository by lazy {
        CuentasRepositoryLocal(
            almacen = AlmacenLocal(appContext),
            datosIniciales = { DatosIniciales.nuevos(YearMonth.now()) },
        )
    }
}
