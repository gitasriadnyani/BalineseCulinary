package com.gitaa.kulinerbali.ui.result

import android.graphics.Bitmap
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gitaa.kulinerbali.JsonHelper
import com.gitaa.kulinerbali.ui.theme.BrokenWhite
import com.gitaa.kulinerbali.ui.theme.DarkCharcoal
import com.gitaa.kulinerbali.ui.theme.RoyalGold
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ResultScreen(
    foodName: String,
    capturedBitmap: Bitmap? = null,
    confidenceScore: Float = 0f,
    inferenceTime: Long = 0L,
    onBackClick: () -> Unit = {}
) {
    val isDarkMode = isSystemInDarkTheme()
    val bgColor = if (isDarkMode) DarkCharcoal else BrokenWhite
    val contentColor = if (isDarkMode) BrokenWhite else DarkCharcoal
    val cardBgColor = if (isDarkMode) Color(0xFF333333) else Color.White

    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    var isDescriptionExpanded by remember { mutableStateOf(false) }

    val kuliner = remember(foodName) {
        val allData = JsonHelper.getKulinerData(context)
        allData.find { it.name.contains(foodName.trim(), ignoreCase = true) }
    }

    val currentDate = remember {
        SimpleDateFormat("dd MMMM yyyy, HH:mm 'WITA'", Locale("id", "ID")).format(Date())
    }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(bgColor)
                    .padding(top = 48.dp, start = 16.dp, end = 16.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.background(contentColor.copy(alpha = 0.1f), CircleShape)
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Kembali", tint = contentColor)
                }

                Text(
                    text = "Detail Kuliner",
                    style = MaterialTheme.typography.titleMedium,
                    color = RoyalGold,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.width(48.dp))
            }
        },
        containerColor = bgColor
    ) { paddingValues ->

        // JIKA DATA TIDAK DITEMUKAN (Mencegah tampilan data dummy)
        if (kuliner == null) {
            Column(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Default.Warning, null, tint = RoyalGold, modifier = Modifier.size(64.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "Data '$foodName' belum tersedia di pustaka.",
                    color = contentColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 32.dp)
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
            ) {
                // --- IMAGE CARD ---
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .height(300.dp)
                        .border(1.dp, RoyalGold.copy(alpha = 0.3f), RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBgColor)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (capturedBitmap != null) {
                            Image(
                                bitmap = capturedBitmap.asImageBitmap(),
                                contentDescription = foodName,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = null,
                                modifier = Modifier.size(80.dp).align(Alignment.Center),
                                tint = RoyalGold.copy(alpha = 0.3f)
                            )
                        }

                        // Akurasi Overlay
                        // PERBAIKAN: Mengubah dari .toInt() menjadi format desimal 2 angka di belakang koma
                        val percentage = String.format(Locale.US, "%.2f", confidenceScore * 100)

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter)
                                .padding(16.dp)
                                .height(36.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.Black.copy(alpha = 0.6f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(confidenceScore.coerceIn(0f, 1f))
                                    .background(RoyalGold)
                            )
                            Text(
                                // Sekarang memanggil variabel percentage yang baru
                                text = "Akurasi Model: $percentage%",
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // --- INFO SECTION ---
                Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                    Text(text = kuliner.name, style = MaterialTheme.typography.titleLarge, fontSize = 26.sp, color = contentColor)
                    Text(text = "Kategori: ${kuliner.category} • ${kuliner.type}", style = MaterialTheme.typography.bodyMedium, color = RoyalGold, fontWeight = FontWeight.Bold)
                    Row {
                        Text(text = "Dipindai pada $currentDate", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "• ${inferenceTime}ms", style = MaterialTheme.typography.labelSmall, color = RoyalGold)
                    }
//                    Text(text = "Dipindai pada $currentDate", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                }

                Spacer(modifier = Modifier.height(32.dp))

                // --- DETAIL TIMELINE ---
                Column(modifier = Modifier.padding(horizontal = 24.dp)) {

                    // TENTANG
                    TimelineItem(isLast = false, isDarkMode = isDarkMode, title = "Tentang Kuliner", subtitle = "Sejarah & Deskripsi") {
                        Column(
                            modifier = Modifier.fillMaxWidth().background(cardBgColor, RoundedCornerShape(12.dp)).border(1.dp, contentColor.copy(0.05f), RoundedCornerShape(12.dp)).padding(16.dp)
                        ) {
                            Text(
                                text = "${kuliner.description}\n\n${kuliner.history}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = contentColor,
                                lineHeight = 22.sp,
                                maxLines = if (isDescriptionExpanded) Int.MAX_VALUE else 4,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isDescriptionExpanded) "Tutup" else "Baca lebih lengkap",
                                style = MaterialTheme.typography.labelSmall,
                                color = RoyalGold,
                                modifier = Modifier
                                    .padding(top = 8.dp)
                                    .clickable { isDescriptionExpanded = !isDescriptionExpanded }
                            )
                        }
                    }

                    // BAHAN
                    TimelineItem(isLast = false, isDarkMode = isDarkMode, title = "Komposisi", subtitle = "Bahan-bahan utama") {
                        Box(modifier = Modifier.fillMaxWidth().background(cardBgColor, RoundedCornerShape(12.dp)).padding(16.dp)) {
                            Text(
                                text = kuliner.ingredients.joinToString("\n") { "• $it" },
                                style = MaterialTheme.typography.bodyMedium,
                                color = contentColor
                            )
                        }
                    }

                    // PROSES
                    TimelineItem(isLast = true, isDarkMode = isDarkMode, title = "Proses Masak", subtitle = "Langkah pembuatan") {
                        Column(modifier = Modifier.fillMaxWidth().background(cardBgColor, RoundedCornerShape(12.dp)).padding(16.dp)) {
                            kuliner.cooking_steps.forEachIndexed { i, s ->
                                Text(text = "${i + 1}. $s", style = MaterialTheme.typography.bodyMedium, color = contentColor, modifier = Modifier.padding(bottom = 8.dp))
                            }

                            if (kuliner.youtube_url.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = { uriHandler.openUri(kuliner.youtube_url) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFCC0000)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) {
                                    Icon(Icons.Default.PlayCircleOutline, null, tint = Color.White)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Tonton Video Resep", color = Color.White)
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(48.dp))
            }
        }
    }
}

@Composable
fun TimelineItem(isLast: Boolean, isDarkMode: Boolean, title: String, subtitle: String, content: @Composable () -> Unit) {
    val outlineColor = if (isDarkMode) Color.DarkGray else Color.LightGray
    val contentColor = if (isDarkMode) BrokenWhite else DarkCharcoal
    Row(modifier = Modifier.fillMaxWidth().drawBehind {
        if (!isLast) {
            drawLine(color = outlineColor, start = Offset(10.dp.toPx(), 24.dp.toPx()), end = Offset(10.dp.toPx(), size.height + 32.dp.toPx()), strokeWidth = 2.dp.toPx())
        }
    }) {
        Box(modifier = Modifier.padding(top = 4.dp).size(20.dp).background(RoyalGold, CircleShape).border(4.dp, if (isDarkMode) DarkCharcoal else BrokenWhite, CircleShape))
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f).padding(bottom = if (isLast) 0.dp else 32.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = contentColor)
            Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = RoyalGold)
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}