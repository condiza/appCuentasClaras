package com.cuentasclaras.app.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cuentasclaras.app.domain.GestorMeses
import com.cuentasclaras.app.domain.model.DatosApp
import com.cuentasclaras.app.recordatorios.Recordatorios
import com.cuentasclaras.app.seguridad.Biometria
import com.cuentasclaras.app.ui.ajustes.AjustesScreen
import com.cuentasclaras.app.ui.bienvenida.BienvenidaScreen
import com.cuentasclaras.app.ui.components.BotonPrincipal
import com.cuentasclaras.app.ui.components.FondoGlass
import com.cuentasclaras.app.ui.components.LogoApp
import com.cuentasclaras.app.ui.gastos.FormularioGastoScreen
import com.cuentasclaras.app.ui.gastos.GastosScreen
import com.cuentasclaras.app.ui.hojas.DialogoCerrarMes
import com.cuentasclaras.app.ui.hojas.DialogoEliminarGasto
import com.cuentasclaras.app.ui.hojas.DialogoEliminarMeta
import com.cuentasclaras.app.ui.hojas.HojaCrearCopia
import com.cuentasclaras.app.ui.hojas.HojaElegirMes
import com.cuentasclaras.app.ui.hojas.HojaOpcionesGasto
import com.cuentasclaras.app.ui.hojas.HojaPermisoNotificaciones
import com.cuentasclaras.app.ui.hojas.HojaRestaurarCopia
import com.cuentasclaras.app.ui.inicio.InicioScreen
import com.cuentasclaras.app.ui.metas.FormularioMetaScreen
import com.cuentasclaras.app.ui.metas.MetasScreen
import com.cuentasclaras.app.ui.metas.RepartirAhorroScreen
import com.cuentasclaras.app.ui.prestamos.DetallePrestamoScreen
import com.cuentasclaras.app.ui.prestamos.DialogoEliminarAbono
import com.cuentasclaras.app.ui.prestamos.DialogoEliminarPrestamo
import com.cuentasclaras.app.ui.prestamos.FormularioPrestamoScreen
import com.cuentasclaras.app.ui.prestamos.HojaRegistrarAbono
import com.cuentasclaras.app.ui.prestamos.PrestamosScreen
import com.cuentasclaras.app.ui.navegacion.BarraNavegacion
import com.cuentasclaras.app.ui.navegacion.Hoja
import com.cuentasclaras.app.ui.navegacion.Ruta
import com.cuentasclaras.app.ui.navegacion.Seccion
import com.cuentasclaras.app.ui.theme.CuentasClarasTema
import java.time.LocalDate

/**
 * Estructura general de la app: fondo de vidrio, la pantalla actual,
 * la barra inferior y, encima, la hoja o diálogo abierto.
 * También registra los "lanzadores" para elegir archivos y pedir permisos.
 */
@Composable
/**
 * @param verificarHuella pide la huella/PIN y llama a la función si se verifica.
 *   Lo pone MainActivity, que es quien puede mostrar la ventana del sistema.
 */
