package com.example.idlefactory.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

@Composable
fun LoginScreen(onLoggedIn: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    fun submit(create: Boolean) {
        if (email.isBlank() || password.isBlank()) {
            error = "Remplissez les deux champs"
            return
        }
        val auth = Firebase.auth
        val task = if (create) auth.createUserWithEmailAndPassword(email.trim(), password)
        else auth.signInWithEmailAndPassword(email.trim(), password)
        task.addOnSuccessListener { onLoggedIn() }
            .addOnFailureListener { error = it.localizedMessage ?: "Erreur" }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlinedTextField(email, { email = it }, label = { Text("E-mail") })
        OutlinedTextField(
            password, { password = it },
            label = { Text("Mot de passe") },
            visualTransformation = PasswordVisualTransformation()
        )
        Button(onClick = { submit(false) }) { Text("Se connecter") }
        TextButton(onClick = { submit(true) }) { Text("Créer un compte") }
        Text(error, color = MaterialTheme.colorScheme.error)
    }
}