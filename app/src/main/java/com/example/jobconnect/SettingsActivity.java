package com.example.jobconnect;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.CompoundButton;
import android.widget.Switch;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatDelegate;

import com.google.firebase.appcheck.interop.BuildConfig;

public class SettingsActivity extends BaseActivity {

    private Switch switchTheme;
    private TextView tvVersion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        switchTheme = findViewById(R.id.switch_theme);
        tvVersion = findViewById(R.id.tv_version);

        // Load trạng thái dark mode từ SharedPreferences
        SharedPreferences prefs = getSharedPreferences("APP_SETTINGS", MODE_PRIVATE);
        boolean isDark = prefs.getBoolean("dark_mode", false);
        switchTheme.setChecked(isDark);

        // Cập nhật theme
        switchTheme.setOnCheckedChangeListener((CompoundButton buttonView, boolean checked) -> {
            if (checked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
            prefs.edit().putBoolean("dark_mode", checked).apply();
        });

        // Hiển thị version app
        String version = BuildConfig.VERSION_NAME; // Auto từ Gradle
        tvVersion.setText("Phiên bản ứng dụng: " + version);
    }
}
