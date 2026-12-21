package com.cuentasclaras.app.ui.metas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cuentasclaras.app.domain.RepartoAhorro
import com.cuentasclaras.app.domain.model.IconoMeta
import com.cuentasclaras.app.domain.model.PARTE_TOTAL
import com.cuentasclaras.app.ui.components.CampoDinero
import com.cuentasclaras.app.ui.recurso
import com.cuentasclaras.app.ui.theme.CuentasClarasTema
import com.cuentasclaras.app.util.Formato
import kotlin.math.roundToInt

/** Una meta dentro del editor de reparto. */
data class FilaReparto(
    val id: Long,
    val nombre: String,
    val icono: IconoMeta,
    val color: Int,
    /** true para la meta que se está creando o editando. */
    val resaltada: Boolean = false,
)

/**
 * Reparte el ahorro del mes entre varias metas.
 * Cada meta tiene una barra (de 1 % en 1 %) y un campo para escribir el valor
 * en pesos; el valor se convierte al porcentaje equivalente. Si una meta sube
 * y el total pasa de 100 %, las demás bajan en proporción.
 *
 * @param reparto id de meta -> parte en centésimas de % (10000 = 100 %).
 */
@Composable
fun EditorReparto(
    filas: List<FilaReparto>,
    reparto: Map<Long, Int>,
    ahorroMes: Long,
    onCambio: (Map<Long, Int>) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colores = CuentasClarasTema.colores

    fun pesos(parte: Int): Long = ahorroMes * parte / PARTE_TOTAL
    fun digitosDe(parte: Int): String = pesos(parte).takeIf { it > 0 }?.toString() ?: ""

    // Texto de cada campo de valor. Se guarda aparte para no "pelear" con lo que
    // el usuario está escribiendo (el valor exacto se convierte a %).
    val textos = remember { mutableStateMapOf<Long, String>() }
    filas.forEach { fila -> if (fila.id !in textos) textos[fila.id] = digitosDe(reparto[fila.id] ?: 0) }

    fun aplicar(nuevo: Map<Long, Int>, escribiendo: Long?) {
        nuevo.forEach { (id, parte) -> if (id != escribiendo) textos[id] = digitosDe(parte) }
        onCambio(nuevo)
    }

    val total = RepartoAhorro.total(reparto)
    val sinAsignar = PARTE_TOTAL - total

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        filas.forEach { fila ->
            val parte = reparto[fila.id] ?: 0
            val color = colores.metas[fila.color.coerceIn(0, colores.metas.lastIndex)]
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (fila.resaltada) color.copy(alpha = 0.08f) else Color.Transparent)
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(color.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(painterResource(fila.icono.recurso()), contentDescription = null, tint = color, modifier = Modifier.size(17.dp))
                    }
                    Text(
                        fila.nombre,
                        fontSize = 14.sp,
                        fontWeight = if (fila.resaltada) FontWeight.ExtraBold else FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(Formato.parte(parte), fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = color)
                }
                Slider(
                    value = parte / 100f,
                    onValueChange = { nuevo ->
                        val enCentesimas = nuevo.roundToInt() * 100
                        if (enCentesimas != parte) aplicar(RepartoAhorro.ajustar(reparto, fila.id, enCentesimas), escribiendo = null)
                    },
                    valueRange = 0f..100f,
                    colors = SliderDefaults.colors(
                        thumbColor = color,
                        activeTrackColor = color,
                        inactiveTrackColor = colores.pista,
                    ),
                    modifier = Modifier.semantics { contentDescription = "Porcentaje del ahorro para ${fila.nombre}" },
                )
                CampoDinero(
                    digitos = textos[fila.id] ?: "",
                    onCambio = { digitos ->
                        val valor = Formato.aNumero(digitos) ?: 0L
                        // No se puede aportar más que todo el ahorro del mes.
                        val tope = if (valor > ahorroMes) ahorroMes else valor
                        textos[fila.id] = if (tope != valor) tope.toString() else digitos
                        val nuevaParte = if (ahorroMes <= 0L) 0
                        else ((tope * PARTE_TOTAL + ahorroMes / 2) / ahorroMes).toInt()
                        aplicar(RepartoAhorro.ajustar(reparto, fila.id, nuevaParte), escribiendo = fila.id)
                    },
                    etiqueta = "Valor al mes para ${fila.nombre}",
                    textoGrande = false,
                )
            }
        }

        Text(
            when {
                ahorroMes <= 0L -> "Este mes no hay ahorro para repartir."
                sinAsignar > 0 -> "Sin asignar: ${Formato.parte(sinAsignar)} (${Formato.moneda(pesos(sinAsignar))}) queda como ahorro libre."
                else -> "Todo el ahorro del mes (${Formato.moneda(ahorroMes)}) está repartido."
            },
            color = colores.textoSuave,
            fontSize = 12.sp,
        )
    }
}
