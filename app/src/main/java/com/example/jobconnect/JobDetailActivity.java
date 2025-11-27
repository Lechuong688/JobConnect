package com.example.jobconnect;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.jobconnect.data.AppDatabase;
import com.example.jobconnect.models.AppliedJobModel;
import com.example.jobconnect.models.CompanyModel;
import com.example.jobconnect.models.JobModel;
import com.example.jobconnect.models.SavedJobModel;

import java.text.SimpleDateFormat;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class JobDetailActivity extends BaseActivity {

    private ImageView btnBack, imgCompanyLogo, btnBookmark, btnShare;
    private Button btnApply;

    private TextView tvJobTitle, tvCompanyName, tvSalary, tvLocation, tvJobType;
    private TextView tvJobDescription, tvJobRequirements, tvJobBenefits;
    private TextView tvPostedTime, tvChip1, tvChip2, tvChip3;

    private JobModel job;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_jobdetail);

        prefs = getSharedPreferences("UserSession", MODE_PRIVATE);

        initViews();
        loadJob();
        setupEvents();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btn_back);
        btnBookmark = findViewById(R.id.btn_bookmark);
        btnShare = findViewById(R.id.btn_share);

        btnApply = findViewById(R.id.btn_apply);
        imgCompanyLogo = findViewById(R.id.img_company_logo);

        tvJobTitle = findViewById(R.id.tv_job_title);
        tvCompanyName = findViewById(R.id.tv_company_name);
        tvSalary = findViewById(R.id.tv_salary);
        tvLocation = findViewById(R.id.tv_location);
        tvJobType = findViewById(R.id.tv_job_type);

        tvJobDescription = findViewById(R.id.tv_job_description);
        tvJobRequirements = findViewById(R.id.tv_job_requirements);
        tvJobBenefits = findViewById(R.id.tv_job_benefits);

        tvPostedTime = findViewById(R.id.tv_posted_time);

        tvChip1 = findViewById(R.id.tv_chip_1);
        tvChip2 = findViewById(R.id.tv_chip_2);
        tvChip3 = findViewById(R.id.tv_chip_3);
    }

    private void loadJob() {
        int jobId = getIntent().getIntExtra("job_id", -1);

        if (jobId == -1) {
            Toast.makeText(this, "Không tải được job!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        job = AppDatabase.getInstance(this).jobDao().getById(jobId);

        if (job == null) {
            Toast.makeText(this, "Job không tồn tại!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        populateUI();
    }

    private void populateUI() {

        tvJobTitle.setText(job.getTitle());
        tvCompanyName.setText(job.getCompanyName());
        tvSalary.setText(job.getSalary());
        tvLocation.setText(job.getLocation());
        tvJobType.setText(job.getJobType());
        tvJobDescription.setText(job.getDescription());
        tvJobRequirements.setText(job.getRequirements());
        tvJobBenefits.setText(job.getBenefits());

        tvPostedTime.setText(formatPostedTime(job.getPostedDate()));
        setTags(job.getTags());

        CompanyModel company = AppDatabase.getInstance(this)
                .companyDao()
                .getById(job.getCompanyId());

        if (company != null && company.getLogoUri() != null) {
            try {
                imgCompanyLogo.setImageURI(Uri.parse(company.getLogoUri()));
            } catch (Exception e) {
                imgCompanyLogo.setImageResource(R.drawable.ic_company_default);
            }
        } else {
            imgCompanyLogo.setImageResource(R.drawable.ic_company_default);
        }

        // -----------------------------
        // Ẩn nút apply nếu không phải user
        // -----------------------------
        String role = prefs.getString("role", "user");
        if (!role.equals("user")) {
            btnApply.setVisibility(View.GONE);
        }

        // -----------------------------
        // CHECK BOOKMARK STATE
        // -----------------------------
        int userId = prefs.getInt("userId", -1);
        boolean saved = userId != -1 &&
                AppDatabase.getInstance(this).savedJobDao().isSaved(userId, job.getId()) > 0;

        btnBookmark.setImageResource(
                saved ? R.drawable.ic_bookmark_filled : R.drawable.ic_bookmark_outline
        );
    }

    // ============================================================
    // 🔥 FORMAT THỜI GIAN ĐĂNG — ĐỒNG BỘ FORMAT
    // ============================================================
    private String formatPostedTime(long postedMillis) {
        if (postedMillis <= 0) return "";

        long now = System.currentTimeMillis();
        long diff = now - postedMillis;

        long days = TimeUnit.MILLISECONDS.toDays(diff);

        if (days == 0) return "Đăng hôm nay";
        if (days == 1) return "Đăng 1 ngày trước";
        if (days < 7) return "Đăng " + days + " ngày trước";

        long weeks = days / 7;
        if (days < 30) return "Đăng " + weeks + " tuần trước";

        long months = days / 30;
        return "Đăng " + months + " tháng trước";
    }

    private void setTags(String tagsCsv) {

        tvChip1.setVisibility(View.GONE);
        tvChip2.setVisibility(View.GONE);
        tvChip3.setVisibility(View.GONE);

        if (tagsCsv == null || tagsCsv.trim().isEmpty()) return;

        String[] arr = tagsCsv.split(",");

        if (arr.length > 0) {
            tvChip1.setText(arr[0].trim());
            tvChip1.setVisibility(View.VISIBLE);
        }
        if (arr.length > 1) {
            tvChip2.setText(arr[1].trim());
            tvChip2.setVisibility(View.VISIBLE);
        }
        if (arr.length > 2) {
            tvChip3.setText(arr[2].trim());
            tvChip3.setVisibility(View.VISIBLE);
        }
    }

    private void setupEvents() {
        btnBack.setOnClickListener(v -> finish());
        btnApply.setOnClickListener(v -> handleApply());

        btnBookmark.setOnClickListener(v -> toggleBookmark());
        btnShare.setOnClickListener(v -> shareJob());
    }

    // ============================================================
    // 🔥 SAVE JOB (BOOKMARK)
    // ============================================================
    private void toggleBookmark() {
        int userId = prefs.getInt("userId", -1);

        if (userId == -1) {
            Toast.makeText(this, "Bạn cần đăng nhập để lưu công việc!", Toast.LENGTH_SHORT).show();
            return;
        }

        String role = prefs.getString("role", "user");
        if (!role.equals("user")) {
            Toast.makeText(this, "Chỉ ứng viên mới có thể lưu công việc!", Toast.LENGTH_SHORT).show();
            return;
        }

        int existed = AppDatabase.getInstance(this)
                .savedJobDao()
                .isSaved(userId, job.getId());

        if (existed > 0) {
            AppDatabase.getInstance(this).savedJobDao().delete(userId, job.getId());
            btnBookmark.setImageResource(R.drawable.ic_bookmark_outline);
            Toast.makeText(this, "Đã bỏ lưu công việc", Toast.LENGTH_SHORT).show();
        } else {
            SavedJobModel saved = new SavedJobModel(
                    userId,
                    job.getId(),
                    job.getTitle(),
                    job.getCompanyName(),
                    job.getSalary(),
                    job.getLocation()
            );
            AppDatabase.getInstance(this).savedJobDao().insert(saved);
            btnBookmark.setImageResource(R.drawable.ic_bookmark_filled);
            Toast.makeText(this, "Đã lưu công việc", Toast.LENGTH_SHORT).show();
        }
    }

    // ============================================================
    // 🔥 SHARE JOB
    // ============================================================
    private void shareJob() {

        String shareText =
                job.getTitle() + " - " + job.getCompanyName() +
                        "\nLương: " + job.getSalary() +
                        "\nĐịa điểm: " + job.getLocation() +
                        "\n\nXem chi tiết trong ứng dụng JobConnect.";

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);

        startActivity(Intent.createChooser(shareIntent, "Chia sẻ công việc qua"));
    }

    // ============================================================
    // 🔥 HANDLE APPLY
    // ============================================================
    private void handleApply() {

        int userId = prefs.getInt("userId", -1);
        if (userId == -1) {
            Intent login = new Intent(this, LoginActivity.class);
            login.putExtra("return_to_job", job.getId());
            startActivity(login);
            return;
        }

        int existed = AppDatabase.getInstance(this)
                .appliedJobDao()
                .isApplied(userId, job.getId());

        if (existed > 0) {
            Toast.makeText(this, "Bạn đã ứng tuyển công việc này rồi!", Toast.LENGTH_LONG).show();
            return;
        }

        saveApplicationToDatabase(userId);
        sendEmailNoAttachment();

        Toast.makeText(this, "Mở email để gửi đơn ứng tuyển!", Toast.LENGTH_SHORT).show();
    }

    private void saveApplicationToDatabase(int userId) {

        String date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                .format(new java.util.Date());

        AppliedJobModel applied = new AppliedJobModel(
                userId,
                job.getId(),
                job.getTitle(),
                job.getCompanyName(),
                date
        );

        AppDatabase.getInstance(this).appliedJobDao().insert(applied);
    }

    private void sendEmailNoAttachment() {

        CompanyModel company = AppDatabase.getInstance(this)
                .companyDao()
                .getById(job.getCompanyId());

        String hrEmail =
                (company != null && company.getEmail() != null && !company.getEmail().isEmpty())
                        ? company.getEmail()
                        : "hr@example.com";

        Uri mailUri = Uri.parse("mailto:" + hrEmail);

        Intent emailIntent = new Intent(Intent.ACTION_SENDTO, mailUri);

        emailIntent.putExtra(Intent.EXTRA_SUBJECT,
                "Ứng tuyển vị trí " + job.getTitle() + " tại " + job.getCompanyName()
        );

        emailIntent.putExtra(Intent.EXTRA_TEXT,
                "Tôi muốn ứng tuyển vào vị trí: " + job.getTitle()
        );

        try {
            startActivity(Intent.createChooser(emailIntent, "Gửi email bằng:"));
        } catch (Exception e) {
            Toast.makeText(this, "Không tìm thấy ứng dụng email", Toast.LENGTH_LONG).show();
        }
    }
}
