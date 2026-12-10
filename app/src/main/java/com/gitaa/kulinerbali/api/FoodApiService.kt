package com.gitaa.kulinerbali.api

import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface FoodApiService {
    @Multipart
    @POST("classify")
    suspend fun uploadImage(
        @Part image: MultipartBody.Part
    ): Response<ClassifyResponse>
}

// Data class untuk memetakan JSON Response dari API Server
data class ClassifyResponse(
    val status: String,
    val result: String,       // Menyimpan nama kelas mentah dari model (ex: "LOLOH")
    val confidence: Float,    // Menyimpan skor probabilitas (ex: 0.95)
    val inference_time: Long  // Menyimpan durasi waktu komputasi server dalam milidetik (ms)
)