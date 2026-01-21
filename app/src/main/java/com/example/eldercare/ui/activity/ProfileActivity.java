package com.example.eldercare.ui.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.eldercare.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;

public class ProfileActivity extends AppCompatActivity {

    private static final int REQ_ADD_CONTACT = 1001;
    private static final int REQ_ADD_MED     = 1002;
    private static final String PREF_PROFILE     = "pref_profile";
    private static final String KEY_CONTACT_LIST = "key_contact_list";
    private static final String KEY_MED_LIST     = "key_med_list";

    private SharedPreferences prefs;
    private final Gson gson = new Gson();

    // ==== Model đơn giản ====
    private static class EmergencyContact {
        String name;
        String relation;
        String phone;

        EmergencyContact(String name, String relation, String phone) {
            this.name = name;
            this.relation = relation;
            this.phone = phone;
        }
    }

    private static class MedicationReminder {
        String name;
        String condition;
        String dosage;
        String time;
        boolean enabled;

        MedicationReminder(String name, String condition, String dosage, String time, boolean enabled) {
            this.name = name;
            this.condition = condition;
            this.dosage = dosage;
            this.time = time;
            this.enabled = enabled;
        }
    }

    // ==== View ====
    private TextView tvAddContact, tvAddMedication;
    private LinearLayout layoutEmergencyList, layoutMedicationList;
    private BottomNavigationView bottomNav;

    // ==== Data ====
    private final ArrayList<EmergencyContact> emergencyContacts = new ArrayList<>();
    private final ArrayList<MedicationReminder> medicationReminders = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        prefs = getSharedPreferences(PREF_PROFILE, MODE_PRIVATE);

        tvAddContact        = findViewById(R.id.tvAddContact);
        tvAddMedication     = findViewById(R.id.tvAddMedication);
        layoutEmergencyList = findViewById(R.id.layoutEmergencyList);
        layoutMedicationList = findViewById(R.id.layoutMedicationList);
        bottomNav           = findViewById(R.id.bottomNav);

        // --- LOAD dữ liệu đã lưu (nếu có) ---
        loadContactsFromPrefs();
        loadMedsFromPrefs();

        // --- Demo data nếu muốn (chỉ thêm khi list trống) ---
        if (emergencyContacts.isEmpty()) {
            // Nếu không muốn item mẫu thì xoá 3 dòng này
            emergencyContacts.add(new EmergencyContact(
                    "Emily Davis", "Daughter", "+1 (555) 123-4567")
            );
        }

        // Render lần đầu
        renderEmergencyList();
        renderMedicationList();

        // --- Listener +Add ---
        tvAddContact.setOnClickListener(v -> openAddContact(-1));
        tvAddMedication.setOnClickListener(v -> openAddMedication(-1));

