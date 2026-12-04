package com.aleksandergustavo.jogo_da_memoria.data.db

import com.aleksandergustavo.jogo_da_memoria.data.db.ScoreDao
import com.aleksandergustavo.jogo_da_memoria.data.db.ScoreEntity
import com.aleksandergustavo.jogo_da_memoria.model.GameCategory
import kotlinx.coroutines.flow.Flow

class ScoreRepository(
    private val scoreDao: ScoreDao
) {
    // Create
    suspend fun save(
        name: String,
        category: GameCategory,
        attempts: Int,
        timeSeconds: Int,
        stars: Int
    ): Long {

        val normalizedName = name.trim()

        require(normalizedName.isNotEmpty()) {
            "O nome do jogador não pode estar vazio."
        }

        require(normalizedName.length <= 20) {
            "O nome deve ter no máximo 20 caracteres."
        }

        val score = ScoreEntity(
            playerName = normalizedName,
            category = category.name,
            attempts = attempts,
            timeSeconds = timeSeconds,
            stars = stars,
            createdAt = System.currentTimeMillis()
        )

        return scoreDao.insert(score)
    }

    // Read
    fun scoresOf(category: GameCategory): Flow<List<ScoreEntity>> {
        return scoreDao.observeByCategory(category.name)
    }

    // Update
    suspend fun rename(id: Int, newName: String) {
        val normalizedName = newName.trim()

        require(normalizedName.isNotEmpty()) {
            "O nome do jogador não pode estar vazio."
        }

        require(normalizedName.length <= 20) {
            "O nome deve ter no máximo 20 caracteres."
        }

        scoreDao.updateName(id, normalizedName)
    }

    // Delete
    suspend fun delete(id: Int) {
        scoreDao.deleteById(id)
    }

    fun clear(category: com.aleksandergustavo.jogo_da_memoria.model.GameCategory?) {}
}