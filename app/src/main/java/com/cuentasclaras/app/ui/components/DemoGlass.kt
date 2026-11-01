package com.cuentasclaras.app.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cuentasclaras.app.ui.theme.CuentasClarasTema
import com.cuentasclaras.app.ui.theme.CuentasClarasTheme
import com.cuentasclaras.app.util.Formato

@Composable
fun DemoGlass() {
    val colores = CuentasClarasTema.colores
    FondoGlass {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Octubre 2026", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)

            TarjetaGlass {
                Text("Meta: Moto", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(Formato.moneda(2_318_400), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                BarraProgreso(fraccion = 0.58f, color = colores.acento, pista = colores.pista)
                Text(
                    text = "Faltan ${Formato.moneda(1_681_600)}",
                    color = colores.textoSuave,
                    fontSize = 12.sp,
                )
            }

            TarjetaGlass {
                Text("Pagos del mes", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                BarraProgreso(
                    fraccion = 0.62f,
                    color = colores.violeta,
                    pista = colores.pista,
                    alto = 6.dp,
                )
            }
            TarjetaGlass {
                Text("Distribucion", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("Ahorros", fontSize = 12.sp, color = colores.textoSuave)
                BarraProgreso(
                    fraccion = 0.60f,
                    color = colores.acento,
                    pista = colores.pista,
                    alto = 8.dp,
                )
                Text("Recreacion", fontSize = 12.sp, color = colores.textoSuave)
                BarraProgreso(
                    fraccion = 0.25f,
                    color = colores.violeta,
                    pista = colores.pista,
                    alto = 8.dp,
                )
                Text("Imprevistos", fontSize = 12.sp, color = colores.textoSuave)
                BarraProgreso(
                    fraccion = 0.15f,
                    color = colores.alerta,
                    pista = colores.pista,
                    alto = 8.dp,
                )
            }
        }
    }
}

@Preview(name = "Claro", heightDp = 500)
@Composable
private fun DemoGlassClaroPreview() {
    CuentasClarasTheme(oscuro = false) { DemoGlass() }
}

@Preview(name = "Oscuro", heightDp = 500, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DemoGlassOscuroPreview() {
    CuentasClarasTheme(oscuro = true) { DemoGlass() }
}