package com.example.calorietrackerapp

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel

class MLProcessor(private val context: Context) {

    private lateinit var interpreter: Interpreter
    private val inputSize = 192 // Model expects 192x192
    private val numChannels = 3 // RGB
    private val byteSizePerChannel = 1 // UINT8 = 1 byte per pixel
    private val modelInputSize = inputSize * inputSize * numChannels * byteSizePerChannel // 192 * 192 * 3 * 1 = 110592 bytes

    init {
        try {
            loadModel()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun loadModel() {
        if (::interpreter.isInitialized) return

        val modelFile = loadModelFile("food_model.tflite")
        interpreter = Interpreter(modelFile)
    }

    private fun loadModelFile(modelName: String): MappedByteBuffer {
        val fileDescriptor = context.assets.openFd(modelName)
        val inputStream = FileInputStream(fileDescriptor.fileDescriptor)
        val fileChannel = inputStream.channel
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, fileDescriptor.startOffset, fileDescriptor.declaredLength)
    }

    fun classifyFood(bitmap: Bitmap): String {
        if (!::interpreter.isInitialized) {
            throw IllegalStateException("Interpreter is not initialized")
        }

        val scaledBitmap = Bitmap.createScaledBitmap(bitmap.copy(Bitmap.Config.ARGB_8888, true), inputSize, inputSize, true)
        val byteBuffer = convertBitmapToByteBuffer(scaledBitmap)

        val outputBuffer = Array(1) { ByteArray(2024) }
        interpreter.run(byteBuffer, outputBuffer)

        return getTopFood(outputBuffer[0])
    }

    private fun convertBitmapToByteBuffer(bitmap: Bitmap): ByteBuffer {
        val byteBuffer = ByteBuffer.allocateDirect(modelInputSize)
        byteBuffer.order(ByteOrder.nativeOrder())

        val intValues = IntArray(inputSize * inputSize)
        bitmap.getPixels(intValues, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)

        for (pixel in intValues) {
            byteBuffer.put((Color.red(pixel) and 0xFF).toByte())
            byteBuffer.put((Color.green(pixel) and 0xFF).toByte())
            byteBuffer.put((Color.blue(pixel) and 0xFF).toByte())
        }

        return byteBuffer
    }

    private fun getTopFood(output: ByteArray): String {
        val maxIndex = output.indices.maxByOrNull { output[it].toInt() and 0xFF } ?: -1
        val foodLabels = context.assets.open("aiy_food_V1_labelmap.csv").bufferedReader().readLines()
        return if (maxIndex in foodLabels.indices) foodLabels[maxIndex] else "Unknown Food"
    }
}
