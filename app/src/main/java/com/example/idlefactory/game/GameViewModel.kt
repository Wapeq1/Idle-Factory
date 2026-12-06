package com.example.idlefactory.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.idlefactory.data.LeaderboardRepository
import com.example.idlefactory.data.SaveData
import com.example.idlefactory.data.SaveRepository
import com.example.idlefactory.data.Score
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

private const val AUTOSAVE_MS = 60_000L
private const val GEAR_VISIBLE_SECONDS = 13L
private const val FRENZY_SECONDS = 30L
private const val MESSAGE_SECONDS = 4L

/** Temporary effects, not saved. */
data class BonusState(
    val gearSeconds: Long = 0,
    val frenzySeconds: Long = 0,
    val message: String = "",
    val messageSeconds: Long = 0,
    val messageId: Long = 0
)

enum class LoadStatus { LOADING, READY, ERROR }

data class LeaderboardState(
    val loading: Boolean = false,
    val error: Boolean = false,
    val scores: List<Score> = emptyList()
)

class GameViewModel : ViewModel() {
    private val saveRepo = SaveRepository()
    private val leaderboardRepo = LeaderboardRepository()

    private val _state = MutableStateFlow(GameState())
    val state = _state.asStateFlow()

    private val _status = MutableStateFlow(LoadStatus.LOADING)
    val status = _status.asStateFlow()

    private val _offlineGain = MutableStateFlow(0.0)
    val offlineGain = _offlineGain.asStateFlow()

    private val _leaderboard = MutableStateFlow(LeaderboardState())
    val leaderboard = _leaderboard.asStateFlow()

    private val _bonus = MutableStateFlow(BonusState())
    val bonus = _bonus.asStateFlow()
    private var secondsToGear = 0L

    private var uid: String? = null
    private var gameLoop: Job? = null
    private var lastTick = 0L

    /** Loads the game of the signed-in player. */
    fun start() {
        val current = Firebase.auth.currentUser?.uid ?: return
        if (uid == current && _status.value != LoadStatus.ERROR) return
        uid = current
        _status.value = LoadStatus.LOADING
        saveRepo.load(
            current,
            onSuccess = { data ->
                if (uid != current) return@load
                val now = System.currentTimeMillis()
                if (data == null) {
                    _state.value = GameState()
                } else {
                    val owned = Item.entries.associateWith { data.owned[it.name] ?: 0 }
                    val loaded = GameState(
                        data.username, data.money, data.totalEarned, owned,
                        data.blueprints, data.rebirths,
                        skills = Skill.entries.filter { it.name in data.skills }.toSet(),
                        ascending = data.ascending,
                        veilBroken = data.veilBroken
                    )
                    val away = ((now - data.lastSaved) / 1000).coerceIn(0, loaded.offlineLimitSeconds)
                    val updated = loaded.earn(away * loaded.perSecond)
                    val gain = updated.money - loaded.money
                    _state.value = updated
                    _offlineGain.value = gain
                }
                lastTick = now
                resetBonus()
                _status.value = LoadStatus.READY
                startLoop()
            },
            onError = { if (uid == current) _status.value = LoadStatus.ERROR }
        )
    }

    private fun startLoop() {
        gameLoop?.cancel()
        gameLoop = viewModelScope.launch {
            var lastSave = System.currentTimeMillis()
            while (true) {
                delay(1000)
                tick()
                if (System.currentTimeMillis() - lastSave >= AUTOSAVE_MS) {
                    save()
                    lastSave = System.currentTimeMillis()
                }
            }
        }
    }

    // Relies on the real clock, in case Android pauses the app.
    private fun tick() {
        val now = System.currentTimeMillis()
        val seconds = (now - lastTick) / 1000
        if (seconds < 0) {
            lastTick = now
        } else if (seconds > 0) {
            lastTick += seconds * 1000
            val s = _state.value
            val counted = seconds.coerceAtMost(s.offlineLimitSeconds)
            val frenzied = counted.coerceAtMost(_bonus.value.frenzySeconds)
            val amount = s.perSecond * (counted + frenzied * (frenzyMultiplier(s) - 1))
            _state.update { it.earn(amount) }
            updateBonus(counted)
        }
    }

    fun frenzyMultiplier(s: GameState): Int = if (s.has(Skill.MIDAS)) 20 else 7

