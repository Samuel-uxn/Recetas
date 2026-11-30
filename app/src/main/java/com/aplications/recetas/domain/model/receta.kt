package com.aplications.recetas.domain.model

data class Receta(
    val id: String = "",
    val titulo: String = "",
    val tiempo: String = "",
    val dificultad: String = "",
    val ingredientes: List<String> = emptyList(),
    val preparacion: String = "",
    val autorId: String = "",
    val autorNombre: String = "",
    val publica: Boolean = true,
    val likedBy: List<String> = emptyList(),
    val imagenBase64: String = "",
)