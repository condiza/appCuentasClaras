package com.cuentasclaras.app.ui.metas

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cuentasclaras.app.R
import com.cuentasclaras.app.domain.CalculadoraPresupuesto
import com.cuentasclaras.app.domain.GestorMeses
import com.cuentasclaras.app.domain.RepartoAhorro
import com.cuentasclaras.app.domain.model.DatosApp
import com.cuentasclaras.app.domain.model.IconoMeta
import com.cuentasclaras.app.domain.model.MetaAhorro
import com.cuentasclaras.app.domain.model.PARTE_TOTAL
import com.cuentasclaras.app.ui.components.BotonPrincipal
import com.cuentasclaras.app.ui.components.BotonSecundario
import com.cuentasclaras.app.ui.components.CampoDinero
import com.cuentasclaras.app.ui.components.CampoTexto
import com.cuentasclaras.app.ui.components.Encabezado
import com.cuentasclaras.app.ui.components.FilaAccion
import com.cuentasclaras.app.ui.components.TarjetaGlass
import com.cuentasclaras.app.ui.nombre
import com.cuentasclaras.app.ui.recurso
import com.cuentasclaras.app.ui.textoMesesRestantes
import com.cuentasclaras.app.ui.theme.CuentasClarasTema
import com.cuentasclaras.app.util.Formato

private val NombresColores = listOf("Verde azulado", "Lavanda", "Naranja", "Azul")

/** Id temporal de la meta nueva dentro del reparto (aún no tiene id real). */
private const val ID_NUEVA = -1L

/**
 * Crear o editar una meta de ahorro. Si [metaId] es null se crea una nueva.
 * El aporte no es un valor fijo: es una parte del ahorro del mes.
 * - Si es la única meta, recibe todo el ahorro (no hay nada que elegir).
 * - Si hay varias, se reparte el ahorro entre ellas con barras o escribiendo el valor.
 */
