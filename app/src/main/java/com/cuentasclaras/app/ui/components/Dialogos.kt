package com.cuentasclaras.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cuentasclaras.app.ui.theme.CuentasClarasTema

/*
 * Hojas que suben desde abajo y diálogos de confirmación.
 */

// ---------------------------------------------------------------- Hojas y diálogos

/** Velo oscuro de fondo; al tocarlo se cierra lo que esté abierto. */
@Composable
private fun Velo(onCerrar: () -> Unit) {
    val colores = CuentasClarasTema.colores
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colores.velo)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClickLabel = "Cerrar",
                onClick = onCerrar,
            ),
    )
}

/** Panel que sube desde abajo (opciones, elegir mes, contraseñas...). */
@Composable
fun HojaInferior(
    onCerrar: () -> Unit,
    titulo: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colores = CuentasClarasTema.colores
    val forma = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    Box(modifier = Modifier.fillMaxSize()) {
        Velo(onCerrar)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .clip(forma)
                .background(colores.hoja)
                .border(1.dp, colores.borde, forma)
                .pointerInput(Unit) { detectTapGestures { } } // los toques no atraviesan la hoja
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(width = 40.dp, height = 5.dp)
                    .clip(CircleShape)
                    .background(colores.bordeCampo),
            )
            if (titulo != null) {
                Text(
                    titulo,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.semantics { heading() },
                )
            }
            content()
        }
    }
}

/** Ventana centrada para confirmar algo importante (eliminar, cerrar mes...). */
@Composable
fun DialogoConfirmacion(
    titulo: String,
    mensaje: String,
    textoConfirmar: String,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit,
    peligro: Boolean = false,
    @DrawableRes icono: Int? = null,
    contenidoExtra: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val colores = CuentasClarasTema.colores
    val forma = RoundedCornerShape(26.dp)
    Box(modifier = Modifier.fillMaxSize()) {
        Velo(onCancelar)
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 20.dp)
                .fillMaxWidth()
                .clip(forma)
                .background(colores.hoja)
                .border(1.dp, colores.borde, forma)
                .pointerInput(Unit) { detectTapGestures { } }
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (icono != null) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(if (peligro) colores.peligroSuave else colores.acentoSuave),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painterResource(icono),
                        contentDescription = null,
                        tint = if (peligro) colores.peligro else colores.textoAcento,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
            Text(
                titulo,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().semantics { heading() },
            )
            Text(
                mensaje,
                color = colores.textoSuave,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            contenidoExtra?.invoke(this)
            Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BotonSecundario("Cancelar", onCancelar, modifier = Modifier.weight(1f))
                BotonPrincipal(textoConfirmar, onConfirmar, modifier = Modifier.weight(1f), peligro = peligro)
            }
        }
    }
}
