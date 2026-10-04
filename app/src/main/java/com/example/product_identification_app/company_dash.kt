package com.example.product_identification_app

import android.annotation.SuppressLint
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button

class company_dash : AppCompatActivity() {
    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_company_dash)

        val btnadd = findViewById<Button>(R.id.btnadd)
        btnadd.setOnClickListener {
            val intent = Intent(applicationContext, Addproduct::class.java)
            startActivity(intent)
        }

        val btnorder = findViewById<Button>(R.id.btnorder)

        btnorder.setOnClickListener {
            val intent = Intent(applicationContext, showorder::class.java)
            startActivity(intent)
        }
    }
}