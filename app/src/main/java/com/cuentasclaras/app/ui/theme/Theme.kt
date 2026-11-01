package com.cuentasclaras.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

private val LocalColoresGlass = staticCompositionLocalOf { ColoresClaros }

/** Uso: CuentasClarasTema.colores.acento */
object CuentasClarasTema {
    val colores: ColoresGlass
        @Composable
        @ReadOnlyComposable
        get() = LocalColoresGlass.current
}

@Composable
fun CuentasClarasTheme(
    oscuro: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colores = if (oscuro) ColoresOscuros else ColoresClaros

    val esquema = if (oscuro) {
        darkColorScheme(
            primary = colores.acento,
            onPrimary = colores.sobreAcento,
            background = colores.fondo,
            onBackground = colores.texto,
            surface = colores.fondo,
            onSurface = colores.texto,
        )
    } else {
        lightColorScheme(
            primary = colores.acento,
            onPrimary = colores.sobreAcento,
            background = colores.fondo,
            onBackground = colores.texto,
            surface = colores.fondo,
            onSurface = colores.texto,
        )
    }

    CompositionLocalProvider(LocalColoresGlass provides colores) {
        MaterialTheme(colorScheme = esquema, typography = Tipografia) {
            CompositionLocalProvider(LocalContentColor provides colores.texto) {
                ProvideTextStyle(EstiloNumerosTabulares, content = content)
            }
        }
    }
}