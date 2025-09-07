package com.example.deteksiapp

import android.content.Context
import android.content.res.AssetManager
import android.graphics.Bitmap
import android.util.Log
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.channels.FileChannel

class ImageClassifierHelper(
    private val context: Context,
    private val modelFile: String = "densenet201_model.tflite",
    private val listener: ClassifierListener
) {
    private var interpreter: Interpreter? = null
    private var labels: List<String> = emptyList()

    private val inputImageWidth = 224
    private val inputImageHeight = 224

    init {
        try {
            interpreter = Interpreter(loadModelFile(context.assets, modelFile))
            labels = loadLabels(context.assets, "labels.txt")
            Log.d("ClassifierHelper", "Interpreter dan label berhasil dimuat.")
        } catch (e: Exception) {
            val errorMessage = "Error saat inisialisasi: ${e.message}"
            Log.e("ClassifierHelper", errorMessage, e)
            listener.onError(errorMessage)
        }
    }

    private fun loadModelFile(assetManager: AssetManager, modelPath: String): ByteBuffer {
        val fileDescriptor = assetManager.openFd(modelPath)
        val inputStream = FileInputStream(fileDescriptor.fileDescriptor)
        val fileChannel = inputStream.channel
        val startOffset = fileDescriptor.startOffset
        val declaredLength = fileDescriptor.declaredLength
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength)
    }

    private fun loadLabels(assetManager: AssetManager, labelPath: String): List<String> {
        return assetManager.open(labelPath).bufferedReader().useLines { it.toList() }
    }

    fun classify(bitmap: Bitmap) {
        if (interpreter == null || labels.isEmpty()) {
            listener.onError("Classifier belum siap.")
            return
        }

        val resizedBitmap = Bitmap.createScaledBitmap(bitmap, inputImageWidth, inputImageHeight, true)
        val byteBuffer = convertBitmapToByteBuffer(resizedBitmap)
        val output = Array(1) { FloatArray(labels.size) }

        try {
            interpreter?.run(byteBuffer, output)
        } catch (e: Exception) {
            val errorMessage = "Error saat inferensi: ${e.message}"
            Log.e("ClassifierHelper", errorMessage, e)
            listener.onError(errorMessage)
            return
        }

        val results = output[0]
        var maxIndex = 0
        var maxConfidence = 0f
        for (i in results.indices) {
            if (results[i] > maxConfidence) {
                maxConfidence = results[i]
                maxIndex = i
            }
        }

        // --- BLOK KODE YANG DIPERBAIKI ---
        if (maxConfidence > 0.5f) { // Score threshold bisa Anda sesuaikan
            // Ambil nama label dari daftar 'labels' menggunakan posisi 'maxIndex'
            val detectedLabel = labels[maxIndex]
            // Kirim label dan skor keyakinan yang sudah kita temukan
            listener.onResults(detectedLabel, maxConfidence)
        } else {
            // Jika tidak ada hasil yang cukup meyakinkan
            listener.onResults("Tidak Terdeteksi", 0f)
        }
    }

    private fun convertBitmapToByteBuffer(bitmap: Bitmap): ByteBuffer {
        val byteBuffer = ByteBuffer.allocateDirect(4 * inputImageWidth * inputImageHeight * 3)
        byteBuffer.order(ByteOrder.nativeOrder())
        val intValues = IntArray(inputImageWidth * inputImageHeight)
        bitmap.getPixels(intValues, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)

        var pixel = 0
        for (i in 0 until inputImageWidth) {
            for (j in 0 until inputImageHeight) {
                val value = intValues[pixel++]
                byteBuffer.putFloat(((value shr 16) and 0xFF) / 255.0f)
                byteBuffer.putFloat(((value shr 8) and 0xFF) / 255.0f)
                byteBuffer.putFloat((value and 0xFF) / 255.0f)
            }
        }
        return byteBuffer
    }

    interface ClassifierListener {
        fun onError(error: String)
        fun onResults(label: String, confidence: Float)
    }
}