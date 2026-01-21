package com.example.eldercare.ui.activity;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.eldercare.R;

public class AddDeviceActivity extends AppCompatActivity {

    private EditText edtDeviceName;
    private EditText edtDeviceLocation;

    // 3 option Connection Method
    private LinearLayout optionWifi, optionQr, optionManual;
    private RadioButton rbWifi, rbQr, rbManual;

    // -1 = chưa chọn, 0 = wifi, 1 = qr, 2 = manual
    private int selectedMethod = 0;   // mặc định đang chọn Wi-Fi

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_device);

        // Back "<"
        TextView tvBack = findViewById(R.id.tvBackAddDevice);
        if (tvBack != null) {
            tvBack.setOnClickListener(v -> finish());
        }

        edtDeviceName    = findViewById(R.id.edtDeviceName);
        edtDeviceLocation = findViewById(R.id.edtDeviceLocation);

        // Connection Method views
        optionWifi   = findViewById(R.id.optionWifi);
        optionQr     = findViewById(R.id.optionQr);
        optionManual = findViewById(R.id.optionManual);

        rbWifi   = findViewById(R.id.rbWifi);
        rbQr     = findViewById(R.id.rbQr);
        rbManual = findViewById(R.id.rbManual);

        // Click vào cả card hoặc radio đều chọn / bỏ chọn
        optionWifi.setOnClickListener(v -> toggleMethod(0));
        rbWifi.setOnClickListener(v -> toggleMethod(0));

        optionQr.setOnClickListener(v -> toggleMethod(1));
        rbQr.setOnClickListener(v -> toggleMethod(1));

        optionManual.setOnClickListener(v -> toggleMethod(2));
        rbManual.setOnClickListener(v -> toggleMethod(2));

        // Set trạng thái ban đầu: Wi-Fi được chọn
        applyMethodUi();

        Button btnCancel = findViewById(R.id.btnCancelAddDevice);
        Button btnBind   = findViewById(R.id.btnBind);

        if (btnCancel != null) {
            btnCancel.setOnClickListener(v -> finish());
        }

        if (btnBind != null) {
            btnBind.setOnClickListener(v -> saveDevice());
        }
    }

    /**
     * Nhấn vào 1 option:
     *  - Nếu đang chọn -> bỏ chọn hết.
     *  - Nếu đang chọn khác -> chuyển sang option mới.
     */
    private void toggleMethod(int method) {
        if (selectedMethod == method) {
            selectedMethod = -1;   // bỏ chọn hết
        } else {
            selectedMethod = method;
        }
        applyMethodUi();
    }

    /** Cập nhật radio + màu nền 3 card theo selectedMethod */
    private void applyMethodUi() {
        boolean wifiSelected   = (selectedMethod == 0);
        boolean qrSelected     = (selectedMethod == 1);
        boolean manualSelected = (selectedMethod == 2);

        rbWifi.setChecked(wifiSelected);
        rbQr.setChecked(qrSelected);
        rbManual.setChecked(manualSelected);

        optionWifi.setBackgroundResource(
                wifiSelected ? R.drawable.bg_connection_option_selected
                        : R.drawable.bg_connection_option_normal);

        optionQr.setBackgroundResource(
                qrSelected ? R.drawable.bg_connection_option_selected
                        : R.drawable.bg_connection_option_normal);

        optionManual.setBackgroundResource(
                manualSelected ? R.drawable.bg_connection_option_selected
                        : R.drawable.bg_connection_option_normal);
    }

    private void saveDevice() {
        String name = edtDeviceName != null
                ? edtDeviceName.getText().toString().trim()
                : "";

        String room = edtDeviceLocation != null
                ? edtDeviceLocation.getText().toString().trim()
                : "";

        if (TextUtils.isEmpty(name)) {
            Toast.makeText(this, "Please enter device name", Toast.LENGTH_SHORT).show();
            if (edtDeviceName != null) edtDeviceName.requestFocus();
            return;
        }

        String methodText;
        switch (selectedMethod) {
            case 0:  methodText = "Wi-Fi";        break;
            case 1:  methodText = "QR Code";      break;
            case 2:  methodText = "Manual Setup"; break;
            default: methodText = "No method";    break;
        }

        String msg = "Added device: " + name
                + "\nRoom: " + room
                + "\nMethod: " + methodText;

        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
        finish();
    }
}
