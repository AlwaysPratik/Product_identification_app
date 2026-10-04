package com.example.product_identification_app;

import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import java.util.HashMap;

public class verification extends AppCompatActivity {

    EditText edname,edno;
    Button btn;


    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_verification);

        edname = findViewById(R.id.edcompanyname);
        edno = findViewById(R.id.edlicenceno);

        btn = findViewById(R.id.button);

        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                verify(edno.getText().toString());

            }
        });

    }

    private void verify(String no) {



        HashMap<String, String> capitalCities = new HashMap<String, String>();

        // Add keys and values (Country, City)
        capitalCities.put("60231SHBFHJN", "Valid");
        capitalCities.put("37568HUSBHIJ", "Invalid");
        capitalCities.put("64967TTFVJDC", "Valid");


        Toast.makeText(getApplicationContext(),capitalCities.get(no),Toast.LENGTH_LONG).show();




    }
}