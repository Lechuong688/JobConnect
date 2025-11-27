package com.example.jobconnect;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.jobconnect.data.AppDatabase;
import com.example.jobconnect.models.UserModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class ProfileActivity extends BaseActivity {

    private LinearLayout btnProfile, btnApplied, btnSaved, btnSavedCompany, btnPassword, btnLanguage, btnLogout;
    private BottomNavigationView bottomNavigation;

    private SharedPreferences prefs;

    private ImageView imgAvatar;
    private TextView tvUserName, tvUserPhone;
    private ImageView btnSettings;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        prefs = getSharedPreferences("UserSession", MODE_PRIVATE);

        requestImagePermission();
        initViews();
        loadUserInfo();
        setupLoginLogoutButton();
        setupClicks();
        setupBottomNav();
    }

    private void initViews() {
        btnProfile = findViewById(R.id.btn_profile);
        btnApplied = findViewById(R.id.btn_orders);         // đổi label thành "Công việc đã ứng tuyển"
        btnSaved = findViewById(R.id.btn_saved);           // Công việc đã lưu
        btnSavedCompany = findViewById(R.id.btn_saved_company); // thêm mới
        btnPassword = findViewById(R.id.btn_password);
        btnLanguage = findViewById(R.id.btn_language);
        btnLogout = findViewById(R.id.btn_logout);

        bottomNavigation = findViewById(R.id.bottom_navigation);
        imgAvatar = findViewById(R.id.img_avatar);
        tvUserName = findViewById(R.id.tv_user_name);
        tvUserPhone = findViewById(R.id.tv_user_phone);
        btnSettings = findViewById(R.id.btn_settings);

    }

    // ====================================================================
    // PERMISSION CHO ẢNH
    // ====================================================================
    private boolean hasImagePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
                    == PackageManager.PERMISSION_GRANTED;
        } else {
            return ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED;
        }
    }

    private void requestImagePermission() {
        if (hasImagePermission()) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_MEDIA_IMAGES}, 1000);
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 1000);
        }
    }

    // ====================================================================
    // LOAD USER INFO + AVATAR
    // ====================================================================
    private void loadUserInfo() {
        int userId = prefs.getInt("userId", -1);

        if (userId == -1) {
            tvUserName.setText(getString(R.string.profile_not_logged_in));
            tvUserPhone.setText(getString(R.string.profile_tap_to_login));
            imgAvatar.setImageResource(R.drawable.ic_user_placeholder);
            return;
        }

        UserModel user = AppDatabase.getInstance(this).userDao().getById(userId);

        if (user != null) {
            tvUserName.setText(user.getName());
            tvUserPhone.setText(user.getPhone());
        }

        String avatarUriString = prefs.getString("avatar_uri", null);
        if (avatarUriString == null || !hasImagePermission()) {
            imgAvatar.setImageResource(R.drawable.ic_user_placeholder);
            return;
        }

        try {
            Uri uri = Uri.parse(avatarUriString);
            Bitmap bitmap;

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                ImageDecoder.Source source =
                        ImageDecoder.createSource(getContentResolver(), uri);
                bitmap = ImageDecoder.decodeBitmap(source);
            } else {
                bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
            }

            imgAvatar.setImageBitmap(bitmap);

        } catch (Exception e) {
            imgAvatar.setImageResource(R.drawable.ic_user_placeholder);
        }
    }

    // ====================================================================
    // LOGIN / LOGOUT
    // ====================================================================
    private void setupLoginLogoutButton() {
        int userId = prefs.getInt("userId", -1);
        TextView tv = btnLogout.findViewById(R.id.tv_logout_text);

        if (userId == -1) {
            tv.setText(getString(R.string.label_login));
            btnLogout.setOnClickListener(v -> {
                startActivity(new Intent(this, LoginActivity.class));
            });
        } else {
            tv.setText(getString(R.string.label_logout));
            btnLogout.setOnClickListener(v -> {
                prefs.edit().clear().apply();
                Toast.makeText(this, getString(R.string.logout_success), Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, JobListActivity.class));
                finishAffinity();
            });
        }
    }

    // ====================================================================
    // CLICKS
    // ====================================================================
    private void setupClicks() {

        View.OnClickListener loginClick = v -> {
            int userId = prefs.getInt("userId", -1);
            if (userId == -1) {
                Intent i = new Intent(this, LoginActivity.class);
                i.putExtra("go_profile", true);
                startActivity(i);
            }
        };

        imgAvatar.setOnClickListener(loginClick);
        tvUserName.setOnClickListener(loginClick);
        tvUserPhone.setOnClickListener(loginClick);

        btnProfile.setOnClickListener(v -> checkLoginAndOpen(UserProfileActivity.class));
        btnApplied.setOnClickListener(v -> checkLoginAndOpen(MyJobsActivity.class));  // Công việc đã ứng tuyển
        btnSaved.setOnClickListener(v -> checkLoginAndOpen(SavedJobsActivity.class)); // Công việc đã lưu
        btnSavedCompany.setOnClickListener(v -> checkLoginAndOpen(SavedCompaniesActivity.class)); // Company đã lưu
        btnPassword.setOnClickListener(v -> checkLoginAndOpen(ChangePasswordActivity.class));
        btnLanguage.setOnClickListener(v -> startActivity(new Intent(this, LanguageActivity.class)));
        btnSettings.setOnClickListener(v ->
                startActivity(new Intent(this, SettingsActivity.class))
        );

    }

    private void checkLoginAndOpen(Class<?> cls) {
        int userId = prefs.getInt("userId", -1);
        if (userId == -1) {
            Intent i = new Intent(this, LoginActivity.class);
            i.putExtra("go_profile", true);
            startActivity(i);
        } else {
            startActivity(new Intent(this, cls));
        }
    }

    // ====================================================================
    // BOTTOM NAV
    // ====================================================================
    private void setupBottomNav() {

        bottomNavigation.setSelectedItemId(R.id.nav_profile);

        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_jobs) {
                startActivity(new Intent(this, JobListActivity.class));
                finish();
                return true;

            } else if (id == R.id.nav_company) {
                startActivity(new Intent(this, CompanyListActivity.class));
                finish();
                return true;

            } else if (id == R.id.nav_chat) {
                startActivity(new Intent(this, CustomerSupportActivity.class));
                finish();
                return true;

            } else if (id == R.id.nav_profile) {
                return true;
            }

            return false;
        });
    }
}
