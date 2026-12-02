package com.aplications.recetas.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aplications.recetas.data.repository.RecetaRepositoryImpl
import com.aplications.recetas.domain.model.Receta
import com.aplications.recetas.domain.repository.RecetaRepository
import com.aplications.recetas.domain.usecase.RecetaCoincidencia
import com.aplications.recetas.domain.usecase.recomendarRecetas
import com.aplications.recetas.presentation.util.Traductor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.time.withTimeoutOrNull
import kotlinx.coroutines.withTimeoutOrNull
data class RecetaState(
    val recetas: List<Receta> = emptyList(),
    val misRecetas: List<Receta> = emptyList(),
    val resultados: List<RecetaCoincidencia> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null
)

class RecetaViewModel(
    private val repository: RecetaRepository = RecetaRepositoryImpl()
) : ViewModel() {

    private val _state = MutableStateFlow(RecetaState())
    val state: StateFlow<RecetaState> = _state

    fun cargar() {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            repository.obtenerRecetas()
                .onSuccess { _state.value = _state.value.copy(recetas = it, loading = false) }
                .onFailure { _state.value = _state.value.copy(loading = false, error = it.message) }
        }
    }

    fun cargarMisRecetas(uid: String) {
        viewModelScope.launch {
            repository.obtenerMisRecetas(uid)
                .onSuccess { _state.value = _state.value.copy(misRecetas = it) }
                .onFailure { _state.value = _state.value.copy(error = it.message) }
        }
    }

    fun crear(receta: Receta, onListo: () -> Unit) {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            repository.crearReceta(receta)
                .onSuccess {
                    cargar()
                    cargarMisRecetas(receta.autorId)
                    onListo()
                }
                .onFailure { _state.value = _state.value.copy(loading = false, error = it.message) }
        }
    }

    fun eliminar(receta: Receta) {
        // Se quita de la pantalla al instante
        _state.value = _state.value.copy(
            recetas = _state.value.recetas.filter { it.id != receta.id },
            misRecetas = _state.value.misRecetas.filter { it.id != receta.id }
        )
        viewModelScope.launch {
            repository.eliminarReceta(receta.id).onFailure {
                cargar()
                cargarMisRecetas(receta.autorId)
            }
        }
    }

    fun toggleLike(receta: Receta, uid: String) {
        val yaDioLike = uid in receta.likedBy
        fun actualizar(lista: List<Receta>) = lista.map {
            if (it.id == receta.id)
                it.copy(likedBy = if (yaDioLike) it.likedBy - uid else it.likedBy + uid)
            else it
        }
        _state.value = _state.value.copy(
            recetas = actualizar(_state.value.recetas),
            misRecetas = actualizar(_state.value.misRecetas)
        )
        viewModelScope.launch {
            repository.toggleLike(receta.id, uid, !yaDioLike).onFailure { cargar() }
        }
    }

    fun buscarPorIngredientes(misIngredientes: List<String>, onListo: () -> Unit) {
        // 1. Resultado inmediato, sin esperar a ninguna traducción
        _state.value = _state.value.copy(
            resultados = recomendarRecetas(_state.value.recetas, misIngredientes)
        )
        onListo()

        // 2. En segundo plano: amplía con las traducciones (máximo 20 segundos)
        viewModelScope.launch {
            val ampliados = withTimeoutOrNull(20_000) {
                misIngredientes
                    .flatMap { listOf(it) + Traductor.equivalentes(it) }
                    .distinct()
            } ?: return@launch

            _state.value = _state.value.copy(
                resultados = recomendarRecetas(_state.value.recetas, ampliados)
            )
        }
    }

    fun limpiar() {
        _state.value = RecetaState()
    }
    fun cambiarPrivacidad(receta: Receta, publica: Boolean) {
        // Se actualiza en pantalla al instante
        _state.value = _state.value.copy(
            misRecetas = _state.value.misRecetas.map {
                if (it.id == receta.id) it.copy(publica = publica) else it
            }
        )
        viewModelScope.launch {
            repository.cambiarPrivacidad(receta.id, publica)
                .onSuccess { cargar() }   // refresca el inicio: la receta aparece o desaparece
                .onFailure { cargarMisRecetas(receta.autorId) }   // si falló, vuelve al estado real
        }
    }
}