package com.example.product_identification_app

import android.content.Intent
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.google.firebase.auth.FirebaseAuth

abstract class LabelLensActivity : AppCompatActivity() {
    protected open val isDashboard = false

    override fun setContentView(layoutResID: Int) {
        super.setContentView(R.layout.activity_navigation)
        val content = findViewById<FrameLayout>(R.id.navigation_content)
        layoutInflater.inflate(layoutResID, content, true)

        val toolbar = findViewById<Toolbar>(R.id.navigation_toolbar)
        toolbar.setTitle(R.string.app_name)
        if (isDashboard) {
            toolbar.menu.add(R.string.sign_out).setShowAsAction(
                android.view.MenuItem.SHOW_AS_ACTION_ALWAYS
            )
            toolbar.setOnMenuItemClickListener {
                FirebaseAuth.getInstance().signOut()
                startActivity(Intent(this, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                })
                true
            }
        } else {
            toolbar.setNavigationIcon(R.drawable.ic_navigate_back)
            toolbar.setNavigationContentDescription(R.string.navigate_back)
            toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
        }
    }
}
