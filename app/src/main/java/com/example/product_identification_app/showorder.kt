package com.example.product_identification_app

import android.content.Intent
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.preference.PreferenceManager
import android.widget.SearchView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.*

class showorder : AppCompatActivity() {
    private var database: FirebaseDatabase? = null
    private var ref: DatabaseReference? = null

    private var adapter:ShowPostAdapter?=null
    private var list: ArrayList<order>? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_showorder)

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerview)
        recyclerView.setHasFixedSize(true)
        recyclerView.setLayoutManager(LinearLayoutManager(this))

        list = ArrayList()


        var sharedpreferences: SharedPreferences? = null
        val mSharedPreference = PreferenceManager.getDefaultSharedPreferences(baseContext)
        val bname = mSharedPreference.getString("name", "DEFAULT")


        database = FirebaseDatabase.getInstance()


        val mDatabaseRef = FirebaseDatabase.getInstance().getReference("order")

        val query: Query = mDatabaseRef.orderByChild("cname").equalTo("source code")

        query.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(dataSnapshot: DataSnapshot) {
                for (data in dataSnapshot.children) {
                    println(data)

                    val models:order? = data.getValue(order::class.java)
                    println(models)
                    if (models != null) {
                        list!!.add(models)
                    }
                }

                adapter = ShowPostAdapter(list,applicationContext)
                recyclerView.adapter = adapter

            }

            override fun onCancelled(databaseError: DatabaseError) {}
        })




    }
}
