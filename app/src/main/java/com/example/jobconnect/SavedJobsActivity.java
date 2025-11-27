package com.example.jobconnect;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.jobconnect.adapters.JobAdapter;
import com.example.jobconnect.data.AppDatabase;
import com.example.jobconnect.models.JobModel;

import java.util.List;

public class SavedJobsActivity extends BaseActivity {

    private RecyclerView recyclerView;
    private LinearLayout layoutEmpty;

    private JobAdapter adapter;
    private List<JobModel> savedJobs;

    private int uid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_saved_jobs);

        recyclerView = findViewById(R.id.rv_saved_jobs);
        layoutEmpty = findViewById(R.id.layout_empty);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        uid = getSharedPreferences("UserSession", MODE_PRIVATE)
                .getInt("userId", -1);

        loadData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {

        if (uid == -1) {
            layoutEmpty.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
            return;
        }

        savedJobs = AppDatabase.getInstance(this)
                .savedJobDao()
                .getSavedJobDetails(uid);

        if (savedJobs == null || savedJobs.isEmpty()) {
            layoutEmpty.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            layoutEmpty.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);

            adapter = new JobAdapter(
                    this,
                    savedJobs,
                    new JobAdapter.JobActionListener() {
                        @Override
                        public void onView(JobModel job) {
                            Intent intent = new Intent(SavedJobsActivity.this, JobDetailActivity.class);
                            intent.putExtra("job_id", job.getId());
                            startActivity(intent);
                        }

                        @Override public void onEdit(JobModel job) {}
                        @Override public void onDelete(JobModel job) {}
                    },
                    jobId -> removeJob(jobId)  // <<< Callback UNSAVE
            );

            recyclerView.setAdapter(adapter);
        }
    }

    private void removeJob(int jobId) {
        for (int i = 0; i < savedJobs.size(); i++) {
            if (savedJobs.get(i).getId() == jobId) {
                savedJobs.remove(i);
                adapter.notifyItemRemoved(i);
                adapter.notifyItemRangeChanged(i, savedJobs.size());
                break;
            }
        }

        if (savedJobs.isEmpty()) {
            layoutEmpty.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        }
    }
}
