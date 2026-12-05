package com.example.idlefactory.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

private val BRANCH_WIDTH = 112.dp

@Composable
fun SkillTreeScreen(vm: GameViewModel) {
    val s by vm.state.collectAsState()
    var selected by remember { mutableStateOf<Skill?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("🌳 Skill Tree", style = MaterialTheme.typography.headlineMedium)
        Text("${formatNumber(s.availableBlueprints)} Blueprints to spend")
        Text("Swipe sideways to see every branch", style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(8.dp))
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .horizontalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("📘", style = MaterialTheme.typography.headlineMedium)
            Connector(true)
            // Horizontal bar linking the centers of the first and last branches.
            Box(
                Modifier.width(BRANCH_WIDTH * (Branch.entries.size - 1))
                    .height(2.dp)
                    .background(MaterialTheme.colorScheme.primary)
            )
            Row {
                Branch.entries.forEach { branch ->
                    Column(
                        Modifier.width(BRANCH_WIDTH),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Connector(true)
                        Text(branch.title, style = MaterialTheme.typography.labelLarge)
                        Skill.entries.filter { it.branch == branch }.forEach { skill ->
                            Connector(skill.parent == null || skill.parent in s.skills)
                            SkillNode(skill, s) { selected = skill }
                        }
                    }
                }
            }
        }
        Button(onClick = { vm.startRun() }, modifier = Modifier.fillMaxWidth()) {
            Text("Start new run ▶")
        }
    }

    selected?.let { skill ->
        val parent = skill.parent
        val status = when {
            skill in s.skills -> "Unlocked"
            parent != null && parent !in s.skills -> "Requires ${parent.title}"
            else -> "Cost: ${skill.cost} Blueprints"
        }
        AlertDialog(
            onDismissRequest = { selected = null },
            title = { Text(skill.title) },
            text = { Text("${skill.description}\n\n$status") },
            confirmButton = {
                TextButton(
                    onClick = { vm.unlock(skill); selected = null },
                    enabled = s.canUnlock(skill)
                ) { Text("Unlock") }
            },
            dismissButton = { TextButton(onClick = { selected = null }) { Text("Close") } }
        )
    }
}

@Composable
private fun Connector(active: Boolean) {
    val colors = MaterialTheme.colorScheme
    Box(
        Modifier.width(2.dp).height(16.dp)
            .background(if (active) colors.primary else colors.outlineVariant)
    )
}

@Composable
private fun SkillNode(skill: Skill, state: GameState, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val unlocked = skill in state.skills
    Card(
        modifier = Modifier.fillMaxWidth().height(104.dp).padding(horizontal = 4.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (unlocked) colors.primaryContainer else colors.surfaceVariant
        ),
        border = if (state.canUnlock(skill)) BorderStroke(2.dp, colors.primary) else null
    ) {
        Column(
            Modifier.fillMaxSize().padding(4.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(skill.shortEffect, style = MaterialTheme.typography.titleMedium, maxLines = 1)
            Text(skill.title, style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center, maxLines = 2)
            Text(if (unlocked) "✓" else "${skill.cost} BP",
                style = MaterialTheme.typography.labelSmall)
        }
    }
}
