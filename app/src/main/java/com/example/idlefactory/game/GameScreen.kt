package com.example.idlefactory.game

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlin.math.floor

@Composable
fun GameScreen(vm: GameViewModel) {
    val s by vm.state.collectAsState()
    val offlineGain by vm.offlineGain.collectAsState()
    val bonus by vm.bonus.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(Modifier.fillMaxWidth()) {
            Column(
                Modifier.fillMaxWidth().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("${formatNumber(floor(s.money))} $", style = MaterialTheme.typography.displaySmall)
                Text("${formatNumber(s.perSecond)} $ per second")
                Text("Total earned: ${formatNumber(floor(s.totalEarned))} $",
                    style = MaterialTheme.typography.bodySmall)
            }
        }
        if (bonus.frenzySeconds > 0) {
            Text("🔥 Frenzy x${vm.frenzyMultiplier(s)}: ${bonus.frenzySeconds}s",
                color = MaterialTheme.colorScheme.primary)
        }
        if (bonus.messageSeconds > 0) Text(bonus.message)
        if (s.veilActive) Text("🔮 Glass Veil active: x3 production")
        if (bonus.gearSeconds > 0) {
            FilledTonalButton(onClick = { vm.tapGear() }, modifier = Modifier.fillMaxWidth()) {
                Text("⚙️✨ Golden Gear! Tap it (${bonus.gearSeconds}s)")
            }
        }
        Button(onClick = { vm.produce() }, modifier = Modifier.fillMaxWidth().height(64.dp)) {
            Text("🏭 Produce (+${formatNumber(s.perClick)} $)",
                style = MaterialTheme.typography.titleLarge)
        }
        // Only the shop scrolls, so the money and the button stay visible.
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Buildings", style = MaterialTheme.typography.titleMedium)
            Item.entries.filter { it.isBuilding }.forEach { ShopRow(it, s) { vm.buy(it) } }
            Text("Upgrades", style = MaterialTheme.typography.titleMedium)
            Item.entries.filterNot { it.isBuilding }.forEach { ShopRow(it, s) { vm.buy(it) } }
        }
    }

    if (offlineGain >= 1) {
        AlertDialog(
            onDismissRequest = { vm.dismissOfflineGain() },
            title = { Text("Welcome back!") },
            text = { Text("Your factory earned ${formatNumber(floor(offlineGain))} $ while you were away.") },
            confirmButton = { TextButton(onClick = { vm.dismissOfflineGain() }) { Text("OK") } }
        )
    }
}

@Composable
private fun ShopRow(item: Item, state: GameState, onBuy: () -> Unit) {
    val price = state.cost(item)
    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("${item.title} (${state.count(item)})",
                    style = MaterialTheme.typography.titleSmall)
                Text(item.effect, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.width(8.dp))
            Button(onClick = onBuy, enabled = state.money >= price) {
                Text("${formatNumber(price)} $")
            }
        }
    }
}
