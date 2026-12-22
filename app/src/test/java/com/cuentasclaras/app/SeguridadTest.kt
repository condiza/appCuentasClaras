package com.cuentasclaras.app

import com.cuentasclaras.app.data.DatosEjemplo
import com.cuentasclaras.app.data.exportar.ContrasenaIncorrectaException
import com.cuentasclaras.app.data.exportar.CopiaInvalidaException
import com.cuentasclaras.app.data.exportar.CopiaSeguridad
import com.cuentasclaras.app.data.exportar.ExportadorCsv
import com.cuentasclaras.app.data.local.SerializadorDatos
import com.cuentasclaras.app.domain.GestorPrestamos
import com.cuentasclaras.app.domain.ValidadorDatos
import com.cuentasclaras.app.domain.model.Gasto
import com.cuentasclaras.app.domain.model.Prestamo
import com.cuentasclaras.app.domain.model.TipoGasto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.security.SecureRandom
import java.time.LocalDate
import java.time.YearMonth
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * Pruebas de vulneración: intentan abrir, alterar o abusar de las copias de
 * seguridad y de la exportación como lo haría alguien que consiguió el archivo.
 */
class SeguridadTest {

    private val clave = "ClaveSegura2026".toCharArray()
    private val datos = DatosEjemplo.datosIniciales(YearMonth.of(2026, 12)).let {
        GestorPrestamos.guardarPrestamo(it, Prestamo(0, "Juan", 100_000, interes = 1_000, cuotas = 3, fecha = LocalDate.of(2026, 12, 1)))
    }

    private fun copia() = CopiaSeguridad.crear(datos, clave.copyOf())

    private inline fun <reified E : Exception> esperar(bloque: () -> Unit) {
        try {
            bloque()
            fail("Se esperaba ${E::class.simpleName}")
        } catch (e: Exception) {
            assertTrue("Se esperaba ${E::class.simpleName} pero salió ${e::class.simpleName}", e is E)
        }
    }

    // ---------------------------------------------------------------- Copias de seguridad

    @Test
    fun copiaValidaSeRestauraIgual() {
        assertEquals(datos, CopiaSeguridad.restaurar(copia(), clave.copyOf()))
    }

    @Test
    fun contrasenaIncorrectaNoAbreLaCopia() {
        val bytes = copia()
        esperar<ContrasenaIncorrectaException> { CopiaSeguridad.restaurar(bytes, "ClaveSegura2025".toCharArray()) }
    }

    @Test
    fun laCopiaNoTieneDatosEnTextoPlano() {
        val texto = String(copia(), Charsets.ISO_8859_1)
        listOf("Arriendo", "Juan", "Viaje", "3000000", "ingreso").forEach {
            assertFalse("La copia deja ver \"$it\"", texto.contains(it))
        }
    }

    @Test
    fun dosCopiasDeLosMismosDatosSonDistintas() {
        // Sal e IV aleatorios: no se puede saber si dos copias tienen lo mismo.
        assertFalse(copia().contentEquals(copia()))
    }

    @Test
    fun cambiarUnSoloByteSeDetecta() {
        val original = copia()
        for (posicion in listOf(original.size - 1, original.size / 2, 5 + 16 + 12)) {
            val alterada = original.copyOf()
            alterada[posicion] = (alterada[posicion].toInt() xor 0x01).toByte()
            esperar<ContrasenaIncorrectaException> { CopiaSeguridad.restaurar(alterada, clave.copyOf()) }
        }
    }

    @Test
    fun cambiarLaCabeceraParaBajarLaSeguridadNoFunciona() {
        // Un atacante cambia "CCBK2" por "CCBK1" para que se use la versión con menos vueltas.
        val alterada = copia().also { it[4] = '1'.code.toByte() }
        esperar<ContrasenaIncorrectaException> { CopiaSeguridad.restaurar(alterada, clave.copyOf()) }
    }

    @Test
    fun archivoBasuraSeRechaza() {
        val basura = ByteArray(2_000).also { SecureRandom().nextBytes(it) }
        esperar<CopiaInvalidaException> { CopiaSeguridad.restaurar(basura, clave.copyOf()) }
        esperar<CopiaInvalidaException> { CopiaSeguridad.restaurar(ByteArray(0), clave.copyOf()) }
        esperar<CopiaInvalidaException> { CopiaSeguridad.restaurar("CCBK2".toByteArray(), clave.copyOf()) }
    }

    @Test
    fun archivoGiganteSeRechazaSinProcesarlo() {
        val gigante = ByteArray(CopiaSeguridad.TAMANO_MAXIMO + 1).also { "CCBK2".toByteArray().copyInto(it) }
        esperar<CopiaInvalidaException> { CopiaSeguridad.restaurar(gigante, clave.copyOf()) }
    }

