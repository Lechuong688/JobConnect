package com.example.jobconnect;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import com.example.jobconnect.data.AppDatabase;
import com.example.jobconnect.models.CompanyModel;
import com.example.jobconnect.models.UserModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class RegisterActivity extends BaseActivity {

    TextInputEditText etFullName, etEmailRegister, etPasswordRegister, etConfirmPassword;
    MaterialButton btnRegister;

    RadioGroup rgRole;
    RadioButton rbUser, rbEmployer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        initViews();

        btnRegister.setOnClickListener(v -> handleRegister());

        findViewById(R.id.tvGoToLogin).setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void initViews() {
        etFullName        = findViewById(R.id.etFullName);
        etEmailRegister   = findViewById(R.id.etEmailRegister);
        etPasswordRegister = findViewById(R.id.etPasswordRegister);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnRegister       = findViewById(R.id.btnRegister);

        rgRole = findViewById(R.id.rgRole);
        rbUser = findViewById(R.id.rbUser);
        rbEmployer = findViewById(R.id.rbEmployer);
    }

    private void handleRegister() {

        String name     = etFullName.getText().toString().trim();
        String email    = etEmailRegister.getText().toString().trim();
        String pass     = etPasswordRegister.getText().toString().trim();
        String confirm  = etConfirmPassword.getText().toString().trim();

        // ===================================
        // VALIDATION
        // ===================================
        if (name.isEmpty() || email.isEmpty() || pass.isEmpty() || confirm.isEmpty()) {
            Toast.makeText(this, "Vui lòng điền đầy đủ thông tin!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Email phải hợp lệ (regex chuẩn Android)
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Email không đúng định dạng!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Mật khẩu tối thiểu 6 ký tự + có chữ + có số
        if (!isStrongPassword(pass)) {
            Toast.makeText(this,
                    "Mật khẩu phải chứa ít nhất 6 ký tự, bao gồm chữ và số!",
                    Toast.LENGTH_LONG).show();
            return;
        }

        if (!pass.equals(confirm)) {
            Toast.makeText(this, "Xác nhận mật khẩu không khớp!", Toast.LENGTH_SHORT).show();
            return;
        }

        // ===================================
        // DATABASE
        // ===================================
        AppDatabase db = AppDatabase.getInstance(this);

        // Check email tồn tại
        if (db.userDao().getUserByEmail(email) != null) {
            Toast.makeText(this, "Email đã tồn tại trong hệ thống!", Toast.LENGTH_SHORT).show();
            return;
        }

        String role = rbEmployer.isChecked() ? "employer" : "user";

        // ===================================
        // TẠO USER
        // ===================================
        UserModel newUser = new UserModel(
                name,
                email,
                pass,
                "",     // phone
                role,
                "",     // birthday
                "",     // address
                null    // companyId
        );

        long insertedUserId;

        try {
            insertedUserId = db.userDao().insert(newUser);
        } catch (Exception e) {
            Toast.makeText(this, "Email đã tồn tại (Unique Constraint)!", Toast.LENGTH_SHORT).show();
            return;
        }

        newUser.setId((int) insertedUserId);

        // ===================================
        // EMPLOYER → TẠO COMPANY MẶC ĐỊNH
        // ===================================
        if (role.equals("employer")) {

            CompanyModel company = new CompanyModel(
                    name + " Company",
                    "",
                    "",
                    "",
                    "",
                    email,
                    "Chưa cập nhật mô tả",
                    "Chưa cập nhật sản phẩm",
                    null
            );

            long createdCompanyId = db.companyDao().insert(company);

            // Gắn companyId cho user
            newUser.setCompanyId((int) createdCompanyId);
            db.userDao().update(newUser);
        }

        // ===================================
        // ĐĂNG KÝ THÀNH CÔNG
        // ===================================
        Toast.makeText(this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show();

        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }

    // ===================================
    // CHECK MẬT KHẨU MẠNH
    // ===================================
    private boolean isStrongPassword(String pass) {
        if (pass.length() < 6) return false;

        boolean hasLetter = false;
        boolean hasDigit = false;

        for (char c : pass.toCharArray()) {
            if (Character.isLetter(c)) hasLetter = true;
            if (Character.isDigit(c)) hasDigit = true;
        }

        return hasLetter && hasDigit;
    }
}
