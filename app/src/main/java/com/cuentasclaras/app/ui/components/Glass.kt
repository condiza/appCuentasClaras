package com.cuentasclaras.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cuentasclaras.app.ui.theme.CuentasClarasTema

private data class Mancha(val x: Float, val y: Float, val radio: Float, val indiceColor: Int)

private val Manchas = listOf(
    Mancha(x = 0.05f, y = 0.08f, radio = 0.75f, indiceColor = 0),
    Mancha(x = 1.00f, y = 0.38f, radio = 0.65f, indiceColor = 1),
    Mancha(x = 0.05f, y = 0.70f, radio = 0.70f, indiceColor = 2),
    Mancha(x = 0.95f, y = 1.00f, radio = 0.65f, indiceColor = 3),
)

@Composable
fun FondoGlass(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val colores = CuentasClarasTema.colores
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colores.fondo)
            .drawBehind {
                Manchas.forEach { mancha ->
                    val color = colores.manchas[mancha.indiceColor]
                    val centro = Offset(size.width * mancha.x, size.height * mancha.y)
                    val radio = size.width * mancha.radio
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(color, color.copy(alpha = 0f)),
                            center = centro,
                            radius = radio,
                        ),
                        radius = radio,
                        center = centro,
                    )
                }
            },
        content = content,
    )
}

@Composable
fun TarjetaGlass(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    espacio: Dp = 10.dp,
    content: @Composable ColumnScope.() -> Unit
){
    val colores = CuentasClarasTema.colores
    val forma = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(forma)
            .background(colores.superficie)
            .border(1.dp, colores.borde, forma)
            .padding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(espacio),
        content = content,
    )
}

@Composable
fun BarraProgreso(
    fraccion: Float,
    color: Color,
    pista: Color,
    modifier: Modifier = Modifier,
    alto: Dp = 8.dp
){
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(alto)
            .clip(CircleShape)
            .background(pista),
    ){
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(fraccion.coerceIn(0f,1f))
                .clip(CircleShape)
                .background(color)
        )
    }
}
