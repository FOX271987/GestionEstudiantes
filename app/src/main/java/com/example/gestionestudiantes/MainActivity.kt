package com.example.gestionestudiantes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.gestionestudiantes.ui.screens.*
import com.example.gestionestudiantes.ui.theme.GestionEstudiantesTheme
import com.example.gestionestudiantes.ui.viewmodel.EstudianteViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: EstudianteViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GestionEstudiantesTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    AppNavigation(viewModel)
                }
            }
        }
    }
}

@Composable
fun AppNavigation(viewModel: EstudianteViewModel) {
    val navController = rememberNavController()

    val estudiantes by viewModel.estudiantes
    val estudianteSeleccionado by viewModel.estudianteSeleccionado
    val isLoading by viewModel.isLoading
    val error by viewModel.error
    val operacionExitosa by viewModel.operacionExitosa

    LaunchedEffect(operacionExitosa) {
        if (operacionExitosa) {
            navController.popBackStack()
            viewModel.resetearOperacionExitosa()
        }
    }

    NavHost(navController = navController, startDestination = "lista") {
        composable("lista") {
            ListaEstudiantesScreen(
                estudiantes = estudiantes,
                isLoading = isLoading,
                error = error,
                onEstudianteClick = { navController.navigate("detalle/$it") },
                onAgregarClick = { viewModel.limpiarEstudianteSeleccionado(); navController.navigate("nuevo") },
                onEliminarClick = { viewModel.eliminarEstudiante(it) },
                onRecargarClick = { viewModel.cargarEstudiantes() }
            )
        }

        composable("detalle/{id}", arguments = listOf(navArgument("id") { type = NavType.IntType })) {
            val id = it.arguments?.getInt("id") ?: 0
            LaunchedEffect(id) { viewModel.cargarEstudiante(id) }
            DetalleEstudianteScreen(
                estudiante = estudianteSeleccionado,
                isLoading = isLoading,
                onBackClick = { navController.popBackStack() },
                onEditarClick = { navController.navigate("editar/$it") }
            )
        }

        composable("nuevo") {
            FormularioScreen(
                estudiante = null,
                isLoading = isLoading,
                onBackClick = { navController.popBackStack() },
                onGuardarClick = { n, e, c, p -> viewModel.crearEstudiante(n, e, c, p) }
            )
        }

        composable("editar/{id}", arguments = listOf(navArgument("id") { type = NavType.IntType })) {
            val id = it.arguments?.getInt("id") ?: 0
            LaunchedEffect(id) { viewModel.cargarEstudiante(id) }
            FormularioScreen(
                estudiante = estudianteSeleccionado,
                isLoading = isLoading,
                onBackClick = { navController.popBackStack() },
                onGuardarClick = { n, e, c, p -> viewModel.actualizarEstudiante(id, n, e, c, p) }
            )
        }
    }
}