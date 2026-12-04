package com.aleksandergustavo.jogo_da_memoria.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ScoreDao {

    // Create
    @Insert
    suspend fun insert(score: ScoreEntity): Long

    // Read - Por categoria
    @Query("""
          SELECT * FROM scores
          WHERE category = :category
          ORDER BY timeSeconds ASC, attempts ASC
        """)
    fun observeByCategory(category: String): Flow<List<ScoreEntity>>

    // Read - Todas as categorias
    @Query("""
        SELECT * FROM scores
        ORDER BY timeSeconds ASC, attempts ASC
        """)
    fun observeAll(): Flow<List<ScoreEntity>>

    // Update
    @Query("""
        UPDATE scores
        SET playerName = :newName
        WHERE id = :id
        """)
    suspend fun updateName(id: Int, newName: String)

    // Delete
    @Query("""
        DELETE FROM scores
        WHERE id = :id
        """)
    suspend fun deleteById(id: Int)

    @Query("""
        DELETE FROM scores
        WHERE category = :category
        """)
    suspend fun deleteByCategory(category: String)

    // Delete all
    @Query("DELETE FROM scores")
    suspend fun deleteAll()
}