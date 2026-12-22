package com.cuentasclaras.app.ui

import android.app.Application
import android.net.Uri
import android.os.SystemClock
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.cuentasclaras.app.CuentasClarasApp
import com.cuentasclaras.app.data.exportar.ContrasenaIncorrectaException
import com.cuentasclaras.app.data.exportar.CopiaInvalidaException
import com.cuentasclaras.app.data.exportar.CopiaSeguridad
import com.cuentasclaras.app.data.exportar.ExportadorCsv
import com.cuentasclaras.app.data.repository.CuentasRepository
import com.cuentasclaras.app.domain.CalculadoraPrestamos
import com.cuentasclaras.app.domain.GestorMeses
import com.cuentasclaras.app.domain.GestorPrestamos
import com.cuentasclaras.app.domain.model.DatosApp
import com.cuentasclaras.app.domain.model.Gasto
import com.cuentasclaras.app.domain.model.MetaAhorro
import com.cuentasclaras.app.domain.model.ModoTema
import com.cuentasclaras.app.domain.model.Prestamo
import com.cuentasclaras.app.recordatorios.Recordatorios
import com.cuentasclaras.app.seguridad.Biometria
import com.cuentasclaras.app.ui.navegacion.Hoja
import com.cuentasclaras.app.ui.navegacion.Ruta
import com.cuentasclaras.app.ui.navegacion.Seccion
import com.cuentasclaras.app.util.Formato
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.YearMonth

/**
 * Cerebro de la app (como un @Controller + @Service de Spring):
 * - Expone los datos y el estado de navegación como StateFlow.
 * - Recibe las acciones de las pantallas y las convierte en cambios de datos.
 * Sobrevive a las rotaciones del teléfono, así nada se pierde al girarlo.
 */
