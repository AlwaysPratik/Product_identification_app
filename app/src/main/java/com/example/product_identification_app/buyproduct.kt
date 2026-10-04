package com.example.product_identification_app

import android.annotation.SuppressLint
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.FirebaseDatabase

class buyproduct : AppCompatActivity() {

    var mail:String?=null


    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_buyproduct)

        val edusername = findViewById<EditText>(R.id.edusername)
        val eduserno = findViewById<EditText>(R.id.eduserno)

        val btn = findViewById<Button>(R.id.btnsubmit)
        btn.setOnClickListener {

            val sh = getSharedPreferences("MySharedPref", MODE_PRIVATE)

            mail = sh.getString("mail", "")
            Toast.makeText(applicationContext, mail.toString(), Toast.LENGTH_LONG).show()

            val cname = getSharedPreferences("My", MODE_PRIVATE)

            val name = cname.getString("cname", "")
            Toast.makeText(applicationContext, mail.toString(), Toast.LENGTH_LONG).show()


            val data = intent.getStringExtra("data")

            val firedata = FirebaseDatabase.getInstance().reference.child("order")
            val order = order(edusername.text.toString(),eduserno.text.toString(),data,name)



            firedata.push().setValue(order)

            val sb = StringBuffer()
            sb.append("Username  ").append(edusername.text.toString())
            sb.append(System.getProperty("line.separator"))


            sb.append("User Mobile no ").append(eduserno.text.toString())
            sb.append(System.getProperty("line.separator"))
            sb.append("details ").append(data)


            val msg =sb.toString()

            val s = send(applicationContext,mail,"order",msg)
            s.execute()
        }




    }
}