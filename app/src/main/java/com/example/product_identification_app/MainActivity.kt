package com.example.product_identification_app

import android.content.DialogInterface
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    private val dropDownList = arrayOf("Select User", "User", "Company")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        if (savedInstanceState == null) {
            UiMotion.reveal(findViewById(android.R.id.content), 12f)
        }
        findViewById<Button>(R.id.open_help).setOnClickListener {
            startActivity(Intent(this, HelpActivity::class.java))
        }

        auth = FirebaseAuth.getInstance()

        val edemail    = findViewById<EditText>(R.id.edemail)
        val edpassword = findViewById<EditText>(R.id.edpassword)
        val btnforgot  = findViewById<Button>(R.id.btnforgot)
        val btnlogin   = findViewById<Button>(R.id.btnlogin)
        val btnregister = findViewById<Button>(R.id.btnregister)
        val statusFilter = findViewById<Spinner>(R.id.spinner)

        // ── Spinner ────────────────────────────────────────────────────────────
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, dropDownList)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        statusFilter.adapter = adapter

        statusFilter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {
                when (statusFilter.selectedItemPosition) {
                    1 -> {
                        // "User" – stay on this screen (login with Firebase)
                    }
                    2 -> {
                        // "Company" – navigate to company login
                        val intent = Intent(applicationContext, company_login::class.java)
                        startActivity(intent)
                        // Reset spinner back to position 0 so re-opening activity works
                        statusFilter.setSelection(0, false)
                    }
                }
            }

            // FIX: was throwing NotImplementedError via TODO()
            override fun onNothingSelected(p0: AdapterView<*>?) { /* no-op */ }
        }

        // ── Register ────────────────────────────────────────────────────────────
        btnregister.setOnClickListener {
            startActivity(Intent(applicationContext, register::class.java))
        }

        // ── Login ────────────────────────────────────────────────────────────────
        btnlogin.setOnClickListener {
            val email    = edemail.text.toString().trim()
            val password = edpassword.text.toString()

            // FIX: validate with trim + proper email format check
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

            // FIX: disable button to prevent double-clicks
            btnlogin.isEnabled = false

            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    btnlogin.isEnabled = true
                    if (task.isSuccessful) {
                        Toast.makeText(applicationContext, "Login successful", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(applicationContext, Userdash::class.java))
                        finish()
                    } else {
                        val msg = task.exception?.message ?: "Login failed"
                        Toast.makeText(applicationContext, msg, Toast.LENGTH_LONG).show()
                    }
                }
        }

        // ── Forgot Password ─────────────────────────────────────────────────────
        btnforgot.setOnClickListener {
            val builder = AlertDialog.Builder(this)
            builder.setTitle("Forgot Password")
            val view = layoutInflater.inflate(R.layout.dailog_forgot, null)
            val username = view.findViewById<EditText>(R.id.ed_forgot)
            builder.setView(view)
            builder.setPositiveButton("Reset") { _: DialogInterface, _: Int ->
                forgotPassword(username)
            }
            builder.setNegativeButton("Close") { dialog: DialogInterface, _: Int ->
                dialog.dismiss()
            }
            builder.show()
        }
    }

    private fun forgotPassword(emailField: EditText) {
        val email = emailField.text.toString().trim()

        // FIX: validate email before sending reset
        if (email.isEmpty()) {
            emailField.error = "Enter your email"
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailField.error = "Enter a valid email"
            return
        }

        auth.sendPasswordResetEmail(email)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Toast.makeText(applicationContext, "Password reset email sent", Toast.LENGTH_LONG).show()
                } else {
                    val msg = task.exception?.message ?: "Failed to send reset email"
                    Toast.makeText(applicationContext, msg, Toast.LENGTH_LONG).show()
                }
            }
    }
}