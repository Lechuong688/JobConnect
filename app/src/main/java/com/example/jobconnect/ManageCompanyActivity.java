package com.example.jobconnect;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.jobconnect.adapters.CompanyAdapter;
import com.example.jobconnect.data.AppDatabase;
import com.example.jobconnect.data.CompanyDao;
import com.example.jobconnect.models.CompanyModel;
import com.example.jobconnect.models.SavedCompanyModel;

import java.util.ArrayList;
import java.util.List;

public class ManageCompanyActivity extends BaseActivity {

    private RecyclerView recyclerCompanies;
    private CompanyAdapter adapter;
    private List<CompanyModel> companyList;
    private CompanyDao companyDao;

    private int userId;
    private boolean isUser, canEdit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_companies);

        recyclerCompanies = findViewById(R.id.rv_companies);
        recyclerCompanies.setLayoutManager(new LinearLayoutManager(this));

        companyDao = AppDatabase.getInstance(this).companyDao();
        companyList = new ArrayList<>(companyDao.getAll());

        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        String role = prefs.getString("role", "user");
        userId = prefs.getInt("userId", -1);

        isUser = role.equals("user");
        canEdit = role.equals("admin") || role.equals("employer");

        initAdapter();
        recyclerCompanies.setAdapter(adapter);
    }

    // =====================================================================================
    // INIT ADAPTER
    // =====================================================================================
    private void initAdapter() {

        adapter = new CompanyAdapter(
                companyList,

                // VIEW COMPANY
                company -> {
                    Intent i = new Intent(this, CompanyDetailActivity.class);
                    i.putExtra("company_id", company.getId());
                    startActivity(i);
                },

                // EDIT (only admin/employer)
                canEdit ? company -> {
                    Intent i = new Intent(this, EditCompanyActivity.class);
                    i.putExtra("company_id", company.getId());
                    startActivity(i);
                } : null,

                // DELETE (only admin/employer)
                canEdit ? company -> {
                    companyDao.delete(company);
                    companyList.remove(company);
                    adapter.updateList(companyList);

                    Toast.makeText(
                            this,
                            "Đã xóa công ty " + company.getName(),
                            Toast.LENGTH_SHORT
                    ).show();
                } : null,

                // SAVE COMPANY (only user)
                isUser ? company -> toggleSaveCompany(userId, company) : null,

                false
        );
    }

    // =====================================================================================
    // SAVE / UNSAVE COMPANY
    // =====================================================================================
    private void toggleSaveCompany(int userId, CompanyModel company) {
        if (userId == -1) return;

        boolean isSaved =
                AppDatabase.getInstance(this)
                        .savedCompanyDao()
                        .isSaved(userId, company.getId()) > 0;

        if (isSaved) {
            AppDatabase.getInstance(this)
                    .savedCompanyDao()
                    .delete(userId, company.getId());

            Toast.makeText(this,
                    "Đã bỏ lưu công ty",
                    Toast.LENGTH_SHORT).show();

        } else {
            SavedCompanyModel saved = new SavedCompanyModel(
                    userId,
                    company.getId(),
                    company.getName(),
                    company.getField(),
                    company.getAddress(),
                    company.getLogoUri()
            );

            AppDatabase.getInstance(this)
                    .savedCompanyDao()
                    .insert(saved);

            Toast.makeText(this,
                    "Đã lưu công ty",
                    Toast.LENGTH_SHORT).show();
        }
    }


    // =====================================================================================
    // REFRESH WHEN RETURN
    // =====================================================================================
    @Override
    protected void onResume() {
        super.onResume();

        companyList.clear();
        companyList.addAll(companyDao.getAll());

        adapter.updateList(companyList);
    }
}
