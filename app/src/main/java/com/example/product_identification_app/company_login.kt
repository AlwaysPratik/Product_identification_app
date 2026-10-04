package com.example.product_identification_app

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth

class company_login : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_company_login)

        auth = FirebaseAuth.getInstance()

        val edemail    = findViewById<EditText>(R.id.edemail)
        val edpassword = findViewById<EditText>(R.id.edpassword)
        val btnlogin   = findViewById<Button>(R.id.btnlogin)

        btnlogin.setOnClickListener {
            val email    = edemail.text.toString().trim()
            val password = edpassword.text.toString()

            if (email.isEmpty()) {
                edemail.error = "Enter Email Id"
                return@setOnClickListener
            }
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                edemail.error = "Enter a valid Email Id"
                return@setOnClickListener
            }
            if (password.isEmpty()) {
                edpassword.error = "Enter Password"
                return@setOnClickListener
            }
            if (password.length < 6) {
                edpassword.error = "Password must be at least 6 characters"
                return@setOnClickListener
            }

            // FIX: removed hardcoded credentials (security risk).
            // Now authenticates via Firebase just like the user flow.
            btnlogin.isEnabled = false
            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    btnlogin.isEnabled = true
                    if (task.isSuccessful) {
                        Toast.makeText(applicationContext, "Login successful", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(applicationContext, company_dash::class.java))
                        finish()
                    } else {
                        val msg = task.exception?.message ?: "Login failed"
                        Toast.makeText(applicationContext, msg, Toast.LENGTH_LONG).show()
                    }
                }
        }
    }
}
