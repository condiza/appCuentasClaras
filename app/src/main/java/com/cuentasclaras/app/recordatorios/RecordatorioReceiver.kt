package com.cuentasclaras.app.recordatorios

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.cuentasclaras.app.data.local.AlmacenLocal
import com.cuentasclaras.app.domain.GestorMeses
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Lo despierta la alarma diaria: revisa los pagos de hoy y muestra la notificación. */
class RecordatorioReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val pendiente = goAsync()
        val app = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val datos = AlmacenLocal(app).leer()
                if (datos != null && datos.ajustes.recordatorios) {
                    Recordatorios.mostrar(app, GestorMeses.pagosQueVencen(datos, LocalDate.now()))
                }
            } catch (e: Exception) {
                // Si no se pueden leer los datos, simplemente no se avisa.
            } finally {
                pendiente.finish()
            }
        }
    }
}

/** Al reiniciar el teléfono, Android borra las alarmas: aquí se vuelven a programar. */
class ArranqueReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pendiente = goAsync()
        val app = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                if (AlmacenLocal(app).leer()?.ajustes?.recordatorios == true) Recordatorios.programar(app)
            } catch (e: Exception) {
                // Nada que hacer.
            } finally {
                pendiente.finish()
            }
        }
    }
}
