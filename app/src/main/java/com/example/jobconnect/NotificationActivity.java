package com.example.jobconnect;

import android.os.Bundle;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.jobconnect.adapters.NotificationAdapter;
import com.example.jobconnect.data.AppDatabase;
import com.example.jobconnect.models.NotificationModel;

import java.util.ArrayList;
import java.util.List;

public class NotificationActivity extends BaseActivity {

    RecyclerView rv;
    List<NotificationModel> list = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        int userId = getSharedPreferences("UserSession", MODE_PRIVATE)
                .getInt("userId", -1);

        rv = findViewById(R.id.rv_notifications);
        rv.setLayoutManager(new LinearLayoutManager(this));

        list.addAll(AppDatabase.getInstance(this).notificationDao().getAll(userId));

        AppDatabase.getInstance(this).notificationDao().markAllSeen(userId);

        rv.setAdapter(new NotificationAdapter(this, list));
    }
}

