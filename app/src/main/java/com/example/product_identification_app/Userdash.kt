package com.example.product_identification_app

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class Userdash : AppCompatActivity() {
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

        // FIX: add logout so user isn't permanently stuck on this screen
        val btnlogout = try { findViewById<Button>(R.id.btnlogout) } catch (_: Exception) { null }
        btnlogout?.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            startActivity(Intent(applicationContext, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            })
        }
    }
}