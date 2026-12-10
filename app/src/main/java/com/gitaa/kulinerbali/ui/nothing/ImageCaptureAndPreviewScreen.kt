package com.gitaa.kulinerbali.ui.camera

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gitaa.kulinerbali.ui.theme.TAKulinerBaliTheme
import com.gitaa.kulinerbali.ui.theme.RoyalGold
import com.gitaa.kulinerbali.R
import java.io.InputStream


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImageCaptureAndPreviewScreen(
    capturedImageUri: Uri?, // URI dari foto yang baru diambil
    onBackToCameraClick: () -> Unit, // Kembali untuk ambil foto ulang
    onConfirmCaptureClick: (Bitmap) -> Unit // Konfirmasi area dalam kotak (kirim ke CNN)
) {
    val context = LocalContext.current
    val density = LocalDensity.current

    // State untuk menyimpan bitmap asli dan bitmap hasil crop
    var originalBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var croppedBitmap by remember { mutableStateOf<Bitmap?>(null) }

    // Memuat bitmap asli dari URI saat screen dibuka
    LaunchedEffect(capturedImageUri) {
        if (capturedImageUri != null) {
            try {
                val inputStream: InputStream? = context.contentResolver.openInputStream(capturedImageUri)
                if (inputStream != null) {
                    originalBitmap = BitmapFactory.decodeStream(inputStream)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Tampilan Mode Gelap (selalu gelap karena mode kamera/foto)
    val bgColor = Color.Black
    val overlayButtonBg = Color(0xFF242424).copy(alpha = 0.8f) // DarkCharcoal semi-transparan
    val contentColor = Color.White

    // Teks instruksi di panel bawah (adaptif)
    val instructionText = if (croppedBitmap != null) {
        "Hasil foto presisi. Klik '✓' untuk klasifikasi."
    } else {
        "Posisikan makanan tepat di tengah kotak emas."
    }

    Scaffold(
        containerColor = bgColor,
        topBar = {
            // Top Bar melayang di atas foto
            TopAppBar(
                title = {
                    Surface(
                        color = overlayButtonBg,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.padding(start = 16.dp)
                    ) {
                        Text(
                            text = "Image Preview", // Teks dari design baru
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = RoyalGold
                            ),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                },
                navigationIcon = {
                    // Tombol Kembali
                    IconButton(
                        onClick = onBackToCameraClick,
                        modifier = Modifier
                            .padding(start = 16.dp)
                            .background(overlayButtonBg, CircleShape)
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali", tint = contentColor)
                    }
                },
                actions = {
                    // Tombol Checkmark (Konfirmasi)
                    IconButton(
                        onClick = {
                            if (croppedBitmap != null) {
                                // Jika sudah di-crop, langsung kirim hasil crop
                                onConfirmCaptureClick(croppedBitmap!!)
                            } else if (originalBitmap != null) {
                                // Jika belum di-crop, lakukan auto-crop dulu (safety fall-back)
                                val autoCropped = performAutoCrop(
                                    bitmap = originalBitmap!!,
                                    density = density
                                )
                                onConfirmCaptureClick(autoCropped)
                            }
                        },
                        modifier = Modifier
                            .padding(end = 16.dp)
                            .background(RoyalGold, CircleShape) // Tombol Checkmark warna Emas
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Klasifikasi",
                            tint = Color.Black // Ikon Check warna Hitam agar kontras
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            // 1. Gambar Asli (Preview Full)
            if (originalBitmap != null) {
                Image(
                    bitmap = originalBitmap!!.asImageBitmap(),
                    contentDescription = "Preview Foto",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop // PENTING: Crop agar memenuhi layar
                )
            }

            // 2. Overlay Canvas: Membuat area gelap transparan dan lubang kotak presisi
            Canvas(modifier = Modifier.fillMaxSize()) {
                val canvasWidth = size.width
                val canvasHeight = size.height

                // Ukuran kotak presisi 280dp (disesuaikan agar pas di layar)
                val boxSizePx = with(density) { 280.dp.toPx() }

                val left = (canvasWidth - boxSizePx) / 2
                // Geser sedikit ke atas agar komposisi pas
                val top = (canvasHeight - boxSizePx) / 2 - 40.dp.toPx()

                // Membuat area gelap di luar kotak
                val rectPath = Path().apply {
                    addRect(Rect(0f, 0f, canvasWidth, canvasHeight))
                }
                val holePath = Path().apply {
                    addRect(Rect(left, top, left + boxSizePx, top + boxSizePx))
                }

                // Difference Operation: Gambar semua KECUALI bagian lubang
                val finalPath = Path.combine(PathOperation.Difference, rectPath, holePath)

                drawPath(finalPath, color = Color.Black.copy(alpha = 0.7f))

                // Gambar border kotak presisi warna RoyalGold
                drawRect(
                    color = RoyalGold,
                    topLeft = androidx.compose.ui.geometry.Offset(left, top),
                    size = Size(boxSizePx, boxSizePx),
                    style = Stroke(width = 3.dp.toPx()) // Border agak tebal
                )
            }

            // 3. Panel Bawah (Teks Instruksi)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(
                        color = Color(0xFF242424).copy(alpha = 0.95f), // Panel gelap
                        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                    )
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = instructionText,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = contentColor.copy(alpha = 0.8f),
                        fontSize = 18.sp
                    )
                )
            }
        }
    }
}

/**
 * Fungsi pembantu untuk melakukan pemotongan otomatis area tengah secara presisi.
 */
fun performAutoCrop(
    bitmap: Bitmap,
    density: androidx.compose.ui.unit.Density
): Bitmap {
    val width = bitmap.width
    val height = bitmap.height

    // Tentukan ukuran kotak berdasarkan sisi terpendek bitmap (agar tidak distorsi)
    val boxSize = if (width > height) height else width

    val left = (width - boxSize) / 2
    val top = (height - boxSize) / 2

    // Potong bitmap asli
    val croppedBitmap = Bitmap.createBitmap(bitmap, left, top, boxSize, boxSize)

    // Resize langsung ke 224x224 untuk input model CNN
    return Bitmap.createScaledBitmap(croppedBitmap, 224, 224, true)
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ImageCaptureAndPreviewScreenPreview() {
    TAKulinerBaliTheme {
        ImageCaptureAndPreviewScreen(
            capturedImageUri = null,
            onBackToCameraClick = {},
            onConfirmCaptureClick = {}
        )
    }
}