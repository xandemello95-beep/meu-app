package com.example.myapplication

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as GColor
import android.os.Bundle
import android.net.Uri
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.myapplication.ui.theme.MyApplicationTheme
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

// Importação crucial para resolver TopAppBarDefaults
import androidx.compose.material3.ExperimentalMaterial3Api

/**
 * Atividade principal que simula a interface da câmara e interceta o Intent IMAGE_CAPTURE.
 * * CRUCIAL: Contém a lógica para:
 * 1. Apresentar uma UI falsa.
 * 2. Gerar um ficheiro de imagem falso.
 * 3. Retornar um resultado de sucesso (RESULT_OK) ao aplicativo de chamada,
 * com o URI da imagem falsa.
 */
class FakeCameraActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Verifica se a atividade foi iniciada por um intent de imagem
        val isInterception = intent.action == MediaStore.ACTION_IMAGE_CAPTURE

        setContent {
            MyApplicationTheme {
                CameraMockUI(
                    isInterception = isInterception,
                    onCaptureFakePhoto = { targetUri ->
                        // 1. Lógica de Geração e Retorno da Foto Falsa
                        handleFakeCapture(this, intent, targetUri)
                    },
                    onCancel = {
                        // 2. Lógica de Cancelamento
                        setResult(Activity.RESULT_CANCELED)
                        finish()
                    }
                )
            }
        }
    }

    /**
     * Gera uma imagem falsa (um bitmap simples com o texto "Selfie Falsa").
     * @return O ficheiro onde a imagem foi guardada.
     */
    private fun createFakeImageFile(context: Context): File? {
        // Cria um bitmap simples (simulando a captura de imagem)
        val width = 640
        val height = 480
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Desenha um fundo
        canvas.drawColor(GColor.rgb(56, 142, 60)) // Verde Escuro (Cor do TopAppBar anterior)

        // Adiciona um texto simples
        val paint = android.graphics.Paint().apply {
            color = GColor.WHITE
            textSize = 50f
            isAntiAlias = true
            textAlign = android.graphics.Paint.Align.CENTER
        }
        val text = "SELFIE FALSA: INTERCETADA"
        val xPos = (width / 2)
        val yPos = (height / 2 - ((paint.descent() + paint.ascent()) / 2))
        canvas.drawText(text, xPos.toFloat(), yPos, paint)

        // Guarda o Bitmap como um ficheiro JPEG na cache
        val cacheDir = File(context.cacheDir, "fake_photos")
        if (!cacheDir.exists()) cacheDir.mkdirs()
        val imageFile = File(cacheDir, "fake_photo_${System.currentTimeMillis()}.jpg")

        return try {
            val fos = FileOutputStream(imageFile)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos)
            fos.flush()
            fos.close()
            Log.d("FakeCamera", "Ficheiro falso criado em: ${imageFile.absolutePath}")
            imageFile
        } catch (e: IOException) {
            Log.e("FakeCamera", "Erro ao guardar ficheiro falso", e)
            null
        }
    }

    /**
     * Lida com o processo de "captura" de foto falsa.
     * 1. Gera a imagem falsa.
     * 2. Determina o URI de retorno.
     * 3. Retorna o resultado ao aplicativo de chamada.
     */
    private fun handleFakeCapture(context: Context, intent: Intent, targetUri: Uri?) {
        val fakeFile = createFakeImageFile(context)
        if (fakeFile == null) {
            Toast.makeText(context, "Erro ao criar imagem falsa.", Toast.LENGTH_LONG).show()
            setResult(Activity.RESULT_CANCELED)
            finish()
            return
        }

        // 1. Determina o URI de destino
        val uri: Uri? = when {
            // Se o aplicativo de chamada forneceu um URI de destino (como MediaStore.EXTRA_OUTPUT)
            intent.hasExtra(MediaStore.EXTRA_OUTPUT) -> {
                intent.getParcelableExtra(MediaStore.EXTRA_OUTPUT) as? Uri
            }
            // Usa o ficheiro da cache e FileProvider para gerar um URI
            else -> {
                FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.provider",
                    fakeFile
                )
            }
        }

        if (uri == null) {
            Toast.makeText(context, "Não foi possível obter um URI de retorno.", Toast.LENGTH_LONG).show()
            setResult(Activity.RESULT_CANCELED)
            finish()
            return
        }

        // 2. Se o destino era um URI externo, copiamos o nosso ficheiro falso para lá.
        if (uri != null && uri != targetUri) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                    fakeFile.inputStream().use { inputStream ->
                        inputStream.copyTo(outputStream)
                    }
                }
                Log.d("FakeCamera", "Ficheiro falso copiado para o URI de destino: $uri")
            } catch (e: Exception) {
                Log.e("FakeCamera", "Erro ao copiar ficheiro para URI de destino: $uri", e)
            }
        }


        // 3. Retorna o resultado de sucesso
        val resultIntent = Intent().apply {
            // Em alguns casos (sem EXTRA_OUTPUT), a miniatura é esperada no "data".
            // Para simplificar, definimos o URI para o resultado, que é o método moderno.
            data = uri
            // Necessário para permitir que a aplicação de chamada aceda ao URI
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        setResult(Activity.RESULT_OK, resultIntent)
        Toast.makeText(context, "Selfie falsa retornada com sucesso!", Toast.LENGTH_SHORT).show()
        finish() // Fecha a nossa atividade para regressar ao aplicativo de chamada.
    }
}

