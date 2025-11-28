package com.serva.laboratorio12_serva

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.serva.laboratorio12_serva.firestore.FirestoreManager
import com.serva.laboratorio12_serva.model.Curso

@Composable
fun CoursesScreen(navController: NavController) {

    var cursos by remember { mutableStateOf(emptyList<Curso>()) }

    // Escuchar cambios en tiempo real
    LaunchedEffect(Unit) {
        FirestoreManager.getCoursesRealtime { lista ->
            cursos = lista
        }
    }

    var showDialog by remember { mutableStateOf(false) }
    var cursoToEdit by remember { mutableStateOf<Curso?>(null) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    cursoToEdit = null // Nuevo curso
                    showDialog = true
                }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar Curso")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
        ) {

            Text("Mis Cursos 📚", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(16.dp))

            LazyColumn {
                items(cursos) { curso ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                    ) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(curso.nombre, style = MaterialTheme.typography.titleMedium)
                                Text("Horario: ${curso.horario}")
                                Text("Profesor: ${curso.profesor}")
                            }

                            Row {
                                IconButton(onClick = {
                                    cursoToEdit = curso
                                    showDialog = true
                                }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Editar")
                                }

                                IconButton(onClick = {
                                    FirestoreManager.deleteCourse(curso.id)
                                }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Eliminar")
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showDialog) {
            AddOrEditCourseDialog(
                curso = cursoToEdit,
                onDismiss = { showDialog = false },
                onSave = { curso ->
                    if (curso.id.isEmpty()) {
                        FirestoreManager.addCourse(curso)
                    } else {
                        FirestoreManager.updateCourse(curso)
                    }
                    showDialog = false
                }
            )
        }
    }
}

@Composable
fun AddOrEditCourseDialog(
    curso: Curso?,
    onDismiss: () -> Unit,
    onSave: (Curso) -> Unit
) {
    var nombre by remember { mutableStateOf(curso?.nombre ?: "") }
    var horario by remember { mutableStateOf(curso?.horario ?: "") }
    var profesor by remember { mutableStateOf(curso?.profesor ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(onClick = {
                if (nombre.isNotBlank() && horario.isNotBlank() && profesor.isNotBlank()) {
                    val nuevoCurso = Curso(
                        id = curso?.id ?: "",
                        nombre = nombre,
                        horario = horario,
                        profesor = profesor
                    )
                    onSave(nuevoCurso)
                }
            }) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        },
        title = {
            Text(if (curso == null) "Nuevo Curso" else "Editar Curso")
        },
        text = {
            Column {
                OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre del curso") })
                OutlinedTextField(value = horario, onValueChange = { horario = it }, label = { Text("Horario") })
                OutlinedTextField(value = profesor, onValueChange = { profesor = it }, label = { Text("Profesor") })
            }
        }
    )
}
