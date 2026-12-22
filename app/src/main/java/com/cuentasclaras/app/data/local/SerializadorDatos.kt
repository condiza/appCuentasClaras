package com.cuentasclaras.app.data.local

import com.cuentasclaras.app.domain.model.Abono
import com.cuentasclaras.app.domain.model.Ajustes
import com.cuentasclaras.app.domain.model.DatosApp
import com.cuentasclaras.app.domain.model.Destino
import com.cuentasclaras.app.domain.model.Gasto
import com.cuentasclaras.app.domain.model.IconoMeta
import com.cuentasclaras.app.domain.model.MetaAhorro
import com.cuentasclaras.app.domain.model.ModoTema
import com.cuentasclaras.app.domain.model.PARTE_TOTAL
import com.cuentasclaras.app.domain.model.Prestamo
import com.cuentasclaras.app.domain.model.RegistroMes
import com.cuentasclaras.app.domain.model.TipoDestino
import com.cuentasclaras.app.domain.model.TipoGasto
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.YearMonth

/**
 * Convierte [DatosApp] a texto JSON y de vuelta.
 * Usa org.json, que viene incluido en Android (no necesita librerías extra).
 * El campo "v" (versión) permite cambiar el formato en el futuro sin perder datos.
 * v2: las metas guardan "parte" (porción del ahorro) en lugar de un aporte fijo.
 * v3: se agregan los préstamos (opcionales: los datos viejos quedan sin préstamos).
 */
object SerializadorDatos {

    private const val VERSION = 3

    fun aJson(d: DatosApp): String = JSONObject().apply {
        put("v", VERSION)
        put("ingreso", d.ingreso)
        put("gastos", JSONArray().apply { d.gastos.forEach { put(gasto(it)) } })
        put("distribucion", JSONArray().apply { d.distribucion.forEach { put(destino(it)) } })
        put("metas", JSONArray().apply { d.metas.forEach { put(meta(it)) } })
        put("mesAbierto", d.mesAbierto.toString())
        put("meses", JSONArray().apply { d.meses.forEach { put(registro(it)) } })
        put("ajustes", JSONObject().apply {
            put("tema", d.ajustes.tema.name)
            put("bloqueo", d.ajustes.bloqueo)
            put("recordatorios", d.ajustes.recordatorios)
            put("bienvenida", d.ajustes.bienvenidaVista)
            put("tips", JSONArray().apply { d.ajustes.tipsVistos.forEach { put(it) } })
        })
        put("siguienteId", d.siguienteId)
        put("prestamos", JSONArray().apply { d.prestamos.forEach { put(prestamo(it)) } })
    }.toString()

    fun desdeJson(texto: String): DatosApp {
        val o = JSONObject(texto)
        val ajustes = o.optJSONObject("ajustes")
        return DatosApp(
            ingreso = o.getLong("ingreso"),
            gastos = lista(o.getJSONArray("gastos")) { leerGasto(it) },
            distribucion = lista(o.getJSONArray("distribucion")) { leerDestino(it) },
            metas = leerMetas(o.getJSONArray("metas")),
            mesAbierto = YearMonth.parse(o.getString("mesAbierto")),
            meses = lista(o.getJSONArray("meses")) { leerRegistro(it) },
            ajustes = Ajustes(
                tema = enumSeguro(ajustes?.optString("tema"), ModoTema.SISTEMA),
                bloqueo = ajustes?.optBoolean("bloqueo", false) ?: false,
                recordatorios = ajustes?.optBoolean("recordatorios", false) ?: false,
                bienvenidaVista = ajustes?.optBoolean("bienvenida", false) ?: false,
                tipsVistos = ajustes?.optJSONArray("tips")?.let { arr -> (0 until arr.length()).map { arr.getString(it) }.toSet() }
                    ?: emptySet(),
            ),
            siguienteId = o.optLong("siguienteId", 1000),
            prestamos = o.optJSONArray("prestamos")?.let { arr -> lista(arr) { leerPrestamo(it) } } ?: emptyList(),
        )
    }

    // ---------- Escritura ----------

    private fun gasto(g: Gasto) = JSONObject().apply {
        put("id", g.id)
        put("nombre", g.nombre)
        put("valor", g.valor)
        put("tipo", g.tipo.name)
        g.cuotasRestantes?.let { put("cuotas", it) }
        g.diaPago?.let { put("dia", it) }
    }

    private fun destino(d: Destino) = JSONObject().apply {
        put("id", d.id)
        put("nombre", d.nombre)
        put("porcentaje", d.porcentaje)
        put("tipo", d.tipo.name)
    }

    private fun meta(m: MetaAhorro) = JSONObject().apply {
        put("id", m.id)
        put("nombre", m.nombre)
        put("objetivo", m.montoObjetivo)
        put("parte", m.parteAhorro)
        put("acumulado", m.acumulado)
        put("icono", m.icono.name)
        put("color", m.color)
    }

