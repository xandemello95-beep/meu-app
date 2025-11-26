package com.example.myapplication

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore // Importado para MediaStore.ACTION_IMAGE_CAPTURE
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect // Importado para LaunchedEffect
import androidx.compose.runtime.mutableStateOf // Importado para mutableStateOf
import androidx.compose.runtime.remember // Importado para remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.MyApplicationTheme
import androidx.compose.material3.ExperimentalMaterial3Api

// Código de solicitação de permissão de Overlay
private const val REQUEST_CODE_OVERLAY_PERMISSION = 1000

/**
 * Atividade principal para gerir e verificar as permissões necessárias
 * para a funcionalidade de interceção de câmara.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Chamada de bypass da API oculta na inicialização
        BypassHelper.disableHiddenApiRestrictions()

        setContent {
            MyApplicationTheme {
                MainControlPanel(
                    onCheckOverlayPermission = { hasPermission ->
                        if (!hasPermission) {
                            requestOverlayPermission()
                        } else {
                            Toast.makeText(this, "Permissão de Overlay JÁ concedida.", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Isto é crucial: verificamos a permissão novamente quando a atividade regressa
        // (por exemplo, após o utilizador ter visitado o ecrã de configurações).
        checkOverlayPermissionStatus()
    }

    /**
     * Inicia o Intent para solicitar a permissão de Overlay/Desenhar sobre outros aplicativos.
     */
    private fun requestOverlayPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivityForResult(intent, REQUEST_CODE_OVERLAY_PERMISSION)
            Toast.makeText(this, "Por favor, conceda a permissão 'Desenhar sobre outros apps' para ${getString(R.string.app_name)}.", Toast.LENGTH_LONG).show()
        }
    }

    /**
     * Verifica e notifica o estado atual da permissão de Overlay.
     */
    private fun checkOverlayPermissionStatus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val isGranted = Settings.canDrawOverlays(this)
            Log.d("OverlayPerm", "Permissão de Overlay: $isGranted")
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CODE_OVERLAY_PERMISSION) {
            checkOverlayPermissionStatus()
            // Atualizar o Compose UI forçará a recomposição
            setContent {
                MyApplicationTheme {
                    MainControlPanel(
                        onCheckOverlayPermission = { hasPermission ->
                            if (!hasPermission) requestOverlayPermission()
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainControlPanel(onCheckOverlayPermission: (Boolean) -> Unit) {
    val context = LocalContext.current
    val hasOverlayPermission = remember { mutableStateOf(false) }

    // Verifica o estado inicial da permissão
    LaunchedEffect(Unit) {
        hasOverlayPermission.value = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Settings.canDrawOverlays(context)
        } else {
            true // Não aplicável em versões antigas
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("PAINEL DE CONTROLO DE BURLA", color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1976D2)) // Azul Escuro
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFE0E0E0)) // Cinzento Claro
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {

            // Cartão de Estado da Interceção
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Estado da Interceção da Câmera: ATIVA",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color(0xFF388E3C) // Verde
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "O Intent 'android.media.action.IMAGE_CAPTURE' está a ser intercetado pela FakeCameraActivity.",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Cartão de Permissão de Overlay
            val overlayStatusColor = if (hasOverlayPermission.value) Color(0xFF388E3C) else Color(0xFFD32F2F) // Verde ou Vermelho
            val overlayStatusText = if (hasOverlayPermission.value) "CONCEDIDA" else "NÃO CONCEDIDA"

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = "Estado do Overlay",
                            tint = overlayStatusColor,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Permissão de Overlay: $overlayStatusText",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = overlayStatusColor
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        "Esta permissão permite que o aplicativo desenhe elementos sobre outros apps (ex: uma falsa tela de câmara ou um botão de atalho).",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { onCheckOverlayPermission(hasOverlayPermission.value) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (hasOverlayPermission.value) "Rever Permissão" else "Solicitar Permissão de Overlay", color = Color.White)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Botão para Testar a Câmara Falsa (Inicia FakeCameraActivity diretamente)
            Button(
                onClick = {
                    val fakeCameraIntent = Intent(context, FakeCameraActivity::class.java)
                    fakeCameraIntent.action = MediaStore.ACTION_IMAGE_CAPTURE
                    context.startActivity(fakeCameraIntent)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5722)), // Laranja
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("TESTAR CÂMERA FALSA DIRETAMENTE", color = Color.White)
            }
        }
    }
}