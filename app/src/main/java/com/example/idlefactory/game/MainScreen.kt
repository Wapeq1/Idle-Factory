package com.example.idlefactory.game

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.idlefactory.ui.CutShape
import com.example.idlefactory.ui.GlowText
import com.example.idlefactory.ui.NeonButton
import com.example.idlefactory.ui.neon
import com.example.idlefactory.ui.theme.NeonCyan
import com.example.idlefactory.ui.theme.NeonRed
import com.example.idlefactory.ui.theme.TextDim

private enum class Phase { LOADING, ERROR, USERNAME, TREE, GAME }

@Composable
fun MainScreen(vm: GameViewModel, onLogout: () -> Unit) {
    val status by vm.status.collectAsState()
    val s by vm.state.collectAsState()
    var tab by rememberSaveable { mutableIntStateOf(0) }

    LaunchedEffect(Unit) { vm.start() }

    val phase = when {
        status == LoadStatus.LOADING -> Phase.LOADING
        status == LoadStatus.ERROR -> Phase.ERROR
        s.username.isBlank() -> Phase.USERNAME
        s.ascending -> Phase.TREE
        else -> Phase.GAME
    }

    // Moving between phases (for example a rebirth) fades instead of cutting.
    Crossfade(targetState = phase, animationSpec = tween(350), label = "phase") { current ->
        when (current) {
            Phase.LOADING -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = NeonCyan)
                    Spacer(Modifier.height(16.dp))
                    GlowText("BOOTING FACTORY…", NeonCyan)
                }
            }
            Phase.ERROR -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    GlowText("CONNECTION LOST", NeonRed, style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(4.dp))
                    Text("Could not load your game", color = TextDim)
                    Spacer(Modifier.height(16.dp))
                    NeonButton("RETRY", onClick = { vm.start() })
                    Spacer(Modifier.height(8.dp))
                    NeonButton("LOG OUT", onClick = onLogout, color = NeonRed, compact = true)
                }
            }
            Phase.USERNAME -> UsernameScreen(onConfirm = vm::setUsername)
            Phase.TREE -> SkillTreeScreen(vm)
            Phase.GAME -> Column(Modifier.fillMaxSize()) {
                TopBar(s.username, onLogout)
                Box(Modifier.weight(1f)) {
                    when (tab) {
                        0 -> GameScreen(vm)
                        1 -> LeaderboardScreen(vm)
                        else -> RebirthScreen(vm)
                    }
                }
                CyberNavBar(tab) { tab = it }
            }
        }
    }
}

@Composable
private fun TopBar(username: String, onLogout: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GlowText("🤖 $username", NeonCyan, Modifier.weight(1f), MaterialTheme.typography.titleMedium, maxLines = 1)
        NeonButton("LOG OUT", onClick = onLogout, color = NeonRed, compact = true)
    }
}

@Composable
private fun CyberNavBar(selected: Int, onSelect: (Int) -> Unit) {
    val tabs = listOf("🏭" to "FACTORY", "🏆" to "RANKING", "♻️" to "REBIRTH")
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp)
            .neon(NeonCyan.copy(alpha = 0.6f), glow = { 0.3f }).clip(CutShape)
    ) {
        tabs.forEachIndexed { index, tab ->
            val active = selected == index
            Column(
                Modifier.weight(1f).clickable { onSelect(index) }.padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(tab.first, fontSize = 22.sp, modifier = Modifier.alpha(if (active) 1f else 0.5f))
                GlowText(
                    tab.second,
                    if (active) NeonCyan else TextDim,
                    style = MaterialTheme.typography.labelSmall,
                    textAlign = TextAlign.Center,
                    glow = active
                )
                Box(
                    Modifier.padding(top = 4.dp).width(if (active) 28.dp else 0.dp)
                        .height(2.dp).background(NeonCyan)
                )
            }
        }
    }
}
