package com.cuentasclaras.app.ui.metas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cuentasclaras.app.domain.CalculadoraPresupuesto
import com.cuentasclaras.app.domain.GestorMeses
import com.cuentasclaras.app.domain.model.DatosApp
import com.cuentasclaras.app.ui.components.BotonPrincipal
import com.cuentasclaras.app.ui.components.BotonSecundario
import com.cuentasclaras.app.ui.components.Encabezado
import com.cuentasclaras.app.ui.components.TarjetaGlass
import com.cuentasclaras.app.ui.theme.CuentasClarasTema
import com.cuentasclaras.app.util.Formato

/**
 * Repartir el ahorro del mes entre todas las metas activas a la vez.
 * Solo tiene sentido con 2 o más metas (con una sola, recibe todo).
 */
@Composable
fun RepartirAhorroScreen(
    datos: DatosApp,
    onGuardar: (Map<Long, Int>) -> Unit,
    onCancelar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colores = CuentasClarasTema.colores
    val presupuesto = GestorMeses.presupuestoAbierto(datos)
    val activas = CalculadoraPresupuesto.metasActivas(presupuesto)
    val ahorroMes = CalculadoraPresupuesto.montoAhorro(presupuesto)
    val inicial = remember { activas.associate { it.id to CalculadoraPresupuesto.parteDeMeta(presupuesto, it) } }
    var reparto by remember { mutableStateOf(inicial) }

    Column(modifier = modifier.fillMaxSize()) {
        Encabezado(
            titulo = "Repartir ahorro",
            subtitulo = "${Formato.moneda(ahorroMes)} de ${Formato.nombreMes(datos.mesAbierto)} entre ${activas.size} metas",
            onAtras = onCancelar,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TarjetaGlass(espacio = 12.dp) {
                Text(
                    "Mueve la barra o escribe el valor en pesos y se calcula el porcentaje. " +
                        "Si subes una meta y te pasas del 100 %, las demás bajan en proporción. " +
                        "Cada mes se aplica el mismo porcentaje al ahorro real (sube cuando terminan cuotas, baja si agregas gastos).",
                    color = colores.textoSuave,
                    fontSize = 13.sp,
                )
                EditorReparto(
                    filas = activas.map { FilaReparto(it.id, it.nombre, it.icono, it.color) },
                    reparto = reparto,
                    ahorroMes = ahorroMes,
                    onCambio = { reparto = it },
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colores.superficieBarra)
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            BotonSecundario("Cancelar", onCancelar, modifier = Modifier.weight(1f))
            BotonPrincipal("Guardar reparto", { onGuardar(reparto) }, modifier = Modifier.weight(2f))
        }
    }
}
