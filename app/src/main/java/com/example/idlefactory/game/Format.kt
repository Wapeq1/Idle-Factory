package com.example.idlefactory.game

import java.util.Locale
import kotlin.math.floor

// SUFFIXES[n] stands for 1000^n, up to DTg (10^99).
private val SUFFIXES: List<String> = buildList {
    addAll(listOf("", "K", "M", "B", "T", "Qa", "Qi", "Sx", "Sp", "Oc", "No"))
    val units = listOf("", "U", "D", "T", "Qa", "Qi", "Sx", "Sp", "O", "N")
    units.forEach { add(it + "Dc") }
    units.forEach { add(it + "Vg") }
    addAll(listOf("Tg", "UTg", "DTg"))
}

fun formatNumber(value: Double): String {
    // Scientific notation beyond the last suffix.
    if (value >= 1e102) return String.format(Locale.US, "%.2e", value)
    var v = value
    var i = 0
    while (v >= 1000 && i < SUFFIXES.lastIndex) {
        v /= 1000
        i++
    }
    val pattern = if (v == floor(v)) "%.0f" else if (i == 0) "%.1f" else "%.2f"
    return String.format(Locale.US, pattern, v) + SUFFIXES[i]
}

fun formatNumber(value: Long): String = formatNumber(value.toDouble())
