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
            error = "Please fill in both fields"
            return
        }
        val auth = Firebase.auth
        val task = if (create) auth.createUserWithEmailAndPassword(email.trim(), password)
        else auth.signInWithEmailAndPassword(email.trim(), password)
        task.addOnSuccessListener { onLoggedIn() }
            .addOnFailureListener { error = it.localizedMessage ?: "Something went wrong" }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("🏭 Idle Factory", style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(email, { email = it }, label = { Text("Email") }, singleLine = true)
        OutlinedTextField(
            password, { password = it },
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation()
        )
        Button(onClick = { submit(false) }) { Text("Log in") }
        TextButton(onClick = { submit(true) }) { Text("Create an account") }
        Text(error, color = MaterialTheme.colorScheme.error)
    }
}
