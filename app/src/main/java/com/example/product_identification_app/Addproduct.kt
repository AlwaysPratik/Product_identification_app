package com.example.product_identification_app

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Environment
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import com.google.firebase.database.FirebaseDatabase

import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

class Addproduct : AppCompatActivity() {

    var edname: EditText?=null
    var edsize: EditText?=null
    var edcname: EditText?=null
    var edtime: EditText?=null
    var eddes: EditText?=null
    var edprice: EditText?=null
    var edaddress: EditText?=null
    var name:String?=null
    var size:String?=null
    var description:String?=null
    var price:String?=null
    var cname:String?=null


    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_addproduct)

        edname = findViewById<EditText>(R.id.edname)
        edsize = findViewById<EditText>(R.id.edsize)
        eddes = findViewById<EditText>(R.id.eddes)
        edprice = findViewById<EditText>(R.id.edprice)
        edcname = findViewById(R.id.edcompanyname)




    }

    fun UploadData(view: View?) {
         name = edname!!.text.toString()
         size = edsize!!.text.toString()
         description = eddes!!.text.toString()
         price = edprice!!.text.toString()
         cname = edcname!!.text.toString()


        val data = FirebaseDatabase.getInstance().reference.child("product")
        val service = service(name,size,price,description,cname)


        data.push().setValue(service)

        Toast.makeText(applicationContext,"Uploaded", Toast.LENGTH_LONG).show()
    }

    fun qrcode(view: View?){



        val intent = Intent(applicationContext, generateqrcode::class.java)

        intent.putExtra("name",name)
        intent.putExtra("size",size)
        intent.putExtra("price",price)
        intent.putExtra("des",description)
        intent.putExtra("cname",cname)

                        startActivity(intent)


    }


}