package com.gitaa.kulinerbali.ui.camera

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gitaa.kulinerbali.JsonHelper
import com.gitaa.kulinerbali.ui.theme.BrokenWhite
import com.gitaa.kulinerbali.ui.theme.DarkCharcoal
import com.gitaa.kulinerbali.ui.theme.RoyalGold
import java.util.Locale

@Composable
fun QuickResultPreview(
    detectedName: String,
    capturedBitmap: Bitmap? = null,
    confidenceScore: Float = 0f,
    inferenceTime: Long = 0L,
    classificationTime: String = "",
    onCancelClick: () -> Unit = {},
    onReadMoreClick: () -> Unit = {}
) {
    val isDarkMode = isSystemInDarkTheme()
    val panelBgColor = if (isDarkMode) DarkCharcoal else BrokenWhite
    val contentColor = if (isDarkMode) BrokenWhite else DarkCharcoal
    val overlayButtonBg = if (isDarkMode) DarkCharcoal.copy(alpha = 0.6f) else BrokenWhite.copy(alpha = 0.8f)

    val context = LocalContext.current

    val kulinerDetail = remember(detectedName) {
        JsonHelper.getKulinerData(context).find {
            it.name.trim().equals(detectedName.trim(), ignoreCase = true)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        Column(modifier = Modifier.fillMaxSize()) {

            // HEADER
            Box(modifier = Modifier.fillMaxWidth().weight(0.35f)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 48.dp, start = 16.dp, end = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onCancelClick,
                        modifier = Modifier.background(overlayButtonBg, CircleShape)
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali", tint = contentColor)
                    }

                    Surface(color = overlayButtonBg, shape = RoundedCornerShape(20.dp)) {
                        Text(
                            text = "Hasil Identifikasi",
                            style = MaterialTheme.typography.titleMedium,
                            color = RoyalGold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                    Box(modifier = Modifier.size(48.dp))
                }
            }

            // PANEL BAWAH
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(panelBgColor, RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(modifier = Modifier.width(48.dp).height(5.dp).background(Color.Gray.copy(alpha = 0.3f), CircleShape))

                    Spacer(modifier = Modifier.height(20.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(24.dp))
                            .background(if(isDarkMode) Color.Black else Color.White)
                            .border(3.dp, RoyalGold, RoundedCornerShape(24.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (capturedBitmap != null) {
                            Image(
                                bitmap = capturedBitmap.asImageBitmap(),
                                contentDescription = "Captured Food",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(imageVector = Icons.Default.Image, contentDescription = null, modifier = Modifier.size(80.dp), tint = RoyalGold.copy(alpha = 0.3f))
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    val percentage = String.format(Locale.US, "%.2f", confidenceScore * 100)

                    Surface(
                        color = RoyalGold.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "Tingkat Keyakinan: $percentage%",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            color = RoyalGold,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Terdeteksi Sebagai:",
                        style = MaterialTheme.typography.bodySmall,
                        color = contentColor.copy(alpha = 0.6f)
                    )

                    Text(
                        text = kulinerDetail?.name ?: detectedName,
                        style = MaterialTheme.typography.headlineMedium,
                        color = RoyalGold,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "Waktu: $classificationTime (${inferenceTime}ms)",
                        style = MaterialTheme.typography.labelSmall,
                        color = contentColor.copy(alpha = 0.4f)
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    Button(
                        onClick = {
                            val finalName = kulinerDetail?.name ?: detectedName
                            onReadMoreClick()
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = DarkCharcoal)
                    ) {
                        Text(text = "Baca Lebih Lanjut", fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = onCancelClick,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, RoyalGold),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = contentColor)
                    ) {
                        Text(text = "Ambil Foto Ulang")
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}