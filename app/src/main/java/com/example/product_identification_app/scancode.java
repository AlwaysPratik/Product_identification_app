package com.example.product_identification_app;

import androidx.activity.result.ActivityResultLauncher;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;

public class scancode extends AppCompatActivity {

    Button btnscan;
String mail;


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
        barLaucher.launch(options);
    }

    ActivityResultLauncher<ScanOptions> barLaucher = registerForActivityResult(new ScanContract(),result -> {


        if(result.getContents() !=null)
        {
            AlertDialog.Builder builder = new AlertDialog.Builder(scancode.this);
            builder.setTitle("result");
            builder.setMessage(result.getContents());

            builder.setPositiveButton("buy", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialogInterface, int i) {

                    Intent intent = new Intent(getApplicationContext(),buyproduct.class);

                    intent.putExtra("data",result.getContents());

                    startActivity(intent);

                }
            }).show();
        }
    });
}