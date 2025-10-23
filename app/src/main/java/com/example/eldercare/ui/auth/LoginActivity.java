package com.example.eldercare.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.example.eldercare.R;
import com.example.eldercare.core.SessionManager;
import com.example.eldercare.ui.home.HomeActivity;

public class LoginActivity extends AppCompatActivity {

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        EditText edtEmail = findViewById(R.id.edtEmail);
        EditText edtPassword = findViewById(R.id.edtPassword);
        Button btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> {
            // TODO: call login API thật. Tạm thời login “fake”
            new SessionManager(this).setLoggedIn(true);
            startActivity(new Intent(this, HomeActivity.class));
            finish();
        });
    }
}
