package com.example.idlefactory

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.idlefactory.auth.LoginScreen
import com.example.idlefactory.game.GameViewModel
import com.example.idlefactory.game.MainScreen
import com.example.idlefactory.ui.CyberBackground
import com.example.idlefactory.ui.theme.IdleFactoryTheme
import com.example.idlefactory.ui.theme.NeonCyan
import com.example.idlefactory.ui.theme.NeonGold
import com.example.idlefactory.ui.theme.TextMain
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    private val vm: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // The whole interface is designed for a phone held upright.
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent { IdleFactoryTheme { Root() } }
    }

    @Composable
    private fun Root() {
        val bonus by vm.bonus.collectAsState()
        var loggedIn by remember { mutableStateOf(Firebase.auth.currentUser != null) }
        Box(Modifier.fillMaxSize()) {
            CyberBackground(accent = if (bonus.frenzySeconds > 0) NeonGold else NeonCyan)
            Surface(
                modifier = Modifier.fillMaxSize().safeDrawingPadding(),
                color = Color.Transparent,
                contentColor = TextMain
            ) {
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

    // Saves when the player leaves the app.
    override fun onStop() {
        vm.save()
        super.onStop()
    }
}