@Composable
fun FormularioMetaScreen(
    datos: DatosApp,
    metaId: Long?,
    onGuardar: (meta: MetaAhorro, repartoOtras: Map<Long, Int>) -> Unit,
    onEliminar: (Long) -> Unit,
    onCancelar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colores = CuentasClarasTema.colores
    val original = datos.metas.firstOrNull { it.id == metaId }
    val editando = original != null
    val presupuesto = GestorMeses.presupuestoAbierto(datos)
    val aporteEsteMes = original?.let { presupuesto.aportes[it.id] } ?: 0L

    var nombre by rememberSaveable(metaId) { mutableStateOf(original?.nombre ?: "") }
    var objetivo by rememberSaveable(metaId) { mutableStateOf(original?.montoObjetivo?.toString() ?: "") }
    var ahorrado by rememberSaveable(metaId) { mutableStateOf(original?.acumulado?.takeIf { it > 0 }?.toString() ?: "") }
    var icono by rememberSaveable(metaId) { mutableStateOf(original?.icono ?: IconoMeta.AHORRO) }
    var color by rememberSaveable(metaId) { mutableStateOf(original?.color ?: 0) }
    var intentoGuardar by rememberSaveable(metaId) { mutableStateOf(false) }

    val objetivoNumero = Formato.aNumero(objetivo) ?: 0L
    val ahorradoNumero = Formato.aNumero(ahorrado) ?: 0L
    val errorNombre = if (nombre.isBlank()) "Escribe un nombre" else null
    val errorObjetivo = if (objetivoNumero <= 0L) "Escribe cuánto quieres ahorrar" else null
    val valido = errorNombre == null && errorObjetivo == null

    // ---- Parte del ahorro del mes ----
    val ahorroMes = CalculadoraPresupuesto.montoAhorro(presupuesto)
    val idEsta = original?.id ?: ID_NUEVA
    val otrasActivas = CalculadoraPresupuesto.metasActivas(presupuesto).filterNot { it.id == original?.id }
    val unica = otrasActivas.isEmpty()
    // Si ya está cumplida (lo ahorrado alcanza el objetivo) no recibe ahorro.
    val cumplida = objetivoNumero > 0L && ahorradoNumero + aporteEsteMes >= objetivoNumero
    var reparto by remember(metaId) {
        val actuales = otrasActivas.associate { it.id to CalculadoraPresupuesto.parteDeMeta(presupuesto, it) }
        val yaActiva = original != null && CalculadoraPresupuesto.metasActivas(presupuesto).any { it.id == original.id }
        mutableStateOf(
            if (yaActiva) actuales + (idEsta to CalculadoraPresupuesto.parteDeMeta(presupuesto, original!!))
            else RepartoAhorro.conNuevaMeta(actuales, idEsta),
        )
    }
    val parteEsta = when {
        cumplida -> 0
        unica -> PARTE_TOTAL
        else -> reparto[idEsta] ?: 0
    }
    val aporteMensual = ahorroMes * parteEsta / PARTE_TOTAL
    val falta = maxOf(0L, objetivoNumero - ahorradoNumero - aporteEsteMes)
    val colorElegido = colores.metas[color.coerceIn(0, colores.metas.lastIndex)]
    val nombreVista = nombre.trim().ifEmpty { "Tu nueva meta" }

    fun guardar() {
        intentoGuardar = true
        if (!valido) return
        val usaReparto = !unica && !cumplida
        onGuardar(
            MetaAhorro(
                id = original?.id ?: 0L,
                nombre = nombre.trim(),
                montoObjetivo = objetivoNumero,
                parteAhorro = when {
                    usaReparto -> reparto[idEsta] ?: 0
                    unica -> PARTE_TOTAL
                    else -> original?.parteAhorro ?: 0
                },
                acumulado = ahorradoNumero,
                icono = icono,
                color = color,
            ),
            if (usaReparto) reparto - idEsta else emptyMap(),
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        Encabezado(
            titulo = if (editando) "Editar meta" else "Nueva meta",
            subtitulo = if (editando) "Llevas ${Formato.moneda(ahorradoNumero + aporteEsteMes)} ahorrados"
            else "Define cuánto quieres y qué parte del ahorro le das",
            onAtras = onCancelar,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TarjetaGlass(espacio = 14.dp) {
                CampoTexto(
                    valor = nombre,
                    onCambio = { nombre = it.take(30) },
                    etiqueta = "Nombre de la meta",
                    placeholder = "Ej. Viaje a Cartagena",
                    error = if (intentoGuardar) errorNombre else null,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CampoDinero(
                        digitos = objetivo,
                        onCambio = { objetivo = it },
                        etiqueta = "Monto objetivo",
                        error = if (intentoGuardar) errorObjetivo else null,
                        textoGrande = false,
                        modifier = Modifier.weight(1f),
                    )
                    if (editando) {
                        // Lo acumulado sale de los aportes de cada mes: no se edita a mano.
                        CampoDinero(
                            digitos = (ahorradoNumero + aporteEsteMes).toString(),
                            onCambio = {},
                            etiqueta = "Ahorro acumulado",
                            textoGrande = false,
                            soloLectura = true,
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        CampoDinero(
                            digitos = ahorrado,
                            onCambio = { ahorrado = it },
                            etiqueta = "Ya ahorrado",
                            textoGrande = false,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // ---- Cuánto recibe cada mes ----
            TarjetaGlass(espacio = 12.dp) {
                Text("Aporte de cada mes", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                when {
                    cumplida -> Text(
                        "Con lo ahorrado ya alcanzas el objetivo, así que esta meta no recibe más ahorro.",
                        color = colores.textoSuave,
                        fontSize = 13.sp,
                    )
                    unica -> {
                        Text(Formato.moneda(ahorroMes), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = colorElegido)
                        Text(
                            "Es tu única meta, así que recibe todo el ahorro de ${Formato.nombreMes(datos.mesAbierto)}. " +
                                "Si termina una cuota o agregas un gasto, este valor se ajusta solo cada mes.",
                            color = colores.textoSuave,
                            fontSize = 13.sp,
                        )
                    }
                    else -> {
                        Text(
                            "Reparte el ahorro de ${Formato.nombreMes(datos.mesAbierto)} (${Formato.moneda(ahorroMes)}) entre tus metas. " +
                                "Mueve la barra o escribe el valor y se calcula el porcentaje. " +
                                "Cada mes se aplica el mismo porcentaje al ahorro real.",
                            color = colores.textoSuave,
                            fontSize = 13.sp,
                        )
                        EditorReparto(
                            filas = otrasActivas.map { FilaReparto(it.id, it.nombre, it.icono, it.color) } +
                                FilaReparto(idEsta, nombreVista, icono, color, resaltada = true),
                            reparto = reparto,
                            ahorroMes = ahorroMes,
                            onCambio = { reparto = it },
                        )
                    }
                }
            }

            TarjetaGlass(espacio = 12.dp) {
                Text("Ícono", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth().selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    IconoMeta.entries.forEach { opcion ->
                        val activo = opcion == icono
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (activo) colorElegido.copy(alpha = 0.16f) else colores.campo)
                                .border(if (activo) 2.dp else 1.dp, if (activo) colorElegido else colores.bordeCampo, RoundedCornerShape(12.dp))
                                .selectable(selected = activo, role = Role.RadioButton, onClick = { icono = opcion })
                                .semantics { contentDescription = opcion.nombre() },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painterResource(opcion.recurso()),
                                contentDescription = null,
                                tint = if (activo) colorElegido else colores.texto,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
                Text("Color", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Row(modifier = Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    colores.metas.forEachIndexed { indice, opcion ->
                        val activo = indice == color
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .border(if (activo) 2.5.dp else 0.dp, if (activo) opcion else Color.Transparent, CircleShape)
                                .selectable(selected = activo, role = Role.RadioButton, onClick = { color = indice })
                                .semantics { contentDescription = NombresColores.getOrElse(indice) { "Color" } },
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(Modifier.size(32.dp).clip(CircleShape).background(opcion))
                        }
                    }
                }
            }

            TarjetaGlass {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(colorElegido.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(painterResource(icono.recurso()), contentDescription = null, tint = colorElegido, modifier = Modifier.size(26.dp))
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(nombreVista, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            when {
                                objetivoNumero <= 0L -> "Escribe el monto para ver cuándo llegas"
                                cumplida -> "¡Meta cumplida!"
                                aporteMensual <= 0L -> "Sin aporte este mes"
                                else -> "${textoMesesRestantes(CalculadoraPresupuesto.mesesParaMeta(falta, aporteMensual))} " +
                                    "con ${Formato.moneda(aporteMensual)} al mes (${Formato.parte(parteEsta)} del ahorro)"
                            },
                            color = colores.textoSuave,
                            fontSize = 13.sp,
                        )
                    }
                }
            }

            if (original != null) {
                TarjetaGlass(contentPadding = PaddingValues(6.dp), espacio = 0.dp) {
                    FilaAccion(
                        icono = R.drawable.ic_eliminar,
                        titulo = "Eliminar meta",
                        detalle = "Los meses cerrados conservan su historial",
                        color = colores.peligro,
                        onClick = { onEliminar(original.id) },
                    )
                }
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
            BotonPrincipal(if (editando) "Guardar cambios" else "Crear meta", ::guardar, modifier = Modifier.weight(2f))
        }
    }
}
