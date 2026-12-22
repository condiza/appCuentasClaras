package com.cuentasclaras.app.seguridad

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import androidx.activity.ComponentActivity
import androidx.annotation.RequiresApi

/**
 * Bloqueo con huella (o PIN/patrón del teléfono).
 * Usa el BiometricPrompt del propio Android, así que no necesita librerías extra.
 * La app nunca ve la huella: el sistema la verifica y solo responde "éxito" o "error".
 */
object Biometria {

    /** true si el teléfono tiene PIN, patrón, contraseña o huella configurados. */
    fun dispositivoProtegido(context: Context): Boolean =
        context.getSystemService(KeyguardManager::class.java)?.isDeviceSecure == true

    /**
     * Muestra la ventana del sistema para desbloquear.
     * En Android 8 y 8.1 (sin BiometricPrompt) devuelve un Intent de PIN/patrón
     * que la Activity debe lanzar; en versiones nuevas devuelve null.
     */
    fun autenticar(
        activity: ComponentActivity,
        alExito: () -> Unit,
        alFallar: (String) -> Unit,
    ): Intent? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            val keyguard = activity.getSystemService(KeyguardManager::class.java)
            @Suppress("DEPRECATION")
            val intent = keyguard?.createConfirmDeviceCredentialIntent(
                "Desbloquear Cuentas Claras",
                "Usa el bloqueo de tu teléfono",
            )
            if (intent == null) alExito() // el teléfono no tiene bloqueo configurado
            return intent
        }
        mostrarPrompt(activity, alExito, alFallar)
        return null
    }

    @RequiresApi(Build.VERSION_CODES.P)
    private fun mostrarPrompt(
        activity: ComponentActivity,
        alExito: () -> Unit,
        alFallar: (String) -> Unit,
    ) {
        val ejecutor = activity.mainExecutor
        val builder = BiometricPrompt.Builder(activity)
            .setTitle("Desbloquear Cuentas Claras")
            .setSubtitle("Usa tu huella o el bloqueo de tu teléfono")

        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.R -> builder.setAllowedAuthenticators(
                // STRONG: solo huellas/rostros seguros (no el desbloqueo facial con foto).
                // Si el teléfono no tiene, siempre queda el PIN/patrón.
                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    BiometricManager.Authenticators.DEVICE_CREDENTIAL,
            )
            Build.VERSION.SDK_INT == Build.VERSION_CODES.Q -> {
                @Suppress("DEPRECATION")
                builder.setDeviceCredentialAllowed(true)
            }
            else -> builder.setNegativeButton("Cancelar", ejecutor) { _, _ -> alFallar("Cancelado") }
        }

        builder.build().authenticate(
            CancellationSignal(),
            ejecutor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                    alExito()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) {
                    alFallar(errString?.toString() ?: "No se pudo verificar")
                }
            },
        )
    }
}
