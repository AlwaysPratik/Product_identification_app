package com.example.product_identification_app

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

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

        // FIX: add logout so the company cannot be stuck on dashboard without signing out
        val btnlogout = try { findViewById<Button>(R.id.btnlogout) } catch (_: Exception) { null }
        btnlogout?.setOnClickListener {
            // Clear SharedPreferences so the next login starts fresh
            getSharedPreferences("MySharedPref", MODE_PRIVATE).edit().clear().apply()
            FirebaseAuth.getInstance().signOut()
            startActivity(Intent(applicationContext, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            })
        }
    }
}