package com.gitaa.kulinerbali.ui.camera

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.* // IMPORT PENTING UNTUK STATE DIALOG
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gitaa.kulinerbali.ui.theme.TAKulinerBaliTheme
import com.gitaa.kulinerbali.ui.theme.BrokenWhite
import com.gitaa.kulinerbali.ui.theme.DarkCharcoal
import com.gitaa.kulinerbali.ui.theme.RoyalGold

@Composable
fun ImagePreviewScreen(
    onBackClick: () -> Unit = {},
    onCancelClick: () -> Unit = {},
    onConfirmClick: () -> Unit = {}
) {
    // 1. Deteksi Tema Sistem (Mode Gelap/Terang)
    val isDarkMode = isSystemInDarkTheme()
    val panelBgColor = if (isDarkMode) DarkCharcoal else BrokenWhite
    val contentColor = if (isDarkMode) BrokenWhite else DarkCharcoal
    val overlayButtonBg = if (isDarkMode) DarkCharcoal.copy(alpha = 0.6f) else BrokenWhite.copy(alpha = 0.8f)

    // 2. State untuk menampilkan Dialog Info
    var showInfoDialog by remember { mutableStateOf(false) }

    // Background utama layar berwarna gelap
    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {

        Column(modifier = Modifier.fillMaxSize()) {
            // --- AREA ATAS (Kamera / Preview Background) ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f) // Fleksibel mengisi sisa ruang atas
            ) {
                // Header: Tombol Back, Judul, & Info
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 48.dp, start = 16.dp, end = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.background(overlayButtonBg, CircleShape)
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali", tint = contentColor)
                    }

                    Surface(
                        color = overlayButtonBg,
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(
                            text = "Pratinjau Foto",
                            style = MaterialTheme.typography.titleMedium,
                            color = RoyalGold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }

                    // Tombol Info (Memicu pop-up)
                    IconButton(
                        onClick = { showInfoDialog = true },
                        modifier = Modifier.background(overlayButtonBg, CircleShape)
                    ) {
                        Icon(Icons.Default.Info, contentDescription = "Info", tint = contentColor)
                    }
                }

                // Frame setengah (Aksen desain)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 120.dp, bottom = 0.dp, start = 48.dp, end = 48.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 12f
                        val cornerLength = 120f
                        val cornerRadius = 40f

                        // Top Left
                        drawPath(
                            path = androidx.compose.ui.graphics.Path().apply {
                                moveTo(0f, cornerLength)
                                quadraticBezierTo(0f, 0f, cornerRadius, 0f)
                                lineTo(cornerLength, 0f)
                            },
                            color = RoyalGold,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )

                        // Top Right
                        drawPath(
                            path = androidx.compose.ui.graphics.Path().apply {
                                moveTo(size.width - cornerLength, 0f)
                                quadraticBezierTo(size.width, 0f, size.width, cornerRadius)
                                lineTo(size.width, cornerLength)
                            },
                            color = RoyalGold,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }
                }
            }

            // --- AREA BAWAH (Bottom Panel / Sheet) ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    // Background akan otomatis gelap/terang
                    .background(panelBgColor, RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                    .padding(vertical = 24.dp, horizontal = 24.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {

                    // Handle bar modern
                    Box(
                        modifier = Modifier
                            .width(48.dp)
                            .height(5.dp)
                            .background(Color.Gray.copy(alpha = 0.5f), CircleShape)
                            .padding(bottom = 16.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Teks Instruksi (Warna adaptif)
                    Text(
                        text = "Apakah foto sudah terlihat jelas?",
                        style = MaterialTheme.typography.bodyLarge,
                        color = contentColor,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Kotak Preview Gambar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f) // Buat kotak presisi (1:1)
                            .clip(RoundedCornerShape(16.dp))
                            .background(BrokenWhite) // Background foto tetap terang agar menonjol
                            .border(2.dp, RoyalGold.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Image,
                            contentDescription = "Preview Image",
                            modifier = Modifier.size(64.dp),
                            tint = RoyalGold.copy(alpha = 0.5f)
                        )
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    // Tombol aksi bawah (Batal & Lanjut)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Tombol Ulangi
                        OutlinedButton(
                            onClick = onCancelClick,
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .padding(end = 5.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = contentColor),
                            border = androidx.compose.foundation.BorderStroke(2.dp, RoyalGold)
                        ) {
                            Text(
                                text = "Ulangi",
                                style = MaterialTheme.typography.titleSmall
                            )
                        }

                        // Tombol Gunakan Foto
                        Button(
                            onClick = onConfirmClick,
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .padding(start = 5.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RoyalGold,
                                contentColor = DarkCharcoal // Teks tetap gelap agar kontras dengan emas
                            )
                        ) {
                            Text(
                                text = "Gunakan Foto",
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                    }
                }
            }
        }

        // --- TAMPILAN POP-UP INFORMASI (DIALOG) ---
        if (showInfoDialog) {
            AlertDialog(
                onDismissRequest = { showInfoDialog = false },
                containerColor = panelBgColor,
                title = {
                    Text(text = "Panduan Pratinjau", style = MaterialTheme.typography.titleLarge, color = RoyalGold)
                },
                text = {
                    Column {
                        Text("🔍 Cek Kualitas Foto", fontWeight = FontWeight.Bold, color = contentColor)
                        Text("Pastikan gambar tidak buram (blur) dan makanan terlihat utuh agar sistem dapat mengenalinya dengan akurat.", color = contentColor.copy(alpha = 0.8f))

                        Spacer(modifier = Modifier.height(16.dp))

                        Text("🎯 Fokus Utama", fontWeight = FontWeight.Bold, color = contentColor)
                        Text("Jika terdapat banyak benda di foto, pastikan makanan yang ingin dikenali berada tepat di tengah.", color = contentColor.copy(alpha = 0.8f))

                        Spacer(modifier = Modifier.height(16.dp))

                        Text("🔒 Keamanan Memori", fontWeight = FontWeight.Bold, color = contentColor)
                        Text("Foto ini hanya tersimpan sementara di memori sementara (RAM) perangkat Anda dan tidak akan memenuhi memori internal.", color = contentColor.copy(alpha = 0.8f))
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showInfoDialog = false }) {
                        Text("Paham", color = RoyalGold, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ImagePreviewScreenPreview() {
    TAKulinerBaliTheme {
        ImagePreviewScreen()
    }
}