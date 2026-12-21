package com.cuentasclaras.app.ui

import androidx.annotation.DrawableRes
import com.cuentasclaras.app.R
import com.cuentasclaras.app.domain.model.Gasto
import com.cuentasclaras.app.domain.model.IconoMeta
import com.cuentasclaras.app.domain.model.TipoGasto

/*
 * Textos e íconos que dependen de los modelos. Se reúnen aquí para que
 * todas las pantallas digan lo mismo de la misma forma.
 */

fun TipoGasto.texto(): String = when (this) {
    TipoGasto.FIJO -> "Fijo"
    TipoGasto.CUOTAS -> "Cuotas"
    TipoGasto.OCASIONAL -> "Solo este mes"
}

/** "Cuotas · 3 restantes · día 15" */
fun Gasto.detalle(): String = buildList {
    add(tipo.texto())
    if (tipo == TipoGasto.CUOTAS) {
        when (val n = cuotasRestantes) {
            null -> Unit
            1 -> add("última cuota")
            else -> add("$n restantes")
        }
    }
    diaPago?.let { add("día $it") }
}.joinToString(" · ")

@DrawableRes
fun IconoMeta.recurso(): Int = when (this) {
    IconoMeta.AHORRO -> R.drawable.ic_metas
    IconoMeta.MOTO -> R.drawable.ic_meta_moto
    IconoMeta.VIAJE -> R.drawable.ic_meta_viaje
    IconoMeta.CASA -> R.drawable.ic_meta_casa
    IconoMeta.TECNOLOGIA -> R.drawable.ic_meta_tecnologia
    IconoMeta.ESTUDIO -> R.drawable.ic_meta_estudio
    IconoMeta.REGALO -> R.drawable.ic_meta_regalo
}

fun IconoMeta.nombre(): String = when (this) {
    IconoMeta.AHORRO -> "Ahorro"
    IconoMeta.MOTO -> "Moto"
    IconoMeta.VIAJE -> "Viaje"
    IconoMeta.CASA -> "Casa"
    IconoMeta.TECNOLOGIA -> "Tecnología"
    IconoMeta.ESTUDIO -> "Estudio"
    IconoMeta.REGALO -> "Regalo"
}

fun textoMesesRestantes(meses: Int?): String = when {
    meses == null -> "Sin aporte mensual"
    meses == 0 -> "¡Meta cumplida!"
    meses == 1 -> "Falta 1 mes"
    else -> "Faltan $meses meses"
}
