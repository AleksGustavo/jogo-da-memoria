package com.aleksandergustavo.jogo_da_memoria

import android.app.Application
import com.aleksandergustavo.jogo_da_memoria.data.db.AppContainer

class MemoryGameApplication : Application() {

    val container by lazy {
        AppContainer(this)
    }
}