package com.example.product_identification_app

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class company_dash : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_company_dash)

        val btnadd   = findViewById<Button>(R.id.btnadd)
        val btnorder = findViewById<Button>(R.id.btnorder)

        btnadd.setOnClickListener {
            startActivity(Intent(applicationContext, Addproduct::class.java))
        }

        btnorder.setOnClickListener {
            startActivity(Intent(applicationContext, showorder::class.java))
        }
    }
}