    private fun gearDelay(s: GameState): Long {
        val delay = Random.nextLong(60, 150)
        return if (s.has(Skill.HEAVENLY_LUCK)) delay / 2 else delay
    }

    private fun resetBonus() {
        _bonus.value = BonusState()
        secondsToGear = gearDelay(_state.value)
    }

    private fun updateBonus(seconds: Long) {
        val s = _state.value
        var gear = (_bonus.value.gearSeconds - seconds).coerceAtLeast(0)
        if (gear == 0L && !s.ascending && s.has(Skill.GOLDEN_GEAR)) {
            secondsToGear -= seconds
            if (secondsToGear <= 0) {
                gear = GEAR_VISIBLE_SECONDS
                secondsToGear = gearDelay(s)
            }
        }
        _bonus.update {
            it.copy(
                gearSeconds = gear,
                frenzySeconds = (it.frenzySeconds - seconds).coerceAtLeast(0),
                messageSeconds = (it.messageSeconds - seconds).coerceAtLeast(0)
            )
        }
    }

    private fun showMessage(text: String) =
        _bonus.update {
            it.copy(message = text, messageSeconds = MESSAGE_SECONDS, messageId = it.messageId + 1)
        }

    fun tapGear() {
        if (_bonus.value.gearSeconds == 0L) return
        val s = _state.value
        _bonus.update { it.copy(gearSeconds = 0) }
        if (Random.nextBoolean()) {
            val duration = if (s.has(Skill.LASTING_FORTUNE)) FRENZY_SECONDS * 2 else FRENZY_SECONDS
            _bonus.update { it.copy(frenzySeconds = duration) }
            showMessage("Frenzy! Earnings x${frenzyMultiplier(s)}")
        } else {
            val prize = s.perSecond * 300 + 100
            _state.update { it.earn(prize) }
            showMessage("Lucky! +${formatNumber(Math.floor(prize))} $")
        }
    }

    /** Returns the amount earned by this click. */
    fun produce(): Double {
        val s = _state.value
        var amount = s.perClick
        if (_bonus.value.frenzySeconds > 0) amount *= frenzyMultiplier(s)
        if (s.has(Skill.JACKPOT) && Random.nextInt(50) == 0) {
            amount *= 50
            showMessage("JACKPOT! +${formatNumber(Math.floor(amount))} $")
        }
        val breaks = s.veilActive && (!s.has(Skill.TOUGH_VEIL) || Random.nextInt(10) == 0)
        if (breaks) showMessage("Your Glass Veil shattered!")
        _state.update { it.earn(amount).copy(veilBroken = it.veilBroken || breaks) }
        return amount
    }

    fun buy(item: Item) = _state.update { it.buy(item) }

    fun unlock(skill: Skill) {
        _state.update { it.unlock(skill) }
        save()
    }

    fun rebirth() {
        tick()
        _state.update { it.rebirth() }
        resetBonus()
        _offlineGain.value = 0.0
        save()
    }

    fun startRun() {
        _state.update { it.startRun() }
        resetBonus()
        save()
    }

    fun setUsername(username: String) {
        _state.update { it.copy(username = username.trim()) }
        save()
    }

    fun dismissOfflineGain() {
        _offlineGain.value = 0.0
    }

    fun save() {
        val id = uid ?: return
        if (_status.value != LoadStatus.READY || Firebase.auth.currentUser?.uid != id) return
        val s = _state.value
        saveRepo.save(
            id,
            SaveData(
                s.username, s.money, s.totalEarned,
                s.owned.mapKeys { it.key.name },
                s.blueprints, s.rebirths,
                s.skills.map { it.name }, s.ascending, s.veilBroken, lastTick
            )
        )
        if (s.username.isNotBlank()) leaderboardRepo.sendScore(s.username, s.totalEarned)
    }

    fun refreshLeaderboard() {
        save()
        _leaderboard.update { it.copy(loading = true, error = false) }
        leaderboardRepo.loadTop10(
            onSuccess = { _leaderboard.value = LeaderboardState(scores = it) },
            onError = { _leaderboard.value = LeaderboardState(error = true) }
        )
    }

    fun logout() {
        save()
        gameLoop?.cancel()
        uid = null
        _status.value = LoadStatus.LOADING
        _state.value = GameState()
        _offlineGain.value = 0.0
        _bonus.value = BonusState()
        _leaderboard.value = LeaderboardState()
        Firebase.auth.signOut()
    }
}
