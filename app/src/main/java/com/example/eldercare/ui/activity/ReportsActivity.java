package com.example.eldercare.ui.activity;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;

import com.example.eldercare.R;
import com.example.eldercare.data.local.AppDatabase;
import com.example.eldercare.data.model.Alert;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReportsActivity extends AppCompatActivity {

    private RecyclerView rvReports;
    private AppDatabase db;

    // Handler để auto refresh danh sách report
    private final Handler reportsHandler = new Handler(Looper.getMainLooper());
    private static final long REPORTS_REFRESH_MS = 3000; // 3s

    private final Runnable reportsRunnable = new Runnable() {
        @Override
        public void run() {
            loadReports(); // đọc lại DB và cập nhật RecyclerView
            reportsHandler.postDelayed(this, REPORTS_REFRESH_MS);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);

        // Lịch tuần realtime
        initWeekCalendar();

        rvReports = findViewById(R.id.rvReports);
        rvReports.setLayoutManager(new LinearLayoutManager(this));

        db = Room.databaseBuilder(
                getApplicationContext(),
                AppDatabase.class,
                "eldercare.db"
        ).build();

        loadReports();
        setupBottomNav();
    }

    // ==========================================================
    //                      CALENDAR REALTIME
    // ==========================================================
    private void initWeekCalendar() {
        // Các view tên ngày
        TextView[] dayNameViews = new TextView[]{
                findViewById(R.id.tvDayName1),
                findViewById(R.id.tvDayName2),
                findViewById(R.id.tvDayName3),
                findViewById(R.id.tvDayName4),
                findViewById(R.id.tvDayName5),
                findViewById(R.id.tvDayName6),
                findViewById(R.id.tvDayName7)
        };

        // Các view số ngày
        TextView[] dayNumViews = new TextView[]{
                findViewById(R.id.tvDayNum1),
                findViewById(R.id.tvDayNum2),
                findViewById(R.id.tvDayNum3),
                findViewById(R.id.tvDayNum4),
                findViewById(R.id.tvDayNum5),
                findViewById(R.id.tvDayNum6),
                findViewById(R.id.tvDayNum7)
        };

        // Block để đổi background khi là hôm nay
        LinearLayout[] dayBlocks = new LinearLayout[]{
                findViewById(R.id.dayItem1),
                findViewById(R.id.dayItem2),
                findViewById(R.id.dayItem3),
                findViewById(R.id.dayItem4),
                findViewById(R.id.dayItem5),
                findViewById(R.id.dayItem6),
                findViewById(R.id.dayItem7)
        };

        // Today theo thời gian máy
        Calendar todayCal = Calendar.getInstance();
        resetTime(todayCal);

        // Hiện tháng/năm trên title Calendar
        TextView tvCalendarTitle = findViewById(R.id.tvCalendarTitle);
        if (tvCalendarTitle != null) {
            SimpleDateFormat monthFormat =
                    new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
            tvCalendarTitle.setText("Calendar · " + monthFormat.format(todayCal.getTime()));
        }

        // Tìm thứ 2 của tuần hiện tại (Mon..Sun)
        Calendar cal = (Calendar) todayCal.clone();
        int dow = cal.get(Calendar.DAY_OF_WEEK); // Sun=1 .. Sat=7

        int diffToMonday;
        if (dow == Calendar.SUNDAY) {
            diffToMonday = -6;              // Chủ nhật -> lùi 6 ngày
        } else {
            diffToMonday = Calendar.MONDAY - dow;
        }
        cal.add(Calendar.DAY_OF_MONTH, diffToMonday); // cal = Monday

        SimpleDateFormat dayNameFormat =
                new SimpleDateFormat("EEE", Locale.getDefault()); // Mon
        SimpleDateFormat dayNumFormat =
                new SimpleDateFormat("d", Locale.getDefault());   // 6

        for (int i = 0; i < 7; i++) {
            Date d = cal.getTime();

            String dayName = dayNameFormat.format(d);
            String dayNum = dayNumFormat.format(d);

            dayNameViews[i].setText(dayName);
            dayNumViews[i].setText(dayNum);

            // reset style
            dayNameViews[i].setTypeface(null, Typeface.NORMAL);
            dayNumViews[i].setTypeface(null, Typeface.NORMAL);
            dayBlocks[i].setBackground(null);

            // nếu là hôm nay -> highlight
            if (isSameDay(cal, todayCal)) {
                dayNameViews[i].setTypeface(null, Typeface.BOLD);
                dayNumViews[i].setTypeface(null, Typeface.BOLD);
                dayBlocks[i].setBackgroundResource(R.drawable.bg_calendar_today);
            }

            cal.add(Calendar.DAY_OF_MONTH, 1);
        }
    }

    private void resetTime(Calendar c) {
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
    }

    private boolean isSameDay(Calendar c1, Calendar c2) {
        return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR)
                && c1.get(Calendar.DAY_OF_YEAR) == c2.get(Calendar.DAY_OF_YEAR);
    }

    // ==========================================================
    //                      LOAD REPORTS
    // ==========================================================
    private void loadReports() {
        new Thread(() -> {
            List<Alert> list = db.alertDao().getAll();

            runOnUiThread(() -> rvReports.setAdapter(new ReportsAdapter(list)));
        }).start();
    }

    // ==========================================================
    //                    BOTTOM NAVIGATION
    // ==========================================================
    private void setupBottomNav() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.menu_reports);

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.menu_home) {
                startActivity(new Intent(this, HomeActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.menu_cameras) {
                startActivity(new Intent(this, CamerasActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.menu_reports) {
                // đang ở Reports
                return true;
            } else if (id == R.id.menu_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                overridePendingTransition(0, 0);
                return true;
            }

            return false;
        });
    }


    // ==========================================================
    //               ADAPTER — HIỂN THỊ ALERT ĐẸP HƠN
    // ==========================================================
    private static class ReportsAdapter extends RecyclerView.Adapter<ReportsAdapter.VH> {

        private final List<Alert> data;
        private final SimpleDateFormat fmt =
                new SimpleDateFormat("HH:mm dd/MM", Locale.getDefault());

        ReportsAdapter(List<Alert> data) {
            this.data = data;
        }

        static class VH extends RecyclerView.ViewHolder {
            TextView title;
            TextView message;
            TextView time;
            TextView tag;
            TextView iconEmoji;
            View iconBg;

            VH(@NonNull View itemView) {
                super(itemView);
                title      = itemView.findViewById(R.id.alertTitle);
                message    = itemView.findViewById(R.id.alertMessage);
                time       = itemView.findViewById(R.id.alertTime);
                tag        = itemView.findViewById(R.id.alertTag);
                iconEmoji  = itemView.findViewById(R.id.alertIconEmoji);
                iconBg     = itemView.findViewById(R.id.alertIconBg);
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
        public void onBindViewHolder(@NonNull VH holder, int position) {
            Alert a = data.get(position);
            String timeStr = fmt.format(a.ts);

            holder.title.setText(a.type != null ? a.type : "Alert");
            holder.message.setText(
                    a.message != null && !a.message.isEmpty()
                            ? a.message
                            : "No description"
            );
            holder.time.setText(timeStr);

            // ==== Style theo loại cảnh báo ====
            String type = a.type != null ? a.type.toLowerCase() : "";

            if (type.contains("fire") || type.contains("gas")) {
                holder.iconEmoji.setText("🔥");
                holder.tag.setText("HIGH");
                holder.tag.setBackgroundResource(R.drawable.bg_alert_tag);
                holder.iconBg.setBackgroundResource(R.drawable.bg_alert_icon_circle);
            } else if (type.contains("fall")) {
                holder.iconEmoji.setText("🧍");
                holder.tag.setText("FALL");
                holder.tag.setBackgroundResource(R.drawable.bg_alert_tag);
                holder.iconBg.setBackgroundResource(R.drawable.bg_alert_icon_circle);
            } else {
                holder.iconEmoji.setText("⚠️");
                holder.tag.setText("INFO");
                holder.tag.setBackgroundResource(R.drawable.bg_alert_tag);
                holder.iconBg.setBackgroundResource(R.drawable.bg_alert_icon_circle);
            }
        }

        @Override
        public int getItemCount() {
            return data != null ? data.size() : 0;
        }
    }

    // ==========================================================
    //                 LIFECYCLE – AUTO REFRESH
    // ==========================================================
    @Override
    protected void onResume() {
        super.onResume();
        // bắt đầu auto refresh khi màn Reports hiển thị
        reportsHandler.post(reportsRunnable);
    }

    @Override
    protected void onPause() {
        super.onPause();
        // dừng khi rời màn để tiết kiệm tài nguyên
        reportsHandler.removeCallbacks(reportsRunnable);
    }
}
