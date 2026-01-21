package com.example.eldercare.ui.activity;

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

public class SensorsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);

        RecyclerView rv = findViewById(R.id.rvReports);   // ✅ Đổi id đúng với RecyclerView trong activity_reports
        rv.setLayoutManager(new LinearLayoutManager(this));

        // Khởi tạo Room database cục bộ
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

    // -------- Adapter cho danh sách Alert --------
    static class AlertAdapter extends RecyclerView.Adapter<AlertAdapter.VH> {

        private final List<Alert> data;
        private final SimpleDateFormat fmt =
                new SimpleDateFormat("HH:mm dd/MM", Locale.getDefault());

        AlertAdapter(List<Alert> data) {
            this.data = data;
        }

        // ViewHolder
        static class VH extends RecyclerView.ViewHolder {
            TextView txtName, txtRoom, txtStatus;

            VH(@NonNull View v) {
                super(v);
                txtName   = v.findViewById(R.id.txtSensorName);     // ✅ id mới
                txtRoom   = v.findViewById(R.id.txtSensorRoom);     // ✅ id mới
                txtStatus = v.findViewById(R.id.txtSensorStatus);   // ✅ id mới
            }
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_safety_sensor, parent, false);  // ✅ layout mới
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            Alert a = data.get(position);

            h.txtName.setText(a.type);
            h.txtRoom.setText(a.message != null ? a.message : "No message");

            String formattedTime = fmt.format(a.ts);
            h.txtStatus.setText(formattedTime);  // hoặc trạng thái cảm biến nếu bạn muốn
        }

        @Override
        public int getItemCount() {
            return data != null ? data.size() : 0;
        }
    }
}
