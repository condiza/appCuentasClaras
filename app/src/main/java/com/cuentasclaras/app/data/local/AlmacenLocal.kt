package com.cuentasclaras.app.data.local

import android.content.Context
import android.util.AtomicFile
import com.cuentasclaras.app.domain.model.DatosApp
import java.io.File

/**
 * Guarda y lee los datos en un archivo cifrado dentro del espacio privado de la app
 * (otras apps no pueden leerlo). AtomicFile evita que el archivo quede a medias
 * si el teléfono se apaga justo mientras se guarda.
 */
class AlmacenLocal(context: Context) {

    private val archivoBase = File(context.applicationContext.filesDir, NOMBRE)
    private val archivo = AtomicFile(archivoBase)
    private val cifrador = CifradorKeystore()

    /** Devuelve null si todavía no hay datos guardados (primera vez). */
    fun leer(): DatosApp? {
        if (!archivoBase.exists()) return null
        val bytes = archivo.readFully()
        val json = String(cifrador.descifrar(bytes), Charsets.UTF_8)
        return SerializadorDatos.desdeJson(json)
    }

    fun guardar(datos: DatosApp) {
        val bytes = cifrador.cifrar(SerializadorDatos.aJson(datos).toByteArray(Charsets.UTF_8))
        val salida = archivo.startWrite()
        try {
            salida.write(bytes)
            archivo.finishWrite(salida)
        } catch (e: Exception) {
            archivo.failWrite(salida)
            throw e
        }
    }

    /** Si el archivo no se puede leer, se aparta (no se borra) para empezar de nuevo. */
    fun apartarDanado() {
        if (archivoBase.exists()) {
            archivoBase.renameTo(File(archivoBase.parentFile, "$NOMBRE.danado-${System.currentTimeMillis()}"))
        }
    }

    private companion object {
        const val NOMBRE = "cuentas.dat"
    }
}
