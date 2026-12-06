package com.example.idlefactory.game

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.idlefactory.ui.CutShape
import com.example.idlefactory.ui.GlowText
import com.example.idlefactory.ui.NeonButton
import com.example.idlefactory.ui.neon
import com.example.idlefactory.ui.theme.NeonCyan
import com.example.idlefactory.ui.theme.NeonGold
import com.example.idlefactory.ui.theme.NeonGreen
import com.example.idlefactory.ui.theme.NeonOrange
import com.example.idlefactory.ui.theme.NeonRed
import com.example.idlefactory.ui.theme.TextDim
import com.example.idlefactory.ui.theme.TextMain
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlin.math.floor

private val MEDALS = listOf("🥇", "🥈", "🥉")
private val MEDAL_COLORS = listOf(NeonGold, Color(0xFFC0D4E8), NeonOrange)

@Composable
fun LeaderboardScreen(vm: GameViewModel) {
    val board by vm.leaderboard.collectAsState()
    val myUid = Firebase.auth.currentUser?.uid

    LaunchedEffect(Unit) { vm.refreshLeaderboard() }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(4.dp))
        GlowText("// HALL OF FAME", NeonGold, style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        if (board.loading) CircularProgressIndicator(color = NeonCyan)
        if (board.error) GlowText("Could not load the leaderboard", NeonRed)
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(board.scores) { index, entry ->
                val mine = entry.uid == myUid
                val color = when {
                    mine -> NeonGreen
                    index < 3 -> MEDAL_COLORS[index]
                    else -> NeonCyan
                }
                Row(
                    Modifier.fillMaxWidth().neon(color).clip(CutShape).padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (index < 3) MEDALS[index] else "${index + 1}.",
                        style = MaterialTheme.typography.titleMedium,
                        color = color,
                        modifier = Modifier.width(40.dp)
                    )
                    Text(
                        if (mine) "${entry.username} (you)" else entry.username,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (mine) NeonGreen else TextMain,
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        "${formatNumber(floor(entry.score))} $",
                        style = MaterialTheme.typography.labelLarge,
                        color = color,
                        maxLines = 1
                    )
                }
            }
        }
        NeonButton(
            "REFRESH",
            onClick = { vm.refreshLeaderboard() },
            modifier = Modifier.padding(vertical = 8.dp),
            compact = true
        )
    }
}
