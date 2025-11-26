package com.example.myapplication

import android.content.Context

/**
 * Objeto Singleton para armazenar o Contexto da Aplicação,
 * necessário para criar Intents e Notifications a partir de um contexto não-Activity.
 */
object ApplicationHolder {
    // Inicialização tardia para ser definido em FakeCameraApplication.onCreate()
    lateinit var applicationContext: Context
}