package com.example.idlefactory

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.idlefactory.game.GameScreen
import com.example.idlefactory.ui.theme.IdleFactoryTheme

import androidx.compose.runtime.*
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.example.idlefactory.auth.LoginScreen
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            IdleFactoryTheme {
                var loggedIn by remember { mutableStateOf(Firebase.auth.currentUser != null) }
                if (loggedIn) GameScreen()
                else LoginScreen(onLoggedIn = { loggedIn = true })
            }
        }
    }
}
