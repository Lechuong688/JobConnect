package com.example.jobconnect;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.jobconnect.data.AppDatabase;
import com.example.jobconnect.models.CompanyModel;
import com.example.jobconnect.models.JobModel;

public class AddJobActivity extends BaseActivity {

    private EditText etTitle, etDescription, etSalary, etLocation;
    private EditText etJobType, etRequirement, etBenefit, etTags;
    private Button btnAdd;

    private int companyId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_job);

        initViews();

        companyId = getIntent().getIntExtra("company_id", -1);

        if (companyId == -1) {
            Toast.makeText(this, getString(R.string.error_company_not_found), Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        btnAdd.setOnClickListener(v -> addJob());
    }

    private void initViews() {
        etTitle       = findViewById(R.id.et_job_title);
        etDescription = findViewById(R.id.et_job_description);
        etSalary      = findViewById(R.id.et_job_salary);
        etLocation    = findViewById(R.id.et_job_location);

        etJobType     = findViewById(R.id.et_job_type);
        etRequirement = findViewById(R.id.et_job_requirement);
        etBenefit     = findViewById(R.id.et_job_benefit);
        etTags        = findViewById(R.id.et_job_tags);

        btnAdd = findViewById(R.id.btn_add_job);
    }

    private void addJob() {

        String title       = etTitle.getText().toString().trim();
        String desc        = etDescription.getText().toString().trim();
        String salary      = etSalary.getText().toString().trim();
        String loc         = etLocation.getText().toString().trim();
        String jobType     = etJobType.getText().toString().trim();
        String requirement = etRequirement.getText().toString().trim();
        String benefit     = etBenefit.getText().toString().trim();
        String userTags    = etTags.getText().toString().trim();

        if (title.isEmpty()) {
            Toast.makeText(this, getString(R.string.error_title_required), Toast.LENGTH_SHORT).show();
            return;
        }

        if (desc.isEmpty()) {
            Toast.makeText(this, getString(R.string.error_description_required), Toast.LENGTH_SHORT).show();
            return;
        }

        CompanyModel company = AppDatabase.getInstance(this)
                .companyDao()
                .getById(companyId);

        if (company == null) {
            Toast.makeText(this, getString(R.string.error_company_not_found), Toast.LENGTH_SHORT).show();
            return;
        }

        long now = System.currentTimeMillis();

        // TAG AUTO
        String tags = userTags;
        if (tags.isEmpty()) {
            tags = "";
            if (!title.isEmpty()) tags += title.split(" ")[0];
            if (!jobType.isEmpty()) {
                if (!tags.isEmpty()) tags += ",";
                tags += jobType;
            }
            if (tags.isEmpty()) tags = "General";
        }

        JobModel job = new JobModel(
                companyId,
                title,
                company.getName(),
                salary.isEmpty() ? "Thỏa thuận" : salary,
                loc.isEmpty() ? "Không xác định" : loc,
                jobType.isEmpty() ? "Full-time" : jobType,
                desc,
                requirement.isEmpty() ? "Không yêu cầu" : requirement,
                benefit.isEmpty() ? "Thỏa thuận" : benefit,
                company.getPhone(),
                now,
                tags
        );

        AppDatabase.getInstance(this).jobDao().insert(job);

        Toast.makeText(this, getString(R.string.success_add_job), Toast.LENGTH_SHORT).show();
        finish();
    }
}
