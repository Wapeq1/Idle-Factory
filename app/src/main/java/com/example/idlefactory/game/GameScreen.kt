package com.example.idlefactory.game

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.idlefactory.data.LeaderboardRepository

@Composable
fun GameScreen(vm: GameViewModel = viewModel()) {
    val s by vm.state.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Argent : ${s.money} $", style = MaterialTheme.typography.headlineMedium)
        Text("Machines : ${s.machines}")
        Button(onClick = { vm.produce() }) { Text("Produire") }
        Button(
            onClick = { vm.buyMachine() },
            enabled = s.money >= s.machineCost
        ) {
            Text("Acheter une machine (${s.machineCost} $)")
        }
        Button(onClick = { LeaderboardRepository().sendScore("Test", s.totalEarned) }) {
            Text("Envoyer mon score")
        }
    }
}