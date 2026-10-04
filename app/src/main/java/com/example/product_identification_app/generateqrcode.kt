package com.example.product_identification_app

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.Color
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import com.google.zxing.BarcodeFormat
import com.google.zxing.WriterException
import com.google.zxing.qrcode.QRCodeWriter

class generateqrcode : AppCompatActivity() {

    lateinit var imageview: ImageView

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_generateqrcode)

        imageview = findViewById<ImageView>(R.id.imageView2)

        val name = intent.getStringExtra("name")
        val size = intent.getStringExtra("size")
        val price = intent.getStringExtra("price")
        val description = intent.getStringExtra("des")
        val cname = intent.getStringExtra("cname")





        val sb = StringBuffer()
        sb.append("name ").append(name)
        sb.append(System.getProperty("line.separator"))
        sb.append("size").append(size)
        sb.append(System.getProperty("line.separator"))
        sb.append("Description").append(description)
        sb.append(System.getProperty("line.separator"))
        sb.append("Price").append(price)
        sb.append(System.getProperty("line.separator"))
        sb.append("comapny Name").append(cname)

        val sharedPreferences = getSharedPreferences("My", MODE_PRIVATE)


        val myEdit = sharedPreferences.edit()


        myEdit.putString("cname", cname)


        myEdit.commit()


        val msg =sb.toString()

//        Toast.makeText(applicationContext,msg.toString(), Toast.LENGTH_LONG).show()
        val writer = QRCodeWriter()
        try{
            val bitMatrix = writer.encode(msg, BarcodeFormat.QR_CODE,512,512)
            val width = bitMatrix.width
            val height = bitMatrix.height
            val bmp= Bitmap.createBitmap(width,height, Bitmap.Config.RGB_565)
            for(x in 0 until width){
                for(y in 0 until height)
                {
                    bmp.setPixel(x,y, if(bitMatrix[x,y]) Color.BLACK else Color.WHITE)

                }
            }
            imageview.setImageBitmap(bmp)




        }catch (e: WriterException)
        {
            e.printStackTrace()
        }


    }
}