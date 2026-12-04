package com.aleksandergustavo.jogo_da_memoria.data.db

import android.content.Context
import com.aleksandergustavo.jogo_da_memoria.data.db.AppDatabase

class AppContainer(context: Context) {

    private val database = AppDatabase.getInstance(context)

    val ScoreRepository = ScoreRepository(
        database.scoreDao()
    )
}
