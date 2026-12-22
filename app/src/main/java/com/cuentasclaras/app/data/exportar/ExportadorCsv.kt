package com.cuentasclaras.app.data.exportar

import com.cuentasclaras.app.domain.CalculadoraPrestamos
import com.cuentasclaras.app.domain.CalculadoraPresupuesto
import com.cuentasclaras.app.domain.GestorMeses
import com.cuentasclaras.app.domain.model.DatosApp
import com.cuentasclaras.app.domain.model.TipoGasto
import com.cuentasclaras.app.util.Formato
import java.time.LocalDate

/**
 * Genera un archivo CSV que Excel abre directamente.
 * - Separador ";" porque Excel en español lo usa por defecto.
 * - Empieza con BOM (\uFEFF) para que Excel muestre bien las tildes.
 * - Los valores van como números sin "$" para poder sumarlos en Excel.
 */
object ExportadorCsv {

    fun generar(datos: DatosApp, hoy: LocalDate = LocalDate.now()): String {
        val sb = StringBuilder("\uFEFF")
        sb.appendLine("Cuentas Claras;Exportado el $hoy")

        val meses = datos.meses.map { it.mes }.distinct().sortedDescending()
        for (mes in meses) {
            val p = GestorMeses.presupuestoDe(datos, mes) ?: continue
            val calc = CalculadoraPresupuesto
            sb.appendLine()
            sb.appendLine("Mes;${Formato.tituloMes(mes)};${if (p.cerrado) "Cerrado" else "Abierto"}")
            sb.appendLine("Ingreso;${p.ingreso}")
            sb.appendLine("Gasto;Tipo;Valor;Estado")
            p.gastos.forEach { g ->
                val tipo = when (g.tipo) {
                    TipoGasto.FIJO -> "Fijo"
                    TipoGasto.CUOTAS -> "Cuotas"
                    TipoGasto.OCASIONAL -> "Solo este mes"
                }
                val estado = if (g.id in p.pagados) "Pagado" else "Pendiente"
                sb.appendLine("${celda(g.nombre)};$tipo;${g.valor};$estado")
            }
            sb.appendLine("Total gastos;;${calc.totalGastos(p)};")
            sb.appendLine("Pagado;;${calc.totalPagado(p)};")
            sb.appendLine("Pendiente;;${calc.totalPendiente(p)};")
            sb.appendLine("Disponible;;${calc.disponible(p)};")
            p.distribucion.forEach { d ->
                sb.appendLine("${celda(d.nombre)} (${d.porcentaje}%);;${calc.montoDestino(p, d)};")
            }
            p.aportes.forEach { (metaId, monto) ->
                val nombre = p.metas.firstOrNull { it.id == metaId }?.nombre ?: "Meta"
                sb.appendLine("Aporte a ${celda(nombre)};;$monto;")
            }
        }

        sb.appendLine()
        sb.appendLine("Metas de ahorro")
        sb.appendLine("Meta;Objetivo;Parte del ahorro;Aporte del mes;Acumulado;Falta")
        val abierto = GestorMeses.presupuestoAbierto(datos)
        abierto.metas.forEach { m ->
            val parte = Formato.parte(CalculadoraPresupuesto.parteDeMeta(abierto, m))
            sb.appendLine(
                "${celda(m.nombre)};${m.montoObjetivo};$parte;${CalculadoraPresupuesto.aporteDelMes(abierto, m)};" +
                    "${m.acumulado};${CalculadoraPresupuesto.faltaMeta(m)}",
            )
        }
        if (datos.prestamos.isNotEmpty()) {
            sb.appendLine()
            sb.appendLine("Préstamos")
            sb.appendLine("Nombre;Fecha;Prestado;Interés;Debe devolver;Cuotas;Abonado;Saldo")
            datos.prestamos.forEach { p ->
                val calc = CalculadoraPrestamos
                sb.appendLine(
                    "${celda(p.nombre)};${p.fecha};${p.monto};${Formato.parte(p.interes)};${calc.totalADevolver(p)};" +
                        "${p.cuotas ?: ""};${calc.abonado(p)};${calc.saldo(p)}",
                )
            }
        }
        return sb.toString()
    }

    /**
     * Prepara un texto escrito por el usuario para una celda del CSV:
     * 1. Si empieza con = + - @ (o tabulación/retorno), Excel lo tomaría como fórmula
     *    ("inyección de fórmulas"): se le antepone un apóstrofo para que sea solo texto.
     * 2. Pone comillas si tiene ";", comillas o saltos de línea, como pide el formato CSV.
     */
    internal fun celda(texto: String): String {
        val seguro = if (texto.isNotEmpty() && texto[0] in INICIOS_PELIGROSOS) "'$texto" else texto
        return if (seguro.any { it == ';' || it == '"' || it == '\n' || it == '\r' }) {
            "\"" + seguro.replace("\"", "\"\"") + "\""
        } else {
            seguro
        }
    }

    private val INICIOS_PELIGROSOS = charArrayOf('=', '+', '-', '@', '\t', '\r')
}
