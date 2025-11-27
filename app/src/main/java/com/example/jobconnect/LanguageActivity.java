package com.example.jobconnect;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import com.example.jobconnect.BaseActivity;

public class LanguageActivity extends BaseActivity {

    private RadioGroup radioGroup;
    private RadioButton radioVi, radioEn;
    private Button btnSave;

    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_language);

        prefs = getSharedPreferences("AppSettings", MODE_PRIVATE);

        radioGroup = findViewById(R.id.radioLanguageGroup);
        radioVi = findViewById(R.id.radio_vi);
        radioEn = findViewById(R.id.radio_en);
        btnSave = findViewById(R.id.btnSaveLanguage);

        loadCurrentLanguageSelection();

        btnSave.setOnClickListener(v -> saveLanguage());
    }

    private void loadCurrentLanguageSelection() {
        String lang = prefs.getString("app_language", "vi");

        if (lang.equals("vi")) {
            radioVi.setChecked(true);
        } else {
            radioEn.setChecked(true);
        }
    }

    private void saveLanguage() {
        String selectedLanguage = radioVi.isChecked() ? "vi" : "en";

        prefs.edit().putString("app_language", selectedLanguage).apply();

        Toast.makeText(this, "Language changed!", Toast.LENGTH_SHORT).show();

        // Reload app để áp dụng ngôn ngữ
        Intent intent = new Intent(this, ProfileActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
}
