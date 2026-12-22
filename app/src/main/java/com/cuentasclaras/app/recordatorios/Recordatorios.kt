package com.cuentasclaras.app.recordatorios

import android.Manifest
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import com.cuentasclaras.app.MainActivity
import com.cuentasclaras.app.R
import com.cuentasclaras.app.domain.model.Gasto
import com.cuentasclaras.app.util.Formato
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/**
 * Recordatorios de pago sin internet: una alarma del propio teléfono despierta
 * a la app una vez al día (cerca de las 9 a. m.), revisa qué pagos vencen hoy
 * y muestra una notificación.
 */
object Recordatorios {

    private const val CANAL = "pagos"
    private const val ID_NOTIFICACION = 100
    private const val HORA = 9

    fun crearCanal(context: Context) {
        val canal = NotificationChannel(CANAL, "Recordatorios de pago", NotificationManager.IMPORTANCE_DEFAULT)
        canal.description = "Aviso el día de pago de cada gasto"
        context.getSystemService(NotificationManager::class.java)?.createNotificationChannel(canal)
    }

    /** En Android 13+ hace falta que el usuario dé permiso para mostrar notificaciones. */
    fun tienePermiso(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    fun programar(context: Context) {
        val alarmas = context.getSystemService(AlarmManager::class.java) ?: return
        val ahora = LocalDate.now()
        var proxima = ahora.atTime(LocalTime.of(HORA, 0))
        if (!proxima.isAfter(java.time.LocalDateTime.now())) proxima = proxima.plusDays(1)
        val millis = proxima.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        alarmas.setInexactRepeating(AlarmManager.RTC_WAKEUP, millis, AlarmManager.INTERVAL_DAY, intentAlarma(context))
    }

    fun cancelar(context: Context) {
        context.getSystemService(AlarmManager::class.java)?.cancel(intentAlarma(context))
    }

    fun mostrar(context: Context, gastos: List<Gasto>) {
        if (gastos.isEmpty() || !tienePermiso(context)) return
        val titulo = if (gastos.size == 1) "Hoy pagas ${gastos.first().nombre}" else "Hoy tienes ${gastos.size} pagos"
        val detalle = gastos.joinToString("\n") { "${it.nombre}: ${Formato.moneda(it.valor)}" }
        val abrirApp = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        // Con el teléfono bloqueado solo se ve esta versión, sin nombres ni montos.
        val versionPublica = Notification.Builder(context, CANAL)
            .setSmallIcon(R.drawable.ic_notificacion)
            .setContentTitle("Cuentas Claras")
            .setContentText("Tienes pagos para hoy")
            .build()
        val notificacion = Notification.Builder(context, CANAL)
            .setSmallIcon(R.drawable.ic_notificacion)
            .setContentTitle(titulo)
            .setContentText(detalle.lineSequence().first())
            .setStyle(Notification.BigTextStyle().bigText(detalle))
            .setVisibility(Notification.VISIBILITY_PRIVATE)
            .setPublicVersion(versionPublica)
            .setContentIntent(abrirApp)
            .setAutoCancel(true)
            .build()
        try {
            context.getSystemService(NotificationManager::class.java)?.notify(ID_NOTIFICACION, notificacion)
        } catch (e: SecurityException) {
            // El usuario quitó el permiso: no se muestra nada.
        }
    }

    private fun intentAlarma(context: Context): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            1,
            Intent(context, RecordatorioReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
}
