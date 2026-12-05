package com.example.idlefactory.game

import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sqrt

private const val BLUEPRINT_UNIT = 100_000.0
const val BLUEPRINT_BONUS_PERCENT = 10

/** production is the amount per second for one building (0 for upgrades). */
enum class Item(
    val title: String,
    val effect: String,
    val baseCost: Long,
    val growth: Double,
    val production: Long = 0
) {
    MACHINE("Machine", "+1 $/s", 10, 1.15, 1),
    ROBOT("Robot", "+10 $/s", 200, 1.15, 10),
    ASSEMBLY_LINE("Assembly Line", "+60 $/s", 2_500, 1.15, 60),
    POWER_PLANT("Power Plant", "+400 $/s", 30_000, 1.15, 400),
    MEGA_FACTORY("Mega Factory", "+3K $/s", 400_000, 1.15, 3_000),
    AI_FOUNDRY("AI Foundry", "+25K $/s", 6_000_000, 1.15, 25_000),
    ORBITAL_STATION("Orbital Station", "+200K $/s", 100_000_000, 1.15, 200_000),
    QUANTUM_FORGE("Quantum Forge", "+1.8M $/s", 2_000_000_000, 1.15, 1_800_000),

    BETTER_TOOLS("Better Tools", "+1 $ per click", 50, 1.8),
    TURBO("Turbo", "+50% building production", 1_000, 3.0),
    POWER_GLOVES("Power Gloves", "Each click also earns 2% of your $/s", 5_000, 4.0),
    OVERCLOCK("Overclock", "Doubles all production", 50_000, 10.0);

    val isBuilding: Boolean get() = production > 0
}

data class GameState(
    val username: String = "",
    val money: Long = 0,
    val totalEarned: Long = 0,   // lifetime earnings, used as the score
    val owned: Map<Item, Int> = emptyMap(),
    val blueprints: Long = 0,    // permanent bonus earned through rebirths
    val rebirths: Int = 0,
    val fraction: Double = 0.0   // cents waiting to become a full dollar
) {
    fun count(item: Item): Int = owned[item] ?: 0

    private val multiplier: Double
        get() = 2.0.pow(count(Item.OVERCLOCK)) *
                (1 + blueprints * BLUEPRINT_BONUS_PERCENT / 100.0)

    val perSecond: Double
        get() = Item.entries.sumOf { it.production.toDouble() * count(it) } *
                (1 + 0.5 * count(Item.TURBO)) * multiplier

    val perClick: Double
        get() = (1 + count(Item.BETTER_TOOLS)) * multiplier +
                perSecond * 0.02 * count(Item.POWER_GLOVES)

    fun cost(item: Item): Long = (item.baseCost * item.growth.pow(count(item))).toLong()

    fun earn(amount: Double): GameState {
        val total = fraction + amount
        val whole = floor(total)
        val gained = whole.toLong()
        return copy(
            money = money.saturatedAdd(gained),
            totalEarned = totalEarned.saturatedAdd(gained),
            fraction = total - whole
        )
    }

    fun buy(item: Item): GameState {
        val price = cost(item)
        if (money < price) return this
        return copy(money = money - price, owned = owned + (item to count(item) + 1))
    }

    private val potentialBlueprints: Long
        get() = sqrt(totalEarned / BLUEPRINT_UNIT).toLong()

    val pendingBlueprints: Long
        get() = (potentialBlueprints - blueprints).coerceAtLeast(0)

    /** Lifetime earnings required to get one more blueprint. */
    val nextBlueprintAt: Long
        get() {
            val next = maxOf(potentialBlueprints, blueprints) + 1
            return (next.toDouble() * next * BLUEPRINT_UNIT).toLong()
        }

    fun rebirth(): GameState {
        if (pendingBlueprints == 0L) return this
        return GameState(
            username = username,
            totalEarned = totalEarned,
            blueprints = blueprints + pendingBlueprints,
            rebirths = rebirths + 1
        )
    }
}

private fun Long.saturatedAdd(other: Long): Long =
    if (other > Long.MAX_VALUE - this) Long.MAX_VALUE else this + other