fun CuentasClarasRaiz(
    vm: CuentasViewModel,
    versionApp: String,
    verificarHuella: (alExito: () -> Unit) -> Unit,
) {
    val datos = vm.datos.collectAsState().value ?: return
    val pila by vm.pila.collectAsState()
    val hoja by vm.hoja.collectAsState()
    val mesVisto by vm.mesVisto.collectAsState()
    val contexto = LocalContext.current
    val ruta = pila.last()

    // ---- Lanzadores del sistema (selector de archivos y permisos) ----
    val lanzadorCsv = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        vm.pantallaExternaCerrada()
        if (uri != null) vm.exportarCsv(uri)
    }
    val lanzadorCopia = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        vm.pantallaExternaCerrada()
        vm.crearCopia(uri)
    }
    val lanzadorRestaurar = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        vm.pantallaExternaCerrada()
        if (uri != null) vm.elegirCopiaParaRestaurar(uri)
    }
    val lanzadorPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        vm.pantallaExternaCerrada()
        vm.cambiarRecordatorios(concedido)
    }

    // El botón "atrás" del teléfono cierra la hoja abierta o vuelve a la pantalla anterior.
    BackHandler(enabled = hoja != null || pila.size > 1) {
        if (hoja != null) vm.cerrarHoja() else vm.atras()
    }

    // Primera vez que se abre la app: guía de bienvenida a pantalla completa.
    if (!datos.ajustes.bienvenidaVista) {
        FondoGlass { BienvenidaScreen(onTerminar = vm::terminarBienvenida) }
        return
    }

    FondoGlass {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (ruta) {
                    is Ruta.Pestana -> when (ruta.seccion) {
                        Seccion.INICIO -> InicioScreen(
                            datos = datos,
                            mesVisto = mesVisto,
                            onAlternarPago = vm::alternarPago,
                            onElegirMes = { vm.mostrarHoja(Hoja.ElegirMes) },
                            onCerrarMes = { vm.mostrarHoja(Hoja.CerrarMes) },
                            onVolverAlMesAbierto = vm::volverAlMesAbierto,
                            onVerGastos = { vm.irA(Seccion.GASTOS) },
                            onAjustes = { vm.abrir(Ruta.Ajustes) },
                            onTipVisto = vm::marcarTipVisto,
                        )
                        Seccion.GASTOS -> GastosScreen(
                            datos = datos,
                            onAjustes = { vm.abrir(Ruta.Ajustes) },
                            onTipVisto = vm::marcarTipVisto,
                            onOpciones = { vm.mostrarHoja(Hoja.OpcionesGasto(it)) },
                        )
                        Seccion.METAS -> MetasScreen(
                            datos = datos,
                            onAlternarAporte = vm::alternarAporte,
                            onAjustes = { vm.abrir(Ruta.Ajustes) },
                            onTipVisto = vm::marcarTipVisto,
                            onEditar = { vm.abrir(Ruta.FormularioMeta(it)) },
                            onRepartir = { vm.abrir(Ruta.RepartirAhorro) },
                        )
                        Seccion.PRESTAMOS -> PrestamosScreen(
                            datos = datos,
                            onAjustes = { vm.abrir(Ruta.Ajustes) },
                            onTipVisto = vm::marcarTipVisto,
                            onAbrir = { vm.abrir(Ruta.DetallePrestamo(it)) },
                            onAbonar = { vm.mostrarHoja(Hoja.RegistrarAbono(it)) },
                        )
                    }
                    Ruta.Ajustes -> AjustesScreen(
                        datos = datos,
                        onCambiarIngreso = vm::cambiarIngreso,
                        onCambiarPorcentajes = vm::cambiarPorcentajes,
                        onCambiarTema = vm::cambiarTema,
                        onCambiarBloqueo = { activar ->
                            if (activar && !Biometria.dispositivoProtegido(contexto)) {
                                vm.cambiarBloqueo(true) // muestra el aviso de configurar un PIN
                            } else {
                                // Activar o quitar el bloqueo siempre exige la huella.
                                verificarHuella { vm.cambiarBloqueo(activar) }
                            }
                        },
                        onCambiarRecordatorios = { activar ->
                            if (activar && !Recordatorios.tienePermiso(contexto)) {
                                vm.mostrarHoja(Hoja.PermisoNotificaciones)
                            } else {
                                vm.cambiarRecordatorios(activar)
                            }
                        },
                        onExportar = { vm.abrirPantallaExterna(); lanzadorCsv.launch("cuentas-claras-${LocalDate.now()}.csv") },
                        onCrearCopia = { vm.mostrarHoja(Hoja.CrearCopia) },
                        onRestaurarCopia = { vm.abrirPantallaExterna(); lanzadorRestaurar.launch(arrayOf("*/*")) },
                        versionApp = versionApp,
                        onAtras = vm::atras,
                        onComoFunciona = { vm.abrir(Ruta.Bienvenida) },
                        onReiniciarTips = vm::reiniciarTips,
                        onTipVisto = vm::marcarTipVisto,
                    )
                    Ruta.Bienvenida -> BienvenidaScreen(onTerminar = vm::terminarBienvenida)
                    is Ruta.FormularioGasto -> FormularioGastoScreen(
                        datos = datos,
                        gastoId = ruta.gastoId,
                        onGuardar = vm::guardarGasto,
                        onEliminar = { vm.mostrarHoja(Hoja.EliminarGasto(it)) },
                        onUltimaCuota = { id ->
                            vm.marcarUltimaCuota(id)
                            vm.atras()
                        },
                        onCancelar = vm::atras,
                    )
                    is Ruta.FormularioMeta -> FormularioMetaScreen(
                        datos = datos,
                        metaId = ruta.metaId,
                        onGuardar = vm::guardarMeta,
                        onEliminar = { vm.mostrarHoja(Hoja.EliminarMeta(it)) },
                        onCancelar = vm::atras,
                    )
                    Ruta.RepartirAhorro -> RepartirAhorroScreen(
                        datos = datos,
                        onGuardar = vm::repartirAhorro,
                        onCancelar = vm::atras,
                    )
                    is Ruta.FormularioPrestamo -> FormularioPrestamoScreen(
                        datos = datos,
                        prestamoId = ruta.prestamoId,
                        onGuardar = vm::guardarPrestamo,
                        onEliminar = { vm.mostrarHoja(Hoja.EliminarPrestamo(it)) },
                        onCancelar = vm::atras,
                    )
                    is Ruta.DetallePrestamo -> DetallePrestamoScreen(
                        datos = datos,
                        prestamoId = ruta.prestamoId,
                        onEditar = { vm.abrir(Ruta.FormularioPrestamo(ruta.prestamoId)) },
                        onAbonar = { vm.mostrarHoja(Hoja.RegistrarAbono(ruta.prestamoId)) },
                        onEliminarAbono = { vm.mostrarHoja(Hoja.EliminarAbono(ruta.prestamoId, it)) },
                        onAtras = vm::atras,
                    )
                }
            }
            if (ruta is Ruta.Pestana) {
                BarraNavegacion(
                    actual = ruta.seccion,
                    onSeleccionar = vm::irA,
                    // El "+" agrega lo que corresponde a la pestaña actual.
                    etiquetaAgregar = when (ruta.seccion) {
                        Seccion.INICIO, Seccion.GASTOS -> "Agregar gasto"
                        Seccion.METAS -> "Nueva meta"
                        Seccion.PRESTAMOS -> "Nuevo préstamo"
                    },
                    onAgregar = {
                        vm.abrir(
                            when (ruta.seccion) {
                                Seccion.INICIO, Seccion.GASTOS -> Ruta.FormularioGasto(null)
                                Seccion.METAS -> Ruta.FormularioMeta(null)
                                Seccion.PRESTAMOS -> Ruta.FormularioPrestamo(null)
                            },
                        )
                    },
                )
            }
        }

        HojaActual(
            hoja = hoja,
            datos = datos,
            vm = vm,
            onPedirPermiso = {
                vm.cerrarHoja()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    vm.abrirPantallaExterna()
                    lanzadorPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    vm.cambiarRecordatorios(true)
                }
            },
            onElegirDestinoCopia = { vm.abrirPantallaExterna(); lanzadorCopia.launch("cuentas-claras-${LocalDate.now()}.ccbk") },
        )
    }
}

