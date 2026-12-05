package com.example.idlefactory.game

import java.util.Locale

private val SUFFIXES = listOf("", "K", "M", "B", "T", "Qa", "Qi")

fun formatNumber(value: Double): String {
    var v = value
    var i = 0
    while (v >= 1000 && i < SUFFIXES.lastIndex) {
        v /= 1000
        i++
    }
    val pattern = if (v == Math.floor(v)) "%.0f" else if (i == 0) "%.1f" else "%.2f"
    return String.format(Locale.US, pattern, v) + SUFFIXES[i]
}

fun formatNumber(value: Long): String = formatNumber(value.toDouble())
