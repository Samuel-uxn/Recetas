package com.aplications.recetas.presentation.view.navigation

import android.util.Log
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.aplications.recetas.R
import com.aplications.recetas.data.repository.AuthRepositoryImpl
import com.aplications.recetas.notifications.cancelarRecordatorio
import com.aplications.recetas.presentation.auth.GoogleAuthClient
import com.aplications.recetas.presentation.view.ScreenConfiguracion
import com.aplications.recetas.presentation.view.ScreenCrearReceta
import com.aplications.recetas.presentation.view.ScreenDetalleReceta
import com.aplications.recetas.presentation.view.ScreenInicio
import com.aplications.recetas.presentation.view.ScreenLogin
import com.aplications.recetas.presentation.view.ScreenMisRecetas
import com.aplications.recetas.presentation.view.ScreenRegistro
import com.aplications.recetas.presentation.view.ScreenResultados
import com.aplications.recetas.presentation.view.ScreenSeleccionarIngredientes
import com.aplications.recetas.presentation.viewmodel.AuthViewModel
import com.aplications.recetas.presentation.viewmodel.RecetaViewModel
import kotlinx.coroutines.launch

private data class Destino(val ruta: String, val etiqueta: Int, val icono: ImageVector)

private val destinos = listOf(
    Destino("inicio", R.string.nav_home, Icons.Filled.Home),
    Destino("buscar", R.string.nav_search, Icons.Filled.Search),
    Destino("mis_recetas", R.string.nav_mine, Icons.Filled.Restaurant),
    Destino("configuracion", R.string.settings_title, Icons.Filled.Settings)
)

@Composable
private fun BarraInferior(rutaActual: String?, navController: NavHostController) {
    NavigationBar {
        destinos.forEach { d ->
            NavigationBarItem(
                selected = rutaActual == d.ruta,
                onClick = {
                    navController.navigate(d.ruta) {
                        popUpTo("inicio") { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(d.icono, contentDescription = null) },
                label = { Text(stringResource(d.etiqueta)) }
            )
        }
    }
}

@Composable
fun Navigation() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val recetaVm: RecetaViewModel = viewModel()   // uno solo para toda la app

    val start = if (AuthRepositoryImpl().currentUser() != null) "inicio" else "login"

    val entrada by navController.currentBackStackEntryAsState()
    val rutaActual = entrada?.destination?.route
    val conBarra = rutaActual in destinos.map { it.ruta }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = { if (conBarra) BarraInferior(rutaActual, navController) }
    ) { padding ->

        NavHost(
            modifier = Modifier.padding(padding),
            navController = navController,
            startDestination = start
        ) {

            composable("login") {
                val vm: AuthViewModel = viewModel()
                val state by vm.state.collectAsState()
                val errorText = state.errorRes?.let { stringResource(it) } ?: state.errorMsg

                LaunchedEffect(state.success) {
                    if (state.success) {
                        navController.navigate("inicio") {
                            popUpTo("login") { inclusive = true }
                        }
                    }
                }

                ScreenLogin(
                    onLoginClick = { email, password -> vm.login(email, password) },
                    onRegistroClick = { navController.navigate("registro") },
                    onGoogleClick = {
                        scope.launch {
                            try {
                                val token = GoogleAuthClient(context).getIdToken()
                                if (token != null) vm.loginWithGoogle(token)
                            } catch (e: GetCredentialCancellationException) {
                                // El usuario cerró el selector.
                            } catch (e: Exception) {
                                Log.e("GoogleAuth", "Error: ${e::class.simpleName} - ${e.message}", e)
                                vm.setError(R.string.error_google)
                            }
                        }
                    },
                    loading = state.loading,
                    error = errorText
                )
            }

            composable("registro") {
                val vm: AuthViewModel = viewModel()
                val state by vm.state.collectAsState()
                val errorText = state.errorRes?.let { stringResource(it) } ?: state.errorMsg

                LaunchedEffect(state.success) {
                    if (state.success) {
                        navController.navigate("inicio") {
                            popUpTo("login") { inclusive = true }
                        }
                    }
                }

                ScreenRegistro(
                    onRegisterClick = { nombre, email, pass -> vm.register(nombre, email, pass) },
                    onLoginClick = { navController.popBackStack() },
                    onGoogleClick = {
                        scope.launch {
                            try {
                                val token = GoogleAuthClient(context).getIdToken()
                                if (token != null) vm.loginWithGoogle(token)
                            } catch (e: GetCredentialCancellationException) {
                                // El usuario cerró el selector.
                            } catch (e: Exception) {
                                Log.e("GoogleAuth", "Error: ${e::class.simpleName} - ${e.message}", e)
                                vm.setError(R.string.error_google)
                            }
                        }
                    },
                    loading = state.loading,
                    error = errorText
                )
            }


            composable("inicio") {
                val state by recetaVm.state.collectAsState()
                val nombre = AuthRepositoryImpl().currentUser()?.name ?: ""
                LaunchedEffect(Unit) { recetaVm.cargar() }

                ScreenInicio(
                    nombre = nombre,
                    recetas = state.recetas,
                    loading = state.loading,
                    error = state.error,
                    onRecetaClick = { navController.navigate("detalle/${it.id}") }
                )
            }
            composable("buscar") {
                ScreenSeleccionarIngredientes(
                    onBuscarClick = { ingredientes ->
                        recetaVm.buscarPorIngredientes(ingredientes) {
                            navController.navigate("resultados")
                        }
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable("resultados") {
                val state by recetaVm.state.collectAsState()

                ScreenResultados(
                    resultados = state.resultados,
                    onRecetaClick = { navController.navigate("detalle/${it.id}") },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable("mis_recetas") {
                val state by recetaVm.state.collectAsState()
                val uid = AuthRepositoryImpl().currentUser()?.uid ?: ""
                LaunchedEffect(Unit) { recetaVm.cargarMisRecetas(uid) }

                ScreenMisRecetas(
                    recetas = state.misRecetas,
                    onRecetaClick = { navController.navigate("detalle/${it.id}") },
                    onCrearClick = { navController.navigate("crear") },
                    onEliminar = { recetaVm.eliminar(it) },
                    onCambiarPrivacidad = { receta, publica -> recetaVm.cambiarPrivacidad(receta, publica) }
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
                val receta = (state.recetas + state.misRecetas).find { it.id == id }
                val uid = AuthRepositoryImpl().currentUser()?.uid ?: ""

                ScreenDetalleReceta(
                    receta = receta,
                    uid = uid,
                    onLikeClick = { receta?.let { recetaVm.toggleLike(it, uid) } },
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable("configuracion") {
                val vm: AuthViewModel = viewModel()

                ScreenConfiguracion(
                    onLogoutClick = {
                        vm.logout()
                        recetaVm.limpiar()
                        cancelarRecordatorio(context)
                        navController.navigate("login") {
                            popUpTo("inicio") { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}