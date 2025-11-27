package com.example.jobconnect;

import android.os.Bundle;
import android.widget.TextView;

import com.example.jobconnect.data.AppDatabase;

public class ReportActivity extends BaseActivity {

    private TextView tvTotalUsers, tvTotalCompanies, tvTotalJobs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        tvTotalUsers = findViewById(R.id.tv_total_users);
        tvTotalCompanies = findViewById(R.id.tv_total_companies);
        tvTotalJobs = findViewById(R.id.tv_total_jobs);

        int userCount = AppDatabase.getInstance(this).userDao().getAll().size();
        int companyCount = AppDatabase.getInstance(this).companyDao().getAll().size();
        int jobCount = AppDatabase.getInstance(this).jobDao().getAll().size();

        tvTotalUsers.setText(getString(R.string.stats_total_users, userCount));
        tvTotalCompanies.setText(getString(R.string.stats_total_companies, companyCount));
        tvTotalJobs.setText(getString(R.string.stats_total_jobs, jobCount));
    }
}
