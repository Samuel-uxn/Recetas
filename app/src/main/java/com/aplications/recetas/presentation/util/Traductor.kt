package com.aplications.recetas.presentation.util

import com.aplications.recetas.domain.model.Receta
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.languageid.LanguageIdentification
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.tasks.await

object Traductor {

    private suspend fun traducir(texto: String, origen: String, destino: String): String {
        if (texto.isBlank() || origen == destino) return texto
        val opciones = TranslatorOptions.Builder()
            .setSourceLanguage(origen)
            .setTargetLanguage(destino)
            .build()
        val translator = Translation.getClient(opciones)
        return try {
            translator.downloadModelIfNeeded(DownloadConditions.Builder().build()).await()
            translator.translate(texto).await()
        } finally {
            translator.close()
        }
    }

    private suspend fun detectar(texto: String): String? {
        val codigo = LanguageIdentification.getClient().identifyLanguage(texto).await()
        return if (codigo == "und") null else codigo
    }

    /** Para la búsqueda: devuelve el ingrediente en español e inglés. */
    suspend fun equivalentes(ingrediente: String): List<String> =
        runCatching {
            listOf(
                traducir(ingrediente, TranslateLanguage.ENGLISH, TranslateLanguage.SPANISH),
                traducir(ingrediente, TranslateLanguage.SPANISH, TranslateLanguage.ENGLISH)
            ).filter { it.isNotBlank() && !it.equals(ingrediente, ignoreCase = true) }
        }.getOrDefault(emptyList())   // sin internet o sin modelo: busca solo con el original

    /** Para el botón Traducir: devuelve la receta en el idioma pedido ("es" o "en"). */
    suspend fun traducirReceta(r: Receta, destino: String): Receta {
        val muestra = r.preparacion.ifBlank { r.titulo + " " + r.ingredientes.joinToString(" ") }
        val origen = detectar(muestra) ?: return r
        if (origen == destino || origen !in listOf("es", "en")) return r
        return r.copy(
            titulo = traducir(r.titulo, origen, destino),
            ingredientes = r.ingredientes.map { traducir(it, origen, destino) },
            preparacion = traducir(r.preparacion, origen, destino)
        )
    }
}