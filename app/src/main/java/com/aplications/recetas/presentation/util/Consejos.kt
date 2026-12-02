package com.aplications.recetas.presentation.util

import androidx.annotation.StringRes
import com.aplications.recetas.R
import com.aplications.recetas.domain.model.Receta
import java.text.Normalizer

private class Consejo(val palabras: List<String>, @StringRes val texto: Int)

private val consejos = listOf(
    Consejo(listOf("horno", "hornea", "hornear", "oven", "bake", "baking"), R.string.tip_oven),
    Consejo(listOf("licuadora", "licuar", "licua", "blender", "blend"), R.string.tip_blender),
    Consejo(listOf("freir", "fritura", "sofri", "fry", "saute", "aceite caliente"), R.string.tip_fry),
    Consejo(listOf("cuchillo", "picar", "pica ", "picad", "cortar", "knife", "chop", "slice"), R.string.tip_knife),
    Consejo(listOf("olla a presion", "olla de presion", "pressure cooker"), R.string.tip_pressure),
    Consejo(listOf("microondas", "microwave"), R.string.tip_microwave),
    Consejo(listOf("hervir", "hierve", "hirviendo", "boil"), R.string.tip_boil),
    Consejo(listOf("pollo", "carne", "pescado", "huevo", "chicken", "beef", "pork", "fish", "egg"), R.string.tip_raw)
)

private fun normalizar(texto: String): String =
    Normalizer.normalize(texto.lowercase(), Normalizer.Form.NFD)
        .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")

@StringRes
fun consejosPara(receta: Receta): List<Int> {
    val texto = normalizar(receta.preparacion + " " + receta.ingredientes.joinToString(" "))
    return consejos.filter { c -> c.palabras.any { it in texto } }.map { it.texto }
}