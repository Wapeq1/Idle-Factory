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

private const val MAX_OFFLINE_SECONDS = 8 * 60 * 60L
private const val AUTOSAVE_MS = 60_000L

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

    private val _offlineGain = MutableStateFlow(0L)
    val offlineGain = _offlineGain.asStateFlow()

    private val _leaderboard = MutableStateFlow(LeaderboardState())
    val leaderboard = _leaderboard.asStateFlow()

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
                        data.blueprints, data.rebirths
                    )
                    val away = ((now - data.lastSaved) / 1000).coerceIn(0, MAX_OFFLINE_SECONDS)
                    val updated = loaded.earn(away * loaded.perSecond)
                    val gain = updated.money - loaded.money
                    _state.value = updated
                    _offlineGain.value = gain
                }
                lastTick = now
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
            _state.update { it.earn(seconds.coerceAtMost(MAX_OFFLINE_SECONDS) * it.perSecond) }
        }
    }

    fun produce() = _state.update { it.earn(it.perClick) }

    fun buy(item: Item) = _state.update { it.buy(item) }

    fun rebirth() {
        tick()
        _state.update { it.rebirth() }
        save()
    }

    fun setUsername(username: String) {
        _state.update { it.copy(username = username.trim()) }
        save()
    }

    fun dismissOfflineGain() {
        _offlineGain.value = 0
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
                s.blueprints, s.rebirths, lastTick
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
        _offlineGain.value = 0
        _leaderboard.value = LeaderboardState()
        Firebase.auth.signOut()
    }
}