        // --- BottomNav (giữ giống code cũ của bạn) ---
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.menu_profile);
            bottomNav.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.menu_home) {
                    startActivity(new Intent(this, HomeActivity.class));
                    finish();
                    return true;
                } else if (id == R.id.menu_cameras) {
                    startActivity(new Intent(this, CamerasActivity.class));
                    finish();
                    return true;
                } else if (id == R.id.menu_reports) {
                    startActivity(new Intent(this, ReportsActivity.class));
                    finish();
                    return true;
                } else if (id == R.id.menu_profile) {
                    return true;
                }
                return false;
            });
        }
    }

    // ================== EMERGENCY CONTACTS ==================

    private void openAddContact(int position) {
        Intent intent = new Intent(this, AddEmergencyContactActivity.class);

        if (position >= 0 && position < emergencyContacts.size()) {
            EmergencyContact c = emergencyContacts.get(position);
            intent.putExtra(AddEmergencyContactActivity.EXTRA_IS_EDIT, true);
            intent.putExtra(AddEmergencyContactActivity.EXTRA_POSITION, position);
            intent.putExtra(AddEmergencyContactActivity.EXTRA_NAME, c.name);
            intent.putExtra(AddEmergencyContactActivity.EXTRA_RELATION, c.relation);
            intent.putExtra(AddEmergencyContactActivity.EXTRA_PHONE, c.phone);
        } else {
            intent.putExtra(AddEmergencyContactActivity.EXTRA_IS_EDIT, false);
        }

        startActivityForResult(intent, REQ_ADD_CONTACT);
    }

    private void renderEmergencyList() {
        layoutEmergencyList.removeAllViews();

        for (int i = 0; i < emergencyContacts.size(); i++) {
            EmergencyContact c = emergencyContacts.get(i);

            View item = getLayoutInflater().inflate(
                    R.layout.item_emergency_contact_row,
                    layoutEmergencyList,
                    false
            );

            TextView tvName = item.findViewById(R.id.tvContactName);
            TextView tvRelation = item.findViewById(R.id.tvContactRelation);

            tvName.setText(c.name);
            tvRelation.setText(c.relation);

            final int index = i;
            item.setOnClickListener(v -> openAddContact(index));

            layoutEmergencyList.addView(item);
        }

        if (emergencyContacts.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("No emergency contacts yet");
            empty.setTextColor(0xFF707070);
            empty.setPadding(8, 8, 8, 8);
            layoutEmergencyList.addView(empty);
        }
    }

    // Lưu / load EmergencyContacts
    private void saveContactsToPrefs() {
        String json = gson.toJson(emergencyContacts);
        prefs.edit().putString(KEY_CONTACT_LIST, json).apply();
    }

    private void loadContactsFromPrefs() {
        String json = prefs.getString(KEY_CONTACT_LIST, null);
        if (json != null) {
            Type type = new TypeToken<ArrayList<EmergencyContact>>(){}.getType();
            ArrayList<EmergencyContact> list = gson.fromJson(json, type);
            if (list != null) {
                emergencyContacts.clear();
                emergencyContacts.addAll(list);
            }
        }
    }

    // ================== MEDICATION REMINDERS ==================

    private void openAddMedication(int position) {
        Intent intent = new Intent(this, AddMedicationReminderActivity.class);

        if (position >= 0 && position < medicationReminders.size()) {
            MedicationReminder m = medicationReminders.get(position);
            intent.putExtra(AddMedicationReminderActivity.EXTRA_IS_EDIT, true);
            intent.putExtra(AddMedicationReminderActivity.EXTRA_POSITION, position);
            intent.putExtra(AddMedicationReminderActivity.EXTRA_NAME, m.name);
            intent.putExtra(AddMedicationReminderActivity.EXTRA_CONDITION, m.condition);
            intent.putExtra(AddMedicationReminderActivity.EXTRA_TIME, m.time);
            intent.putExtra(AddMedicationReminderActivity.EXTRA_ENABLED, m.enabled);
        } else {
            intent.putExtra(AddMedicationReminderActivity.EXTRA_IS_EDIT, false);
        }

        startActivityForResult(intent, REQ_ADD_MED);
    }

    private void renderMedicationList() {
        layoutMedicationList.removeAllViews();

        for (int i = 0; i < medicationReminders.size(); i++) {
            MedicationReminder m = medicationReminders.get(i);

            View item = getLayoutInflater().inflate(
                    R.layout.item_medication_row,
                    layoutMedicationList,
                    false
            );

            TextView tvName      = item.findViewById(R.id.tvMedName);
            TextView tvCondition = item.findViewById(R.id.tvMedCondition);
            TextView tvTime      = item.findViewById(R.id.tvMedTime);
            TextView tvDosage    = item.findViewById(R.id.tvMedDosage);
            Switch   swEnabled   = item.findViewById(R.id.switchMedEnabledProfile);

            tvName.setText(m.name);
            tvCondition.setText(m.condition);

            // thời gian: gộp time1, time2 tuỳ bạn đang lưu
            tvTime.setText(m.time);

            // hiển thị dosage đúng theo người dùng nhập
            if (m.dosage == null || m.dosage.trim().isEmpty()) {
                tvDosage.setVisibility(View.GONE);
            } else {
                tvDosage.setVisibility(View.VISIBLE);
                tvDosage.setText(m.dosage);
            }

            final int index = i;
            swEnabled.setChecked(m.enabled);
            swEnabled.setOnCheckedChangeListener((buttonView, isChecked) ->
                    medicationReminders.get(index).enabled = isChecked
            );

            item.setOnClickListener(v -> openAddMedication(index));

            layoutMedicationList.addView(item);
        }

        if (medicationReminders.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("No medication reminders yet");
            empty.setTextColor(0xFF707070);
            empty.setPadding(8, 8, 8, 8);
            layoutMedicationList.addView(empty);
        }
    }

    // Lưu / load MedicationReminders
    private void saveMedsToPrefs() {
        String json = gson.toJson(medicationReminders);
        prefs.edit().putString(KEY_MED_LIST, json).apply();
    }

    private void loadMedsFromPrefs() {
        String json = prefs.getString(KEY_MED_LIST, null);
        if (json != null) {
            Type type = new TypeToken<ArrayList<MedicationReminder>>(){}.getType();
            ArrayList<MedicationReminder> list = gson.fromJson(json, type);
            if (list != null) {
                medicationReminders.clear();
                medicationReminders.addAll(list);
            }
        }
    }

    // ================== Nhận kết quả từ 2 màn CRUD ==================

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode != RESULT_OK || data == null) return;

        if (requestCode == REQ_ADD_CONTACT) {
            String name     = data.getStringExtra(AddEmergencyContactActivity.EXTRA_NAME);
            String relation = data.getStringExtra(AddEmergencyContactActivity.EXTRA_RELATION);
            String phone    = data.getStringExtra(AddEmergencyContactActivity.EXTRA_PHONE);
            boolean isEdit  = data.getBooleanExtra(AddEmergencyContactActivity.EXTRA_IS_EDIT, false);
            int position    = data.getIntExtra(AddEmergencyContactActivity.EXTRA_POSITION, -1);

            EmergencyContact newContact = new EmergencyContact(name, relation, phone);

            if (isEdit && position >= 0 && position < emergencyContacts.size()) {
                emergencyContacts.set(position, newContact);
            } else {
                emergencyContacts.add(newContact);
            }
            renderEmergencyList();
            saveContactsToPrefs();     // 🔴 lưu lại

        } else if (requestCode == REQ_ADD_MED) {
            String name      = data.getStringExtra(AddMedicationReminderActivity.EXTRA_NAME);
            String cond      = data.getStringExtra(AddMedicationReminderActivity.EXTRA_CONDITION);
            String dosage    = data.getStringExtra(AddMedicationReminderActivity.EXTRA_DOSAGE);
            String time      = data.getStringExtra(AddMedicationReminderActivity.EXTRA_TIME);
            boolean enabled  = data.getBooleanExtra(AddMedicationReminderActivity.EXTRA_ENABLED, true);
            boolean isEdit   = data.getBooleanExtra(AddMedicationReminderActivity.EXTRA_IS_EDIT, false);
            int position     = data.getIntExtra(AddMedicationReminderActivity.EXTRA_POSITION, -1);

            MedicationReminder med = new MedicationReminder(name, cond, dosage, time, enabled);

            if (isEdit && position >= 0 && position < medicationReminders.size()) {
                medicationReminders.set(position, med);
            } else {
                medicationReminders.add(med);
            }
            renderMedicationList();
            saveMedsToPrefs();         // 🔴 lưu lại
        }
    }
}
