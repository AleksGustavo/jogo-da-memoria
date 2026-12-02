package com.aleksandergustavo.jogo_da_memoria.model

data class ScoreUi(
    val id: Int,
    val playerName: String,
    val category: GameCategory,
    val attempts: Int,
    val timeSeconds: Int,
    val stars: Int,
    val createdAt: Long
)

fun starsFor(attempts: Int): Int = when {
    attempts <= 10 -> 3
    attempts <= 14 -> 2
    else -> 1
}
