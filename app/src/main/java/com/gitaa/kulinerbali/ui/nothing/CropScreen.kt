package com.gitaa.kulinerbali.ui.camera

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme // IMPORT PENTING
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gitaa.kulinerbali.ui.theme.TAKulinerBaliTheme
import com.gitaa.kulinerbali.ui.theme.BrokenWhite
import com.gitaa.kulinerbali.ui.theme.DarkCharcoal
import com.gitaa.kulinerbali.ui.theme.RoyalGold

@Composable
fun CropScreen(
    onBackClick: () -> Unit = {},
    onDoneClick: () -> Unit = {},
    onCropClick: () -> Unit = {},
    onRotateClick: () -> Unit = {},
    onFocusClick: () -> Unit = {}
) {

    // 1. Deteksi Tema Sistem (Mode Gelap/Terang)
    val isDarkMode = isSystemInDarkTheme()
    val panelBgColor = if (isDarkMode) DarkCharcoal else BrokenWhite
    val contentColor = if (isDarkMode) BrokenWhite else DarkCharcoal
    val overlayButtonBg = if (isDarkMode) DarkCharcoal.copy(alpha = 0.6f) else BrokenWhite.copy(alpha = 0.8f)

    // Background utama layar sengaja dibuat HITAM layaknya layar editor foto profesional
    Column(modifier = Modifier.fillMaxSize().background(Color.Black)) {

        // --- AREA ATAS & TENGAH (Header & Area Crop) ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f) // Fleksibel mengisi sisa ruang
        ) {
            // Header: Tombol Back, Judul, & Tombol Centang
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 48.dp, start = 16.dp, end = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Tombol Back
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.background(overlayButtonBg, CircleShape)
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Kembali", tint = contentColor)
                }

                // Mengganti garis dummy dengan Teks Judul
                Surface(
                    color = overlayButtonBg,
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = "Edit Foto",
                        style = MaterialTheme.typography.titleMedium,
                        color = RoyalGold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }

                // Tombol Selesai (Centang)
                IconButton(
                    onClick = onDoneClick,
                    modifier = Modifier.background(RoyalGold, CircleShape) // Background emas agar menonjol
                ) {
                    Icon(Icons.Default.Check, contentDescription = "Selesai", tint = DarkCharcoal)
                }
            }

            // Area Image & Crop Grid (Di tengah layar)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 100.dp, bottom = 32.dp, start = 32.dp, end = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                // Container Foto (Nantinya tempat foto asli dimuat)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f) // Bentuk kotak 1:1
                        .background(BrokenWhite)
                        .border(2.dp, RoyalGold, RoundedCornerShape(8.dp))
                        .clip(RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    // Placeholder Ikon sebelum ada foto
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = "Gambar",
                        modifier = Modifier.size(64.dp),
                        tint = RoyalGold.copy(alpha = 0.5f)
                    )

                    // Grid Garis 3x3 (Rule of Thirds) transparan di atas foto
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 2f
                        val gridColor = Color.White.copy(alpha = 0.7f) // Warna garis grid putih semi-transparan

                        // Garis Vertikal
                        val oneThirdWidth = size.width / 3
                        drawLine(
                            color = gridColor,
                            start = Offset(oneThirdWidth, 0f),
                            end = Offset(oneThirdWidth, size.height),
                            strokeWidth = strokeWidth
                        )
                        drawLine(
                            color = gridColor,
                            start = Offset(oneThirdWidth * 2, 0f),
                            end = Offset(oneThirdWidth * 2, size.height),
                            strokeWidth = strokeWidth
                        )

                        // Garis Horizontal
                        val oneThirdHeight = size.height / 3
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, oneThirdHeight),
                            end = Offset(size.width, oneThirdHeight),
                            strokeWidth = strokeWidth
                        )
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, oneThirdHeight * 2),
                            end = Offset(size.width, oneThirdHeight * 2),
                            strokeWidth = strokeWidth
                        )
                    }
                }
            }
        }

        // --- AREA BAWAH (Bottom Panel / Sheet) ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                // Background adaptif terang/gelap
                .background(panelBgColor, RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                .padding(vertical = 24.dp, horizontal = 24.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {

                // Handle bar modern (Pil abu-abu)
                Box(
                    modifier = Modifier
                        .width(48.dp)
                        .height(5.dp)
                        .background(Color.Gray.copy(alpha = 0.5f), CircleShape)
                        .padding(bottom = 16.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Bagian aksi Tombol Editing
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp, horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Tombol Crop (Aktif/Emas)
                    IconButton(
                        onClick = onCropClick,
                        modifier = Modifier
                            .size(56.dp)
                            .background(RoyalGold.copy(alpha = 0.2f), CircleShape)
                    ) {
                        Icon(Icons.Default.Crop, "Crop", tint = RoyalGold, modifier = Modifier.size(28.dp))
                    }

                    // Tombol Rotate
                    IconButton(
                        onClick = onRotateClick,
                        modifier = Modifier
                            .size(56.dp)
                            .background(contentColor.copy(alpha = 0.05f), CircleShape)
                    ) {
                        Icon(Icons.Default.Refresh, "Rotate", tint = contentColor, modifier = Modifier.size(28.dp))
                    }

                    // Tombol Focus
                    IconButton(
                        onClick = onFocusClick,
                        modifier = Modifier
                            .size(56.dp)
                            .background(contentColor.copy(alpha = 0.05f), CircleShape)
                    ) {
                        Icon(Icons.Default.CenterFocusStrong, "Focus", tint = contentColor, modifier = Modifier.size(28.dp))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun CropScreenPreview() {
    TAKulinerBaliTheme {
        CropScreen()
    }
}