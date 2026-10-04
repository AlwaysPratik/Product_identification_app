package com.example.product_identification_app

import android.annotation.SuppressLint
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button

class Userdash : AppCompatActivity() {
    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_userdash)

        val btnscan = findViewById<Button>(R.id.btnscan)

        btnscan.setOnClickListener {
            val intent = Intent(applicationContext,scancode::class.java)
            startActivity(intent)
        }

        val btndetection = findViewById<Button>(R.id.btndetetcion)

        btndetection.setOnClickListener {
            val intent = Intent(applicationContext,detection::class.java)
            startActivity(intent)
        }
    }
}