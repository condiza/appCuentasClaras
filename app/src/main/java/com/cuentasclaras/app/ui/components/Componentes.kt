package com.cuentasclaras.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cuentasclaras.app.R
import com.cuentasclaras.app.ui.theme.CuentasClarasTema
import com.cuentasclaras.app.util.Formato

/*
 * Piezas reutilizables de la interfaz. Todas toman sus colores del tema,
 * así funcionan igual en modo claro y oscuro.
 */

// ---------------------------------------------------------------- Encabezado

/**
 * Título de pantalla. En las pestañas el subtítulo va arriba ("Hola de nuevo");
 * en formularios (con botón de volver) va debajo del título.
 */
@Composable
fun Encabezado(
    titulo: String,
    modifier: Modifier = Modifier,
    subtitulo: String? = null,
    onAtras: (() -> Unit)? = null,
    accion: (@Composable () -> Unit)? = null,
    /** Botón a la izquierda del título (solo si no hay "volver"), ej. el engranaje en Inicio. */
    accionIzquierda: (@Composable () -> Unit)? = null,
) {
    val colores = CuentasClarasTema.colores
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (onAtras != null) BotonIcono(R.drawable.ic_atras, "Volver", onAtras) else accionIzquierda?.invoke()
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            if (subtitulo != null && onAtras == null) {
                Text(subtitulo, color = colores.textoSuave, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
            Text(
                text = titulo,
                fontSize = if (onAtras == null) 24.sp else 22.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.semantics { heading() },
            )
            if (subtitulo != null && onAtras != null) {
                Text(subtitulo, color = colores.textoSuave, fontSize = 13.sp)
            }
        }
        accion?.invoke()
    }
}

// ---------------------------------------------------------------- Botones

@Composable
fun BotonIcono(
    @DrawableRes icono: Int,
    descripcion: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colores = CuentasClarasTema.colores
    val forma = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(forma)
            .background(colores.superficie)
            .border(1.dp, colores.borde, forma)
            .clickable(onClickLabel = descripcion, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(icono), contentDescription = descripcion, modifier = Modifier.size(20.dp))
    }
}

/** Botón principal (relleno con el color de acento, o rojo si [peligro]). */
@Composable
fun BotonPrincipal(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true,
    peligro: Boolean = false,
    @DrawableRes icono: Int? = null,
) {
    val colores = CuentasClarasTema.colores
    val fondo = if (peligro) colores.peligro else colores.acento
    val colorTexto = if (peligro) colores.sobrePeligro else colores.sobreAcento
    val forma = RoundedCornerShape(14.dp)
    Row(
        modifier = modifier
            .heightIn(min = 50.dp)
            .clip(forma)
            .background(if (habilitado) fondo else fondo.copy(alpha = 0.35f))
            .clickable(enabled = habilitado, role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icono != null) {
            Icon(painterResource(icono), contentDescription = null, tint = colorTexto, modifier = Modifier.size(18.dp))
        }
        Text(texto, color = colorTexto, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
    }
}

/** Botón secundario (fondo de vidrio con borde). */
@Composable
fun BotonSecundario(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true,
    @DrawableRes icono: Int? = null,
) {
    val colores = CuentasClarasTema.colores
    val forma = RoundedCornerShape(14.dp)
    Row(
        modifier = modifier
            .heightIn(min = 50.dp)
            .clip(forma)
            .background(colores.campo)
            .border(1.dp, colores.bordeCampo, forma)
            .clickable(enabled = habilitado, role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icono != null) {
            Icon(painterResource(icono), contentDescription = null, modifier = Modifier.size(18.dp))
        }
        Text(
            texto,
            color = if (habilitado) colores.texto else colores.textoSuave,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
    }
}

/** Fila con ícono que hace una acción (en hojas de opciones y en Ajustes). */
@Composable
fun FilaAccion(
    @DrawableRes icono: Int,
    titulo: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    detalle: String? = null,
    color: Color = Color.Unspecified,
    mostrarFlecha: Boolean = false,
) {
    val colores = CuentasClarasTema.colores
    val colorTexto = if (color == Color.Unspecified) colores.texto else color
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(painterResource(icono), contentDescription = null, tint = colorTexto, modifier = Modifier.size(20.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(titulo, color = colorTexto, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            if (detalle != null) Text(detalle, color = colores.textoSuave, fontSize = 12.sp)
        }
        if (mostrarFlecha) {
            Icon(
                painterResource(R.drawable.ic_chevron_der),
                contentDescription = null,
                tint = colores.textoSuave,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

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

// ---------------------------------------------------------------- Pequeños

/** Etiqueta redondeada de color ("Fijo", "Pagado"...). */
@Composable
fun Chip(texto: String, color: Color, fondo: Color, modifier: Modifier = Modifier) {
    Text(
        text = texto,
        color = color,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        modifier = modifier
            .clip(CircleShape)
            .background(fondo)
            .padding(horizontal = 8.dp, vertical = 2.dp),
    )
}

/** Círculo vacío (pendiente) o relleno con ✓ (hecho). */
@Composable
fun PuntoCheck(marcado: Boolean, modifier: Modifier = Modifier, tamano: Dp = 26.dp) {
    val colores = CuentasClarasTema.colores
    Box(
        modifier = modifier
            .size(tamano)
            .clip(CircleShape)
            .then(
                if (marcado) Modifier.background(colores.acento)
                else Modifier.border(2.dp, colores.puntoApagado, CircleShape),
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (marcado) {
            Icon(
                painterResource(R.drawable.ic_check),
                contentDescription = null,
                tint = colores.sobreAcento,
                modifier = Modifier.size(tamano * 0.55f),
            )
        }
    }
}

/** Logo de Cuentas Claras. */
@Composable
fun LogoApp(modifier: Modifier = Modifier, tamano: Dp = 64.dp) {
    Image(
        painter = painterResource(R.drawable.ic_cc_logo_app),
        contentDescription = "Cuentas Claras",
        modifier = modifier.size(tamano),
    )
}

/** Mensaje cuando una lista está vacía. */
@Composable
fun EstadoVacio(@DrawableRes icono: Int, titulo: String, mensaje: String, modifier: Modifier = Modifier) {
    val colores = CuentasClarasTema.colores
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 28.dp, horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(painterResource(icono), contentDescription = null, tint = colores.textoSuave, modifier = Modifier.size(40.dp))
        Text(titulo, fontSize = 15.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text(mensaje, color = colores.textoSuave, fontSize = 13.sp, textAlign = TextAlign.Center)
    }
}

/** Aviso destacado con ícono (por ejemplo, "tus aportes superan el ahorro"). */
@Composable
fun Aviso(texto: String, modifier: Modifier = Modifier, @DrawableRes icono: Int = R.drawable.ic_alerta) {
    val colores = CuentasClarasTema.colores
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colores.alertaSuave)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(painterResource(icono), contentDescription = null, tint = colores.alerta, modifier = Modifier.size(20.dp))
        Text(texto, fontSize = 13.sp, lineHeight = 18.sp, modifier = Modifier.weight(1f))
    }
}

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
