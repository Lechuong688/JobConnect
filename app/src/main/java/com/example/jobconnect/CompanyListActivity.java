package com.example.jobconnect;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.jobconnect.adapters.CompanyAdapter;
import com.example.jobconnect.data.AppDatabase;
import com.example.jobconnect.data.CompanyDao;
import com.example.jobconnect.data.SavedCompanyDao;
import com.example.jobconnect.models.CompanyModel;
import com.example.jobconnect.models.SavedCompanyModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

public class CompanyListActivity extends BaseActivity {

    private RecyclerView rvCompanyList;
    private EditText etSearch;
    private ImageView btnRefresh;
    private TextView tvAll, tvIt, tvEdu, tvFinance, tvTrade;

    private CompanyAdapter adapter;
    private CompanyDao companyDao;
    private SavedCompanyDao savedDao;

    private List<CompanyModel> companyList;

    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_company_list);

        initViews();
        initDaos();
        loadUserRoleAndSetupAdapter();
        setupRecyclerView();
        setupRefresh();
        setupSearch();
        setupFilterButtons();
        setupBottomNav();
    }

    private void initViews() {
        rvCompanyList = findViewById(R.id.rv_company_list);
        etSearch = findViewById(R.id.et_search_company);
        btnRefresh = findViewById(R.id.btn_refresh);

        tvAll = findViewById(R.id.tv_filter_all);
        tvIt = findViewById(R.id.tv_filter_it);
        tvEdu = findViewById(R.id.tv_filter_edu);
        tvFinance = findViewById(R.id.tv_filter_finance);
        tvTrade = findViewById(R.id.tv_filter_trade);

        bottomNavigation = findViewById(R.id.bottom_navigation);
    }

    private void initDaos() {
        companyDao = AppDatabase.getInstance(this).companyDao();
        savedDao = AppDatabase.getInstance(this).savedCompanyDao();
        companyList = new ArrayList<>(companyDao.getAll());
    }

    private void loadUserRoleAndSetupAdapter() {

        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        String role = prefs.getString("role", "user");
        int userId = prefs.getInt("userId", -1);

        boolean canEdit = role.equals("admin") || role.equals("employer");
        boolean isUser = role.equals("user") && userId != -1;

        adapter = new CompanyAdapter(
                companyList,

                // VIEW
                company -> {
                    Intent i = new Intent(this, CompanyDetailActivity.class);
                    i.putExtra("company_id", company.getId());
                    startActivity(i);
                },

                // EDIT (admin/employer only)
                canEdit ? company -> {
                    Intent i = new Intent(this, EditCompanyActivity.class);
                    i.putExtra("company_id", company.getId());
                    startActivity(i);
                } : null,

                // DELETE (admin/employer only)
                canEdit ? company -> {
                    companyDao.delete(company);
                    companyList.remove(company);
                    adapter.updateList(companyList);
                } : null,

                // SAVE / UNSAVE (user only)
                isUser ? company -> toggleSaveCompany(userId, company) : null,

                // isSavedList = false
                false
        );
    }

    private void setupRecyclerView() {
        rvCompanyList.setLayoutManager(new LinearLayoutManager(this));
        rvCompanyList.setAdapter(adapter);
    }

    private void setupRefresh() {
        btnRefresh.setOnClickListener(v -> {
            Animation rotate = AnimationUtils.loadAnimation(this, R.anim.rotate_refresh);
            v.startAnimation(rotate);

            companyList.clear();
            companyList.addAll(companyDao.getAll());
            adapter.updateList(companyList);
            etSearch.setText("");

            Toast.makeText(this, "Đã tải lại danh sách", Toast.LENGTH_SHORT).show();
        });
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

                String key = s.toString().trim().toLowerCase();
                List<CompanyModel> result = new ArrayList<>();

                if (key.isEmpty()) {
                    adapter.updateList(companyList);
                    return;
                }

                for (CompanyModel c : companyList) {
                    if (c.getName().toLowerCase().contains(key)
                            || c.getField().toLowerCase().contains(key)
                            || c.getAddress().toLowerCase().contains(key)) {
                        result.add(c);
                    }
                }

                adapter.updateList(result);
            }

            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void setupFilterButtons() {
        tvAll.setOnClickListener(v -> filterCompanies("all"));
        tvIt.setOnClickListener(v -> filterCompanies("it"));
        tvEdu.setOnClickListener(v -> filterCompanies("edu"));
        tvFinance.setOnClickListener(v -> filterCompanies("finance"));
        tvTrade.setOnClickListener(v -> filterCompanies("trade"));
    }

    // ==========================================================
    // 🔥 FILTER REAL-LIFE (tối ưu theo thực tế công ty VN)
    // ==========================================================
    private void filterCompanies(String type) {
        List<CompanyModel> result = new ArrayList<>();

        for (CompanyModel c : companyList) {

            String f = c.getField().toLowerCase();
            boolean match = false;

            switch (type) {

                case "it":
                    if (f.contains("it") || f.contains("công nghệ") || f.contains("software") ||
                            f.contains("tech") || f.contains("ai") || f.contains("data"))
                        match = true;
                    break;

                case "edu":
                    if (f.contains("giáo dục") || f.contains("education") ||
                            f.contains("training") || f.contains("đào tạo"))
                        match = true;
                    break;

                case "finance":
                    if (f.contains("finance") || f.contains("ngân hàng") || f.contains("bank") ||
                            f.contains("fintech") || f.contains("chứng khoán"))
                        match = true;
                    break;

                case "trade":
                    if (f.contains("thương mại") || f.contains("retail") ||
                            f.contains("e-commerce") || f.contains("shop"))
                        match = true;
                    break;

                default:
                    match = true;
            }

            if (match) result.add(c);
        }

        adapter.updateList(result);
    }

    // ==========================================================
    // SAVE / UNSAVE COMPANY
    // ==========================================================
    private void toggleSaveCompany(int userId, CompanyModel company) {

        int exists = savedDao.isSaved(userId, company.getId());

        if (exists > 0) {
            savedDao.delete(userId, company.getId());
            Toast.makeText(this, "Đã bỏ lưu công ty", Toast.LENGTH_SHORT).show();
        } else {
            savedDao.insert(
                    new SavedCompanyModel(
                            userId,
                            company.getId(),
                            company.getName(),
                            company.getField(),
                            company.getAddress(),
                            company.getLogoUri()
                    )
            );
            Toast.makeText(this, "Đã lưu công ty", Toast.LENGTH_SHORT).show();
        }

        adapter.notifyDataSetChanged();
    }

    // ==========================================================
    // BOTTOM NAVIGATION
    // ==========================================================
    private void setupBottomNav() {

        bottomNavigation.setSelectedItemId(R.id.nav_company);

        bottomNavigation.setOnItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_jobs) {
                startActivity(new Intent(this, JobListActivity.class));
                finish();
            }

            if (id == R.id.nav_chat) {
                startActivity(new Intent(this, CustomerSupportActivity.class));
                finish();
            }

            if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                finish();
            }

            return true;
        });
    }
}
