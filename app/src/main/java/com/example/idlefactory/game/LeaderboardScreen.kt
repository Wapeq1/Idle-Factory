package com.example.idlefactory.game

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

@Composable
fun LeaderboardScreen(vm: GameViewModel) {
    val board by vm.leaderboard.collectAsState()
    val myUid = Firebase.auth.currentUser?.uid

    LaunchedEffect(Unit) { vm.refreshLeaderboard() }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("🏆 Top 10", style = MaterialTheme.typography.headlineMedium)
        if (board.loading) CircularProgressIndicator()
        if (board.error) Text("Could not load the leaderboard",
            color = MaterialTheme.colorScheme.error)
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(board.scores) { index, entry ->
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(16.dp)) {
                        val weight = if (entry.uid == myUid) FontWeight.Bold else FontWeight.Normal
                        Text("${index + 1}. ${entry.username}", Modifier.weight(1f), fontWeight = weight)
                        Text("${formatNumber(kotlin.math.floor(entry.score))} $", fontWeight = weight)
                    }
                }
            }
        }
        OutlinedButton(onClick = { vm.refreshLeaderboard() }) { Text("Refresh") }
    }
}
