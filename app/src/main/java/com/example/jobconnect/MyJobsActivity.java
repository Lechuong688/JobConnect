package com.example.jobconnect;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.example.jobconnect.data.AppDatabase;
import com.example.jobconnect.models.AppliedJobModel;
import com.example.jobconnect.adapters.MyJobsAdapter;

import java.util.List;

public class MyJobsActivity extends BaseActivity {

    private SharedPreferences prefs;
    private ListView listViewMyJobs;
    private LinearLayout layoutEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_jobs);

        prefs = getSharedPreferences("UserSession", MODE_PRIVATE);

        listViewMyJobs = findViewById(R.id.list_my_jobs);
        layoutEmpty = findViewById(R.id.layout_empty);

        int userId = prefs.getInt("userId", -1);

        // Không đăng nhập → bắt đăng nhập
        if (userId == -1) {
            Intent login = new Intent(this, LoginActivity.class);
            login.putExtra("from_my_jobs", true);
            startActivity(login);

            Toast.makeText(
                    this,
                    getString(R.string.login_required_myjobs),
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        loadMyJobs(userId);
    }

    private void loadMyJobs(int userId) {

        // Load danh sách công việc user đã ứng tuyển
        List<AppliedJobModel> myJobs =
                AppDatabase.getInstance(this).appliedJobDao().getByUser(userId);

        if (myJobs == null || myJobs.isEmpty()) {
            layoutEmpty.setVisibility(LinearLayout.VISIBLE);
            listViewMyJobs.setVisibility(ListView.GONE);

        } else {
            layoutEmpty.setVisibility(LinearLayout.GONE);
            listViewMyJobs.setVisibility(ListView.VISIBLE);

            MyJobsAdapter adapter = new MyJobsAdapter(this, myJobs);
            listViewMyJobs.setAdapter(adapter);
        }
    }
}