/** Dibuja encima la hoja o el diálogo que esté abierto. */
@Composable
private fun HojaActual(
    hoja: Hoja?,
    datos: DatosApp,
    vm: CuentasViewModel,
    onPedirPermiso: () -> Unit,
    onElegirDestinoCopia: () -> Unit,
) {
    when (hoja) {
        null -> Unit
        is Hoja.OpcionesGasto -> {
            val gasto = datos.gastos.firstOrNull { it.id == hoja.gastoId }
            if (gasto == null) {
                LaunchedEffect(hoja) { vm.cerrarHoja() }
            } else {
                HojaOpcionesGasto(
                    gasto = gasto,
                    pagado = gasto.id in GestorMeses.presupuestoAbierto(datos).pagados,
                    onAlternarPago = {
                        vm.alternarPago(gasto.id)
                        vm.cerrarHoja()
                    },
                    onEditar = { vm.abrir(Ruta.FormularioGasto(gasto.id)) },
                    onUltimaCuota = { vm.marcarUltimaCuota(gasto.id) },
                    onEliminar = { vm.mostrarHoja(Hoja.EliminarGasto(gasto.id)) },
                    onCerrar = vm::cerrarHoja,
                )
            }
        }
        is Hoja.EliminarGasto -> {
            val gasto = datos.gastos.firstOrNull { it.id == hoja.gastoId }
            if (gasto == null) {
                LaunchedEffect(hoja) { vm.cerrarHoja() }
            } else {
                DialogoEliminarGasto(gasto, onConfirmar = { vm.eliminarGasto(gasto.id) }, onCancelar = vm::cerrarHoja)
            }
        }
        is Hoja.EliminarMeta -> {
            val meta = datos.metas.firstOrNull { it.id == hoja.metaId }
            if (meta == null) {
                LaunchedEffect(hoja) { vm.cerrarHoja() }
            } else {
                DialogoEliminarMeta(meta.nombre, onConfirmar = { vm.eliminarMeta(meta.id) }, onCancelar = vm::cerrarHoja)
            }
        }
        Hoja.ElegirMes -> HojaElegirMes(
            datos = datos,
            mesVisto = vm.mesVisto.collectAsState().value,
            onVer = vm::verMes,
            onCerrarMes = { vm.mostrarHoja(Hoja.CerrarMes) },
            onCerrar = vm::cerrarHoja,
        )
        Hoja.CerrarMes -> DialogoCerrarMes(datos, onConfirmar = vm::cerrarMes, onCancelar = vm::cerrarHoja)
        Hoja.PermisoNotificaciones -> HojaPermisoNotificaciones(onContinuar = onPedirPermiso, onCerrar = vm::cerrarHoja)
        Hoja.CrearCopia -> HojaCrearCopia(
            onCrear = { clave ->
                vm.prepararCopia(clave)
                onElegirDestinoCopia()
            },
            onCerrar = vm::cerrarHoja,
        )
        Hoja.RestaurarCopia -> HojaRestaurarCopia(onRestaurar = vm::restaurarCopia, onCerrar = vm::cancelarRestauracion)
        is Hoja.RegistrarAbono -> {
            val prestamo = datos.prestamos.firstOrNull { it.id == hoja.prestamoId }
            if (prestamo == null) {
                LaunchedEffect(hoja) { vm.cerrarHoja() }
            } else {
                HojaRegistrarAbono(
                    prestamo = prestamo,
                    onGuardar = { monto -> vm.registrarAbono(prestamo.id, monto) },
                    onCerrar = vm::cerrarHoja,
                )
            }
        }
        is Hoja.EliminarPrestamo -> {
            val prestamo = datos.prestamos.firstOrNull { it.id == hoja.prestamoId }
            if (prestamo == null) {
                LaunchedEffect(hoja) { vm.cerrarHoja() }
            } else {
                DialogoEliminarPrestamo(prestamo, onConfirmar = { vm.eliminarPrestamo(prestamo.id) }, onCancelar = vm::cerrarHoja)
            }
        }
        is Hoja.EliminarAbono -> {
            val abono = datos.prestamos.firstOrNull { it.id == hoja.prestamoId }?.abonos?.firstOrNull { it.id == hoja.abonoId }
            if (abono == null) {
                LaunchedEffect(hoja) { vm.cerrarHoja() }
            } else {
                DialogoEliminarAbono(
                    abono = abono,
                    onConfirmar = { vm.eliminarAbono(hoja.prestamoId, abono.id) },
                    onCancelar = vm::cerrarHoja,
                )
            }
        }
    }
}

/** Pantalla mientras se cargan los datos (dura una fracción de segundo). */
@Composable
fun PantallaCarga() {
    FondoGlass {
        LogoApp(modifier = Modifier.align(Alignment.Center), tamano = 88.dp)
    }
}

/** Pantalla de bloqueo. La huella la pide MainActivity al estar al frente; el botón sirve para reintentar. */
@Composable
fun PantallaBloqueo(onDesbloquear: () -> Unit) {
    val colores = CuentasClarasTema.colores
    FondoGlass {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            LogoApp(tamano = 88.dp)
            Text("Tus cuentas están protegidas", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
            Text("Desbloquea para continuar", color = colores.textoSuave, fontSize = 14.sp)
            BotonPrincipal("Desbloquear", onDesbloquear, modifier = Modifier.fillMaxWidth())
        }
    }
}
