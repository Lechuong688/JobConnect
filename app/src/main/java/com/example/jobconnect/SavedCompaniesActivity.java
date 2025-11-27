package com.example.jobconnect;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.jobconnect.adapters.SavedCompanyAdapter;
import com.example.jobconnect.data.AppDatabase;
import com.example.jobconnect.models.SavedCompanyModel;

import java.util.List;

public class SavedCompaniesActivity extends BaseActivity {

    private RecyclerView rvSavedCompanies;
    private ImageView btnBack;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_saved_companies);

        rvSavedCompanies = findViewById(R.id.rv_saved_companies);
        btnBack = findViewById(R.id.btn_back);
        tvEmpty = findViewById(R.id.tv_empty);

        btnBack.setOnClickListener(v -> finish());

        loadData();
    }

    private void loadData() {
        int userId = getSharedPreferences("UserSession", MODE_PRIVATE)
                .getInt("userId", -1);

        List<SavedCompanyModel> list =
                AppDatabase.getInstance(this)
                        .savedCompanyDao()
                        .getSavedCompanies(userId);

        if (list.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            rvSavedCompanies.setVisibility(View.GONE);
            return;
        }

        rvSavedCompanies.setLayoutManager(new LinearLayoutManager(this));
        rvSavedCompanies.setAdapter(new SavedCompanyAdapter(list));
    }
}
