package com.example.jobconnect;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Button;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.jobconnect.adapters.JobAdapter;
import com.example.jobconnect.data.AppDatabase;
import com.example.jobconnect.models.JobModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.ArrayList;
import java.util.List;

public class JobListActivity extends BaseActivity implements JobAdapter.JobActionListener {

    private RecyclerView rvJobList;
    private JobAdapter jobAdapter;
    private List<JobModel> jobList = new ArrayList<>();
    private List<JobModel> filteredList = new ArrayList<>();

    private EditText etSearch;
    private BottomNavigationView bottomNavigation;

    private TextView chipAll, chipNew, chipRemote, chipPartTime, chipSenior;
    private ImageView btnFilter;
    private ImageView btnNotifications;   // NEW

    private String selectedLocation = "";
    private String selectedSalary = "";
    private String selectedLevel = "";
    private String selectedEmployment = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_joblist);

        initViews();
        setupRecyclerView();
        setupFilters();
        setupBottomNav();
        setupSearch();
        setupFilterDialog();
        setupNotificationButton();      // NEW

        loadJobs();
    }

    private void loadJobs() {
        jobList = AppDatabase.getInstance(this).jobDao().getAll();
        filteredList.clear();
        filteredList.addAll(jobList);

        if (jobAdapter != null) jobAdapter.notifyDataSetChanged();
    }

    private void initViews() {
        rvJobList = findViewById(R.id.rv_job_list);
        etSearch = findViewById(R.id.et_search);
        bottomNavigation = findViewById(R.id.bottom_navigation);

        chipAll = findViewById(R.id.chip_all);
        chipNew = findViewById(R.id.chip_new);
        chipRemote = findViewById(R.id.chip_remote);
        chipPartTime = findViewById(R.id.chip_parttime);
        chipSenior = findViewById(R.id.chip_senior);

        btnFilter = findViewById(R.id.btn_filter);
        btnNotifications = findViewById(R.id.btn_notifications);   // NEW
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterSearch(s.toString());
            }

            @Override public void afterTextChanged(android.text.Editable s) {}
        });
    }

    private void filterSearch(String keyword) {
        filteredList.clear();

        if (keyword.trim().isEmpty()) {
            filteredList.addAll(jobList);
        } else {
            String k = keyword.toLowerCase().trim();

            for (JobModel job : jobList) {
                if (job.getTitle().toLowerCase().contains(k)
                        || job.getCompanyName().toLowerCase().contains(k)
                        || job.getLocation().toLowerCase().contains(k)) {
                    filteredList.add(job);
                }
            }
        }
        jobAdapter.notifyDataSetChanged();
    }

    private void setupRecyclerView() {
        jobAdapter = new JobAdapter(this, filteredList, this);
        rvJobList.setLayoutManager(new LinearLayoutManager(this));
        rvJobList.setAdapter(jobAdapter);
    }

    private void setupFilters() {
        chipAll.setOnClickListener(v -> filterQuick("all"));
        chipNew.setOnClickListener(v -> filterQuick("new"));
        chipRemote.setOnClickListener(v -> filterQuick("remote"));
        chipPartTime.setOnClickListener(v -> filterQuick("parttime"));
        chipSenior.setOnClickListener(v -> filterQuick("senior"));
    }

    private void filterQuick(String type) {
        filteredList.clear();

        for (JobModel j : jobList) {

            String title = j.getTitle().toLowerCase();
            String jobType = j.getJobType().toLowerCase();
            String tags = j.getTags() == null ? "" : j.getTags().toLowerCase();

            boolean match = false;

            switch (type) {

                case "new": {
                    long now = System.currentTimeMillis();
                    long days = (now - j.getPostedDate()) / (1000 * 60 * 60 * 24);
                    if (days <= 3) match = true;
                    break;
                }

                case "remote": {
                    if (jobType.contains("remote")
                            || jobType.contains("work from home")
                            || jobType.contains("wfh")
                            || jobType.contains("từ xa")
                            || tags.contains("remote"))
                        match = true;
                    break;
                }

                case "parttime": {
                    if (jobType.contains("part")
                            || jobType.contains("bán thời gian")
                            || tags.contains("part-time")
                            || tags.contains("part time"))
                        match = true;
                    break;
                }

                case "senior": {
                    if (title.contains("senior")
                            || title.contains("cao cấp")
                            || title.contains("leader")
                            || tags.contains("senior"))
                        match = true;
                    break;
                }

                default:
                    match = true;
            }

            if (match) filteredList.add(j);
        }

        jobAdapter.notifyDataSetChanged();
        highlightChip(type);
    }


    private void highlightChip(String type) {
        TextView[] chips = {chipAll, chipNew, chipRemote, chipPartTime, chipSenior};

        for (TextView chip : chips) {
            chip.setBackgroundResource(R.drawable.chip_background_default);
            chip.setTextColor(getColor(R.color.black));
            chip.setTypeface(null, Typeface.NORMAL);
        }

        TextView selected = chipAll;

        switch (type) {
            case "new": selected = chipNew; break;
            case "remote": selected = chipRemote; break;
            case "parttime": selected = chipPartTime; break;
            case "senior": selected = chipSenior; break;
        }

        selected.setBackgroundResource(R.drawable.chip_background_selected);
        selected.setTextColor(getColor(R.color.white));
        selected.setTypeface(null, Typeface.BOLD);
    }

    private void setupBottomNav() {
        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_jobs) return true;

            if (id == R.id.nav_company) {
                startActivity(new Intent(this, CompanyListActivity.class));
                return true;
            }

            if (id == R.id.nav_chat) {
                startActivity(new Intent(this, CustomerSupportActivity.class));
                return true;
            }

            if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                return true;
            }

            return false;
        });
    }

    @Override
    public void onView(JobModel job) {
        Intent i = new Intent(this, JobDetailActivity.class);
        i.putExtra("job_id", job.getId());
        startActivity(i);
    }

    @Override
    public void onEdit(JobModel job) {
        Intent i = new Intent(this, EditJobActivity.class);
        i.putExtra("job_id", job.getId());
        startActivity(i);
    }

    @Override
    public void onDelete(JobModel job) {
        AppDatabase.getInstance(this).jobDao().delete(job);
        filteredList.remove(job);
        jobAdapter.notifyDataSetChanged();
        loadJobs();
    }

    // ==============================================================================
    //  FILTER DIALOG
    // ==============================================================================
    private void setupFilterDialog() {
        btnFilter.setOnClickListener(v -> {
            BottomSheetDialog dialog = new BottomSheetDialog(JobListActivity.this);
            View view = getLayoutInflater().inflate(R.layout.dialog_filer_job, null);
            dialog.setContentView(view);

            androidx.appcompat.widget.AppCompatSpinner spLocation = view.findViewById(R.id.sp_location);
            androidx.appcompat.widget.AppCompatSpinner spSalary = view.findViewById(R.id.sp_salary);
            androidx.appcompat.widget.AppCompatSpinner spLevel = view.findViewById(R.id.sp_level);
            androidx.appcompat.widget.AppCompatSpinner spEmployment = view.findViewById(R.id.sp_employment);

            spLocation.setAdapter(new ArrayAdapter<>(this,
                    android.R.layout.simple_spinner_dropdown_item,
                    new String[]{
                            getString(R.string.filter_all),
                            getString(R.string.filter_hanoi),
                            getString(R.string.filter_hcm),
                            getString(R.string.filter_danang),
                            getString(R.string.filter_cantho)
                    }
            ));

            spSalary.setAdapter(new ArrayAdapter<>(this,
                    android.R.layout.simple_spinner_dropdown_item,
                    new String[]{
                            getString(R.string.filter_all),
                            getString(R.string.filter_salary_1),
                            getString(R.string.filter_salary_2),
                            getString(R.string.filter_salary_3),
                            getString(R.string.filter_salary_4)
                    }
            ));

            spLevel.setAdapter(new ArrayAdapter<>(this,
                    android.R.layout.simple_spinner_dropdown_item,
                    new String[]{
                            getString(R.string.filter_all),
                            getString(R.string.filter_level_intern),
                            getString(R.string.filter_level_fresher),
                            getString(R.string.filter_level_junior),
                            getString(R.string.filter_level_senior)
                    }
            ));

            spEmployment.setAdapter(new ArrayAdapter<>(this,
                    android.R.layout.simple_spinner_dropdown_item,
                    new String[]{
                            getString(R.string.filter_all),
                            getString(R.string.filter_emp_full),
                            getString(R.string.filter_emp_part),
                            getString(R.string.filter_emp_remote),
                            getString(R.string.filter_emp_hybrid)
                    }
            ));

            Button btnApply = view.findViewById(R.id.btn_apply);
            btnApply.setText(getString(R.string.filter_apply));

            btnApply.setOnClickListener(v1 -> {
                selectedLocation = spLocation.getSelectedItem().toString();
                selectedSalary = spSalary.getSelectedItem().toString();
                selectedLevel = spLevel.getSelectedItem().toString();
                selectedEmployment = spEmployment.getSelectedItem().toString();

                applyAdvancedFilter();
                dialog.dismiss();
            });

            dialog.show();
        });
    }

    private int[] parseRange(String s) {
        try {
            String clean = s.replace("triệu", "").replace("million", "").trim();
            String[] p = clean.split("-");
            return new int[]{
                    Integer.parseInt(p[0].trim()),
                    Integer.parseInt(p[1].trim())
            };
        } catch (Exception e) {
            return new int[]{0, 999};
        }
    }

    private void applyAdvancedFilter() {
        filteredList.clear();

        for (JobModel j : jobList) {

            boolean okLoc = selectedLocation.equals(getString(R.string.filter_all))
                    || j.getLocation().equalsIgnoreCase(selectedLocation);

            boolean okEmp = selectedEmployment.equals(getString(R.string.filter_all))
                    || j.getJobType().equalsIgnoreCase(selectedEmployment);

            boolean okLevel = selectedLevel.equals(getString(R.string.filter_all))
                    || j.getTitle().toLowerCase().contains(selectedLevel.toLowerCase());

            boolean okSalary = true;

            if (!selectedSalary.equals(getString(R.string.filter_all))) {
                int[] userR = parseRange(selectedSalary);
                int[] jobR = parseRange(j.getSalary());
                okSalary = jobR[1] >= userR[0] && jobR[0] <= userR[1];
            }

            if (okLoc && okEmp && okLevel && okSalary) {
                filteredList.add(j);
            }
        }

        jobAdapter.notifyDataSetChanged();
    }

    // ==========================================================================
    //  NOTIFICATION BUTTON
    // ==========================================================================
    private void setupNotificationButton() {
        btnNotifications.setOnClickListener(v -> {
            Intent intent = new Intent(JobListActivity.this, NotificationActivity.class);
            startActivity(intent);
        });
    }

    private void updateNotificationIcon() {
        int userId = getSharedPreferences("UserSession", MODE_PRIVATE)
                .getInt("userId", -1);

        if (userId == -1) {
            btnNotifications.setImageResource(R.drawable.ic_notifications_outline);
            return;
        }

        int unread = AppDatabase.getInstance(this)
                .notificationDao()
                .countUnread(userId);

        btnNotifications.setImageResource(
                unread > 0
                        ? R.drawable.ic_notifications_active
                        : R.drawable.ic_notifications_outline
        );
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadJobs();
        updateNotificationIcon();   // NEW
    }
}
