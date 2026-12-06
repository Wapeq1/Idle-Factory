package com.example.idlefactory.game

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.idlefactory.ui.CutShape
import com.example.idlefactory.ui.GlowText
import com.example.idlefactory.ui.NeonButton
import com.example.idlefactory.ui.neon
import com.example.idlefactory.ui.rememberPulse
import com.example.idlefactory.ui.theme.NeonGold
import com.example.idlefactory.ui.theme.NeonMagenta
import com.example.idlefactory.ui.theme.TextDim
import kotlin.math.floor

@Composable
fun RebirthScreen(vm: GameViewModel) {
    val s by vm.state.collectAsState()
    var confirm by remember { mutableStateOf(false) }
    val ready = s.pendingBlueprints >= 1
    val color = if (ready) NeonGold else NeonMagenta
    val progress by animateFloatAsState(
        if (ready) 1f else s.blueprintProgress.toFloat(), tween(600), label = "rebirthProgress"
    )
    val pulse = rememberPulse(1200)
    val spin = rememberInfiniteTransition(label = "rebirthSpin").animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing)),
        label = "spin"
    )

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        GlowText("♻️ REBIRTH", color, style = MaterialTheme.typography.headlineMedium)
        Text(
            "Restart your factory to gain Blueprints. Each Blueprint permanently adds " +
                    "+$BLUEPRINT_BONUS_PERCENT% production. You can only buy skills right after a rebirth.",
            style = MaterialTheme.typography.bodySmall,
            color = TextDim,
            textAlign = TextAlign.Center
        )

        Box(Modifier.size(230.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val stroke = 14.dp.toPx()
                val arcSize = Size(size.width - stroke, size.height - stroke)
                val topLeft = Offset(stroke / 2f, stroke / 2f)
                drawCircle(
                    Brush.radialGradient(
                        listOf(color.copy(alpha = 0.10f + 0.20f * pulse.value), Color.Transparent),
                        center = center,
                        radius = size.minDimension / 2f
                    ),
                    radius = size.minDimension / 2f
                )
                drawArc(TextDim.copy(alpha = 0.2f), -90f, 360f, false, topLeft, arcSize, style = Stroke(stroke))
                drawArc(
                    color, -90f, 360f * progress, false, topLeft, arcSize,
                    style = Stroke(stroke, cap = StrokeCap.Round)
                )
                rotate(spin.value, center) {
                    drawCircle(
                        color.copy(alpha = 0.6f),
                        size.minDimension / 2f - stroke * 1.8f,
                        style = Stroke(
                            2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 16f))
                        )
                    )
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                GlowText(
                    "+${formatNumber(s.pendingBlueprints)}", color,
                    style = MaterialTheme.typography.displaySmall, maxLines = 1
                )
                Text("BLUEPRINTS", style = MaterialTheme.typography.labelMedium, color = TextDim)
            }
        }

        Column(
            Modifier.fillMaxWidth().neon(color).clip(CutShape).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            StatRow("Blueprints owned", formatNumber(s.blueprints))
            StatRow("Production bonus", "+${formatNumber(s.blueprints * BLUEPRINT_BONUS_PERCENT)}%")
            StatRow("Rebirths", "${s.rebirths}")
            StatRow("Next Blueprint at", "${formatNumber(s.nextBlueprintAt)} $")
            StatRow("Total earned", "${formatNumber(floor(s.totalEarned))} $")
        }

        NeonButton(
            if (ready) "REBIRTH · +${formatNumber(s.pendingBlueprints)} BP" else "NOT READY YET",
            onClick = { confirm = true },
            modifier = Modifier.fillMaxWidth(),
            color = color,
            enabled = ready
        )
        Spacer(Modifier.height(4.dp))
    }

    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { GlowText("REBIRTH NOW?", NeonGold) },
            text = {
                Text(
                    "You will lose your money, buildings and upgrades. You keep your " +
                            "Blueprints, skills and total earnings. The skill tree will open " +
                            "before your next run."
                )
            },
            confirmButton = {
                TextButton(onClick = { vm.rebirth(); confirm = false }) { Text("REBIRTH") }
            },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text("CANCEL") } }
        )
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextDim)
        Text(value, style = MaterialTheme.typography.labelLarge, maxLines = 1)
    }
}
