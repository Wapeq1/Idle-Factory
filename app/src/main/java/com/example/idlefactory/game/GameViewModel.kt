package com.example.idlefactory.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class GameState(
    val money: Long = 0,
    val totalEarned: Long = 0,   // sert de score
    val machines: Int = 0
) {
    val machineCost: Long get() = 10L + machines * 5L
}

class GameViewModel : ViewModel() {
    private val _state = MutableStateFlow(GameState())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            while (true) {
                delay(1000)
                earn(_state.value.machines.toLong())
            }
        }
    }

    fun produce() = earn(1)

    fun buyMachine() = _state.update {
        if (it.money < it.machineCost) it
        else it.copy(money = it.money - it.machineCost, machines = it.machines + 1)
    }

    private fun earn(amount: Long) = _state.update {
        it.copy(money = it.money + amount, totalEarned = it.totalEarned + amount)
    }
}