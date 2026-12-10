@file:Suppress("DEPRECATION")

package com.gitaa.kulinerbali

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.gitaa.kulinerbali.ui.camera.CameraScreen
import com.gitaa.kulinerbali.ui.camera.ImageClassifierHelper
import com.gitaa.kulinerbali.ui.camera.QuickResultPreview
import com.gitaa.kulinerbali.ui.gallery.DetailScreen
import com.gitaa.kulinerbali.ui.gallery.GalleryScreen
import com.gitaa.kulinerbali.ui.result.ResultScreen
import com.gitaa.kulinerbali.ui.theme.BrokenWhite
import com.gitaa.kulinerbali.ui.theme.DarkCharcoal
import com.gitaa.kulinerbali.ui.theme.RoyalGold
import com.gitaa.kulinerbali.ui.theme.TAKulinerBaliTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setContent {
            val isDarkMode = isSystemInDarkTheme()
            TAKulinerBaliTheme(darkTheme = isDarkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = if (isDarkMode) DarkCharcoal else BrokenWhite
                ) {
                    AppNavigation()
                }
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val activity = context as Activity
    val classifierHelper = remember { ImageClassifierHelper(context) }

    val coroutineScope = rememberCoroutineScope()

    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var currentConfidence by remember { mutableFloatStateOf(0f) }
    var currentTimestamp by remember { mutableStateOf("") }
    var isBackCamera by remember { mutableStateOf(true) }
    var inferenceTime by remember { mutableLongStateOf(0L) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            navController.navigate("camera")
        } else {
            Toast.makeText(context, "Izin kamera dibutuhkan", Toast.LENGTH_SHORT).show()
        }
    }


    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { it: Uri ->
            val bitmap = MediaStore.Images.Media.getBitmap(context.contentResolver, it)


            coroutineScope.launch {
                val result = classifierHelper.classify(bitmap)

                capturedBitmap = bitmap
                currentConfidence = classifierHelper.latestConfidence
                inferenceTime = classifierHelper.lastInferenceTime
                currentTimestamp = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())

                if (currentConfidence >= 0.5f && result != "Tidak Dikenali") {
                    navController.navigate("quick_result/$result")
                } else {
                    Toast.makeText(context, "Objek kurang jelas, pastikan itu kuliner Bali (Akurasinya baru ${(currentConfidence * 100).toInt()}%)", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            ClassificationScreen(
                onNavigateToCamera = {
                    val isGranted = ContextCompat.checkSelfPermission(
                        context, Manifest.permission.CAMERA
                    ) == PackageManager.PERMISSION_GRANTED
                    if (isGranted) navController.navigate("camera")
                    else permissionLauncher.launch(Manifest.permission.CAMERA)
                },
                onNavigateToGallery = { navController.navigate("gallery") }
            )
        }

        composable("camera") {
            CameraScreen(
                onBackClick = { navController.popBackStack() },
                onCaptureClick = { bitmap ->

                    coroutineScope.launch {
                        val result = classifierHelper.classify(bitmap)
                        val confidence = classifierHelper.latestConfidence

                        capturedBitmap = bitmap
                        currentConfidence = confidence
                        inferenceTime = classifierHelper.lastInferenceTime
                        currentTimestamp = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())

                        activity.runOnUiThread {
                            if (navController.currentBackStackEntry?.destination?.route == "camera") {
                                if (confidence >= 0.5f && result != "Tidak Dikenali") {
                                    navController.navigate("quick_result/$result")
                                } else {
                                    Toast.makeText(context, "Objek kurang jelas, pastikan itu kuliner Bali (Akurasinya baru ${(confidence * 100).toInt()}%)", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    }
                },
                onGalleryClick = { galleryLauncher.launch("image/*") },
                isBackCamera = isBackCamera,
                onSwitchCameraClick = { isBackCamera = !isBackCamera }
            )
        }

        composable(
            route = "quick_result/{foodName}",
            arguments = listOf(navArgument("foodName") { type = NavType.StringType })
        ) { backStackEntry ->
            val foodName = backStackEntry.arguments?.getString("foodName") ?: "Tidak Diketahui"
            QuickResultPreview(
                detectedName = foodName,
                capturedBitmap = capturedBitmap,
                confidenceScore = currentConfidence,
                classificationTime = currentTimestamp,
                inferenceTime = inferenceTime,
                onCancelClick = { navController.popBackStack() },
                onReadMoreClick = {
                    navController.navigate("result/$foodName/$currentConfidence/$inferenceTime")
                }
            )
        }

        composable(
            route = "result/{foodName}/{confidence}/{inferenceTime}",
            arguments = listOf(
                navArgument("foodName") { type = NavType.StringType },
                navArgument("confidence") { type = NavType.FloatType },
                navArgument("inferenceTime") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val foodName = backStackEntry.arguments?.getString("foodName") ?: ""
            val confidence = backStackEntry.arguments?.getFloat("confidence") ?: 0f
            val infTime = backStackEntry.arguments?.getLong("inferenceTime") ?: 0L

            ResultScreen(
                foodName = foodName,
                capturedBitmap = capturedBitmap,
                confidenceScore = confidence,
                inferenceTime = infTime,
                onBackClick = {
                    navController.navigate("home") {
                        popUpTo("home") { inclusive = true }
                    }
                }
            )
        }

        composable("gallery") {
            GalleryScreen(
                onBackClick = { navController.popBackStack() },
                onItemClick = { id -> navController.navigate("detail/$id") }
            )
        }

        composable("detail/{kulinerId}") { backStackEntry ->
            val kulinerId = backStackEntry.arguments?.getString("kulinerId") ?: ""
            DetailScreen(
                kulinerId = kulinerId,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}

@SuppressLint("DiscouragedApi")
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ClassificationScreen(
    onNavigateToCamera: () -> Unit = {},
    onNavigateToGallery: () -> Unit = {}
) {
    val context = LocalContext.current
    val isDarkMode = isSystemInDarkTheme()
    val bgColor = if (isDarkMode) DarkCharcoal else BrokenWhite
    val textColor = if (isDarkMode) BrokenWhite else DarkCharcoal

    val randomKulinerImages = remember {
        val list = mutableListOf<Int>()
        val allKuliner = JsonHelper.getKulinerData(context)

        allKuliner.forEach { kuliner ->
            if (kuliner.image_name.isNotEmpty()) {
                val resId = context.resources.getIdentifier(kuliner.image_name, "drawable", context.packageName)
                if (resId != 0) {
                    list.add(resId)
                }

                val resId2 = context.resources.getIdentifier("${kuliner.image_name}_2", "drawable", context.packageName)
                if (resId2 != 0) {
                    list.add(resId2)
                }
            }
        }
        list.shuffled()
    }

    val pageCount = if (randomKulinerImages.isNotEmpty()) randomKulinerImages.size else 1
    val pagerState = rememberPagerState(pageCount = { pageCount })

    if (randomKulinerImages.isNotEmpty()) {
        LaunchedEffect(Unit) {
            while (true) {
                delay(3000)
                val nextPage = (pagerState.currentPage + 1) % randomKulinerImages.size
                pagerState.animateScrollToPage(nextPage)
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(bgColor).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Spacer(modifier = Modifier.height(64.dp))
        Text(text = "Bali FoodLens", style = MaterialTheme.typography.titleLarge, fontSize = 28.sp, color = RoyalGold)
        Text(text = "Klasifikasi Kuliner Tradisional Bali", style = MaterialTheme.typography.bodyMedium, color = textColor.copy(alpha = 0.7f), modifier = Modifier.padding(top = 8.dp, bottom = 48.dp))

        Box(
            modifier = Modifier
                .size(250.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(if (isDarkMode) Color.Black.copy(alpha = 0.3f) else Color.White)
                .border(2.dp, RoyalGold, RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (randomKulinerImages.isNotEmpty()) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    Image(
                        painter = painterResource(id = randomKulinerImages[page]),
                        contentDescription = "Slide Kuliner Bali",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            } else {

                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = null,
                    modifier = Modifier.size(80.dp),
                    tint = RoyalGold
                )
            }
        }

        Spacer(modifier = Modifier.height(48.dp))
        Text(text = "Pindai kuliner Bali di sekitarmu\ndan temukan info lengkapnya.", style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center, color = textColor, modifier = Modifier.padding(horizontal = 8.dp), fontSize = 14.sp)
        Spacer(modifier = Modifier.height(30.dp))

        Button(onClick = onNavigateToCamera, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = DarkCharcoal)) {
            Icon(imageVector = Icons.Default.DocumentScanner, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Mulai Scan", style = MaterialTheme.typography.titleMedium, fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = onNavigateToGallery, modifier = Modifier.fillMaxWidth().height(56.dp).border(2.dp, RoyalGold, RoundedCornerShape(16.dp)), shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = if (isDarkMode) Color.Transparent else DarkCharcoal, contentColor = RoyalGold)) {
            Icon(imageVector = Icons.Default.PhotoLibrary, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Pustaka Kuliner", style = MaterialTheme.typography.titleMedium, fontSize = 16.sp)
        }
    }
}