package com.cuentasclaras.app

import android.app.Application
import com.cuentasclaras.app.di.AppContainer
import com.cuentasclaras.app.recordatorios.Recordatorios

/** Se crea una sola vez al abrir la app, antes que cualquier pantalla. */
class CuentasClarasApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        Recordatorios.crearCanal(this)
    }
}
