package com.example.product_identification_app

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.Toast

class HelpActivity : LabelLensActivity() {
    private val projectUrl = "https://github.com/AlwaysPratik/Product_identification_app"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_help)

        findViewById<Button>(R.id.contact_developer).setOnClickListener {
            try {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("$projectUrl/issues")))
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(this, R.string.browser_unavailable, Toast.LENGTH_SHORT).show()
            }
        }
        findViewById<Button>(R.id.share_project).setOnClickListener {
            val share = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, getString(R.string.share_project_message, projectUrl))
            }
            startActivity(Intent.createChooser(share, getString(R.string.share_project)))
        }
    }
}
