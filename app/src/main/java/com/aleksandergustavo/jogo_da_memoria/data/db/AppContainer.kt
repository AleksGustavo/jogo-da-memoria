
package com.aleksandergustavo.jogo_da_memoria.data.db

import android.content.Context

class AppContainer(context: Context) {

    private val database = AppDatabase.getInstance(context)

    val scoreRepository = ScoreRepository(
        database.scoreDao()
    )
}
