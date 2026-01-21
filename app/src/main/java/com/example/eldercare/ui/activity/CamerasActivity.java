package com.example.eldercare.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.eldercare.R;
import com.example.eldercare.ui.activity.ReportsActivity;
import com.example.eldercare.ui.activity.MjpegStreamView;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class CamerasActivity extends AppCompatActivity {

    // URL stream từ MaixCAM Lite (chỉnh IP theo của bạn)
    private static final String STREAM_LIVING_ROOM = "http://192.168.39.153:8080/stream";

    private MjpegStreamView mjpegStreamView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cameras);

        ImageView btnAddDevice = findViewById(R.id.btnAddDevice);
        btnAddDevice.setOnClickListener(v -> {
            Intent intent = new Intent(CamerasActivity.this, AddDeviceActivity.class);
            startActivity(intent);
        });

        // ====== Lấy view video từ XML ======
        mjpegStreamView = findViewById(R.id.liveStreamView);

        // ====== Bắt đầu phát stream ======
        if (mjpegStreamView != null) {
            mjpegStreamView.startStream(STREAM_LIVING_ROOM);
        }

        // ====== Click vào ảnh camera để mở LiveViewActivity ======
        ImageView imgCam1 = findViewById(R.id.imgCam1);

        imgCam1.setOnClickListener(v ->
                openLiveStream(STREAM_LIVING_ROOM, "Living Room"));

        // ====== Bottom Navigation ======
        setupBottomNav();
    }

    private void openLiveStream(String url, String title) {
        Intent i = new Intent(this, LiveViewActivity.class);
        i.putExtra("stream_url", url);
        i.putExtra("camera_name", title);
        startActivity(i);
    }

    private void setupBottomNav() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.menu_cameras);

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.menu_home) {
                startActivity(new Intent(this, HomeActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.menu_cameras) {
                // đang ở Cameras
                return true;
            } else if (id == R.id.menu_reports) {
                startActivity(new Intent(this, ReportsActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.menu_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                overridePendingTransition(0, 0);
                return true;
            }

            return false;
        });
    }


    @Override
    protected void onPause() {
        super.onPause();
        if (mjpegStreamView != null) {
            mjpegStreamView.stopStream();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mjpegStreamView != null) {
            mjpegStreamView.startStream(STREAM_LIVING_ROOM);
        }
    }
}
