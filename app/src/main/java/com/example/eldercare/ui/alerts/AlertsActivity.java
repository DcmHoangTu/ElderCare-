package com.example.eldercare.ui.alerts;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.example.eldercare.R;
import com.example.eldercare.data.local.AppDatabase;
import com.example.eldercare.data.model.Alert;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class AlertsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_alerts);

        RecyclerView rv = findViewById(R.id.rvAlerts);
        rv.setLayoutManager(new LinearLayoutManager(this));

        // ✅ Khởi tạo Room database cục bộ (không cần App.java)
        AppDatabase db = Room.databaseBuilder(
                getApplicationContext(),
                AppDatabase.class,
                "eldercare.db"
        ).build();

        // Lấy dữ liệu trong background thread
        new Thread(() -> {
            List<Alert> list = db.alertDao().getAll();
            runOnUiThread(() -> rv.setAdapter(new AlertAdapter(list)));
        }).start();
    }

    // -------- Adapter đơn giản cho danh sách cảnh báo --------
    static class AlertAdapter extends RecyclerView.Adapter<AlertAdapter.VH> {
        private final List<Alert> data;
        private final SimpleDateFormat fmt = new SimpleDateFormat("HH:mm dd/MM", Locale.getDefault());

        AlertAdapter(List<Alert> data) { this.data = data; }

        static class VH extends RecyclerView.ViewHolder {
            TextView title, sub;
            VH(@NonNull View v) {
                super(v);
                title = v.findViewById(R.id.txtTitle);
                sub   = v.findViewById(R.id.txtSub);
            }
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_alert, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            Alert a = data.get(position);
            String when = fmt.format(a.ts);
            h.title.setText(a.type + " • " + when);
            h.sub.setText(a.message != null ? a.message : "");
        }

        @Override
        public int getItemCount() {
            return data != null ? data.size() : 0;
        }
    }
}
