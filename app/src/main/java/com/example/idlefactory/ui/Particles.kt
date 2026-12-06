package com.example.idlefactory.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

enum class Kind { SPARK, TEXT, SHARD, RING }

class Particle(
    val kind: Kind,
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var life: Float,
    val maxLife: Float,
    val size: Float,
    val color: Color,
    val gravity: Float = 0f,
    val layout: TextLayoutResult? = null,
    var rot: Float = 0f,
    val spin: Float = 0f
)

/** Small particle engine. Everything is expressed in dp, converted with [density]. */
class ParticleSystem {
    val items = ArrayList<Particle>()
    var tick by mutableLongStateOf(0L)
    var time = 0f
    var width = 0f
    var height = 0f
    var density = 1f
    private var ambientAcc = 0f
    private var frenzyAcc = 0f

    private fun rnd(a: Float, b: Float) = a + Random.nextFloat() * (b - a)

    private fun add(p: Particle) {
        if (items.size >= 450) items.removeAt(0)
        items.add(p)
    }

    fun burst(
        x: Float, y: Float, count: Int, colors: List<Color>,
        speedDp: Float, sizeDp: Float, life: Float, gravityDp: Float = 0f
    ) {
        repeat(count) {
            val a = rnd(0f, 6.2831855f)
            val v = rnd(0.25f, 1f) * speedDp * density
            val l = life * rnd(0.6f, 1f)
            add(
                Particle(
                    Kind.SPARK, x, y, cos(a) * v, sin(a) * v, l, l,
                    sizeDp * density * rnd(0.7f, 1.3f), colors.random(), gravityDp * density
                )
            )
        }
    }

    fun ring(x: Float, y: Float, color: Color, maxRadiusDp: Float, life: Float) {
        add(Particle(Kind.RING, x, y, 0f, 0f, life, life, maxRadiusDp * density, color))
    }

    fun shards(x: Float, y: Float, count: Int, color: Color) {
        repeat(count) {
            val a = rnd(0f, 6.2831855f)
            val v = rnd(60f, 260f) * density
            val l = rnd(0.8f, 1.4f)
            add(
                Particle(
                    Kind.SHARD, x, y, cos(a) * v, sin(a) * v - 80f * density, l, l,
                    rnd(5f, 11f) * density, color, 700f * density, null,
                    rnd(0f, 360f), rnd(-720f, 720f)
                )
            )
        }
    }

    fun text(x: Float, y: Float, layout: TextLayoutResult, color: Color, life: Float) {
        add(
            Particle(
                Kind.TEXT, x, y, rnd(-12f, 12f) * density, -70f * density,
                life, life, 0f, color, 0f, layout
            )
        )
    }

    /** Small data bits rising from the bottom; busier when the factory is stronger. */
    fun ambient(dt: Float, level: Float, color: Color) {
        ambientAcc += dt * (5f + 30f * level)
        while (ambientAcc >= 1f) {
            ambientAcc -= 1f
            val l = rnd(2f, 4f)
            add(
                Particle(
                    Kind.SPARK, rnd(0f, width), height + 4f,
                    rnd(-8f, 8f) * density, -rnd(25f, 60f) * density * (1f + level),
                    l, l, rnd(1f, 2.4f) * density, color.copy(alpha = 0.55f)
                )
            )
        }
    }

    /** Sparks flying out of a circle around the core during a frenzy. */
    fun frenzy(dt: Float, cx: Float, cy: Float, radius: Float, colors: List<Color>) {
        frenzyAcc += dt * 45f
        while (frenzyAcc >= 1f) {
            frenzyAcc -= 1f
            val a = rnd(0f, 6.2831855f)
            val l = rnd(0.5f, 0.9f)
            add(
                Particle(
                    Kind.SPARK, cx + cos(a) * radius, cy + sin(a) * radius,
                    cos(a) * 45f * density, sin(a) * 45f * density - 30f * density,
                    l, l, 2f * density, colors.random()
                )
            )
        }
    }

    fun update(dt: Float) {
        time += dt
        var i = items.size - 1
        while (i >= 0) {
            val p = items[i]
            p.life -= dt
            if (p.life <= 0f) {
                items.removeAt(i)
            } else {
                p.x += p.vx * dt
                p.vy += p.gravity * dt
                p.y += p.vy * dt
                p.rot += p.spin * dt
            }
            i--
        }
        tick++
    }

    fun draw(scope: DrawScope) {
        with(scope) {
            for (p in items) {
                val a = (p.life / p.maxLife).coerceIn(0f, 1f)
                when (p.kind) {
                    Kind.SPARK -> {
                        val c = Offset(p.x, p.y)
                        drawCircle(p.color.copy(alpha = p.color.alpha * a * 0.30f), p.size * 2.4f, c)
                        drawCircle(p.color.copy(alpha = p.color.alpha * a), p.size, c)
                    }
                    Kind.SHARD -> rotate(p.rot, Offset(p.x, p.y)) {
                        drawRect(
                            p.color.copy(alpha = a),
                            Offset(p.x - p.size / 2f, p.y - p.size / 4f),
                            Size(p.size, p.size / 2f)
                        )
                    }
                    Kind.RING -> drawCircle(
                        p.color.copy(alpha = a * 0.8f),
                        p.size * (1f - a),
                        Offset(p.x, p.y),
                        style = Stroke(width = 3f * density * (a + 0.2f))
                    )
                    Kind.TEXT -> p.layout?.let { l ->
                        drawText(
                            l,
                            color = p.color,
                            topLeft = Offset(p.x - l.size.width / 2f, p.y),
                            alpha = (a * 2f).coerceIn(0f, 1f)
                        )
                    }
                }
            }
        }
    }
}
