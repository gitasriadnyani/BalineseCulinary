package com.gitaa.kulinerbali.ui.camera

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageProxy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.gitaa.kulinerbali.ui.theme.RoyalGold
import com.gitaa.kulinerbali.ui.theme.BrokenWhite
import com.gitaa.kulinerbali.ui.theme.DarkCharcoal
import java.util.concurrent.Executors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraScreen(
    onBackClick: () -> Unit = {},
    onCaptureClick: (Bitmap) -> Unit,
    onGalleryClick: () -> Unit = {},
    isBackCamera: Boolean = true,
    onSwitchCameraClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isDarkMode = isSystemInDarkTheme()

    val panelBgColor = if (isDarkMode) DarkCharcoal else BrokenWhite
    val contentColor = if (isDarkMode) BrokenWhite else DarkCharcoal
    val overlayButtonBg = if (isDarkMode) DarkCharcoal.copy(alpha = 0.7f) else BrokenWhite.copy(alpha = 0.8f)

    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    val imageCapture = remember { ImageCapture.Builder().build() }
//  val previewView = remember { PreviewView(context) }
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FIT_CENTER
        }
    }
    var lensFacing by remember { mutableStateOf(CameraSelector.LENS_FACING_BACK) } // State Lensa
    var showInfoDialog by remember { mutableStateOf(false) }

    LaunchedEffect(lensFacing) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()
            val preview = androidx.camera.core.Preview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }

            val cameraSelector = CameraSelector.Builder()
                .requireLensFacing(lensFacing)
                .build()

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    cameraSelector,
                    preview,
                    imageCapture
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }, ContextCompat.getMainExecutor(context))
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {

        AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())

        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasWidth = size.width
            val canvasHeight = size.height
            val boxSizePx = 300.dp.toPx()

            val left = (canvasWidth - boxSizePx) / 2
            val top = (canvasHeight - boxSizePx) / 2 - 60.dp.toPx()

            val rectPath = Path().apply { addRect(Rect(0f, 0f, canvasWidth, canvasHeight)) }
            val holePath = Path().apply { addRect(Rect(left, top, left + boxSizePx, top + boxSizePx)) }
            val finalPath = Path.combine(PathOperation.Difference, rectPath, holePath)

            drawPath(finalPath, color = Color.Black.copy(alpha = 0.7f))

            drawRect(
                color = RoyalGold,
                topLeft = Offset(left, top),
                size = Size(boxSizePx, boxSizePx),
                style = Stroke(width = 2.dp.toPx())
            )
        }

        // HEADER
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 48.dp, start = 16.dp, end = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.background(overlayButtonBg, CircleShape)
            ) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Kembali", tint = contentColor)
            }

            Surface(color = overlayButtonBg, shape = RoundedCornerShape(20.dp)) {
                Text(
                    text = "Pindai Kuliner",
                    style = MaterialTheme.typography.titleMedium,
                    color = RoyalGold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            IconButton(
                onClick = { showInfoDialog = true },
                modifier = Modifier.background(overlayButtonBg, CircleShape)
            ) {
                Icon(Icons.Default.Info, contentDescription = "Info", tint = contentColor)
            }
        }

        // BOTTOM PANEL
        Box(
            modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter)
                .background(panelBgColor, RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                .padding(top = 24.dp, bottom = 40.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Posisikan kuliner di dalam bingkai",
                    style = MaterialTheme.typography.bodyMedium,
                    color = contentColor.copy(alpha = 0.6f),
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    IconButton(
                        onClick = onGalleryClick,
                        modifier = Modifier.size(56.dp).clip(CircleShape).background(contentColor.copy(alpha = 0.05f))
                    ) {
                        Icon(Icons.Default.PhotoLibrary, "Galeri", tint = RoyalGold, modifier = Modifier.size(28.dp))
                    }


                    Box(
                        modifier = Modifier.size(84.dp).border(4.dp, RoyalGold, CircleShape).padding(6.dp)
                            .clip(CircleShape).background(contentColor)

                            .clickable {
                                imageCapture.takePicture(
                                    cameraExecutor,
                                    object : ImageCapture.OnImageCapturedCallback() {
                                        override fun onCaptureSuccess(image: ImageProxy) {
                                            val bitmap = image.toBitmap(lensFacing)
                                            onCaptureClick(bitmap)
                                            image.close()
                                        }
                                    }
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.CameraAlt, "Ambil Foto", tint = panelBgColor, modifier = Modifier.size(36.dp))
                    }


                    IconButton(
                        onClick = {
                            lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) {
                                CameraSelector.LENS_FACING_FRONT
                            } else {
                                CameraSelector.LENS_FACING_BACK
                            }
                            onSwitchCameraClick()
                        },
                        modifier = Modifier.size(56.dp).clip(CircleShape).background(contentColor.copy(alpha = 0.05f))
                    ) {
                        Icon(Icons.Default.Cameraswitch, "Ganti Kamera", tint = RoyalGold, modifier = Modifier.size(28.dp))
                    }
                }
            }
        }
    }

    if (showInfoDialog) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            confirmButton = {
                TextButton(onClick = { showInfoDialog = false }) { Text("OK", color = RoyalGold) }
            },
            title = { Text("Informasi", color = RoyalGold) },
            text = { Text("Arahkan kamera ke kuliner Bali. Sistem akan otomatis memotret dan mengidentifikasi makanan di dalam kotak.") }
        )
    }
}

fun ImageProxy.toBitmap(lensFacing: Int): Bitmap {
    val buffer = planes[0].buffer
    val bytes = ByteArray(buffer.remaining())
    buffer.get(bytes)
    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)

    val matrix = android.graphics.Matrix()


    matrix.postRotate(imageInfo.rotationDegrees.toFloat())


    if (lensFacing == CameraSelector.LENS_FACING_FRONT) {
        matrix.postScale(-1f, 1f, bitmap.width / 2f, bitmap.height / 2f)
    }


    val rotatedBitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)

    return rotatedBitmap
}