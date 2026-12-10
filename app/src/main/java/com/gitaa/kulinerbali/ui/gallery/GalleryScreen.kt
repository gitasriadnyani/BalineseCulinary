package com.gitaa.kulinerbali.ui.gallery

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gitaa.kulinerbali.JsonHelper
import com.gitaa.kulinerbali.Kuliner
import com.gitaa.kulinerbali.ui.theme.BrokenWhite
import com.gitaa.kulinerbali.ui.theme.DarkCharcoal
import com.gitaa.kulinerbali.ui.theme.RoyalGold
import com.gitaa.kulinerbali.ui.theme.TAKulinerBaliTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryScreen(
    onBackClick: () -> Unit = {},
    onItemClick: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val culinaryData = remember { JsonHelper.getKulinerData(context) }
    val isDarkMode = isSystemInDarkTheme()
    val bgColor = if (isDarkMode) DarkCharcoal else BrokenWhite
    val topBarBgColor = if (isDarkMode) Color.Black else DarkCharcoal

    // STATE UNTUK EKSPANSI (Satu Layar)
    var expandedGrandParent by rememberSaveable { mutableStateOf<String?>(null) }
    var expandedParent by rememberSaveable { mutableStateOf<String?>(null) }

    // Tombol back fisik/gesture akan menutup folder satu per satu
    BackHandler(enabled = expandedGrandParent != null) {
        if (expandedParent != null) {
            expandedParent = null
        } else {
            expandedGrandParent = null
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Pustaka Kuliner",
                        style = MaterialTheme.typography.titleLarge,
                        color = RoyalGold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali", tint = RoyalGold)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = topBarBgColor)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(bgColor)
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // LEVEL 1: Kategori Utama (A-Z)
            val grandParents = listOf("Makanan", "Minuman", "Jajanan").sorted()

            grandParents.forEach { category ->
                item {
                    FolderCard(
                        title = category,
                        subtitle = "Jelajahi kategori ${category.lowercase()}",
                        isDarkMode = isDarkMode,
                        isExpanded = expandedGrandParent == category,
                        onClick = {
                            expandedGrandParent = if (expandedGrandParent == category) null else category
                            expandedParent = null // Reset folder dalam jika kategori ditutup
                        }
                    )
                }

                // LEVEL 2: Isi di dalam kategori (Folder Tipe vs Item Tunggal)
                item {
                    AnimatedVisibility(visible = expandedGrandParent == category) {
                        Column(
                            modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val filteredData = culinaryData.filter { it.category.equals(category, ignoreCase = true) }
                            val groups = filteredData.groupBy { it.type }

                            // URUTAN: Folder A-Z baru File A-Z
                            val folderTypes = groups.keys.filter { (groups[it]?.size ?: 0) > 1 }.sorted()
                            val fileTypes = groups.keys.filter { (groups[it]?.size ?: 0) == 1 }.sorted()
                            val finalSortedTypes = folderTypes + fileTypes

                            finalSortedTypes.forEach { type ->
                                val itemsInType = groups[type] ?: emptyList()

                                if (itemsInType.size > 1) {
                                    // TAMPILKAN SEBAGAI FOLDER (Expandable)
                                    FolderCard(
                                        title = type,
                                        subtitle = "${itemsInType.size} Varian Tersedia",
                                        isDarkMode = isDarkMode,
                                        isExpanded = expandedParent == type,
                                        onClick = {
                                            expandedParent = if (expandedParent == type) null else type
                                        }
                                    )

                                    // LEVEL 3: Isi di dalam folder Tipe (A-Z)
                                    AnimatedVisibility(visible = expandedParent == type) {
                                        Column(
                                            modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            itemsInType.sortedBy { it.name }.forEach { item ->
                                                CulinaryCard(item, isDarkMode) { onItemClick(item.id) }
                                            }
                                        }
                                    }
                                } else {
                                    // TAMPILKAN SEBAGAI ITEM TUNGGAL
                                    CulinaryCard(itemsInType.first(), isDarkMode) { onItemClick(itemsInType.first().id) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FolderCard(
    title: String,
    subtitle: String,
    isDarkMode: Boolean,
    isExpanded: Boolean,
    onClick: () -> Unit
) {
    val cardBg = if (isDarkMode) Color(0xFF333333) else Color.White
    val textColor = if (isDarkMode) Color(0xFFFDFBF7) else Color(0xFF242424)
    val RoyalGold = Color(0xFFD4AF37)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(RoyalGold.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Folder, null, tint = RoyalGold, modifier = Modifier.size(28.dp))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(text = title, style = MaterialTheme.typography.titleMedium, color = textColor)
                    Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                }
            }

            // ROTASI CHEVRON: 0 derajat (kanan) ke 90 derajat (bawah)
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Color.Gray,
                modifier = Modifier.graphicsLayer(
                    rotationZ = if (isExpanded) 90f else 0f
                )
            )
        }
    }
}

@Composable
fun CulinaryCard(item: Kuliner, isDarkMode: Boolean, onClick: () -> Unit) {
    val cardBg = if (isDarkMode) Color(0xFF333333) else Color.White
    val textColor = if (isDarkMode) Color(0xFFFDFBF7) else Color(0xFF242424)
    val iconBg = if (isDarkMode) Color(0xFF242424) else Color(0xFFFDFBF7)
    val RoyalGold = Color(0xFFD4AF37)
    val context = LocalContext.current

    val imageResId = remember(item.image_name) {
        context.resources.getIdentifier(item.image_name, "drawable", context.packageName)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(80.dp).clip(RoundedCornerShape(12.dp)).background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                if (imageResId != 0) {
                    androidx.compose.foundation.Image(
                        painter = androidx.compose.ui.res.painterResource(id = imageResId),
                        contentDescription = item.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                    )
                } else {
                    Icon(Icons.Default.Fastfood, null, tint = RoyalGold, modifier = Modifier.size(32.dp))
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = item.name, style = MaterialTheme.typography.titleMedium, color = textColor)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = textColor.copy(alpha = 0.8f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun GalleryScreenPreview() {
    TAKulinerBaliTheme {
        GalleryScreen()
    }
}