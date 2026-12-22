package com.cuentasclaras.app.ui.ajustes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cuentasclaras.app.R
import com.cuentasclaras.app.domain.CalculadoraPresupuesto
import com.cuentasclaras.app.domain.GestorMeses
import com.cuentasclaras.app.domain.model.DatosApp
import com.cuentasclaras.app.domain.model.ModoTema
import com.cuentasclaras.app.ui.components.BotonPrincipal
import com.cuentasclaras.app.ui.components.CampoDinero
import com.cuentasclaras.app.ui.components.Chip
import com.cuentasclaras.app.ui.components.Encabezado
import com.cuentasclaras.app.ui.components.FilaAccion
import com.cuentasclaras.app.ui.components.FilaInterruptor
import com.cuentasclaras.app.ui.components.SelectorSegmentado
import com.cuentasclaras.app.ui.components.TarjetaGlass
import com.cuentasclaras.app.ui.components.TarjetaTip
import com.cuentasclaras.app.ui.components.Tips
import com.cuentasclaras.app.ui.inicio.colorDestino
import com.cuentasclaras.app.ui.theme.CuentasClarasTema
import com.cuentasclaras.app.util.Formato
import kotlin.math.roundToInt

private val Temas = listOf(ModoTema.SISTEMA, ModoTema.CLARO, ModoTema.OSCURO)

