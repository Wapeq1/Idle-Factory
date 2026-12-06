package com.example.idlefactory.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.idlefactory.game.Branch
import com.example.idlefactory.game.Item
import com.example.idlefactory.ui.theme.Abyss
import com.example.idlefactory.ui.theme.NeonCyan
import com.example.idlefactory.ui.theme.NeonGold
import com.example.idlefactory.ui.theme.NeonGreen
import com.example.idlefactory.ui.theme.NeonMagenta
import com.example.idlefactory.ui.theme.NeonOrange
import com.example.idlefactory.ui.theme.NeonPurple
import com.example.idlefactory.ui.theme.NeonRed
import com.example.idlefactory.ui.theme.Panel
import com.example.idlefactory.ui.theme.TextDim

val CutShape = CutCornerShape(topStart = 14.dp, bottomEnd = 14.dp)
val SmallCutShape = CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp)

/** A 0..1 value going back and forth. Read `.value` only while drawing to avoid recompositions. */
@Composable
fun rememberPulse(periodMs: Int = 1600): State<Float> {
    val transition = rememberInfiniteTransition(label = "pulse")
    return transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(periodMs, easing = LinearEasing), RepeatMode.Reverse),
        label = "pulseValue"
    )
}

/** Dark panel with a glowing neon outline. */
fun Modifier.neon(
    color: Color,
    shape: Shape = CutShape,
    fill: Color = Panel.copy(alpha = 0.85f),
    glow: () -> Float = { 0.4f },
    width: Dp = 1.5.dp
): Modifier = this.drawBehind {
    val outline = shape.createOutline(size, layoutDirection, this)
    drawOutline(outline, fill)
    drawOutline(outline, color.copy(alpha = 0.08f + 0.22f * glow()), style = Stroke(width.toPx() * 5f))
    drawOutline(outline, color, style = Stroke(width.toPx()))
}

@Composable
fun GlowText(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.titleMedium,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    glow: Boolean = true
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        style = if (glow) style.copy(shadow = Shadow(color.copy(alpha = 0.75f), Offset.Zero, 14f)) else style,
        textAlign = textAlign,
        maxLines = maxLines
    )
}

@Composable
fun NeonButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = NeonCyan,
    enabled: Boolean = true,
    compact: Boolean = false
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.95f else 1f, label = "buttonScale")
    val pulse = rememberPulse()
    val c = if (enabled) color else TextDim
    Box(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .neon(
                color = c,
                shape = SmallCutShape,
                fill = c.copy(alpha = if (enabled) 0.14f else 0.05f),
                glow = { if (enabled) pulse.value else 0f }
            )
            .clip(SmallCutShape)
            .clickable(interactionSource = source, indication = null, enabled = enabled, onClick = onClick)
            .padding(horizontal = if (compact) 12.dp else 18.dp, vertical = if (compact) 6.dp else 12.dp),
        contentAlignment = Alignment.Center
    ) {
        GlowText(
            text = text,
            color = c,
            style = if (compact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            glow = enabled
        )
    }
}

/** Animated grid, glow and scanlines behind the whole game. */
@Composable
fun CyberBackground(accent: Color, modifier: Modifier = Modifier) {
    val tint = animateColorAsState(accent, tween(700), label = "backgroundTint")
    val transition = rememberInfiniteTransition(label = "background")
    val scroll = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(5000, easing = LinearEasing)),
        label = "gridScroll"
    )
    Box(modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(Abyss)
            val c = tint.value
            drawRect(
                Brush.verticalGradient(
                    listOf(Color.Transparent, c.copy(alpha = 0.16f)),
                    startY = size.height * 0.45f,
                    endY = size.height
                )
            )
            val cell = 44.dp.toPx()
            var x = 0f
            while (x < size.width) {
                drawLine(c.copy(alpha = 0.07f), Offset(x, 0f), Offset(x, size.height), 1f)
                x += cell
            }
            var y = scroll.value * cell - cell
            while (y < size.height) {
                val a = 0.04f + 0.10f * (y / size.height).coerceIn(0f, 1f)
                drawLine(c.copy(alpha = a), Offset(0f, y), Offset(size.width, y), 1f)
                y += cell
            }
        }
        // Static layer: scanlines and vignette, drawn only once.
        Canvas(Modifier.fillMaxSize()) {
            var y = 0f
            val step = 4.dp.toPx()
            while (y < size.height) {
                drawLine(Color.Black.copy(alpha = 0.16f), Offset(0f, y), Offset(size.width, y), 1f)
                y += step
            }
            drawRect(
                Brush.radialGradient(
                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f)),
                    center = center,
                    radius = maxOf(size.width, size.height) * 0.75f
                )
            )
        }
    }
}

fun Item.icon(): String = when (this) {
    Item.MACHINE -> "⚙️"
    Item.ROBOT -> "🤖"
    Item.ASSEMBLY_LINE -> "🏭"
    Item.POWER_PLANT -> "⚡"
    Item.MEGA_FACTORY -> "🏗️"
    Item.AI_FOUNDRY -> "🧠"
    Item.ORBITAL_STATION -> "🛰️"
    Item.QUANTUM_FORGE -> "🌀"
    Item.BETTER_TOOLS -> "🔧"
    Item.TURBO -> "🚀"
    Item.POWER_GLOVES -> "🧤"
    Item.OVERCLOCK -> "🔥"
}

fun Branch.icon(): String = when (this) {
    Branch.CAPITAL -> "💰"
    Branch.DISCOUNT -> "🏷️"
    Branch.CLICK -> "👆"
    Branch.OFFLINE -> "🌙"
    Branch.LUCK -> "🍀"
    Branch.SILLY -> "🤪"
    Branch.RISK -> "☠️"
}

fun Branch.color(): Color = when (this) {
    Branch.CAPITAL -> NeonGreen
    Branch.DISCOUNT -> NeonCyan
    Branch.CLICK -> NeonMagenta
    Branch.OFFLINE -> NeonPurple
    Branch.LUCK -> NeonGold
    Branch.SILLY -> NeonOrange
    Branch.RISK -> NeonRed
}
