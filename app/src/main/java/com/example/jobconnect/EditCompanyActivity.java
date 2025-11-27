package com.example.jobconnect;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.example.jobconnect.data.AppDatabase;
import com.example.jobconnect.models.CompanyModel;

public class EditCompanyActivity extends BaseActivity {

    private static final int PICK_IMAGE = 100;

    private EditText etName, etField, etTax, etEmail, etPhone, etAddress, etDescription, etProducts;
    private Button btnUpdate;
    private ImageView imgLogo;

    private CompanyModel company;
    private Uri logoUri = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_company);

        imgLogo = findViewById(R.id.img_company_logo);
        etName = findViewById(R.id.et_company_name);
        etField = findViewById(R.id.et_company_field);
        etTax = findViewById(R.id.et_company_tax);
        etEmail = findViewById(R.id.et_company_email);
        etPhone = findViewById(R.id.et_company_phone);
        etAddress = findViewById(R.id.et_company_address);
        etDescription = findViewById(R.id.et_company_description);
        etProducts = findViewById(R.id.et_company_products);
        btnUpdate = findViewById(R.id.btn_update_company);

        int companyId = getIntent().getIntExtra("company_id", -1);

        if (companyId == -1) {
            Toast.makeText(this, getString(R.string.error_company_id_not_found), Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        company = AppDatabase.getInstance(this).companyDao().getById(companyId);

        if (company == null) {
            Toast.makeText(this, getString(R.string.error_company_data_not_found), Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadCompanyInfo();
        setupEvents();
    }

    private void loadCompanyInfo() {
        etName.setText(company.getName());
        etField.setText(company.getField());
        etTax.setText(company.getTaxCode());
        etEmail.setText(company.getEmail());
        etPhone.setText(company.getPhone());
        etAddress.setText(company.getAddress());
        etDescription.setText(company.getDescription());
        etProducts.setText(company.getProducts());

        if (company.getLogoUri() != null) {
            try {
                Uri uri = Uri.parse(company.getLogoUri());
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
                imgLogo.setImageBitmap(bitmap);
                logoUri = uri;
            } catch (Exception ignored) {}
        }
    }

    private void setupEvents() {
        imgLogo.setOnClickListener(v -> {
            Intent pick = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(pick, PICK_IMAGE);
        });

        btnUpdate.setOnClickListener(v -> updateCompany());
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE && resultCode == RESULT_OK && data != null) {
            logoUri = data.getData();

            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), logoUri);
                imgLogo.setImageBitmap(bitmap);
            } catch (Exception ignored) {}
        }
    }

    private void updateCompany() {

        String name = etName.getText().toString().trim();
        String field = etField.getText().toString().trim();
        String tax = etTax.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String address = etAddress.getText().toString().trim();
        String desc = etDescription.getText().toString().trim();
        String products = etProducts.getText().toString().trim();

        if (name.isEmpty() || field.isEmpty()) {
            Toast.makeText(this, getString(R.string.error_empty_name_field), Toast.LENGTH_SHORT).show();
            return;
        }

        company.setName(name);
        company.setField(field);
        company.setTaxCode(tax);
        company.setEmail(email);
        company.setPhone(phone);
        company.setAddress(address);
        company.setDescription(desc);
        company.setProducts(products);

        if (logoUri != null) {
            company.setLogoUri(logoUri.toString());
        }

        AppDatabase.getInstance(this).companyDao().update(company);

        Toast.makeText(this, getString(R.string.success_company_updated), Toast.LENGTH_SHORT).show();
        finish();
    }
}
