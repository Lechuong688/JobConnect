package com.example.jobconnect;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.jobconnect.adapters.ApplicantAdapter;
import com.example.jobconnect.data.AppDatabase;
import com.example.jobconnect.models.AppliedJobModel;
import com.example.jobconnect.models.JobModel;
import com.example.jobconnect.models.NotificationModel;
import com.example.jobconnect.models.UserModel;

import java.util.ArrayList;
import java.util.List;

public class ApplicantListActivity extends BaseActivity {

    private RecyclerView rvApplicants;

    private int companyId;

    // 3 list song song
    private List<UserModel> userList = new ArrayList<>();
    private List<AppliedJobModel> appliedList = new ArrayList<>();
    private List<JobModel> jobList = new ArrayList<>();

    private ApplicantAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_applicant_list);

        rvApplicants = findViewById(R.id.rv_applicants);
        rvApplicants.setLayoutManager(new LinearLayoutManager(this));

        companyId = getIntent().getIntExtra("company_id", -1);

        if (companyId == -1) {
            Toast.makeText(this, getString(R.string.error_no_company_id), Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        setupAdapter();
        loadApplicantsByCompany();
    }

    private void setupAdapter() {

        adapter = new ApplicantAdapter(
                userList,
                appliedList,
                jobList,
                new ApplicantAdapter.ApplicantListener() {

                    @Override
                    public void onViewDetail(UserModel user, AppliedJobModel applied, JobModel job) {
                        Intent i = new Intent(ApplicantListActivity.this, ApplicantDetailActivity.class);
                        i.putExtra("user_id", user.getId());
                        i.putExtra("job_title", job.getTitle());
                        i.putExtra("applied_id", applied.getId());
                        startActivity(i);
                    }

                    @Override
                    public void onAccept(AppliedJobModel applied, JobModel job, UserModel user) {

                        AppDatabase db = AppDatabase.getInstance(ApplicantListActivity.this);

                        // Thêm notification ACCEPT
                        NotificationModel noti = new NotificationModel(
                                user.getId(),
                                getString(R.string.notify_title_accept),
                                getString(R.string.notify_text_accept, job.getTitle()),
                                System.currentTimeMillis(),
                                false
                        );

                        db.notificationDao().insert(noti);

                        // Xóa applied
                        db.appliedJobDao().deleteById(applied.getId());

                        Toast.makeText(ApplicantListActivity.this,
                                R.string.accept_success, Toast.LENGTH_SHORT).show();

                        loadApplicantsByCompany();
                    }

                    @Override
                    public void onReject(AppliedJobModel applied, JobModel job, UserModel user) {

                        AppDatabase db = AppDatabase.getInstance(ApplicantListActivity.this);

                        // Thêm notification REJECT
                        NotificationModel noti = new NotificationModel(
                                user.getId(),
                                getString(R.string.notify_title_reject),
                                getString(R.string.notify_text_reject, job.getTitle()),
                                System.currentTimeMillis(),
                                false
                        );

                        db.notificationDao().insert(noti);

                        // Xóa applied
                        db.appliedJobDao().deleteById(applied.getId());

                        Toast.makeText(ApplicantListActivity.this,
                                R.string.reject_success, Toast.LENGTH_SHORT).show();

                        loadApplicantsByCompany();
                    }
                }
        );

        rvApplicants.setAdapter(adapter);
    }


    private void loadApplicantsByCompany() {

        userList.clear();
        appliedList.clear();
        jobList.clear();

        AppDatabase db = AppDatabase.getInstance(this);

        // 1) Jobs của công ty
        List<JobModel> companyJobs = db.jobDao().getJobsByCompanyId(companyId);

        // 2) Với mỗi job -> lấy danh sách người apply
        for (JobModel job : companyJobs) {

            List<AppliedJobModel> appliedUsers =
                    db.appliedJobDao().getByJob(job.getId());

            for (AppliedJobModel applied : appliedUsers) {

                UserModel u = db.userDao().getById(applied.getUserId());

                if (u != null) {
                    userList.add(u);
                    appliedList.add(applied);
                    jobList.add(job);
                }
            }
        }

        adapter.notifyDataSetChanged();

        if (userList.isEmpty()) {
            Toast.makeText(this, getString(R.string.error_no_applicants), Toast.LENGTH_LONG).show();
        }
    }


    @Override
    protected void onResume() {
        super.onResume();
        loadApplicantsByCompany();
    }
}
