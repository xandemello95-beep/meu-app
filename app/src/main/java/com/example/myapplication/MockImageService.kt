package com.example.myapplication

import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.Toast
import android.graphics.Color
import android.view.ViewGroup.LayoutParams
import android.view.ViewGroup.MarginLayoutParams

/**
 * Serviço que executa em segundo plano para exibir um botão flutuante (Overlay).
 * * FUNÇÃO: Permitir a ativação/desativação rápida do hook da câmara a partir de qualquer ecrã.
 * * NOTA: Requer a permissão SYSTEM_ALERT_WINDOW.
 */
class MockImageService : Service() {

    private val TAG = "MockImageService"
    private var windowManager: WindowManager? = null
    private var floatingView: Button? = null // Usamos Button para fácil acesso ao texto

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onCreate() {
        super.onCreate()
        Log.i(TAG, "MockImageService criado. Tentando criar a Overlay.")

        // Verifica se a permissão de Overlay está concedida.
        // Se a permissão for revogada enquanto o serviço está ativo, a UI não será adicionada.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !android.provider.Settings.canDrawOverlays(this)) {
            Log.e(TAG, "Permissão SYSTEM_ALERT_WINDOW não concedida. Não é possível mostrar o botão flutuante.")
            Toast.makeText(this, "Permissão de sobreposição (Overlay) necessária para o botão flutuante.", Toast.LENGTH_LONG).show()
            // Não retorna, pois queremos que o serviço permaneça vivo para futuras ativações
        }

        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager

        // Cria a vista flutuante
        createFloatingView()
        // Atualiza o estado inicial do botão com base no HookHelper
        updateButtonUI(HookHelper.isHookActive)
    }

    // Método para criar e adicionar a vista flutuante
    private fun createFloatingView() {

        val button = Button(this).apply {
            setOnClickListener {
                toggleHookStatus()
                updateButtonUI(HookHelper.isHookActive)
            }
            // Definições de estilo e layout
            setPadding(30, 15, 30, 15) // Padding interno
            elevation = 16f
            setTextColor(Color.WHITE) // Texto branco

            // Adiciona uma margem simples (apenas para demonstração)
            layoutParams = MarginLayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT)
        }

        floatingView = button

        // Parâmetros da janela (tipo e flags)
        val layoutType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            layoutType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 0
            y = 300 // Posição inicial no ecrã
        }

        try {
            windowManager?.addView(floatingView, params)
            Log.i(TAG, "Botão flutuante adicionado com sucesso.")
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao adicionar a vista flutuante (Verifique a permissão de Overlay): ${e.message}")
        }
    }

    /**
     * Atualiza o texto e a cor de fundo do botão com base no estado do hook.
     */
    private fun updateButtonUI(isActive: Boolean) {
        floatingView?.apply {
            if (isActive) {
                text = "HOOK: ATIVO"
                setBackgroundColor(Color.parseColor("#4CAF50")) // Verde
            } else {
                text = "HOOK: DESLIGADO"
                setBackgroundColor(Color.parseColor("#F44336")) // Vermelho
            }
        }
    }


    /**
     * Alterna o estado do Hook chamando HookHelper.
     */
    private fun toggleHookStatus() {
        if (HookHelper.isHookActive) {
            HookHelper.stopHook() // Desliga a interceção
            Toast.makeText(this, "Hook DESATIVADO. Câmera real em uso.", Toast.LENGTH_SHORT).show()
        } else {
            HookHelper.startHook() // Liga a interceção
            Toast.makeText(this, "Hook ATIVADO. Câmeras serão intercetadas.", Toast.LENGTH_SHORT).show()
        }
        updateButtonUI(HookHelper.isHookActive)
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.i(TAG, "MockImageService destruído.")

        // Remove a vista flutuante quando o serviço é destruído
        if (floatingView != null && windowManager != null) {
            try {
                windowManager!!.removeView(floatingView)
                Log.i(TAG, "Botão flutuante removido.")
            } catch (e: Exception) {
                Log.e(TAG, "Erro ao remover a vista flutuante: ${e.message}")
            }
        }
    }
}