    private fun prestamo(p: Prestamo) = JSONObject().apply {
        put("id", p.id)
        put("nombre", p.nombre)
        put("monto", p.monto)
        put("interes", p.interes)
        p.cuotas?.let { put("cuotas", it) }
        put("fecha", p.fecha.toString())
        put("abonos", JSONArray().apply {
            p.abonos.forEach { a ->
                put(JSONObject().apply {
                    put("id", a.id)
                    put("fecha", a.fecha.toString())
                    put("monto", a.monto)
                })
            }
        })
    }

    private fun registro(r: RegistroMes) = JSONObject().apply {
        put("mes", r.mes.toString())
        put("pagados", JSONArray().apply { r.pagados.forEach { put(it) } })
        put("aportes", JSONObject().apply { r.aportes.forEach { (id, monto) -> put(id.toString(), monto) } })
        put("cerrado", r.cerrado)
        if (r.cerrado) {
            put("ingreso", r.ingreso)
            put("gastos", JSONArray().apply { r.gastos.forEach { put(gasto(it)) } })
            put("distribucion", JSONArray().apply { r.distribucion.forEach { put(destino(it)) } })
            put("metas", JSONArray().apply { r.metas.forEach { put(meta(it)) } })
        }
    }

    // ---------- Lectura ----------

    private fun leerGasto(o: JSONObject) = Gasto(
        id = o.getLong("id"),
        nombre = o.getString("nombre"),
        valor = o.getLong("valor"),
        tipo = enumSeguro(o.optString("tipo"), TipoGasto.FIJO),
        cuotasRestantes = if (o.has("cuotas")) o.getInt("cuotas") else null,
        diaPago = if (o.has("dia")) o.getInt("dia") else null,
    )

    private fun leerDestino(o: JSONObject) = Destino(
        id = o.getLong("id"),
        nombre = o.getString("nombre"),
        porcentaje = o.getInt("porcentaje"),
        tipo = enumSeguro(o.optString("tipo"), TipoDestino.OTRO),
    )

    /**
     * Lee las metas. Los datos de la versión 1 no traen "parte": en ese caso el
     * ahorro se reparte por igual entre las metas (con una sola, recibe todo).
     */
    private fun leerMetas(arreglo: JSONArray): List<MetaAhorro> {
        val metas = lista(arreglo) { leerMeta(it) }
        if (metas.none { it.parteAhorro < 0 }) return metas
        val igual = if (metas.isEmpty()) 0 else PARTE_TOTAL / metas.size
        return metas.map { if (it.parteAhorro < 0) it.copy(parteAhorro = igual) else it }
    }

    private fun leerMeta(o: JSONObject) = MetaAhorro(
        id = o.getLong("id"),
        nombre = o.getString("nombre"),
        montoObjetivo = o.getLong("objetivo"),
        parteAhorro = o.optInt("parte", -1),
        acumulado = o.getLong("acumulado"),
        icono = enumSeguro(o.optString("icono"), IconoMeta.AHORRO),
        color = o.optInt("color", 0),
    )

    private fun leerPrestamo(o: JSONObject) = Prestamo(
        id = o.getLong("id"),
        nombre = o.getString("nombre"),
        monto = o.getLong("monto"),
        interes = o.optInt("interes", 0),
        cuotas = if (o.has("cuotas")) o.getInt("cuotas") else null,
        fecha = LocalDate.parse(o.getString("fecha")),
        abonos = o.optJSONArray("abonos")?.let { arr ->
            lista(arr) { a -> Abono(a.getLong("id"), LocalDate.parse(a.getString("fecha")), a.getLong("monto")) }
        } ?: emptyList(),
    )

    private fun leerRegistro(o: JSONObject): RegistroMes {
        val aportesJson = o.optJSONObject("aportes") ?: JSONObject()
        val aportes = mutableMapOf<Long, Long>()
        aportesJson.keys().forEach { clave -> aportes[clave.toLong()] = aportesJson.getLong(clave) }
        val pagadosJson = o.optJSONArray("pagados") ?: JSONArray()
        return RegistroMes(
            mes = YearMonth.parse(o.getString("mes")),
            pagados = (0 until pagadosJson.length()).map { pagadosJson.getLong(it) }.toSet(),
            aportes = aportes,
            cerrado = o.optBoolean("cerrado", false),
            ingreso = o.optLong("ingreso", 0),
            gastos = o.optJSONArray("gastos")?.let { arr -> lista(arr) { leerGasto(it) } } ?: emptyList(),
            distribucion = o.optJSONArray("distribucion")?.let { arr -> lista(arr) { leerDestino(it) } } ?: emptyList(),
            metas = o.optJSONArray("metas")?.let { leerMetas(it) } ?: emptyList(),
        )
    }

    private fun <T> lista(arreglo: JSONArray, leer: (JSONObject) -> T): List<T> =
        (0 until arreglo.length()).map { leer(arreglo.getJSONObject(it)) }

    private inline fun <reified E : Enum<E>> enumSeguro(nombre: String?, porDefecto: E): E =
        enumValues<E>().firstOrNull { it.name == nombre } ?: porDefecto
}
