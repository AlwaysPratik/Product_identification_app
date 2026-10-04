package com.example.product_identification_app

import android.annotation.SuppressLint
import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth


class company_login : AppCompatActivity() {

    lateinit var auth: FirebaseAuth

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_company_login)

        val edemail = findViewById<EditText>(R.id.edemail)
        val edpassword = findViewById<EditText>(R.id.edpassword)

        val btnlogin = findViewById<Button>(R.id.btnlogin)


        //login
        btnlogin.setOnClickListener {

            if (edemail.text.isEmpty()) {
                edemail.setError("Enter Email Id")
                return@setOnClickListener
            } else if (edpassword.text.isEmpty()) {
                edpassword.setError("Enter Password")
                return@setOnClickListener
            }

            if (edemail.text.toString() == "company@gmail.com" && edpassword.text.toString() == "1234") {
                Toast.makeText(applicationContext, "Success", Toast.LENGTH_LONG).show()
                val intent = Intent(applicationContext, company_dash::class.java)
                startActivity(intent)
            }


//
        }

        //forgot password

    }
}





