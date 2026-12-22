package com.cuentasclaras.app

import android.graphics.Color
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.cuentasclaras.app.domain.model.Ajustes
import com.cuentasclaras.app.domain.model.ModoTema
import com.cuentasclaras.app.seguridad.Biometria
import com.cuentasclaras.app.ui.CuentasClarasRaiz
import com.cuentasclaras.app.ui.CuentasViewModel
import com.cuentasclaras.app.ui.PantallaBloqueo
import com.cuentasclaras.app.ui.PantallaCarga
import com.cuentasclaras.app.ui.theme.CuentasClarasTheme
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/**
 * Única Activity de la app. Carga el tema, decide si mostrar la pantalla de
 * carga, la de bloqueo o la app, y maneja la huella.
 */
class MainActivity : ComponentActivity() {

    private val vm: CuentasViewModel by viewModels {
        CuentasViewModel.Factory(application as CuentasClarasApp)
    }

    /** Evita abrir dos ventanas de huella a la vez. */
    private var verificando = false

    /**
     * La huella se pide sola una vez por cada bloqueo. Si la cancelas, queda la
     * pantalla de bloqueo con su botón (así no aparece la ventana una y otra vez).
     */
    private var pedidaAutomaticamente = false

    /** Qué hacer si la verificación sale bien (solo Android 8 y 8.1 la necesita guardada). */
    private var alExitoPendiente: (() -> Unit)? = null

    /** Solo para Android 8 y 8.1: pantalla de PIN/patrón del sistema. */
    private val lanzadorCredencial = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { resultado ->
        verificando = false
        vm.pantallaExternaCerrada()
        val alExito = alExitoPendiente
        alExitoPendiente = null
        if (resultado.resultCode == RESULT_OK) alExito?.invoke()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Ignora toques cuando otra app dibuja algo encima (evita que una app
        // maliciosa engañe al usuario para tocar botones sin verlos: "tapjacking").
        window.decorView.filterTouchesWhenObscured = true
        val version = packageManager.getPackageInfo(packageName, 0).versionName ?: ""

        // Pide la huella cuando la app está bloqueada Y está al frente (RESUMED).
        // Android rechaza la ventana de huella si la app aún no está visible,
        // por eso no se pide desde la pantalla mientras se dibuja.
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                combine(vm.datos, vm.desbloqueado) { datos, desbloqueado ->
                    datos?.ajustes?.bloqueo == true && !desbloqueado
                }.collect { bloqueada ->
                    if (!bloqueada) {
                        pedidaAutomaticamente = false
                    } else if (!pedidaAutomaticamente) {
                        pedidaAutomaticamente = true
                        verificarHuella(vm::desbloquear)
                    }
                }
            }
        }

        setContent {
            val datos by vm.datos.collectAsState()
            val desbloqueado by vm.desbloqueado.collectAsState()
            val ajustes = datos?.ajustes ?: Ajustes()
            val oscuro = when (ajustes.tema) {
                ModoTema.SISTEMA -> isSystemInDarkTheme()
                ModoTema.CLARO -> false
                ModoTema.OSCURO -> true
            }

            // Íconos de la barra de estado claros u oscuros según el tema elegido.
            DisposableEffect(oscuro) {
                val estilo = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { oscuro }
                enableEdgeToEdge(statusBarStyle = estilo, navigationBarStyle = estilo)
                onDispose { }
            }

            // Con el bloqueo activo, el contenido no sale en capturas ni en "apps recientes".
            DisposableEffect(ajustes.bloqueo) {
                if (ajustes.bloqueo) {
                    window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
                onDispose { }
            }

            CuentasClarasTheme(oscuro = oscuro) {
                when {
                    datos == null -> PantallaCarga()
                    ajustes.bloqueo && !desbloqueado -> PantallaBloqueo(onDesbloquear = { verificarHuella(vm::desbloquear) })
                    else -> CuentasClarasRaiz(vm, version, verificarHuella = ::verificarHuella)
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        if (vm.alVolverALaApp()) pedidaAutomaticamente = false
    }

    override fun onStop() {
        super.onStop()
        vm.alSalirDeLaApp()
    }

    /** Muestra la ventana de huella/PIN del sistema y llama [alExito] si se verifica. */
    private fun verificarHuella(alExito: () -> Unit) {
        if (verificando) return
        verificando = true
        vm.abrirPantallaExterna()
        alExitoPendiente = alExito
        val intent = Biometria.autenticar(
            activity = this,
            alExito = {
                verificando = false
                alExitoPendiente = null
                vm.pantallaExternaCerrada()
                alExito()
            },
            alFallar = { mensaje ->
                verificando = false
                alExitoPendiente = null
                vm.pantallaExternaCerrada()
                Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
            },
        )
        if (intent != null) lanzadorCredencial.launch(intent)
    }
}
