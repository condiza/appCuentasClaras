package com.cuentasclaras.app.data.exportar

import com.cuentasclaras.app.data.local.SerializadorDatos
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
 * - La clave sale de la contraseña con PBKDF2 (120.000 vueltas): adivinarla
 *   por fuerza bruta es muy lento.
 * - Los datos se cifran con AES-256-GCM, que además detecta si alguien
 *   modificó el archivo.
 * - La contraseña no se guarda en ningún lado: si se olvida, no hay forma de abrir la copia.
 *
 * Formato: "CCBK1" + sal (16 bytes) + IV (12 bytes) + datos cifrados.
 */
object CopiaSeguridad {

    private val CABECERA = "CCBK1".toByteArray(Charsets.US_ASCII)
    private const val LARGO_SAL = 16
    private const val LARGO_IV = 12
    private const val ITERACIONES = 120_000
    const val MINIMO_CONTRASENA = 8

    fun crear(datos: DatosApp, contrasena: CharArray): ByteArray {
        val azar = SecureRandom()
        val sal = ByteArray(LARGO_SAL).also { azar.nextBytes(it) }
        val iv = ByteArray(LARGO_IV).also { azar.nextBytes(it) }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, derivarClave(contrasena, sal), GCMParameterSpec(128, iv))
        cipher.updateAAD(CABECERA)
        val cifrado = cipher.doFinal(SerializadorDatos.aJson(datos).toByteArray(Charsets.UTF_8))
        return CABECERA + sal + iv + cifrado
    }

    fun restaurar(bytes: ByteArray, contrasena: CharArray): DatosApp {
        val minimo = CABECERA.size + LARGO_SAL + LARGO_IV + 16
        if (bytes.size < minimo || !bytes.copyOfRange(0, CABECERA.size).contentEquals(CABECERA)) {
            throw CopiaInvalidaException()
        }
        var pos = CABECERA.size
        val sal = bytes.copyOfRange(pos, pos + LARGO_SAL).also { pos += LARGO_SAL }
        val iv = bytes.copyOfRange(pos, pos + LARGO_IV).also { pos += LARGO_IV }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, derivarClave(contrasena, sal), GCMParameterSpec(128, iv))
        cipher.updateAAD(CABECERA)
        val json = try {
            cipher.doFinal(bytes, pos, bytes.size - pos)
        } catch (e: AEADBadTagException) {
            throw ContrasenaIncorrectaException()
        }
        return try {
            SerializadorDatos.desdeJson(String(json, Charsets.UTF_8))
        } catch (e: Exception) {
            throw CopiaInvalidaException()
        }
    }

    private fun derivarClave(contrasena: CharArray, sal: ByteArray): SecretKey {
        val spec = PBEKeySpec(contrasena, sal, ITERACIONES, 256)
        try {
            val bytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
            return SecretKeySpec(bytes, "AES")
        } finally {
            spec.clearPassword()
        }
    }
}
