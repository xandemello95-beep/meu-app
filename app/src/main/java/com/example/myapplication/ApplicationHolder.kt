package com.example.myapplication

import android.os.Build
import android.util.Log

/**
 * Tenta contornar as restrições de API oculta (Hidden API Restrictions)
 * introduzidas no Android P (9.0) e posteriores.
 * É essencial para que a reflexão usada no HookHelper funcione.
 */
object BypassHelper {
    private const val TAG = "BypassHelper"

    /**
     * Usa reflexão para tentar mudar o grupo de APIs restritas para 'light greylist'.
     * Isto não funciona em todas as versões/ROMs, mas é a melhor tentativa.
     */
    fun disableHiddenApiRestrictions() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            return
        }

        try {
            val clazz = Class.forName("dalvik.system.VMRuntime")
            val getRuntime = clazz.getDeclaredMethod("getRuntime")
            getRuntime.isAccessible = true
            val runtime = getRuntime.invoke(null)

            val setHiddenApiExemptions = clazz.getDeclaredMethod("setHiddenApiExemptions", Array<String>::class.java)
            setHiddenApiExemptions.isAccessible = true
            // Adiciona pacotes do sistema Android e Java para isenção.
            setHiddenApiExemptions.invoke(runtime, arrayOf("Landroid/", "Ljava/"))
            Log.i(TAG, "Tentativa de Bypass das Restrições de API Oculta executada com sucesso.")
        } catch (e: Exception) {
            Log.e(TAG, "Falha ao contornar as Restrições de API Oculta. O hook pode falhar em dispositivos modernos.", e)
        }
    }
}