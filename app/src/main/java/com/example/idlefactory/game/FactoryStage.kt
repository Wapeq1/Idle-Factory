package com.example.idlefactory.game

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.idlefactory.ui.CutShape
import com.example.idlefactory.ui.GlowText
import com.example.idlefactory.ui.ParticleSystem
import com.example.idlefactory.ui.neon
import com.example.idlefactory.ui.rememberPulse
import com.example.idlefactory.ui.theme.Abyss
import com.example.idlefactory.ui.theme.NeonCyan
import com.example.idlefactory.ui.theme.NeonGold
import com.example.idlefactory.ui.theme.NeonGreen
import com.example.idlefactory.ui.theme.NeonMagenta
import com.example.idlefactory.ui.theme.NeonPurple
import com.example.idlefactory.ui.theme.Panel
import com.example.idlefactory.ui.theme.PanelLight
import com.example.idlefactory.ui.theme.TextDim
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/** Everything is designed for a 250dp stage and scaled from there. */
private fun stageScale(w: Float, h: Float, dens: Float): Float =
    (min(w, h) / (250f * dens)).coerceIn(0.6f, 1.4f)

/** 0..1, how impressive the factory looks. About 1 at 10^40 $/s. */
private fun levelOf(perSecond: Double): Float =
    (log10(max(perSecond, 1.0) + 9.0) / 40.0).coerceIn(0.0, 1.0).toFloat()

