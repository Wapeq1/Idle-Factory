package com.example.idlefactory.game

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun RebirthScreen(vm: GameViewModel) {
    val s by vm.state.collectAsState()
    var confirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("♻️ Rebirth", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Restart your factory to gain Blueprints. Each Blueprint permanently " +
                    "adds +$BLUEPRINT_BONUS_PERCENT% production. You can only buy skills " +
                    "right after a rebirth.",
            textAlign = TextAlign.Center
        )
        Text("Blueprints: ${formatNumber(s.blueprints)}")
        Text("Current bonus: +${formatNumber(s.blueprints * BLUEPRINT_BONUS_PERCENT)}%")
        Text("Rebirths: ${s.rebirths}")
        Text("Next Blueprint at ${formatNumber(s.nextBlueprintAt)} $ total earned " +
                "(now ${formatNumber(kotlin.math.floor(s.totalEarned))} $)", textAlign = TextAlign.Center)
        Button(onClick = { confirm = true }, enabled = s.pendingBlueprints >= 1) {
            Text("Rebirth (+${formatNumber(s.pendingBlueprints)} Blueprints)")
        }
    }

    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text("Rebirth now?") },
            text = {
                Text("You will lose your money, buildings and upgrades. You keep your " +
                        "Blueprints, skills and total earnings. The skill tree will open " +
                        "before your next run.")
            },
            confirmButton = {
                TextButton(onClick = { vm.rebirth(); confirm = false }) { Text("Rebirth") }
            },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancel") } }
        )
    }
}
