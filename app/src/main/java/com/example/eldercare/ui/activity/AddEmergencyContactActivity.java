package com.example.eldercare.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.eldercare.R;

/**
 * CRUD cho Emergency Contact (chỉ Add / Edit, không xóa)
 *
 * Kết quả trả về qua Intent:
 *  name, relation, phone, position, isEdit
 */
public class AddEmergencyContactActivity extends AppCompatActivity {

    public static final String EXTRA_NAME      = "extra_name";
    public static final String EXTRA_RELATION  = "extra_relation";
    public static final String EXTRA_PHONE     = "extra_phone";
    public static final String EXTRA_POSITION  = "extra_position"; // index trên list, nếu có
    public static final String EXTRA_IS_EDIT   = "extra_is_edit";

    private EditText edtName, edtRelation, edtPhone;
    private Button btnSave;
    private TextView tvBackEmergency;

    private boolean isEdit = false;
    private int position   = -1;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_emergency_contact);

        // Ánh xạ view
        tvBackEmergency = findViewById(R.id.tvBackEmergency);
        edtName         = findViewById(R.id.edtContactName);
        edtRelation     = findViewById(R.id.edtContactRelation);
        edtPhone        = findViewById(R.id.edtContactPhone);
        btnSave         = findViewById(R.id.btnSaveContact);

        // Nút "<" quay lại Profile
        tvBackEmergency.setOnClickListener(v -> finish());

        // Đọc dữ liệu nếu đang edit
        Intent i = getIntent();
        isEdit   = i.getBooleanExtra(EXTRA_IS_EDIT, false);
        position = i.getIntExtra(EXTRA_POSITION, -1);

        if (isEdit) {
            String name     = i.getStringExtra(EXTRA_NAME);
            String relation = i.getStringExtra(EXTRA_RELATION);
            String phone    = i.getStringExtra(EXTRA_PHONE);

            if (name != null)     edtName.setText(name);
            if (relation != null) edtRelation.setText(relation);
            if (phone != null)    edtPhone.setText(phone);
        }

        btnSave.setOnClickListener(v -> saveContact());
    }

    private void saveContact() {
        String name     = edtName.getText().toString().trim();
        String relation = edtRelation.getText().toString().trim();
        String phone    = edtPhone.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            edtName.setError("Name is required");
            return;
        }

        Intent data = new Intent();
        data.putExtra(EXTRA_NAME, name);
        data.putExtra(EXTRA_RELATION, relation);
        data.putExtra(EXTRA_PHONE, phone);
        data.putExtra(EXTRA_POSITION, position);
        data.putExtra(EXTRA_IS_EDIT, isEdit);

        setResult(RESULT_OK, data);
        finish();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
