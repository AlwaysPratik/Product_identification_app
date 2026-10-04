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

class company_register : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private var databaseReference: DatabaseReference? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_company_register)

        // FIX: both `name` and `number` were bound to R.id.ednumber (CutPasteId bug)
        val edname     = findViewById<EditText>(R.id.edname)
        val ednumber   = findViewById<EditText>(R.id.ednumber)
        val edemail    = findViewById<EditText>(R.id.edemail)
        val edpassword = findViewById<EditText>(R.id.edpassword)
        val btn        = findViewById<Button>(R.id.btnregister)

        auth = FirebaseAuth.getInstance()
        databaseReference = FirebaseDatabase.getInstance().reference.child("Company")

        btn.setOnClickListener {
            val name     = edname.text.toString().trim()
            val number   = ednumber.text.toString().trim()
            val email    = edemail.text.toString().trim()
            val password = edpassword.text.toString()

            // FIX: corrected validation order and added email-format + min-length checks
            if (name.isEmpty()) {
                edname.error = "Enter company name"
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

            // FIX: prevent double-registration on rapid taps
            btn.isEnabled = false

            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    btn.isEnabled = true
                    if (task.isSuccessful) {
                        val uid = auth.currentUser?.uid ?: return@addOnCompleteListener
                        val companyRef = databaseReference!!.child(uid)
                        companyRef.child("name").setValue(name)
                        companyRef.child("number").setValue(number)
                        companyRef.child("email").setValue(email)

                        // FIX: use apply() (async) instead of commit() (sync on main thread)
                        saveToSharedPrefs(email, name)

                        Toast.makeText(applicationContext, "Company registered successfully", Toast.LENGTH_LONG).show()
                        finish()
                    } else {
                        val msg = task.exception?.message ?: "Registration failed"
                        Toast.makeText(applicationContext, msg, Toast.LENGTH_LONG).show()
                    }
                }
        }
    }

    private fun saveToSharedPrefs(mail: String, name: String) {
        getSharedPreferences("MySharedPref", MODE_PRIVATE).edit().apply {
            putString("mail", mail)
            putString("name", name)
            apply()   // FIX: async apply(), not blocking commit()
        }
    }
}