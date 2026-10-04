package com.example.product_identification_app

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ImageView
import com.google.firebase.auth.FirebaseAuth

class splashscreen : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splashscreen)

        val img = findViewById<ImageView>(R.id.imageView)
        img.alpha = 0f
        img.animate().setDuration(1500).alpha(1f).withEndAction {
            // FIX: previously always went to MainActivity (login screen) even if
            // the user was already signed in — now routes them directly to the
            // correct dashboard, avoiding a redundant login loop.
            val nextActivity = when {
                FirebaseAuth.getInstance().currentUser != null -> Userdash::class.java
                else -> MainActivity::class.java
            }
            startActivity(Intent(this, nextActivity))
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            finish()
        }
    }
}