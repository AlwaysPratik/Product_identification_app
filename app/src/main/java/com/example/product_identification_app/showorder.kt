package com.example.product_identification_app

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.*

class showorder : AppCompatActivity() {

    private var database: FirebaseDatabase? = null
    private var adapter: ShowPostAdapter? = null
    private var list: ArrayList<order>? = null
    private var valueEventListener: ValueEventListener? = null
    private var mDatabaseRef: DatabaseReference? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_showorder)

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerview)
        recyclerView.setHasFixedSize(true)
        recyclerView.layoutManager = LinearLayoutManager(this)

        list = ArrayList()

        // FIX: read the company name from the correct SharedPreferences file ("MySharedPref")
        // that company_register writes to — not from deprecated PreferenceManager
        val companyName = getSharedPreferences("MySharedPref", MODE_PRIVATE)
            .getString("name", "") ?: ""

        database    = FirebaseDatabase.getInstance()
        mDatabaseRef = database!!.getReference("order")

        // FIX: was hardcoded to "source code" — now dynamically queries by the
        // logged-in company's name so each company only sees their own orders
        val query: Query = if (companyName.isNotEmpty()) {
            mDatabaseRef!!.orderByChild("cname").equalTo(companyName)
        } else {
            // fallback: show all orders if company name is unavailable
            mDatabaseRef!!.orderByKey()
        }

        valueEventListener = object : ValueEventListener {
            override fun onDataChange(dataSnapshot: DataSnapshot) {
                // FIX: clear list before re-populating to avoid duplicates on data changes
                list!!.clear()
                for (data in dataSnapshot.children) {
                    val model: order? = data.getValue(order::class.java)
                    if (model != null) {
                        list!!.add(model)
                    }
                }
                if (adapter == null) {
                    adapter = ShowPostAdapter(list, applicationContext)
                    recyclerView.adapter = adapter
                } else {
                    adapter!!.notifyDataSetChanged()
                }
            }

            override fun onCancelled(error: DatabaseError) {
                // FIX: was silently swallowing errors
                android.widget.Toast.makeText(
                    applicationContext,
                    "Failed to load orders: ${error.message}",
                    android.widget.Toast.LENGTH_LONG
                ).show()
            }
        }

        query.addValueEventListener(valueEventListener!!)
    }

    override fun onDestroy() {
        super.onDestroy()
        // FIX: listener was never removed — caused memory leak and ghost callbacks
        valueEventListener?.let { mDatabaseRef?.removeEventListener(it) }
    }
}
