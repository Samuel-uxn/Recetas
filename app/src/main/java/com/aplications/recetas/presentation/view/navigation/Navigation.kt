package com.aplications.recetas.presentation.view.navigation

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.aplications.recetas.R
import com.aplications.recetas.data.repository.AuthRepositoryImpl
import com.aplications.recetas.presentation.auth.GoogleAuthClient
import com.aplications.recetas.presentation.view.ScreenConfiguracion
import com.aplications.recetas.presentation.view.ScreenCrearReceta
import com.aplications.recetas.presentation.view.ScreenDetalleReceta
import com.aplications.recetas.presentation.view.ScreenInicio
import com.aplications.recetas.presentation.view.ScreenLogin
import com.aplications.recetas.presentation.view.ScreenRegistro
import com.aplications.recetas.presentation.view.ScreenSeleccionarIngredientes
import com.aplications.recetas.presentation.viewmodel.AuthViewModel
import com.aplications.recetas.presentation.viewmodel.RecetaViewModel
import kotlinx.coroutines.launch

@Composable
fun Navigation() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val recetaVm: RecetaViewModel = viewModel()

    val start = if (AuthRepositoryImpl().currentUser() != null) {
        "inicio"
    } else {
        "login"
    }

    NavHost(
        navController = navController,
        startDestination = start
    ) {

        // LOGIN
        composable("login") {
            val vm: AuthViewModel = viewModel()
            val state by vm.state.collectAsState()
            val errorText = state.errorRes?.let {
                stringResource(it)
            } ?: state.errorMsg

            LaunchedEffect(state.success) {
                if (state.success) {
                    navController.navigate("inicio") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            }

            ScreenLogin(
                onLoginClick = { email, password ->
                    vm.login(email, password)
                },
                onRegistroClick = {
                    navController.navigate("registro")
                },
                onGoogleClick = {
                    scope.launch {
                        try {
                            val token = GoogleAuthClient(context).getIdToken()
                            if (token != null) {
                                vm.loginWithGoogle(token)
                            }
                        } catch (e: GetCredentialCancellationException) {
                            // El usuario cerró el selector.
                        } catch (e: Exception) {
                            Log.e(
                                "GoogleAuth",
                                "Error: ${e::class.simpleName} - ${e.message}",
                                e
                            )
                            vm.setError(R.string.error_google)
                        }
                    }
                },
                loading = state.loading,
                error = errorText
            )
        }

        // REGISTRO
        composable("registro") {
            val vm: AuthViewModel = viewModel()
            val state by vm.state.collectAsState()
            val errorText = state.errorRes?.let {
                stringResource(it)
            } ?: state.errorMsg

            LaunchedEffect(state.success) {
                if (state.success) {
                    navController.navigate("inicio") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            }

            ScreenRegistro(
                onRegisterClick = { nombre, email, pass ->
                    vm.register(nombre, email, pass)
                },
                onLoginClick = {
                    navController.popBackStack()
                },
                onGoogleClick = {
                    scope.launch {
                        try {
                            val token = GoogleAuthClient(context).getIdToken()
                            if (token != null) {
                                vm.loginWithGoogle(token)
                            }
                        } catch (e: GetCredentialCancellationException) {
                            // El usuario cerró el selector.
                        } catch (e: Exception) {
                            Log.e(
                                "GoogleAuth",
                                "Error: ${e::class.simpleName} - ${e.message}",
                                e
                            )
                            vm.setError(R.string.error_google)
                        }
                    }
                },
                loading = state.loading,
                error = errorText
            )
        }

        composable("inicio") {
            val vm: AuthViewModel = viewModel()
            val recetasState by recetaVm.state.collectAsState()
            LaunchedEffect(Unit) { recetaVm.cargar() }

            ScreenInicio(
                recetas = recetasState.recetas,
                loading = recetasState.loading,
                error = recetasState.error,
                onRecetaClick = {
                    navController.navigate("detalle/${it.id}")
                },
                onCrearClick = {
                    navController.navigate("crear")
                },
                onBuscarClick = {
                    navController.navigate("buscar")
                },
                onConfigClick = {
                    navController.navigate("configuracion")
                },
                onLogoutClick = {
                    vm.logout()
                    navController.navigate("login") {
                        popUpTo("inicio") { inclusive = true }
                    }
                }
            )
        }

        composable("crear") {
            ScreenCrearReceta(
                onGuardar = { receta ->
                    recetaVm.crear(receta) { navController.popBackStack() }
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable("detalle/{recetaId}") { backStackEntry ->
            val state by recetaVm.state.collectAsState()
            val id = backStackEntry.arguments?.getString("recetaId") ?: ""
            val receta = state.recetas.find { it.id == id }
            val uid = AuthRepositoryImpl().currentUser()?.uid ?: ""

            ScreenDetalleReceta(
                receta = receta,
                uid = uid,
                onLikeClick = { receta?.let { recetaVm.toggleLike(it, uid) } },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable("buscar") {
            ScreenSeleccionarIngredientes(
                onBuscarClick = {
                    navController.popBackStack()
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // CONFIGURACIÓN
        composable("configuracion") {
            ScreenConfiguracion(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}