package com.example.jobconnect;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.jobconnect.adapters.JobAdapter;
import com.example.jobconnect.data.AppDatabase;
import com.example.jobconnect.models.CompanyModel;
import com.example.jobconnect.models.JobModel;
import com.example.jobconnect.models.SavedCompanyModel;

import java.util.List;

public class CompanyDetailActivity extends BaseActivity {

    private TextView tvName, tvField, tvTax, tvAddress, tvPhone, tvEmail, tvDescription, tvProducts;
    private Button btnBack, btnContact;
    private ImageView btnBack2, imgCompanyLogo;
    private ImageView btnSaveCompany; // NEW

    private RecyclerView rvCompanyJobs;

    private CompanyModel company;
    private AppDatabase db;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_company_detail);

        prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        db = AppDatabase.getInstance(this);

        int companyId = getIntent().getIntExtra("company_id", -1);
        if (companyId == -1) {
            Toast.makeText(this, "Không tìm thấy công ty", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        company = db.companyDao().getById(companyId);

        initViews();
        setupUI();
        setupEvents();
        loadCompanyJobs();
    }

    private void initViews() {
        tvName = findViewById(R.id.tv_company_name);
        tvField = findViewById(R.id.tv_company_field);
        tvTax = findViewById(R.id.tv_company_tax);
        tvAddress = findViewById(R.id.tv_company_address);
        tvPhone = findViewById(R.id.tv_company_phone);
        tvEmail = findViewById(R.id.tv_company_email);
        tvDescription = findViewById(R.id.tv_company_description);
        tvProducts = findViewById(R.id.tv_company_products);

        btnBack = findViewById(R.id.btn_back_to_list);
        btnBack2 = findViewById(R.id.btn_back);
        btnContact = findViewById(R.id.btn_contact);

        imgCompanyLogo = findViewById(R.id.img_company_logo);

        btnSaveCompany = findViewById(R.id.btn_save_company); // NEW

        rvCompanyJobs = findViewById(R.id.rv_company_jobs);
    }

    private void setupUI() {
        if (company != null) {

            // Company info
            tvName.setText(company.getName());
            tvField.setText(getString(R.string.label_company_field) + ": " + company.getField());
            tvTax.setText(getString(R.string.label_company_tax) + ": " + company.getTaxCode());
            tvAddress.setText(getString(R.string.label_company_address) + ": " + company.getAddress());
            tvPhone.setText(getString(R.string.label_company_phone) + ": " + company.getPhone());
            tvEmail.setText(getString(R.string.label_company_email) + ": " + company.getEmail());

            tvDescription.setText(company.getDescription());
            tvProducts.setText(company.getProducts());

            // Logo (try load)
            if (company.getLogoUri() != null && !company.getLogoUri().isEmpty()) {
                try {
                    Uri uri = Uri.parse(company.getLogoUri());
                    Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
                    imgCompanyLogo.setImageBitmap(bitmap);
                } catch (Exception e) {
                    imgCompanyLogo.setImageResource(R.drawable.ic_company_default);
                }
            } else {
                imgCompanyLogo.setImageResource(R.drawable.ic_company_default);
            }

            // Setup save-company icon state (only for normal users)
            String role = prefs.getString("role", "user");
            int userId = prefs.getInt("userId", -1);

            if (!"user".equals(role) || userId == -1) {
                // hide save button for admin/employer or not logged in
                btnSaveCompany.setVisibility(ImageView.GONE);
            } else {
                btnSaveCompany.setVisibility(ImageView.VISIBLE);
                boolean isSaved = db.savedCompanyDao().isSaved(userId, company.getId()) > 0;
                btnSaveCompany.setImageResource(isSaved ? R.drawable.ic_bookmark_filled : R.drawable.ic_bookmark_outline);
            }
        }
    }

    private void setupEvents() {
        btnBack.setOnClickListener(v -> onBackPressed());
        btnBack2.setOnClickListener(v -> onBackPressed());

        btnContact.setOnClickListener(v -> {
            Intent intent = new Intent(this, CompanyContactActivity.class);
            intent.putExtra("company_id", company.getId());
            startActivity(intent);
        });

        btnSaveCompany.setOnClickListener(v -> handleSaveCompany());
    }

    private void handleSaveCompany() {
        if (company == null) return;

        int userId = prefs.getInt("userId", -1);
        if (userId == -1) {
            Toast.makeText(this, "Bạn cần đăng nhập để lưu công ty!", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean currentlySaved = db.savedCompanyDao().isSaved(userId, company.getId()) > 0;
        if (currentlySaved) {
            db.savedCompanyDao().delete(userId, company.getId());
            btnSaveCompany.setImageResource(R.drawable.ic_bookmark_outline);
            Toast.makeText(this, "Đã bỏ lưu công ty", Toast.LENGTH_SHORT).show();
        } else {
            SavedCompanyModel saved = new SavedCompanyModel(
                    userId,
                    company.getId(),
                    company.getName(),
                    company.getField(),
                    company.getAddress(),
                    company.getLogoUri()
            );
            db.savedCompanyDao().insert(saved);
            btnSaveCompany.setImageResource(R.drawable.ic_bookmark_filled);
            Toast.makeText(this, "Đã lưu công ty", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadCompanyJobs() {

        if (company == null) return;

        List<JobModel> jobs =
                AppDatabase.getInstance(this).jobDao().getJobsByCompanyId(company.getId());

        JobAdapter adapter = new JobAdapter(
                this,
                jobs,
                new JobAdapter.JobActionListener() {
                    @Override
                    public void onView(JobModel job) {
                        Intent i = new Intent(CompanyDetailActivity.this, JobDetailActivity.class);
                        i.putExtra("job_id", job.getId());
                        startActivity(i);
                    }

                    @Override public void onEdit(JobModel job) {}
                    @Override public void onDelete(JobModel job) {}
                }
        );

        rvCompanyJobs.setAdapter(adapter);
        rvCompanyJobs.setLayoutManager(new LinearLayoutManager(this));
    }
}