class CuentasViewModel(
    private val app: Application,
    private val repositorio: CuentasRepository,
) : ViewModel() {

    val datos: StateFlow<DatosApp?> = repositorio.datos

    /** Mes que se está viendo en Inicio. Null = el mes abierto. */
    private val _mesVisto = MutableStateFlow<YearMonth?>(null)
    val mesVisto: StateFlow<YearMonth?> = _mesVisto.asStateFlow()

    /** Pila de pantallas: la última es la que se ve. */
    private val _pila = MutableStateFlow<List<Ruta>>(listOf(Ruta.Pestana(Seccion.INICIO)))
    val pila: StateFlow<List<Ruta>> = _pila.asStateFlow()

    /** Hoja o diálogo abierto encima de la pantalla (o null). */
    private val _hoja = MutableStateFlow<Hoja?>(null)
    val hoja: StateFlow<Hoja?> = _hoja.asStateFlow()

    /** Si el bloqueo con huella está activo, la app arranca bloqueada. */
    private val _desbloqueado = MutableStateFlow(false)
    val desbloqueado: StateFlow<Boolean> = _desbloqueado.asStateFlow()

    private var ultimaSalida = 0L
    private var salidaInterna = false
    private var contrasenaPendiente: CharArray? = null
    private var copiaPorRestaurar: Uri? = null

    init {
        viewModelScope.launch {
            repositorio.cargar()
            if (datos.value?.ajustes?.recordatorios == true) Recordatorios.programar(app)
        }
    }

    // ------------------------------------------------------------ Navegación

    fun irA(seccion: Seccion) {
        _pila.value = listOf(Ruta.Pestana(seccion))
    }

    fun abrir(ruta: Ruta) {
        _hoja.value = null
        _pila.value = _pila.value + ruta
    }

    fun atras() {
        if (_pila.value.size > 1) _pila.value = _pila.value.dropLast(1)
    }

    fun mostrarHoja(hoja: Hoja) {
        _hoja.value = hoja
    }

    fun cerrarHoja() {
        _hoja.value = null
    }

    fun verMes(mes: YearMonth) {
        _mesVisto.value = if (mes == datos.value?.mesAbierto) null else mes
        _hoja.value = null
        irA(Seccion.INICIO)
    }

    fun volverAlMesAbierto() {
        _mesVisto.value = null
    }

    // ------------------------------------------------------------ Pagos y aportes

    fun alternarPago(gastoId: Long) {
        cambiar { GestorMeses.alternarPago(it, gastoId) }
    }

    fun alternarAporte(metaId: Long) {
        cambiar { GestorMeses.alternarAporte(it, metaId) }
    }

    // ------------------------------------------------------------ Gastos

    fun guardarGasto(gasto: Gasto) {
        cambiar { GestorMeses.guardarGasto(it, gasto) }
        atras()
        aviso(if (gasto.id <= 0L) "Gasto agregado" else "Gasto actualizado")
    }

    fun eliminarGasto(gastoId: Long) {
        cambiar { GestorMeses.eliminarGasto(it, gastoId) }
        _hoja.value = null
        if (_pila.value.lastOrNull() is Ruta.FormularioGasto) atras()
        aviso("Gasto eliminado")
    }

    fun marcarUltimaCuota(gastoId: Long) {
        cambiar { GestorMeses.marcarUltimaCuota(it, gastoId) }
        _hoja.value = null
        aviso("Se retirará al cerrar el mes")
    }

    // ------------------------------------------------------------ Metas

    /** [repartoOtras]: nueva parte del ahorro de las demás metas (id -> centésimas de %). */
    fun guardarMeta(meta: MetaAhorro, repartoOtras: Map<Long, Int>) {
        cambiar { GestorMeses.guardarMeta(it, meta, repartoOtras) }
        atras()
        aviso(if (meta.id <= 0L) "Meta creada" else "Meta actualizada")
    }

    /** Guarda el reparto del ahorro entre metas (pantalla "Repartir ahorro"). */
    fun repartirAhorro(reparto: Map<Long, Int>) {
        cambiar { GestorMeses.repartirAhorro(it, reparto) }
        atras()
        aviso("Reparto del ahorro guardado")
    }

    fun eliminarMeta(metaId: Long) {
        cambiar { GestorMeses.eliminarMeta(it, metaId) }
        _hoja.value = null
        if (_pila.value.lastOrNull() is Ruta.FormularioMeta) atras()
        aviso("Meta eliminada")
    }

    // ------------------------------------------------------------ Préstamos

    fun guardarPrestamo(prestamo: Prestamo) {
        cambiar { GestorPrestamos.guardarPrestamo(it, prestamo) }
        atras()
        aviso(if (prestamo.id <= 0L) "Préstamo registrado" else "Préstamo actualizado")
    }

    fun eliminarPrestamo(prestamoId: Long) {
        cambiar { GestorPrestamos.eliminarPrestamo(it, prestamoId) }
        _hoja.value = null
        // Sale del formulario y del detalle de ese préstamo.
        _pila.value = _pila.value.filterNot {
            (it is Ruta.FormularioPrestamo && it.prestamoId == prestamoId) ||
                (it is Ruta.DetallePrestamo && it.prestamoId == prestamoId)
        }.ifEmpty { listOf(Ruta.Pestana(Seccion.PRESTAMOS)) }
        aviso("Préstamo eliminado")
    }

    fun registrarAbono(prestamoId: Long, monto: Long) {
        cambiar { GestorPrestamos.registrarAbono(it, prestamoId, monto, LocalDate.now()) }
        _hoja.value = null
        val prestamo = datos.value?.prestamos?.firstOrNull { it.id == prestamoId }
        val saldo = prestamo?.let { CalculadoraPrestamos.saldo(it) - monto } ?: 1L
        aviso(if (saldo <= 0L) "¡Te pagaron todo!" else "Abono registrado")
    }

    fun eliminarAbono(prestamoId: Long, abonoId: Long) {
        cambiar { GestorPrestamos.eliminarAbono(it, prestamoId, abonoId) }
        _hoja.value = null
        aviso("Abono eliminado")
    }

    // ------------------------------------------------------------ Mes

    fun cerrarMes() {
        val cerrado = datos.value?.mesAbierto ?: return
        cambiar { GestorMeses.cerrarMes(it) }
        _mesVisto.value = null
        _hoja.value = null
        irA(Seccion.INICIO)
        aviso("${Formato.tituloMes(cerrado)} cerrado. ¡Empieza ${Formato.nombreMes(cerrado.plusMonths(1))}!")
    }

    // ------------------------------------------------------------ Ajustes

    fun cambiarIngreso(ingreso: Long) {
        cambiar { GestorMeses.cambiarIngreso(it, ingreso) }
        aviso("Ingreso actualizado")
    }

    fun cambiarPorcentajes(porcentajes: List<Int>) {
        if (porcentajes.sum() != 100) return
        cambiar { GestorMeses.cambiarPorcentajes(it, porcentajes) }
        aviso("Distribución actualizada")
    }

    fun cambiarTema(tema: ModoTema) {
        cambiar { d -> GestorMeses.cambiarAjustes(d) { it.copy(tema = tema) } }
    }

    /** Se llama solo después de verificar la huella (ver MainActivity). */
    fun cambiarBloqueo(activo: Boolean) {
        if (activo && !Biometria.dispositivoProtegido(app)) {
            aviso("Primero configura un PIN, patrón o huella en tu teléfono")
            return
        }
        _desbloqueado.value = true
        cambiar { d -> GestorMeses.cambiarAjustes(d) { it.copy(bloqueo = activo) } }
        aviso(if (activo) "Bloqueo activado: se pedirá tu huella al volver a la app" else "Bloqueo desactivado")
    }

    /** Se llama cuando el permiso de notificaciones ya está resuelto. */
    fun cambiarRecordatorios(activo: Boolean) {
        if (activo && !Recordatorios.tienePermiso(app)) {
            aviso("Sin permiso de notificaciones no se pueden mostrar recordatorios")
            return
        }
        cambiar { d -> GestorMeses.cambiarAjustes(d) { it.copy(recordatorios = activo) } }
        if (activo) {
            Recordatorios.programar(app)
            aviso("Te avisaremos el día de pago de cada gasto")
        } else {
            Recordatorios.cancelar(app)
        }
    }

    // ------------------------------------------------------------ Ayuda

    /** Cierra la bienvenida de la primera vez (o la que se abrió desde Ajustes). */
    fun terminarBienvenida() {
        val primeraVez = datos.value?.ajustes?.bienvenidaVista == false
        cambiar { d -> GestorMeses.cambiarAjustes(d) { it.copy(bienvenidaVista = true) } }
        if (!primeraVez) atras()
    }

    /** El usuario cerró un tip con "Entendido": no vuelve a salir. */
    fun marcarTipVisto(id: String) {
        cambiar { d -> GestorMeses.cambiarAjustes(d) { it.copy(tipsVistos = it.tipsVistos + id) } }
    }

    /** Vuelve a mostrar los tips de todas las pestañas. */
    fun reiniciarTips() {
        cambiar { d -> GestorMeses.cambiarAjustes(d) { it.copy(tipsVistos = emptySet()) } }
        aviso("Los consejos volverán a aparecer en cada pestaña")
    }

    // ------------------------------------------------------------ Bloqueo

    fun desbloquear() {
        _desbloqueado.value = true
    }

    /**
     * Avisa que la app misma va a abrir una pantalla del sistema (elegir archivo,
     * permiso, huella). Esa salida no cuenta para volver a bloquear.
     */
    fun abrirPantallaExterna() {
        salidaInterna = true
    }

    /** La pantalla del sistema ya respondió. */
    fun pantallaExternaCerrada() {
        salidaInterna = false
    }

    fun alSalirDeLaApp() {
        ultimaSalida = if (salidaInterna) 0L else SystemClock.elapsedRealtime()
    }

    /**
     * Al volver a la app se pide la huella otra vez, salvo que la salida la haya
     * causado la propia app o haya durado menos de 2 segundos (ej. girar la pantalla).
     * Devuelve true si la app se acaba de bloquear.
     */
    fun alVolverALaApp(): Boolean {
        val bloquear = ultimaSalida != 0L && SystemClock.elapsedRealtime() - ultimaSalida > 2_000L
        if (bloquear) _desbloqueado.value = false
        ultimaSalida = 0L
        salidaInterna = false
        return bloquear
    }

    // ------------------------------------------------------------ Exportar y copias

    fun exportarCsv(uri: Uri) {
        val actuales = datos.value ?: return
        viewModelScope.launch {
            val resultado = runCatching {
                withContext(Dispatchers.IO) { escribir(uri, ExportadorCsv.generar(actuales).toByteArray(Charsets.UTF_8)) }
            }
            aviso(if (resultado.isSuccess) "Archivo exportado" else "No se pudo exportar el archivo")
        }
    }

    /** Paso 1 de crear copia: guardar la contraseña mientras el usuario elige dónde guardar. */
    fun prepararCopia(contrasena: CharArray) {
        contrasenaPendiente = contrasena
        _hoja.value = null
    }

    /** Paso 2 de crear copia: ya se eligió el archivo de destino. */
    fun crearCopia(uri: Uri?) {
        val contrasena = contrasenaPendiente ?: return
        contrasenaPendiente = null
        val actuales = datos.value
        if (uri == null || actuales == null) {
            contrasena.fill('\u0000')
            return
        }
        viewModelScope.launch {
            val resultado = runCatching {
                withContext(Dispatchers.IO) { escribir(uri, CopiaSeguridad.crear(actuales, contrasena)) }
            }
            contrasena.fill('\u0000')
            aviso(if (resultado.isSuccess) "Copia de seguridad creada" else "No se pudo crear la copia")
        }
    }

    /** Paso 1 de restaurar: se eligió el archivo; ahora se pide la contraseña. */
    fun elegirCopiaParaRestaurar(uri: Uri) {
        copiaPorRestaurar = uri
        _hoja.value = Hoja.RestaurarCopia
    }

    /** Paso 2 de restaurar: descifrar y reemplazar todos los datos. */
    fun restaurarCopia(contrasena: CharArray) {
        val uri = copiaPorRestaurar ?: return
        viewModelScope.launch {
            try {
                val nuevos = withContext(Dispatchers.IO) {
                    val bytes = app.contentResolver.openInputStream(uri)?.use { leerConTope(it, CopiaSeguridad.TAMANO_MAXIMO) }
                        ?: error("No se pudo abrir el archivo")
                    CopiaSeguridad.restaurar(bytes, contrasena)
                }
                repositorio.reemplazar(nuevos)
                copiaPorRestaurar = null
                _hoja.value = null
                _mesVisto.value = null
                irA(Seccion.INICIO)
                if (nuevos.ajustes.recordatorios && Recordatorios.tienePermiso(app)) {
                    Recordatorios.programar(app)
                } else {
                    Recordatorios.cancelar(app)
                }
                aviso("Copia restaurada")
            } catch (e: ContrasenaIncorrectaException) {
                aviso("Contraseña incorrecta")
            } catch (e: Exception) {
                aviso("El archivo no es una copia válida de Cuentas Claras")
            } finally {
                contrasena.fill('\u0000')
            }
        }
    }

    fun cancelarRestauracion() {
        copiaPorRestaurar = null
        _hoja.value = null
    }

    // ------------------------------------------------------------ Ayudas

    private fun cambiar(cambio: (DatosApp) -> DatosApp) {
        viewModelScope.launch { repositorio.actualizar(cambio) }
    }

    /** Lee un archivo sin pasar de [tope] bytes (un archivo gigante no llena la memoria). */
    private fun leerConTope(entrada: java.io.InputStream, tope: Int): ByteArray {
        val salida = java.io.ByteArrayOutputStream()
        val bufer = ByteArray(8 * 1024)
        while (true) {
            val leidos = entrada.read(bufer)
            if (leidos < 0) break
            if (salida.size() + leidos > tope) throw CopiaInvalidaException()
            salida.write(bufer, 0, leidos)
        }
        return salida.toByteArray()
    }

    private fun escribir(uri: Uri, bytes: ByteArray) {
        val salida = app.contentResolver.openOutputStream(uri) ?: error("No se pudo abrir el archivo")
        salida.use { it.write(bytes) }
    }

    private fun aviso(texto: String) {
        Toast.makeText(app, texto, Toast.LENGTH_SHORT).show()
    }

    /** Le enseña a Android a crear este ViewModel con sus dependencias. */
    class Factory(private val app: CuentasClarasApp) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            CuentasViewModel(app, app.container.repositorio) as T
    }
}
