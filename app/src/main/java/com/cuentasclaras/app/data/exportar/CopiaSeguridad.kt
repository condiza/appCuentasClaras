package com.cuentasclaras.app.data.exportar

import com.cuentasclaras.app.data.local.SerializadorDatos
import com.cuentasclaras.app.domain.ValidadorDatos
import com.cuentasclaras.app.domain.model.DatosApp
import java.security.SecureRandom
import javax.crypto.AEADBadTagException
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

class ContrasenaIncorrectaException : Exception("Contraseña incorrecta o archivo modificado")
class CopiaInvalidaException : Exception("El archivo no es una copia de Cuentas Claras")

/**
 * Copia de seguridad protegida con contraseña, para pasar los datos a otro
 * teléfono o recuperarlos si reinstalas la app.
 *
 * - La clave sale de la contraseña con PBKDF2-HMAC-SHA256 (600.000 vueltas, lo
 *   que recomienda OWASP): adivinarla por fuerza bruta es muy lento.
 * - Los datos se cifran con AES-256-GCM, que además detecta si alguien
 *   modificó el archivo (incluida la cabecera).
 * - La contraseña no se guarda en ningún lado: si se olvida, no hay forma de abrir la copia.
 * - Al restaurar se revisa el tamaño del archivo y que los datos tengan sentido
 *   antes de reemplazar nada.
 *
 * Formato: cabecera (5 bytes) + sal (16 bytes) + IV (12 bytes) + datos cifrados.
 * - "CCBK2": versión actual (600.000 vueltas).
 * - "CCBK1": copias de la versión 1.0.0 (120.000 vueltas). Se siguen pudiendo abrir.
 */
object CopiaSeguridad {

    private val CABECERA_V1 = "CCBK1".toByteArray(Charsets.US_ASCII)
    private val CABECERA_V2 = "CCBK2".toByteArray(Charsets.US_ASCII)
    private const val ITERACIONES_V1 = 120_000
    private const val ITERACIONES_V2 = 600_000
    private const val LARGO_CABECERA = 5
    private const val LARGO_SAL = 16
    private const val LARGO_IV = 12
    private const val BITS_ETIQUETA = 128
    const val MINIMO_CONTRASENA = 8

    /** Tope de tamaño de una copia (los datos reales pesan unos pocos KB). Evita llenar la memoria. */
    const val TAMANO_MAXIMO = 5 * 1024 * 1024

    fun crear(datos: DatosApp, contrasena: CharArray): ByteArray {
        require(contrasena.size >= MINIMO_CONTRASENA) { "Contraseña muy corta" }
        val azar = SecureRandom()
        val sal = ByteArray(LARGO_SAL).also { azar.nextBytes(it) }
        val iv = ByteArray(LARGO_IV).also { azar.nextBytes(it) }
        val cipher = Cipher.getInstance(TRANSFORMACION)
        cipher.init(Cipher.ENCRYPT_MODE, derivarClave(contrasena, sal, ITERACIONES_V2), GCMParameterSpec(BITS_ETIQUETA, iv))
        cipher.updateAAD(CABECERA_V2)
        val cifrado = cipher.doFinal(SerializadorDatos.aJson(datos).toByteArray(Charsets.UTF_8))
        return CABECERA_V2 + sal + iv + cifrado
    }

    fun restaurar(bytes: ByteArray, contrasena: CharArray): DatosApp {
        val minimo = LARGO_CABECERA + LARGO_SAL + LARGO_IV + BITS_ETIQUETA / 8
        if (bytes.size < minimo || bytes.size > TAMANO_MAXIMO) throw CopiaInvalidaException()
        val cabecera = bytes.copyOfRange(0, LARGO_CABECERA)
        val iteraciones = when {
            cabecera.contentEquals(CABECERA_V2) -> ITERACIONES_V2
            cabecera.contentEquals(CABECERA_V1) -> ITERACIONES_V1
            else -> throw CopiaInvalidaException()
        }
        var pos = LARGO_CABECERA
        val sal = bytes.copyOfRange(pos, pos + LARGO_SAL).also { pos += LARGO_SAL }
        val iv = bytes.copyOfRange(pos, pos + LARGO_IV).also { pos += LARGO_IV }
        val cipher = Cipher.getInstance(TRANSFORMACION)
        cipher.init(Cipher.DECRYPT_MODE, derivarClave(contrasena, sal, iteraciones), GCMParameterSpec(BITS_ETIQUETA, iv))
        cipher.updateAAD(cabecera)
        val json = try {
            cipher.doFinal(bytes, pos, bytes.size - pos)
        } catch (e: AEADBadTagException) {
            throw ContrasenaIncorrectaException()
        }
        val datos = try {
            SerializadorDatos.desdeJson(String(json, Charsets.UTF_8))
        } catch (e: Exception) {
            throw CopiaInvalidaException()
        } finally {
            json.fill(0)
        }
        if (!ValidadorDatos.esValido(datos)) throw CopiaInvalidaException()
        return datos
    }

    private fun derivarClave(contrasena: CharArray, sal: ByteArray, iteraciones: Int): SecretKey {
        val spec = PBEKeySpec(contrasena, sal, iteraciones, 256)
        try {
            val bytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
            return SecretKeySpec(bytes, "AES").also { bytes.fill(0) }
        } finally {
            spec.clearPassword()
        }
    }

    private const val TRANSFORMACION = "AES/GCM/NoPadding"
}
