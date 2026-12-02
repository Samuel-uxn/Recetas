package com.aplications.recetas.domain.usecase

import com.aplications.recetas.domain.model.Receta
import java.text.Normalizer

data class RecetaCoincidencia(
    val receta: Receta,
    val tiene: Int,
    val total: Int,
    val faltantes: List<String>
) {
    val porcentaje: Int get() = if (total == 0) 0 else tiene * 100 / total
}

private fun normalizar(texto: String): String =
    Normalizer.normalize(texto.lowercase().trim(), Normalizer.Form.NFD)
        .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")

private fun palabras(texto: String): Set<String> =
    normalizar(texto)
        .split(Regex("[^a-z0-9]+"))
        .filter { it.length >= 3 }
        .map { it.removeSuffix("s") }
        .toSet()

private fun coincide(ingredienteReceta: String, ingredienteUsuario: String): Boolean =
    palabras(ingredienteReceta).intersect(palabras(ingredienteUsuario)).isNotEmpty()

fun recomendarRecetas(
    recetas: List<Receta>,
    misIngredientes: List<String>
): List<RecetaCoincidencia> =
    recetas
        .filter { it.ingredientes.isNotEmpty() }
        .map { receta ->
            val faltantes = receta.ingredientes.filter { ing ->
                misIngredientes.none { coincide(ing, it) }
            }
            RecetaCoincidencia(
                receta = receta,
                tiene = receta.ingredientes.size - faltantes.size,
                total = receta.ingredientes.size,
                faltantes = faltantes
            )
        }
        .filter { it.tiene > 0 }
        .sortedWith(
            compareByDescending<RecetaCoincidencia> { it.porcentaje }
                .thenByDescending { it.tiene }
        )