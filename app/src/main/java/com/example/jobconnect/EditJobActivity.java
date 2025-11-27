package com.example.jobconnect;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.jobconnect.data.AppDatabase;
import com.example.jobconnect.models.JobModel;

public class EditJobActivity extends BaseActivity {

    private EditText etTitle, etSalary, etLocation, etType;
    private EditText etDescription, etRequirement, etBenefits, etHrPhone;
    private EditText etTags;   // <-- NEW FIELD

    private Button btnUpdate;

    private JobModel job;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_job);

        initViews();
        loadJob();
        setupUpdateButton();
    }

    private void initViews() {

        etTitle       = findViewById(R.id.et_job_title);
        etSalary      = findViewById(R.id.et_job_salary);
        etLocation    = findViewById(R.id.et_job_location);
        etType        = findViewById(R.id.et_job_type);
        etDescription = findViewById(R.id.et_job_description);
        etRequirement = findViewById(R.id.et_job_requirement);
        etBenefits    = findViewById(R.id.et_job_benefits);
        etHrPhone     = findViewById(R.id.et_job_hr_phone);

        etTags        = findViewById(R.id.et_job_tags); // NEW

        btnUpdate = findViewById(R.id.btn_update_job);
    }

    private void loadJob() {

        int jobId = getIntent().getIntExtra("job_id", -1);
        if (jobId == -1) {
            Toast.makeText(this, "Không tìm thấy job!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        job = AppDatabase.getInstance(this).jobDao().getById(jobId);
        if (job == null) {
            Toast.makeText(this, "Job không tồn tại!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Populate UI
        etTitle.setText(job.getTitle());
        etSalary.setText(job.getSalary());
        etLocation.setText(job.getLocation());
        etType.setText(job.getJobType());
        etDescription.setText(job.getDescription());
        etRequirement.setText(job.getRequirements());
        etBenefits.setText(job.getBenefits());
        etHrPhone.setText(job.getHrPhone());

        // NEW — Load tags
        if (job.getTags() != null)
            etTags.setText(job.getTags());
    }

    private void setupUpdateButton() {
        btnUpdate.setOnClickListener(v -> updateJob());
    }

    private void updateJob() {

        String title       = etTitle.getText().toString().trim();
        String salary      = etSalary.getText().toString().trim();
        String location    = etLocation.getText().toString().trim();
        String type        = etType.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String requirement = etRequirement.getText().toString().trim();
        String benefits    = etBenefits.getText().toString().trim();
        String hrPhone     = etHrPhone.getText().toString().trim();

        String tags        = etTags.getText().toString().trim(); // NEW

        if (TextUtils.isEmpty(title)) {
            Toast.makeText(this, "Tiêu đề không được để trống!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Update JobModel
        job.setTitle(title);
        job.setSalary(salary);
        job.setLocation(location);
        job.setJobType(type);
        job.setDescription(description);
        job.setRequirements(requirement);
        job.setBenefits(benefits);
        job.setHrPhone(hrPhone);

        // NEW — update tags
        job.setTags(tags);

        // postedDate giữ nguyên, không set lại

        // Save to DB
        AppDatabase.getInstance(this).jobDao().update(job);

        Toast.makeText(this, "Cập nhật công việc thành công!", Toast.LENGTH_SHORT).show();
        finish();
    }
}