/**
 * Interface do utilizador da câmara falsa em Jetpack Compose.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraMockUI(
    isInterception: Boolean,
    onCaptureFakePhoto: (Uri?) -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    var isRecording by remember { mutableStateOf(false) }
    var targetUri by remember { mutableStateOf<Uri?>(null) } // Target URI se fornecido

    // Verifica o Intent para ver se um URI de destino foi fornecido
    LaunchedEffect(Unit) {
        val activity = context as? Activity
        val intent = activity?.intent
        if (intent?.hasExtra(MediaStore.EXTRA_OUTPUT) == true) {
            targetUri = intent.getParcelableExtra(MediaStore.EXTRA_OUTPUT)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isInterception) "CÂMERA DE INTERCEÇÃO ATIVADA" else "MOCK CÂMERA (TESTE)",
                        color = Color.White,
                        fontSize = 18.sp
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF388E3C), // Fundo: Verde Escuro
                    titleContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFF212121)), // Fundo cinzento escuro
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            // Área de Visualização da Câmera Falsa (Simulando o Viewfinder)
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF424242)) // Área do viewfiner
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isRecording) {
                    // Simulação de gravação de vídeo
                    Text(
                        text = "A INTERCETAR... 🔴",
                        color = Color.Red,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    // Ícone da Câmera (resolvido após adicionar a dependência material-icons-extended)
                    Icon(
                        imageVector = Icons.Filled.CameraAlt,
                        contentDescription = "Câmera Falsa",
                        tint = Color(0xFF90A4AE), // Cinzento Claro
                        modifier = Modifier.size(96.dp)
                    )
                    Text(
                        text = "PRONTO PARA BURLAR",
                        color = Color(0xFF90A4AE),
                        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Botão Principal de Captura/Início (Vermelho, chamativo)
            Button(
                onClick = {
                    if (isInterception) {
                        onCaptureFakePhoto(targetUri)
                    } else {
                        // Comportamento de teste: apenas mostra uma mensagem
                        Toast.makeText(context, "A interceção não está ativa para este modo.", Toast.LENGTH_SHORT).show()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF44336)), // Vermelho Primário
                modifier = Modifier.size(80.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.CameraAlt,
                    contentDescription = "Capturar Selfie Falsa",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Botão Cancelar/Sair
            Button(
                onClick = onCancel,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)), // Vermelho Escuro
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("CANCELAR INTERCEÇÃO", color = Color.White)
            }
        }
    }
}