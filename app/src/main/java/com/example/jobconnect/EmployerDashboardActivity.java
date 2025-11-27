package com.example.jobconnect;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;

public class EmployerDashboardActivity extends BaseActivity {

    private int companyId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employer_dashboard);

        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        companyId = prefs.getInt("companyId", -1);

        if (companyId == -1) {
            Toast.makeText(this, getString(R.string.error_no_company_id), Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        getOnBackPressedDispatcher().addCallback(this,
                new OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        finishAffinity(); // Đóng toàn bộ activity trong task
                        System.exit(0);   // Đảm bảo app đóng hẳn
                    }
                }
        );


        Button btnManageJobs = findViewById(R.id.btn_manage_jobs);
        Button btnViewApplicants = findViewById(R.id.btn_view_applicants);
        Button btnAddJob = findViewById(R.id.btn_add_job);
        Button btnEditCompany = findViewById(R.id.btn_edit_company);
        Button btnChangePasswork = findViewById(R.id.btn_change_password);
        ImageView btnLogout = findViewById(R.id.btn_logout);

        btnManageJobs.setOnClickListener(v -> {
            Intent i = new Intent(this, ManageJobActivity.class);
            i.putExtra("company_id", companyId);
            startActivity(i);
        });

        btnViewApplicants.setOnClickListener(v -> {
            Intent i = new Intent(this, ApplicantListActivity.class);
            i.putExtra("company_id", companyId);
            startActivity(i);
        });

        btnAddJob.setOnClickListener(v -> {
            Intent i = new Intent(this, AddJobActivity.class);
            i.putExtra("company_id", companyId);
            startActivity(i);
        });

        btnEditCompany.setOnClickListener(v -> {
            Intent i = new Intent(this, CompanyProfileActivity.class);
            i.putExtra("company_id", companyId);
            startActivity(i);
        });

        btnChangePasswork.setOnClickListener(v ->
                startActivity(new Intent(this, ChangePasswordActivity.class))
        );
        btnLogout.setOnClickListener(v -> {
            prefs.edit().clear().apply();

            Toast.makeText(this, getString(R.string.logout_success), Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(this, JobListActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}
