package com.aleksandergustavo.jogo_da_memoria.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scores")
data class ScoreEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val playerName: String,
    val category: String,
    val attempts: Int,
    val timeSeconds: Int,
    val stars: Int,
    val createdAt: Long
)


