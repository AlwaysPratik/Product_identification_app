package com.example.product_identification_app

import android.content.Intent
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.google.firebase.auth.FirebaseAuth

abstract class LabelLensActivity : AppCompatActivity() {
    protected open val isDashboard = false
    private var restoredScreen = false

    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        super.onCreate(savedInstanceState)
        restoredScreen = savedInstanceState != null
    }

    override fun setContentView(layoutResID: Int) {
        super.setContentView(R.layout.activity_navigation)
        val content = findViewById<FrameLayout>(R.id.navigation_content)
        layoutInflater.inflate(layoutResID, content, true)
        if (!restoredScreen) UiMotion.reveal(content, 12f)

        val toolbar = findViewById<Toolbar>(R.id.navigation_toolbar)
        if (isDashboard) {
            toolbar.menu.add(R.string.sign_out).setShowAsAction(
                android.view.MenuItem.SHOW_AS_ACTION_ALWAYS
            )
            val help = toolbar.menu.add(R.string.help_feedback)
            toolbar.setOnMenuItemClickListener { item ->
                if (item == help) {
                    startActivity(Intent(this, HelpActivity::class.java))
                    return@setOnMenuItemClickListener true
                }
                FirebaseAuth.getInstance().signOut()
                startActivity(Intent(this, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                })
                true
            }
            findViewById<android.widget.Button>(R.id.dashboard_demo).setOnClickListener {
                startActivity(generateqrcode.demoIntent(this))
            }
            findViewById<android.widget.Button>(R.id.dashboard_help).setOnClickListener {
                startActivity(Intent(this, HelpActivity::class.java))
            }
        } else {
            toolbar.setNavigationIcon(R.drawable.ic_navigate_back)
            toolbar.setNavigationContentDescription(R.string.navigate_back)
            toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
        }
    }
}
