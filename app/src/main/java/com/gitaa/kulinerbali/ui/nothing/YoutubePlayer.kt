package com.gitaa.kulinerbali.ui.nothing

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.options.IFramePlayerOptions
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView

@Composable
fun YoutubePlayer(
    videoId: String,
    modifier: Modifier = Modifier
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            // 1. Instansiasi View Player
            val playerView = YouTubePlayerView(context)

            // 2. KUNCI PERBAIKAN: Matikan inisialisasi otomatis bawaan library agar tidak bentrok
            playerView.enableAutomaticInitialization = false

            // 3. Konfigurasi Opsi IFrame Player untuk memanggil kontrol kustom
            val iFramePlayerOptions = IFramePlayerOptions.Builder()
                .controls(1)    // Menampilkan tombol play, pause, dan volume bawaan YouTube
                .fullscreen(0)  // Menonaktifkan tombol fullscreen bawaan web
                .build()

            // 4. Jalankan Inisialisasi Manual secara aman
            playerView.initialize(
                object : AbstractYouTubePlayerListener() {
                    override fun onReady(youTubePlayer: com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer) {
                        android.util.Log.d("YOUTUBE", "READY -> $videoId")
                        // Memuat video secara instan tanpa buffering manual dari detik awal
                        youTubePlayer.loadVideo(videoId, 0f)
                    }
                },
                iFramePlayerOptions
            )

            playerView
        }
    )
}