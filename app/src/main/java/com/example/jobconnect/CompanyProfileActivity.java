package com.example.jobconnect;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.example.jobconnect.data.AppDatabase;
import com.example.jobconnect.models.CompanyModel;

public class CompanyProfileActivity extends BaseActivity {

    private EditText etName, etField, etEmail, etPhone, etAddress, etTax, etDescription, etProducts;
    private ImageView imgLogo;
    private LinearLayout btnPickLogo;
    private Button btnSave;

    private CompanyModel company;
    private int companyId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_company_profile);

        initViews();
        loadCompany();
        setupSave();
    }

    private void initViews() {
        imgLogo = findViewById(R.id.employer_img_company_logo);
        btnPickLogo = findViewById(R.id.employer_pick_logo);

        etName = findViewById(R.id.employer_et_company_name);
        etField = findViewById(R.id.employer_et_company_field);
        etEmail = findViewById(R.id.employer_et_company_email);
        etPhone = findViewById(R.id.employer_et_company_phone);
        etAddress = findViewById(R.id.employer_et_company_address);

        etTax = findViewById(R.id.employer_et_company_tax);
        etDescription = findViewById(R.id.employer_et_company_description);
        etProducts = findViewById(R.id.employer_et_company_products);

        btnSave = findViewById(R.id.btn_employer_update_company);
    }

    private void loadCompany() {

        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        companyId = prefs.getInt("companyId", -1);

        if (companyId == -1) {
            Toast.makeText(this, getString(R.string.error_company_id_not_found), Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        company = AppDatabase.getInstance(this).companyDao().getById(companyId);

        if (company == null) {
            Toast.makeText(this, getString(R.string.error_company_not_found), Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        etName.setText(company.getName());
        etField.setText(company.getField());
        etEmail.setText(company.getEmail());
        etPhone.setText(company.getPhone());
        etAddress.setText(company.getAddress());

        etTax.setText(company.getTaxCode());
        etDescription.setText(company.getDescription());
        etProducts.setText(company.getProducts());

        if (company.getLogoUri() != null) {
            imgLogo.setImageURI(android.net.Uri.parse(company.getLogoUri()));
        }
    }

    private void setupSave() {

        btnSave.setOnClickListener(v -> {

            company.setName(etName.getText().toString().trim());
            company.setField(etField.getText().toString().trim());
            company.setEmail(etEmail.getText().toString().trim());
            company.setPhone(etPhone.getText().toString().trim());
            company.setAddress(etAddress.getText().toString().trim());

            company.setTaxCode(etTax.getText().toString().trim());
            company.setDescription(etDescription.getText().toString().trim());
            company.setProducts(etProducts.getText().toString().trim());

            AppDatabase.getInstance(this).companyDao().update(company);

            Toast.makeText(this, getString(R.string.success_company_saved), Toast.LENGTH_SHORT).show();
        });
    }
}
