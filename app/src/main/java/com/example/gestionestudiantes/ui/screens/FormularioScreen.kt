package com.example.gestionestudiantes.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.gestionestudiantes.data.model.Estudiante

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioScreen(
    estudiante: Estudiante? = null,
    isLoading: Boolean,
    onBackClick: () -> Unit,
    onGuardarClick: (String, Int, String, Double) -> Unit
) {
    var nombre by remember { mutableStateOf(estudiante?.nombre ?: "") }
    var edad by remember { mutableStateOf(estudiante?.edad?.toString() ?: "") }
    var carrera by remember { mutableStateOf(estudiante?.carrera ?: "") }
    var promedio by remember { mutableStateOf(estudiante?.promedio?.let { String.format("%.2f", it) } ?: "") }

    var nombreError by remember { mutableStateOf(false) }
    var edadError by remember { mutableStateOf(false) }
    var carreraError by remember { mutableStateOf(false) }
    var promedioError by remember { mutableStateOf(false) }

    val esEdicion = estudiante != null

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (esEdicion) "Editar" else "Nuevo Estudiante") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, "Volver")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it; nombreError = it.isBlank() },
                label = { Text("Nombre *") },
                modifier = Modifier.fillMaxWidth(),
                isError = nombreError,
                enabled = !isLoading
            )

            OutlinedTextField(
                value = edad,
                onValueChange = {
                    edad = it
                    edadError = it.toIntOrNull() == null || (it.toIntOrNull() ?: 0) !in 15..100
                },
                label = { Text("Edad *") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = edadError,
                enabled = !isLoading
            )

            OutlinedTextField(
                value = carrera,
                onValueChange = { carrera = it; carreraError = it.isBlank() },
                label = { Text("Carrera *") },
                modifier = Modifier.fillMaxWidth(),
                isError = carreraError,
                enabled = !isLoading
            )

            OutlinedTextField(
                value = promedio,
                onValueChange = {
                    promedio = it
                    promedioError = it.toDoubleOrNull() == null || (it.toDoubleOrNull() ?: 0.0) !in 0.0..100.0
                },
                label = { Text("Promedio *") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = promedioError,
                enabled = !isLoading
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    val edadInt = edad.toIntOrNull()
                    val promedioDouble = promedio.toDoubleOrNull()

                    if (nombre.isNotBlank() && edadInt != null && edadInt in 15..100 &&
                        carrera.isNotBlank() && promedioDouble != null && promedioDouble in 0.0..100.0
                    ) {
                        onGuardarClick(nombre, edadInt, carrera, promedioDouble)
                    } else {
                        nombreError = nombre.isBlank()
                        edadError = edadInt == null || edadInt !in 15..100
                        carreraError = carrera.isBlank()
                        promedioError = promedioDouble == null || promedioDouble !in 0.0..100.0
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                } else {
                    Text(if (esEdicion) "Actualizar" else "Guardar")
                }
            }
        }
    }
}