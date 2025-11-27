package com.example.jobconnect;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.jobconnect.data.AppDatabase;
import com.example.jobconnect.models.UserModel;

public class ChangePasswordActivity extends BaseActivity {

    private EditText etOldPass, etNewPass, etConfirmPass;
    private Button btnChange;

    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);

        prefs = getSharedPreferences("UserSession", MODE_PRIVATE);

        initViews();
        setupEvents();
    }

    private void initViews() {
        etOldPass = findViewById(R.id.et_old_password);
        etNewPass = findViewById(R.id.et_new_password);
        etConfirmPass = findViewById(R.id.et_confirm_password);
        btnChange = findViewById(R.id.btn_change_password);
    }

    private void setupEvents() {
        btnChange.setOnClickListener(v -> handleChangePassword());
    }

    private void handleChangePassword() {

        int userId = prefs.getInt("userId", -1);

        if (userId == -1) {
            Toast.makeText(this, getString(R.string.error_not_logged_in), Toast.LENGTH_SHORT).show();
            return;
        }

        String oldPass = etOldPass.getText().toString().trim();
        String newPass = etNewPass.getText().toString().trim();
        String confirmPass = etConfirmPass.getText().toString().trim();

        if (oldPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
            Toast.makeText(this, getString(R.string.error_fill_all_fields), Toast.LENGTH_SHORT).show();
            return;
        }

        // Lấy user từ database
        UserModel user = AppDatabase.getInstance(this).userDao().getById(userId);

        if (user == null) {
            Toast.makeText(this, getString(R.string.error_user_not_found1), Toast.LENGTH_SHORT).show();
            return;
        }

        // Kiểm tra mật khẩu cũ
        if (!user.getPassword().equals(oldPass)) {
            Toast.makeText(this, getString(R.string.error_wrong_old_password), Toast.LENGTH_SHORT).show();
            return;
        }

        // Kiểm tra new == old
        if (newPass.equals(oldPass)) {
            Toast.makeText(this, getString(R.string.error_new_equals_old), Toast.LENGTH_SHORT).show();
            return;
        }

        // Validate độ mạnh mật khẩu mới
        if (!isStrongPassword(newPass)) {
            Toast.makeText(
                    this,
                    getString(R.string.error_weak_password),
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        // Kiểm tra confirm
        if (!newPass.equals(confirmPass)) {
            Toast.makeText(this, getString(R.string.error_confirm_not_match), Toast.LENGTH_SHORT).show();
            return;
        }

        // Update password
        user.setPassword(newPass);
        AppDatabase.getInstance(this).userDao().update(user);

        Toast.makeText(this, getString(R.string.success_password_changed), Toast.LENGTH_SHORT).show();

        finish(); // back về Profile
    }


    // ======================================================
    // PASSWORD VALIDATOR
    // ======================================================
    private boolean isStrongPassword(String pass) {
        if (pass.length() < 6) return false;

        boolean hasDigit = false;
        boolean hasUpper = false;

        for (char c : pass.toCharArray()) {
            if (Character.isDigit(c)) hasDigit = true;
            if (Character.isUpperCase(c)) hasUpper = true;
        }

        return hasDigit && hasUpper;
    }
}
