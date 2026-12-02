package com.aleksandergustavo.jogo_da_memoria.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aleksandergustavo.jogo_da_memoria.model.GameCategory
import com.aleksandergustavo.jogo_da_memoria.model.ScoreUi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

class RankingViewModel : ViewModel() {

    private val allScores = MutableStateFlow<List<ScoreUi>>(emptyList())
    private var nextId = 1
    private val flows = mutableMapOf<GameCategory, StateFlow<List<ScoreUi>>>()

    private fun ranked(category: GameCategory, list: List<ScoreUi>): List<ScoreUi> =
        list.filter { it.category == category }
            .sortedWith(compareBy<ScoreUi>({ it.timeSeconds }, { it.attempts }, { it.createdAt }))

    fun scoresOf(category: GameCategory): StateFlow<List<ScoreUi>> =
        flows.getOrPut(category) {
            allScores
                .map { ranked(category, it) }
                .stateIn(viewModelScope, SharingStarted.Eagerly, ranked(category, allScores.value))
        }

    fun saveScore(name: String, category: GameCategory, attempts: Int, timeSeconds: Int, stars: Int) {
        val score = ScoreUi(
            id = nextId++,
            playerName = name.trim(),
            category = category,
            attempts = attempts,
            timeSeconds = timeSeconds,
            stars = stars,
            createdAt = System.currentTimeMillis()
        )
        allScores.update { it + score }
    }

    fun renameScore(id: Int, newName: String) {
        allScores.update { list -> list.map { if (it.id == id) it.copy(playerName = newName.trim()) else it } }
    }

    fun deleteScore(id: Int) {
        allScores.update { list -> list.filter { it.id != id } }
    }

    fun clearRanking(category: GameCategory? = null) {
        allScores.update { list -> if (category == null) emptyList() else list.filter { it.category != category } }
    }
}
