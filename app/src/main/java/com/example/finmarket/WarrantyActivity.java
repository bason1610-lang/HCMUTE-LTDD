package com.example.finmarket;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class WarrantyActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_warranty);

        findViewById(R.id.btn_warranty_back).setOnClickListener(v -> finish());
    }
}
