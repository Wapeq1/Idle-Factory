package com.example.idlefactory.game

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.idlefactory.ui.CutShape
import com.example.idlefactory.ui.GlowText
import com.example.idlefactory.ui.NeonButton
import com.example.idlefactory.ui.color
import com.example.idlefactory.ui.icon
import com.example.idlefactory.ui.neon
import com.example.idlefactory.ui.rememberPulse
import com.example.idlefactory.ui.theme.NeonCyan
import com.example.idlefactory.ui.theme.NeonGold
import com.example.idlefactory.ui.theme.NeonGreen
import com.example.idlefactory.ui.theme.Panel
import com.example.idlefactory.ui.theme.TextDim
import com.example.idlefactory.ui.theme.TextMain

@Composable
fun SkillTreeScreen(vm: GameViewModel) {
    val s by vm.state.collectAsState()
    var expanded by remember { mutableStateOf<Skill?>(null) }
    val pulse = rememberPulse()

    Column(Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
        Spacer(Modifier.height(8.dp))
        GlowText("🌳 SKILL TREE", NeonGreen, Modifier.fillMaxWidth(),
            MaterialTheme.typography.headlineSmall, TextAlign.Center)
        Row(
            Modifier.fillMaxWidth().padding(vertical = 8.dp)
                .neon(NeonGold).clip(CutShape).padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("BLUEPRINTS", style = MaterialTheme.typography.labelMedium, color = TextDim)
            GlowText("${formatNumber(s.availableBlueprints)} BP", NeonGold,
                style = MaterialTheme.typography.titleMedium)
        }
        Text("Tap a skill for details", style = MaterialTheme.typography.labelSmall, color = TextDim)
        Spacer(Modifier.height(4.dp))

        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) {
            Branch.entries.forEachIndexed { index, branch ->
                val lastBranch = index == Branch.entries.lastIndex
                val skills = Skill.entries.filter { it.branch == branch }
                BranchHeader(branch, skills, s, lastBranch)
                skills.forEachIndexed { i, skill ->
                    SkillRow(
                        skill = skill,
                        s = s,
                        expanded = expanded == skill,
                        isLast = i == skills.lastIndex,
                        trunk = !lastBranch,
                        pulse = pulse,
                        onToggle = { expanded = if (expanded == skill) null else skill },
                        onUnlock = { vm.unlock(skill) }
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        NeonButton(
            "START NEW RUN ▶",
            onClick = { vm.startRun() },
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            color = NeonGold
        )
    }
}

/** Left column of every row: the trunk, the stub to the branch and the branch line. */
@Composable
private fun Rail(
    trunk: Boolean,
    trunkEndsAtNode: Boolean,
    stub: Boolean,
    lineTop: Boolean,
    lineBottom: Boolean,
    topColor: Color,
    bottomColor: Color,
    nodeColor: Color,
    nodeFilled: Boolean
) {
    Canvas(Modifier.width(40.dp).fillMaxHeight()) {
        val trunkX = 8.dp.toPx()
        val chainX = 26.dp.toPx()
        val cy = 28.dp.toPx()
        val w = 2.dp.toPx()
        val dim = TextDim.copy(alpha = 0.45f)
        if (trunk) {
            drawLine(dim, Offset(trunkX, 0f), Offset(trunkX, if (trunkEndsAtNode) cy else size.height), w)
        }
        if (stub) drawLine(dim, Offset(trunkX, cy), Offset(chainX, cy), w)
        if (lineTop) drawLine(topColor, Offset(chainX, 0f), Offset(chainX, cy), w)
        if (lineBottom) drawLine(bottomColor, Offset(chainX, cy), Offset(chainX, size.height), w)
        drawCircle(nodeColor.copy(alpha = 0.25f), 10.dp.toPx(), Offset(chainX, cy))
        drawCircle(
            nodeColor, 6.dp.toPx(), Offset(chainX, cy),
            style = if (nodeFilled) Fill else Stroke(2.dp.toPx())
        )
    }
}

@Composable
private fun BranchHeader(branch: Branch, skills: List<Skill>, s: GameState, lastBranch: Boolean) {
    val color = branch.color()
    val owned = skills.count { it in s.skills }
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        Rail(
            trunk = true, trunkEndsAtNode = lastBranch, stub = true,
            lineTop = false, lineBottom = true,
            topColor = color, bottomColor = if (owned > 0) color else TextDim.copy(alpha = 0.45f),
            nodeColor = color, nodeFilled = owned > 0
        )
        Row(
            Modifier.weight(1f).padding(top = 8.dp, bottom = 4.dp)
                .neon(color, fill = color.copy(alpha = 0.10f)).clip(CutShape).padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(branch.icon(), style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.width(8.dp))
            GlowText(branch.title.uppercase(), color, Modifier.weight(1f))
            Text("$owned/${skills.size}", style = MaterialTheme.typography.labelLarge, color = color)
        }
    }
}

@Composable
private fun SkillRow(
    skill: Skill,
    s: GameState,
    expanded: Boolean,
    isLast: Boolean,
    trunk: Boolean,
    pulse: State<Float>,
    onToggle: () -> Unit,
    onUnlock: () -> Unit
) {
    val color = skill.branch.color()
    val unlocked = skill in s.skills
    val canBuy = s.canUnlock(skill)
    val parent = skill.parent
    val pathOpen = parent == null || parent in s.skills
    val dim = TextDim.copy(alpha = 0.45f)

    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        Rail(
            trunk = trunk, trunkEndsAtNode = false, stub = false,
            lineTop = true, lineBottom = !isLast,
            topColor = if (pathOpen) color else dim,
            bottomColor = if (unlocked) color else dim,
            nodeColor = if (unlocked || canBuy) color else TextDim,
            nodeFilled = unlocked
        )
        Column(
            Modifier.weight(1f).padding(vertical = 4.dp)
                .neon(
                    color = if (unlocked || canBuy) color else TextDim.copy(alpha = 0.5f),
                    fill = if (unlocked) color.copy(alpha = 0.14f) else Panel.copy(alpha = 0.85f),
                    glow = { if (canBuy) pulse.value else if (unlocked) 0.4f else 0f }
                )
                .clip(CutShape)
                .clickable(onClick = onToggle)
                .animateContentSize()
                .padding(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    skill.shortEffect,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (unlocked || canBuy) color else TextDim,
                    maxLines = 1,
                    modifier = Modifier.width(72.dp)
                )
                Text(
                    skill.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (pathOpen) TextMain else TextDim,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    if (unlocked) "✓" else "${skill.cost} BP",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (unlocked) NeonGreen else if (canBuy) NeonGold else TextDim
                )
            }
            if (expanded) {
                Spacer(Modifier.height(6.dp))
                Text(skill.description, style = MaterialTheme.typography.bodySmall, color = TextMain)
                Spacer(Modifier.height(6.dp))
                when {
                    unlocked -> Text("UNLOCKED", style = MaterialTheme.typography.labelMedium, color = NeonGreen)
                    !pathOpen -> Text(
                        "LOCKED · requires ${parent?.title}",
                        style = MaterialTheme.typography.labelMedium, color = TextDim
                    )
                    canBuy -> NeonButton(
                        "UNLOCK · ${skill.cost} BP", onUnlock,
                        Modifier.fillMaxWidth(), color, compact = true
                    )
                    else -> Text(
                        "NOT ENOUGH BLUEPRINTS",
                        style = MaterialTheme.typography.labelMedium, color = TextDim
                    )
                }
            }
        }
    }
}
