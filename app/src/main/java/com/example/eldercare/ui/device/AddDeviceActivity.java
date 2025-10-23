package com.example.eldercare.ui.device;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.eldercare.R;

public class AddDeviceActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_device);

        EditText edtId = findViewById(R.id.edtDeviceId);
        Button btnBind = findViewById(R.id.btnBind);

        btnBind.setOnClickListener(v -> {
            String id = edtId.getText().toString().trim();
            if (id.isEmpty()) { Toast.makeText(this, "Enter device id", Toast.LENGTH_SHORT).show(); return; }
            // TODO: gọi API bind thiết bị
            Toast.makeText(this, "Bound device " + id, Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
