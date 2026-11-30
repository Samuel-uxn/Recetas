package com.aplications.recetas.presentation.viewmodel

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aplications.recetas.R
import com.aplications.recetas.data.repository.AuthRepositoryImpl
import com.aplications.recetas.domain.model.User
import com.aplications.recetas.domain.repository.AuthRepository
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class AuthState(
    val loading: Boolean = false,
    @StringRes val errorRes: Int? = null,
    val errorMsg: String? = null,      // por si Firebase devuelve algo inesperado
    val success: Boolean = false
)
class AuthViewModel(
    private val repository: AuthRepository = AuthRepositoryImpl()
) : ViewModel() {

    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state

    fun register(nombre: String, email: String, pass: String) =
        launchAuth { repository.register(nombre, email, pass) }

    fun login(email: String, pass: String) =
        launchAuth { repository.login(email, pass) }

    private fun errorState(e: Throwable): AuthState = when (e) {
        is FirebaseAuthUserCollisionException -> AuthState(errorRes = R.string.error_email_exists)
        is FirebaseAuthWeakPasswordException -> AuthState(errorRes = R.string.error_weak_password)
        is FirebaseAuthInvalidCredentialsException -> AuthState(errorRes = R.string.error_invalid_credentials)
        is FirebaseAuthInvalidUserException -> AuthState(errorRes = R.string.error_user_not_found)
        is FirebaseNetworkException -> AuthState(errorRes = R.string.error_network)
        else -> AuthState(errorRes = R.string.error_generic)
    }

    private fun launchAuth(call: suspend () -> Result<User>) {
        viewModelScope.launch {
            _state.value = AuthState(loading = true)
            call()
                .onSuccess { _state.value = AuthState(success = true) }
                .onFailure { _state.value = errorState(it) }
        }
    }


    fun loginWithGoogle(idToken: String) =
        launchAuth { repository.loginWithGoogle(idToken) }

    fun setError(@StringRes res: Int) {
        _state.value = AuthState(errorRes = res)
    }

    fun logout() {
        repository.logout()
        _state.value = AuthState()   // limpia el estado (success vuelve a false)
    }
}