    @Test
    fun contrasenaCortaNoSePermite() {
        esperar<IllegalArgumentException> { CopiaSeguridad.crear(datos, "1234567".toCharArray()) }
    }

    @Test
    fun copiaConDatosImposiblesSeRechaza() {
        // Alguien con la contraseña arma una copia con valores que romperían la app.
        val malos = datos.copy(ingreso = -5)
        val bytes = CopiaSeguridad.crear(malos, clave.copyOf())
        esperar<CopiaInvalidaException> { CopiaSeguridad.restaurar(bytes, clave.copyOf()) }
    }

    @Test
    fun copiasDeLaVersion100SeSiguenAbriendo() {
        val v1 = crearCopiaVersion1(datos, clave.copyOf())
        assertEquals(datos, CopiaSeguridad.restaurar(v1, clave.copyOf()))
    }

    // ---------------------------------------------------------------- Validación de datos

    @Test
    fun datosNormalesSonValidos() {
        assertTrue(ValidadorDatos.esValido(datos))
    }

    @Test
    fun datosAbsurdosSeDetectan() {
        val casos = listOf(
            "porcentajes que no suman 100" to datos.copy(distribucion = datos.distribucion.map { it.copy(porcentaje = 50) }),
            "monto gigante" to datos.copy(gastos = datos.gastos + Gasto(9_999, "X", Long.MAX_VALUE, TipoGasto.FIJO)),
            "nombre enorme" to datos.copy(gastos = datos.gastos + Gasto(9_999, "a".repeat(10_000), 1, TipoGasto.FIJO)),
            "ids repetidos" to datos.copy(gastos = datos.gastos + datos.gastos.first()),
            "día de pago 45" to datos.copy(gastos = datos.gastos.map { it.copy(diaPago = 45) }),
            "interés negativo" to datos.copy(prestamos = datos.prestamos.map { it.copy(interes = -100) }),
            "siguienteId viejo" to datos.copy(siguienteId = 1),
        )
        casos.forEach { (nombre, malos) -> assertFalse("No detectó: $nombre", ValidadorDatos.esValido(malos)) }
    }

    // ---------------------------------------------------------------- Exportar CSV

    @Test
    fun formulasEnNombresNoSeEjecutanEnExcel() {
        assertEquals("'=HYPERLINK(\"http://x\")".let { "\"" + it.replace("\"", "\"\"") + "\"" },
            ExportadorCsv.celda("=HYPERLINK(\"http://x\")"))
        assertEquals("'+57300", ExportadorCsv.celda("+57300"))
        assertEquals("'-2+3", ExportadorCsv.celda("-2+3"))
        assertEquals("'@SUMA(A1)", ExportadorCsv.celda("@SUMA(A1)"))
        assertEquals("Arriendo", ExportadorCsv.celda("Arriendo"))
        assertEquals("\"Pago; casa\"", ExportadorCsv.celda("Pago; casa"))
    }

    @Test
    fun csvCompletoNoTieneCeldasConFormula() {
        val conTrampa = datos.copy(gastos = datos.gastos + Gasto(9_999, "=cmd|' /C calc'!A0", 1, TipoGasto.FIJO), siguienteId = 10_000)
        val csv = ExportadorCsv.generar(conTrampa, LocalDate.of(2026, 12, 21))
        csv.lineSequence().forEach { linea ->
            linea.split(';').forEach { celda ->
                assertFalse("Celda peligrosa: $celda", celda.trimStart('"').startsWith("="))
            }
        }
    }

    // ---------------------------------------------------------------- Ayudas

    /** Arma una copia con el formato de la versión 1.0.0 ("CCBK1", 120.000 vueltas). */
    private fun crearCopiaVersion1(d: com.cuentasclaras.app.domain.model.DatosApp, contrasena: CharArray): ByteArray {
        val cabecera = "CCBK1".toByteArray(Charsets.US_ASCII)
        val sal = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val iv = ByteArray(12).also { SecureRandom().nextBytes(it) }
        val claveBytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            .generateSecret(PBEKeySpec(contrasena, sal, 120_000, 256)).encoded
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(claveBytes, "AES"), GCMParameterSpec(128, iv))
        cipher.updateAAD(cabecera)
        return cabecera + sal + iv + cipher.doFinal(SerializadorDatos.aJson(d).toByteArray(Charsets.UTF_8))
    }

    @Test
    fun ayudaV1EsDistintaDeV2() {
        assertNotEquals(String(copia().copyOfRange(0, 5)), String(crearCopiaVersion1(datos, clave.copyOf()).copyOfRange(0, 5)))
    }
}
