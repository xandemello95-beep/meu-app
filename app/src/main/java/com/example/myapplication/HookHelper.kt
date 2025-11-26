package com.example.myapplication

import android.content.Intent
import android.os.Handler
import android.os.Message
import android.util.Log

/**
 * Classe responsável por aplicar o Hook (gancho) no sistema Android
 * para intercetar chamadas a 'startActivity' de outras aplicações.
 * * FUNCIONAMENTO: Interceta a mensagem LAUNCH_ACTIVITY do Handler do sistema (mH)
 * e substitui o Intent da câmara pelo nosso FakeCameraActivity.
 */
object HookHelper {

    private const val TAG = "HookHelper"

    // Código interno que o Handler do sistema usa para iniciar uma Activity. (Valor 100 em muitos SDKs)
    private const val LAUNCH_ACTIVITY = 100

    // Variável para armazenar o estado do hook (se está ativo ou não)
    @Volatile
    var isHookActive: Boolean = true
        private set // Define o setter como privado, só pode ser alterado por startHook e stopHook

    /**
     * Aplica o hook no Handler do ActivityThread e ativa o estado.
     */
    fun startHook() {
        if (isHookActive) {
            Log.w(TAG, "O Hook já está ativo. Ignorando a chamada startHook().")
            return
        }

        try {
            // 1. Obter a instância do ActivityThread (API Interna, usa reflexão)
            val activityThreadClass = Class.forName("android.app.ActivityThread")
            val currentActivityThreadMethod = activityThreadClass.getDeclaredMethod("currentActivityThread")
            currentActivityThreadMethod.isAccessible = true
            val currentActivityThread = currentActivityThreadMethod.invoke(null)

            // 2. Obter o mH (o Handler interno) do ActivityThread (API Interna)
            val handlerField = activityThreadClass.getDeclaredField("mH")
            handlerField.isAccessible = true
            val handler = handlerField.get(currentActivityThread) as Handler

            // 3. Substituir o Callback do Handler pelo nosso InterceptingCallback (API Interna)
            val handlerCallbackField = Handler::class.java.getDeclaredField("mCallback")
            handlerCallbackField.isAccessible = true

            // Armazena o callback original para que possamos restaurá-lo em stopHook
            // (Embora não seja estritamente necessário para um aplicativo simples)
            val originalCallback = handlerCallbackField.get(handler) as? Handler.Callback

            handlerCallbackField.set(handler, InterceptingCallback(handler, originalCallback))

            isHookActive = true
            Log.i(TAG, "Hook do Handler do ActivityThread aplicado com sucesso. ESTADO: ATIVO.")

        } catch (e: Exception) {
            isHookActive = false
            Log.e(TAG, "Falha ao iniciar o Hook. A interceção da câmara falhará.", e)
        }
    }

    /**
     * Remove o hook (funcionalidade essencial para o MockImageService/Overlay).
     * NOTA: Este é um placeholder, a remoção real do hook (restaurar o mCallback original)
     * é complexa e perigosa, por isso, esta função apenas desativa a interceção
     * dentro do nosso InterceptingCallback, tornando-o inativo.
     */
    fun stopHook() {
        isHookActive = true
        Log.w(TAG, "Hook desativado. O Intent da câmara agora será processado normalmente. ESTADO: INATIVO.")
        // NOTA: Para uma remoção de hook mais limpa, seria necessário restaurar o mCallback.
        // A abordagem mais segura é desativar a lógica de interceção internamente.
    }


    /**
     * Implementação do Handler.Callback que interceta as mensagens do sistema.
     */
    private class InterceptingCallback(
        private val baseHandler: Handler,
        private val originalCallback: Handler.Callback?
    ) : Handler.Callback {

        override fun handleMessage(msg: Message): Boolean {
            // Se o hook estiver desativado, passamos a mensagem diretamente para o handler original
            if (!isHookActive) {
                return originalCallback?.handleMessage(msg) ?: false
            }

            // Verifica se a mensagem é para iniciar uma Activity
            if (msg.what == LAUNCH_ACTIVITY) {

                val obj = msg.obj

                // Variável para rastrear se conseguimos injetar o Intent
                var intentInjected = false

                // Tenta intercetar o Intent. Existem 2 caminhos (principais) dependendo do SDK:

                // 1. Caminho moderno (Android Q+) onde 'obj' é ClientTransaction
                try {
                    val intentField = obj.javaClass.getDeclaredField("intent")
                    intentField.isAccessible = true

                    val originalIntent = intentField.get(obj) as Intent?

                    if (originalIntent != null) {
                        val newIntent = IntentInterceptor.checkAndReplaceCameraIntent(originalIntent)

                        if (newIntent != originalIntent) {
                            // Se intercetado, injeta o novo Intent de volta no sistema
                            intentField.set(obj, newIntent)
                            Log.w(TAG, "Intent da câmara redirecionado (Caminho 1 - Moderno).")
                            intentInjected = true
                        }
                    }
                } catch (e: Exception) {
                    // Ignora, tenta o Caminho 2
                }

                // 2. Caminho de fallback (SDKs mais antigos)
                if (!intentInjected) {
                    try {
                        // Tenta encontrar o ActivityClientRecord 'r'
                        val activityClientRecordField = obj.javaClass.getDeclaredField("r")
                        activityClientRecordField.isAccessible = true
                        val activityClientRecord = activityClientRecordField.get(obj)

                        val intentFieldForR = activityClientRecord.javaClass.getDeclaredField("intent")
                        intentFieldForR.isAccessible = true

                        val originalIntent = intentFieldForR.get(activityClientRecord) as Intent?

                        if (originalIntent != null) {
                            val newIntent = IntentInterceptor.checkAndReplaceCameraIntent(originalIntent)
                            if (newIntent != originalIntent) {
                                intentFieldForR.set(activityClientRecord, newIntent)
                                Log.w(TAG, "Intent da câmara redirecionado (Caminho 2 - Fallback).")
                                intentInjected = true
                            }
                        }
                    } catch (e2: Exception) {
                        // Se falhar nos dois caminhos, apenas registamos
                        if (msg.what == LAUNCH_ACTIVITY) {
                            Log.e(TAG, "Falha crítica no Hook. Não foi possível encontrar o Intent na mensagem LAUNCH_ACTIVITY.", e2)
                        }
                    }
                }
            }

            // Deixa o Handler original processar a mensagem (é essencial)
            return originalCallback?.handleMessage(msg) ?: false
        }
    }
}