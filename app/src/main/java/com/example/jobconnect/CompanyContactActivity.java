package com.example.jobconnect;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.jobconnect.data.AppDatabase;
import com.example.jobconnect.models.CompanyModel;

public class CompanyContactActivity extends BaseActivity {

    private TextView tvTitle, tvPhone;
    private ImageView btnBack;
    private Button btnCallNow, btnZalo;

    private CompanyModel company;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_company_contact);

        int companyId = getIntent().getIntExtra("company_id", -1);
        company = AppDatabase.getInstance(this).companyDao().getById(companyId);

        initViews();
        setupUI();
        setupEvents();
    }

    private void initViews() {
        tvTitle = findViewById(R.id.tv_contact_title);
        tvPhone = findViewById(R.id.tv_contact_phone);

        btnBack = findViewById(R.id.btn_back_contact);
        btnCallNow = findViewById(R.id.btn_call_now);
        btnZalo = findViewById(R.id.btn_zalo);
    }

    private void setupUI() {
        if (company != null) {
            tvTitle.setText(getString(R.string.contact_title_prefix) + " " + company.getName());
            tvPhone.setText(getString(R.string.contact_phone_prefix) + " " + company.getPhone());
        }
    }

    private void setupEvents() {

        btnBack.setOnClickListener(v -> finish());

        // ============================
        // GỌI ĐIỆN NGAY
        // ============================
        btnCallNow.setOnClickListener(v -> {

            if (company == null || company.getPhone() == null) {
                Toast.makeText(this, getString(R.string.error_no_phone), Toast.LENGTH_SHORT).show();
                return;
            }

            String phone = company.getPhone()
                    .replace(" ", "")
                    .replace("-", "")
                    .replace("(", "")
                    .replace(")", "");

            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:" + phone));

            try {
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(this, getString(R.string.error_open_dial), Toast.LENGTH_SHORT).show();
            }
        });

        // ============================
        // NHẮN ZALO
        // ============================
        btnZalo.setOnClickListener(v -> {

            if (company == null || company.getPhone() == null) {
                Toast.makeText(this, getString(R.string.error_no_phone), Toast.LENGTH_SHORT).show();
                return;
            }

            String phone = company.getPhone().replace(" ", "").replace("-", "");

            if (phone.startsWith("0")) {
                phone = "+84" + phone.substring(1);
            }

            Intent zaloIntent = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://zalo.me/" + phone)
            );

            try {
                startActivity(zaloIntent);
            } catch (Exception e) {
                Toast.makeText(this, getString(R.string.error_open_zalo), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
