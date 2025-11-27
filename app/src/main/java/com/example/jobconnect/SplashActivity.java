package com.example.jobconnect;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        String role = prefs.getString("role", null);

        if (role == null) {
            startActivity(new Intent(this, JobListActivity.class));
            finish();
            return;
        }

        switch (role) {

            case "admin":
                startActivity(new Intent(this, AdminDashboardActivity.class));
                break;

            case "employer":
                startActivity(new Intent(this, EmployerDashboardActivity.class));
                break;

            case "user":
                startActivity(new Intent(this, ProfileActivity.class));
                break;

            default:
                // fallback
                startActivity(new Intent(this, JobListActivity.class));
                break;
        }

        finish();

    }
}
