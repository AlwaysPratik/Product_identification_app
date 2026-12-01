package com.example.product_identification_app;

import androidx.activity.result.ActivityResultLauncher;
import androidx.appcompat.app.AlertDialog;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;

public class scancode extends LabelLensActivity {

    Button btnscan;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scancode);
        btnscan = findViewById(R.id.button2);

        btnscan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ScanCode();
            }
        });
    }

    private void ScanCode() {
        ScanOptions options = new ScanOptions();
        options.setPrompt("Volume up to flash on");
        options.setBeepEnabled(true);
        options.setOrientationLocked(true);
        options.setCaptureActivity(CaptureAct.class);
        barLauncher.launch(options);
    }

    // FIX: renamed barLaucher → barLauncher (typo fix for clarity)
    ActivityResultLauncher<ScanOptions> barLauncher = registerForActivityResult(new ScanContract(), result -> {
        String contents = result.getContents();
        if (contents != null) {
            if (contents.startsWith(generateqrcode.DEMO_QR_HEADER + "\n")) {
                new AlertDialog.Builder(this)
                        .setTitle(R.string.sample_qr_title)
                        .setMessage(R.string.sample_qr_scanned)
                        .setPositiveButton(android.R.string.ok, null)
                        .show();
                return;
            }
            AlertDialog.Builder builder = new AlertDialog.Builder(scancode.this);
            builder.setTitle("Scanned Product");
            builder.setMessage(result.getContents());

            builder.setPositiveButton("Buy", (dialogInterface, i) -> {
                Intent intent = new Intent(getApplicationContext(), buyproduct.class);
                intent.putExtra("data", result.getContents());
                startActivity(intent);
            });

            // FIX: dialog had no way to be dismissed without tapping "Buy"
            // Added a Cancel/Close button so the user can go back
            builder.setNegativeButton("Cancel", (dialogInterface, i) -> dialogInterface.dismiss());

            // FIX: setCancelable(false) was implied by missing negative button;
            // now the dialog is properly cancellable
            builder.setCancelable(true);
            builder.show();
        } else {
            // FIX: no feedback was shown when scan was cancelled or failed
            Toast.makeText(this, "Scan cancelled", Toast.LENGTH_SHORT).show();
        }
    });
}