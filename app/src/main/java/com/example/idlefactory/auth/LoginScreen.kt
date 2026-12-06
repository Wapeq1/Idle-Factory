package com.example.idlefactory.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.idlefactory.ui.GlowText
import com.example.idlefactory.ui.NeonButton
import com.example.idlefactory.ui.theme.NeonCyan
import com.example.idlefactory.ui.theme.NeonMagenta
import com.example.idlefactory.ui.theme.NeonRed
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

@Composable
fun LoginScreen(onLoggedIn: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }

    fun submit(create: Boolean) {
        if (email.isBlank() || password.isBlank()) {
            error = "Please fill in both fields"
            return
        }
        busy = true
        error = ""
        val auth = Firebase.auth
        val task = if (create) auth.createUserWithEmailAndPassword(email.trim(), password)
        else auth.signInWithEmailAndPassword(email.trim(), password)
        task.addOnSuccessListener { busy = false; onLoggedIn() }
            .addOnFailureListener {
                busy = false
                error = it.localizedMessage ?: "Something went wrong"
            }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("🤖", style = MaterialTheme.typography.displaySmall)
        GlowText("IDLE FACTORY", NeonCyan, style = MaterialTheme.typography.headlineMedium)
        GlowText("// ACCESS TERMINAL", NeonMagenta, style = MaterialTheme.typography.labelMedium)
        OutlinedTextField(email, { email = it }, label = { Text("Email") }, singleLine = true)
        OutlinedTextField(
            password, { password = it },
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation()
        )
        NeonButton(if (busy) "CONNECTING…" else "LOG IN", onClick = { submit(false) }, enabled = !busy)
        NeonButton("CREATE AN ACCOUNT", onClick = { submit(true) }, color = NeonMagenta, enabled = !busy, compact = true)
        if (error.isNotEmpty()) GlowText(error, NeonRed, style = MaterialTheme.typography.bodySmall)
    }
}
