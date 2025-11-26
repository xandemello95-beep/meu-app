package com.example.myapplication

import android.app.Application
import android.util.Log

/**
 * Classe de aplicação personalizada.
 * É o ponto de entrada principal do processo e é crucial para:
 * 1. Inicializar o ApplicationHolder com o contexto global.
 * 2. Realizar qualquer configuração de inicialização única (como logs ou ferramentas de hooking).
 */
class FakeCameraApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // CRUCIAL: Armazena o contexto global. Usado por qualquer classe que precise
        // de criar novos Intents ou aceder a recursos globais, essencial para
        // arquiteturas de interceção.
        ApplicationHolder.applicationContext = applicationContext

        Log.d("FakeCameraApp", "FakeCameraApplication inicializada. Contexto armazenado.")
    }
}