package com.example.jobconnect;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.example.jobconnect.data.AppDatabase;
import com.example.jobconnect.models.AppliedJobModel;
import com.example.jobconnect.models.JobModel;
import com.example.jobconnect.models.NotificationModel;
import com.example.jobconnect.models.UserModel;

public class ApplicantDetailActivity extends BaseActivity {

    private TextView tvName, tvEmail, tvPhone, tvJobTitle;
    private Button btnEmailBack, btnAccept, btnReject;

    private UserModel user;
    private AppliedJobModel applied;
    private JobModel job;

    private int appliedId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_applicant_detail);

        initViews();

        appliedId = getIntent().getIntExtra("applied_id", -1);

        if (appliedId == -1) {
            Toast.makeText(this, getString(R.string.error_user_data), Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadData();
        setupEvents();
    }

    private void initViews() {
        tvName = findViewById(R.id.detail_name);
        tvEmail = findViewById(R.id.detail_email);
        tvPhone = findViewById(R.id.detail_phone);
        tvJobTitle = findViewById(R.id.detail_job_title);

        btnEmailBack = findViewById(R.id.btn_email_back);
        btnAccept = findViewById(R.id.btn_accept);
        btnReject = findViewById(R.id.btn_reject);
    }

    private void loadData() {

        AppDatabase db = AppDatabase.getInstance(this);

        applied = db.appliedJobDao().getById(appliedId);
        if (applied == null) {
            Toast.makeText(this, getString(R.string.error_user_not_found), Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        user = db.userDao().getById(applied.getUserId());
        job = db.jobDao().getById(applied.getJobId());

        if (user == null || job == null) {
            Toast.makeText(this, getString(R.string.error_user_not_found), Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvName.setText(user.getName());
        tvEmail.setText(user.getEmail());
        tvPhone.setText(user.getPhone());
        tvJobTitle.setText(job.getTitle());
    }


    private void setupEvents() {
        btnEmailBack.setOnClickListener(v -> sendEmailToCandidate());
        btnAccept.setOnClickListener(v -> handleAccept());
        btnReject.setOnClickListener(v -> handleReject());
    }

    // ============================
    // GỬI EMAIL
    // ============================
    private void sendEmailToCandidate() {

        if (user.getEmail() == null || user.getEmail().isEmpty()) {
            Toast.makeText(this, getString(R.string.error_no_email), Toast.LENGTH_SHORT).show();
            return;
        }

        Uri mailUri = Uri.parse("mailto:" + user.getEmail());
        Intent emailIntent = new Intent(Intent.ACTION_SENDTO, mailUri);

        emailIntent.putExtra(Intent.EXTRA_SUBJECT,
                getString(R.string.email_subject_candidate_reply));

        emailIntent.putExtra(Intent.EXTRA_TEXT,
                getString(R.string.email_body_candidate, user.getName()));

        try {
            startActivity(Intent.createChooser(emailIntent, getString(R.string.choose_email_app)));
        } catch (Exception e) {
            Toast.makeText(this, getString(R.string.error_no_email_app), Toast.LENGTH_SHORT).show();
        }
    }

    // ============================
    // ACCEPT
    // ============================
    private void handleAccept() {

        AppDatabase db = AppDatabase.getInstance(this);

        NotificationModel n = new NotificationModel(
                user.getId(),
                getString(R.string.notify_title_accept),
                getString(R.string.notify_text_accept, job.getTitle()),
                System.currentTimeMillis(),
                false
        );

        db.notificationDao().insert(n);
        db.appliedJobDao().deleteById(applied.getId());

        Toast.makeText(this, R.string.toast_accept_done, Toast.LENGTH_SHORT).show();
        finish();
    }

    // ============================
    // REJECT
    // ============================
    private void handleReject() {

        AppDatabase db = AppDatabase.getInstance(this);

        NotificationModel n = new NotificationModel(
                user.getId(),
                getString(R.string.notify_title_reject),
                getString(R.string.notify_text_reject, job.getTitle()),
                System.currentTimeMillis(),
                false
        );

        db.notificationDao().insert(n);
        db.appliedJobDao().deleteById(applied.getId());

        Toast.makeText(this, R.string.toast_reject_done, Toast.LENGTH_SHORT).show();
        finish();
    }
}
