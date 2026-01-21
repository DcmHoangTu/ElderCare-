package com.example.eldercare.ui.activity;

import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.eldercare.R;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;


public class AddMedicationReminderActivity extends AppCompatActivity {

    public static final String EXTRA_NAME       = "extra_med_name";
    public static final String EXTRA_CONDITION  = "extra_med_condition";
    public static final String EXTRA_TIME       = "extra_med_time";
    public static final String EXTRA_ENABLED    = "extra_med_enabled";
    public static final String EXTRA_POSITION   = "extra_med_position";
    public static final String EXTRA_IS_EDIT    = "extra_med_is_edit";

    public static final String EXTRA_DOSAGE    = "extra_med_dosage";

    private EditText edtName, edtCondition, edtTime1, edtTime2, edtDosage;
    private Switch switchEnabled;
    private Button btnSave;

    private boolean isEdit = false;
    private int position   = -1;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_medication);

        // Ẩn back của ActionBar, dùng nút "<" custom
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("");
            getSupportActionBar().setDisplayHomeAsUpEnabled(false);
        }

        // Back "<"
        TextView tvBackMed = findViewById(R.id.tvBackMed);
        tvBackMed.setText("<");
        tvBackMed.setOnClickListener(v -> finish());

        edtName       = findViewById(R.id.edtMedName);
        edtCondition  = findViewById(R.id.edtMedCondition);
        edtDosage    = findViewById(R.id.edtMedDosage);
        edtTime1      = findViewById(R.id.edtMedTime1);
        edtTime2      = findViewById(R.id.edtMedTime2);
        switchEnabled = findViewById(R.id.switchMedEnabled);
        btnSave       = findViewById(R.id.btnSaveMed);

        // Bấm vào mỗi ô Time sẽ mở TimePicker riêng
        edtTime1.setOnClickListener(v -> showTimePickerFor(edtTime1));
        edtTime2.setOnClickListener(v -> showTimePickerFor(edtTime2));

        // Nhận dữ liệu nếu đang Edit
        Intent i = getIntent();
        isEdit   = i.getBooleanExtra(EXTRA_IS_EDIT, false);
        position = i.getIntExtra(EXTRA_POSITION, -1);

        if (isEdit) {
            String name     = i.getStringExtra(EXTRA_NAME);
            String cond     = i.getStringExtra(EXTRA_CONDITION);
            String dosage   = i.getStringExtra(EXTRA_DOSAGE);
            String timeStr  = i.getStringExtra(EXTRA_TIME);
            boolean enabled = i.getBooleanExtra(EXTRA_ENABLED, true);

            edtName.setText(name);
            edtCondition.setText(cond);
            switchEnabled.setChecked(enabled);

            if (!TextUtils.isEmpty(dosage)) {
                edtDosage.setText(dosage);
            }

            if (!TextUtils.isEmpty(timeStr)) {
                String[] parts = timeStr.split(",");
                if (parts.length > 0) {
                    edtTime1.setText(parts[0].trim());
                }
                if (parts.length > 1) {
                    edtTime2.setText(parts[1].trim());
                }
            }
        }

        btnSave.setOnClickListener(v -> saveMedication());
    }

    /** Mở TimePicker và ghi kết quả vào EditText target */
    private void showTimePickerFor(EditText target) {
        Calendar c = Calendar.getInstance();
        int hour   = c.get(Calendar.HOUR_OF_DAY);
        int minute = c.get(Calendar.MINUTE);

        TimePickerDialog dialog = new TimePickerDialog(
                this,
                (view, selectedHour, selectedMinute) -> {
                    Calendar cal = Calendar.getInstance();
                    cal.set(Calendar.HOUR_OF_DAY, selectedHour);
                    cal.set(Calendar.MINUTE, selectedMinute);

                    SimpleDateFormat sdf =
                            new SimpleDateFormat("hh:mm a", Locale.getDefault());
                    String formatted = sdf.format(cal.getTime());

                    target.setText(formatted);
                },
                hour,
                minute,
                false // 12h format
        );

        dialog.show();
    }

    private void saveMedication() {
        String name  = edtName.getText().toString().trim();
        String cond  = edtCondition.getText().toString().trim();
        String dosage = edtDosage.getText().toString().trim();
        String t1    = edtTime1.getText().toString().trim();
        String t2    = edtTime2.getText().toString().trim();
        boolean enabled = switchEnabled.isChecked();

        if (TextUtils.isEmpty(name)) {
            edtName.setError("Name is required");
            return;
        }

        if (TextUtils.isEmpty(t1)) {
            edtTime1.setError("Please choose at least one time");
            return;
        }

        // Ghép thành chuỗi hiển thị
        String timeDisplay = TextUtils.isEmpty(t2) ? t1 : t1 + ", " + t2;

        Intent data = new Intent();
        data.putExtra(EXTRA_NAME, name);
        data.putExtra(EXTRA_CONDITION, cond);
        data.putExtra(EXTRA_DOSAGE, dosage);
        data.putExtra(EXTRA_TIME, timeDisplay);
        data.putExtra(EXTRA_ENABLED, enabled);
        data.putExtra(EXTRA_POSITION, position);
        data.putExtra(EXTRA_IS_EDIT, isEdit);

        setResult(RESULT_OK, data);
        finish();
    }

    // Dự phòng nếu ActionBar back bị bật lại
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
