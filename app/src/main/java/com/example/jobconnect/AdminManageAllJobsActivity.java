package com.example.jobconnect;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.jobconnect.adapters.JobAdapter;
import com.example.jobconnect.data.AppDatabase;
import com.example.jobconnect.models.JobModel;

import java.util.ArrayList;
import java.util.List;

public class AdminManageAllJobsActivity extends BaseActivity {

    private RecyclerView recyclerJobs;
    private JobAdapter adapter;
    private List<JobModel> jobList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_jobs);  // dùng lại layout của Employer

        recyclerJobs = findViewById(R.id.rv_jobs);
        recyclerJobs.setLayoutManager(new LinearLayoutManager(this));

        loadAllJobs();

        adapter = new JobAdapter(
                AdminManageAllJobsActivity.this,
                jobList,
                new JobAdapter.JobActionListener() {
                    @Override
                    public void onView(JobModel job) {
                        Intent i = new Intent(AdminManageAllJobsActivity.this, JobDetailActivity.class);
                        i.putExtra("job_id", job.getId());
                        startActivity(i);
                    }

                    @Override
                    public void onEdit(JobModel job) {
                        Intent i = new Intent(AdminManageAllJobsActivity.this, EditJobActivity.class);
                        i.putExtra("job_id", job.getId());
                        startActivity(i);
                    }

                    @Override
                    public void onDelete(JobModel job) {
                        AppDatabase.getInstance(AdminManageAllJobsActivity.this)
                                .jobDao()
                                .delete(job);

                        jobList.remove(job);
                        adapter.notifyDataSetChanged();

                        Toast.makeText(AdminManageAllJobsActivity.this, "Đã xóa công việc", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        recyclerJobs.setAdapter(adapter);
    }

    private void loadAllJobs() {
        jobList.clear();
        jobList.addAll(
                AppDatabase.getInstance(this)
                        .jobDao()
                        .getAll()
        );
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAllJobs();
        adapter.notifyDataSetChanged();
    }
}
