package com.cuentasclaras.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cuentasclaras.app.R
import com.cuentasclaras.app.ui.theme.CuentasClarasTema

/** Ids de los tips de cada pestaña (se guardan cuando el usuario toca "Entendido"). */
object Tips {
    const val INICIO = "inicio"
    const val GASTOS = "gastos"
    const val METAS = "metas"
    const val PRESTAMOS = "prestamos"
    const val AJUSTES = "ajustes"
}

/**
 * Consejo que aparece la primera vez que se entra a una pestaña.
 * Al tocar "Entendido" desaparece para siempre (se puede reactivar en Ajustes).
 */
@Composable
fun TarjetaTip(
    titulo: String,
    puntos: List<String>,
    onEntendido: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colores = CuentasClarasTema.colores
    val forma = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(forma)
            .background(colores.acentoSuave)
            .border(1.dp, colores.textoAcento.copy(alpha = 0.35f), forma)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(painterResource(R.drawable.ic_idea), contentDescription = null, tint = colores.textoAcento, modifier = Modifier.size(22.dp))
            Text(titulo, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = colores.textoAcento)
        }
        puntos.forEach { punto ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(colores.textoAcento),
                )
                Text(punto, fontSize = 13.sp, lineHeight = 19.sp, modifier = Modifier.weight(1f))
            }
        }
        BotonPrincipal("Entendido", onEntendido, modifier = Modifier.fillMaxWidth(), icono = R.drawable.ic_check)
    }
}
