package com.aplications.recetas.domain.repository

import com.aplications.recetas.domain.model.Receta

interface RecetaRepository {

    suspend fun obtenerRecetas(): Result<List<Receta>>

    suspend fun crearReceta(receta: Receta): Result<Unit>

    suspend fun toggleLike(recetaId: String, uid: String, darLike: Boolean): Result<Unit>

    suspend fun obtenerMisRecetas(uid: String): Result<List<Receta>>
    suspend fun eliminarReceta(id: String): Result<Unit>

    suspend fun cambiarPrivacidad(id: String, publica: Boolean): Result<Unit>
}