package com.example.eldercare;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.eldercare.core.SessionManager;
import com.example.eldercare.ui.activity.LoginActivity;
import com.example.eldercare.ui.activity.HomeActivity;

public class MainActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SessionManager sm = new SessionManager(this);
        if (sm.isLoggedIn()) startActivity(new Intent(this, HomeActivity.class));
        else startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}
