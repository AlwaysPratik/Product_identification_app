package com.example.product_identification_app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.FirebaseDatabase

class Addproduct : AppCompatActivity() {

    private var edname:    EditText? = null
    private var edsize:    EditText? = null
    private var edcname:   EditText? = null
    private var eddes:     EditText? = null
    private var edprice:   EditText? = null

    // Cached after a successful upload so qrcode() always has valid data
    private var uploadedName:        String? = null
    private var uploadedSize:        String? = null
    private var uploadedDescription: String? = null
    private var uploadedPrice:       String? = null
    private var uploadedCname:       String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_addproduct)

        edname  = findViewById(R.id.edname)
        edsize  = findViewById(R.id.edsize)
        eddes   = findViewById(R.id.eddes)
        edprice = findViewById(R.id.edprice)
        edcname = findViewById(R.id.edcompanyname)
    }

    // Called from XML onClick
    fun UploadData(view: View?) {
        val name        = edname!!.text.toString().trim()
        val size        = edsize!!.text.toString().trim()
        val description = eddes!!.text.toString().trim()
        val price       = edprice!!.text.toString().trim()
        val cname       = edcname!!.text.toString().trim()

        // FIX: all fields were uploaded with zero validation – add guards
        if (name.isEmpty()) {
            edname!!.error = "Enter product name"
            return
        }
        if (size.isEmpty()) {
            edsize!!.error = "Enter product size"
            return
        }
        if (description.isEmpty()) {
            eddes!!.error = "Enter product description"
            return
        }
        if (price.isEmpty()) {
            edprice!!.error = "Enter price"
            return
        }
        // FIX: price must be a positive number
        val priceDouble = price.toDoubleOrNull()
        if (priceDouble == null || priceDouble <= 0) {
            edprice!!.error = "Enter a valid positive price"
            return
        }
        if (cname.isEmpty()) {
            edcname!!.error = "Enter company name"
            return
        }

        val productData = FirebaseDatabase.getInstance().reference.child("product")
        val serviceObj  = service(name, size, price, description, cname)

        productData.push().setValue(serviceObj)
            .addOnSuccessListener {
                // FIX: cache only after successful upload (was cached before upload)
                uploadedName        = name
                uploadedSize        = size
                uploadedDescription = description
                uploadedPrice       = price
                uploadedCname       = cname
                Toast.makeText(applicationContext, "Product uploaded successfully", Toast.LENGTH_LONG).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(applicationContext, "Upload failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

    // Called from XML onClick
    fun qrcode(view: View?) {
        // FIX: guard – don't launch QR screen if upload was never completed
        if (uploadedName == null) {
            Toast.makeText(applicationContext, "Please upload the product first", Toast.LENGTH_SHORT).show()
            return
        }

        val intent = Intent(applicationContext, generateqrcode::class.java).apply {
            putExtra("name",  uploadedName)
            putExtra("size",  uploadedSize)
            putExtra("price", uploadedPrice)
            putExtra("des",   uploadedDescription)
            putExtra("cname", uploadedCname)
        }
        startActivity(intent)
    }
}