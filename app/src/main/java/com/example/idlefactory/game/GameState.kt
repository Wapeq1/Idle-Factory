package com.example.idlefactory.game

import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sqrt

private const val BLUEPRINT_UNIT = 100_000.0
// Upper limit of every amount, safely below what a Double can hold.
private const val MAX_AMOUNT = 1e300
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
    val money: Double = 0.0,
    val totalEarned: Double = 0.0,   // lifetime earnings, used as the score
    val owned: Map<Item, Int> = emptyMap(),
    val blueprints: Double = 0.0,  // permanent bonus earned through rebirths
    val rebirths: Int = 0,
    val skills: Set<Skill> = emptySet(),
    val ascending: Boolean = false,  // true while choosing skills, between two runs
    val veilBroken: Boolean = false
) {
    fun count(item: Item): Int = owned[item] ?: 0

    fun has(skill: Skill): Boolean = skill in skills

    val veilActive: Boolean get() = has(Skill.GLASS_VEIL) && !veilBroken

    private val multiplier: Double
        get() {
            var m = 2.0.pow(count(Item.OVERCLOCK)) *
                    (1 + blueprints * BLUEPRINT_BONUS_PERCENT / 100.0)
            if (has(Skill.RUBBER_DUCK)) m *= 1.13
            if (has(Skill.FACTORY_CATS)) m *= 1 + 0.02 * rebirths
            if (has(Skill.PIZZA_FRIDAY)) m *= 2
            if (veilActive) m *= 3
            if (has(Skill.SINGULARITY)) m *= 5
            return m
        }

    private fun production(item: Item): Double {
        val boost = when {
            item == Item.MACHINE && has(Skill.OLD_RELIABLE) -> 20
            item == Item.ROBOT && has(Skill.ROBOT_DISCO) -> 7
            else -> 1
        }
        return item.production.toDouble() * boost * count(item)
    }

    val perSecond: Double
        get() = Item.entries.sumOf { production(it) } *
                (1 + 0.5 * count(Item.TURBO)) * multiplier.coerceAtMost(MAX_AMOUNT)

    private val clickBoost: Int
        get() = when {
            has(Skill.ESPRESSO) -> 40
            has(Skill.CLICK_3) -> 15
            has(Skill.CLICK_2) -> 5
            has(Skill.CLICK_1) -> 2
            else -> 1
        }

    val perClick: Double
        get() = ((1 + count(Item.BETTER_TOOLS)) * multiplier +
                perSecond * 0.02 * count(Item.POWER_GLOVES)) * clickBoost

    val startMoney: Long
        get() = when {
            has(Skill.SEED_3) -> 1_000_000
            has(Skill.SEED_2) -> 1_000
            has(Skill.SEED_1) -> 100
            else -> 0
        }

    private fun freeCount(item: Item): Int = when {
        item == Item.MACHINE && has(Skill.STARTER_KIT) -> 10
        item == Item.ROBOT && has(Skill.STARTER_CREW) -> 5
        else -> 0
    }

    private fun discount(item: Item): Int = when {
        !item.isBuilding -> if (has(Skill.BLACK_FRIDAY)) 25 else 0
        has(Skill.CLEARANCE) -> 60
        has(Skill.DISCOUNT_3) -> 50
        has(Skill.DISCOUNT_2) -> 25
        has(Skill.DISCOUNT_1) -> 10
        else -> 0
    }

    val offlineLimitSeconds: Long
        get() = 3600L * when {
            has(Skill.OFFLINE_4) -> 168
            has(Skill.OFFLINE_3) -> 72
            has(Skill.OFFLINE_2) -> 24
            has(Skill.OFFLINE_1) -> 12
            else -> 8
        }

    // Spending Blueprints does not reduce the production bonus.
    val availableBlueprints: Double
        get() = blueprints - skills.sumOf { it.cost }

    fun canUnlock(skill: Skill): Boolean =
        ascending && skill !in skills &&
                (skill.parent == null || skill.parent in skills) &&
                availableBlueprints >= skill.cost

    fun unlock(skill: Skill): GameState =
        if (canUnlock(skill)) copy(skills = skills + skill) else this

    fun cost(item: Item): Double {
        // Free starting buildings do not raise the price.
        val bought = (count(item) - freeCount(item)).coerceAtLeast(0)
        val price = item.baseCost * item.growth.pow(bought) * (100 - discount(item)) / 100
        return floor(price)
    }

    fun earn(amount: Double): GameState = copy(
        money = (money + amount).coerceAtMost(MAX_AMOUNT),
        totalEarned = (totalEarned + amount).coerceAtMost(MAX_AMOUNT)
    )

    fun buy(item: Item): GameState {
        val price = cost(item)
        if (money < price) return this
        return copy(money = money - price, owned = owned + (item to count(item) + 1))
    }

    private val potentialBlueprints: Double
        get() = floor(sqrt(totalEarned / BLUEPRINT_UNIT))

    val pendingBlueprints: Double
        get() = (potentialBlueprints - blueprints).coerceAtLeast(0.0)

    /** Lifetime earnings required to get one more blueprint. */
    val nextBlueprintAt: Double
        get() {
            val next = maxOf(potentialBlueprints, blueprints) + 1
            return next * next * BLUEPRINT_UNIT
        }

    /** Progress (0..1) toward the next Blueprint. */
    val blueprintProgress: Double
        get() {
            val base = maxOf(potentialBlueprints, blueprints)
            val low = base * base * BLUEPRINT_UNIT
            val high = (base + 1) * (base + 1) * BLUEPRINT_UNIT
            return ((totalEarned - low) / (high - low)).coerceIn(0.0, 1.0)
        }

    /** Ends the current run and opens the skill tree. */
    fun rebirth(): GameState {
        if (pendingBlueprints < 1) return this
        return GameState(
            username = username,
            skills = skills,
            totalEarned = totalEarned,
            blueprints = blueprints + pendingBlueprints,
            rebirths = rebirths + 1,
            ascending = true
        )
    }

    /** Closes the skill tree and starts the next run. */
    fun startRun(): GameState {
        if (!ascending) return this
        val free = Item.entries.associateWith { freeCount(it) }.filterValues { it > 0 }
        return copy(ascending = false, money = startMoney.toDouble(), owned = free)
    }
}
