package com.aleksandergustavo.jogo_da_memoria.ui.viewmodel

import com.aleksandergustavo.jogo_da_memoria.data.db.ScoreRepository
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aleksandergustavo.jogo_da_memoria.model.GameCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.launch

data class ScoreUi(
    val id: Int,
    val playerName: String,
    val category: GameCategory,
    val attempts: Int,
    val timeSeconds: Int,
    val stars: Int,
    val createdAt: Long
)

class RankingViewModel(
    private val repository: ScoreRepository
) : ViewModel() {

    private val rankingFlows =
        mutableMapOf<GameCategory, StateFlow<List<ScoreUi>>>()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()


    // READ - Consultar ranking por categoria
    fun scoresOf(category: GameCategory): StateFlow<List<ScoreUi>> {

        return rankingFlows.getOrPut(category) {

            repository.scoresOf(category)
                .map { scores ->
                    scores.map { score ->
                        ScoreUi(
                            id = score.id,
                            playerName = score.playerName,
                            category = GameCategory.valueOf(score.category),
                            attempts = score.attempts,
                            timeSeconds = score.timeSeconds,
                            stars = score.stars,
                            createdAt = score.createdAt
                        )
                    }
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000),
                    initialValue = emptyList()
                )
        }
    }


    // CREATE - Salvar pontuação
    fun saveScore(
        name: String,
        category: GameCategory,
        attempts: Int,
        timeSeconds: Int,
        stars: Int,
        onResult: (Result<Long>) -> Unit
    ) {

        viewModelScope.launch {

            try {
                val scoreId = repository.save(
                    name = name,
                    category = category,
                    attempts = attempts,
                    timeSeconds = timeSeconds,
                    stars = stars
                )

                _errorMessage.value = null
                onResult(Result.success(scoreId))

            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _errorMessage.value = e.message
                onResult(Result.failure(e))
            }

            catch (e: IllegalArgumentException) {

                _errorMessage.value = e.message
                    ?: "Dados inválidos."

            } catch (e: Exception) {

                _errorMessage.value =
                    "Não foi possível salvar a pontuação."
            }
        }
    }


    // UPDATE - Renomear jogador
    fun renameScore(id: Int, newName: String) {

        viewModelScope.launch {

            try {
                repository.rename(id, newName)
                _errorMessage.value = null

            } catch (e: IllegalArgumentException) {

                _errorMessage.value = e.message
                    ?: "Nome inválido."

            } catch (e: Exception) {

                _errorMessage.value =
                    "Não foi possível alterar o nome."
            }
        }
    }


    // DELETE - Excluir pontuação
    fun deleteScore(id: Int) {

        viewModelScope.launch {

            try {
                repository.delete(id)
                _errorMessage.value = null

            } catch (e: Exception) {

                _errorMessage.value =
                    "Não foi possível excluir a pontuação."
            }
        }
    }


    // DELETE - Limpar ranking
    fun clearRanking(category: GameCategory? = null, clear: ScoreRepository.(GameCategory?) -> Unit) {

        viewModelScope.launch {

            try {
                repository.clear(category)
                _errorMessage.value = null

            } catch (e: Exception) {

                _errorMessage.value =
                    "Não foi possível limpar o ranking."
            }
        }
    }


    fun clearError() {
        _errorMessage.value = null
    }
}