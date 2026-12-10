package com.gitaa.kulinerbali.ui.gallery

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gitaa.kulinerbali.JsonHelper
import com.gitaa.kulinerbali.ui.theme.BrokenWhite
import com.gitaa.kulinerbali.ui.theme.DarkCharcoal
import com.gitaa.kulinerbali.ui.theme.RoyalGold

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun DetailScreen(
    kulinerId: String,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current

    val kuliner = remember {
        JsonHelper.getKulinerData(context).find { it.id == kulinerId }
    }

    val isDarkMode = isSystemInDarkTheme()
    val bgColor = if (isDarkMode) DarkCharcoal else BrokenWhite
    val contentColor = if (isDarkMode) BrokenWhite else DarkCharcoal

    // MENCARI FOTO DI FOLDER DRAWABLE SECARA OTOMATIS
    val imageList = remember(kuliner?.image_name) {
        val list = mutableListOf<Int>()
        if (kuliner != null && kuliner.image_name.isNotEmpty()) {
            // 1. Coba cari foto utama (contoh: img_ayam_betutu)
            val mainResId = context.resources.getIdentifier(kuliner.image_name, "drawable", context.packageName)
            if (mainResId != 0) list.add(mainResId)

            // 2. Coba cari foto ke-2 dan ke-3 jika ada (contoh: img_ayam_betutu_2)
            var i = 2
            while (true) {
                val nextResId = context.resources.getIdentifier("${kuliner.image_name}_$i", "drawable", context.packageName)
                if (nextResId != 0) {
                    list.add(nextResId) // Kalau ketemu, masukkan ke daftar
                    i++ // Lanjut cek angka berikutnya (3, 4, 5...)
                } else {
                    break // Kalau tidak ketemu fotonya, hentikan pencarian!
                }
            }
        }
        list
    }

    // Tentukan jumlah halaman. Jika foto tidak ada, set jadi 1 untuk menampilkan ikon fastfood
    val pageCount = if (imageList.isNotEmpty()) imageList.size else 1
    val pagerState = rememberPagerState(pageCount = { pageCount })

    Scaffold(
        containerColor = bgColor
    ) { padding ->
        if (kuliner != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                // --- SECTION FOTO GESER ---
                Box(modifier = Modifier.fillMaxWidth().height(350.dp)) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize()
                    ) { page ->

                        // JIKA FOTO DITEMUKAN: Tampilkan Gambarnya
                        if (imageList.isNotEmpty()) {
                            androidx.compose.foundation.Image(
                                painter = androidx.compose.ui.res.painterResource(id = imageList[page]),
                                contentDescription = "Foto ${kuliner.name}",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop // Biar pas layar
                            )
                        }
                        // JIKA FOTO BELUM ADA: Tampilkan Placeholder Ikon
                        else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(RoyalGold.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Fastfood,
                                    contentDescription = null,
                                    modifier = Modifier.size(100.dp),
                                    tint = RoyalGold
                                )
                            }
                        }
                    }

                    // Tombol Kembali (Floating di atas foto)
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .padding(top = 48.dp, start = 16.dp)
                            .background(Color.Black.copy(alpha = 0.4f), CircleShape)
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }

                    // Titik Indikator Geser (Hanya muncul jika foto lebih dari 1)
                    if (pageCount > 1) {
                        Row(
                            Modifier.height(50.dp).fillMaxWidth().align(Alignment.BottomCenter),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            repeat(pageCount) { iteration ->
                                val color = if (pagerState.currentPage == iteration) RoyalGold else Color.LightGray.copy(alpha = 0.8f)
                                Box(
                                    modifier = Modifier
                                        .padding(4.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                        .size(8.dp)
                                )
                            }
                        }
                    }
                }

                // --- SECTION KONTEN ---
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = kuliner.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = contentColor
                    )
                    Text(
                        text = "${kuliner.category} • ${kuliner.type}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = RoyalGold,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    DetailInfoSection("Deskripsi", kuliner.description, contentColor)
                    DetailInfoSection("Sejarah", kuliner.history, contentColor)

//                    if (kuliner.ingredients.isNotEmpty()) {
//                        DetailInfoSection("Bahan-Bahan", kuliner.ingredients.joinToString("\n• ") { it }, contentColor)
//                    }
                    if (kuliner.ingredients.isNotEmpty()) {
                        // Tambahkan "• " secara manual di awal string
                        val ingredientsText = "• " + kuliner.ingredients.joinToString("\n• ") { it }

                        DetailInfoSection(
                            title = "Bahan-Bahan",
                            content = ingredientsText,
                            textColor = contentColor
                        )
                    }

                    if (kuliner.cooking_steps.isNotEmpty()) {
                        val stepsText = kuliner.cooking_steps.mapIndexed { index, step -> "${index + 1}. $step" }.joinToString("\n\n")
                        DetailInfoSection("Cara Pembuatan", stepsText, contentColor)
                    }

                    // --- SECTION REFERENSI & LINK ---
                    if (kuliner.reference_url.isNotEmpty() || kuliner.youtube_url.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Informasi Lebih Lengkap",
                            style = MaterialTheme.typography.titleMedium,
                            color = contentColor
                        )
                        Divider(modifier = Modifier.padding(vertical = 8.dp), color = RoyalGold.copy(alpha = 0.3f))

                        if (kuliner.reference_url.isNotEmpty()) {
                            OutlinedButton(
                                onClick = { uriHandler.openUri(kuliner.reference_url) },
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = contentColor),
                                border = BorderStroke(1.dp, RoyalGold)
                            ) {
                                Icon(Icons.Default.Link, contentDescription = "Link", tint = RoyalGold)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Baca Artikel Referensi")
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        if (kuliner.youtube_url.isNotEmpty()) {
                            Button(
                                onClick = { uriHandler.openUri(kuliner.youtube_url) },
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFCC0000))
                            ) {
                                Icon(Icons.Default.PlayCircleOutline, contentDescription = "YouTube", tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Tonton Video Resep", color = Color.White)
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun DetailInfoSection(title: String, content: String, textColor: Color) {
    Column(modifier = Modifier.padding(bottom = 20.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = textColor
        )
        Divider(modifier = Modifier.padding(vertical = 8.dp), color = RoyalGold.copy(alpha = 0.3f))
        Text(
            text = content,
            style = MaterialTheme.typography.bodyMedium,
            lineHeight = 22.sp,
            color = textColor.copy(alpha = 0.8f)
        )
    }
}
