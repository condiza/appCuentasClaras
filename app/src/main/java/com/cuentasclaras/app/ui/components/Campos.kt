package com.cuentasclaras.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cuentasclaras.app.ui.theme.CuentasClarasTema
import com.cuentasclaras.app.util.Formato

/*
 * Campos para escribir (texto y dinero), selector segmentado e interruptor.
 */

// ---------------------------------------------------------------- Campos de texto

@Composable
fun CampoTexto(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    error: String? = null,
    numerico: Boolean = false,
    contrasena: Boolean = false,
    textoGrande: Boolean = false,
    transformacion: VisualTransformation = VisualTransformation.None,
    /** true = solo muestra el valor, no deja editarlo. */
    soloLectura: Boolean = false,
    /** true = teclado numérico con coma decimal (porcentajes). */
    decimal: Boolean = false,
) {
    val colores = CuentasClarasTema.colores
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(etiqueta, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = valor,
            onValueChange = onCambio,
            modifier = Modifier.fillMaxWidth(),
            readOnly = soloLectura,
            placeholder = { Text(placeholder, color = colores.textoSuave) },
            singleLine = true,
            isError = error != null,
            textStyle = TextStyle(
                fontSize = if (textoGrande) 18.sp else 15.sp,
                fontWeight = if (textoGrande) FontWeight.Bold else FontWeight.Normal,
                color = colores.texto,
                fontFeatureSettings = "tnum",
            ),
            keyboardOptions = KeyboardOptions(
                keyboardType = when {
                    contrasena -> KeyboardType.Password
                    decimal -> KeyboardType.Decimal
                    numerico -> KeyboardType.Number
                    else -> KeyboardType.Text
                },
            ),
            visualTransformation = if (contrasena) PasswordVisualTransformation() else transformacion,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = colores.campo,
                unfocusedContainerColor = colores.campo,
                errorContainerColor = colores.campo,
                focusedBorderColor = if (soloLectura) colores.bordeCampo else colores.acento,
                unfocusedBorderColor = colores.bordeCampo,
                errorBorderColor = colores.peligro,
                focusedTextColor = colores.texto,
                unfocusedTextColor = colores.texto,
                cursorColor = colores.acento,
            ),
        )
        if (error != null) Text(error, color = colores.peligro, fontSize = 12.sp)
    }
}

/**
 * Campo para dinero: guarda solo dígitos ("1500000") pero muestra "$1.500.000".
 * El formato se aplica con una VisualTransformation para que el cursor no salte.
 */
@Composable
fun CampoDinero(
    digitos: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    textoGrande: Boolean = true,
    soloLectura: Boolean = false,
) {
    CampoTexto(
        valor = digitos,
        onCambio = { onCambio(Formato.soloDigitos(it)) },
        etiqueta = etiqueta,
        modifier = modifier,
        placeholder = "$0",
        error = error,
        numerico = true,
        textoGrande = textoGrande,
        transformacion = TransformacionMoneda,
        soloLectura = soloLectura,
    )
}

/** Muestra "1500000" como "$1.500.000" y ajusta la posición del cursor. */
private object TransformacionMoneda : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digitos = text.text
        if (digitos.isEmpty()) return TransformedText(text, OffsetMapping.Identity)
        val formateado = "$" + Formato.miles(digitos)

        // Posición en el texto formateado después de k dígitos.
        val originalATransformado = IntArray(digitos.length + 1)
        originalATransformado[0] = 1
        var contados = 0
        formateado.forEachIndexed { i, c ->
            if (c.isDigit()) {
                contados++
                originalATransformado[contados] = i + 1
            }
        }
        // Cuántos dígitos hay antes de cada posición del texto formateado.
        val transformadoAOriginal = IntArray(formateado.length + 1)
        var digitosAntes = 0
        for (pos in 0..formateado.length) {
            transformadoAOriginal[pos] = digitosAntes
            if (pos < formateado.length && formateado[pos].isDigit()) digitosAntes++
        }

        val mapa = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int =
                originalATransformado[offset.coerceIn(0, digitos.length)]

            override fun transformedToOriginal(offset: Int): Int =
                transformadoAOriginal[offset.coerceIn(0, formateado.length)]
        }
        return TransformedText(AnnotatedString(formateado), mapa)
    }
}

// ---------------------------------------------------------------- Selectores

/** Opciones excluyentes en una sola barra (Fijo / Cuotas / Solo este mes). */
@Composable
fun SelectorSegmentado(
    opciones: List<String>,
    seleccionado: Int,
    onSeleccion: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colores = CuentasClarasTema.colores
    val forma = RoundedCornerShape(14.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(forma)
            .background(colores.campo)
            .border(1.dp, colores.bordeCampo, forma)
            .padding(4.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        opciones.forEachIndexed { indice, texto ->
            val activo = indice == seleccionado
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (activo) colores.acento else Color.Transparent)
                    .selectable(selected = activo, role = Role.RadioButton, onClick = { onSeleccion(indice) }),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = texto,
                    color = if (activo) colores.sobreAcento else colores.texto,
                    fontSize = 13.sp,
                    fontWeight = if (activo) FontWeight.Bold else FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
        }
    }
}

/** Fila con un interruptor (toda la fila es tocable). */
@Composable
fun FilaInterruptor(
    titulo: String,
    detalle: String,
    activo: Boolean,
    onCambio: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colores = CuentasClarasTema.colores
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(12.dp))
            .toggleable(value = activo, role = Role.Switch, onValueChange = onCambio)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(titulo, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(detalle, color = colores.textoSuave, fontSize = 12.sp)
        }
        Switch(
            checked = activo,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(
                checkedThumbColor = colores.sobreAcento,
                checkedTrackColor = colores.acento,
                checkedBorderColor = colores.acento,
                uncheckedThumbColor = colores.textoSuave,
                uncheckedTrackColor = colores.campo,
                uncheckedBorderColor = colores.bordeCampo,
            ),
        )
    }
}
