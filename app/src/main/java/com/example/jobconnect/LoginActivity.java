package com.example.jobconnect;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.example.jobconnect.data.AppDatabase;
import com.example.jobconnect.models.UserModel;
import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends BaseActivity {

    TextInputEditText etEmail, etPassword;
    Button btnLogin;
    TextView tvGoToRegister;

    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        prefs = getSharedPreferences("UserSession", MODE_PRIVATE);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvGoToRegister = findViewById(R.id.tvGoToRegister);

        btnLogin.setOnClickListener(v -> handleLogin());

        tvGoToRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class))
        );
    }

    private void handleLogin() {

        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, getString(R.string.login_error_empty), Toast.LENGTH_SHORT).show();
            return;
        }

        UserModel user = AppDatabase.getInstance(this).userDao().login(email, password);

        if (user == null) {
            Toast.makeText(this, getString(R.string.login_error_wrong), Toast.LENGTH_SHORT).show();
            return;
        }

        prefs.edit()
                .putInt("userId", user.getId())
                .putString("role", user.getRole())
                .putInt("companyId", user.getCompanyId() == null ? -1 : user.getCompanyId())
                .apply();

        Intent intent = getIntent();

        if (intent.hasExtra("return_to_job")) {

            if (user.getRole().equals("user")) {
                int jobId = intent.getIntExtra("return_to_job", -1);
                Intent back = new Intent(this, JobDetailActivity.class);
                back.putExtra("job_id", jobId);
                startActivity(back);
                finish();
                return;
            }

            redirectByRole(user.getRole());
            finish();
            return;
        }

        if (intent.hasExtra("return_to_company")) {

            int companyId = intent.getIntExtra("return_to_company", -1);

            if (user.getRole().equals("user")) {
                Intent go = new Intent(this, CompanyDetailActivity.class);
                go.putExtra("company_id", companyId);
                startActivity(go);
                finish();
                return;
            }

            redirectByRole(user.getRole());
            finish();
            return;
        }

        if (intent.getBooleanExtra("go_profile", false)) {

            if (user.getRole().equals("user")) {
                startActivity(new Intent(this, ProfileActivity.class));
                finish();
                return;
            }

            redirectByRole(user.getRole());
            finish();
            return;
        }

        redirectByRole(user.getRole());
        finish();
    }

    private void redirectByRole(String role) {
        Intent intent;
        switch (role) {
            case "admin":
                intent = new Intent(this, AdminDashboardActivity.class);
                break;
            case "employer":
                intent = new Intent(this, EmployerDashboardActivity.class);
                break;
            default:
                intent = new Intent(this, JobListActivity.class);
        }
        startActivity(intent);
    }
}
