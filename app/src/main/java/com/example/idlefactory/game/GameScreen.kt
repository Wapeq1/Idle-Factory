package com.example.idlefactory.game

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.idlefactory.ui.CutShape
import com.example.idlefactory.ui.GlowText
import com.example.idlefactory.ui.SmallCutShape
import com.example.idlefactory.ui.icon
import com.example.idlefactory.ui.neon
import com.example.idlefactory.ui.rememberPulse
import com.example.idlefactory.ui.theme.NeonCyan
import com.example.idlefactory.ui.theme.NeonGold
import com.example.idlefactory.ui.theme.NeonMagenta
import com.example.idlefactory.ui.theme.TextDim
import kotlin.math.floor

@Composable
fun GameScreen(vm: GameViewModel) {
    val s by vm.state.collectAsState()
    val offlineGain by vm.offlineGain.collectAsState()
    val pulse = rememberPulse()

    Column(Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
        Hud(s)
        Spacer(Modifier.height(8.dp))
        FactoryStage(vm, Modifier.fillMaxWidth().weight(0.85f))
        Spacer(Modifier.height(8.dp))
        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1.15f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 8.dp)
        ) {
            item { SectionLabel("// BUILDINGS") }
            items(Item.entries.filter { it.isBuilding }) { entry ->
                ShopRow(entry, s, pulse) { vm.buy(entry) }
            }
            item { SectionLabel("// UPGRADES") }
            items(Item.entries.filterNot { it.isBuilding }) { entry ->
                ShopRow(entry, s, pulse) { vm.buy(entry) }
            }
        }
    }

    if (offlineGain >= 1) {
        AlertDialog(
            onDismissRequest = { vm.dismissOfflineGain() },
            title = { GlowText("WELCOME BACK", NeonCyan) },
            text = { Text("Your factory earned ${formatNumber(floor(offlineGain))} $ while you were away.") },
            confirmButton = { TextButton(onClick = { vm.dismissOfflineGain() }) { Text("COLLECT") } }
        )
    }
}

@Composable
private fun Hud(s: GameState) {
    Column(
        Modifier.fillMaxWidth().neon(NeonCyan).clip(CutShape).padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text("CREDITS", style = MaterialTheme.typography.labelSmall, color = TextDim)
        GlowText(
            "${formatNumber(floor(s.money))} $",
            NeonCyan,
            style = MaterialTheme.typography.displaySmall,
            maxLines = 1
        )
        Row(Modifier.fillMaxWidth()) {
            GlowText(
                "⚡ ${formatNumber(s.perSecond)} $/s",
                NeonGold,
                Modifier.weight(1f),
                MaterialTheme.typography.labelLarge,
                maxLines = 1,
                glow = false
            )
            Text(
                "Σ ${formatNumber(floor(s.totalEarned))} $",
                style = MaterialTheme.typography.labelSmall,
                color = TextDim,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, style = MaterialTheme.typography.labelMedium, color = TextDim, modifier = Modifier.padding(top = 4.dp))
}

@Composable
private fun ShopRow(entry: Item, s: GameState, pulse: State<Float>, onBuy: () -> Unit) {
    val price = s.cost(entry)
    val affordable = s.money >= price
    val color = if (entry.isBuilding) NeonCyan else NeonMagenta
    val shown = if (affordable) color else TextDim
    val fraction = (s.money / price).coerceIn(0.0, 1.0).toFloat()

    Row(
        Modifier.fillMaxWidth()
            .neon(shown.copy(alpha = if (affordable) 1f else 0.5f), glow = { if (affordable) pulse.value else 0f })
            .clip(CutShape)
            .clickable(enabled = affordable, onClick = onBuy)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(44.dp).neon(shown, SmallCutShape, color.copy(alpha = 0.08f), glow = { 0.3f }),
            contentAlignment = Alignment.Center
        ) {
            Text(entry.icon(), fontSize = 22.sp)
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    entry.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (affordable) MaterialTheme.colorScheme.onSurface else TextDim,
                    maxLines = 1,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Spacer(Modifier.width(6.dp))
                Text("×${s.count(entry)}", style = MaterialTheme.typography.labelMedium, color = shown)
            }
            Text(entry.effect, style = MaterialTheme.typography.bodySmall, color = TextDim, maxLines = 2)
            Spacer(Modifier.height(4.dp))
            Box(Modifier.fillMaxWidth().height(3.dp).background(TextDim.copy(alpha = 0.2f))) {
                Box(Modifier.fillMaxWidth(fraction).fillMaxHeight().background(shown))
            }
        }
        Spacer(Modifier.width(10.dp))
        Text(
            "${formatNumber(price)} $",
            style = MaterialTheme.typography.labelLarge,
            color = if (affordable) NeonGold else TextDim,
            textAlign = TextAlign.End,
            maxLines = 1
        )
    }
}