private fun gearPath(r: Float, teeth: Int = 10): Path {
    val path = Path()
    val inner = r * 0.78f
    val step = (2.0 * PI / teeth).toFloat()
    for (i in 0 until teeth) {
        val a = i * step
        val points = listOf(
            (a - step * 0.30f) to inner,
            (a - step * 0.17f) to r,
            (a + step * 0.17f) to r,
            (a + step * 0.30f) to inner
        )
        points.forEachIndexed { j, point ->
            val x = cos(point.first) * point.second
            val y = sin(point.first) * point.second
            if (i == 0 && j == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
    }
    path.close()
    return path
}

@Composable
fun FactoryStage(vm: GameViewModel, modifier: Modifier = Modifier) {
    val s by vm.state.collectAsState()
    val bonus by vm.bonus.collectAsState()
    val frenzy = bonus.frenzySeconds > 0
    val accent by animateColorAsState(if (frenzy) NeonGold else NeonCyan, tween(400), label = "stageAccent")
    val pulse = rememberPulse(1400)
    val dens = LocalDensity.current.density
    val measurer = rememberTextMeasurer()
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val ps = remember { ParticleSystem() }
    ps.density = dens
    val squish = remember { Animatable(1f) }
    var box by remember { mutableStateOf(IntSize.Zero) }
    var gearPos by remember { mutableStateOf(Offset(0.5f, 0.3f)) }
    val liveState = rememberUpdatedState(s)
    val liveBonus = rememberUpdatedState(bonus)
    val gearR = 24f * dens * stageScale(box.width.toFloat(), box.height.toFloat(), dens)
    val gear = remember(gearR) { gearPath(gearR) }

    fun floatText(x: Float, y: Float, text: String, color: Color, sizeSp: Float, life: Float = 1.1f) {
        val layout = measurer.measure(
            text = text,
            style = TextStyle(
                color = color,
                fontSize = sizeSp.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                shadow = Shadow(color.copy(alpha = 0.7f), Offset.Zero, 10f)
            )
        )
        ps.text(x, y, layout, color, life)
    }

    // Frame loop: moves the particles and emits the ambient effects.
    LaunchedEffect(Unit) {
        var last = withFrameNanos { it }
        var sinceIncome = 0f
        while (true) {
            val now = withFrameNanos { it }
            val dt = ((now - last) / 1_000_000_000f).coerceAtMost(0.05f)
            last = now
            val st = liveState.value
            val b = liveBonus.value
            val fr = b.frenzySeconds > 0
            val level = levelOf(st.perSecond)
            if (ps.width > 0f) {
                val k = stageScale(ps.width, ps.height, dens)
                ps.ambient(dt, level, if (fr) NeonGold else NeonCyan)
                if (fr) {
                    ps.frenzy(
                        dt, ps.width / 2f, ps.height / 2f + 8f * dens * k, 84f * dens * k,
                        listOf(NeonGold, NeonMagenta, Color.White)
                    )
                }
                if (b.gearSeconds > 0 && Random.nextFloat() < 0.5f) {
                    ps.burst(
                        gearPos.x * ps.width, gearPos.y * ps.height, 1,
                        listOf(NeonGold, Color.White), 45f, 1.6f, 0.7f
                    )
                }
                sinceIncome += dt
                if (sinceIncome >= 1f) {
                    sinceIncome = 0f
                    if (st.perSecond >= 1.0) {
                        val m = if (fr) vm.frenzyMultiplier(st) else 1
                        floatText(
                            ps.width / 2f + Random.nextFloat() * 80f * dens - 40f * dens,
                            ps.height / 2f - 70f * dens * k,
                            "+${formatNumber(floor(st.perSecond * m))}/s", NeonGreen, 12f, 1.3f
                        )
                    }
                }
            }
            ps.update(dt)
        }
    }

    // A Golden Gear just appeared: pick a new spot.
    val gearVisible = bonus.gearSeconds > 0
    LaunchedEffect(gearVisible) {
        if (gearVisible) {
            gearPos = Offset(Random.nextFloat() * 0.7f + 0.15f, Random.nextFloat() * 0.5f + 0.2f)
            if (ps.width > 0f) {
                ps.ring(gearPos.x * ps.width, gearPos.y * ps.height, NeonGold, 90f, 0.9f)
            }
        }
    }

    // Big effects for the events announced by the game.
    LaunchedEffect(bonus.messageId) {
        if (bonus.messageId == 0L || bonus.messageSeconds <= 0L || ps.width <= 0f) return@LaunchedEffect
        val cx = ps.width / 2f
        val cy = ps.height / 2f
        val msg = bonus.message
        when {
            msg.startsWith("Frenzy") -> {
                ps.ring(cx, cy, NeonGold, 170f, 1.0f)
                ps.ring(cx, cy, NeonMagenta, 130f, 0.8f)
                ps.burst(cx, cy, 60, listOf(NeonGold, NeonMagenta, Color.White), 260f, 3f, 1.1f)
            }
            msg.startsWith("Lucky") || msg.startsWith("JACKPOT") -> {
                ps.ring(cx, cy, NeonGold, 150f, 0.9f)
                ps.burst(cx, cy, 70, listOf(NeonGold, Color.White), 300f, 3.2f, 1.4f, 520f)
            }
            msg.contains("shattered") -> ps.shards(cx, cy, 36, NeonPurple)
        }
    }

    val onTap = rememberUpdatedState({ pos: Offset ->
        val b = liveBonus.value
        val k = stageScale(ps.width, ps.height, dens)
        val gp = Offset(gearPos.x * ps.width, gearPos.y * ps.height)
        if (b.gearSeconds > 0 && (pos - gp).getDistance() < 48f * dens * k) {
            vm.tapGear()
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            ps.burst(gp.x, gp.y, 40, listOf(NeonGold, Color.White, NeonMagenta), 230f, 3f, 1.0f, 320f)
            ps.ring(gp.x, gp.y, NeonGold, 120f, 0.7f)
        } else {
            val earned = vm.produce()
            val fr = b.frenzySeconds > 0
            ps.burst(
                pos.x, pos.y, if (fr) 16 else 9,
                if (fr) listOf(NeonGold, Color.White) else listOf(NeonCyan, Color.White, NeonMagenta),
                170f, 2.6f, 0.6f
            )
            floatText(pos.x, pos.y - 24f * dens, "+${formatNumber(floor(earned))}", if (fr) NeonGold else Color.White, 16f)
            scope.launch {
                squish.snapTo(0.92f)
                squish.animateTo(1f, spring(dampingRatio = 0.35f, stiffness = 450f))
            }
        }
    })

    Box(
        modifier
            .onSizeChanged {
                box = it
                ps.width = it.width.toFloat()
                ps.height = it.height.toFloat()
            }
            .neon(accent, glow = { pulse.value })
            .clip(CutShape)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        event.changes.forEach { change ->
                            if (change.pressed && !change.previousPressed) {
                                onTap.value(change.position)
                                change.consume()
                            }
                        }
                    }
                }
            }
    ) {
        Canvas(Modifier.fillMaxSize()) {
            ps.tick // read to redraw at every frame
            val k = stageScale(size.width, size.height, density)
            val d = density * k
            val cx = size.width / 2f
            val cy = size.height / 2f + 8f * d
            val t = ps.time
            val col = accent
            val level = levelOf(s.perSecond)
            val fr = bonus.frenzySeconds > 0
            val beat = 0.5f + 0.5f * sin(t * (2f + 4f * level))

            if (fr) {
                drawRect(
                    Brush.verticalGradient(
                        listOf(NeonGold.copy(alpha = 0.10f + 0.08f * sin(t * 6f)), Color.Transparent)
                    )
                )
            }
            // Glow behind the robot
            drawCircle(
                Brush.radialGradient(
                    listOf(col.copy(alpha = 0.22f + 0.14f * beat), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = 135f * d
                ),
                radius = 135f * d,
                center = Offset(cx, cy)
            )
            // Rotating rings: faster and more numerous with the production
            val ringCount = 2 + (level * 2.99f).toInt()
            for (i in 0 until ringCount) {
                val r = (78f + i * 11f) * d
                val dir = if (i % 2 == 0) 1f else -1f
                val base = t * (18f + 140f * level) * (0.6f + i * 0.35f) * dir + i * 47f
                for (seg in 0 until 3) {
                    drawArc(
                        color = col.copy(alpha = 0.8f - i * 0.12f),
                        startAngle = base + seg * 120f,
                        sweepAngle = 62f - i * 6f,
                        useCenter = false,
                        topLeft = Offset(cx - r, cy - r),
                        size = Size(r * 2f, r * 2f),
                        style = Stroke(width = (2.6f - i * 0.4f) * d, cap = StrokeCap.Round)
                    )
                }
            }

            // Robot head, squished when clicked
            val sq = squish.value
            val hw = 112f * d * (1f + (1f - sq) * 0.8f)
            val hh = 92f * d * sq
            val left = cx - hw / 2f
            val top = cy - hh / 2f
            // Antenna
            val ballY = top - 26f * d
            drawLine(col, Offset(cx, top), Offset(cx, ballY), 3f * d)
            val blink = 0.5f + 0.5f * sin(t * 4f)
            drawCircle(col.copy(alpha = 0.35f * blink), 11f * d, Offset(cx, ballY))
            drawCircle(col, 5f * d, Offset(cx, ballY))
            // Ears
            drawRoundRect(col.copy(alpha = 0.8f), Offset(left - 9f * d, cy - 12f * d), Size(9f * d, 30f * d), CornerRadius(3f * d))
            drawRoundRect(col.copy(alpha = 0.8f), Offset(left + hw, cy - 12f * d), Size(9f * d, 30f * d), CornerRadius(3f * d))
            // Head
            drawRoundRect(
                Brush.verticalGradient(listOf(PanelLight, Panel), startY = top, endY = top + hh),
                Offset(left, top), Size(hw, hh), CornerRadius(18f * d)
            )
            drawRoundRect(col, Offset(left, top), Size(hw, hh), CornerRadius(18f * d), style = Stroke(2.6f * d))
            // Eyes
            val blinking = (t % 4.2f) < 0.14f
            val eyeW = 24f * d
            val eyeH = (if (blinking) 3f else 20f) * d
            val eyeY = cy - 10f * d
            for (side in listOf(-1f, 1f)) {
                val ex = cx + side * 27f * d
                drawCircle(
                    Brush.radialGradient(
                        listOf(col.copy(alpha = 0.55f), Color.Transparent),
                        center = Offset(ex, eyeY),
                        radius = 26f * d
                    ),
                    radius = 26f * d,
                    center = Offset(ex, eyeY)
                )
                drawRoundRect(col, Offset(ex - eyeW / 2f, eyeY - eyeH / 2f), Size(eyeW, eyeH), CornerRadius(6f * d))
            }
            // Mouth: an equalizer that moves faster with the production
            for (i in 0 until 5) {
                val barH = (4f + (3f + 10f * level) * (0.5f + 0.5f * sin(t * (6f + 10f * level) + i * 1.3f))) * d
                drawRoundRect(
                    col.copy(alpha = 0.9f),
                    Offset(cx - 25f * d + i * 11f * d, cy + 26f * d - barH / 2f),
                    Size(6f * d, barH),
                    CornerRadius(2f * d)
                )
            }

            // Glass Veil
            if (s.veilActive) {
                val hex = Path()
                for (i in 0 until 6) {
                    val a = (i * 60f + t * 12f) * (PI.toFloat() / 180f)
                    val x = cx + cos(a) * 100f * d
                    val y = cy + sin(a) * 100f * d
                    if (i == 0) hex.moveTo(x, y) else hex.lineTo(x, y)
                }
                hex.close()
                drawPath(hex, NeonPurple.copy(alpha = 0.10f + 0.06f * sin(t * 3f)))
                drawPath(hex, NeonPurple.copy(alpha = 0.85f), style = Stroke(2.5f * d))
            }

            ps.draw(this)

            // Golden Gear
            if (bonus.gearSeconds > 0) {
                val gx = gearPos.x * size.width
                val gy = gearPos.y * size.height
                val alpha = if (bonus.gearSeconds <= 3L) 0.55f + 0.45f * sin(t * 16f) else 1f
                val halo = gearR * (2.6f + 0.25f * sin(t * 5f))
                drawCircle(
                    Brush.radialGradient(
                        listOf(NeonGold.copy(alpha = 0.55f * alpha), Color.Transparent),
                        center = Offset(gx, gy),
                        radius = halo
                    ),
                    radius = halo,
                    center = Offset(gx, gy)
                )
                translate(gx, gy) {
                    rotate(t * 70f, Offset.Zero) {
                        drawPath(gear, NeonGold, alpha = alpha)
                        drawPath(gear, Color.White, alpha = alpha, style = Stroke(1.5f * d))
                        drawCircle(Abyss, gearR * 0.34f, Offset.Zero)
                        drawCircle(NeonGold, gearR * 0.34f, Offset.Zero, style = Stroke(2f * d))
                    }
                }
            }
        }

        if (frenzy) {
            GlowText(
                "🔥 FRENZY ×${vm.frenzyMultiplier(s)} · ${bonus.frenzySeconds}s",
                NeonGold,
                Modifier.align(Alignment.TopCenter).padding(top = 8.dp),
                MaterialTheme.typography.labelLarge
            )
        }
        if (s.veilActive) {
            GlowText(
                "🔮 VEIL ×3",
                NeonPurple,
                Modifier.align(Alignment.TopEnd).padding(8.dp),
                MaterialTheme.typography.labelMedium
            )
        }
        val toast = bonus.messageSeconds > 0
        GlowText(
            if (toast) bonus.message else "▼ TAP THE CORE TO PRODUCE",
            if (toast) NeonGold else TextDim,
            Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp),
            MaterialTheme.typography.labelMedium,
            glow = toast
        )
    }
}
