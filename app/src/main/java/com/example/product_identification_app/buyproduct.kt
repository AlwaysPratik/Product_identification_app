package com.example.product_identification_app

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.FirebaseDatabase

class buyproduct : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_buyproduct)

        val edusername = findViewById<EditText>(R.id.edusername)
        val eduserno   = findViewById<EditText>(R.id.eduserno)
        val btn        = findViewById<Button>(R.id.btnsubmit)

        // FIX: read the scanned product data once at start; it never changes
        val scannedData = intent.getStringExtra("data")

        // FIX: guard – if there's no scanned data there's nothing to order
        if (scannedData.isNullOrBlank()) {
            Toast.makeText(this, "No product data found. Please scan again.", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        btn.setOnClickListener {
            val username = edusername.text.toString().trim()
            val userno   = eduserno.text.toString().trim()

            // FIX: validate both fields before placing an order
            if (username.isEmpty()) {
                edusername.error = "Enter your name"
                return@setOnClickListener
            }
            if (userno.isEmpty()) {
                eduserno.error = "Enter your mobile number"
                return@setOnClickListener
            }
            if (!userno.matches(Regex("[0-9]{10}"))) {
                eduserno.error = "Enter a valid 10-digit number"
                return@setOnClickListener
            }

            val companyLine = scannedData.lineSequence().lastOrNull()?.trim().orEmpty()
            val cname = companyLine.substringAfter(':', "").trim()
            val label = companyLine.substringBefore(':').trim()
            if (!(label.equals("Company", ignoreCase = true) ||
                    label.equals("Comapny", ignoreCase = true)) || cname.isBlank()) {
                Toast.makeText(this, "Scan a product QR code with a company name.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val companyPrefs = getSharedPreferences("MySharedPref", MODE_PRIVATE)
            val companyMail = companyPrefs.getString("mail", "").orEmpty()
                .takeIf { companyPrefs.getString("name", "") == cname }.orEmpty()

            // FIX: disable button to prevent duplicate orders
            btn.isEnabled = false

            val orderObj = order(username, userno, scannedData, cname)
            FirebaseDatabase.getInstance().reference.child("order")
                .push()
                .setValue(orderObj)
                .addOnSuccessListener {
                    btn.isEnabled = true
                    // Send confirmation email only if we have a valid address
                    if (companyMail.isNotEmpty()) {
                        val message = buildString {
                            append("Username: $username\n")
                            append("User Mobile: $userno\n")
                            append("Product Details:\n$scannedData")
                        }
                        // FIX: duplicate Toast (mail was shown twice) removed
                        send(applicationContext, companyMail, "New Order", message).execute()
                    }
                    Toast.makeText(applicationContext, "Order placed successfully!", Toast.LENGTH_LONG).show()
                    finish()
                }
                .addOnFailureListener { e ->
                    btn.isEnabled = true
                    Toast.makeText(applicationContext, "Failed to place order: ${e.message}", Toast.LENGTH_LONG).show()
                }
        }
    }
}