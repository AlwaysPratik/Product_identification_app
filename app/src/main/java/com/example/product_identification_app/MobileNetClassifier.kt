package com.example.product_identification_app

import android.content.Context
import android.graphics.Bitmap
import org.tensorflow.lite.DataType
import org.tensorflow.lite.Interpreter
import java.nio.ByteBuffer
import java.nio.ByteOrder

internal class MobileNetClassifier(private val context: Context) {
    fun classify(image: Bitmap): String {
        val assets = context.assets
        val model = assets.open("mobilenet/mobilenet_v1_1.0_224_quant.tflite").use { it.readBytes() }
        val labels = assets.open("mobilenet/imagenet_labels.txt").bufferedReader().use { it.readLines() }
        val modelBuffer = ByteBuffer.allocateDirect(model.size).order(ByteOrder.nativeOrder())
        modelBuffer.put(model).rewind()

        return Interpreter(modelBuffer).use { interpreter ->
            val inputTensor = interpreter.getInputTensor(0)
            val outputTensor = interpreter.getOutputTensor(0)
            val size = 224
            check(inputTensor.shape().contentEquals(intArrayOf(1, size, size, 3)))
            check(inputTensor.dataType() == DataType.UINT8 && outputTensor.dataType() == DataType.UINT8)
            check(outputTensor.numElements() == labels.size)

            val bitmap = Bitmap.createScaledBitmap(image, size, size, true)
            val pixels = IntArray(size * size)
            bitmap.getPixels(pixels, 0, size, 0, 0, size, size)
            val input = ByteBuffer.allocateDirect(inputTensor.numBytes()).order(ByteOrder.nativeOrder())
            for (pixel in pixels) {
                input.put((pixel shr 16).toByte())
                input.put((pixel shr 8).toByte())
                input.put(pixel.toByte())
            }
            input.rewind()
            val output = ByteBuffer.allocateDirect(outputTensor.numBytes()).order(ByteOrder.nativeOrder())
            interpreter.run(input, output)

            val best = labels.indices.maxByOrNull { output.get(it).toInt() and 255 } ?: 0
            if (best == 0) "No recognizable category" else labels[best].substringBefore(',')
        }
    }
}
