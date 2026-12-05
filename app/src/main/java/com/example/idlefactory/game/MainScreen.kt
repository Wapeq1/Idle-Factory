package com.example.idlefactory.game

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun MainScreen(vm: GameViewModel, onLogout: () -> Unit) {
    val status by vm.status.collectAsState()
    val s by vm.state.collectAsState()
    var tab by rememberSaveable { mutableIntStateOf(0) }

    LaunchedEffect(Unit) { vm.start() }

    if (status != LoadStatus.READY) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (status == LoadStatus.LOADING) {
                CircularProgressIndicator()
            } else {
                Text("Could not load your game")
                Button(onClick = { vm.start() }) { Text("Retry") }
                TextButton(onClick = onLogout) { Text("Log out") }
            }
        }
        return
    }

    if (s.username.isBlank()) {
        UsernameScreen(onConfirm = vm::setUsername)
        return
    }

    // Between two runs, only the skill tree is shown.
    if (s.ascending) {
        SkillTreeScreen(vm)
        return
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(selected = tab == 0, onClick = { tab = 0 },
                    icon = { Text("🏭") }, label = { Text("Factory") })
                NavigationBarItem(selected = tab == 1, onClick = { tab = 1 },
                    icon = { Text("🏆") }, label = { Text("Leaderboard") })
                NavigationBarItem(selected = tab == 2, onClick = { tab = 2 },
                    icon = { Text("♻️") }, label = { Text("Rebirth") })
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(s.username, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                TextButton(onClick = onLogout) { Text("Log out") }
            }
            when (tab) {
                0 -> GameScreen(vm)
                1 -> LeaderboardScreen(vm)
                else -> RebirthScreen(vm)
            }
        }
    }
}
