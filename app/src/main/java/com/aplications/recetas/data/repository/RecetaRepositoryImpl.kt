package com.aplications.recetas.data.repository
import com.aplications.recetas.domain.model.Receta
import com.aplications.recetas.domain.repository.RecetaRepository
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class RecetaRepositoryImpl(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : RecetaRepository {

    private val coleccion = db.collection("recetas")

    override suspend fun obtenerRecetas(): Result<List<Receta>> =
        runCatching {
            coleccion.whereEqualTo("publica", true).get().await().documents.mapNotNull { documento ->
                documento.toObject(Receta::class.java)?.copy(id = documento.id)
            }
        }

    override suspend fun crearReceta(receta: Receta): Result<Unit> =
        runCatching {
            val documento = coleccion.document()
            documento.set(receta.copy(id = documento.id)).await()
            Unit
        }

    override suspend fun toggleLike(recetaId: String, uid: String, darLike: Boolean): Result<Unit> =
        runCatching {
            val cambio = if (darLike) FieldValue.arrayUnion(uid) else FieldValue.arrayRemove(uid)
            coleccion.document(recetaId).update("likedBy", cambio).await()
            Unit
        }
    override suspend fun obtenerMisRecetas(uid: String): Result<List<Receta>> =
        runCatching {
            coleccion.whereEqualTo("autorId", uid).get().await().documents.mapNotNull { d ->
                d.toObject(Receta::class.java)?.copy(id = d.id)
            }
        }

    override suspend fun eliminarReceta(id: String): Result<Unit> =
        runCatching {
            coleccion.document(id).delete().await()
            Unit
        }
    override suspend fun cambiarPrivacidad(id: String, publica: Boolean): Result<Unit> =
        runCatching {
            coleccion.document(id).update("publica", publica).await()
            Unit
        }
}
