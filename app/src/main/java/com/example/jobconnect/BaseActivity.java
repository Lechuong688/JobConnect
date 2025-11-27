package com.example.jobconnect;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

public abstract class BaseActivity extends AppCompatActivity {

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LocaleHelper.setLocale(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Xóa sạch animation mặc định của hệ thống (MIUI / Samsung hay skip animation)
        overridePendingTransition(0, 0);
        super.onCreate(savedInstanceState);
    }

    @Override
    public void startActivity(Intent intent) {
        super.startActivity(intent);

        String from = this.getClass().getSimpleName();
        String to   = intent.getComponent().getClassName();

        // Delay 1 frame → animation chạy mượt
        getWindow().getDecorView().post(() -> applyEnterAnim(from, to));
    }

    @Override
    public void finish() {
        super.finish();

        String from = this.getClass().getSimpleName();

        getWindow().getDecorView().post(() -> applyExitAnim(from));
    }


    // =======================================================
    //  MAPPING HOÀN CHỈNH – TOÀN BỘ HIỆU ỨNG ĐÃ GỬI
    // =======================================================
    private void applyEnterAnim(String from, String to) {

        // ------------------------------
        // 1) Splash → Main
        // ------------------------------
        if (from.contains("SplashActivity")) {
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
            return;
        }

        // ------------------------------
        // 2) 4 tab bottom navigation:
        // JobList – CompanyList – CustomerSupport – Profile
        // → CHUYỂN TAB: fade mượt, không slide
        // ------------------------------
        if (isMainTab(from) && isMainTab(to)) {
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
            return;
        }

        // ------------------------------
        // 3) JobList → JobDetail
        // ------------------------------
        if (from.contains("JobListActivity") && to.contains("JobDetailActivity")) {
            overridePendingTransition(R.anim.slide_in_right, R.anim.fade_out);
            return;
        }

        // ------------------------------
        // 4) CompanyList → CompanyDetail
        // dùng cặp shared axis X
        // ------------------------------
        if (from.contains("CompanyListActivity") && to.contains("CompanyDetailActivity")) {
            overridePendingTransition(R.anim.enter_shared_x, R.anim.exit_shared_x);
            return;
        }

        // ------------------------------
        // 5) Settings / Profile / Language
        // dùng fade + scale (nhẹ, sang)
        // ------------------------------
        if (to.contains("SettingsActivity")
                || to.contains("ProfileActivity")
                || to.contains("LanguageActivity")) {

            overridePendingTransition(R.anim.enter_fade_scale, R.anim.exit_fade_scale);
            return;
        }

        // ------------------------------
        // 6) Admin pages
        // zoom in nhẹ + fade out
        // ------------------------------
        if (to.contains("Admin")) {
            overridePendingTransition(R.anim.enter_zoom_in, R.anim.exit_fade_out);
            return;
        }

        // ------------------------------
        // 7) Login / Register
        // slide vào từ phải
        // ------------------------------
        if (to.contains("LoginActivity") || to.contains("RegisterActivity")) {
            overridePendingTransition(R.anim.slide_in_right, R.anim.fade_out);
            return;
        }

        // ------------------------------
        // 8) Default → fade nhẹ
        // ------------------------------
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
    }


    private void applyExitAnim(String from) {

        // ------------------------------
        // Back từ JobDetail → JobList
        // ------------------------------
        if (from.contains("JobDetailActivity")) {
            overridePendingTransition(R.anim.fade_in, R.anim.slide_out_right);
            return;
        }

        // ------------------------------
        // Back từ CompanyDetail → CompanyList
        // ------------------------------
        if (from.contains("CompanyDetailActivity")) {
            overridePendingTransition(R.anim.fade_in, R.anim.slide_out_right);
            return;
        }

        // ------------------------------
        // Back từ Settings / Profile
        // ------------------------------
        if (from.contains("SettingsActivity") || from.contains("ProfileActivity")) {
            overridePendingTransition(R.anim.exit_fade_scale, R.anim.fade_out);
            return;
        }

        // ------------------------------
        // Back từ Admin
        // ------------------------------
        if (from.contains("Admin")) {
            overridePendingTransition(R.anim.exit_shared_x, R.anim.fade_out);
            return;
        }

        // ------------------------------
        // Default
        // ------------------------------
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
    }


    // =======================================================
    //  Xác định activity thuộc main tab dưới
    // =======================================================
    private boolean isMainTab(String name) {
        return name.contains("JobListActivity")
                || name.contains("CompanyListActivity")
                || name.contains("CustomerSupportActivity")
                || name.contains("ProfileActivity");
    }
}
