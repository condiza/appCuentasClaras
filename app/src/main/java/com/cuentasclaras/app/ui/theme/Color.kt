package com.cuentasclaras.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color


@Immutable
data class ColoresGlass(
    val fondo: Color,
    val superficie: Color,
    val superficieBarra: Color,
    val texto: Color,
    val textoSuave: Color,
    val borde: Color,
    val pista: Color,
    val acento: Color,
    val textoAcento: Color,
    val sobreAcento: Color,
    val sombraAcento: Color,
    val violeta: Color,
    val alerta: Color,
    val hero: Color,
    val heroBorde: Color,
    val heroTexto: Color,
    val heroChip: Color,
    val heroPista: Color,
    val puntoApagado: Color,
    val manchas: List<Color>,
    val esOscuro: Boolean,
)

private val Blanco = Color(0xFFFFFFFF)

val ColoresClaros = ColoresGlass (
    fondo = Color(0xFFEAF0F4),
    superficie = Blanco.copy(alpha = 0.55f),
    superficieBarra = Blanco.copy(alpha = 0.75f),
    texto = Color(0xFF0E1C19),
    textoSuave = Color(0xFF3B4A46),
    borde = Blanco.copy(alpha = 0.85f),
    pista = Color(0xFF0E1C19).copy(alpha = 0.10f),
    acento = Color(0xFF0F766E),
    textoAcento = Color(0xFF0B5E57),
    sobreAcento = Blanco,
    sombraAcento = Color(0xFF0F766E).copy(alpha = 0.45f),
    violeta = Color(0xFF5B5BD6),
    alerta = Color(0xFFB13F0A),
    hero = Color(0xFF0D6E66).copy(alpha = 0.82f),
    heroBorde = Blanco.copy(alpha = 0.45f),
    heroTexto = Blanco,
    heroChip = Blanco.copy(alpha = 0.22f),
    heroPista = Blanco.copy(alpha = 0.30f),
    puntoApagado = Color(0xFF0E1C19).copy(alpha = 0.30f),
    manchas = listOf(
        Color(0xFF6EE7D6),
        Color(0xFFA5B4FC),
        Color(0xFFFDBA8C),
        Color(0xFF7DD3FC),
    ),
    esOscuro = false,
)

val ColoresOscuros = ColoresGlass(
    fondo = Color(0xFF060B12),
    superficie = Blanco.copy(alpha = 0.07f),
    superficieBarra = Color(0xFF111A1E).copy(alpha = 0.92f),
    texto = Color(0xFFF1F6F4),
    textoSuave = Color(0xFFB9C6C2),
    borde = Blanco.copy(alpha = 0.14f),
    pista = Blanco.copy(alpha = 0.12f),
    acento = Color(0xFF2DD4BF),
    textoAcento = Color(0xFF5EEAD4),
    sobreAcento = Color(0xFF04201C),
    sombraAcento = Color(0xFF2DD4BF).copy(alpha = 0.40f),
    violeta = Color(0xFFA5B4FC),
    alerta = Color(0xFFFDBA74),
    hero = Color(0xFF2DD4BF).copy(alpha = 0.16f),
    heroBorde = Color(0xFF5EEAD4).copy(alpha = 0.30f),
    heroTexto = Color(0xFFECFEFA),
    heroChip = Blanco.copy(alpha = 0.14f),
    heroPista = Blanco.copy(alpha = 0.18f),
    puntoApagado = Blanco.copy(alpha = 0.32f),
    manchas = listOf(
        Color(0xFF0D9488).copy(alpha = 0.75f),
        Color(0xFF6D28D9).copy(alpha = 0.65f),
        Color(0xFFC2410C).copy(alpha = 0.45f),
        Color(0xFF1D4ED8).copy(alpha = 0.60f),
    ),
    esOscuro = true,
)