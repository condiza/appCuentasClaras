package com.cuentasclaras.app.ui.bienvenida

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cuentasclaras.app.R
import com.cuentasclaras.app.ui.components.BotonPrincipal
import com.cuentasclaras.app.ui.components.BotonSecundario
import com.cuentasclaras.app.ui.components.LogoApp
import com.cuentasclaras.app.ui.theme.CuentasClarasTema
import kotlinx.coroutines.launch

/** Una página de la bienvenida: ícono, título, frase corta y puntos clave. */
private data class Pagina(
    @param:DrawableRes val icono: Int?,
    val titulo: String,
    val frase: String,
    val puntos: List<String>,
)

private val Paginas = listOf(
    Pagina(
        icono = null, // muestra el logo
        titulo = "Bienvenido a Cuentas Claras",
        frase = "Tu plata del mes, clara y en un solo lugar.",
        puntos = listOf(
            "Anota lo que ganas y lo que pagas cada mes.",
            "Ahorra para tus metas sin hacer cuentas a mano.",
            "Lleva el control de lo que le prestas a otros.",
        ),
    ),
    Pagina(
        icono = R.drawable.ic_candado,
        titulo = "Tus datos son solo tuyos",
        frase = "Nada sale de tu teléfono.",
        puntos = listOf(
            "La app no usa internet: no hay cuentas ni servidores.",
            "Todo se guarda cifrado en tu celular.",
            "Puedes protegerla con tu huella en Ajustes.",
            "Si desinstalas la app se borran tus datos: crea una copia de seguridad en Ajustes de vez en cuando.",
        ),
    ),
    Pagina(
        icono = R.drawable.ic_calendario,
        titulo = "Así funciona tu mes",
        frase = "Ingreso − gastos = lo que te queda disponible.",
        puntos = listOf(
            "Pon tu ingreso en Ajustes y agrega tus gastos con el botón +.",
            "Cuando pagues algo, tócalo en Inicio para marcarlo como pagado.",
            "Lo disponible se reparte: 60 % ahorro, 25 % recreación y 15 % imprevistos (puedes cambiarlo en Ajustes).",
            "Al terminar el mes, ciérralo desde el calendario: las cuotas bajan solas y el mes queda guardado en tu historial.",
        ),
    ),
    Pagina(
        icono = R.drawable.ic_metas,
        titulo = "Tus metas de ahorro",
        frase = "El ahorro del mes va directo a tus metas.",
        puntos = listOf(
            "Si tienes una sola meta, recibe todo el ahorro del mes.",
            "Si tienes varias, decides qué porcentaje va a cada una.",
            "Cuando guardes la plata de verdad, marca el aporte del mes en la meta.",
            "Si termina una cuota, tu ahorro sube solo y tus metas avanzan más rápido.",
        ),
    ),
    Pagina(
        icono = R.drawable.ic_prestamos,
        titulo = "Lo que te deben",
        frase = "Anota cada préstamo y no se te olvida nadie.",
        puntos = listOf(
            "Registra a quién le prestas, cuánto y si cobras interés.",
            "El interés se cobra una sola vez: 100.000 al 10 % = te devuelven 110.000.",
            "Cada vez que te paguen, registra el abono y el saldo baja.",
            "Es solo un registro: no cambia tus cuentas del mes.",
        ),
    ),
    Pagina(
        icono = R.drawable.ic_agregar,
        titulo = "Cómo moverte",
        frase = "Todo está a uno o dos toques.",
        puntos = listOf(
            "Abajo están Inicio, Gastos, Metas y Préstamos.",
            "El botón + agrega lo de la pestaña donde estás: un gasto, una meta o un préstamo.",
            "El engranaje de arriba abre Ajustes.",
            "En Inicio, el calendario te deja ver otros meses y cerrar el mes.",
        ),
    ),
)

/**
 * Pantallas de bienvenida: se deslizan de lado o con los botones.
 * Salen la primera vez que se abre la app y desde Ajustes → "Cómo funciona la app".
 */
@Composable
fun BienvenidaScreen(onTerminar: () -> Unit, modifier: Modifier = Modifier) {
    val colores = CuentasClarasTema.colores
    val estado = rememberPagerState(pageCount = { Paginas.size })
    val alcance = rememberCoroutineScope()
    val ultima = estado.currentPage == Paginas.lastIndex

    // El botón "atrás" del teléfono vuelve a la página anterior.
    BackHandler(enabled = estado.currentPage > 0) {
        alcance.launch { estado.animateScrollToPage(estado.currentPage - 1) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Paso y "Saltar"
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "Paso ${estado.currentPage + 1} de ${Paginas.size}",
                color = colores.textoSuave,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            if (!ultima) {
                BotonSecundario("Saltar", onTerminar)
            }
        }

        HorizontalPager(state = estado, modifier = Modifier.weight(1f)) { indice ->
            ContenidoPagina(Paginas[indice])
        }

        // Puntos de progreso
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .semantics { contentDescription = "Página ${estado.currentPage + 1} de ${Paginas.size}" },
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        ) {
            Paginas.indices.forEach { i ->
                val activa = i == estado.currentPage
                val ancho by animateDpAsState(if (activa) 22.dp else 8.dp, label = "ancho punto")
                val color by animateColorAsState(if (activa) colores.acento else colores.bordeCampo, label = "color punto")
                Box(
                    modifier = Modifier
                        .height(8.dp)
                        .width(ancho)
                        .clip(CircleShape)
                        .background(color),
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (estado.currentPage > 0) {
                BotonSecundario(
                    "Atrás",
                    { alcance.launch { estado.animateScrollToPage(estado.currentPage - 1) } },
                    modifier = Modifier.weight(1f),
                )
            }
            BotonPrincipal(
                if (ultima) "¡Empezar!" else "Siguiente",
                {
                    if (ultima) onTerminar()
                    else alcance.launch { estado.animateScrollToPage(estado.currentPage + 1) }
                },
                modifier = Modifier.weight(2f),
            )
        }
    }
}

@Composable
private fun ContenidoPagina(pagina: Pagina) {
    val colores = CuentasClarasTema.colores
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Spacer(Modifier.height(12.dp))
        if (pagina.icono == null) {
            LogoApp(tamano = 104.dp)
        } else {
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .background(colores.acentoSuave),
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(pagina.icono), contentDescription = null, tint = colores.textoAcento, modifier = Modifier.size(48.dp))
            }
        }
        Text(
            pagina.titulo,
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            lineHeight = 31.sp,
            modifier = Modifier.semantics { heading() },
        )
        Text(pagina.frase, color = colores.textoAcento, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(colores.superficie)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            pagina.puntos.forEach { punto ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(colores.acento),
                    )
                    Text(punto, fontSize = 14.sp, lineHeight = 20.sp, modifier = Modifier.weight(1f))
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}
