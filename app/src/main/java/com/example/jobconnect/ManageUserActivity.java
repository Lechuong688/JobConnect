package com.example.jobconnect;

import android.os.Bundle;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.jobconnect.adapters.UserAdapter;
import com.example.jobconnect.data.AppDatabase;
import com.example.jobconnect.models.UserModel;

import java.util.ArrayList;
import java.util.List;

public class ManageUserActivity extends BaseActivity {

    private RecyclerView recyclerUsers;
    private UserAdapter adapter;
    private List<UserModel> userList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_users);

        recyclerUsers = findViewById(R.id.rv_users);
        recyclerUsers.setLayoutManager(new LinearLayoutManager(this));

        // Load all users from DB
        userList = new ArrayList<>(
                AppDatabase.getInstance(this).userDao().getAll()
        );

        // Adapter with delete action
        adapter = new UserAdapter(
                this,
                userList,
                user -> {
                    AppDatabase.getInstance(this).userDao().delete(user);
                    userList.remove(user);
                    adapter.notifyDataSetChanged();

                    String msg = getString(R.string.user_deleted, user.getName());
                    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
                }
        );

        recyclerUsers.setAdapter(adapter);
    }
}
