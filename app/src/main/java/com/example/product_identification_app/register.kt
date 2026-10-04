package com.example.product_identification_app

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

class register : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private var databaseReference: DatabaseReference? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        // FIX: name and number were both bound to R.id.ednumber (CutPasteId bug).
        // They now use their correct, distinct IDs.
        val edname     = findViewById<EditText>(R.id.edname)
        val ednumber   = findViewById<EditText>(R.id.ednumber)
        val edemail    = findViewById<EditText>(R.id.edemail)
        val edpassword = findViewById<EditText>(R.id.edpassword)
        val btn        = findViewById<Button>(R.id.btnregister)

        auth = FirebaseAuth.getInstance()
        databaseReference = FirebaseDatabase.getInstance().reference.child("User")

        btn.setOnClickListener {
            val name     = edname.text.toString().trim()
            val number   = ednumber.text.toString().trim()
            val email    = edemail.text.toString().trim()
            val password = edpassword.text.toString()

            // FIX: validation order fixed (was checking number before email)
            if (name.isEmpty()) {
                edname.error = "Enter name"
                return@setOnClickListener
            }
            if (email.isEmpty()) {
                edemail.error = "Enter Email id"
                return@setOnClickListener
            }
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                edemail.error = "Enter a valid Email id"
                return@setOnClickListener
            }
            if (number.isEmpty()) {
                ednumber.error = "Enter Contact Number"
                return@setOnClickListener
            }
            // FIX: basic phone number length check
            if (number.length < 10) {
                ednumber.error = "Enter a valid 10-digit number"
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

            // FIX: disable button to prevent duplicate account creation on double-tap
            btn.isEnabled = false

            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    btn.isEnabled = true
                    if (task.isSuccessful) {
                        val uid = auth.currentUser?.uid ?: return@addOnCompleteListener
                        val userRef = databaseReference!!.child(uid)
                        userRef.child("name").setValue(name)
                        userRef.child("number").setValue(number)
                        userRef.child("email").setValue(email)
                        Toast.makeText(applicationContext, "Registration successful", Toast.LENGTH_LONG).show()
                        finish()          // go back to login
                    } else {
                        val msg = task.exception?.message ?: "Registration failed"
                        Toast.makeText(applicationContext, msg, Toast.LENGTH_LONG).show()
                    }
                }
        }
    }
}
