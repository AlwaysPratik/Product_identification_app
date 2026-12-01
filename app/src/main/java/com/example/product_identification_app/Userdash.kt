package com.example.product_identification_app

import android.content.Intent
import android.os.Bundle
import android.widget.Button

class Userdash : LabelLensActivity() {
    override val isDashboard = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_userdash)

        val btnscan      = findViewById<Button>(R.id.btnscan)
        val btndetection = findViewById<Button>(R.id.btndetetcion)

        btnscan.setOnClickListener {
            startActivity(Intent(applicationContext, scancode::class.java))
        }

        btndetection.setOnClickListener {
            startActivity(Intent(applicationContext, detection::class.java))
        }
    }
}