package com.example.myapplication

import android.content.Context
import android.content.Intent
import android.provider.MediaStore
import android.util.Log

/**
 * Lógica para verificar e substituir Intents.
 * Chamada pelo HookHelper quando uma nova Activity está prestes a ser lançada.
 */
object IntentInterceptor {

    private const val TAG = "IntentInterceptor"

    /**
     * Verifica se o Intent original é uma chamada de câmera (ACTION_IMAGE_CAPTURE)
     * e, em caso afirmativo, devolve um novo Intent para a nossa FakeCameraActivity.
     * * @param originalIntent O Intent que a aplicação de destino ia lançar.
     * @return O Intent de substituição (FakeCameraActivity) ou o Intent original.
     */
    fun checkAndReplaceCameraIntent(originalIntent: Intent): Intent {
        // 1. Verifica se a ação é para tirar uma foto
        if (originalIntent.action == MediaStore.ACTION_IMAGE_CAPTURE) {
            Log.w(TAG, "INTERCEPTADO! Intent da Câmera (ACTION_IMAGE_CAPTURE) detectado.")

            // 2. Obtém o Contexto (necessário para criar Intents)
            val context = ApplicationHolder.applicationContext

            // 3. Cria o Intent de Burla (FakeCameraActivity)
            val fakeIntent = Intent(context, FakeCameraActivity::class.java).apply {
                // Copia todos os extras do Intent original para o Intent falso.
                // Isto é CRUCIAL, especialmente para o EXTRA_OUTPUT (o URI onde o banco espera a foto).
                if (originalIntent.extras != null) {
                    putExtras(originalIntent.extras!!)
                }

                // Define a ação original.
                action = originalIntent.action

                // Adiciona o Intent.FLAG_ACTIVITY_NEW_TASK, pois o nosso hook está a ser
                // chamado a partir de um contexto de sistema que não é uma Activity.
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            Log.w(TAG, "Intent substituído por FakeCameraActivity.")
            return fakeIntent
        }

        // Se não for um Intent de câmera, devolve o original para ser processado normalmente.
        return originalIntent
    }
}