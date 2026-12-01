package com.example.product_identification_app

import android.graphics.Bitmap
import android.graphics.Color
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.WriterException
import com.google.zxing.qrcode.QRCodeWriter

class generateqrcode : AppCompatActivity() {

    private lateinit var imageview: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_generateqrcode)

        imageview = findViewById(R.id.imageView2)

        // FIX: use safe defaults so QR is still generated even if an extra is missing
        val name        = intent.getStringExtra("name")        ?: "N/A"
        val size        = intent.getStringExtra("size")        ?: "N/A"
        val price       = intent.getStringExtra("price")       ?: "N/A"
        val description = intent.getStringExtra("des")         ?: "N/A"
        val cname       = intent.getStringExtra("cname")       ?: "N/A"

        // FIX: added labels with proper spacing and fixed typo "comapny" → "Company"
        val content = buildString {
            append("Name: $name\n")
            append("Size: $size\n")
            append("Description: $description\n")
            append("Price: ₹$price\n")
            append("Company: $cname")
        }

        // FIX: persist cname with apply() not blocking commit()
        getSharedPreferences("My", MODE_PRIVATE).edit()
            .putString("cname", cname)
            .apply()

        generateQRBitmap(content)
    }

    private fun generateQRBitmap(content: String) {
        // FIX: guard against empty content crashing ZXing encoder
        if (content.isBlank()) {
            Toast.makeText(this, "No product data to encode", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val bitMatrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, 512, 512,
                mapOf(EncodeHintType.CHARACTER_SET to "UTF-8"))
            val width  = bitMatrix.width
            val height = bitMatrix.height
            val bmp    = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)
            for (x in 0 until width) {
                for (y in 0 until height) {
                    bmp.setPixel(x, y, if (bitMatrix[x, y]) Color.BLACK else Color.WHITE)
                }
            }
            imageview.setImageBitmap(bmp)
        } catch (e: WriterException) {
            // FIX: surface error to user instead of silently swallowing it
            Toast.makeText(this, "Failed to generate QR code: ${e.message}", Toast.LENGTH_LONG).show()
            e.printStackTrace()
        }
    }
}