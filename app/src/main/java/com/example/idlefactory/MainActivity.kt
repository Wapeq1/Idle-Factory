package com.example.idlefactory

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.idlefactory.auth.LoginScreen
import com.example.idlefactory.game.GameViewModel
import com.example.idlefactory.game.MainScreen
import com.example.idlefactory.ui.theme.IdleFactoryTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    private val vm: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IdleFactoryTheme {
                Surface(Modifier.fillMaxSize()) {
                    var loggedIn by remember { mutableStateOf(Firebase.auth.currentUser != null) }
                    Box(Modifier.fillMaxSize().safeDrawingPadding()) {
                        if (loggedIn) {
                            MainScreen(vm, onLogout = {
                                vm.logout()
                                loggedIn = false
                            })
                        } else {
                            LoginScreen(onLoggedIn = { loggedIn = true })
                        }
                    }
                }
            }
        }
    }

    // Saves when the player leaves the app.
    override fun onStop() {
        vm.save()
        super.onStop()
    }
}
