package com.example.jobconnect;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.jobconnect.adapters.JobAdapter;
import com.example.jobconnect.data.AppDatabase;
import com.example.jobconnect.models.JobModel;

import java.util.ArrayList;
import java.util.List;

public class ManageJobActivity extends BaseActivity {

    private RecyclerView recyclerJobs;
    private JobAdapter adapter;
    private List<JobModel> jobList = new ArrayList<>();

    private int companyId = -1;   // Company Id from EmployerDashboard

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_jobs);

        // =========================================
        // Lấy companyId được truyền từ EmployerDashboard
        // =========================================
        companyId = getIntent().getIntExtra("company_id", -1);

        if (companyId == -1) {
            Toast.makeText(this, getString(R.string.error_no_company), Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        recyclerJobs = findViewById(R.id.rv_jobs);
        recyclerJobs.setLayoutManager(new LinearLayoutManager(this));

        loadJobsByCompany();

        adapter = new JobAdapter(
                ManageJobActivity.this,
                jobList,
                new JobAdapter.JobActionListener() {
                    @Override
                    public void onView(JobModel job) {
                        Intent i = new Intent(ManageJobActivity.this, JobDetailActivity.class);
                        i.putExtra("job_id", job.getId());
                        startActivity(i);
                    }

                    @Override
                    public void onEdit(JobModel job) {
                        Intent i = new Intent(ManageJobActivity.this, EditJobActivity.class);
                        i.putExtra("job_id", job.getId());
                        startActivity(i);
                    }

                    @Override
                    public void onDelete(JobModel job) {
                        AppDatabase.getInstance(ManageJobActivity.this)
                                .jobDao()
                                .delete(job);

                        jobList.remove(job);
                        adapter.notifyDataSetChanged();

                        Toast.makeText(
                                ManageJobActivity.this,
                                getString(R.string.job_deleted),
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );

        recyclerJobs.setAdapter(adapter);
    }

    // ==================================================
    // Load danh sách job theo công ty
    // ==================================================
    private void loadJobsByCompany() {
        jobList.clear();
        jobList.addAll(
                AppDatabase.getInstance(this)
                        .jobDao()
                        .getJobsByCompanyId(companyId)
        );
    }

    // ==================================================
    // Reload khi quay lại màn hình
    // ==================================================
    @Override
    protected void onResume() {
        super.onResume();
        loadJobsByCompany();
        adapter.notifyDataSetChanged();
    }
}
