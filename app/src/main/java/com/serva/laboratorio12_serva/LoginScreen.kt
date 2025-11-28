package com.serva.laboratorio12_serva

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.serva.laboratorio12_serva.R

@Composable
fun LoginScreen(
    onNavigateToRegister: () -> Unit,
    onLoginSuccess: () -> Unit // Corregido el nombre
) {
    val auth = FirebaseAuth.getInstance()
    val context = LocalContext.current

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // -------- TÍTULO SUPERIOR --------
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally // Alineación para el título y la imagen
        ) {
            Text(
                text = "Programación Móvil - Tecsup",
                style = MaterialTheme.typography.titleMedium, // Ajustado a titleMedium si es necesario
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(12.dp))

            Image(
                painter = painterResource(id = R.drawable.ic_launcher_background), // Asegúrate que el nombre del drawable sea correcto
                contentDescription = "Logo de Tecsup", // Mejor descripción
                modifier = Modifier
                    .size(120.dp)
            )
        }

        Spacer(Modifier.height(24.dp)) // Espacio entre encabezado e inicio de sesión

        // -------- FORMULARIO DE INICIO DE SESIÓN --------
        Column(
            modifier = Modifier
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Iniciar Sesión 🔐", style = MaterialTheme.typography.headlineMedium) // Añadido emoji opcional
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Correo Electrónico") }, // Corregido
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp)) // Espacio entre campos

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Contraseña") }, // Corregido
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    if (email.isBlank() || password.isBlank()) {
                        Toast.makeText(context, "Complete todos los campos", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    isLoading = true
                    auth.signInWithEmailAndPassword(email, password)
                        .addOnCompleteListener { task ->
                            isLoading = false
                            if (task.isSuccessful) {
                                Toast.makeText(context, "Inicio Exitoso ✅", Toast.LENGTH_SHORT).show() // Mensaje más claro
                                onLoginSuccess() // Nombre corregido
                            } else {
                                Toast.makeText(
                                    context,
                                    "Error: ${task.exception?.message}", // Mensaje de error más descriptivo
                                    Toast.LENGTH_LONG // Usar LENGTH_LONG para errores puede ser útil
                                ).show()
                            }
                        }
                },
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isLoading) "Cargando..." else "Ingresar")
            }

            TextButton(onClick = onNavigateToRegister) {
                Text("¿No tienes cuenta? Regístrate aquí") // Texto corregido
            }
        }

        // -------- PIE DE PÁGINA --------
        Text(
            text = "Sergio Serva - Tecsup", // Nombre del autor
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp),
            textAlign = TextAlign.Center
        )
    }
}