/** Ajustes: ingreso, porcentajes, apariencia, seguridad, recordatorios y datos. */
@Composable
fun AjustesScreen(
    datos: DatosApp,
    onCambiarIngreso: (Long) -> Unit,
    onCambiarPorcentajes: (List<Int>) -> Unit,
    onCambiarTema: (ModoTema) -> Unit,
    onCambiarBloqueo: (Boolean) -> Unit,
    onCambiarRecordatorios: (Boolean) -> Unit,
    onExportar: () -> Unit,
    onCrearCopia: () -> Unit,
    onRestaurarCopia: () -> Unit,
    versionApp: String,
    onAtras: () -> Unit,
    onComoFunciona: () -> Unit,
    onReiniciarTips: () -> Unit,
    onTipVisto: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colores = CuentasClarasTema.colores
    val presupuesto = GestorMeses.presupuestoAbierto(datos)
    val totalGastos = CalculadoraPresupuesto.totalGastos(presupuesto)

    var ingreso by rememberSaveable(datos.ingreso) { mutableStateOf(datos.ingreso.toString()) }
    val porcentajesGuardados = datos.distribucion.map { it.porcentaje }
    var porcentajes by rememberSaveable(porcentajesGuardados) { mutableStateOf(porcentajesGuardados) }
    val ingresoNumero = Formato.aNumero(ingreso) ?: 0L
    val disponible = ingresoNumero - totalGastos
    val total = porcentajes.sum()

    Column(modifier = modifier.fillMaxSize()) {
        Encabezado(titulo = "Ajustes", onAtras = onAtras)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (Tips.AJUSTES !in datos.ajustes.tipsVistos) {
                TarjetaTip(
                    titulo = "Lo más importante de Ajustes",
                    puntos = listOf(
                        "Pon aquí tu ingreso mensual: es la base de todos los cálculos.",
                        "Crea una copia de seguridad de vez en cuando. Si cambias de celular o desinstalas la app, es la única forma de recuperar tus datos.",
                        "Si quieres más privacidad, activa el bloqueo con huella.",
                    ),
                    onEntendido = { onTipVisto(Tips.AJUSTES) },
                )
            }

            // ---- Ingreso ----
            TarjetaGlass {
                CampoDinero(digitos = ingreso, onCambio = { ingreso = it }, etiqueta = "Ingreso mensual")
                Text(
                    "Gastos ${Formato.moneda(totalGastos)} · disponible ${Formato.moneda(disponible)}",
                    color = colores.textoSuave,
                    fontSize = 12.sp,
                )
                if (ingresoNumero != datos.ingreso) {
                    BotonPrincipal("Guardar ingreso", { onCambiarIngreso(ingresoNumero) }, modifier = Modifier.fillMaxWidth())
                }
            }

            // ---- Distribución ----
            TarjetaGlass(espacio = 12.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Distribución del disponible", fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    if (total == 100) {
                        Chip("Total 100%", colores.textoAcento, colores.acentoSuave)
                    } else {
                        Chip("Total $total% · debe ser 100%", colores.alerta, colores.alertaSuave)
                    }
                }
                datos.distribucion.forEachIndexed { indice, destino ->
                    val valor = porcentajes.getOrElse(indice) { 0 }
                    val color = colorDestino(destino.tipo, colores)
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(10.dp).clip(CircleShape).background(color))
                            Text(
                                destino.nombre,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(start = 8.dp).weight(1f),
                            )
                            Text("$valor%", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text(
                                " · ${Formato.moneda(maxOf(0L, disponible) * valor / 100)}",
                                color = colores.textoSuave,
                                fontSize = 13.sp,
                            )
                        }
                        Slider(
                            value = valor.toFloat(),
                            onValueChange = { nuevo ->
                                val redondeado = (nuevo / 5f).roundToInt() * 5
                                porcentajes = porcentajes.toMutableList().also { it[indice] = redondeado }
                            },
                            valueRange = 0f..100f,
                            steps = 19,
                            colors = SliderDefaults.colors(
                                thumbColor = color,
                                activeTrackColor = color,
                                inactiveTrackColor = colores.pista,
                                activeTickColor = color.copy(alpha = 0f),
                                inactiveTickColor = color.copy(alpha = 0f),
                            ),
                            modifier = Modifier.semantics { contentDescription = "Porcentaje de ${destino.nombre}" },
                        )
                    }
                }
                if (porcentajes != porcentajesGuardados) {
                    BotonPrincipal(
                        "Guardar distribución",
                        { onCambiarPorcentajes(porcentajes) },
                        modifier = Modifier.fillMaxWidth(),
                        habilitado = total == 100,
                    )
                }
            }

            // ---- Apariencia ----
            TarjetaGlass {
                Text("Apariencia", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                SelectorSegmentado(
                    opciones = listOf("Sistema", "Claro", "Oscuro"),
                    seleccionado = Temas.indexOf(datos.ajustes.tema),
                    onSeleccion = { onCambiarTema(Temas[it]) },
                )
            }

            // ---- Seguridad y recordatorios ----
            TarjetaGlass(contentPadding = PaddingValues(8.dp), espacio = 0.dp) {
                FilaInterruptor(
                    titulo = "Bloqueo con huella",
                    detalle = "Pide tu huella o PIN al abrir la app",
                    activo = datos.ajustes.bloqueo,
                    onCambio = onCambiarBloqueo,
                )
                FilaInterruptor(
                    titulo = "Recordatorios de pago",
                    detalle = "Aviso el día de pago de cada gasto (usa el campo \"Día de pago\")",
                    activo = datos.ajustes.recordatorios,
                    onCambio = onCambiarRecordatorios,
                )
            }

            // ---- Datos ----
            TarjetaGlass(contentPadding = PaddingValues(8.dp), espacio = 0.dp) {
                FilaAccion(
                    icono = R.drawable.ic_descargar,
                    titulo = "Exportar a Excel",
                    detalle = "CSV sin cifrar: guárdalo en un lugar seguro",
                    onClick = onExportar,
                    mostrarFlecha = true,
                )
                FilaAccion(
                    icono = R.drawable.ic_candado,
                    titulo = "Crear copia de seguridad",
                    detalle = "Archivo cifrado con contraseña",
                    onClick = onCrearCopia,
                    mostrarFlecha = true,
                )
                FilaAccion(
                    icono = R.drawable.ic_restaurar,
                    titulo = "Restaurar copia",
                    detalle = "Reemplaza los datos actuales",
                    onClick = onRestaurarCopia,
                    mostrarFlecha = true,
                )
            }

            // ---- Ayuda ----
            TarjetaGlass(contentPadding = PaddingValues(8.dp), espacio = 0.dp) {
                FilaAccion(
                    icono = R.drawable.ic_idea,
                    titulo = "Cómo funciona la app",
                    detalle = "Vuelve a ver la guía de bienvenida",
                    onClick = onComoFunciona,
                    mostrarFlecha = true,
                )
                FilaAccion(
                    icono = R.drawable.ic_restaurar,
                    titulo = "Volver a mostrar los consejos",
                    detalle = "Reaparecen en cada pestaña hasta que toques \"Entendido\"",
                    onClick = onReiniciarTips,
                )
            }

            Text(
                "Tus datos se guardan cifrados solo en este teléfono. La app no usa internet.\nCuentas Claras $versionApp",
                color = colores.textoSuave,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
            )
        }
    }
}
