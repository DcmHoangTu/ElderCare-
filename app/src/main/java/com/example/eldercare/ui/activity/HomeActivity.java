package com.example.eldercare.ui.activity;

import android.Manifest;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.RequiresPermission;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;

import android.app.NotificationChannel;
import android.app.NotificationManager;

import com.example.eldercare.R;
import com.example.eldercare.data.local.AppDatabase;
import com.example.eldercare.data.model.Alert;
import com.example.eldercare.data.model.LiveCameraItem;
import com.example.eldercare.data.model.SafetySensorItem;
import com.example.eldercare.ui.adapter.LiveCameraAdapter;
import com.example.eldercare.ui.adapter.SafetySensorAdapter;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public class HomeActivity extends AppCompatActivity {

    // ========================== ThingsBoard Config ==========================
    private static final String TB_BASE_URL = "https://demo.thingsboard.io/";

    // JWT TOKEN (không có chữ Bearer)
    private static final String TB_JWT =
            "eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJob2FuZ3R1MTIyMDAzQGdtYWlsLmNvbSIsInVzZXJJZCI6ImMxMTRhNjIwLTlmNjMtMTFmMC04Yzk1LTc1MzYwMzdhODVkZiIsInNjb3BlcyI6WyJURU5BTlRfQURNSU4iXSwic2Vzc2lvbklkIjoiNDcwYThmOWMtYmEzOC00NzgzLTk3MWYtNmI1NDNhN2U4YTc4IiwiZXhwIjoxNzY2ODc4ODI1LCJpc3MiOiJ0aGluZ3Nib2FyZC5pbyIsImlhdCI6MTc2NTA3ODgyNSwiZmlyc3ROYW1lIjoiVMO6IiwibGFzdE5hbWUiOiJIb8OgbmciLCJlbmFibGVkIjp0cnVlLCJwcml2YWN5UG9saWN5QWNjZXB0ZWQiOnRydWUsImlzUHVibGljIjpmYWxzZSwidGVuYW50SWQiOiJjMGZiNzhkMC05ZjYzLTExZjAtOGM5NS03NTM2MDM3YTg1ZGYiLCJjdXN0b21lcklkIjoiMTM4MTQwMDAtMWRkMi0xMWIyLTgwODAtODA4MDgwODA4MDgwIn0.TgC3Q9cST6hFproqav4ONkdEHonpsueGQuWbZaoU6sA_NThurPfdq5wqO_FUa7EGhBgfivSQ57qhxBsRtFB9XA";

    // Device ID trên ThingsBoard
    private static final String TB_DEVICE_ID = "7007f100-9f64-11f0-8c95-7536037a85df";

    // ========================== UI Elements ==========================
    private RecyclerView rvSensors;
    private List<SafetySensorItem> sensorList;
    private SafetySensorAdapter safetyAdapter;

    // ========================== TB & DB ==========================
    private TbApi tbApi;
    private AppDatabase db;

    // Poll telemetry
    private final Handler telemetryHandler = new Handler(Looper.getMainLooper());
    private static final long REFRESH_INTERVAL_MS = 2000;

    private final Runnable telemetryRunnable = new Runnable() {
        @Override
        public void run() {
            loadTelemetry();
            telemetryHandler.postDelayed(this, REFRESH_INTERVAL_MS);
        }
    };

    // Nhớ trạng thái để không spam
    private boolean lastFallAlert = false;   // cho fall
    private boolean lastEnvAlert  = false;   // cho fire/gas

    // ========================== Retrofit API Interface ==========================
    private interface TbApi {
        @GET("api/plugins/telemetry/DEVICE/{deviceId}/values/timeseries")
        Call<JsonObject> getLatestTelemetry(
                @Path("deviceId") String deviceId,
                @Query("keys") String keys
        );
    }

    // ========================== OnCreate ==========================
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // DB local để lưu Alert cho màn Reports
        db = Room.databaseBuilder(
                getApplicationContext(),
                AppDatabase.class,
                "eldercare.db"
        ).build();

        initTbApi();
        setupBottomNav();
        setupLiveCameras();
        setupSensors();

        loadTelemetry();
    }

    // ========================== Bottom Navigation ==========================
    private void setupBottomNav() {
        BottomNavigationView nav = findViewById(R.id.bottomNav);
        nav.setSelectedItemId(R.id.menu_home);

        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.menu_home) {
                // đang ở Home rồi
                return true;
            }

            if (id == R.id.menu_cameras) {
                startActivity(new Intent(this, CamerasActivity.class));
                overridePendingTransition(0, 0);
                return true;
            }

            if (id == R.id.menu_reports) {
                startActivity(new Intent(this, ReportsActivity.class));
                overridePendingTransition(0, 0);
                return true;
            }

            if (id == R.id.menu_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                overridePendingTransition(0, 0);
                return true;
            }

            return false;
        });
    }

    // ========================== Live Cameras ==========================
    private void setupLiveCameras() {
        RecyclerView rv = findViewById(R.id.rvLiveCameras);
        rv.setLayoutManager(new LinearLayoutManager(this));

        List<LiveCameraItem> list = new ArrayList<>();
        list.add(new LiveCameraItem(
                "Living Room",
                "MaixCAM Lite stream",
                true,
                "Active",
                "",
                "http://192.168.39.153:8080/stream"
        ));

        rv.setAdapter(new LiveCameraAdapter(list));
    }

    // ========================== Safety Sensors ==========================
    private void setupSensors() {
        rvSensors = findViewById(R.id.rvSafetySensors);
        rvSensors.setLayoutManager(new GridLayoutManager(this, 2));

        sensorList = new ArrayList<>();
        sensorList.add(new SafetySensorItem("Fire Detector",  "Kitchen & Living Room", "Normal", false, "🔥"));
        sensorList.add(new SafetySensorItem("Smoke Sensor",   "All Rooms",             "Normal", false, "🌫"));
        sensorList.add(new SafetySensorItem("Motion",         "Living Room",           "Detected", true, "🏃"));
        sensorList.add(new SafetySensorItem("Fall Detected",  "No fall today",         "Normal", false, "🧍"));

        safetyAdapter = new SafetySensorAdapter(sensorList);
        rvSensors.setAdapter(safetyAdapter);
    }

    // ========================== Retrofit Init ==========================
    private void initTbApi() {
        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(chain -> {
                    Request req = chain.request().newBuilder()
                            .header("X-Authorization", "Bearer " + TB_JWT)
                            .build();
                    return chain.proceed(req);
                })
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(TB_BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        tbApi = retrofit.create(TbApi.class);
    }

    // ========================== Load Telemetry ==========================
    private void loadTelemetry() {
        String keys = "smoke,flame_percent,flame_adc,buzzer,status,fall_status";

        tbApi.getLatestTelemetry(TB_DEVICE_ID, keys)
                .enqueue(new Callback<JsonObject>() {
                    @Override
                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                        if (!response.isSuccessful()) {
                            String err = "";
                            try {
                                err = response.errorBody() != null ? response.errorBody().string() : "";
                            } catch (Exception ignored) {}
                            Log.e("TB_DATA", "❌ HTTP " + response.code() + " : " + err);
                            return;
                        }

                        JsonObject root = response.body();
                        if (root == null) {
                            Log.e("TB_DATA", "❌ Root NULL");
                            return;
                        }
                        Log.d("TB_DATA", "✅ JSON: " + root);

                        // ====== LẤY TELEMETRY ======
                        String smoke          = getLatestValue(root, "smoke");
                        String flamePercent   = getLatestValue(root, "flame_percent");
                        String flameIrStr     = getLatestValue(root, "flame_adc");   // IR raw 0–4095
                        String status         = getLatestValue(root, "status");
                        String fall           = getLatestValue(root, "fall_status");

                        // ====== PARSE GIÁ TRỊ SỐ ======
                        int smokeValue    = -1;
                        int flamePctValue = -1;
                        int flameIr       = -1;

                        try {
                            if (!smoke.isEmpty()) smokeValue = Integer.parseInt(smoke);
                        } catch (Exception ignored) {}

                        try {
                            if (!flamePercent.isEmpty()) flamePctValue = Integer.parseInt(flamePercent);
                        } catch (Exception ignored) {}

                        try {
                            if (!flameIrStr.isEmpty()) flameIr = Integer.parseInt(flameIrStr);
                        } catch (Exception ignored) {}

                        // ====== Smoke: Normal / Warning / Alert (ppm) ======
                        String  smokeStatus  = "Normal";
                        boolean smokeIsAlert = false;
                        if (smokeValue > 3000) {
                            smokeStatus  = "Alert";
                            smokeIsAlert = true;
                        } else if (smokeValue > 2000) {
                            smokeStatus  = "Warning";
                            smokeIsAlert = true;
                        }

                        // ====== Fire (Flame IR): 3000–4095 = Normal, <1500 Warning, <800 Alert ======
                        String  fireStatus  = "Normal";
                        boolean fireIsAlert = false;

                        if (flameIr >= 0) {
                            // Ưu tiên dùng IR: càng thấp càng nguy hiểm
                            if (flameIr < 800) {
                                fireStatus  = "Alert";    // lửa rất mạnh
                                fireIsAlert = true;
                            } else if (flameIr < 1500) {
                                fireStatus  = "Warning";  // có lửa
                                fireIsAlert = true;
                            } else {
                                fireStatus  = "Normal";   // không lửa
                                fireIsAlert = false;
                            }
                        } else {
                            // Nếu chưa có IR thì fallback dùng phần trăm (tuỳ bạn có dùng hay không)
                            if (flamePctValue >= 80
                                    || "FIRE".equalsIgnoreCase(status)
                                    || "HIGH".equalsIgnoreCase(status)) {
                                fireStatus  = "Alert";
                                fireIsAlert = true;
                            } else if (flamePctValue >= 40) {
                                fireStatus  = "Warning";
                                fireIsAlert = true;
                            }
                        }

                        boolean isEnvAlert = smokeIsAlert || fireIsAlert
                                || "HIGH".equalsIgnoreCase(status)
                                || "FIRE".equalsIgnoreCase(status);

                        boolean isFallAlert = "ALERT".equalsIgnoreCase(fall);

                        // ====== MAP VÀO UI ======
                        for (SafetySensorItem item : sensorList) {

                            if (item.name.equals("Smoke Sensor")) {
                                item.subtitle = smoke.isEmpty() ? "All Rooms" : smoke;
                                item.status   = smokeStatus;      // Normal / Warning / Alert
                                item.isAlert  = smokeIsAlert;     // Warning & Alert đều tô màu
                            }

                            if (item.name.equals("Fire Detector")) {
                                // Hiển thị IR là chính; nếu thiếu thì fallback về %
                                if (!flameIrStr.isEmpty()) {
                                    item.subtitle = flameIrStr + " IR";
                                } else if (!flamePercent.isEmpty()) {
                                    item.subtitle = flamePercent + " %";
                                } else {
                                    item.subtitle = "Kitchen & Living Room";
                                }

                                item.status  = fireStatus;        // Normal / Warning / Alert
                                item.isAlert = fireIsAlert;
                            }

                            if (item.name.equals("Fall Detected")) {
                                if (isFallAlert) {
                                    item.subtitle = "Fall detected!";
                                    item.status   = "Alert";
                                    item.isAlert  = true;
                                } else {
                                    item.subtitle = "No fall today";
                                    item.status   = "Normal";
                                    item.isAlert  = false;
                                }
                            }
                        }

                        // ====== LƯU ALERT CHO LỬA / KHÓI (chỉ khi từ NORMAL -> ALERT) ======
                        if (isEnvAlert && !lastEnvAlert) {
                            String msg = "Smoke: " + smoke
                                    + ", FlameIR: " + flameIrStr
                                    + ", Flame%: " + flamePercent
                                    + ", status: " + status;
                            saveAlert("Fire / Gas Alert", msg);
                        }
                        lastEnvAlert = isEnvAlert;

                        // ====== LƯU ALERT + NOTIFICATION CHO FALL ======
                        if (isFallAlert && !lastFallAlert) {
                            saveAlert("Fall Detected",
                                    "Camera detected a fall in the living room.");
                            showFallNotification();
                        }
                        lastFallAlert = isFallAlert;

                        runOnUiThread(() -> safetyAdapter.notifyDataSetChanged());
                    }

                    @Override
                    public void onFailure(Call<JsonObject> call, Throwable t) {
                        Log.e("TB_DATA", "❌ API failed: " + t.getMessage());
                    }
                });
    }

    // ========================== Helper ==========================
    private String getLatestValue(JsonObject root, String key) {
        try {
            if (!root.has(key)) return "";
            JsonArray arr = root.getAsJsonArray(key);
            if (arr.size() == 0) return "";
            return arr.get(0).getAsJsonObject().get("value").getAsString();
        } catch (Exception e) {
            return "";
        }
    }

    // Lưu Alert vào Room để màn Reports đọc được
    private void saveAlert(String type, String message) {
        if (db == null) return;

        new Thread(() -> {
            try {
                Alert a = new Alert();
                a.deviceId = TB_DEVICE_ID;
                a.type = type;
                a.message = message;
                a.ts = System.currentTimeMillis();
                a.snapshotUrl = null;
                db.alertDao().insert(a);
            } catch (Exception e) {
                Log.e("HOME_DB", "Error saving alert", e);
            }
        }).start();
    }

    // Notification khi phát hiện ngã
    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    private void showFallNotification() {
        String channelId = "fall_alert_channel";

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel(
                    channelId,
                    "Fall Alerts",
                    NotificationManager.IMPORTANCE_HIGH
            );
            NotificationManager sysNm =
                    (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            if (sysNm != null) {
                sysNm.createNotificationChannel(ch);
            }
        }

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(this, channelId)
                        .setSmallIcon(R.drawable.ic_launcher)
                        .setContentTitle("ElderCare+ Alert")
                        .setContentText("A fall has been detected by the camera.")
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setAutoCancel(true);

        NotificationManagerCompat nm = NotificationManagerCompat.from(this);
        try {
            nm.notify(1001, builder.build());
        } catch (SecurityException e) {
            // Nếu chưa cấp quyền POST_NOTIFICATIONS thì chỉ log, tránh crash
            Log.e("HOME_NOTIFY", "Notification permission not granted", e);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        telemetryHandler.post(telemetryRunnable);
    }

    @Override
    protected void onPause() {
        super.onPause();
        telemetryHandler.removeCallbacks(telemetryRunnable);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        telemetryHandler.removeCallbacks(telemetryRunnable);
    }
}
