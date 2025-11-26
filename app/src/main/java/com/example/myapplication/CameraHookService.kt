package com.example.myapplication

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat

/**
 * Foreground Service para manter o aplicativo ativo e o HookHelper em execução,
 * especialmente em Androids 8.0 (Oreo) e posteriores, onde os serviços de fundo
 * são severamente restritos sem uma notificação.
 */
class CameraHookService : Service() {

    private val CHANNEL_ID = "CameraHookServiceChannel"
    private val NOTIFICATION_ID = 101
    private val TAG = "CameraHookService"

    override fun onCreate() {
        super.onCreate()
        Log.i(TAG, "Serviço criado.")
        // Tenta aplicar o hook imediatamente, embora deva ser ativado pela MainActivity
        HookHelper.startHook()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.i(TAG, "Comando de início do serviço recebido.")
        createNotificationChannel()

        // Cria a notificação para o Serviço Foreground
        val notification: Notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Burlar Câmera Ativa")
            .setContentText("O sistema de interceção está a executar em segundo plano.")
            .setSmallIcon(R.drawable.ic_camera_alt) // Requer o ícone ic_camera_alt
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

        // Inicia o serviço em primeiro plano. O tipo 'camera' é necessário para o Android 14+
        // quando a permissão FOREGROUND_SERVICE_CAMERA é usada.
        startForeground(NOTIFICATION_ID, notification)

        // Tenta aplicar o hook novamente para garantir que está ativo
        HookHelper.startHook()

        // Permanece em execução até ser explicitamente parado
        return START_STICKY
    }

    override fun onDestroy() {
        Log.i(TAG, "Serviço destruído. Parando o hook.")
        HookHelper.stopHook()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null // Não é um serviço ligado (bound service)
    }

    /**
     * Cria o canal de notificação necessário para Android O (8.0) e posteriores.
     */
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val serviceChannel = NotificationChannel(
                CHANNEL_ID,
                "Câmera Hook Service",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(serviceChannel)
        }
    }
}