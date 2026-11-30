package com.aplications.recetas.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aplications.recetas.data.repository.RecetaRepositoryImpl
import com.aplications.recetas.domain.model.Receta
import com.aplications.recetas.domain.repository.RecetaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class RecetaState(
    val recetas: List<Receta> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null
)

class RecetaViewModel(
    private val repository: RecetaRepository = RecetaRepositoryImpl()
) : ViewModel() {

    private val _state = MutableStateFlow(RecetaState())
    val state: StateFlow<RecetaState> = _state

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                loading = true,
                error = null
            )

            repository.obtenerRecetas()
                .onSuccess { recetas ->
                    _state.value = RecetaState(
                        recetas = recetas,
                        loading = false
                    )
                }
                .onFailure { error ->
                    _state.value = _state.value.copy(
                        loading = false,
                        error = error.message
                    )
                }
        }
    }

    fun crear(receta: Receta, onListo: () -> Unit) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                loading = true,
                error = null
            )

            repository.crearReceta(receta)
                .onSuccess {
                    cargar()
                    onListo()
                }
                .onFailure { error ->
                    _state.value = _state.value.copy(
                        loading = false,
                        error = error.message
                    )
                }
        }
    }
    fun toggleLike(receta: Receta, uid: String) {
        val yaDioLike = uid in receta.likedBy

        _state.value = _state.value.copy(
            recetas = _state.value.recetas.map {
                if (it.id == receta.id)
                    it.copy(likedBy = if (yaDioLike) it.likedBy - uid else it.likedBy + uid)
                else it
            }
        )

        viewModelScope.launch {
            repository.toggleLike(receta.id, uid, !yaDioLike)
                .onFailure { cargar() }
        }
    }
}
