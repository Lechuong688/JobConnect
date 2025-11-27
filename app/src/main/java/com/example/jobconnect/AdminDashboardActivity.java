package com.example.jobconnect;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

public class AdminDashboardActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        //Chặn nút Back – đưa app về Home
        getOnBackPressedDispatcher().addCallback(this,
                new OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        finishAffinity(); // Đóng toàn bộ activity trong task
                        System.exit(0);   // Đảm bảo app đóng hẳn
                    }
                }
        );


        // ============================================
        // 🔥 Mapping UI
        // ============================================
        Button btnManageUsers = findViewById(R.id.btn_manage_users);
        Button btnManageCompanies = findViewById(R.id.btn_manage_companies);
        Button btnManageJobs = findViewById(R.id.btn_manage_jobs);
        Button btnViewReports = findViewById(R.id.btn_view_reports);
        Button btnChatSupport = findViewById(R.id.btn_chat_support);
        Button btnChangePasswork = findViewById(R.id.btn_change_password);
        Button btnLogout = findViewById(R.id.btn_logout_admin);

        // Chuyển sang các màn hình chức năng
        btnManageUsers.setOnClickListener(v ->
                startActivity(new Intent(this, ManageUserActivity.class)));

        btnManageCompanies.setOnClickListener(v ->
                startActivity(new Intent(this, ManageCompanyActivity.class)));

        btnManageJobs.setOnClickListener(v ->
                startActivity(new Intent(this, AdminManageAllJobsActivity.class)));

        btnViewReports.setOnClickListener(v ->
                startActivity(new Intent(this, ReportActivity.class)));

        btnChatSupport.setOnClickListener(v ->
                startActivity(new Intent(this, AdminChatListActivity.class))
        );
        btnChangePasswork.setOnClickListener(v ->
                startActivity(new Intent(this, ChangePasswordActivity.class))
        );

        btnLogout.setOnClickListener(v -> {
            getSharedPreferences("UserSession", MODE_PRIVATE)
                    .edit()
                    .clear()
                    .apply();

            Intent intent = new Intent(this, JobListActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}
