package com.cuentasclaras.app.data.local

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Cifra y descifra bytes con AES-256-GCM.
 *
 * La clave vive dentro del Android Keystore (hardware seguro del teléfono):
 * se crea la primera vez y nunca sale de ahí, ni siquiera la app puede leerla.
 * Formato del resultado: [largo del IV (1 byte)][IV][datos cifrados + etiqueta].
 */
class CifradorKeystore(private val alias: String = "cuentas_claras_datos") {

    private val keyStore: KeyStore = KeyStore.getInstance(PROVEEDOR).apply { load(null) }

    fun cifrar(datos: ByteArray): ByteArray {
        val cipher = Cipher.getInstance(TRANSFORMACION)
        cipher.init(Cipher.ENCRYPT_MODE, clave())
        val iv = cipher.iv
        return byteArrayOf(iv.size.toByte()) + iv + cipher.doFinal(datos)
    }

    fun descifrar(bytes: ByteArray): ByteArray {
        // GCM usa IV de 12 bytes y etiqueta de 16: cualquier otra cosa es un archivo dañado.
        require(bytes.size > 1 + LARGO_IV + 16 && bytes[0].toInt() == LARGO_IV) { "Archivo cifrado inválido" }
        val largoIv = bytes[0].toInt()
        val iv = bytes.copyOfRange(1, 1 + largoIv)
        val cipher = Cipher.getInstance(TRANSFORMACION)
        cipher.init(Cipher.DECRYPT_MODE, clave(), GCMParameterSpec(128, iv))
        return cipher.doFinal(bytes, 1 + largoIv, bytes.size - 1 - largoIv)
    }

    private fun clave(): SecretKey {
        (keyStore.getKey(alias, null) as? SecretKey)?.let { return it }
        val generador = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, PROVEEDOR)
        generador.init(
            KeyGenParameterSpec.Builder(
                alias,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build(),
        )
        return generador.generateKey()
    }

    private companion object {
        const val PROVEEDOR = "AndroidKeyStore"
        const val TRANSFORMACION = "AES/GCM/NoPadding"
        const val LARGO_IV = 12
    }
}
