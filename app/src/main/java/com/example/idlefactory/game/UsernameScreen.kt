package com.example.idlefactory.game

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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.idlefactory.ui.GlowText
import com.example.idlefactory.ui.NeonButton
import com.example.idlefactory.ui.theme.NeonCyan

@Composable
fun UsernameScreen(onConfirm: (String) -> Unit) {
    var username by rememberSaveable { mutableStateOf("") }
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("🤖", style = MaterialTheme.typography.displaySmall)
        GlowText(
            "CHOOSE YOUR CALLSIGN", NeonCyan,
            style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center
        )
        OutlinedTextField(
            value = username,
            onValueChange = { username = it.take(16) },
            label = { Text("Username (2 to 16 characters)") },
            singleLine = true
        )
        NeonButton(
            "START",
            onClick = { onConfirm(username) },
            enabled = username.trim().length >= 2
        )
    }
}
