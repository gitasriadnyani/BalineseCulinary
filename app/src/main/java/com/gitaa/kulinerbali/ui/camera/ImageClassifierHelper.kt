package com.gitaa.kulinerbali.ui.camera

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import org.tensorflow.lite.Interpreter
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ImageClassifierHelper(context: Context) {

    var latestConfidence: Float = 0f
    var lastInferenceTime: Long = 0L

    private var interpreter: Interpreter? = null

    companion object {
        private const val TAG = "TFLITE_CLASSIFIER"
        private const val MODEL_NAME = "mobnet_flat.tflite"
        private const val IMAGE_SIZE = 224

        private val LABELS = arrayOf(
            "ARES",
            "AYAM BETUTU",
            "BENDU",
            "BUBUR INJIN",
            "DALUMAN",
            "KLENTANG",
            "KLEPON",
            "LAKLAK",
            "LAWAR BIU BATU",
            "LAWAR GEDANG",
            "LAWAR KACANG",
            "LAWAR KLUNGAH",
            "LAWAR NANGKA",
            "LAWAR PLEK",
            "LOLOH",
            "PISANG RAI",
            "SATE LILIT",
            "SEROMBOTAN",
            "TIPAT CANTOK",
            "UNDIS",
            "URUTAN"
        )
    }

    init {
        try {

            val modelBytes = context.assets.open(MODEL_NAME).use {
                it.readBytes()
            }

            val modelBuffer = ByteBuffer
                .allocateDirect(modelBytes.size)
                .order(ByteOrder.nativeOrder())

            modelBuffer.put(modelBytes)
            modelBuffer.rewind()

            interpreter = Interpreter(modelBuffer)

            val inputShape = interpreter!!.getInputTensor(0).shape()
            val outputShape = interpreter!!.getOutputTensor(0).shape()

            Log.d(TAG, "Model berhasil dimuat: $MODEL_NAME")
            Log.d(TAG, "Input shape: ${inputShape.contentToString()}")
            Log.d(TAG, "Output shape: ${outputShape.contentToString()}")

            require(outputShape.last() == LABELS.size) {
                "Jumlah output model (${outputShape.last()}) tidak sesuai jumlah label (${LABELS.size})."
            }

        } catch (e: Exception) {
            interpreter?.close()
            interpreter = null
            Log.e(TAG, "Gagal memuat model: ${e.message}", e)
        }
    }

    suspend fun classify(bitmap: Bitmap): String = withContext(Dispatchers.Default) {

        latestConfidence = 0f
        lastInferenceTime = 0L

        val model = interpreter
            ?: return@withContext "Model Tidak Tersedia"

        try {

            val resizedBitmap = Bitmap.createScaledBitmap(
                bitmap,
                IMAGE_SIZE,
                IMAGE_SIZE,
                true
            )


            val inputBuffer = ByteBuffer
                .allocateDirect(1 * IMAGE_SIZE * IMAGE_SIZE * 3 * 4)
                .order(ByteOrder.nativeOrder())

            val pixels = IntArray(IMAGE_SIZE * IMAGE_SIZE)

            resizedBitmap.getPixels(
                pixels,
                0,
                IMAGE_SIZE,
                0,
                0,
                IMAGE_SIZE,
                IMAGE_SIZE
            )


            for (pixel in pixels) {
                val red = (pixel shr 16) and 0xFF
                val green = (pixel shr 8) and 0xFF
                val blue = pixel and 0xFF

                inputBuffer.putFloat(red / 127.5f - 1.0f)
                inputBuffer.putFloat(green / 127.5f - 1.0f)
                inputBuffer.putFloat(blue / 127.5f - 1.0f)
            }

            inputBuffer.rewind()


            val outputSize = model.getOutputTensor(0).shape().last()
            val output = Array(1) { FloatArray(outputSize) }


            val startTime = System.nanoTime()

            synchronized(model) {
                model.run(inputBuffer, output)
            }

            val endTime = System.nanoTime()

            lastInferenceTime = (endTime - startTime) / 1_000_000L


            val scores = output[0]


            val probabilities = if (
                scores.all { it in 0f..1f } &&
                kotlin.math.abs(scores.sum() - 1f) < 0.01f
            ) {
                scores
            } else {
                softmax(scores)
            }

            val predictedIndex = probabilities.indices.maxByOrNull {
                probabilities[it]
            } ?: return@withContext "Prediksi Tidak Ditemukan"

            latestConfidence = probabilities[predictedIndex]

            val rawLabel = LABELS[predictedIndex]
            val displayName = mapToDisplayName(rawLabel)

            Log.d(
                TAG,
                "Prediksi: $displayName | " +
                        "Confidence: $latestConfidence | " +
                        "Inference: ${lastInferenceTime}ms"
            )

            displayName

        } catch (e: Exception) {
            latestConfidence = 0f
            lastInferenceTime = 0L

            Log.e(TAG, "Gagal melakukan klasifikasi: ${e.message}", e)

            "Gagal Memproses Gambar"
        }
    }

    private fun softmax(scores: FloatArray): FloatArray {
        val maxScore = scores.maxOrNull() ?: 0f

        val expScores = scores.map {
            kotlin.math.exp((it - maxScore).toDouble())
        }

        val sum = expScores.sum()

        return expScores.map {
            (it / sum).toFloat()
        }.toFloatArray()
    }

    private fun mapToDisplayName(rawLabel: String): String {
        return when (rawLabel.uppercase()) {
            "ARES" -> "Jukut Ares"
            "AYAM BETUTU" -> "Ayam Betutu"
            "BENDU" -> "Jaje Bendu"
            "BUBUR INJIN" -> "Bubur Injin"
            "DALUMAN" -> "Es Daluman"
            "KLENTANG" -> "Jukut Klentang"
            "KLEPON" -> "Jaja Klepon"
            "LAKLAK" -> "Jaje Laklak"
            "LAWAR BIU BATU" -> "Lawar Biu Batu"
            "LAWAR GEDANG" -> "Lawar Gedang"
            "LAWAR KACANG" -> "Lawar Kacang Panjang"
            "LAWAR KLUNGAH" -> "Lawar Klungah"
            "LAWAR NANGKA" -> "Lawar Nangka"
            "LAWAR PLEK" -> "Lawar Plek"
            "LOLOH" -> "Loloh Cem-Cem"
            "PISANG RAI" -> "Pisang Rai"
            "SATE LILIT" -> "Sate Lilit"
            "SEROMBOTAN" -> "Serombotan"
            "TIPAT CANTOK" -> "Tipat Cantok"
            "UNDIS" -> "Jukut Undis"
            "URUTAN" -> "Urutan"
            else -> rawLabel
        }
    }

    fun close() {
        interpreter?.close()
        interpreter = null
    }
}
