package com.example.product_identification_app;

import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import java.util.HashMap;
import java.util.Map;

public class verification extends AppCompatActivity {

    EditText edname, edno;
    Button btn;
    TextView tvResult;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_verification);

        edname   = findViewById(R.id.edcompanyname);
        edno     = findViewById(R.id.edlicenceno);
        btn      = findViewById(R.id.button);

        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String licenceNo = edno.getText().toString().trim();

                // FIX: empty input was passed directly to verify(), returning null and crashing Toast
                if (licenceNo.isEmpty()) {
                    edno.setError("Enter a licence number");
                    return;
                }
                verify(licenceNo);
            }
        });
    }

    private void verify(String no) {
        Map<String, String> licenceDb = new HashMap<>();
        licenceDb.put("60231SHBFHJN", "Valid");
        licenceDb.put("37568HUSBHIJ", "Invalid");
        licenceDb.put("64967TTFVJDC", "Valid");

        String result = licenceDb.get(no);

        // FIX: capitalCities.get(no) returned null for unknown keys →
        // Toast.makeText(null) → NullPointerException crash
        if (result == null) {
            Toast.makeText(getApplicationContext(),
                    "Licence number not found in database", Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(getApplicationContext(), "Status: " + result, Toast.LENGTH_LONG).show();
        }
    }
}